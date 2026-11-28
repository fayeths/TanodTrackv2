package com.example.tanodtrack_v2

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

object CheckInRepository {
    private val db = FirebaseFirestore.getInstance()

    /**
     * Saves a check-in. Firestore keeps it on the phone first and uploads it
     * when a connection is available, so this also works offline.
     */
    fun save(checkIn: CheckIn) {
        db.collection("checkins")
            .document("${checkIn.patrolId}_${checkIn.checkpointId}")
            .set(checkIn)
    }

    /** Live list of the check-ins that belong to one patrol. */
    fun listenForPatrol(patrolId: String, onChange: (List<CheckIn>) -> Unit): ListenerRegistration {
        return db.collection("checkins")
            .whereEqualTo("patrolId", patrolId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onChange(snapshot.toObjects(CheckIn::class.java))
                }
            }
    }

    /** Live list of all check-ins made by one tanod. */
    fun listenForTanod(uid: String, onChange: (List<CheckIn>) -> Unit): ListenerRegistration {
        return db.collection("checkins")
            .whereEqualTo("tanodUid", uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onChange(snapshot.toObjects(CheckIn::class.java))
                }
            }
    }

    /** Live list of the latest check-ins (used by the official's reports). */
    fun listenRecent(onChange: (List<CheckIn>) -> Unit): ListenerRegistration {
        return db.collection("checkins")
            .orderBy("deviceTime", Query.Direction.DESCENDING)
            .limit(300)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onChange(snapshot.toObjects(CheckIn::class.java))
                }
            }
    }
}