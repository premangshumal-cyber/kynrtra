# Changelog

## [1.2.0] - 2026-12-10

### Added
- Clean Architecture with MVVM pattern
- Room database for local persistence (notices, bookmarks, recent searches)
- Retrofit + OkHttp for typed API calls with connection pooling and HTTP cache
- Hilt dependency injection
- ViewModel + StateFlow for UI state management
- RecyclerView with ListAdapter + DiffUtil for efficient list rendering
- ViewBinding for type-safe view access
- EncryptedSharedPreferences for secure preference storage
- Firebase Cloud Messaging support
- WorkManager for background update checks
- Bottom navigation (Home, Search, Saved, Archive)
- Deep link support for notification URLs
- Debounced search (300ms)
- Recent searches history (max 50)
- Certificate pinning for SSL/TLS
- Network Security Config (cleartext disabled)
- ProGuard/R8 rules for release builds
- Macrobenchmark tests for startup and scrolling
- Baseline Profile generator
- Unit tests for use cases, database, and ViewModels
- UI instrumentation tests (Espresso)
- GitHub Actions release workflow with signing
- Comprehensive documentation

### Changed
- Refactored from single MainActivity to modular Fragment-based architecture
- Replaced programmatic LinearLayout lists with RecyclerView
- Replaced AtomicFile cache with Room database
- Replaced raw HttpURLConnection with Retrofit + OkHttp
- Updated version to 1.2.0 (versionCode 4)
- Added database version 3 (with recent_searches table)

### Fixed
- Memory leaks from reconstructed lists on every render
- Main-thread blocking from synchronous data operations
- No view recycling causing scroll jank with large datasets
- No network cache (added 50MB HTTP cache)
- No certificate pinning
- No encrypted preferences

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
