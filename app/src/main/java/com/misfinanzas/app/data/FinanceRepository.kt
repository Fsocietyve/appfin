package com.misfinanzas.app.data

import androidx.room.withTransaction
import com.misfinanzas.app.data.local.AppDatabase
import com.misfinanzas.app.data.local.Budget
import com.misfinanzas.app.data.local.Category
import com.misfinanzas.app.data.local.Transaction
import com.misfinanzas.app.data.model.Recurrence
import com.misfinanzas.app.domain.RecurrenceCalculator
import java.time.LocalDate

class FinanceRepository(private val db: AppDatabase) {
    private val transactionDao = db.transactionDao()
    private val categoryDao = db.categoryDao()
    private val budgetDao = db.budgetDao()

    val transactions = transactionDao.observeAll()
    val categories = categoryDao.observeAll()
    val budgets = budgetDao.observeAll()

    suspend fun addTransaction(transaction: Transaction) {
        val date = LocalDate.ofEpochDay(transaction.date)
        val next = RecurrenceCalculator.next(date, date.dayOfMonth, transaction.recurrence)
        transactionDao.insert(transaction.copy(nextDate = next?.toEpochDay()))
        applyRecurring()
    }

    suspend fun deleteTransaction(transaction: Transaction) = transactionDao.delete(transaction)

    /** Detiene las repeticiones sin borrar el movimiento original. */
    suspend fun stopRecurring(transaction: Transaction) =
        transactionDao.update(transaction.copy(recurrence = Recurrence.NONE, nextDate = null))

    /** Genera los cobros o pagos recurrentes vencidos hasta hoy, sin duplicarlos. */
    suspend fun applyRecurring(today: LocalDate = LocalDate.now()) {
        db.withTransaction {
            transactionDao.dueRecurring(today.toEpochDay()).forEach { template ->
                val anchorDay = LocalDate.ofEpochDay(template.date).dayOfMonth
                var next = template.nextDate?.let { LocalDate.ofEpochDay(it) }
                while (next != null && !next.isAfter(today)) {
                    transactionDao.insert(
                        template.copy(
                            id = 0,
                            date = next.toEpochDay(),
                            recurrence = Recurrence.NONE,
                            nextDate = null
                        )
                    )
                    next = RecurrenceCalculator.next(next, anchorDay, template.recurrence)
                }
                transactionDao.update(template.copy(nextDate = next?.toEpochDay()))
            }
        }
    }

    suspend fun saveCategory(category: Category) {
        if (category.id == 0L) categoryDao.insert(category) else categoryDao.update(category)
    }

    suspend fun deleteCategory(category: Category) = categoryDao.delete(category)

    suspend fun setBudget(categoryId: Long, limitCents: Long) {
        if (limitCents > 0) budgetDao.upsert(Budget(categoryId, limitCents))
        else budgetDao.delete(categoryId)
    }
}
