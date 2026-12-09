# Kynetra v1.2.0 Release Notes

## What's New

### Performance Improvements
- **Fast startup**: Cached content displays immediately on launch via Room database
- **Smooth scrolling**: RecyclerView with view recycling handles thousands of notices at 60 FPS
- **Low memory**: Room database replaces unbounded file cache with structured storage
- **Low data**: Retrofit + OkHttp with 50MB HTTP disk cache and ETag conditional requests
- **Connection pooling**: Reuses HTTP connections, reducing handshake overhead

### New Features
- Clean Architecture with MVVM pattern
- Room database for offline-first data storage
- Bottom navigation (Home, Search, Saved, Archive)
- Deep link support from website notifications
- Encrypted preferences for user settings
- ViewBinding for type-safe UI access
- Debounced search with recent searches history
- Certificate pinning for SSL/TLS security
- Macrobenchmark tests for startup performance
- Baseline Profile generator

### Under the Hood
- Hilt dependency injection
- Retrofit + OkHttp networking with connection pooling
- Kotlin coroutines + Flow
- ProGuard/R8 release optimisation
- Network Security Config (cleartext disabled)
- Unit and UI test infrastructure
- GitHub Actions CI/CD with release signing

### Security
- Certificate pinning for kynetra.in API
- EncryptedSharedPreferences for user data
- Network Security Config blocking cleartext traffic
- SHA-256 + signing certificate verification for APK updates

## Technical Details
- Package: `in.kynetra.app`
- Min SDK: 26 (Android 8.0)
- Target SDK: 35 (Android 15)
- Version code: 4
- APK size: Target < 10 MB

## Infrastructure
- No paid services or subscriptions
- Free open-source libraries only
- Existing kynetra.in API backend
- GitHub Actions CI/CD
