# Offline Currency Converter

**Version:** 0.8.4

[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
     alt="Get it on F-Droid"
     height="80">](https://f-droid.org/packages/com.offlinecurrencyconverter.app/)

A privacy-focused currency converter for Android that works completely offline. No account, no tracking, no analytics — just exchange rates in your pocket.

## How It Works

The app fetches exchange rates from the free [Frankfurter API](https://frankfurter.app) (powered by the European Central Bank) and stores them locally using Room. Once synced, all conversions happen entirely offline. You can configure the sync interval in settings (6h, 12h, 24h, 48h, weekly, or manual only), and a background WorkManager job keeps rates up to date.

## Features

- **100% offline** — no internet required after initial sync
- **Tiny download** — R8 code shrinking keeps the release APK under 3 MB
- **160+ currencies** — all ECB reference rates
- **Favorites** — star your most-used currencies for quick access
- **Multi-currency view** — see conversions to all your favorites at once; favorites stay visible when the amount is cleared
- **Stable layout** — the conversion card reserves a fixed result area, so the screen never jumps while typing, clearing, or converting, even with long values or larger font scales
- **Rate trend charts** — 90-day historical charts with gradient fill, cubic curves, and trend colors
- **History on first launch** — historical rates download automatically on install and the chart fills in as soon as they arrive
- **Interactive charts** — long-press for crosshair tooltip with date and rate
- **Date range tabs** — switch between 7D, 30D, and 90D views (persisted across restarts)
- **Home screen widget** — Material You dynamic colors, works with any currency pair
- **Sync status** — colored badge shows how fresh your rates are
- **Copy result** — tap to copy any conversion to clipboard
- **Pull-to-refresh** — manually trigger a rate sync from the convert screen
- **Amount persistence** — your input survives app restarts (starts empty on a fresh install)
- **Start typing instantly** — the amount field is focused and the keyboard opens when the app starts
- **Clear and type** — clearing the amount keeps the field focused and opens the keyboard for immediate entry
- **Automatic separators** — amounts are grouped automatically as you type (commas for US, dots/points for locales where appropriate)
- **Auto-sync** — rates sync on first install and app updates, not on every launch
- **Bundled flags** — country flags are built into the app, no network loading
- **Material Design 3** — modern UI with dynamic theming
- **High contrast theme** — optional high-contrast light and dark themes with brighter text and darker cards
- **Privacy first** — no accounts, no tracking, no network permissions at runtime

## Screenshots

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="180" alt="Screenshot 1"> <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="180" alt="Screenshot 2"> <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="180" alt="Screenshot 3"> 

## Building

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease
```

The release APK will be at `app/build/outputs/apk/release/app-release.apk`

> **Note for F-Droid:** This project follows the [F-Droid Reproducible Builds](https://f-droid.org/en/docs/Reproducible_Builds/) guidelines. The release build is minified and optimized with R8 (`isMinifyEnabled = true`), and reproducibility is verified locally by building twice from a clean state and comparing the APKs byte-for-byte — both builds currently produce an identical SHA-256.

## Permissions

The app declares the following permissions:
- `INTERNET` and `ACCESS_NETWORK_STATE` — used only by WorkManager for background exchange rate sync
- `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `FOREGROUND_SERVICE` — used by WorkManager to schedule syncs after reboot

No data leaves your device during conversion; only rate syncs contact the Frankfurter API.

## Privacy

- **Conversions:** performed locally on device
- **Exchange rates:** downloaded from [Frankfurter](https://frankfurter.app) (ECB data)
- **User-entered amounts:** stored locally only
- **Network:** no conversion request is ever sent; the only outbound traffic is periodic rate syncs
- **Backup:** cloud backup is disabled (`android:allowBackup="false"`); your data stays on your device
- **Logging:** network logging is limited to request metadata in debug builds and fully disabled in release builds

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (BOM 2026.06.01) with Material 3
- **Architecture:** MVVM + Clean Architecture
- **DI:** Hilt
- **Database:** Room
- **Networking:** Retrofit + OkHttp
- **Background:** WorkManager
- **Build:** Gradle 9.6 + Android Gradle Plugin 9.4 (Kotlin DSL, version catalog)

## License

AGPLv3 — See [LICENSE](./LICENSE)
