package com.example.offlinefirstcafepos.data.remote.api

import com.example.offlinefirstcafepos.data.db.entities.LineEntity
import com.example.offlinefirstcafepos.data.db.entities.OrderEntity
import com.example.offlinefirstcafepos.data.db.entities.PaymentEntity
import com.example.offlinefirstcafepos.data.remote.models.Ack
import com.example.offlinefirstcafepos.data.remote.models.CatalogResponse

interface PosApi {
    suspend fun getCatalog(): CatalogResponse

    suspend fun postOrder(order: OrderEntity, lines: List<LineEntity>, payments: List<PaymentEntity>): Ack
}