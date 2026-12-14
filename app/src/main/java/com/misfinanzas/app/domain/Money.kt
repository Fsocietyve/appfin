package com.misfinanzas.app.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

object Money {
    private fun number(value: Double): String =
        NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(value)

    fun usd(cents: Long): String =
        (if (cents < 0) "-$" else "$") + number(kotlin.math.abs(cents) / 100.0)

    fun local(cents: Long, symbol: String, rate: Double): String? =
        if (rate > 0) "$symbol ${number(cents / 100.0 * rate)}" else null

    /** Acepta "12.50", "12,50", "1.234,56" y "1,000". Devuelve null si no es un monto positivo. */
    fun parseCents(text: String): Long? {
        val clean = text.trim()
        val separators = clean.count { it == '.' || it == ',' }
        val last = clean.lastIndexOfAny(charArrayOf('.', ','))
        val thousandsOnly = separators == 1 && clean.length - last - 1 == 3
        val value = if (thousandsOnly) clean.filter { it.isDigit() || it == '-' }.toBigDecimalOrNull()
        else parseDecimal(clean)
        return value
            ?.takeIf { it > BigDecimal.ZERO && it < BigDecimal("1000000000000") }
            ?.movePointRight(2)
            ?.setScale(0, RoundingMode.HALF_UP)
            ?.toLong()
            ?.takeIf { it > 0 }
    }

    /** El último separador es el decimal; si se repite el mismo, son miles. */
    fun parseDecimal(text: String): BigDecimal? {
        val clean = text.trim()
        val last = clean.lastIndexOfAny(charArrayOf('.', ','))
        if (last < 0) return clean.toBigDecimalOrNull()
        if (clean.count { it == clean[last] } > 1) {
            return clean.replace(clean[last].toString(), "").toBigDecimalOrNull()
        }
        val whole = clean.substring(0, last).replace(".", "").replace(",", "")
        return "$whole.${clean.substring(last + 1)}".toBigDecimalOrNull()
    }
}
