# Kynetra v1.2.0 Release Notes

## What's New

### Performance Improvements
- **Fast startup**: Cached content displays immediately on launch
- **Smooth scrolling**: RecyclerView with view recycling handles thousands of notices
- **Low memory**: Room database replaces unbounded file cache
- **Low data**: Retrofit + OkHttp with connection pooling and ETag conditional requests

### New Features
- Clean Architecture with MVVM pattern
- Room database for offline-first data storage
- Bottom navigation (Home, Search, Saved, Archive)
- Deep link support from website notifications
- Encrypted preferences for user settings
- ViewBinding for type-safe UI access

### Under the Hood
- Hilt dependency injection
- Retrofit + OkHttp networking
- Kotlin coroutines + Flow
- ProGuard/R8 release optimisation
- Unit and UI test coverage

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
