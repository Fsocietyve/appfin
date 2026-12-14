package com.misfinanzas.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.misfinanzas.app.data.model.Nature
import com.misfinanzas.app.data.model.PaymentMethod
import com.misfinanzas.app.data.model.Recurrence
import com.misfinanzas.app.data.model.TransactionType

/** Montos en centavos de USD para evitar errores de redondeo. Fechas como epochDay. */
@Entity(
    tableName = "transactions",
    foreignKeys = [ForeignKey(
        entity = Category::class,
        parentColumns = ["id"],
        childColumns = ["categoryId"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("categoryId"), Index("date")]
)
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amountCents: Long,
    val categoryId: Long? = null,
    val note: String = "",
    val date: Long,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val nature: Nature = Nature.VARIABLE,
    val recurrence: Recurrence = Recurrence.NONE,
    val nextDate: Long? = null
)
