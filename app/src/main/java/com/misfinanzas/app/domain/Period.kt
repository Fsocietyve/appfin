package com.misfinanzas.app.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

enum class Period(val label: String) {
    WEEKLY("Semanal"), BIWEEKLY("Quincenal"), MONTHLY("Mensual");

    /** Rango (inicio y fin incluidos) del período que contiene la fecha dada. */
    fun range(today: LocalDate): ClosedRange<LocalDate> = when (this) {
        WEEKLY -> {
            val start = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            start..start.plusDays(6)
        }
        BIWEEKLY ->
            if (today.dayOfMonth <= 15) today.withDayOfMonth(1)..today.withDayOfMonth(15)
            else today.withDayOfMonth(16)..today.withDayOfMonth(today.lengthOfMonth())
        MONTHLY -> today.withDayOfMonth(1)..today.withDayOfMonth(today.lengthOfMonth())
    }
}
