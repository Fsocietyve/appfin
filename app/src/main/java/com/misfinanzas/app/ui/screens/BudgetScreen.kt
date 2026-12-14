package com.misfinanzas.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.misfinanzas.app.data.local.Category
import com.misfinanzas.app.domain.Money
import com.misfinanzas.app.ui.CategoryBudget
import com.misfinanzas.app.ui.FinanceUiState
import com.misfinanzas.app.ui.components.BudgetBar
import com.misfinanzas.app.ui.components.SectionCard

@Composable
fun BudgetScreen(
    state: FinanceUiState,
    onSetBudget: (Long, Long) -> Unit,
    onSaveCategory: (Category) -> Unit,
    onDeleteCategory: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    var limitFor by remember { mutableStateOf<CategoryBudget?>(null) }
    var editing by remember { mutableStateOf<Category?>(null) }
    var deleting by remember { mutableStateOf<Category?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(onClick = { editing = Category(name = "", color = 0xFF00897B) }) {
                Text("Nueva categoría")
            }
        }
        items(state.categoryBudgets, key = { it.category.id }) { row ->
            SectionCard {
                Text(
                    "● ${row.category.name}",
                    color = Color(row.category.color),
                    style = MaterialTheme.typography.titleMedium
                )
                if (row.limitCents > 0) {
                    BudgetBar(row.progress)
                    Text("Gastado ${Money.usd(row.spentCents)} de ${Money.usd(row.limitCents)}")
                    Text("Disponible: ${Money.usd(row.remainingCents)}")
                } else {
                    Text("Sin límite · gastado ${Money.usd(row.spentCents)}")
                }
                Row {
                    TextButton(onClick = { limitFor = row }) { Text("Límite") }
                    TextButton(onClick = { editing = row.category }) { Text("Editar") }
                    TextButton(onClick = { deleting = row.category }) { Text("Eliminar") }
                }
            }
        }
    }

    limitFor?.let { row ->
        TextDialog(
            title = "Límite mensual: ${row.category.name}",
            label = "USD (vacío o 0 lo quita)",
            initial = if (row.limitCents > 0) {
                java.math.BigDecimal.valueOf(row.limitCents, 2).toPlainString()
            } else "",
            isValid = { it.isBlank() || it.trim() == "0" || Money.parseCents(it) != null },
            onDismiss = { limitFor = null }
        ) { onSetBudget(row.category.id, Money.parseCents(it) ?: 0) }
    }

    editing?.let { category ->
        TextDialog(
            title = if (category.id == 0L) "Nueva categoría" else "Editar categoría",
            label = "Nombre",
            initial = category.name,
            isValid = { it.isNotBlank() },
            onDismiss = { editing = null }
        ) { onSaveCategory(category.copy(name = it.trim())) }
    }

    deleting?.let { category ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("¿Eliminar ${category.name}?") },
            text = { Text("Sus gastos quedarán sin categoría y se borrará su límite.") },
            confirmButton = {
                TextButton(onClick = { onDeleteCategory(category); deleting = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TextDialog(
    title: String,
    label: String,
    initial: String,
    isValid: (String) -> Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(text, { text = it }, label = { Text(label) }, singleLine = true) },
        confirmButton = {
            TextButton(enabled = isValid(text), onClick = { onConfirm(text); onDismiss() }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
