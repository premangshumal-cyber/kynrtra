# Kynetra Testing Guide

## Test Types

### Unit Tests
Location: `app/src/test/java/in/kynetra/app/`

| Test Class | Coverage |
|------------|----------|
| `GetNoticesTest` | Notice use case success/failure |
| `AppDatabaseTest` | Room database creation |

### Running Tests

```bash
gradle :app:testDebugUnitTest
```

### UI Instrumentation Tests
Location: `app/src/androidTest/java/in/kynetra/app/`

Run with:
```bash
gradle :app:connectedDebugAndroidTest
```

## Test Coverage Goals

- Repository layer: > 80%
- ViewModel layer: > 70%
- Use case layer: > 80%
- Database migrations: 100%

## Manual Testing Checklist

- [ ] App launches without crash on Android 8, 12, 15
- [ ] Dark mode toggle persists across restarts
- [ ] Offline mode shows cached data
- [ ] Bookmark add/remove works correctly
- [ ] Search returns relevant results
- [ ] Update check works with valid version.json
- [ ] Deep links open notice detail
- [ ] Screen rotation preserves state
- [ ] Accessibility (TalkBack) works on all screens
