package com.example.offlinefirstcafepos.data.remote.api

import com.example.offlinefirstcafepos.data.db.entities.LineEntity
import com.example.offlinefirstcafepos.data.db.entities.OrderEntity
import com.example.offlinefirstcafepos.data.db.entities.PaymentEntity
import com.example.offlinefirstcafepos.data.remote.models.Ack
import com.example.offlinefirstcafepos.data.remote.models.CatalogResponse
import com.example.offlinefirstcafepos.data.remote.models.OrderEvent
import kotlinx.coroutines.flow.SharedFlow

interface PosApi {
    suspend fun getCatalog(): CatalogResponse

    suspend fun postOrder(order: OrderEntity, lines: List<LineEntity>, payments: List<PaymentEntity>): Ack
    val events: SharedFlow<OrderEvent>
}