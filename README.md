# Andev

Android WebView browser starter with an in-app Developer Tools entry point.

## Current features

- Native Android/Kotlin browser shell.
- URL and search field.
- Three-dot menu with New tab, Reload, Share, and Developer Tools.
- WebView JavaScript and DOM storage enabled.
- Debug-build-only WebView remote debugging.
- Initial in-app console log viewer.

## Build

Requirements: JDK 17, Android SDK Platform 35, Android SDK Build Tools, and Gradle 8.9 or a compatible wrapper.

```sh
gradle assembleDebug
```

Install:

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## DevTools status

The current Developer Tools screen is an initial shell and console log viewer,
not the complete Chrome DevTools frontend. Full embedded Elements, Network,
Sources, and debugger panels require integrating the matching Chromium source
tree and its DevTools frontend/CDP backend. See
[Chromium DevTools integration notes](docs/CHROMIUM_DEVTOOLS_INTEGRATION.md).

For development-only remote inspection, connect the device to desktop Chrome
with USB debugging and open `chrome://inspect`. WebView debugging is disabled
in release builds.

## CI and releases

GitHub Actions (`.github/workflows/android-build.yml`) builds debug and release
APKs on every push and pull request and uploads them as workflow artifacts.

To publish a GitHub Release with the APKs attached, push a version tag:

```sh
git tag v0.1.0
git push origin v0.1.0
```

The tag name (without the leading `v`) becomes `versionName`; the workflow run
number becomes `versionCode`.

### Release signing (optional)

Add these repository secrets to sign the release APK with your own key:

| Secret | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | `base64 -w0 release.jks` |
| `ANDROID_KEYSTORE_PASSWORD` | keystore password |
| `ANDROID_KEY_ALIAS` | key alias |
| `ANDROID_KEY_PASSWORD` | key password |

Create a keystore with:

```sh
keytool -genkeypair -v -keystore release.jks -alias andev \
  -keyalg RSA -keysize 2048 -validity 10000
```

Without these secrets the release APK is signed with the CI debug key: it
installs fine but is not suitable for Play Store distribution, and updates
between different CI runs may require uninstalling first.
