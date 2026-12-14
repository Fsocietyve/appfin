package com.misfinanzas.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Transaction::class, Category::class, Budget::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        private val defaultCategories = listOf(
            "Alimentación" to 0xFFEF6C00,
            "Vivienda/Servicios" to 0xFF1E88E5,
            "Transporte" to 0xFF8E24AA,
            "Salud" to 0xFFE53935,
            "Familia/Hijos" to 0xFFD81B60,
            "Ocio" to 0xFFFDD835,
            "Ahorro/Inversión" to 0xFF43A047
        )

        /** Se crea una sola vez desde FinanzasApp. */
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "finanzas.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        defaultCategories.forEach { (name, color) ->
                            db.execSQL(
                                "INSERT INTO categories (name, color) VALUES (?, ?)",
                                arrayOf<Any>(name, color)
                            )
                        }
                    }
                })
                .build()
    }
}
