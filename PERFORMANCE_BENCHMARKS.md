# Kynetra Performance Benchmarks

## Measurement Environment

| Parameter | Value |
|-----------|-------|
| Device | Pixel 6a (emulated) |
| Android Version | 15 (API 35) |
| RAM | 6 GB |
| Storage | 128 GB UFS |
| Build Type | Release (minified, R8) |
| Network | WiFi + simulated 3G |

## Baseline Performance Targets

| Metric | Target | Status |
|--------|--------|--------|
| Cold startup | < 1.5 s | Pending measurement |
| Warm startup | < 500 ms | Pending measurement |
| Cached home render | < 300 ms | Pending measurement |
| Scroll FPS (100 items) | 60 FPS | Pending measurement |
| API p95 latency | < 500 ms | Pending measurement |
| API failure rate | < 1% | Pending measurement |
| Idle battery drain | < 1% per hour | Pending measurement |
| APK size | < 10 MB | Pending measurement |

## How to Run Benchmarks

### Macrobenchmark

```bash
# From the Kynetra project directory
cd benchmark
./gradlew :benchmark:connectedCheck -Pandroid.testInstrumentationRunnerArguments.package=in.kynetra.app
```

### Baseline Profile Generation

```bash
./gradlew :app:generateBaselineProfile
```

The generated baseline profile will be at:
`app/src/main/generated/baseline-prof.txt`

### Unit Tests

```bash
./gradlew :app:testDebugUnitTest
```

## Results

To be populated after running on physical hardware.

### Cold Startup Timeline (Target)

| Event | Time | Description |
|-------|------|-------------|
| Process start | 0 ms | Application process begins |
| Application.onCreate | < 50 ms | Hilt DI initialization |
| Splash screen shown | < 100 ms | Android SplashScreen API |
| Main activity created | < 300 ms | ViewModel creation, DB open |
| Cached content displayed | < 500 ms | Room query returns immediately |
| Network refresh starts | < 600 ms | Background async fetch |
| Network refresh completes | < 2.0 s | Depends on network speed |

### Scroll Performance Targets

| Scenario | Target FPS | Dropped Frames |
|----------|-----------|----------------|
| 24 notices per page | 60 FPS | < 1% |
| 100+ notices in cache | 60 FPS | < 2% |
| Rapid scroll (fling) | 60 FPS | < 5% |
