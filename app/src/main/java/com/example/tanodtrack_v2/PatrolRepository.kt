package com.example.tanodtrack_v2

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

object PatrolRepository {
    private val db = FirebaseFirestore.getInstance()

    /** Creates the patrol record. The id is made on the phone, so this works offline too. */
    fun start(schedule: Schedule, user: AppUser): Patrol {
        val ref = db.collection("patrols").document()
        val patrol = Patrol(
            id = ref.id,
            scheduleId = schedule.id,
            tanodUid = user.uid,
            tanodName = user.name,
            routeId = schedule.routeId,
            startTime = System.currentTimeMillis(),
            status = "ongoing",
            scheduledEnd = PatrolTime.endOf(schedule)
        )
        ref.set(patrol)
        return patrol
    }

    fun end(patrolId: String) {
        db.collection("patrols").document(patrolId).update(
            mapOf(
                "status" to "completed",
                "endTime" to System.currentTimeMillis()
            )
        )
    }

    /** Closes a patrol whose schedule window ran out. End time = the scheduled end. */
    fun autoClose(patrol: Patrol) {
        db.collection("patrols").document(patrol.id).update(
            mapOf(
                "status" to "completed",
                "endTime" to patrol.scheduledEnd,
                "autoClosed" to true
            )
        )
    }

    /** All patrols of one tanod, newest first. */
    fun listenForTanod(uid: String, onChange: (List<Patrol>) -> Unit): ListenerRegistration {
        return db.collection("patrols")
            .whereEqualTo("tanodUid", uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onChange(
                        snapshot.toObjects(Patrol::class.java).sortedByDescending { it.startTime }
                    )
                }
            }
    }

    /** Latest patrols from everyone (official's reports). */
    fun listenRecent(onChange: (List<Patrol>) -> Unit): ListenerRegistration {
        return db.collection("patrols")
            .orderBy("startTime", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    onChange(snapshot.toObjects(Patrol::class.java))
                }
            }
    }
}