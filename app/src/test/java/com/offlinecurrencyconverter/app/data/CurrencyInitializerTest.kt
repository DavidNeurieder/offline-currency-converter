package com.offlinecurrencyconverter.app.data

import com.offlinecurrencyconverter.app.domain.model.Currency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CurrencyInitializerTest {

    private lateinit var currencyRepository: MockCurrencyRepository
    private lateinit var preferencesManager: MockPreferencesManager
    private lateinit var initializer: TestableCurrencyInitializer

    @Before
    fun setup() {
        currencyRepository = MockCurrencyRepository()
        preferencesManager = MockPreferencesManager()
        initializer = TestableCurrencyInitializer(currencyRepository, preferencesManager)
    }

    @Test
    fun `initializeIfNeeded first time fetches currencies`() = runBlocking {
        preferencesManager.currenciesInitializedValue = false
        currencyRepository.hasCurrenciesValue = false
        currencyRepository.fetchResult = Result.success(Unit)

        val result = initializer.initializeIfNeeded()

        assertTrue(result.isSuccess)
        assertEquals(1, currencyRepository.fetchCallCount)
        assertTrue(preferencesManager.setCurrenciesInitializedCalled)
    }

    @Test
    fun `initializeIfNeeded already initialized returns success`() = runBlocking {
        preferencesManager.currenciesInitializedValue = true
        currencyRepository.hasCurrenciesValue = true
        preferencesManager.favoritesInitializedValue = true

        val result = initializer.initializeIfNeeded()

        assertTrue(result.isSuccess)
        assertEquals(0, currencyRepository.fetchCallCount)
    }

    @Test
    fun `initializeIfNeeded refreshes when currency list version is outdated`() = runBlocking {
        preferencesManager.currenciesInitializedValue = true
        currencyRepository.hasCurrenciesValue = true
        preferencesManager.favoritesInitializedValue = true
        preferencesManager.currencyListVersionValue = 0
        currencyRepository.fetchResult = Result.success(Unit)

        val result = initializer.initializeIfNeeded()

        assertTrue(result.isSuccess)
        assertEquals(1, currencyRepository.fetchCallCount)
        assertTrue(preferencesManager.saveCurrencyListVersionCalled)
        assertEquals(
            TestableCurrencyInitializer.CURRENCY_LIST_VERSION,
            preferencesManager.currencyListVersionValue
        )
    }

    @Test
    fun `initializeIfNeeded does not save list version when fetch fails`() = runBlocking {
        preferencesManager.currenciesInitializedValue = true
        currencyRepository.hasCurrenciesValue = true
        preferencesManager.favoritesInitializedValue = true
        preferencesManager.currencyListVersionValue = 0
        currencyRepository.fetchResult = Result.failure(Exception("Network error"))

        val result = initializer.initializeIfNeeded()

        assertTrue(result.isFailure)
        assertEquals(false, preferencesManager.saveCurrencyListVersionCalled)
        assertEquals(0, preferencesManager.currencyListVersionValue)
    }

    @Test
    fun `initializeIfNeeded no currencies in DB fetches currencies`() = runBlocking {
        preferencesManager.currenciesInitializedValue = true
        currencyRepository.hasCurrenciesValue = false
        currencyRepository.fetchResult = Result.success(Unit)

        val result = initializer.initializeIfNeeded()

        assertTrue(result.isSuccess)
        assertEquals(1, currencyRepository.fetchCallCount)
    }

    @Test
    fun `initializeIfNeeded fetch fails returns failure`() = runBlocking {
        preferencesManager.currenciesInitializedValue = false
        currencyRepository.hasCurrenciesValue = false
        currencyRepository.fetchResult = Result.failure(Exception("Network error"))

        val result = initializer.initializeIfNeeded()

        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `initializeIfNeeded seeds default favorites on first init`() = runBlocking {
        preferencesManager.currenciesInitializedValue = false
        currencyRepository.hasCurrenciesValue = false
        currencyRepository.fetchResult = Result.success(Unit)
        preferencesManager.favoritesInitializedValue = false

        initializer.initializeIfNeeded()

        val expectedFavorites = listOf("USD", "EUR", "GBP", "JPY", "CNY")
        assertEquals(expectedFavorites, currencyRepository.favoriteUpdates.map { it.first })
        assertTrue(currencyRepository.favoriteUpdates.all { it.second })
        assertTrue(preferencesManager.saveFavoritesInitializedCalled)
    }

    @Test
    fun `initializeIfNeeded does not re-seed favorites if already initialized`() = runBlocking {
        preferencesManager.currenciesInitializedValue = false
        currencyRepository.hasCurrenciesValue = false
        currencyRepository.fetchResult = Result.success(Unit)
        preferencesManager.favoritesInitializedValue = true

        initializer.initializeIfNeeded()

        assertEquals(0, currencyRepository.favoriteUpdates.size)
    }

    @Test
    fun `initializeIfNeeded does not seed favorites when fetch fails`() = runBlocking {
        preferencesManager.currenciesInitializedValue = false
        currencyRepository.hasCurrenciesValue = false
        currencyRepository.fetchResult = Result.failure(Exception("Network error"))
        preferencesManager.favoritesInitializedValue = false

        initializer.initializeIfNeeded()

        assertEquals(0, currencyRepository.favoriteUpdates.size)
    }

    @Test
    fun `initializeIfNeeded seeds favorites for existing user who updated app`() = runBlocking {
        preferencesManager.currenciesInitializedValue = true
        currencyRepository.hasCurrenciesValue = true
        preferencesManager.favoritesInitializedValue = false

        val result = initializer.initializeIfNeeded()

        assertTrue(result.isSuccess)
        assertEquals(0, currencyRepository.fetchCallCount)
        val expectedFavorites = listOf("USD", "EUR", "GBP", "JPY", "CNY")
        assertEquals(expectedFavorites, currencyRepository.favoriteUpdates.map { it.first })
        assertTrue(currencyRepository.favoriteUpdates.all { it.second })
        assertTrue(preferencesManager.saveFavoritesInitializedCalled)
    }

    @Test
    fun `initializeIfNeeded does not seed when no currencies and fetch fails`() = runBlocking {
        preferencesManager.currenciesInitializedValue = false
        currencyRepository.hasCurrenciesValue = false
        currencyRepository.fetchResult = Result.failure(Exception("Network error"))
        preferencesManager.favoritesInitializedValue = false

        initializer.initializeIfNeeded()

        assertEquals(0, currencyRepository.favoriteUpdates.size)
    }

    private class MockPreferencesManager {
        var currenciesInitializedValue: Boolean = false
        var favoritesInitializedValue: Boolean = false
        var currencyListVersionValue: Int = TestableCurrencyInitializer.CURRENCY_LIST_VERSION
        var setCurrenciesInitializedCalled = false
        var saveFavoritesInitializedCalled = false
        var saveCurrencyListVersionCalled = false

        val currenciesInitialized: Flow<Boolean> = flowOf(false)
        val favoritesInitialized: Flow<Boolean> = flowOf(false)

        suspend fun setCurrenciesInitialized(initialized: Boolean) {
            setCurrenciesInitializedCalled = true
        }

        suspend fun saveFavoritesInitialized(initialized: Boolean) {
            saveFavoritesInitializedCalled = true
        }

        suspend fun saveCurrencyListVersion(version: Int) {
            saveCurrencyListVersionCalled = true
            currencyListVersionValue = version
        }

        fun getInitializedValue(): Boolean = currenciesInitializedValue
        fun isFavoritesInitialized(): Boolean = favoritesInitializedValue
        fun getCurrencyListVersion(): Int = currencyListVersionValue
    }

    private class MockCurrencyRepository {
        var hasCurrenciesValue: Boolean = false
        var fetchResult: Result<Unit> = Result.success(Unit)
        var fetchCallCount = 0
        val favoriteUpdates = mutableListOf<Pair<String, Boolean>>()

        fun getAllCurrencies(): Flow<List<Currency>> = flowOf(emptyList())

        fun getSelectedCurrencies(): Flow<List<Currency>> = flowOf(emptyList())

        suspend fun getCurrencyByCode(code: String): Currency? = null

        suspend fun updateCurrencySelection(code: String, selected: Boolean) {}

        suspend fun initializeCurrencies(currencies: List<Currency>) {}

        suspend fun clearAllCurrencies() {}

        suspend fun fetchAndSaveCurrenciesFromApi(): Result<Unit> {
            fetchCallCount++
            if (fetchResult.isSuccess) {
                hasCurrenciesValue = true
            }
            return fetchResult
        }

        suspend fun hasCurrencies(): Boolean = hasCurrenciesValue

        suspend fun updateFavorite(code: String, isFavorite: Boolean) {
            favoriteUpdates.add(code to isFavorite)
        }
    }

    private class TestableCurrencyInitializer(
        private val currencyRepository: MockCurrencyRepository,
        private val preferencesManager: MockPreferencesManager
    ) {
        companion object {
            const val CURRENCY_LIST_VERSION = 1
        }

        suspend fun initializeIfNeeded(): Result<Unit> {
            val isInitialized = preferencesManager.getInitializedValue()
            val hasCurrencies = currencyRepository.hasCurrencies()
            val listVersion = preferencesManager.getCurrencyListVersion()

            if (!isInitialized || !hasCurrencies || listVersion < CURRENCY_LIST_VERSION) {
                val result = currencyRepository.fetchAndSaveCurrenciesFromApi()
                if (result.isSuccess) {
                    preferencesManager.setCurrenciesInitialized(true)
                    preferencesManager.saveCurrencyListVersion(CURRENCY_LIST_VERSION)
                }
                seedDefaultFavoritesIfNeeded()
                return result
            }

            seedDefaultFavoritesIfNeeded()
            return Result.success(Unit)
        }

        private suspend fun seedDefaultFavoritesIfNeeded() {
            val favoritesInitialized = preferencesManager.isFavoritesInitialized()
            if (favoritesInitialized) return

            val hasCurrencies = currencyRepository.hasCurrencies()
            if (!hasCurrencies) return

            for (code in CurrencyInitializer.DEFAULT_FAVORITES) {
                currencyRepository.updateFavorite(code, true)
            }
            preferencesManager.saveFavoritesInitialized(true)
        }
    }
}
