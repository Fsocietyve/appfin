package com.misfinanzas.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** rate = unidades de moneda local por 1 USD; 0 significa sin configurar. */
data class CurrencySettings(val symbol: String = "Bs", val rate: Double = 0.0)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _currency = MutableStateFlow(
        CurrencySettings(
            symbol = prefs.getString("symbol", "Bs") ?: "Bs",
            rate = prefs.getString("rate", null)?.toDoubleOrNull() ?: 0.0
        )
    )
    val currency: StateFlow<CurrencySettings> = _currency.asStateFlow()

    fun save(settings: CurrencySettings) {
        prefs.edit()
            .putString("symbol", settings.symbol)
            .putString("rate", settings.rate.toString())
            .apply()
        _currency.value = settings
    }
}
