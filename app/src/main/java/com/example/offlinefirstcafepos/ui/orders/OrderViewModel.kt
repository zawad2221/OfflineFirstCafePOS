package com.example.offlinefirstcafepos.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.offlinefirstcafepos.data.db.entities.OrderState
import com.example.offlinefirstcafepos.data.repo.OrderRepository
import com.example.offlinefirstcafepos.sync.SyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val sync: SyncScheduler,
) : ViewModel() {
    private val waiting = setOf(OrderState.PENDING_SYNC, OrderState.SYNCING)

    fun retry(id: Long) {
        viewModelScope.launch {
            orderRepository.retry(id)
            sync.schedule()
        }
    }

    private val acked = orderRepository.events
        .runningFold(emptySet<String>()) { ids, event -> ids + event.clientId }

    val board = combine(orderRepository.observeOrders(), acked) { orders, ids ->
        orders.map { if (it.clientId in ids && it.state in waiting) it.copy(state = OrderState.SYNCED) else it }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}