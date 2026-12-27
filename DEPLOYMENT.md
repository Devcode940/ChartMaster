# Deployment Guide

This document covers everything needed to build, sign, test, and ship a release of
**Beyond the Candles** (ChartMaster): Firebase setup, release keystore management,
building artifacts, installing on devices, versioning, and a pre-release checklist.

## 1. Prerequisites

| Requirement | Notes |
|---|---|
| Android SDK | Platform 37, build tools, platform-tools (`adb`) |
| JDK 17+ | Required by the Android Gradle Plugin |
| Gradle wrapper | Included in the repo — use `./gradlew`, no local Gradle needed |
| Firebase project | With Firebase AI Logic enabled and App Check configured (see §2) |
| Release keystore | Generated once, stored securely (see §3) |

The app builds without `google-services.json` (the build uses a `WARN` passthrough
strategy), but **Firebase features (App Check, AI tutor) will not work at runtime**
until it is in place.

## 2. Firebase project setup

### 2.1 Create the app in the Firebase console

1. In the [Firebase console](https://console.firebase.google.com/), open your project.
2. Add an **Android** app with package name `com.aistudio.chartmaster.kqzmpw`
   (the `applicationId` in `app/build.gradle.kts`).
3. Download `google-services.json` and place it at **`app/google-services.json`**.
   This file is per-project and per-app — do not copy it between projects.

### 2.2 Enable Firebase AI Logic

- In the console, enable **AI Logic** for the project (AI > AI Logic) and make sure
  the models used by the tutor are available in your region/quota.
- The app uses **Firebase App Check to attest** every Gemini request — no API key is
  embedded in the app, which is why `.env.example` documents no `GEMINI_API_KEY`.
- The model IDs are build-config fields in `app/build.gradle.kts`
  (`PRIMARY_AI_MODEL`, `FALLBACK_AI_MODEL`). Change them here when upgrading models;
  a release build is required for the change to take effect on devices.

### 2.3 Configure App Check

- **Release builds** install the **reCAPTCHA** App Check provider. The site key is
  read from the string resource `recaptcha_site_key` in
  `app/src/main/res/values/firebase_applet_config.xml`.
  - Create a reCAPTCHA v2 **site key** in the Firebase console (App Check > reCAPTCHA
    provider) and put it in that resource.
  - Add the app's **package name** (`com.aistudio.chartmaster.kqzmpw`) to the site
    key's allowed domains/list so attestation passes for your app.
- **Debug builds** install the debug provider and accept a debug token passed via the
  launch-intent extra `FIREBASE_APPCHECK_DEBUG_TOKEN` (see `AppCheckInit.kt`). This is
  only for local testing — never rely on it in a release build.

## 3. Release keystore

The release signing config (`app/build.gradle.kts`) signs with:

- `keyAlias = "upload"`
- Store/key passwords from env vars `STORE_PASSWORD` / `KEY_PASSWORD`
- Keystore path from `KEYSTORE_PATH`, defaulting to `${rootDir}/my-upload-key.jks`

### 3.1 Generate the keystore (one time)

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass "$STORE_PASSWORD" \
  -keypass "$KEY_PASSWORD" \
  -dname "CN=Beyond the Candles Release, OU=Dev, O=ChartMaster, L=Nairobi, C=KE"
```

### 3.2 Secure it

- **Never commit the keystore.** `*.jks` / `*.keystore` are gitignored.
- Store it in a secret manager (CI secrets, a secure vault, or a password manager).
- If it is lost, you cannot update the app on distribution channels — you would have
  to publish a new app with a new applicationId.
- Rotate keys only by generating a new keystore and using the Play Console's key
  upgrade flow (with the old key stored securely until the upgrade is confirmed).

### 3.3 Provide credentials to the build

Copy `.env.example` to `.env` and set the values (`.env` is gitignored):

```bash
KEYSTORE_PATH=/secure/path/to/my-upload-key.jks
STORE_PASSWORD=...
KEY_PASSWORD=...
```

Or pass them inline:

```bash
KEYSTORE_PATH=... STORE_PASSWORD=... KEY_PASSWORD=... ./gradlew assembleRelease
```

## 4. Build release artifacts

```bash
# Debug build (debug keystore, no configuration needed)
./gradlew assembleDebug
# -> app/build/outputs/apk/debug/app-debug.apk

# Release build (requires keystore env vars)
./gradlew assembleRelease
# -> app/build/outputs/apk/release/app-release.apk

# Android App Bundle (required for Play Store uploads)
./gradlew bundleRelease
# -> app/build/outputs/bundle/release/app-release.aab
```

Release builds run **R8 minification**. If you add reflection-based code or see
minification-related crashes in release, add keep rules to `app/proguard-rules.pro`
and rebuild.

## 5. Install and verify on a device

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

Verify on a release build (debug App Check is **not** active in release):

1. Open the app and confirm it starts and the offline library loads.
2. Open the **AI Tutor**, pick a chart screenshot, and confirm a full
   educational breakdown streams back (this exercises App Check + AI Logic end to end).
3. Create a journal entry and confirm it persists after a force-stop/restart.
4. If upgrading an installed build, confirm the app starts without a crash —
   Room runs migrations on startup and **there is no destructive fallback**, so a
   missing migration fails immediately instead of silently wiping user data.

## 6. Versioning

Version metadata lives in `app/build.gradle.kts`:

```kotlin
versionCode = 1   // must increment for every store upload
versionName = "1.0"
```

- Bump **`versionCode`** for every release candidate uploaded to a store (Play
  requires strictly increasing version codes).
- Update **`versionName`** for user-visible releases.

## 7. Publishing

### Google Play

1. Build the **AAB** (`./gradlew bundleRelease`).
2. Upload `app-release.aab` in the Play Console (internal testing → closed →
   production track, per your rollout plan).
3. Release signing is handled by the keystore configured in §3 — no separate
   Play signing key setup is required as long as the same upload keystore is used.
4. Complete the store listing (the app ships with educational disclaimers in the UI;
   keep them consistent in the listing).

### Other channels

- For direct APK distribution (e.g. AI Studio preview), the signed
  `app-release.apk` from §4 is the artifact to share. Users must allow installs from
  unknown sources.

## 8. CI release builds

The included GitHub Actions workflow (`.github/workflows/build.yml`) runs lint and
tests. To also produce a signed release artifact, extend it with the signing secrets:

```yaml
- name: Assemble release
  run: ./gradlew bundleRelease --no-daemon
  env:
    KEYSTORE_PATH: ${{ secrets.KEYSTORE_PATH }}
    STORE_PASSWORD: ${{ secrets.STORE_PASSWORD }}
    KEY_PASSWORD: ${{ secrets.KEY_PASSWORD }}
```

`google-services.json` must be available to the build (committed to the repo for
internal builds, or provided as a secret and written to `app/google-services.json`
before the Gradle step).

## 9. Pre-release checklist

- [ ] `./gradlew lint testDebugUnitTest` passes.
- [ ] `google-services.json` matches the target Firebase project and applicationId.
- [ ] reCAPTCHA site key is set in `firebase_applet_config.xml` and its allowed
      domain/package list includes `com.aistudio.chartmaster.kqzmpw`.
- [ ] AI Logic is enabled in the Firebase console and the model IDs in
      `app/build.gradle.kts` are current and available in the region.
- [ ] Release keystore env vars are set (and keystore is not committed).
- [ ] `versionCode` incremented.
- [ ] Release build installed on a device: library loads, AI tutor completes a
      request, journal entry persists, upgrade path from the previous version
      starts without a migration crash.

## 10. Troubleshooting

| Symptom | Likely cause / fix |
|---|---|
| Build succeeds but app crashes on startup with Firebase errors | `google-services.json` missing or mismatched — provide the correct file for the target applicationId. |
| AI tutor fails with App Check / attestation errors | Site key mismatch or package not allowed in the reCAPTCHA allowed list; confirm the console App Check config for release builds. |
| AI tutor fails with 403 / quota errors | AI Logic not enabled, model unavailable in region, or quota exhausted in the console. |
| Release crash that does not happen in debug | R8 minification — add keep rules in `app/proguard-rules.pro`. |
| App crashes on upgrade with "A migration from X to Y was required" | Schema change without a migration — add the `Migration` and rebuild; never add `fallbackToDestructiveMigration` to work around this. |
| Signing error during release build | `KEYSTORE_PATH`/passwords wrong or keystore missing/alias mismatch (`upload`). |
