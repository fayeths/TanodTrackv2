package com.example.tanodtrack_v2

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    /** Calls onResult(user, null) on success or onResult(null, errorMessage) on failure. */
    /** The signed-in Firebase user's profile, or null if nobody is signed in. */
    fun restoreSession(onResult: (AppUser?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(null)
            return
        }
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val user = doc.toObject(AppUser::class.java)?.copy(uid = uid)
                onResult(if (user == null || user.role.isBlank()) null else user)
            }
            .addOnFailureListener { onResult(null) }
    }
    fun login(email: String, password: String, onResult: (AppUser?, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                if (uid == null) {
                    onResult(null, "Login failed")
                    return@addOnSuccessListener
                }
                db.collection("users").document(uid).get()
                    .addOnSuccessListener { doc ->
                        val user = doc.toObject(AppUser::class.java)?.copy(uid = uid)
                        if (user == null || user.role.isBlank()) {
                            auth.signOut()
                            onResult(null, "No profile found for this account")
                        } else {
                            onResult(user, null)
                        }
                    }
                    .addOnFailureListener { onResult(null, it.message ?: "Could not load profile") }
            }
            .addOnFailureListener { onResult(null, it.message ?: "Login failed") }
    }

    /** All users whose role is "tanod" (for the official's schedule form). */
    fun listTanods(onResult: (List<AppUser>) -> Unit) {
        db.collection("users").whereEqualTo("role", "tanod").get()
            .addOnSuccessListener { snap ->
                onResult(
                    snap.documents
                        .mapNotNull { doc -> doc.toObject(AppUser::class.java)?.copy(uid = doc.id) }
                        .sortedBy { it.name }
                )
            }
    }

    fun currentEmail(): String? = auth.currentUser?.email

    fun logout() {
        auth.signOut()
    }
}