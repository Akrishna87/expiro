# Expiro

A simple Android app to track what you have and when it expires.

- Add an item with **name**, **count**, **weight per unit** (g, kg, ml, l) and **expiry date**
- Get a **notification** before it expires (you choose how many days) and again on the expiry day
- Mark items as **used up** (from the app or straight from the notification) and restore them later
- Items are stored on the phone, with no account. Internet is only used to look up a scanned barcode on Open Food Facts and to download the text reader

Requires Android 8.0 (API 26) or newer.

## Install (friends & family)

1. Open the [Releases](../../releases) page on your phone and download the latest `expiro-vX.Y.Z.apk`.
2. Tap the file. If Android asks, allow "Install unknown apps" for your browser/files app.
3. Open Expiro and allow notifications when asked.

## Build

```
./gradlew assembleDebug
```

Needs JDK 17 and the Android SDK (compileSdk 34). CI runs the unit tests and a debug build on every pull request.

## Publishing a release

Updates must be signed with the same key every time, so keep the keystore safe (never commit it).

1. Create a keystore once:
   `keytool -genkeypair -v -keystore expiro.jks -alias expiro -keyalg RSA -keysize 2048 -validity 10000`
2. Add these repository secrets (Settings → Secrets and variables → Actions):
   - `EXPIRO_KEYSTORE_BASE64` — output of `base64 -w0 expiro.jks`
   - `EXPIRO_KEYSTORE_PASSWORD`
   - `EXPIRO_KEY_ALIAS` (e.g. `expiro`)
   - `EXPIRO_KEY_PASSWORD`
3. That's it. Every push to `main` (except docs-only changes) builds a signed APK and publishes it as a new
   GitHub Release, tagged `v<MAJOR_MINOR>.<run number>` (see `.github/workflows/build.yml`).
   The newest APK is always at `https://github.com/<owner>/expiro/releases/latest`.

## How reminders work

A background job runs daily around the reminder time (09:00 by default) and notifies once when an item enters the reminder window and once on the expiry day. Changing the setting or adding an item triggers an immediate check.
