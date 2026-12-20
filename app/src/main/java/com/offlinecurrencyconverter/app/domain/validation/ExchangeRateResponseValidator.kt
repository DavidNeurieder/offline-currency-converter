package com.offlinecurrencyconverter.app.domain.validation

import com.offlinecurrencyconverter.app.data.remote.dto.ExchangeRateItem
import com.offlinecurrencyconverter.app.domain.model.SyncError
import com.offlinecurrencyconverter.app.domain.model.SyncErrorException
import com.offlinecurrencyconverter.app.domain.model.isValidExchangeRate
import com.offlinecurrencyconverter.app.domain.repository.CurrencyRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeParseException
import javax.inject.Inject
import javax.inject.Named

class ExchangeRateResponseValidator @Inject constructor(
    private val currencyRepository: CurrencyRepository,
    @Named("minHistoricalRecords") private val minHistoricalRecords: Int
) {

    suspend fun validateLatest(
        rates: List<ExchangeRateItem>,
        requestedBase: String,
        requestedTargets: List<String>
    ): Result<Unit> {
        val supportedCurrencies = supportedCurrencies()
        if (supportedCurrencies.isEmpty()) {
            return Result.failure(SyncErrorException(SyncError.InvalidResponse))
        }
        if (requestedBase !in supportedCurrencies) {
            return Result.failure(SyncErrorException(SyncError.InvalidResponse))
        }
        if (rates.isEmpty()) {
            return Result.failure(SyncErrorException(SyncError.EmptyResponse))
        }

        val invalidItems = rates.filterNot { item ->
            item.base == requestedBase &&
                item.quote in supportedCurrencies &&
                item.rate.isValidExchangeRate()
        }
        if (invalidItems.isNotEmpty()) {
            return Result.failure(SyncErrorException(SyncError.InvalidResponse))
        }

        val duplicateKeys = rates.groupBy { it.base to it.quote }.any { it.value.size > 1 }
        if (duplicateKeys) {
            return Result.failure(SyncErrorException(SyncError.InvalidResponse))
        }

        if (requestedTargets.isNotEmpty()) {
            val returnedQuotes = rates.map { it.quote }.toSet()
            val requestedQuotes = requestedTargets.toSet()
            if (!returnedQuotes.containsAll(requestedQuotes)) {
                return Result.failure(SyncErrorException(SyncError.IncompleteResponse))
            }
        }

        return Result.success(Unit)
    }

    suspend fun validateHistorical(
        rates: List<ExchangeRateItem>,
        requestedBase: String,
        startDate: String,
        endDate: String
    ): Result<Unit> {
        val supportedCurrencies = supportedCurrencies()
        if (supportedCurrencies.isEmpty()) {
            return Result.failure(SyncErrorException(SyncError.InvalidResponse))
        }
        if (requestedBase !in supportedCurrencies) {
            return Result.failure(SyncErrorException(SyncError.InvalidResponse))
        }
        if (rates.isEmpty()) {
            return Result.failure(SyncErrorException(SyncError.EmptyResponse))
        }

        val start: LocalDate
        val end: LocalDate
        try {
            start = LocalDate.parse(startDate)
            end = LocalDate.parse(endDate)
        } catch (e: DateTimeParseException) {
            return Result.failure(SyncErrorException(SyncError.InvalidResponse))
        }

        val invalidItems = rates.filterNot { item ->
            item.base == requestedBase &&
                item.quote in supportedCurrencies &&
                item.rate.isValidExchangeRate() &&
                isParseableDate(item.date)
        }
        if (invalidItems.isNotEmpty()) {
            return Result.failure(SyncErrorException(SyncError.InvalidResponse))
        }

        val duplicateKeys = rates
            .groupBy { Triple(it.base, it.quote, it.date) }
            .any { it.value.size > 1 }
        if (duplicateKeys) {
            return Result.failure(SyncErrorException(SyncError.InvalidResponse))
        }

        // The API legitimately back-fills the last publication day when the
        // requested window starts on a non-business day, so rows dated before
        // start are valid data rather than a malformed response. They are still
        // stored, but only observations inside the window count as coverage.
        val inWindowCount = rates.count { isWithinWindow(it.date, start, end) }
        if (inWindowCount < minHistoricalRecords) {
            return Result.failure(SyncErrorException(SyncError.IncompleteResponse))
        }

        return Result.success(Unit)
    }

    /**
     * Drops rates for assets the app does not support. The API returns crypto and
     * metal quotes alongside fiat currencies, but only persisted currencies are
     * convertible, so those rates must be ignored rather than rejected.
     */
    suspend fun filterSupportedCurrencies(rates: List<ExchangeRateItem>): List<ExchangeRateItem> {
        val supportedCurrencies = supportedCurrencies()
        if (supportedCurrencies.isEmpty()) return rates
        return rates.filter { it.quote in supportedCurrencies }
    }

    private suspend fun supportedCurrencies(): Set<String> {
        return currencyRepository.getAllCurrencies().first().map { it.code }.toSet()
    }

    private fun isParseableDate(date: String): Boolean {
        return try {
            LocalDate.parse(date)
            true
        } catch (e: DateTimeParseException) {
            false
        }
    }

    private fun isWithinWindow(date: String, start: LocalDate, end: LocalDate): Boolean {
        return try {
            val parsed = LocalDate.parse(date)
            !parsed.isBefore(start) && !parsed.isAfter(end)
        } catch (e: DateTimeParseException) {
            false
        }
    }

    companion object {
        const val DEFAULT_MIN_HISTORICAL_RECORDS = 30
    }
}