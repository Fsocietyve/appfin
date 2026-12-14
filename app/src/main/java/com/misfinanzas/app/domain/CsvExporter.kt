package com.misfinanzas.app.domain

import com.misfinanzas.app.data.local.Category
import com.misfinanzas.app.data.local.Transaction
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.util.Locale

object CsvExporter {
    /** Usa ";" si el teléfono usa coma decimal, para que Excel separe bien las columnas. */
    fun build(
        transactions: List<Transaction>,
        categories: List<Category>,
        symbol: String,
        rate: Double,
        locale: Locale = Locale.getDefault()
    ): String {
        val commaDecimal = DecimalFormatSymbols.getInstance(locale).decimalSeparator == ','
        val separator = if (commaDecimal) ";" else ","
        val names = categories.associate { it.id to it.name }

        fun amount(value: BigDecimal): String {
            val plain = value.setScale(2, RoundingMode.HALF_UP).toPlainString()
            return if (commaDecimal) plain.replace('.', ',') else plain
        }

        // Entrecomilla y neutraliza textos que Excel interpretaría como fórmula.
        fun text(value: String): String {
            val safe = if (value.firstOrNull() in listOf('=', '+', '-', '@')) "'$value" else value
            return "\"" + safe.replace("\"", "\"\"") + "\""
        }

        val header = listOf(
            "Fecha", "Tipo", "Categoría", "Nota", "Método de pago",
            "Fijo/Variable", "Monto USD", "Monto $symbol"
        ).joinToString(separator) { text(it) }

        val rows = transactions.map { item ->
            val usd = BigDecimal.valueOf(item.amountCents, 2)
            listOf(
                LocalDate.ofEpochDay(item.date).toString(),
                text(item.type.label),
                text(names[item.categoryId] ?: ""),
                text(item.note),
                text(item.paymentMethod.label),
                text(item.nature.label),
                amount(usd),
                if (rate > 0) amount(usd.multiply(BigDecimal.valueOf(rate))) else ""
            ).joinToString(separator)
        }
        // La marca BOM permite que Excel lea bien los acentos.
        return "\uFEFF" + (listOf(header) + rows).joinToString("\r\n")
    }
}
