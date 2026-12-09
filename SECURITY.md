# Kynetra Security Policy

## Supported Versions

| Version | Supported |
|---------|-----------|
| 1.2.0+  | Yes       |
| 1.1.1   | No        |

## Security Features

- **HTTPS only**: All API communication uses HTTPS with certificate validation
- **Network Security Config**: Cleartext traffic disabled, system CAs only
- **Certificate Pinning**: OkHttp certificate pinner for kynetra.in
- **Secure updates**: APK updates verified with SHA-256 checksum and signing certificate comparison
- **FileProvider**: Secure file sharing for APK updates with restricted authority
- **Encrypted preferences**: User preferences stored using Android Security/Crypto (EncryptedSharedPreferences)
- **No WebView**: External links open in Chrome Custom Tabs, not embedded WebView
- **Minimal permissions**: Only INTERNET, ACCESS_NETWORK_STATE, REQUEST_INSTALL_PACKAGES, WAKE_LOCK
- **No credentials**: No administrative credentials or secrets embedded in the app
- **Input validation**: API responses validated for structure and size limits
- **URL validation**: External URLs validated before opening

## Reporting a Vulnerability

Please report security issues to the project maintainers. Do not disclose vulnerabilities publicly until they have been addressed.

## Data Collection

The app does not collect personal data. All data (notices, bookmarks, recent searches) is stored locally on the device.

## Dependency Scanning

GitHub Actions runs `lint` which includes security checks. Dependencies are kept up to date via Dependabot configuration.
