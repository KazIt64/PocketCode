# Pocket Code

A fully native Android code editor with a built-in Linux environment.

## ⚠️ No WebViews

Pocket Code is 100% native Kotlin / Jetpack Compose. There is **no WebView,
no HTML/JS, no Capacitor, no Cordova, and no web runtime**. The code editor is
[Sora Editor](https://github.com/Rosemoon/sora-editor) (native Android View)
hosted via `AndroidView`. The terminal uses Termux's `terminal-emulator` and
`terminal-view` libraries with a native PTY.

## Linux environment (proot)

Pocket Code bundles **proot** (GPLv2+) to provide a rootless Linux environment
inside the app, using an Alpine (default) or Debian rootfs.

### How proot works on Android

Android 10+ (API 29+) mounts the app's data directory (`filesDir`, `cacheDir`)
as **noexec**, so binaries cannot be executed directly from there. To work
around this:

1. `proot` is cross-compiled as a native shared library (`libproot.so`) for
   `arm64-v8a` (primary) and `x86_64` (emulators).
2. It is shipped in `app/src/main/jniLibs/<abi>/libproot.so` with
   `android:extractNativeLibs="true"` in `AndroidManifest.xml`.
3. The installer extracts it to `applicationInfo.nativeLibraryDir`
   (e.g. `/data/app/~~/lib/arm64/`), which is executable.
4. `ProcessBuilder` runs proot from that directory.

### GPL license

proot is licensed under **GPLv2+**. Because it is distributed inside the APK,
the APK is a combined work under GPL. You must:

- Make the corresponding source code available (app source + proot source/build
  scripts)
- Include the GPL license text and copyright notices
- Provide a written offer to supply source on physical medium for at least 3
  years

The GPL notice is shown in **Settings > License** and in `NOTICE`.

Termux terminal libraries are Apache 2.0 (permissive, no copyleft).

## Supported ABIs

| ABI | Target |
|-----|--------|
| arm64-v8a | Physical Android devices (primary) |
| x86_64 | Android emulators |

`armeabi-v7a` and `x86` can be added on request (increases APK size).

## minSdk / targetSdk

- **minSdk 26** (Android 8.0)
- **targetSdk 35** (Android 15)

### Consequences of targetSdk 35 for executing binaries

- Stricter background service restrictions: the terminal/proot server must run
  in a foreground service with a persistent notification (`FOREGROUND_SERVICE_DATA_SYNC`).
- Android 12+ phantom-process killer may terminate long-running background
  processes. The foreground service mitigates this but cannot guarantee
  survival of arbitrary long-running Linux processes.
- Foreground service types must be declared in `AndroidManifest.xml` and
  requested at runtime.

## Modules

| Module | Responsibility |
|--------|---------------|
| `:app` | Compose UI, Navigation, Hilt DI, main activity |
| `:core` | Data models, Room database, DataStore settings |
| `:editor` | Sora Editor integration, syntax highlighting |
| `:terminal` | Termux terminal-emulator/view, PTY, extra-keys row |
| `:linux` | proot manager, rootfs download/unpack, foreground service |
| `:project` | Project folders, SAF import/export, file watching |

## Building

APK builds are handled by **GitHub Actions** (`.github/workflows/build-apk.yml`).
Push to `main` or open a PR to build the debug APK automatically.

To build locally you need the Android SDK and NDK:

```bash
./gradlew assembleDebug
```

## Sizes tested

- 360×640 (compact phone)
- 412×915 (tall phone)
- 673×841 (foldable)
- 800×1280 (tablet portrait)
- 1280×800 (tablet landscape)

## Known limits

- proot is GPLv2+ — source availability obligations apply.
- targetSdk 35 foreground-service restrictions apply.
- No WebView: HTML preview opens in the system browser / Chrome Custom Tab.
- Rootfs download on first launch (~5 MB Alpine, larger for Debian).
- Network inside proot depends on Android network permissions and DNS.

## License

This project is licensed under GPLv2+ (due to proot bundling).
Termux libraries: Apache 2.0. Sora Editor: MIT. All other code: see individual
file headers.
