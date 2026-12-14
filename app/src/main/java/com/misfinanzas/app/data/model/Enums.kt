package com.misfinanzas.app.data.model

enum class TransactionType(val label: String) { INCOME("Ingreso"), EXPENSE("Gasto") }

enum class PaymentMethod(val label: String) {
    CASH("Efectivo"), TRANSFER("Transferencia"), CARD("Tarjeta"), MOBILE_PAYMENT("Pago Móvil")
}

enum class Nature(val label: String) { FIXED("Fijo"), VARIABLE("Variable") }

enum class Recurrence(val label: String) {
    NONE("No se repite"), BIWEEKLY("Quincenal"), MONTHLY("Mensual")
}
