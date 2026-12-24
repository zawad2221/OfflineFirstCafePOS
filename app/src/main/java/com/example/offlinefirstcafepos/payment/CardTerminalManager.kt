package com.example.offlinefirstcafepos.payment

import com.devsstream.terminal.LegacyCardTerminal
import com.example.offlinefirstcafepos.data.db.entities.PayStatus


interface CardTerminal {
    fun charge(ref: String, amount: Long, onResult: (PayStatus) -> Unit)
    fun queryStatus(ref: String, onResult: (PayStatus) -> Unit)
}

class CardTerminalManager(private val sdk: LegacyCardTerminal) : CardTerminal {
    override fun charge(
        ref: String,
        amount: Long,
        onResult: (PayStatus) -> Unit
    ) {
        sdk.charge(amount, ref, object : LegacyCardTerminal.Callback {
            override fun onApproved(authCode: String?) {
                onResult(PayStatus.APPROVED)
            }

            override fun onDeclined(reason: String?) {
                onResult(PayStatus.DECLINED)
            }

        })
    }

    override fun queryStatus(
        ref: String,
        onResult: (PayStatus) -> Unit
    ) {
        onResult(
            when (sdk.queryStatus(ref)) {
                "APPROVED" -> PayStatus.APPROVED
                "DECLINED" -> PayStatus.DECLINED
                else -> PayStatus.UNKNOWN
            }
        )
    }
}