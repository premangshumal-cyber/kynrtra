# Performance Benchmarks

## Baseline (v1.1.1)

| Metric | Value | Method |
|--------|-------|--------|
| Cold startup | Not measured | N/A |
| Warm startup | Not measured | N/A |
| Scroll FPS (100 items) | Not measured | N/A |
| APK size | ~6 MB | Debug APK |

## Target (v1.2.0)

| Metric | Target | Status |
|--------|--------|--------|
| Cold startup | < 1.5 s | Pending measurement |
| Warm startup | < 500 ms | Pending measurement |
| Cached home render | < 300 ms | Pending measurement |
| Scroll FPS | 60 FPS | Pending measurement |
| APK size | < 10 MB | Pending measurement |
| API p95 latency | < 500 ms | Pending measurement |
| API failure rate | < 1% | Pending measurement |

## Measurement Methodology

Benchmarks should be measured using:
- Android Studio Profiler
- Macrobenchmark library
- Perfetto traces
- Physical device (mid-range, 4 GB RAM)
- Network: WiFi and simulated 3G
- Build type: Release (minified)

## Results

To be populated after testing on physical devices.
