# Kynetra Academic & Careers — Android (Ultra Advanced)

Native Kotlin + Jetpack Compose public companion for https://kynetra.in.

## Version
v1.2.0-ultra | package `in.kynetra.app` | Android 8+ (minSdk 26, targetSdk 35)

## Architecture

**Clean Architecture + MVVM**

| Layer | Responsibility |
|-------|---------------|
| **Domain** | Plain Kotlin models (`Notice`, `Bookmark`, `UpdateInfo`) and use cases (`GetNotices`, `GetNoticeDetail`, `SearchNotices`, `ToggleBookmark`, `GetBookmarks`, `CheckForUpdates`) |
| **Data** | Room database (notices + bookmarks), Retrofit + Kotlin Serialization API client, EncryptedSharedPreferences (Android Security/Crypto), repository implementations |
| **UI** | Jetpack Compose + Material 3, Navigation Compose, Hilt DI, ViewModel + StateFlow |

## Key Features

- **Browse notices**: PhD admissions, research projects, central/state government jobs
- **Search & filter**: By title, institute, subject, region/state, archive
- **Offline-first**: Room database cache with ETag conditional requests
- **Bookmarks**: Encrypted local storage (max 200 notices)
- **Urgent badges**: Auto-detects notices closing within 7 days
- **Jetpack Compose UI**: Material 3 with dark/light theme, animations
- **Push notifications**: Firebase Cloud Messaging for new notice alerts
- **Background sync**: WorkManager periodic update checks (12-hour interval)
- **Secure updates**: Direct APK distribution with SHA-256 + signing certificate verification
- **No WebView**: Custom Tabs for all external links
- **Type-safe navigation**: Navigation Compose with Hilt ViewModels

## Tech Stack

- Kotlin 1.7 / JDK 17
- Gradle 8.9, Android Gradle Plugin 8.7.3
- Jetpack Compose BOM 2024.09.00
- Hilt 2.51.1 (DI)
- Room 2.6.1 (database)
- Retrofit 2.11.0 + Kotlin Serialization (networking)
- Coroutines + Flow (async)
- Paging 3 (pagination)
- WorkManager 2.9.1 (background)
- Firebase BOM 33.3.0 + FCM (push notifications)
- Coil 2.8.0 (image loading)
- Android Security/Crypto 1.1.0-alpha06 (encrypted prefs)
- R8 minification + ProGuard rules

## Build

```
gradle :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

Requires: JDK 17, Android SDK 35, Gradle 8.9

Set `KYNETRA_BASE_URL` environment variable for a custom API origin (default: `https://kynetra.in`).

## CI/CD

GitHub Actions builds debug APK on push to `main`, runs unit tests and lint.

## Data

The app reads `https://kynetra.in/api/public-notices`, a public API backed by the existing website database. Notices are cached locally in Room with timestamps. Saved notices are device-local and encrypted.

## License

Internal use. No separate publishing database or admin credentials.
