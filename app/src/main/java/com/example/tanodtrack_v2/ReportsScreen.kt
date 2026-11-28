package com.example.tanodtrack_v2

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val PATROL_LIMIT = 30          // must match the limit in PatrolRepository.listenRecent
private const val DAY_MS = 24L * 60 * 60 * 1000

private data class ReportItem(
    val time: Long,
    val patrol: Patrol? = null,
    val schedule: Schedule? = null,
    val memberUid: String = "",
    val memberName: String = ""
)

/** Complete / Incomplete / In progress. Null while the check-ins are still loading. */
private fun patrolStatus(p: Patrol, visited: Map<String, CheckIn>?, now: Long): String? {
    val finished = p.status != "ongoing" || PatrolTime.isExpired(p, now)
    if (!finished) return "In progress"
    if (visited == null) return null
    val checkpoints = PatrolData.routes.find { it.id == p.routeId }?.checkpoints ?: emptyList()
    val done = checkpoints.count { it.id in visited }
    return if (checkpoints.isNotEmpty() && done >= checkpoints.size) "Complete" else "Incomplete"
}

fun dateFrom(filter: String, now: Long): Long = when (filter) {
    "Today" -> Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    "7 days" -> now - 7 * DAY_MS
    "30 days" -> now - 30 * DAY_MS
    else -> 0L
}

private fun batchLabel(s: Schedule): String {
    val route = PatrolData.routes.find { it.id == s.routeId }?.name ?: s.routeId
    return "${s.date} ${TimeDisplay.to12h(s.startTime)} - $route - head ${headName(s)}"
}

@Composable
fun ReportsScreen() {
    var patrols by remember { mutableStateOf<List<Patrol>>(emptyList()) }
    var schedules by remember { mutableStateOf<List<Schedule>>(emptyList()) }
    val checkInsByPatrol = remember { mutableStateMapOf<String, Map<String, CheckIn>>() }
    val now = rememberNow()

    var statusFilter by remember { mutableStateOf("All") }
    var routeFilter by remember { mutableStateOf("All") }
    var dateFilter by remember { mutableStateOf("All time") }
    var typeFilter by remember { mutableStateOf("All") }   // All, Solo, Batch
    var batchFilter by remember { mutableStateOf("") }     // schedule id, "" = any batch
    var nameFilter by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        val r1 = PatrolRepository.listenRecent { patrols = it }
        val r2 = ScheduleRepository.listenAll { schedules = it }
        onDispose {
            r1.remove()
            r2.remove()
        }
    }

    val scheduleById = schedules.associateBy { it.id }
    val batches = schedules.filter { it.memberUids.size > 1 }

    // Schedules whose window is over, per member, with no patrol by that member.
    // If the patrol list is full, older schedules are skipped: their patrol may just be out of view.
    val cutoff = if (patrols.size >= PATROL_LIMIT) patrols.minOf { it.startTime } else 0L
    val started = patrols.map { it.scheduleId to it.tanodUid }.toSet()
    val notStarted = schedules
        .filter { s ->
            val end = PatrolTime.endOf(s)
            end > 0L && end < now && end > cutoff
        }
        .flatMap { s ->
            scheduleMembers(s)
                .filter { (uid, _) -> (s.id to uid) !in started }
                .map { (uid, name) ->
                    ReportItem(
                        PatrolTime.endOf(s),
                        schedule = s,
                        memberUid = uid,
                        memberName = name
                    )
                }
        }

    val items = patrols.map { ReportItem(it.startTime, patrol = it) } + notStarted

    val from = dateFrom(dateFilter, now)
    val query = nameFilter.trim()
    val filtered = items.filter { item ->
        val p = item.patrol
        val s = item.schedule
        val name = p?.tanodName ?: item.memberName
        val routeId = p?.routeId ?: s?.routeId ?: ""
        val routeName = PatrolData.routes.find { it.id == routeId }?.name ?: routeId
        val status = if (p != null) patrolStatus(p, checkInsByPatrol[p.id], now) else "Not started"

        val scheduleId = p?.scheduleId ?: s?.id ?: ""
        val isBatch = (scheduleById[scheduleId]?.memberUids?.size ?: 0) > 1
        val typeOk = when (typeFilter) {
            "Solo" -> !isBatch
            "Batch" -> isBatch && (batchFilter.isEmpty() || scheduleId == batchFilter)
            else -> true
        }

        (statusFilter == "All" || status == statusFilter) &&
                (routeFilter == "All" || routeName == routeFilter) &&
                typeOk &&
                item.time >= from &&
                (query.isEmpty() || name.contains(query, ignoreCase = true))
    }.sortedByDescending { it.time }

    // Invisible helpers: one listener per patrol keeps the check-ins up to date
    patrols.forEach { p ->
        key(p.id) {
            CheckInLoader(p.id) { checkInsByPatrol[p.id] = it }
        }
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text("Patrol tracker", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        FilterRow(
            "Status",
            listOf("All", "Complete", "Incomplete", "Not started", "In progress"),
            statusFilter
        ) { statusFilter = it }
        FilterRow(
            "Route",
            listOf("All") + PatrolData.routes.map { it.name },
            routeFilter
        ) { routeFilter = it }
        FilterRow(
            "Type",
            listOf("All", "Solo", "Batch"),
            typeFilter
        ) {
            typeFilter = it
            batchFilter = ""
        }

        if (typeFilter == "Batch") {
            Text("Which batch")
            if (batches.isEmpty()) Text("No batch schedules yet")
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(enabled = batchFilter.isNotEmpty(), onClick = { batchFilter = "" }) {
                    Text("Any batch")
                }
                batches.forEach { b ->
                    Button(enabled = batchFilter != b.id, onClick = { batchFilter = b.id }) {
                        Text(batchLabel(b))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        FilterRow(
            "Date",
            listOf("All time", "Today", "7 days", "30 days"),
            dateFilter
        ) { dateFilter = it }

        OutlinedTextField(
            value = nameFilter,
            onValueChange = { nameFilter = it },
            label = { Text("Tanod name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Showing ${filtered.size} of ${items.size}")
            Button(onClick = {
                statusFilter = "All"
                routeFilter = "All"
                typeFilter = "All"
                batchFilter = ""
                dateFilter = "All time"
                nameFilter = ""
            }) { Text("Clear filters") }
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))

        if (items.isEmpty()) Text("No patrols yet")
        else if (filtered.isEmpty()) Text("Nothing matches these filters")

        filtered.forEach { item ->
            val p = item.patrol
            val s = item.schedule
            if (p != null) {
                key(p.id) {
                    ReportPatrolCard(p, checkInsByPatrol[p.id], now, scheduleById[p.scheduleId])
                }
            } else if (s != null) {
                key(s.id + item.memberUid) {
                    ReportNotStartedCard(s, item.memberName)
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun FilterRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Text(label)
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            Button(enabled = option != selected, onClick = { onSelect(option) }) {
                Text(option)
            }
        }
    }
    Spacer(Modifier.height(8.dp))
}

/** Draws nothing. Listens to one patrol's check-ins and reports them upward. */
@Composable
private fun CheckInLoader(patrolId: String, onLoaded: (Map<String, CheckIn>) -> Unit) {
    DisposableEffect(patrolId) {
        val registration = CheckInRepository.listenForPatrol(patrolId) { list ->
            onLoaded(list.associateBy { it.checkpointId })
        }
        onDispose { registration.remove() }
    }
}

@Composable
private fun ReportPatrolCard(
    patrol: Patrol,
    visited: Map<String, CheckIn>?,
    now: Long,
    schedule: Schedule?
) {
    val route = PatrolData.routes.find { it.id == patrol.routeId }
    val dayFormat = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("h:mm:ss a", Locale.getDefault()) }

    val status = patrolStatus(patrol, visited, now)
    val finished = status == "Complete" || status == "Incomplete" || status == null
    val checkpoints = route?.checkpoints ?: emptyList()
    val missed = if (visited == null) emptyList() else checkpoints.filter { it.id !in visited }
    val visitedCount = checkpoints.size - missed.size
    val timedOut = patrol.autoClosed || (patrol.status == "ongoing" && finished)

    Column {
        Text(
            "${patrol.tanodName}: ${route?.name ?: patrol.routeId}",
            style = MaterialTheme.typography.titleSmall
        )
        Text(route?.area ?: "")
        if (schedule != null && schedule.memberUids.size > 1) {
            Text("Batch of ${schedule.memberUids.size}, head ${headName(schedule)}")
        }
        Text("Started ${dayFormat.format(Date(patrol.startTime))}")
        if (patrol.endTime > 0L) {
            Text("Ended ${dayFormat.format(Date(patrol.endTime))}")
        } else if (finished && patrol.scheduledEnd > 0L) {
            Text("Window ended ${dayFormat.format(Date(patrol.scheduledEnd))}")
        }
        Text(
            "Status: ${status ?: "Loading..."}" +
                    (if (visited != null) "   ($visitedCount of ${checkpoints.size} checkpoints)" else "") +
                    (if (timedOut) "  - time ran out" else ""),
            color = if (status == "Incomplete") MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(4.dp))

        if (visited != null) {
            checkpoints.forEach { cp ->
                val checkIn = visited[cp.id]
                if (checkIn != null) {
                    Text("✓  ${cp.name}  ${timeFormat.format(Date(checkIn.deviceTime))}")
                } else {
                    Text("✗  ${cp.name}  (not visited)")
                }
            }
        }
        if (finished && missed.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Missed: ${missed.joinToString { it.name }}",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun ReportNotStartedCard(schedule: Schedule, memberName: String) {
    val route = PatrolData.routes.find { it.id == schedule.routeId }
    Column {
        Text(
            "$memberName: ${route?.name ?: schedule.routeId}",
            style = MaterialTheme.typography.titleSmall
        )
        Text(route?.area ?: "")
        Text(
            "Scheduled ${schedule.date}  ${TimeDisplay.to12h(schedule.startTime)} - " +
                    TimeDisplay.to12h(schedule.endTime)
        )
        if (schedule.memberUids.size > 1) Text("Batch head: ${headName(schedule)}")
        Text("Status: Not started", color = MaterialTheme.colorScheme.error)
        Text("No patrol was started by this tanod")
    }
}