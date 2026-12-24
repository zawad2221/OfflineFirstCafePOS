package com.example.offlinefirstcafepos.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.offlinefirstcafepos.data.db.entities.PayType
import com.example.offlinefirstcafepos.data.models.DaySummary
import com.example.offlinefirstcafepos.data.repo.SummaryRepository
import com.example.offlinefirstcafepos.time.ServerClock
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val summaryRepository: SummaryRepository,
    private val clock: ServerClock
) : ViewModel() {

    val day = MutableStateFlow(
        try {
            clock.now().instant.atZone(ZoneId.of("Asia/Dhaka"))
                .format(DateTimeFormatter.BASIC_ISO_DATE)
        } catch (e: IllegalStateException) {
            ""
        }
    )

    val summary = day.flatMapLatest { d ->
        combine(
            summaryRepository.totals(d),
            summaryRepository.topItem(d),
            summaryRepository.byType(d),
            summaryRepository.unsynced(d)
        ) { totals, top, types, unsynced ->
            fun sum(type: PayType) = types.firstOrNull { it.type == type }?.amount ?: 0L
            DaySummary(
                totals.total,
                totals.orderCount,
                top,
                sum(PayType.CASH),
                sum(PayType.CARD),
                unsynced
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}