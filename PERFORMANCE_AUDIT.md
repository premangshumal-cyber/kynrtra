# Kynetra Android — Performance Audit

**Application:** Kynetra Academic & Careers  
**Package:** `in.kynetra.app`  
**Current Version:** 1.1.1 (versionCode 3)  
**Audit Date:** 2026-12-10  
**Auditor:** Automated technical review of source code at `C:\Users\Lenovo\Downloads\kynetra-app-main\kynetra-app-main`

---

## Executive Summary

The existing application is a functional single-Activity Android app that reads public notices from `https://kynetra.in/api/public-notices`. While it preserves core features (notices, search, bookmarks, dark mode, updates), the implementation has significant performance, architecture, and maintainability limitations:

- All UI, networking, caching, and business logic is contained in a single `MainActivity.kt` (~322 lines)
- Lists are rendered with dynamically constructed `LinearLayout` inside `NestedScrollView` — no view recycling
- Networking uses raw `HttpURLConnection` without connection pooling
- Local caching uses `AtomicFile` + `SharedPreferences` — no structured database
- No `ViewModel`, `StateFlow`, or lifecycle-aware state management
- No dependency injection
- No `RecyclerView`/`ListAdapter`/`DiffUtil`
- No `Room` database
- No `Retrofit`/`OkHttp`
- No Jetpack Compose or modern UI toolkit

---

## Detailed Findings

### 1. Architecture (Critical)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| God Activity | Critical | `MainActivity.kt` | ~322 lines containing UI construction, networking, caching, bookmark logic, update installation, and navigation. Violates single responsibility. |
| No separation of concerns | Critical | `MainActivity.kt` | Domain logic, data access, and UI rendering are intermixed. |
| No ViewModel | High | `MainActivity.kt` | UI state is stored in Activity properties (`kind`, `query`, `page`, `detail`, etc.), lost on process death unless manually saved via `onSaveInstanceState`. |
| No Repository pattern | High | `MainActivity.kt` | Data fetching logic is inline in `refresh()` and `loadTerms()`. |
| No Dependency Injection | Medium | `MainActivity.kt` | `NoticeStore` and `UpdateInstaller` are constructed directly in `onCreate()`. |

### 2. List Rendering & Scrolling (Critical)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| No view recycling | Critical | `MainActivity.kt` `card()` | Each notice card is a new `LinearLayout` with `TextView`, `MaterialButton` etc. created programmatically. The entire list is reconstructed on every `render()` call. |
| `NestedScrollView` + `LinearLayout` | Critical | `MainActivity.kt` `screen()` | `results=col(); add(body,results,14)` then `notices.forEach{ card(it) }`. All child views are inflated and laid out at once. With hundreds of notices, this causes severe scrolling jank and memory pressure. |
| No `DiffUtil` | High | `MainActivity.kt` `render()` | `results.removeAllViews()` followed by full re-add of all cards on every update. No partial updates. |
| No stable item IDs | High | `MainActivity.kt` `card()` | No view recycling means no stable identifiers. |
| No pagination lazy loading | Medium | `MainActivity.kt` `refresh()` | Page-based loading exists but the UI constructs all views immediately. |

### 3. Networking (High)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| Raw `HttpURLConnection` | High | `NoticeStore.request()` | No connection pooling, no keep-alive optimisation, no HTTP/2, no transparent Gzip. |
| No `OkHttp` | High | `NoticeStore.kt` | Missing connection reuse, response caching, interceptors, request deduplication. |
| No request deduplication | Medium | `NoticeStore.fetch()` | Identical keys can trigger concurrent requests. |
| No cancellation of obsolete requests | Medium | `NoticeStore.fetch()` | Retry loop continues even if the UI has moved on. `generation` token in `MainActivity` partially addresses this but `NoticeStore` has no cancellation. |
| No exponential backoff with jitter | Medium | `NoticeStore.fetch()` | Basic sleep-based retry exists but lacks structured backoff policy. |
| Large response limit hardcoded | Low | `NoticeStore.request()` | 4 MB limit is reasonable but not configurable. |

### 4. Local Data & Offline (High)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| `AtomicFile` cache | High | `NoticeStore.kt` | File-based JSON cache with SHA-256 hashed filenames. No queryability, no indexes, no structured relationships. |
| `SharedPreferences` bookmarks | High | `MainActivity.kt` `bookmarks()` | Bookmarks stored as a JSON string inside `SharedPreferences`. Max 200 limit enforced in UI, not data layer. No database relations. |
| No `Room` database | High | Entire data layer | No structured local storage, no migrations, no observable queries via Flow/LiveData. |
| No offline-first UI | High | `MainActivity.kt` `refresh()` | Stale cache is shown with a message, but there is no transparent offline-first behaviour. |
| Cache eviction policy | Medium | `NoticeStore.save()` | Drops oldest 80 files when exceeding limit. No size-based or TTL-based eviction. |

### 5. Startup Performance (High)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| No Baseline Profile | Medium | `build.gradle` | No baseline profile for JIT compilation optimisation. |
| No lazy initialisation | Medium | `MainActivity.kt` | `NoticeStore`, `UpdateInstaller`, `UpdateChecks.schedule()` all initialised synchronously in `onCreate()`. |
| Splash screen | Medium | `AndroidManifest.xml` / `themes.xml` | Uses `core-splashscreen` but no measured startup time. |
| Main-thread work in `onCreate` | Medium | `MainActivity.kt` | Theme resolution, store construction, WorkManager scheduling all happen on main thread. |

### 6. Memory & APK Size (Medium)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| No R8/minify in debug | Low | `build.gradle` | Release builds not configured with signing. |
| No ProGuard rules | Low | Project | `proguard-rules.pro` does not exist. |
| Vector drawables used | Low | `res/drawable/` | Vector XML drawables are present — good. |
| No WebP images | Low | `res/drawable/` | All drawables are XML vectors — acceptable for icons. |
| Unused dependencies | Low | `build.gradle` | `work-runtime` is included but WorkManager usage is minimal (update checks only). |

### 7. Security (Medium)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| `REQUEST_INSTALL_PACKAGES` | Medium | `AndroidManifest.xml` | Required for direct APK updates. Must be handled carefully. |
| FileProvider authority | Low | `AndroidManifest.xml` | Uses `${applicationId}.updates` — good. |
| HTTPS enforcement | Low | `build.gradle` / `NoticeStore` | BASE_URL validated as HTTPS origin — good. |
| SHA-256 update verification | Low | `UpdateInstaller.verify()` | Proper signature and checksum verification — good. |
| No encrypted preferences | Medium | `MainActivity.kt` | Bookmarks and theme stored in plain `SharedPreferences`. |
| No certificate pinning | Medium | `NoticeStore.kt` | No TLS certificate pinning. |

### 8. Accessibility (Medium)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| Content descriptions | Medium | `MainActivity.kt` | Some buttons have `contentDescription`, but programmatic views may miss TalkBack labels. |
| Accessibility heading | Low | `MainActivity.kt` `heading()` | `ViewCompat.setAccessibilityHeading` is used — good. |
| Touch targets | Low | `MainActivity.kt` `button()` | `minHeight=dp(48)` — meets 48dp guideline — good. |
| Font scaling | Low | `MainActivity.kt` `text()` | Uses `textSize` in sp via `dp()` conversion — may not scale properly with system font size. |
| Contrast | Low | `MainActivity.kt` | Custom colour definitions; contrast not verified against WCAG. |

### 9. Testing (High)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| Minimal unit tests | High | `app/src/test/` | Only `NoticeFormatTest.kt` exists (15 lines, 6 assertions). No repository, ViewModel, or database tests. |
| No UI tests | High | `app/src/test/` | No Espresso or Compose UI tests. |
| No integration tests | High | `app/src/test/` | No network or database integration tests. |

### 10. CI/CD (Medium)

| Issue | Severity | Location | Description |
|-------|----------|----------|-------------|
| Debug builds only | Medium | `.github/workflows/android.yml` | No release signing, no App Bundle, no SHA-256 generation. |
| No baseline profile generation | Medium | `.github/workflows/android.yml` | Missing Macrobenchmark. |
| No secret scanning | Low | `.github/workflows/android.yml` | No secret detection. |

---

## Positive Findings (Preserve These)

| Feature | Location | Assessment |
|---------|----------|------------|
| Conditional HTTP requests (ETag/If-None-Match) | `NoticeStore.request()` | Good — reduces bandwidth. |
| Exponential backoff with jitter | `NoticeStore.fetch()` | Reasonable retry logic. |
| SHA-256 + signing cert verification | `UpdateInstaller.verify()` | Secure update mechanism. |
| 48dp touch targets | `MainActivity.kt` `button()` | Meets accessibility guideline. |
| Adaptive launcher icon | `res/mipmap-anydpi-v26/`, `v33/` | Good. |
| Custom Tabs for external links | `MainActivity.kt` `open()` | No WebView — good security and UX. |
| Offline cache with staleness labelling | `MainActivity.kt` `refresh()` | Good user communication. |
| Bookmark limit (200) | `MainActivity.kt` `toggleBookmark()` | Prevents unbounded growth. |
| GitHub Actions CI | `.github/workflows/android.yml` | Automated builds on push. |

---

## Recommended Improvements (Priority Order)

### Phase 1 — Critical
1. Extract business logic from `MainActivity` into UseCases/Repository
2. Replace `LinearLayout` + `NestedScrollView` lists with `RecyclerView` + `ListAdapter` + `DiffUtil`
3. Add `Room` database for notices and bookmarks
4. Add `Retrofit` + `OkHttp` for networking with connection pooling
5. Add `ViewModel` + `StateFlow` for UI state
6. Add `Hilt` for dependency injection

### Phase 2 — High
7. Implement `PERFORMANCE_AUDIT.md` baseline measurements
8. Add Baseline Profiles + Macrobenchmark
9. Implement offline-first behaviour
10. Add unit tests (repository, ViewModel, database)

### Phase 3 — Medium
11. Encrypt SharedPreferences (Android Security/Crypto)
12. Add certificate pinning
13. Add UI instrumentation tests
14. Configure release signing + App Bundle
15. Add ProGuard/R8 rules

---

## Baseline Performance (Estimated)

| Metric | Current Estimate | Target |
|--------|-----------------|--------|
| Cold startup | Unknown (not measured) | < 1.5 s |
| Warm startup | Unknown (not measured) | < 500 ms |
| Cached home screen render | Unknown (not measured) | < 300 ms |
| Scrolling (100+ items) | Likely janky (no view recycling) | 60 FPS |
| APK size | ~6 MB (debug APK) | < 10 MB |
| Unit test coverage | < 5% | > 60% |

*Note: Actual baseline measurements require Android Studio Profiler / Macrobenchmark on a physical device or emulator. These targets are aspirational until measured.*

---

## Next Steps

1. Create `ARCHITECTURE.md` documenting target architecture
2. Refactor `MainActivity` into layered architecture
3. Implement `RecyclerView`-based list rendering
4. Add `Room` database and `Retrofit` client
5. Add `ViewModel` + `StateFlow`
6. Create `PERFORMANCE_BENCHMARKS.md` with measured results
