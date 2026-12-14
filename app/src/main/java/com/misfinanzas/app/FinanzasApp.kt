package com.misfinanzas.app

import android.app.Application
import com.misfinanzas.app.data.FinanceRepository
import com.misfinanzas.app.data.SettingsStore
import com.misfinanzas.app.data.local.AppDatabase

/** Contenedor de dependencias manual. */
class FinanzasApp : Application() {
    private val database by lazy { AppDatabase.create(this) }
    val repository by lazy { FinanceRepository(database) }
    val settings by lazy { SettingsStore(this) }
}
