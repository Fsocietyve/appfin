package com.misfinanzas.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.misfinanzas.app.data.CurrencySettings
import com.misfinanzas.app.data.local.Transaction
import com.misfinanzas.app.data.model.Recurrence
import com.misfinanzas.app.domain.Money
import com.misfinanzas.app.ui.FinanceUiState
import com.misfinanzas.app.ui.components.*

@Composable
fun DashboardScreen(
    state: FinanceUiState,
    onDelete: (Transaction) -> Unit,
    onStopRecurring: (Transaction) -> Unit,
    onSaveCurrency: (CurrencySettings) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingRate by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Transaction?>(null) }
    val recurring = state.transactions.filter { it.recurrence != Recurrence.NONE }
    val categories = state.categories.associateBy { it.id }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard {
                Text("Balance disponible")
                Text(Money.usd(state.balanceCents), style = MaterialTheme.typography.displaySmall)
                Money.local(state.balanceCents, state.currency.symbol, state.currency.rate)
                    ?.let { Text("≈ $it") }
                Text("Ingresos del mes: ${Money.usd(state.monthIncomeCents)}")
                Text("Gastos del mes: ${Money.usd(state.monthExpenseCents)}")
                TextButton(onClick = { editingRate = true }) { Text("Configurar tasa de cambio") }
            }
        }
        item {
            SectionCard {
                Text("Presupuesto mensual", style = MaterialTheme.typography.titleMedium)
                if (state.budgetLimitCents > 0) {
                    BudgetBar(state.budgetProgress)
                    Text(
                        "${Money.usd(state.budgetSpentCents)} de ${Money.usd(state.budgetLimitCents)} " +
                            "(${(state.budgetProgress * 100).toInt()}%)"
                    )
                    if (state.budgetProgress >= 1f) {
                        Text("Alcanzaste o superaste tu presupuesto", color = MaterialTheme.colorScheme.error)
                    } else if (state.budgetProgress >= 0.8f) {
                        Text("Ya usaste más del 80%")
                    }
                } else {
                    Text("Asigna límites en la pestaña Presupuestos.")
                }
            }
        }
        if (recurring.isNotEmpty()) {
            item { Text("Recurrentes", style = MaterialTheme.typography.titleMedium) }
            items(recurring, key = { "r${it.id}" }) { item ->
                SectionCard {
                    Text("${item.note.ifBlank { item.type.label }} · ${Money.usd(item.amountCents)}")
                    Text("${item.recurrence.label} · próximo: ${item.nextDate?.let(::formatDate) ?: "-"}")
                    TextButton(onClick = { onStopRecurring(item) }) { Text("Detener repetición") }
                }
            }
        }
        item { Text("Últimos movimientos", style = MaterialTheme.typography.titleMedium) }
        if (state.recent.isEmpty()) item { Text("Aún no hay movimientos. Toca + para empezar.") }
        items(state.recent, key = { it.id }) { item ->
            TransactionRow(item, categories[item.categoryId]) { toDelete = item }
        }
    }

    toDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("¿Eliminar movimiento?") },
            text = { Text("${item.note.ifBlank { item.type.label }}: ${Money.usd(item.amountCents)}") },
            confirmButton = {
                TextButton(onClick = { onDelete(item); toDelete = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancelar") } }
        )
    }

    if (editingRate) {
        var symbol by remember { mutableStateOf(state.currency.symbol) }
        var rate by remember {
            mutableStateOf(if (state.currency.rate > 0) state.currency.rate.toString() else "")
        }
        AlertDialog(
            onDismissRequest = { editingRate = false },
            title = { Text("Moneda local") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(symbol, { symbol = it }, label = { Text("Símbolo") })
                    OutlinedTextField(rate, { rate = it }, label = { Text("Unidades por 1 USD") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = Money.parseDecimal(rate)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0
                    onSaveCurrency(CurrencySettings(symbol.trim(), value))
                    editingRate = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editingRate = false }) { Text("Cancelar") } }
        )
    }
}
