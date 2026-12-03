# Embedded Chrome DevTools integration

## Current implementation boundary

This repository started as an empty Android project. The current app is a native
Kotlin WebView browser shell with:

- URL/search field and overflow menu.
- Developer Tools menu entry and in-app console log viewer.
- WebView remote debugging enabled in debug builds only.

This is **not yet full embedded Chrome DevTools**. Android WebView exposes a
remote debugging target, but does not expose Chromium's internal
`DevToolsWindow` Android API to an ordinary application. The Elements,
Network, Sources, breakpoints, and full protocol panels are therefore not
implemented by this scaffold.

## Required route for full embedded DevTools

Use a matching Chromium source checkout (the intended upstream is
`kiwibrowser/src.next`, branch `kiwi`) and integrate the DevTools frontend
inside that Chromium browser build.

1. Pin the exact Chromium commit and DevTools frontend revision. Do not mix
   frontend resources from a different Chromium milestone.
2. Confirm the Android DevTools entry points and GN targets in that checkout.
   Chromium APIs and file paths differ between milestones.
3. Enable the Android DevTools frontend feature in the Chromium build.
4. Add the browser menu command to the Chromium Android browser UI.
5. Route the selected tab's `WebContents` to Chromium's native DevTools window
   implementation. Keep the inspected target bound to the active tab.
6. Bundle the matching DevTools frontend resources into the APK; do not load
   privileged frontend code from an arbitrary remote URL.
7. Add an Android full-screen DevTools host/activity and lifecycle handling.
8. Test Elements, Console, Network, Sources, breakpoints, navigation, tab
   switching, rotation, process death, and release-build security.

The exact Java/JNI/C++ APIs must be taken from the pinned Chromium revision.
Do not paste modern Chromium JNI signatures into Chromium 105 without checking
the source tree.

## WebView remote debugging (development fallback)

For local development, this app calls
`WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)`. Connect a device
to a desktop with USB debugging, then open `chrome://inspect` in desktop
Chrome and inspect the Andev WebView.

Official documentation:
- https://developer.chrome.com/docs/devtools/remote-debugging/
- https://developer.chrome.com/docs/devtools/remote-debugging/webviews/

Never enable WebView debugging unconditionally in a production release.
