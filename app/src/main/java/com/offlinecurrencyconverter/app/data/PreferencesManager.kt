package com.offlinecurrencyconverter.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.offlinecurrencyconverter.app.widget.CurrencyWidgetProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "currency_prefs")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    private object Keys {
        val SOURCE_CURRENCY = stringPreferencesKey("source_currency")
        val TARGET_CURRENCY = stringPreferencesKey("target_currency")
        val SYNC_INTERVAL = longPreferencesKey("sync_interval")
        val CURRENCIES_INITIALIZED = booleanPreferencesKey("currencies_initialized")
        val CURRENCIES_LAST_REFRESHED = longPreferencesKey("currencies_last_refreshed")
        val RECENT_CURRENCIES = stringPreferencesKey("recent_currencies")
        val MULTI_CURRENCY_VIEW = booleanPreferencesKey("multi_currency_view")
        val HISTORICAL_RATES_CHART = booleanPreferencesKey("historical_rates_chart")
        val FAVORITES_INITIALIZED = booleanPreferencesKey("favorites_initialized")
        val AMOUNT = stringPreferencesKey("amount")
        val CHART_DATE_RANGE = intPreferencesKey("chart_date_range")
        val LAST_INSTALLED_VERSION = intPreferencesKey("last_installed_version")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CURRENCY_LIST_VERSION = intPreferencesKey("currency_list_version")
    }

    companion object {
        const val MAX_RECENT_CURRENCIES = 5
    }

    val sourceCurrency: Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.SOURCE_CURRENCY]
    }

    val targetCurrency: Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.TARGET_CURRENCY]
    }

    val syncInterval: Flow<Long> = dataStore.data.map { prefs ->
        prefs[Keys.SYNC_INTERVAL] ?: 24L
    }

    val currenciesInitialized: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.CURRENCIES_INITIALIZED] ?: false
    }

    val currenciesLastRefreshed: Flow<Long> = dataStore.data.map { prefs ->
        prefs[Keys.CURRENCIES_LAST_REFRESHED] ?: 0L
    }

    val recentCurrencies: Flow<List<String>> = dataStore.data.map { prefs ->
        prefs[Keys.RECENT_CURRENCIES]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
    }

    val multiCurrencyView: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.MULTI_CURRENCY_VIEW] ?: true
    }

    val historicalRatesChart: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.HISTORICAL_RATES_CHART] ?: true
    }

    val favoritesInitialized: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.FAVORITES_INITIALIZED] ?: false
    }

    val amount: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.AMOUNT] ?: ""
    }

    val chartDateRange: Flow<Int> = dataStore.data.map { prefs ->
        prefs[Keys.CHART_DATE_RANGE] ?: 30
    }

    val lastInstalledVersion: Flow<Int> = dataStore.data.map { prefs ->
        prefs[Keys.LAST_INSTALLED_VERSION] ?: 0
    }

    val themeMode: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.THEME_MODE] ?: "system"
    }

    val currencyListVersion: Flow<Int> = dataStore.data.map { prefs ->
        prefs[Keys.CURRENCY_LIST_VERSION] ?: 0
    }

    suspend fun saveSourceCurrency(code: String) {
        dataStore.edit { prefs ->
            prefs[Keys.SOURCE_CURRENCY] = code
        }
        updateWidget()
    }

    suspend fun saveTargetCurrency(code: String) {
        dataStore.edit { prefs ->
            prefs[Keys.TARGET_CURRENCY] = code
        }
        updateWidget()
    }

    suspend fun saveSyncInterval(hours: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.SYNC_INTERVAL] = hours
        }
    }

    suspend fun setCurrenciesInitialized(initialized: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.CURRENCIES_INITIALIZED] = initialized
        }
    }

    suspend fun setCurrenciesLastRefreshed(timestamp: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.CURRENCIES_LAST_REFRESHED] = timestamp
        }
    }

    suspend fun addRecentCurrency(code: String) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_CURRENCIES]?.split(",")?.filter { it.isNotBlank() }?.toMutableList() ?: mutableListOf()
            current.remove(code)
            current.add(0, code)
            val trimmed = current.take(MAX_RECENT_CURRENCIES)
            prefs[Keys.RECENT_CURRENCIES] = trimmed.joinToString(",")
        }
    }

    suspend fun saveMultiCurrencyView(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.MULTI_CURRENCY_VIEW] = enabled
        }
    }

    suspend fun saveHistoricalRatesChart(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.HISTORICAL_RATES_CHART] = enabled
        }
    }

    suspend fun saveFavoritesInitialized(initialized: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.FAVORITES_INITIALIZED] = initialized
        }
    }

    suspend fun saveAmount(amount: String) {
        dataStore.edit { prefs ->
            prefs[Keys.AMOUNT] = amount
        }
    }

    suspend fun saveChartDateRange(days: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.CHART_DATE_RANGE] = days
        }
    }

    suspend fun saveLastInstalledVersion(version: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_INSTALLED_VERSION] = version
        }
    }

    suspend fun saveThemeMode(mode: String) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode
        }
    }

    suspend fun saveCurrencyListVersion(version: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_LIST_VERSION] = version
        }
    }

    private fun updateWidget() {
        CurrencyWidgetProvider.updateAllWidgets(context)
    }
}
