package com.misfinanzas.app.ui

import com.misfinanzas.app.data.CurrencySettings
import com.misfinanzas.app.data.local.Category
import com.misfinanzas.app.data.local.Transaction
import com.misfinanzas.app.domain.Period
import java.time.LocalDate

data class CategoryBudget(val category: Category, val limitCents: Long, val spentCents: Long) {
    val remainingCents: Long get() = limitCents - spentCents
    val progress: Float get() = if (limitCents > 0) spentCents.toFloat() / limitCents else 0f
}

data class Slice(val name: String, val color: Long, val amountCents: Long)

data class FinanceUiState(
    val isLoading: Boolean = true,
    val today: LocalDate = LocalDate.now(),
    val balanceCents: Long = 0,
    val monthIncomeCents: Long = 0,
    val monthExpenseCents: Long = 0,
    val budgetLimitCents: Long = 0,
    val budgetSpentCents: Long = 0,
    val categories: List<Category> = emptyList(),
    val categoryBudgets: List<CategoryBudget> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val recent: List<Transaction> = emptyList(),
    val period: Period = Period.MONTHLY,
    val periodTransactions: List<Transaction> = emptyList(),
    val slices: List<Slice> = emptyList(),
    val currency: CurrencySettings = CurrencySettings()
) {
    val budgetProgress: Float
        get() = if (budgetLimitCents > 0) budgetSpentCents.toFloat() / budgetLimitCents else 0f
}
