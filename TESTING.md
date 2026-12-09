# Kynetra Testing Guide

## Test Types

### Unit Tests
Location: `app/src/test/java/in/kynetra/app/`

| Test Class | Coverage |
|------------|----------|
| `GetNoticesTest` | Notice use case success/failure |
| `AppDatabaseTest` | Room database creation |
| `SearchViewModelTest` | Search debouncing and recent searches |
| `CertificatePinningTest` | SSL certificate validation |

### Running Unit Tests

```bash
gradle :app:testDebugUnitTest
```

### UI Instrumentation Tests
Location: `app/src/androidTest/java/in/kynetra/app/`

Run with:
```bash
gradle :app:connectedDebugAndroidTest
```

### Macrobenchmark Tests
Location: `benchmark/src/androidTest/java/in/kynetra/app/benchmark/`

Run with:
```bash
gradle :benchmark:connectedCheck
```

### Baseline Profile Generation

```bash
gradle :app:generateBaselineProfile
```

Output: `app/src/main/generated/baseline-prof.txt`

## Test Coverage Goals

- Repository layer: > 80%
- ViewModel layer: > 70%
- Use case layer: > 80%
- Database migrations: 100%
- Security utilities: > 90%

## Manual Testing Checklist

- [ ] App launches without crash on Android 8, 12, 15
- [ ] Dark mode toggle persists across restarts
- [ ] Offline mode shows cached data immediately
- [ ] Bookmark add/remove works correctly
- [ ] Search with debouncing (300ms delay)
- [ ] Recent searches saved and displayed
- [ ] Update check works with valid version.json
- [ ] SHA-256 update verification rejects corrupted APKs
- [ ] Deep links open notice detail
- [ ] Screen rotation preserves state
- [ ] Accessibility (TalkBack) works on all screens
- [ ] Certificate pinning blocks invalid certificates
