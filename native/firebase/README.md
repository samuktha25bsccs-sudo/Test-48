# Firebase setup (optional cloud sync)

Autiroutine works **100% offline** out of the box using Room (SQLite) + DataStore.
A complete Firebase Authentication, Cloud Firestore and Firebase Storage sync adapter is
included here (`FirebaseSyncAdapter.kt`) so cloud sync can be enabled without changing any
UI or repository code.

## Steps

1. Create a Firebase project at <https://console.firebase.google.com>.
2. Enable **Authentication → Email/Password**, **Cloud Firestore**, and **Storage**.
3. Register the Android app with package name `com.autiroutine.app` and download
   `google-services.json` into `app/google-services.json`.
4. In `app/build.gradle.kts`, add the Google Services plugin at the top of the `plugins` block:

   ```kotlin
   id("com.google.gms.google-services") version "4.4.2" apply false
   ```

   and apply `id("com.google.gms.google-services")` in the module plugins block.
5. Copy `FirebaseSyncAdapter.kt` from this folder over
   `app/src/main/java/com/autiroutine/app/data/remote/FirebaseSyncAdapter.kt`.
6. Deploy `firestore.rules` and `storage.rules` from this folder to your Firebase project.

## Security model

- Every family document is stored under `families/{uid}/...` where `uid` is the signed-in
  parent's Firebase Auth UID.
- `firestore.rules` grants read/write only when `request.auth.uid == uid` and denies all
  other paths.
- `storage.rules` allows only the owner to upload images under `families/{uid}/pictures/`,
  limited to 5 MB and `image/*` MIME types.
- Locally, every profile, activity, card, completion and reward is scoped by `parentId` /
  `childId`, and passwords are salted and hashed with PBKDF2WithHmacSHA256 (100,000 iterations).

Never commit `google-services.json` or a signing keystore to a public repository.
