# Google Play Data Safety — ExpiryHub 1.0.0

Answers for the current source and dependency set. Review again before every release.

## Data collection and security

- Does the app collect or share any required user data types? **No**
- Is all user data encrypted in transit? **Not applicable — no data is transmitted**
- Does the app provide a way for users to request deletion? **Yes — Settings > Delete all data**
- Independent security review: **No**

## Data types

Mark every Play data category as **Not collected** and **Not shared**. Item names, notes, quantities, expiry dates, and optional photos are processed and stored only on-device. User-initiated JSON/CSV export is local processing and is not developer collection.

## Verification evidence

- Manifest has no `INTERNET` permission.
- No analytics, ads, crash reporting, account, cloud, or tracking SDK.
- Photo selection uses the Android system picker.
- Cloud backup is excluded; encrypted device-to-device transfer remains enabled.
- `POST_NOTIFICATIONS` is declared for user-enabled local reminders.
- `USE_BIOMETRIC` supports the optional Android-managed app lock. Biometric and device-credential values are never available to or collected by ExpiryHub.
