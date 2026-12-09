# Known Limitations

1. **No release signing configured**: Debug signing only. Release builds require a permanent keystore configured via CI secrets.

2. **No Firebase Cloud Messaging configured**: FCM dependency is added but not configured with google-services.json or push handling.

3. **No Baseline Profiles**: Macrobenchmark not yet set up. Startup optimisation is manual.

4. **No UI instrumentation tests**: Espresso tests not yet written.

5. **Debounced search not implemented**: Search sends request on submit only, not on text change.

6. **No recent searches history**: Search history not persisted.

7. **Single source of truth dependency**: App depends on kynetra.in API availability. Offline mode shows cached data only.

8. **No Google Play distribution**: Direct APK distribution only. Play Store would require separate build without REQUEST_INSTALL_PACKAGES.

9. **Limited cache eviction**: Room database has no automatic size-based eviction implemented.

10. **No certificate pinning**: HTTPS is used but certificate pinning is not implemented.
