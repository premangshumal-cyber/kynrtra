# Kynetra Android — Architecture Document

**Application:** Kynetra Academic & Careers  
**Package:** `in.kynetra.app`  
**Target Version:** 1.2.0  
**Architecture:** Clean Architecture + MVVM  
**UI Toolkit:** Android Views + RecyclerView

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
| Security-first | Certificate pinning, encrypted preferences, network security config. |

---

## 2. Layered Architecture

```
┌─────────────────────────────────────────┐
│  UI Layer (Fragments, Views, ViewModels) │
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
│  │ SaveRecentSearch│ │ UpdateInfo   │   │
│  │ ToggleBookmark│ │ RecentSearch  │   │
│  └──────┬──────┘  └─────────────────┘   │
└─────────┼───────────────────────────────┘
          │ calls
┌─────────▼───────────────────────────────┐
│  Data Layer (Repository, DAO, API)      │
│  ┌─────────────┐  ┌─────────────────┐   │
│  │ NoticeRepo  │  │ KynetraApi      │   │
│  │ BookmarkRepo│  │ (Retrofit)      │   │
│  │ SearchRepo  │  │ Room DAO        │   │
│  │ UpdateRepo  │  │ OkHttp + Cache  │   │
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
├── di/                 # Hilt dependency injection
├── security/           # Certificate pinning, encrypted storage
├── ui/
│   ├── adapter/        # RecyclerView adapters
│   ├── screen/         # Fragments
│   └── viewmodel/      # ViewModels
├── domain/
│   ├── model/          # Domain models
│   └── usecase/        # Use cases
├── data/
│   ├── repository/     # Repository implementations
│   ├── local/
│   │   ├── database/   # Room database, entities, DAOs
│   │   └── prefs/      # EncryptedSharedPreferences
│   └── remote/
│       ├── api/        # Retrofit API interface
│       ├── dto/        # Data transfer objects
│       └── mapper/     # DTO to domain mappers
└── worker/             # WorkManager workers
```

---

## 4. Security Architecture

- **Certificate Pinning**: OkHttp `CertificatePinner` for kynetra.in
- **Network Security Config**: Cleartext traffic disabled, system CAs only
- **Encrypted Preferences**: `EncryptedSharedPreferences` with AES-256-GCM
- **Secure Updates**: SHA-256 checksum + signing certificate verification
- **FileProvider**: Restricted authority `${applicationId}.updates`
- **No WebView**: Custom Tabs for external links

---

## 5. What Was Avoided (No Overengineering)

| Avoided | Reason |
|---------|--------|
| Jetpack Compose | ~2 MB APK size, slower cold startup on low-end devices |
| Multi-module Gradle | Unnecessary complexity |
| Firebase Realtime Database | Polling via API is sufficient |
| GraphQL | REST API already exists |
| Paid services | All infrastructure is free/open source |
