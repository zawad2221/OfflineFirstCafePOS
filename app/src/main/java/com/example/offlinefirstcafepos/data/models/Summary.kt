package com.example.offlinefirstcafepos.data.models

import com.example.offlinefirstcafepos.data.db.entities.PayType

data class Totals(val total: Long, val orderCount: Int)
data class TopItem(val name: String, val units: Int)
data class TypeTotal(val type: PayType, val amount: Long)

data class DaySummary(
    val total: Long, val orderCount: Int, val top: TopItem?,
    val cash: Long, val card: Long, val unsynced: Int,
)