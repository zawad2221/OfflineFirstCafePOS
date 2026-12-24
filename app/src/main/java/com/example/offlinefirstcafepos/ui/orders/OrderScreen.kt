package com.example.offlinefirstcafepos.ui.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.offlinefirstcafepos.data.db.entities.OrderState
import com.example.offlinefirstcafepos.utils.money

@Composable
fun OrderScreen(viewModel: OrderViewModel) {
    val orders by viewModel.board.collectAsStateWithLifecycle()
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders, key = { it.id }) { order ->
            Column(Modifier.fillMaxWidth()) {
                Text(
                    order.receiptNo ?: "Unpaid order",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("${order.payable.money()}  ·  ${order.state}")
                if (order.state == OrderState.SYNC_FAILED) {
                    Button(onClick = { viewModel.retry(order.id) }) { Text("Retry") }
                }
            }
        }
    }
}