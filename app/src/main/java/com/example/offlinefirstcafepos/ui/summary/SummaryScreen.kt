package com.example.offlinefirstcafepos.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.offlinefirstcafepos.utils.money

@Composable
fun SummaryScreen(viewModel: SummaryViewModel) {
    val day by viewModel.day.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            day,
            { viewModel.day.value = it },
            label = { Text("Business day (yyyyMMdd)") })
        val s = summary ?: return@Column
        Text("Total payable: ${s.total.money()}", style = MaterialTheme.typography.titleLarge)
        Text("Orders: ${s.orderCount}")
        Text("Top item: ${s.top?.let { "${it.name} (${it.units})" } ?: "none"}")
        Text("Cash: ${s.cash.money()}")
        Text("Card: ${s.card.money()}")
        Text("Not yet synced: ${s.unsynced}")
    }
}