package com.misfinanzas.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.misfinanzas.app.data.local.Category
import com.misfinanzas.app.data.local.Transaction
import com.misfinanzas.app.data.model.TransactionType
import com.misfinanzas.app.domain.Money
import com.misfinanzas.app.ui.theme.IncomeColor
import com.misfinanzas.app.ui.theme.WarningColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun formatDate(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

@Composable
fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun BudgetBar(progress: Float) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth(),
        color = when {
            progress >= 1f -> MaterialTheme.colorScheme.error
            progress >= 0.8f -> WarningColor
            else -> MaterialTheme.colorScheme.primary
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChipGroup(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(label(option)) }
            )
        }
    }
}

@Composable
fun TransactionRow(item: Transaction, category: Category?, onClick: () -> Unit) {
    val income = item.type == TransactionType.INCOME
    val title = if (income) "Ingreso" else category?.name ?: "Sin categoría"
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = { Text(item.note.ifBlank { title }) },
        supportingContent = {
            Text("$title · ${formatDate(item.date)} · ${item.paymentMethod.label}")
        },
        trailingContent = {
            Text(
                (if (income) "+" else "-") + Money.usd(item.amountCents),
                color = if (income) IncomeColor else MaterialTheme.colorScheme.error
            )
        }
    )
}
