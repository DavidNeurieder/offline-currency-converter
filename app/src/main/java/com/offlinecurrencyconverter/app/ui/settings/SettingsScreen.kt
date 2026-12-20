package com.offlinecurrencyconverter.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.offlinecurrencyconverter.app.BuildConfig
import com.offlinecurrencyconverter.app.R
import com.offlinecurrencyconverter.app.ui.components.CurrencyPickerBottomSheet
import java.text.SimpleDateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencies by viewModel.currencies.collectAsState()
    var showFavoritesPicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.syncError, uiState.syncSuccess, uiState.historicalSyncError, uiState.historicalSyncSuccess) {
        if (uiState.syncError != null || uiState.syncSuccess ||
            uiState.historicalSyncError != null || uiState.historicalSyncSuccess
        ) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearSyncStatus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.nav_convert)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("settings_header")
                    )
                }
            }
            item {
                SyncSection(
                    syncInterval = uiState.syncInterval,
                    onSyncIntervalChange = viewModel::onSyncIntervalChange,
                    lastSyncTime = uiState.lastSyncTime,
                    isSyncing = uiState.isSyncing,
                    onSyncNow = viewModel::syncNow,
                    syncError = uiState.syncError,
                    syncSuccess = uiState.syncSuccess
                )
            }

            item {
                MultiCurrencySection(
                    multiCurrencyView = uiState.multiCurrencyView,
                    onMultiCurrencyViewToggle = viewModel::onMultiCurrencyViewToggle
                )
            }

            item {
                HistoricalRatesChartSection(
                    historicalRatesChart = uiState.historicalRatesChart,
                    onHistoricalRatesChartToggle = viewModel::onHistoricalRatesChartToggle,
                    isSyncingHistorical = uiState.isSyncingHistorical,
                    onSyncHistoricalNow = viewModel::syncHistoricalNow,
                    historicalSyncError = uiState.historicalSyncError,
                    historicalSyncSuccess = uiState.historicalSyncSuccess
                )
            }

            item {
                ThemeSection(
                    themeMode = uiState.themeMode,
                    onThemeModeChange = viewModel::onThemeModeChange
                )
            }

            item {
                FavoritesSection(
                    favoritesCount = currencies.count { it.isFavorite },
                    onClick = { showFavoritesPicker = true }
                )
            }

            item {
                AboutSection()
            }
        }
    }

    CurrencyPickerBottomSheet(
        isVisible = showFavoritesPicker,
        currencies = currencies,
        selectedCurrency = null,
        recentCurrencies = emptyList(),
        onCurrencySelected = { showFavoritesPicker = false },
        onDismiss = { showFavoritesPicker = false },
        onFavoriteToggle = viewModel::onFavoriteToggle
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SyncSection(
    syncInterval: SyncInterval,
    onSyncIntervalChange: (SyncInterval) -> Unit,
    lastSyncTime: Long?,
    isSyncing: Boolean,
    onSyncNow: () -> Unit,
    syncError: String? = null,
    syncSuccess: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CloudSync,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.padding(8.dp))
                Text(
                    text = stringResource(R.string.exchange_rate_sync),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("exchange_rate_sync")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.about_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = getSyncIntervalDisplayName(syncInterval),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.sync_interval)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth()
                        .testTag("sync_interval_dropdown")
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    SyncInterval.entries.forEach { interval ->
                        DropdownMenuItem(
                            text = { Text(getSyncIntervalDisplayName(interval)) },
                            onClick = {
                                onSyncIntervalChange(interval)
                                expanded = false
                            },
                            modifier = Modifier.testTag("dropdown_item_${interval.name.lowercase()}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val syncStatus = formatSyncStatus(lastSyncTime)
            Text(
                text = syncStatus,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSyncNow,
                enabled = !isSyncing,
                modifier = Modifier.fillMaxWidth().testTag("sync_now_button")
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 8.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                Text(if (isSyncing) stringResource(R.string.syncing) else stringResource(R.string.sync_now))
            }

            if (syncError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = syncError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("sync_error")
                )
            }

            if (syncSuccess) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.sync_completed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("sync_success")
                )
            }
        }
    }
}

@Composable
private fun MultiCurrencySection(
    multiCurrencyView: Boolean,
    onMultiCurrencyViewToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.multi_currency_view),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("multi_currency_view_toggle")
                )
                Text(
                    text = stringResource(R.string.multi_currency_view_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = multiCurrencyView,
                onCheckedChange = onMultiCurrencyViewToggle,
                modifier = Modifier.testTag("multi_currency_switch")
            )
        }
    }
}

@Composable
private fun HistoricalRatesChartSection(
    historicalRatesChart: Boolean,
    onHistoricalRatesChartToggle: (Boolean) -> Unit,
    isSyncingHistorical: Boolean,
    onSyncHistoricalNow: () -> Unit,
    historicalSyncError: String?,
    historicalSyncSuccess: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.historical_rates_chart),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("historical_rates_chart_toggle")
                    )
                    Text(
                        text = stringResource(R.string.historical_rates_chart_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = historicalRatesChart,
                    onCheckedChange = onHistoricalRatesChartToggle,
                    modifier = Modifier.testTag("historical_rates_chart_switch")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSyncHistoricalNow,
                enabled = !isSyncingHistorical,
                modifier = Modifier.fillMaxWidth().testTag("sync_historical_button")
            ) {
                if (isSyncingHistorical) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 8.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                Text(
                    if (isSyncingHistorical) {
                        stringResource(R.string.syncing_historical_data)
                    } else {
                        stringResource(R.string.sync_historical_data)
                    }
                )
            }

            if (historicalSyncError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.historical_sync_failed, historicalSyncError),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("historical_sync_error")
                )
            }

            if (historicalSyncSuccess) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.historical_sync_completed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("historical_sync_success")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSection(
    themeMode: String,
    onThemeModeChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.padding(8.dp))
                Text(
                    text = stringResource(R.string.theme),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("theme_section")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = getThemeModeDisplayName(themeMode),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.theme)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth()
                        .testTag("theme_dropdown")
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    listOf("system", "light", "dark", "high_contrast").forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(getThemeModeDisplayName(mode)) },
                            onClick = {
                                onThemeModeChange(mode)
                                expanded = false
                            },
                            modifier = Modifier.testTag("theme_item_${mode}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun getThemeModeDisplayName(mode: String): String {
    return when (mode) {
        "light" -> stringResource(R.string.theme_light)
        "dark" -> stringResource(R.string.theme_dark)
        "high_contrast" -> stringResource(R.string.theme_high_contrast)
        else -> stringResource(R.string.theme_system)
    }
}

@Composable
private fun FavoritesSection(
    favoritesCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.favorite_currencies),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("favorites_section")
                )
                Text(
                    text = stringResource(R.string.favorite_currencies_description, favoritesCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun formatSyncStatus(lastSyncTime: Long?): String {
    return when {
        lastSyncTime == null -> stringResource(R.string.never_synced)
        else -> {
            val now = System.currentTimeMillis()
            val diff = now - lastSyncTime
            val dateStr = SimpleDateFormat("MMM dd, HH:mm", LocalLocale.current.platformLocale).format(Date(lastSyncTime))
            
            when {
                diff < 60_000 -> stringResource(R.string.last_synced_just_now)
                diff < 3600_000 -> stringResource(R.string.last_synced_minutes, (diff / 60_000).toInt())
                else -> stringResource(R.string.last_synced_date, dateStr)
            }
        }
    }
}

@Composable
private fun getSyncIntervalDisplayName(interval: SyncInterval): String {
    return when (interval) {
        SyncInterval.SIX_HOURS -> stringResource(R.string.sync_interval_6_hours)
        SyncInterval.TWELVE_HOURS -> stringResource(R.string.sync_interval_12_hours)
        SyncInterval.TWENTY_FOUR_HOURS -> stringResource(R.string.sync_interval_24_hours)
        SyncInterval.FORTY_EIGHT_HOURS -> stringResource(R.string.sync_interval_48_hours)
        SyncInterval.WEEKLY -> stringResource(R.string.sync_interval_weekly)
        SyncInterval.MANUAL_ONLY -> stringResource(R.string.sync_interval_manual_only)
    }
}

@Composable
private fun AboutSection() {
    val uriHandler = LocalUriHandler.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.padding(8.dp))
                Text(
                    text = stringResource(R.string.about),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("about_section")
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(R.string.version_format, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                Text(
                    text = stringResource(R.string.author_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.author_name),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row {
                Text(
                    text = stringResource(R.string.website_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.github_label),
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDecoration = TextDecoration.Underline
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        uriHandler.openUri("https://github.com/DavidNeurieder/offline-currency-converter")
                    }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.flags_attribution),
                style = MaterialTheme.typography.bodySmall.copy(
                    textDecoration = TextDecoration.Underline
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable {
                    uriHandler.openUri("https://flagpedia.net")
                }
            )
        }
    }
}
