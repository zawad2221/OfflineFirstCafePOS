package com.example.offlinefirstcafepos.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class OrderState { AWAITING_PAYMENT, PENDING_SYNC, SYNCING, SYNCED, SYNC_FAILED }

@Entity(tableName = "orders", indices = [Index("clientId", unique = true), Index("receiptNo", unique = true)])
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: String,
    val payable: Long,
    val couponCode: String? = null,
    val discountAmount: Long = 0,
    val state: OrderState = OrderState.AWAITING_PAYMENT,
    val businessDay: String? = null,
    val receiptNo: String? = null,
    val paidAt: Long? = null,
    val attempts: Int = 0,
)