package com.offlinecurrencyconverter.app.ui.settings

import com.offlinecurrencyconverter.app.TestFixtures
import com.offlinecurrencyconverter.app.data.PreferencesManager
import com.offlinecurrencyconverter.app.domain.repository.CurrencyRepository
import com.offlinecurrencyconverter.app.domain.repository.ExchangeRateRepository
import com.offlinecurrencyconverter.app.domain.usecase.SyncExchangeRatesUseCase
import com.offlinecurrencyconverter.app.domain.usecase.SyncHistoricalRatesUseCase
import com.offlinecurrencyconverter.app.worker.SyncScheduler
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private lateinit var exchangeRateRepository: ExchangeRateRepository
    private lateinit var syncExchangeRatesUseCase: SyncExchangeRatesUseCase
    private lateinit var syncHistoricalRatesUseCase: SyncHistoricalRatesUseCase
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var syncScheduler: SyncScheduler
    private lateinit var currencyRepository: CurrencyRepository
    private lateinit var viewModel: SettingsViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        exchangeRateRepository = mockk(relaxed = true)
        syncExchangeRatesUseCase = mockk(relaxed = true)
        syncHistoricalRatesUseCase = mockk(relaxed = true)
        preferencesManager = mockk(relaxed = true)
        syncScheduler = mockk(relaxed = true)
        currencyRepository = mockk(relaxed = true)

        coEvery { exchangeRateRepository.getLastUpdateTime() } returns null
        every { exchangeRateRepository.getOfflineAvailableRates() } returns flowOf(emptyList())
        every { preferencesManager.syncInterval } returns flowOf(24L)
        coEvery { syncExchangeRatesUseCase.forceSync() } returns Result.success(Unit)

        viewModel = SettingsViewModel(
            exchangeRateRepository,
            syncExchangeRatesUseCase,
            syncHistoricalRatesUseCase,
            preferencesManager,
            syncScheduler,
            currencyRepository
        )
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has default values`() = runTest {
        val state = viewModel.uiState.value
        assertEquals(SyncInterval.TWENTY_FOUR_HOURS, state.syncInterval)
        assertNull(state.lastSyncTime)
        assertFalse(state.isSyncing)
        assertNull(state.syncError)
        assertFalse(state.syncSuccess)
    }

    @Test
    fun `onSyncIntervalChange updates interval`() = runTest {
        viewModel.onSyncIntervalChange(SyncInterval.TWELVE_HOURS)

        assertEquals(SyncInterval.TWELVE_HOURS, viewModel.uiState.value.syncInterval)
    }

    @Test
    fun `syncNow triggers sync successfully`() = runTest {
        coEvery { syncExchangeRatesUseCase.forceSync() } returns Result.success(Unit)

        viewModel.syncNow()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.syncSuccess)
        assertNotNull(viewModel.uiState.value.lastSyncTime)
        assertFalse(viewModel.uiState.value.isSyncing)
    }

    @Test
    fun `syncNow handles failure`() = runTest {
        coEvery { syncExchangeRatesUseCase.forceSync() } returns Result.failure(Exception("Network error"))

        viewModel.syncNow()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.syncSuccess)
        assertNotNull(viewModel.uiState.value.syncError)
        assertFalse(viewModel.uiState.value.isSyncing)
    }

    @Test
    fun `syncNow triggers historical sync on success`() = runTest {
        coEvery { syncExchangeRatesUseCase.forceSync() } returns Result.success(Unit)
        coEvery { syncHistoricalRatesUseCase() } returns Result.success(Unit)

        viewModel.syncNow()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { syncHistoricalRatesUseCase() }
    }

    @Test
    fun `syncNow skips historical sync on failure`() = runTest {
        coEvery { syncExchangeRatesUseCase.forceSync() } returns Result.failure(Exception("Network error"))

        viewModel.syncNow()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 0) { syncHistoricalRatesUseCase() }
    }

    @Test
    fun `clearSyncStatus clears error and success`() = runTest {
        coEvery { syncExchangeRatesUseCase.forceSync() } returns Result.failure(Exception("Error"))

        viewModel.syncNow()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.clearSyncStatus()

        assertNull(viewModel.uiState.value.syncError)
        assertFalse(viewModel.uiState.value.syncSuccess)
    }

    @Test
    fun `all sync intervals are available`() = runTest {
        val intervals = SyncInterval.entries

        assertEquals(6, intervals.size)
        assertTrue(intervals.contains(SyncInterval.SIX_HOURS))
        assertTrue(intervals.contains(SyncInterval.TWELVE_HOURS))
        assertTrue(intervals.contains(SyncInterval.TWENTY_FOUR_HOURS))
        assertTrue(intervals.contains(SyncInterval.FORTY_EIGHT_HOURS))
        assertTrue(intervals.contains(SyncInterval.WEEKLY))
        assertTrue(intervals.contains(SyncInterval.MANUAL_ONLY))
    }

    @Test
    fun `onSyncIntervalChange to MANUAL_ONLY cancels periodic sync`() = runTest {
        viewModel.onSyncIntervalChange(SyncInterval.MANUAL_ONLY)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(SyncInterval.MANUAL_ONLY, viewModel.uiState.value.syncInterval)
        verify { syncScheduler.cancelSync() }
    }

    @Test
    fun `onSyncIntervalChange to non-MANUAL_ONLY schedules periodic sync`() = runTest {
        viewModel.onSyncIntervalChange(SyncInterval.TWELVE_HOURS)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(SyncInterval.TWELVE_HOURS, viewModel.uiState.value.syncInterval)
        verify { syncScheduler.schedulePeriodicSync(12L) }
    }

    @Test
    fun `MANUAL_ONLY interval has isManualOnly true`() = runTest {
        assertTrue(SyncInterval.MANUAL_ONLY.isManualOnly)
        assertFalse(SyncInterval.TWENTY_FOUR_HOURS.isManualOnly)
    }

    @Test
    fun `lastSyncTime refreshes when rates arrive after initial load`() = runTest {
        every { exchangeRateRepository.getOfflineAvailableRates() } returns flow {
            emit(emptyList())
            emit(listOf(TestFixtures.createExchangeRate("EUR", "USD", 1.09)))
        }
        coEvery { exchangeRateRepository.getLastUpdateTime() } returnsMany listOf(null, 1788784013136L)

        val vm = SettingsViewModel(
            exchangeRateRepository,
            syncExchangeRatesUseCase,
            syncHistoricalRatesUseCase,
            preferencesManager,
            syncScheduler,
            currencyRepository
        )
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1788784013136L, vm.uiState.value.lastSyncTime)
    }

    @Test
    fun `syncHistoricalNow forces historical sync and reports success`() = runTest {
        coEvery { syncHistoricalRatesUseCase(force = true) } returns Result.success(Unit)

        viewModel.syncHistoricalNow()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { syncHistoricalRatesUseCase(force = true) }
        assertTrue(viewModel.uiState.value.historicalSyncSuccess)
        assertNull(viewModel.uiState.value.historicalSyncError)
        assertFalse(viewModel.uiState.value.isSyncingHistorical)
    }

    @Test
    fun `syncHistoricalNow reports failure`() = runTest {
        coEvery { syncHistoricalRatesUseCase(force = true) } returns Result.failure(Exception("Network error"))

        viewModel.syncHistoricalNow()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.historicalSyncSuccess)
        assertEquals("Network error", viewModel.uiState.value.historicalSyncError)
        assertFalse(viewModel.uiState.value.isSyncingHistorical)
    }

    @Test
    fun `onThemeModeChange saves high contrast mode`() = runTest {
        viewModel.onThemeModeChange("high_contrast")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("high_contrast", viewModel.uiState.value.themeMode)
        coVerify { preferencesManager.saveThemeMode("high_contrast") }
    }

    @Test
    fun `clearSyncStatus clears historical status`() = runTest {
        coEvery { syncHistoricalRatesUseCase(force = true) } returns Result.failure(Exception("Error"))

        viewModel.syncHistoricalNow()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.clearSyncStatus()

        assertNull(viewModel.uiState.value.historicalSyncError)
        assertFalse(viewModel.uiState.value.historicalSyncSuccess)
    }
}
