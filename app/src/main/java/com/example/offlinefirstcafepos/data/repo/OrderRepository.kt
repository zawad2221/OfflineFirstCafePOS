package com.example.offlinefirstcafepos.data.repo

import androidx.room.withTransaction
import com.example.offlinefirstcafepos.core.Catalog
import com.example.offlinefirstcafepos.core.PriceBreakdown
import com.example.offlinefirstcafepos.data.db.PosDatabase
import com.example.offlinefirstcafepos.data.db.dao.PosDao
import com.example.offlinefirstcafepos.data.db.entities.LineEntity
import com.example.offlinefirstcafepos.data.db.entities.OrderEntity
import com.example.offlinefirstcafepos.data.db.entities.OrderState
import com.example.offlinefirstcafepos.data.db.entities.PayStatus
import com.example.offlinefirstcafepos.data.db.entities.PayType
import com.example.offlinefirstcafepos.data.db.entities.PaymentEntity
import com.example.offlinefirstcafepos.data.db.entities.ReceiptCounter
import com.example.offlinefirstcafepos.data.models.CardAttempt
import com.example.offlinefirstcafepos.data.remote.api.PosApi
import com.example.offlinefirstcafepos.time.ServerClock
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class OrderRepository @Inject constructor(
    private val dao: PosDao,
    private val clock: ServerClock,
    private val db: PosDatabase,
    private val api: PosApi
) {

    val events = api.events

    suspend fun openAwaitingPaymentOrderId() = dao.openAwaitingPaymentOrderId()
    fun observeOrder(orderId: Long) = dao.observeOrder(orderId)
    fun observeOrders() = dao.observeOrders()
    fun observePayments(paymentId: Long) = dao.observePayments(paymentId)

    suspend fun retry(id: Long) = dao.retry(id)

    suspend fun startCard(orderId: Long, amount: Long): CardAttempt = db.withTransaction {
        open(orderId)?.let { return@withTransaction CardAttempt(it, false) }
        require(amount > 0 && amount <= due(orderId)) { "Invalid card amount" }
        val p = PaymentEntity(
            UUID.randomUUID().toString(),
            orderId,
            PayType.CARD,
            amount,
            PayStatus.PENDING
        )
        dao.insert(p)
        CardAttempt(p, true)
    }

    private suspend fun open(orderId: Long) = dao.payments(orderId)
        .firstOrNull { it.status == PayStatus.PENDING || it.status == PayStatus.UNKNOWN }

    private suspend fun due(orderId: Long) = dao.order(orderId).payable -
            dao.payments(orderId).filter { it.status == PayStatus.APPROVED }.sumOf { it.amount }

    suspend fun resolve(ref: String, status: PayStatus): Boolean = db.withTransaction {
        val p = dao.payment(ref)
        if (p.status == PayStatus.APPROVED || p.status == PayStatus.DECLINED) return@withTransaction false
        dao.update(p.copy(status = status))
        completeIfCovered(p.orderId)
    }

    private suspend fun completeIfCovered(orderId: Long): Boolean {
        val order = dao.order(orderId)
        if (order.state != OrderState.AWAITING_PAYMENT || due(orderId) > 0) return false
        val now = clock.now().instant
        val day = now.atZone(ZoneId.of("Asia/Dhaka")).format(DateTimeFormatter.BASIC_ISO_DATE)
        val next = (dao.lastReceipt(day) ?: 0) + 1
        dao.save(ReceiptCounter(day, next))
        dao.update(
            order.copy(
                state = OrderState.PENDING_SYNC, businessDay = day, paidAt = now.toEpochMilli(),
                receiptNo = "T1-$day-" + next.toString().padStart(4, '0'),
            )
        )
        return true
    }

    suspend fun payCash(orderId: Long, tendered: Long): Long = db.withTransaction {
        check(open(orderId) == null) { "Card payment still unresolved" }
        val due = due(orderId)
        require(due in 1..tendered) { "Tendered amount is too low" }
        dao.insert(
            PaymentEntity(
                ref = UUID.randomUUID().toString(),
                orderId = orderId,
                type = PayType.CASH,
                amount = due,
                status = PayStatus.APPROVED,
                tendered = tendered,
                change = tendered - due
            )
        )
        completeIfCovered(orderId)
        tendered - due
    }

    suspend fun create(price: PriceBreakdown, catalog: Catalog): Long = db.withTransaction {
        val id = dao.insert(
            OrderEntity(
                clientId = UUID.randomUUID().toString(), payable = price.payable,
                couponCode = price.couponCode, discountAmount = price.discountAmount
            )
        )
        val options = catalog.groups.flatMap { it.options }.associate { it.id to it.name }
        dao.insert(price.lines.map { l ->
            val s = l.line.selection
            val size =
                catalog.products.first { it.id == s.productId }.sizes.firstOrNull { it.id == s.sizeId }?.name
            val detail =
                (listOfNotNull(size) + s.modifierOptions.map { "${options[it.key]} x${it.value}" }).joinToString()
            LineEntity(
                orderId = id, productId = s.productId, name = l.name, detail = detail,
                quantity = l.line.quantity, unitPrice = l.unitPrice,
            )
        })
        id
    }
}