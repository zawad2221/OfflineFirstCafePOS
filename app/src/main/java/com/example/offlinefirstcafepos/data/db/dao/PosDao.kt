package com.example.offlinefirstcafepos.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.offlinefirstcafepos.data.db.entities.LineEntity
import com.example.offlinefirstcafepos.data.db.entities.OrderEntity
import com.example.offlinefirstcafepos.data.db.entities.PaymentEntity
import com.example.offlinefirstcafepos.data.db.entities.ReceiptCounter
import kotlinx.coroutines.flow.Flow

@Dao
interface PosDao {
    @Insert
    suspend fun insert(order: OrderEntity): Long
    @Insert
    suspend fun insert(lines: List<LineEntity>)
    @Insert
    suspend fun insert(payment: PaymentEntity)
    @Update
    suspend fun update(order: OrderEntity)
    @Update
    suspend fun update(payment: PaymentEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(counter: ReceiptCounter)

    @Query("SELECT * FROM orders ORDER BY id DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id")
    fun observeOrder(id: Long): Flow<OrderEntity>

    @Query("SELECT * FROM payments WHERE orderId = :id")
    fun observePayments(id: Long): Flow<List<PaymentEntity>>

    @Query("SELECT id FROM orders WHERE state = 'AWAITING_PAYMENT' AND EXISTS (SELECT 1 FROM payments WHERE orderId = orders.id AND status != 'DECLINED') ORDER BY id DESC LIMIT 1")
    suspend fun openAwaitingPaymentOrderId(): Long?

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun order(id: Long): OrderEntity
    @Query("SELECT * FROM lines WHERE orderId = :id")
    suspend fun lines(id: Long): List<LineEntity>
    @Query("SELECT * FROM payments WHERE orderId = :id")
    suspend fun payments(id: Long): List<PaymentEntity>
    @Query("SELECT * FROM payments WHERE ref = :ref")
    suspend fun payment(ref: String): PaymentEntity
    @Query("SELECT last FROM receipt_counter WHERE day = :day")
    suspend fun lastReceipt(day: String): Int?

    @Query("SELECT * FROM orders WHERE state IN ('PENDING_SYNC','SYNCING') ORDER BY id LIMIT 1")
    suspend fun nextUnsynced(): OrderEntity?

    @Query("UPDATE orders SET state = 'PENDING_SYNC', attempts = 0 WHERE id = :id AND state = 'FAILED'")
    suspend fun retry(id: Long)
}