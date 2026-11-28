package com.example.tanodtrack_v2

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ScanLine(
    val time: Long,
    val checkpointId: String,
    val rssi: Int,
    val result: String // "verified", "not_on_route", "repeat", "ignored"
)

sealed class HistoryItem {
    abstract val sortTime: Long

    data class Done(val patrol: Patrol) : HistoryItem() {
        override val sortTime: Long get() = patrol.startTime
    }

    data class Missed(val schedule: Schedule) : HistoryItem() {
        override val sortTime: Long get() = scheduleStartMillis(schedule)
    }
}

// ---------- Time helpers ----------

private fun parseDateTime(date: String, time: String): Long =
    try {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse("$date $time")?.time ?: 0L
    } catch (e: Exception) {
        0L
    }

fun scheduleStartMillis(s: Schedule): Long = parseDateTime(s.date, s.startTime)
fun scheduleEndMillis(s: Schedule): Long = PatrolTime.endOf(s)
fun fmtClock(hhmm: String): String =
    try {
        val parsed = SimpleDateFormat("HH:mm", Locale.US).parse(hhmm)
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(parsed!!)
    } catch (e: Exception) {
        hhmm
    }

fun fmtMillisClock(ms: Long): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(ms))

fun fmtMillisClockSec(ms: Long): String =
    SimpleDateFormat("h:mm:ss a", Locale.getDefault()).format(Date(ms))

fun fmtDate(ms: Long): String =
    SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(ms))

fun fmtShortDate(ms: Long): String =
    SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(ms))

fun fmtDay(ms: Long): String =
    SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date(ms))

fun startsInText(startMs: Long, now: Long): String {
    val mins = ((startMs - now) / 60000).toInt()
    return when {
        mins <= 0 -> "Window is open"
        mins < 60 -> "Starts in $mins min"
        mins < 1440 -> "Starts in ${mins / 60}h ${mins % 60}m"
        else -> {
            val days = mins / 1440
            "Starts in $days day${if (days == 1) "" else "s"}"
        }
    }
}

fun scanResultLabel(result: String): String =
    when (result) {
        "verified" -> "Verified"
        "not_on_route" -> "Not on this route"
        "repeat" -> "Already checked in"
        else -> "Ignored"
    }

// ---------- Controller ----------

class TanodController(context: Context, val user: AppUser) {

    private val scanner = BleScanner(context)
    private var registrations: List<ListenerRegistration> = emptyList()
    private val saved = mutableSetOf<String>()

    var schedules by mutableStateOf<List<Schedule>>(emptyList())
    var patrols by mutableStateOf<List<Patrol>>(emptyList())
    var checkIns by mutableStateOf<List<CheckIn>>(emptyList())
    var scanning by mutableStateOf(false)
    var message by mutableStateOf("")
    val log = mutableStateListOf<ScanLine>()

    val ongoing: Patrol?
        get() = patrols.firstOrNull { it.status == "ongoing" }

    fun attach() {
        registrations = listOf(
            ScheduleRepository.listenForTanod(user.uid) { schedules = it },
            PatrolRepository.listenForTanod(user.uid) { patrols = it },
            CheckInRepository.listenForTanod(user.uid) { checkIns = it }
        )
    }

    fun detach() {
        registrations.forEach { it.remove() }
        registrations = emptyList()
        scanner.stop()
        scanning = false
    }

    // ----- Queries used by the screens -----

    fun visitedMap(patrolId: String): Map<String, CheckIn> =
        checkIns.filter { it.patrolId == patrolId }.associateBy { it.checkpointId }

    fun totalFor(patrol: Patrol): Int =
        PatrolData.routes.find { it.id == patrol.routeId }?.checkpoints?.size ?: 0

    fun upcoming(now: Long): List<Schedule> =
        schedules
            .filter { s -> patrols.none { it.scheduleId == s.id } && scheduleEndMillis(s) > now }
            .sortedBy { scheduleStartMillis(it) }

    private fun missedSchedules(now: Long): List<Schedule> =
        schedules.filter { s -> patrols.none { it.scheduleId == s.id } && scheduleEndMillis(s) <= now }

    fun history(now: Long): List<HistoryItem> {
        val done = patrols.filter { it.status != "ongoing" }.map { HistoryItem.Done(it) }
        val missed = missedSchedules(now).map { HistoryItem.Missed(it) }
        return (done + missed).sortedByDescending { it.sortTime }
    }

    fun completedCount(): Int =
        patrols.count {
            it.status == "completed" && totalFor(it) > 0 && visitedMap(it.id).size >= totalFor(it)
        }

    fun missedCount(now: Long): Int =
        patrols.count {
            it.status == "completed" && visitedMap(it.id).size < totalFor(it)
        } + missedSchedules(now).size

    fun verifiedCheckInCount(): Int = checkIns.count { it.patrolId.isNotBlank() }

    // ----- Patrol actions -----

    fun startPatrol(schedule: Schedule) {
        val patrol = PatrolRepository.start(schedule, user)
        beginScan(patrol, clearLog = true)
    }

    fun resumeScan() {
        ongoing?.let { beginScan(it, clearLog = false) }
    }

    fun pauseScan() {
        scanner.stop()
        scanning = false
    }

    fun endPatrol() {
        val patrol = ongoing ?: return
        scanner.stop()
        scanning = false
        PatrolRepository.end(patrol.id)
    }

    private fun beginScan(patrol: Patrol, clearLog: Boolean) {
        val route = PatrolData.routes.find { it.id == patrol.routeId } ?: return
        saved.clear()
        saved.addAll(checkIns.filter { it.patrolId == patrol.id }.map { it.checkpointId })
        if (clearLog) log.clear()

        val ok = scanner.start { id, rssi, accepted ->
            val now = System.currentTimeMillis()
            val checkpoint = route.checkpoints.find { it.id == id }
            val result = when {
                PatrolTime.isExpired(patrol, now) -> "ignored"
                checkpoint == null -> "not_on_route"
                accepted && saved.add(id) -> {
                    CheckInRepository.save(
                        CheckIn(
                            patrolId = patrol.id,
                            checkpointId = id,
                            checkpointName = checkpoint.name,
                            routeId = route.id,
                            tanodUid = user.uid,
                            tanodName = user.name,
                            rssi = rssi,
                            deviceTime = now
                        )
                    )
                    "verified"
                }
                accepted -> "repeat"
                else -> "ignored"
            }
            log.add(0, ScanLine(now, id, rssi, result))
            if (log.size > 50) log.removeAt(log.size - 1)
        }
        scanning = ok
        message = if (ok) "" else "Bluetooth is off. Turn it on, then tap Resume Scanning."
    }
}