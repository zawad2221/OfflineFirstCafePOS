package com.example.offlinefirstcafepos.payment

import com.example.offlinefirstcafepos.data.db.entities.PayStatus
import com.example.offlinefirstcafepos.data.repo.OrderRepository
import com.example.offlinefirstcafepos.di.ApplicationScope
import com.example.offlinefirstcafepos.sync.SyncScheduler
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class CardPay @Inject constructor(
    private val terminal: CardTerminal,
    private val orderRepository: OrderRepository,
    @ApplicationScope val applicationScope: CoroutineScope,
    private val sync: SyncScheduler,
) {
    private val lock = Mutex()

    suspend fun pay(orderId: Long, amount: Long): PayStatus = applicationScope.async {
        lock.withLock {
            val (p, isNew) = orderRepository.startCard(orderId, amount)
            var status = if (isNew) await(p.ref) { cb -> terminal.charge(p.ref, p.amount, cb) } else null
            if (status == null) status = await(p.ref) { cb -> terminal.queryStatus(p.ref, cb) }
            (status ?: PayStatus.UNKNOWN).also { record(p.ref, it) }
        }
    }.await()

    private suspend fun await(ref: String, call: ((PayStatus) -> Unit) -> Unit): PayStatus? {
        val result = CompletableDeferred<PayStatus>()
        call { status ->
            result.complete(status)
            applicationScope.launch { record(ref, status) }
        }
        return withTimeoutOrNull(15_000.milliseconds) { result.await() }
    }

    private suspend fun record(ref: String, status: PayStatus) {
        if (orderRepository.resolve(ref, status)) {
            sync.schedule()
        }
    }
}