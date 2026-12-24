package com.example.offlinefirstcafepos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.offlinefirstcafepos.ui.orders.OrderScreen
import com.example.offlinefirstcafepos.ui.orders.OrderViewModel
import com.example.offlinefirstcafepos.ui.pos.PosScreen
import com.example.offlinefirstcafepos.ui.pos.PosViewModel
import com.example.offlinefirstcafepos.ui.summary.SummaryScreen
import com.example.offlinefirstcafepos.ui.summary.SummaryViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val posViewModel: PosViewModel by viewModels()
    private val summaryViewModel: SummaryViewModel by viewModels()
    private val orderViewModel: OrderViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
                    Column(Modifier.safeDrawingPadding()) {
                        PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
                            listOf("Sale", "Orders", "Summary").forEachIndexed { i, title ->
                                Tab(
                                    selected = selectedTabIndex == i,
                                    onClick = { selectedTabIndex = i },
                                    text = { Text(title) })
                            }
                        }
                        when (selectedTabIndex) {
                            0 -> PosScreen(posViewModel)
                            1 -> OrderScreen(orderViewModel)
                            else -> SummaryScreen(summaryViewModel)
                        }                    }
                }
            }
        }
    }
}