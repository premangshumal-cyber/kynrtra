# Architecture Decisions

## ADR-001: Use RecyclerView instead of Jetpack Compose

**Decision:** Use traditional Android Views with RecyclerView for list rendering.

**Rationale:**
- Jetpack Compose adds ~2 MB to APK size
- Compose has slower cold startup on low-end devices
- RecyclerView with ListAdapter + DiffUtil provides efficient view recycling
- Target devices include phones with 2-4 GB RAM

**Consequences:**
- More boilerplate code for UI
- Less modern UI toolkit
- Better performance on low-end devices

## ADR-002: Use Room instead of AtomicFile cache

**Decision:** Migrate from file-based AtomicFile cache to Room database.

**Rationale:**
- Room provides structured queries with indexes
- Observable queries via Flow
- Database migrations support
- Better for offline-first behaviour

**Consequences:**
- Migration path needed for existing users
- More boilerplate (entities, DAOs, database)

## ADR-003: Use Retrofit + OkHttp instead of HttpURLConnection

**Decision:** Migrate from raw HttpURLConnection to Retrofit + OkHttp.

**Rationale:**
- Connection pooling and keep-alive
- Transparent Gzip compression
- Response caching (50MB disk cache)
- Interceptors for logging and auth
- Request deduplication

**Consequences:**
- Additional dependency (~300 KB)

## ADR-004: Use Hilt for dependency injection

**Decision:** Use Hilt instead of manual DI or Dagger directly.

**Rationale:**
- Reduced boilerplate
- Official Google recommendation
- Better testability with @HiltAndroidApp

**Consequences:**
- Additional dependency
- Annotation processing overhead

## ADR-005: Certificate pinning for kynetra.in

**Decision:** Implement OkHttp certificate pinning for the API domain.

**Rationale:**
- Prevents man-in-the-middle attacks on API communication
- Ensures app only communicates with legitimate kynetra.in server

**Consequences:**
- Must update pins when SSL certificate is renewed
- Build will fail if pin is incorrect

## ADR-006: No paid services

**Decision:** Use only free, open-source services and libraries.

**Rationale:**
- Financial restriction in master prompt
- No paid hosting, APIs, analytics, or databases
- Existing infrastructure (Vercel, GitHub Actions) is free tier

**Consequences:**
- Limited infrastructure capacity
- No paid support
