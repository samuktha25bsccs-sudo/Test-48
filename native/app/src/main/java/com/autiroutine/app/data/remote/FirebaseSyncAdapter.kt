package com.autiroutine.app.data.remote

import android.content.Context
import com.autiroutine.app.data.model.ActivityCompletion

/**
 * Cloud sync seam.
 *
 * The shipped app is fully functional offline using Room (SQLite) + DataStore as its
 * authoritative store, so it works without any Google services or network connection.
 *
 * To turn on Firebase Authentication, Cloud Firestore and Firebase Storage cloud sync:
 *  1. Follow `firebase/README.md` to add `google-services.json` and the Firebase dependencies.
 *  2. Replace this file with `firebase/FirebaseSyncAdapter.kt` (a drop-in, family-scoped
 *     implementation with the same API using FirebaseAuth, FirebaseFirestore and FirebaseStorage).
 *
 * Until then, all calls are safe no-ops that preserve the local file path / local data.
 */
class FirebaseSyncAdapter(@Suppress("UNUSED_PARAMETER") context: Context) {
    val isConfigured: Boolean get() = false

    fun pushCompletion(completion: ActivityCompletion) {
        // Local persistence is handled by AppRepository through Room.
    }

    fun uploadPicture(localPath: String, onResult: (String?) -> Unit) {
        onResult(localPath)
    }

    fun unsubscribe() {
        // No active cloud listeners in offline mode.
    }
}
