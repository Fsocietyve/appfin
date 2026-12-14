package com.misfinanzas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.misfinanzas.app.data.local.Category
import com.misfinanzas.app.data.local.Transaction
import com.misfinanzas.app.data.model.*
import com.misfinanzas.app.domain.Money
import com.misfinanzas.app.ui.components.ChipGroup
import com.misfinanzas.app.ui.components.formatDate
import java.time.LocalDate

private const val DAY_MILLIS = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    categories: List<Category>,
    today: LocalDate,
    onDismiss: () -> Unit,
    onSave: (Transaction) -> Unit
) {
    var type by rememberSaveable { mutableStateOf(TransactionType.EXPENSE) }
    var amount by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable { mutableStateOf(categories.firstOrNull()?.id) }
    var note by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(today.toEpochDay()) }
    var method by rememberSaveable { mutableStateOf(PaymentMethod.CASH) }
    var nature by rememberSaveable { mutableStateOf(Nature.VARIABLE) }
    var recurrence by rememberSaveable { mutableStateOf(Recurrence.NONE) }
    var pickingDate by rememberSaveable { mutableStateOf(false) }
    val cents = Money.parseCents(amount)
    val income = type == TransactionType.INCOME

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo movimiento") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                ChipGroup(TransactionType.entries, type, { it.label }) { type = it }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Monto en USD ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!income) {
                    ChipGroup(categories.map { it.id }, categoryId ?: 0L, { id ->
                        categories.firstOrNull { it.id == id }?.name ?: ""
                    }) { categoryId = it }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (income) "Concepto (nómina, bono…)" else "Subcategoría / Nota") },
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { pickingDate = true }) {
                    Text((if (income) "Fecha de cobro: " else "Fecha: ") + formatDate(date))
                }
                Text("Método de pago")
                ChipGroup(PaymentMethod.entries, method, { it.label }) { method = it }
                Text("Tipo")
                ChipGroup(Nature.entries, nature, { it.label }) { nature = it }
                Text("Recurrente")
                ChipGroup(Recurrence.entries, recurrence, { it.label }) {
                    recurrence = it
                    if (it != Recurrence.NONE) nature = Nature.FIXED
                }
            }
        },
        confirmButton = {
            Button(
                enabled = cents != null && (income || categoryId != null),
                onClick = {
                    onSave(
                        Transaction(
                            type = type,
                            amountCents = cents ?: return@Button,
                            categoryId = if (income) null else categoryId,
                            note = note.trim(),
                            date = date,
                            paymentMethod = method,
                            nature = nature,
                            recurrence = recurrence
                        )
                    )
                    onDismiss()
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )

    if (pickingDate) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = date * DAY_MILLIS)
        DatePickerDialog(
            onDismissRequest = { pickingDate = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let { date = it / DAY_MILLIS }
                    pickingDate = false
                }) { Text("Aceptar") }
            }
        ) { DatePicker(state = picker) }
    }
}
