package com.example.offlinefirstcafepos.data.models

import com.example.offlinefirstcafepos.data.db.entities.PaymentEntity

data class CardAttempt(val payment: PaymentEntity, val isNew: Boolean)
