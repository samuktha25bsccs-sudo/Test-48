package com.autiroutine.app.data.remote

import android.content.Context
import android.net.Uri
import android.util.Log
import com.autiroutine.app.data.model.ActivityCompletion
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.File

/**
 * Drop-in Firebase implementation of the sync seam.
 *
 * Copy this file over `app/src/main/java/com/autiroutine/app/data/remote/FirebaseSyncAdapter.kt`
 * after adding `google-services.json`, the Google Services plugin and the Firebase BOM
 * (see firebase/README.md). All cloud documents live strictly under `families/{uid}`,
 * enforced by `firestore.rules` and `storage.rules`.
 */
class FirebaseSyncAdapter(context: Context) {
    private val hasFirebaseConfig = runCatching {
        context.resources.getIdentifier("google_app_id", "string", context.packageName) != 0
    }.getOrDefault(false)

    init {
        if (hasFirebaseConfig) runCatching { FirebaseApp.initializeApp(context) }
    }

    private val auth: FirebaseAuth? = if (hasFirebaseConfig) runCatching { FirebaseAuth.getInstance() }.getOrNull() else null
    private val firestore: FirebaseFirestore? = if (hasFirebaseConfig) runCatching { FirebaseFirestore.getInstance() }.getOrNull() else null
    private val storage: FirebaseStorage? = if (hasFirebaseConfig) runCatching { FirebaseStorage.getInstance() }.getOrNull() else null

    val isConfigured: Boolean get() = hasFirebaseConfig && auth != null && firestore != null

    fun pushCompletion(completion: ActivityCompletion) {
        if (!isConfigured || auth?.currentUser == null) return
        val uid = auth.currentUser?.uid ?: return
        firestore?.collection("families")?.document(uid)
            ?.collection("completions")?.document(completion.id.toString())
            ?.set(completion)
            ?.addOnFailureListener { Log.w("Autiroutine", "Cloud sync failed; kept local copy", it) }
    }

    fun uploadPicture(localPath: String, onResult: (String?) -> Unit) {
        if (!isConfigured || storage == null || auth?.currentUser == null) {
            onResult(localPath)
            return
        }
        val uid = auth.currentUser?.uid ?: return onResult(localPath)
        val localFile = File(localPath)
        if (!localFile.exists()) return onResult(localPath)
        val ref = storage.reference.child("families/$uid/pictures/${System.currentTimeMillis()}.jpg")
        ref.putFile(Uri.fromFile(localFile))
            .addOnSuccessListener { ref.downloadUrl.addOnSuccessListener { onResult(it.toString()) } }
            .addOnFailureListener { onResult(localPath) }
    }

    fun unsubscribe() {
        // No active listeners; sign-out resets local cache only.
    }
}
