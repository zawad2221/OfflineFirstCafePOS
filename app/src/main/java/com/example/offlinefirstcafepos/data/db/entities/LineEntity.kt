package com.example.offlinefirstcafepos.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "lines", indices = [Index("orderId")])
data class LineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long, val productId: String, val name: String, val detail: String,
    val quantity: Int, val unitPrice: Long, val netTotal: Long,
)