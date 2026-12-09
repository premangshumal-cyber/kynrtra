# Kynetra Android — Architecture Document

**Application:** Kynetra Academic & Careers  
**Package:** `in.kynetra.app`  
**Target Version:** 1.2.0  
**Architecture:** Clean Architecture + MVVM  
**UI Toolkit:** Android Views + RecyclerView (not Jetpack Compose, to keep APK lightweight and startup fast)

---

## 1. Design Principles

| Principle | Application |
|-----------|-------------|
| Separation of concerns | UI, domain, and data layers are strictly separated. |
| Single responsibility | Each class has one reason to change. |
| Testability | Use cases, repositories, and ViewModels are unit-testable without Android framework. |
| Maintainability | New features can be added without modifying existing working code. |
| Lightweight | Minimal dependencies, no Jetpack Compose, small APK size. |
| Offline-first | Cached data is shown immediately; network updates are applied asynchronously. |

---

## 2. Layered Architecture

```
┌─────────────────────────────────────────┐
│  UI Layer (Views, Activities, Fragments)│
│  ┌─────────────┐  ┌─────────────────┐   │
│  │  ViewModel  │  │  UI State       │   │
│  │  (StateFlow)│  │  (data classes) │   │
│  └──────┬──────┘  └─────────────────┘   │
└─────────┼───────────────────────────────┘
          │ observes
┌─────────▼───────────────────────────────┐
│  Domain Layer (Use Cases, Models)       │
│  ┌─────────────┐  ┌─────────────────┐   │
│  │ GetNotices  │  │ Notice,         │   │
│  │ SearchNotices│  │ Bookmark,       │   │
│  │ ToggleBookmark│ │ UpdateInfo     │   │
│  └──────┬──────┘  └─────────────────┘   │
└─────────┼───────────────────────────────┘
          │ calls
┌─────────▼───────────────────────────────┐
│  Data Layer (Repository, DAO, API)      │
│  ┌─────────────┐  ┌─────────────────┐   │
│  │ NoticeRepo  │  │ KynetraApi      │   │
│  │ BookmarkRepo│  │ (Retrofit)      │   │
│  │ UpdateRepo  │  │ Room DAO        │   │
│  └─────────────┘  └─────────────────┘   │
└─────────────────────────────────────────┘
          │
┌─────────▼───────────────────────────────┐
│  External: REST API, Room DB, WorkManager│
└─────────────────────────────────────────┘
```

---

## 3. Package Structure

```
in.kynetra.app
├── di/                 # Hilt dependency injection modules
├── ui/
│   ├── theme/          # Colors, typography, shapes
│   ├── navigation/     # Navigation graph, deep links
│   ├── viewmodel/      # NoticeViewModel, BookmarkViewModel, SettingsViewModel
│   ├── screen/         # Fragments: Home, NoticeDetail, Bookmarks, Search, Settings, Splash
│   ├── adapter/        # RecyclerView adapters: NoticeAdapter, BookmarkAdapter
│   ├── widget/         # Custom views: NoticeCard, LoadingPlaceholder
│   └── util/           # UI utilities: DateFormatter, ThemeHelper
├── domain/
│   ├── model/          # Notice, Bookmark, UpdateInfo, SearchResult, Result
│   └── usecase/        # GetNotices, GetNoticeDetail, SearchNotices, ToggleBookmark, GetBookmarks, CheckForUpdates
├── data/
│   ├── repository/     # NoticeRepositoryImpl, BookmarkRepositoryImpl, UpdateRepositoryImpl
│   ├── local/
│   │   ├── database/   # AppDatabase, NoticeDao, BookmarkDao, NoticeEntity, BookmarkEntity
│   │   ├── prefs/      # SecurePrefs (EncryptedSharedPreferences)
│   │   └── cache/      # NoticeCache (file-based ETag cache fallback)
│   ├── remote/
│   │   ├── api/        # KynetraApi (Retrofit interface)
│   │   ├── dto/        # NoticeResponse, UpdateManifest (Kotlin Serialization)
│   │   └── mapper/     # NoticeMapper (DTO -> Domain)
│   └── source/         # NoticeLocalDataSource, NoticeRemoteDataSource
├── util/               # DateUtils, NetworkUtils, LogUtil, Constants
├── worker/             # WorkManager: UpdateCheckWorker
└── di/                 # Hilt modules
```

---

## 4. Component Responsibilities

### 4.1 UI Layer

| Component | Responsibility |
|-----------|---------------|
| `Activity` / `Fragment` | Observe ViewModel state, dispatch user events, handle Android lifecycle |
| `ViewModel` | Hold UI state as `StateFlow`, call use cases, survive configuration changes |
| `RecyclerView.Adapter` | Bind notice data to views, implement `DiffUtil.ItemCallback` |
| `ViewHolder` | Hold references to sub-views, bind data on `onBindViewHolder` |

### 4.2 Domain Layer

| Component | Responsibility |
|-----------|---------------|
| `Notice` | Immutable domain model for a public notice |
| `Bookmark` | Immutable domain model for a saved bookmark |
| `UpdateInfo` | Domain model for app update information |
| `Result<T>` | Sealed class: `Success(data)` or `Error(exception)` |
| `GetNotices` | Use case: fetch paginated notices with filters |
| `SearchNotices` | Use case: search notices by query |
| `ToggleBookmark` | Use case: add/remove a bookmark |
| `CheckForUpdates` | Use case: check version.json for updates |

### 4.3 Data Layer

| Component | Responsibility |
|-----------|---------------|
| `NoticeRepositoryImpl` | Coordinate between remote API and local Room database |
| `NoticeDao` | Room DAO: insert, query, delete notices |
| `BookmarkDao` | Room DAO: insert, query, delete bookmarks |
| `KynetraApi` | Retrofit interface: GET `/api/public-notices`, GET `/version.json` |
| `NoticeMapper` | Map DTOs to domain models |
| `UpdateCheckWorker` | WorkManager worker: periodic version check |

---

## 5. Data Flow

### 5.1 Fetching Notifications

```
User opens Home
    │
    ▼
ViewModel calls GetNotices(kind, query, region, subject, page, archive)
    │
    ▼
Repository checks Room database (cached data)
    │
    ├─► If cache exists AND fresh: emit cached data immediately
    │
    ├─► If cache missing OR stale: call KynetraApi (Retrofit)
    │         │
    │         ├─► Success: save to Room, emit fresh data
    │         ├─► 304 Not Modified: emit cached data
    │         └─► Error: emit cached data with "offline" label
    │
    ▼
ViewModel updates StateFlow
    │
    ▼
Fragment observes StateFlow, RecyclerView updates via DiffUtil
```

### 5.2 Bookmark Toggle

```
User taps bookmark icon
    │
    ▼
ViewModel calls ToggleBookmark(notice)
    │
    ▼
Repository inserts/deletes in Room BookmarkDao
    │
    ▼
ViewModel refreshes bookmarks StateFlow
    │
    ▼
UI updates only the affected item (notifyItemChanged)
```

---

## 6. Navigation

- **Single Activity** with multiple Fragments
- **Navigation Component** (NavHostFragment) with type-safe arguments
- **Bottom Navigation**: Home, Search, Saved, Archive
- **Overflow Menu**: Dark mode, Settings, Refresh, Check for updates, Visit website, Privacy, Terms, Contact, About
- **Deep links**: Support `https://kynetra.in/notification/{id}` to open notice detail
- **Back stack**: Preserve filters, scroll position, and page state

---

## 7. Offline-First Behaviour

1. **Immediate render**: Show Room-cached notices instantly on screen open
2. **Background refresh**: Fetch updates asynchronously without blocking UI
3. **Apply changes**: Use `DiffUtil` to update only changed items
4. **Stale labels**: Mark cached data as "last updated X ago" when offline
5. **404 handling**: Deleted/unpublished notices return 404; cached copy is not served after a successful 404
6. **Corrupted cache**: Fallback to empty state with retry option

---

## 8. Dependency Injection (Hilt)

```
@HiltAndroidApp
class KynetraApplication : Application()

@Module @InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton fun provideDatabase(context: Context): AppDatabase
    @Provides @Singleton fun provideRetrofit(): Retrofit
    @Provides @Singleton fun provideApi(retrofit: Retrofit): KynetraApi
    @Provides @Singleton fun provideNoticeRepository(api, db): NoticeRepository
    @Provides @Singleton fun provideBookmarkRepository(db): BookmarkRepository
    @Provides @Singleton fun provideUpdateRepository(api): UpdateRepository
}

@AndroidEntryPoint
class MainActivity : AppCompatActivity()
```

---

## 9. Libraries (Free & Open Source Only)

| Library | Version | Purpose |
|---------|---------|---------|
| AndroidX Core KTX | 1.13.1 | Kotlin extensions |
| AndroidX Lifecycle ViewModel | 2.8.x | UI state management |
| AndroidX Room | 2.6.1 | Local database |
| Retrofit | 2.11.0 | HTTP client |
| OkHttp | 4.12.0 | Connection pooling, caching |
| Kotlin Serialization | 2.0.x | JSON parsing |
| Kotlin Coroutines | 1.10.1 | Async programming |
| Hilt | 2.51.1 | Dependency injection |
| WorkManager | 2.9.1 | Background update checks |
| Material Components | 1.12.0 | UI components |
| Android Security Crypto | 1.1.0-alpha06 | Encrypted preferences |
| Firebase BOM + FCM | 33.3.0 | Push notifications (optional) |
| JUnit + MockK | 4.13.2 / 5.1.0 | Unit testing |
| Espresso | 3.6.1 | UI instrumentation tests |

---

## 10. What Was Avoided (No Overengineering)

| Avoided | Reason |
|---------|--------|
| Jetpack Compose | Adds ~2 MB APK size, slower cold startup on low-end devices |
| Multi-module Gradle | Unnecessary complexity for a single-purpose app |
| Clean Architecture with 10+ layers | Domain + Data + UI is sufficient |
| Firebase Realtime Database | Not needed; polling via API is sufficient for this use case |
| GraphQL | REST API already exists and works |
| Paid services | All infrastructure is free/open source |

---

## 11. Versioning

- **Version name:** 1.2.0
- **Version code:** 4
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 35 (Android 15)
