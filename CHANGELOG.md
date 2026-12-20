# Changelog

## 0.8.4

### Added
- "High Contrast" theme option with dedicated high-contrast light and dark palettes, localized into all supported languages

### Changed
- Dark mode is easier to read: secondary text is brighter and card surfaces are darker, including wallpaper-based (Material You) color schemes

### Fixed
- Cursor no longer jumps when a grouping separator is inserted while typing an amount (for example, typing the fourth digit of `1234`)
- Amount formatting no longer interferes with an active IME composition, which could break input on some keyboards

## 0.8.3

### Added
- Automatic grouping separators while typing amounts (commas for US, dots/points for locales where appropriate)

## 0.8.2

### Fixed
- Currency list now refreshes automatically (on app update, weekly, and whenever a rate sync reports unknown currencies), so added currencies no longer break syncs with "Invalid exchange rate data"
- Refreshing currencies now preserves your favorites and offline selections instead of wiping them
- Rate sync retries once after refreshing currencies if it still encounters an unknown currency

## 0.8.1

### Fixed
- Historical rate downloads no longer fail with "Invalid exchange rate data" when the 90-day window starts on a weekend or holiday — the API back-fills rates from the previous publication day, and those are now accepted and stored instead of rejecting the whole response

## 0.8.0

### Added
- "Sync historical data" button in Settings to retry the historical rate download manually

### Changed
- Much smaller app: code shrinking with R8 is now enabled, cutting the release APK from ~15 MB to ~2.6 MB (installed size from ~70 MB to ~6 MB) with reproducible builds

### Fixed
- Historical exchange-rate data now downloads automatically on a fresh install — background syncs previously failed silently because WorkManager was initialised without the Hilt worker factory
- The rate trend chart now appears as soon as historical data is downloaded, instead of showing "Historical rates unavailable" until the app is restarted
- Fixed a first-launch race that could leave the currency list partially populated and permanently block rate syncs

## 0.7.0

### Added
- Opening the app now focuses the amount field and opens the keyboard so you can start typing immediately
- Clearing the amount keeps the field focused and opens the keyboard, ready for your next entry

### Changed
- The amount field no longer defaults to `1` — it starts empty on a fresh install, while a previously entered amount is still restored after restart

## 0.6.0

### Added
- Localized F-Droid store listings: title, short, and full descriptions in 13 languages including Brazilian Portuguese

### Changed
- Upgraded build system: Gradle 9.6 and Android Gradle Plugin 9.4 (Kotlin built into AGP)
- Migrated dependencies to a Gradle version catalog
- Raised compile and target SDK to 37 (Android 16)
- Upgraded Compose to BOM 2026.06.01, lifecycle, navigation, activity-compose, Room, Hilt, WorkManager, DataStore, coroutines, Retrofit 3 and OkHttp 5.5, plus all test dependencies
- Fixed locale-aware formatting: chart labels, conversion results, and last-sync time now respect the device locale

### Fixed
- Clearing the amount no longer hides the favorites list — favorite rows stay visible with a dash placeholder until you enter a new amount
- Conversion card now has stable geometry: long amounts and wider text no longer shift the favorites list, and clearing the input no longer makes the UI jump

## 0.5.0

### Added
- Theme toggle in Settings: choose between System, Light, or Dark mode
- Sync status feedback: error and success messages shown after manual sync

### Changed
- Widget now uses Hilt singleton database instead of creating a new Room instance on every update
- Widget updates use explicit AppWidgetManager calls instead of implicit broadcasts
- Widget validates broadcast sender package
- HTTP logging disabled in release builds (was always logging BODY)
- Currency picker sheet uses full screen height instead of fixed 500dp
- Recent conversions use batch currency query instead of N+1 per-item queries

### Fixed
- Removed unused CurrencyFormatter duplicate

## 0.4.0

### Added
- Favorite currencies: star your most-used currencies for quick access
- Multi-currency view: see conversions to all your favorites at once
- Default favorites (USD, EUR, GBP, JPY, CNY) pre-selected on first install
- 90-day rate trend charts with gradient fill, cubic curves, dashed grid lines, and trend-based colors
- Touch-interactive charts: long-press for crosshair tooltip with date and rate
- Rate chart summary: current rate, change %, high, and low displayed inline below chart
- Date range tabs (7D / 30D / 90D) with persisted selection across restarts
- Historical chart toggle: enable/disable rate charts in settings (on by default)
- Home screen widget with Material You dynamic colors (Android 12+)
- Widget cross-rate computation: shows correct rate for any source/target pair
- Widget auto-updates after background sync and currency changes in the app
- Sync status badge: colored indicator shows how fresh your rates are
- Amount persistence: input amount survives app restarts (defaults to 1)
- Amount clear button
- Manual sync option: disable automatic background sync in settings
- Pull-to-refresh and Sync Now always work regardless of sync setting
- Settings page with back navigation (no bottom nav bar)
- Favorites management in Settings screen
- Copy button inline with converted amount
- Auto-sync on first install and app version update (no redundant syncs on every launch)

### Changed
- Charts now fetch 90 days of data (was 30) with UI-level filtering
- Initial amount defaults to 1 instead of empty
- Historical rates chart enabled by default for new installs
- Widget rate display rounded to 2 decimal places

## 0.3.0

### Added
- "Manual Only" sync option to disable automatic background sync
- App launch no longer syncs when set to manual only
- Pull-to-refresh and Sync Now button always work regardless of sync setting

## 0.2.0

### Added
- Privacy-first design: no accounts, no tracking, no analytics
- Multi-language support: 13 languages (ar, de, es, fr, hi, it, ja, ko, nl, pl, pt, ru, zh)
- F-Droid metadata and fastlane store listing

### Changed
- Removed unnecessary runtime permissions

## 0.1.0

### Added
- Offline currency conversion for 160+ ECB reference rates
- Material Design 3 UI with dynamic theming
- Background rate sync via WorkManager
- Copy conversion result to clipboard
- Country flag icons bundled with the app
