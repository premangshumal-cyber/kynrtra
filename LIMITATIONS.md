# Known Limitations

1. **No release signing keystore**: Debug signing only. CI release workflow is configured but requires KEYSTORE_BASE64, KEYSTORE_PASSWORD, and KEY_PASSWORD GitHub secrets.

2. **No Firebase Cloud Messaging configured**: FCM dependency is added but google-services.json and push handling are not implemented.

3. **No Baseline Profile measured**: BaselineProfileGenerator exists but hasn't been run on a physical device. No baseline-prof.txt generated yet.

4. **No UI instrumentation tests**: Espresso tests not yet written.

5. **Debounced search not fully wired**: SearchViewModel has debouncedSearch method but SearchFragment uses simple TextWatcher debounce.

6. **No recent searches history UI fully integrated**: RecentSearchAdapter created but search result navigation not yet connected.

7. **Single source of truth dependency**: App depends on kynetra.in API availability. Offline mode shows cached data only.

8. **No Google Play distribution**: Direct APK distribution only. Play Store would require separate build without REQUEST_INSTALL_PACKAGES.

9. **Limited cache eviction**: Room database and HTTP cache have no automatic size-based eviction policies beyond defaults.

10. **Certificate pins need updating**: The SHA-256 pin in CertificatePinning.kt is a placeholder and must be replaced with the actual public key hash of kynetra.in's SSL certificate.

11. **No search filter chips**: Subject, state, and status filter chips not yet implemented on home screen.

12. **No "closing soon" banner**: Urgent notices are flagged but no dedicated banner section exists.

## Infrastructure Requirements

- GitHub repository with secrets configured for release signing
- Physical Android device or emulator for Macrobenchmark testing
- kynetra.in API backend (existing, no changes required)
- SSL certificate pin must be updated when certificate is renewed
