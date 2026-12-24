package com.example.offlinefirstcafepos.ui.pos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.offlinefirstcafepos.core.Selection
import com.example.offlinefirstcafepos.utils.money

@Composable
fun PosScreen(viewModel: PosViewModel, modifier: Modifier = Modifier) {
    val catalog by viewModel.catalog.collectAsStateWithLifecycle()
    val payment by viewModel.payment.collectAsStateWithLifecycle()
    var tendered by rememberSaveable { mutableStateOf("") }
    var cardAmount by rememberSaveable { mutableStateOf("") }

    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        val c = catalog ?: return@Column Text("Loading catalog…")
        val picking = viewModel.picking

        if (payment == null) {
            FlowRow {
                c.products.forEach { p ->
                    OutlinedButton(onClick = {
                        viewModel.picking = Selection(p.id)
                    }) { Text(p.name) }
                }
            }
        }

        if (picking != null) {
            val product = c.products.first { it.id == picking.productId }
            Text("${product.name} - ${product.basePrice.money()}")
            FlowRow {
                product.sizes.forEach { s ->
                    FilterChip(
                        picking.sizeId == s.id,
                        { viewModel.picking = picking.copy(sizeId = s.id) },
                        {
                            Text(
                                "${s.name}${
                                    s.priceInPoisha.takeIf { it > 0 }?.money()
                                        ?.let { " + $it" } ?: ""
                                }")
                        })
                }
            }
            c.groups.filter { it.id in product.modifierGroupIds }.flatMap { it.options }
                .forEach { o ->
                    val qty = picking.modifierOptions[o.id] ?: 0
                    fun set(n: Int) {
                        viewModel.picking =
                            picking.copy(modifierOptions = if (n > 0) picking.modifierOptions + (o.id to n) else picking.modifierOptions - o.id)
                    }
                    Row {
                        TextButton({ set(qty - 1) }, enabled = qty > 0) { Text("−") }
                        TextButton({ set(qty + 1) }) { Text("+") }
                        Text("${o.name} x$qty (${o.priceInPoisha.money()})")
                    }
                }
            val violations = viewModel.violations(picking)
            violations.forEach { Text(it.message, color = MaterialTheme.colorScheme.error) }
            Button(
                { viewModel.add(picking) },
                enabled = violations.isEmpty()
            ) { Text("Add to order") }
        }

        val quote = viewModel.quote()
        if (quote != null && viewModel.cart.isNotEmpty()) {
            HorizontalDivider()
            quote.lines.forEach { Text("${it.line.quantity} x ${it.name} ${it.line.selection.sizeId}: ${it.total.money()}") }
            c.promotions.bakeryGroupSize?.let { Text("Bakery ${it}-for-${it.minus(1)}: -${quote.bakeryDiscount.money()}") }
            Text("Happy hour: -${quote.happyHourDiscount.money()}")
            Text("Subtotal: ${quote.subtotal.money()}")
            Text("${quote.discount}: -${quote.discountAmount.money()}  (coupon ${quote.couponStatus})")
            Text("VAT: ${quote.vat.money()}")
            Text("Payable: ${quote.payable.money()}", style = MaterialTheme.typography.titleLarge)
        }

        payment?.let { Text("Payment info \nPaid ${it.paid.money()}, due ${it.due.money()}") }
        if (payment?.receiptNo != null) {
            Text("Done: ${payment!!.receiptNo}")
        } else if (payment != null || viewModel.cart.isNotEmpty()) {
            if (payment == null) OutlinedTextField(
                viewModel.coupon,
                { viewModel.coupon = it },
                label = { Text("Coupon") })
            val shown = quote?.payable ?: 0L
            val ready = !viewModel.busy && (payment != null || quote != null)
            OutlinedTextField(
                cardAmount,
                { cardAmount = it },
                label = { Text("Card amount (blank = full)") })
            Button({ viewModel.card(cardAmount, shown) }, enabled = ready) {
                Text(if (payment?.unresolved == true) "Check card status" else "Charge card")
            }
            OutlinedTextField(tendered, { tendered = it }, label = { Text("Cash tendered") })
            Button(
                { viewModel.cash(tendered, shown) },
                enabled = ready && payment?.unresolved != true
            ) { Text("Take cash") }
        }
        if (viewModel.busy) LinearProgressIndicator()
        Text(viewModel.message)
        if (payment == null || payment?.receiptNo != null || (payment?.paid == 0L && payment?.unresolved != true)) {
            TextButton(
                { viewModel.newSale(); tendered = ""; cardAmount = "" },
                enabled = !viewModel.busy
            ) { Text("New sale") }
        }

    }
}