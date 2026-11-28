package com.example.tanodtrack_v2

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.firestore.ListenerRegistration

/** Must match the limit in PatrolRepository.listenRecent. */
private const val TRACKER_PATROL_LIMIT = 30

enum class TrackerStatus(val label: String) {
    InProgress("In Progress"),
    Complete("Complete"),
    Incomplete("Incomplete"),
    NotStarted("Not Started")
}

enum class ScheduleStatus(val label: String) {
    Upcoming("Upcoming"),
    InProgress("In Progress"),
    Completed("Completed"),
    Incomplete("Incomplete"),
    NotStarted("Not Started")
}

sealed class TrackerItem {
    abstract val status: TrackerStatus
    abstract val sortTime: Long
    abstract val tanodName: String
    abstract val routeId: String

    data class PatrolItem(
        val patrol: Patrol,
        override val status: TrackerStatus
    ) : TrackerItem() {
        override val sortTime: Long get() = patrol.startTime
        override val tanodName: String get() = patrol.tanodName
        override val routeId: String get() = patrol.routeId
    }

    data class NoPatrolItem(
        val schedule: Schedule,
        val memberUid: String,
        val memberName: String
    ) : TrackerItem() {
        override val status: TrackerStatus = TrackerStatus.NotStarted
        override val sortTime: Long get() = scheduleStartMillis(schedule)
        override val tanodName: String get() = memberName
        override val routeId: String get() = schedule.routeId
    }
}

fun initialsOf(name: String): String =
    name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

class OfficialController(val user: AppUser) {

    private var registrations: List<ListenerRegistration> = emptyList()

    var schedules by mutableStateOf<List<Schedule>>(emptyList())
    var patrols by mutableStateOf<List<Patrol>>(emptyList())
    var checkIns by mutableStateOf<List<CheckIn>>(emptyList())
    var tanods by mutableStateOf<List<AppUser>>(emptyList())

    fun attach() {
        registrations = listOf(
            ScheduleRepository.listenAll { schedules = it },
            PatrolRepository.listenRecent { patrols = it },
            CheckInRepository.listenRecent { checkIns = it }
        )
        AuthRepository.listTanods { tanods = it }
    }

    fun detach() {
        registrations.forEach { it.remove() }
        registrations = emptyList()
    }

    fun visitedMap(patrolId: String): Map<String, CheckIn> =
        checkIns.filter { it.patrolId == patrolId }.associateBy { it.checkpointId }

    fun totalFor(patrol: Patrol): Int =
        PatrolData.routes.find { it.id == patrol.routeId }?.checkpoints?.size ?: 0

    /**
     * An "ongoing" patrol whose window has run out counts as finished, even if the
     * tanod's phone never closed it.
     */
    fun statusOf(patrol: Patrol, now: Long = System.currentTimeMillis()): TrackerStatus {
        val total = totalFor(patrol)
        val visited = visitedMap(patrol.id).size
        return when {
            patrol.status == "ongoing" && !PatrolTime.isExpired(
                patrol,
                now
            ) -> TrackerStatus.InProgress

            total > 0 && visited >= total -> TrackerStatus.Complete
            else -> TrackerStatus.Incomplete
        }
    }

    /** Patrols, plus one "not started" entry per member whose schedule window is over. */
    fun trackerItems(now: Long): List<TrackerItem> {
        val patrolItems = patrols.map { TrackerItem.PatrolItem(it, statusOf(it, now)) }
        val started = patrols.map { it.scheduleId to it.tanodUid }.toSet()
        // If the patrol list is full, older schedules are skipped: their patrol may be out of view
        val cutoff =
            if (patrols.size >= TRACKER_PATROL_LIMIT) patrols.minOf { it.startTime } else 0L
        val noPatrol = schedules.flatMap { s ->
            val end = PatrolTime.endOf(s)
            if (end <= 0L || end >= now || end <= cutoff) {
                emptyList<TrackerItem.NoPatrolItem>()
            } else {
                scheduleMembers(s)
                    .filter { (uid, _) -> (s.id to uid) !in started }
                    .map { (uid, name) -> TrackerItem.NoPatrolItem(s, uid, name) }
            }
        }
        val all: List<TrackerItem> = patrolItems + noPatrol
        return all.sortedWith(
            compareBy<TrackerItem> { if (it.status == TrackerStatus.InProgress) 0 else 1 }
                .thenByDescending { it.sortTime }
        )
    }

    /** Upcoming schedules first (soonest first), then past ones (newest first). */
    fun orderedSchedules(now: Long): List<Schedule> {
        val (future, past) = schedules.partition { scheduleEndMillis(it) > now }
        return future.sortedBy { scheduleStartMillis(it) } +
                past.sortedByDescending { scheduleStartMillis(it) }
    }

    fun scheduleStatus(s: Schedule, now: Long): ScheduleStatus {
        val mine = patrols.filter { it.scheduleId == s.id }
        val memberCount = scheduleMembers(s).size
        val statuses = mine.map { statusOf(it, now) }
        return when {
            mine.isEmpty() ->
                if (scheduleEndMillis(s) > now) ScheduleStatus.Upcoming else ScheduleStatus.NotStarted

            statuses.any { it == TrackerStatus.InProgress } -> ScheduleStatus.InProgress
            statuses.size >= memberCount && statuses.all { it == TrackerStatus.Complete } ->
                ScheduleStatus.Completed
            // Window still open: some members may yet start
            scheduleEndMillis(s) > now -> ScheduleStatus.InProgress
            else -> ScheduleStatus.Incomplete
        }
    }
}