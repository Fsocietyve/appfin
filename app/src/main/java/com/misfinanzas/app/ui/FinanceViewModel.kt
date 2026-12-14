package com.misfinanzas.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.misfinanzas.app.FinanzasApp
import com.misfinanzas.app.data.CurrencySettings
import com.misfinanzas.app.data.local.Budget
import com.misfinanzas.app.data.local.Category
import com.misfinanzas.app.data.local.Transaction
import com.misfinanzas.app.data.model.TransactionType
import com.misfinanzas.app.domain.CsvExporter
import com.misfinanzas.app.domain.Period
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as FinanzasApp
    private val repository = app.repository
    private val period = MutableStateFlow(Period.MONTHLY)
    private val today = MutableStateFlow(LocalDate.now())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val data = combine(
        repository.transactions, repository.categories, repository.budgets
    ) { transactions, categories, budgets -> Triple(transactions, categories, budgets) }

    val state: StateFlow<FinanceUiState> = combine(
        data, app.settings.currency, period, today
    ) { (transactions, categories, budgets), currency, selected, day ->
        buildState(transactions, categories, budgets, currency, selected, day)
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FinanceUiState())

    init { refresh() }

    /** Llamar al volver a la app: actualiza la fecha y aplica recurrentes vencidos. */
    fun refresh() = launchSafely {
        today.value = LocalDate.now()
        repository.applyRecurring()
    }

    fun setPeriod(value: Period) { period.value = value }
    fun clearMessage() { _message.value = null }
    fun addTransaction(item: Transaction) = launchSafely { repository.addTransaction(item) }
    fun deleteTransaction(item: Transaction) = launchSafely { repository.deleteTransaction(item) }
    fun stopRecurring(item: Transaction) = launchSafely { repository.stopRecurring(item) }
    fun saveCategory(item: Category) = launchSafely { repository.saveCategory(item) }
    fun deleteCategory(item: Category) = launchSafely { repository.deleteCategory(item) }
    fun setBudget(categoryId: Long, cents: Long) = launchSafely { repository.setBudget(categoryId, cents) }
    fun saveCurrency(value: CurrencySettings) = app.settings.save(value)

    /** onlyPeriod = false exporta todo el historial. */
    fun exportCsv(uri: Uri, onlyPeriod: Boolean) = launchSafely {
        val snapshot = state.value
        val rows = if (onlyPeriod) snapshot.periodTransactions else snapshot.transactions
        withContext(Dispatchers.IO) {
            val csv = CsvExporter.build(
                rows, snapshot.categories, snapshot.currency.symbol, snapshot.currency.rate
            )
            val stream = app.contentResolver.openOutputStream(uri, "wt")
                ?: throw IOException("No se pudo abrir el archivo")
            stream.bufferedWriter(Charsets.UTF_8).use { it.write(csv) }
        }
        _message.value = "Se exportaron ${rows.size} movimientos"
    }

    private fun launchSafely(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = "Error: ${e.message ?: "operación no completada"}"
            }
        }
    }

    private fun buildState(
        all: List<Transaction>,
        categories: List<Category>,
        budgets: List<Budget>,
        currency: CurrencySettings,
        selected: Period,
        day: LocalDate
    ): FinanceUiState {
        // Los movimientos con fecha futura aún no cuentan en saldos ni reportes.
        val effective = all.filter { it.date <= day.toEpochDay() }
        val month = YearMonth.from(day)
        val monthItems = effective.filter { YearMonth.from(LocalDate.ofEpochDay(it.date)) == month }
        val monthExpenses = monthItems.filter { it.type == TransactionType.EXPENSE }
        val spent = monthExpenses.groupBy { it.categoryId }
            .mapValues { entry -> entry.value.sumOf { it.amountCents } }
        val limits = budgets.associate { it.categoryId to it.limitCents }
        val rows = categories.map { CategoryBudget(it, limits[it.id] ?: 0, spent[it.id] ?: 0) }

        val range = selected.range(day)
        val periodItems = effective.filter { LocalDate.ofEpochDay(it.date) in range }
        val byId = categories.associateBy { it.id }
        val slices = periodItems.filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryId }
            .map { (id, items) ->
                Slice(
                    name = byId[id]?.name ?: "Sin categoría",
                    color = byId[id]?.color ?: 0xFF9E9E9E,
                    amountCents = items.sumOf { it.amountCents }
                )
            }
            .sortedByDescending { it.amountCents }

        return FinanceUiState(
            isLoading = false,
            today = day,
            balanceCents = effective.sumOf {
                if (it.type == TransactionType.INCOME) it.amountCents else -it.amountCents
            },
            monthIncomeCents = monthItems.filter { it.type == TransactionType.INCOME }
                .sumOf { it.amountCents },
            monthExpenseCents = monthExpenses.sumOf { it.amountCents },
            budgetLimitCents = rows.sumOf { it.limitCents },
            budgetSpentCents = rows.filter { it.limitCents > 0 }.sumOf { it.spentCents },
            categories = categories,
            categoryBudgets = rows,
            transactions = all,
            recent = effective.take(5),
            period = selected,
            periodTransactions = periodItems,
            slices = slices,
            currency = currency
        )
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                FinanceViewModel(
                    checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                )
            }
        }
    }
}
