package com.example.tanodtrack_v2

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

object FindingRepository {
    private val db = FirebaseFirestore.getInstance()

    /** onResult(null) when Firestore confirms the write, otherwise an error message. */
    fun save(finding: Finding, onResult: (String?) -> Unit = {}) {
        val ref = db.collection("findings").document()
        ref.set(finding.copy(id = ref.id))
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(it.message ?: "Could not save finding") }
    }

    /** Live list of the findings of one patrol, newest first. */
    fun listenForPatrol(
        patrolId: String,
        onChange: (List<Finding>) -> Unit
    ): ListenerRegistration {
        return db.collection("findings")
            .whereEqualTo("patrolId", patrolId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onChange(
                        snapshot.toObjects(Finding::class.java).sortedByDescending { it.deviceTime }
                    )
                }
            }
    }

    /**
     * A tanod's findings: the ones they reported, plus the ones reported for their
     * schedules (so batch members see what their head reported). Newest first.
     * Firestore allows at most 30 ids in the schedule query.
     */
    fun listenForTanod(
        uid: String,
        scheduleIds: List<String>,
        onChange: (List<Finding>) -> Unit
    ): ListenerRegistration {
        var own = emptyList<Finding>()
        var forSchedules = emptyList<Finding>()

        fun publish() {
            onChange((own + forSchedules).distinctBy { it.id }.sortedByDescending { it.deviceTime })
        }

        val r1 = db.collection("findings")
            .whereEqualTo("reporterUid", uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    own = snapshot.toObjects(Finding::class.java)
                    publish()
                }
            }
        val ids = scheduleIds.distinct().take(30)
        val r2 = if (ids.isEmpty()) null else db.collection("findings")
            .whereIn("scheduleId", ids)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    forSchedules = snapshot.toObjects(Finding::class.java)
                    publish()
                }
            }
        return ListenerRegistration {
            r1.remove()
            r2?.remove()
        }
    }

    /** Latest findings from everyone (official). */
    fun listenRecent(onChange: (List<Finding>) -> Unit): ListenerRegistration {
        return db.collection("findings")
            .orderBy("deviceTime", Query.Direction.DESCENDING)
            .limit(200)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onChange(snapshot.toObjects(Finding::class.java))
                }
            }
    }
}