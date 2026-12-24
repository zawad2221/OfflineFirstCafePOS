package com.example.offlinefirstcafepos.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.offlinefirstcafepos.core.OrderLine
import com.example.offlinefirstcafepos.core.Payment
import com.example.offlinefirstcafepos.core.PriceBreakdown
import com.example.offlinefirstcafepos.core.Selection
import com.example.offlinefirstcafepos.core.Violation
import com.example.offlinefirstcafepos.core.priceOrder
import com.example.offlinefirstcafepos.core.validate
import com.example.offlinefirstcafepos.data.db.entities.PayStatus
import com.example.offlinefirstcafepos.data.repo.CatalogRepository
import com.example.offlinefirstcafepos.data.repo.OrderRepository
import com.example.offlinefirstcafepos.payment.CardPay
import com.example.offlinefirstcafepos.time.ServerClock
import com.example.offlinefirstcafepos.utils.money
import com.example.offlinefirstcafepos.utils.poisha
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.any
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class PosViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
    private val orderRepository: OrderRepository,
    private val clock: ServerClock,
    private val card: CardPay
) : ViewModel() {
    val catalog = catalogRepository.catalog
    var picking by mutableStateOf<Selection?>(null)
    var cart by mutableStateOf(listOf<OrderLine>())
    var coupon by mutableStateOf("")

    var message by mutableStateOf("")
    var busy by mutableStateOf(false)
        private set

    private val orderId = MutableStateFlow<Long?>(null)

    init {
        // Restores an order with money taken or in doubt, even after process death.
        viewModelScope.launch { orderId.value = orderRepository.openOrderId() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val payment = orderId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else combine(
            orderRepository.observeOrder(id),
            orderRepository.observePayments(id)
        ) { order, list ->
            val paid = list.filter { it.status == PayStatus.APPROVED }.sumOf { it.amount }
            val unresolved =
                list.any { it.status == PayStatus.PENDING || it.status == PayStatus.UNKNOWN }
            Payment(order.payable - paid, paid, unresolved, order.receiptNo)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)


    fun violations(s: Selection): List<Violation> {
        val c = catalog.value ?: return emptyList()
        return validate(s, c.products.first { it.id == s.productId }, c)
    }

    fun add(s: Selection) {
        cart = cart + OrderLine(s, 1)
        picking = null
    }

    fun quote(): PriceBreakdown? = try {
        catalog.value?.let { priceOrder(cart, it, coupon, clock.now().instant) }
    } catch (e: IllegalStateException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }

    private fun doWork(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                message = e.message ?: "Invalid amount"
            } finally {
                busy = false
            }
        }
    }

    fun card(text: String, shown: Long) = doWork {
        val typed = if (text.isBlank()) null else text.poisha()
        if (typed != null && typed > shown) {
            message = "Invalid amount"
            return@doWork
        }
        val id = ensureOrder(shown) ?: return@doWork
        val amount = typed ?: payment.value?.due ?: shown
        message = "Card: ${card.pay(id, amount)}"
    }

    fun cash(tendered: String, shown: Long) = doWork {
        val amount = tendered.poisha()
        val id = ensureOrder(shown) ?: return@doWork
        message = "Change ${orderRepository.payCash(id, amount).money()}"
        //todo: sync daata
    }

    private suspend fun ensureOrder(shown: Long): Long? {
        orderId.value?.let { return it }
        val price = quote() ?: return null
        if (price.payable != shown) {
            message = "Total changed to ${price.payable.money()}"
            return null
        }
        return orderRepository.create(price, catalog.value!!).also { orderId.value = it }
    }

    fun newSale() {
        orderId.value = null
        cart = emptyList()
        coupon = ""
        message = ""
        picking = null
    }

}