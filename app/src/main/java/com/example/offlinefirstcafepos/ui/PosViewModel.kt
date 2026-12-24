package com.example.offlinefirstcafepos.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.offlinefirstcafepos.core.OrderLine
import com.example.offlinefirstcafepos.core.PriceBreakdown
import com.example.offlinefirstcafepos.core.Selection
import com.example.offlinefirstcafepos.core.Violation
import com.example.offlinefirstcafepos.core.priceOrder
import com.example.offlinefirstcafepos.core.validate
import com.example.offlinefirstcafepos.data.repo.CatalogRepository
import com.example.offlinefirstcafepos.time.ServerClock
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PosViewModel @Inject constructor(
    catalogRepository: CatalogRepository,
    private val clock: ServerClock
) : ViewModel() {
    val catalog = catalogRepository.catalog
    var picking by mutableStateOf<Selection?>(null)
    var cart by mutableStateOf(listOf<OrderLine>())
    var coupon by mutableStateOf("")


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

}