package com.example.tanodtrack_v2

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object ScheduleRepository {
    private val db = FirebaseFirestore.getInstance()

    private fun sorted(list: List<Schedule>): List<Schedule> =
        list.sortedWith(
            compareByDescending<Schedule> { it.date }.thenByDescending { it.startTime }
        )

    fun create(schedule: Schedule) {
        val ref = db.collection("schedules").document()
        ref.set(schedule.copy(id = ref.id))
    }

    /** Overwrites an existing schedule (schedule.id must be set). onResult(null) on success. */
    fun update(schedule: Schedule, onResult: (String?) -> Unit = {}) {
        db.collection("schedules").document(schedule.id).set(schedule)
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(it.message ?: "Could not update schedule") }
    }

    fun delete(id: String) {
        db.collection("schedules").document(id).delete()
    }

    /** All schedules (official). */
    fun listenAll(onChange: (List<Schedule>) -> Unit): ListenerRegistration {
        return db.collection("schedules").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                onChange(sorted(snapshot.toObjects(Schedule::class.java)))
            }
        }
    }

    /** Schedules assigned to one tanod, alone or as part of a batch. */
    fun listenForTanod(uid: String, onChange: (List<Schedule>) -> Unit): ListenerRegistration {
        var asTanod = emptyList<Schedule>()
        var asMember = emptyList<Schedule>()

        fun publish() {
            onChange(sorted((asTanod + asMember).distinctBy { it.id }))
        }

        val r1 = db.collection("schedules")
            .whereEqualTo("tanodUid", uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    asTanod = snapshot.toObjects(Schedule::class.java)
                    publish()
                }
            }
        val r2 = db.collection("schedules")
            .whereArrayContains("memberUids", uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    asMember = snapshot.toObjects(Schedule::class.java)
                    publish()
                }
            }
        return ListenerRegistration {
            r1.remove()
            r2.remove()
        }
    }
}