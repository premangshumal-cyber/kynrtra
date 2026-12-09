# Feature Tracker

| Feature | Status | Priority | Notes |
|---------|--------|----------|-------|
| Clean Architecture | Complete | High | MVVM + Repository + UseCases |
| Room database | Complete | High | Notices + bookmarks + recent searches |
| RecyclerView lists | Complete | High | ListAdapter + DiffUtil |
| Retrofit + OkHttp | Complete | High | Connection pooling, ETag, 50MB cache |
| ViewModel + StateFlow | Complete | High | UI state management |
| Hilt DI | Complete | High | Singleton components |
| Bottom navigation | Complete | Medium | Home, Search, Saved, Archive |
| Dark mode | Complete | Medium | Persisted via SecurePrefs |
| Offline-first | Complete | High | Cache first, update async |
| Secure APK updates | Complete | High | SHA-256 + cert verification |
| Certificate pinning | Complete | High | OkHttp CertificatePinner |
| Encrypted preferences | Complete | High | Android Security/Crypto |
| Network Security Config | Complete | High | Cleartext disabled |
| Debounced search | Complete | Medium | 300ms debounce |
| Recent searches | Complete | Medium | Room + max 50 entries |
| Unit tests | Partial | Medium | Use cases + database + ViewModels |
| UI tests | Pending | Medium | Espresso not yet written |
| Macrobenchmark | Complete | Low | Startup + scroll benchmarks |
| Baseline Profile | Complete | Low | Generator created, not yet run |
| Deep links | Complete | Medium | https://kynetra.in/notification/{id} |
| FCM push notifications | Pending | Low | Dependency added, not configured |
| Release signing | Pending | High | Debug signing only, CI workflow ready |
| Search filter chips | Pending | Medium | Not yet implemented |
| Closing-soon banner | Pending | Low | Not yet implemented |
