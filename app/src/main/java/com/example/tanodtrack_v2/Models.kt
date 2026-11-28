package com.example.tanodtrack_v2

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class AppUser(
    val uid: String = "",
    val name: String = "",
    val role: String = "",      // "tanod" or "official"
    val barangay: String = ""
)

data class Schedule(
    val id: String = "",
    val tanodUid: String = "",
    val tanodName: String = "",
    val routeId: String = "",
    val date: String = "",        // yyyy-MM-dd
    val startTime: String = "",   // HH:mm
    val endTime: String = "",     // HH:mm
    // Batch fields. Empty = a normal single-tanod schedule.
    val memberUids: List<String> = emptyList(),
    val memberNames: List<String> = emptyList(),
    val headUid: String = ""
)

data class Patrol(
    val id: String = "",
    val scheduleId: String = "",
    val tanodUid: String = "",
    val tanodName: String = "",
    val routeId: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L,        // 0 while the patrol is still ongoing
    val status: String = "ongoing", // "ongoing" or "completed"
    val scheduledEnd: Long = 0L,   // when the schedule window closes (0 = unknown, never expires)
    val autoClosed: Boolean = false // true if closed because the time ran out
)

data class CheckIn(
    val patrolId: String = "",
    val checkpointId: String = "",
    val checkpointName: String = "",
    val routeId: String = "",
    val tanodUid: String = "",
    val tanodName: String = "",
    val rssi: Int = 0,
    val deviceTime: Long = 0L,                 // phone clock, set at the moment of check-in
    @ServerTimestamp val serverTime: Date? = null  // filled in by Firebase when it syncs
)

data class Finding(
    val id: String = "",
    val patrolId: String = "",
    val scheduleId: String = "",
    val routeId: String = "",
    val checkpointId: String = "",     // "" = not tied to a checkpoint
    val checkpointName: String = "",
    val category: String = "",         // id from FindingCategories
    val note: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val deviceTime: Long = 0L,
    @ServerTimestamp val serverTime: Date? = null
)