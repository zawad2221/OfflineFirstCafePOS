package com.example.offlinefirstcafepos.data.remote.models

import com.example.offlinefirstcafepos.core.Catalog

data class Ack(val serverOrderNo: String, val serverMillis: Long, val duplicate: Boolean)
//todo: use catalog dto instead of ui model
data class CatalogResponse(val version: Int, val serverTime: Long, val catalog: Catalog)