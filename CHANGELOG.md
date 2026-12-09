# Changelog

## [1.2.0] - 2026-12-10

### Added
- Clean Architecture with MVVM pattern
- Room database for local persistence (notices + bookmarks)
- Retrofit + OkHttp for typed API calls with connection pooling
- Hilt dependency injection
- ViewModel + StateFlow for UI state management
- RecyclerView with ListAdapter + DiffUtil for efficient list rendering
- ViewBinding for type-safe view access
- EncryptedSharedPreferences for secure preference storage
- Firebase Cloud Messaging support
- WorkManager for background update checks
- Bottom navigation (Home, Search, Saved, Archive)
- Deep link support for notification URLs
- ProGuard/R8 rules for release builds
- Unit tests for use cases and database
- UI instrumentation tests (Espresso)

### Changed
- Refactored from single MainActivity to modular Fragment-based architecture
- Replaced programmatic LinearLayout lists with RecyclerView
- Replaced AtomicFile cache with Room database
- Replaced raw HttpURLConnection with Retrofit + OkHttp
- Updated version to 1.2.0 (versionCode 4)

### Fixed
- Memory leaks from reconstructed lists on every render
- Main-thread blocking from synchronous data operations
- No view recycling causing scroll jank with large datasets

## [1.1.1] - 2026-12-10

### Added
- Redesigned blue gradient and white K logo
- Adaptive launcher icon with separate background/foreground layers
- Android 13+ themed-app-icon layer
- Version code 3

## [1.1.0-alpha01] - 2026-12-10

### Added
- Native Kotlin, Material 3 DayNight
- Public notices browser (PhD, research, central, state)
- Offline cache with ETag conditional requests
- Local bookmarks via SharedPreferences
- Direct APK update checks with SHA-256 + signing cert verification
- Custom Tabs for external links, no WebView
- GitHub Actions CI for debug builds
- k6 load tests
