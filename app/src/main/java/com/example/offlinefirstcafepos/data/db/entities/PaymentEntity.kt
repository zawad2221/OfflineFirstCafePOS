package com.example.offlinefirstcafepos.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class PayType { CASH, CARD }
enum class PayStatus { PENDING, UNKNOWN, APPROVED, DECLINED }
@Entity(tableName = "payments", indices = [Index("orderId")])
data class PaymentEntity(
    @PrimaryKey val ref: String,
    val orderId: Long, val type: PayType, val amount: Long,
    val status: PayStatus, val tendered: Long? = null, val change: Long? = null
)

@Entity(tableName = "receipt_counter")
data class ReceiptCounter(@PrimaryKey val day: String, val last: Int)