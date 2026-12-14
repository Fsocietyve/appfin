package com.misfinanzas.app.domain

import com.misfinanzas.app.data.model.Recurrence
import java.time.LocalDate
import java.time.YearMonth

object RecurrenceCalculator {
    /**
     * Quincenal: días 15 y último de cada mes, dejando al menos 5 días desde el cobro anterior
     * (así un cobro del día 30 no se repite el 31).
     * Mensual: conserva el día original (un 31 cae en el último día de los meses cortos).
     */
    fun next(current: LocalDate, anchorDay: Int, recurrence: Recurrence): LocalDate? =
        when (recurrence) {
            Recurrence.NONE -> null
            Recurrence.BIWEEKLY -> {
                val earliest = current.plusDays(5)
                listOf(
                    current.withDayOfMonth(15),
                    current.withDayOfMonth(current.lengthOfMonth()),
                    current.plusMonths(1).withDayOfMonth(15)
                ).first { !it.isBefore(earliest) }
            }
            Recurrence.MONTHLY -> {
                val month = YearMonth.from(current).plusMonths(1)
                month.atDay(minOf(anchorDay, month.lengthOfMonth()))
            }
        }
}
