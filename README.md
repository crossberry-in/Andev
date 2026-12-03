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

## Development branch

Implementation work: `feature/embedded-devtools`.
