# ExpiryHub

ExpiryHub is a private, offline-first Android expiry reminder built with Kotlin and Jetpack Compose.

## Stack

- Material 3 / Compose, Navigation Compose
- MVVM with domain, data, and UI layers
- Room, StateFlow, Hilt, WorkManager, DataStore
- Local JSON/CSV export and import
- Minimum Android 8 (API 26), target/compile API 35, Java 17

## Build

1. Install Android Studio with Android SDK 35 and JDK 17.
2. Open the repository and allow Gradle sync to finish.
3. Run `./gradlew test` and `./gradlew assembleDebug`.
4. For release, create a private upload key and configure signing through local/CI secrets. Never commit keys.
5. Build the Play bundle with `./gradlew bundleRelease`.

### Local release signing

Create the upload key locally; the command prompts for passwords without placing them in shell history:

```bash
mkdir -p release
keytool -genkeypair -v -keystore release/expiryhub-upload-key.jks -alias expiryhub-upload -keyalg RSA -keysize 2048 -validity 10000
cp keystore.properties.example keystore.properties
nano keystore.properties
chmod 600 keystore.properties release/expiryhub-upload-key.jks
```

Enter the same local values in `keystore.properties`, then run `./gradlew bundleRelease`. Both the real properties file and `release/` directory are ignored by Git. Back up the JKS and credentials in a password manager and secure offline storage; losing the upload key complicates future updates.

## Privacy and permissions

The app contains no internet permission and integrates no ads, analytics, login, cloud, or tracking SDK. Data stays in Room/DataStore and user-selected local files. It declares `POST_NOTIFICATIONS` for local reminders and `USE_BIOMETRIC` for the optional Android-managed app lock. Photos use Android's system document picker, so broad storage and camera permissions are not requested. ExpiryHub never receives or stores biometric or device-credential data.

The manifest excludes application data from cloud backup while allowing encrypted device-to-device transfer. Re-review Play Data Safety and third-party dependencies before every release. With the current dependency set, user data is neither collected nor shared.

## Release checklist

- Replace the package name if ownership requires it and reserve it in Play Console.
- Add localized store listing, screenshots, feature graphic, support contact, and a publicly hosted privacy-policy URL (Play requires a URL even though the policy is also in-app).
- Complete content rating, app access, ads, target audience, and Data Safety forms.
- Verify notification behavior on Android 13+ and request permission in context before enabling reminders.
- Test backup import on a disposable dataset; import intentionally replaces existing items.
- Run unit tests, lint, release bundle, and Play pre-launch report.

## Architecture

`domain` owns models, repository contracts, and query logic. `data` implements Room, preferences, and backup. `ui` contains screen state and Compose. `notification` performs one unique daily local expiry check. This separation keeps future features testable without replacing the structure.
