package com.example.tanodtrack_v2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun trackerTone(status: TrackerStatus): TtTone =
    when (status) {
        TrackerStatus.InProgress -> TtTone.Navy
        TrackerStatus.Complete -> TtTone.Green
        TrackerStatus.Incomplete -> TtTone.Amber
        TrackerStatus.NotStarted -> TtTone.Red
    }

@Composable
fun ColumnScope.TrackerContent(c: OfficialController) {
    val now = rememberNow()
    var filtersOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<TrackerStatus?>(null) }
    var routeFilter by remember { mutableStateOf<String?>(null) }

    val all = c.trackerItems(now)
    val shown = all.filter { item ->
        (statusFilter == null || item.status == statusFilter) &&
                (routeFilter == null || item.routeId == routeFilter) &&
                (query.isBlank() || item.tanodName.contains(query.trim(), ignoreCase = true))
    }
    val activeFilters = listOf(statusFilter != null, routeFilter != null, query.isNotBlank()).count { it }

    TtHeadline(
        "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
        "Patrol tracker",
        "Monitor individual patrol completion."
    )

    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {

        // ----- Filters -----
        TtCard(padding = 13.dp) {
            Row(
                Modifier.fillMaxWidth().clickable { filtersOpen = !filtersOpen },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filter patrols", color = TtNavy, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    when {
                        filtersOpen -> "Hide"
                        activeFilters > 0 -> "$activeFilters active"
                        else -> "Show"
                    },
                    color = TtMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (filtersOpen) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search Tanod name", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TtNavy,
                        unfocusedBorderColor = TtStroke,
                        focusedTextColor = TtNavy,
                        unfocusedTextColor = TtNavy,
                        cursorColor = TtNavy
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                TtLabel("STATUS")
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TtChip("All", statusFilter == null) { statusFilter = null }
                    TrackerStatus.entries.forEach { st ->
                        TtChip(st.label, statusFilter == st) { statusFilter = st }
                    }
                }
                Spacer(Modifier.height(12.dp))
                TtLabel("ROUTE")
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TtChip("All", routeFilter == null) { routeFilter = null }
                    PatrolData.routes.forEach { r ->
                        TtChip(r.name, routeFilter == r.id) { routeFilter = r.id }
                    }
                }
                if (activeFilters > 0) {
                    Spacer(Modifier.height(12.dp))
                    TtButton("Clear filters", {
                        query = ""
                        statusFilter = null
                        routeFilter = null
                    }, TtButtonStyle.Outline)
                }
            }
        }

        TtSectionHeader("Patrol monitoring", "Showing ${shown.size} of ${all.size} results")

        if (all.isEmpty()) {
            TtCard {
                Text("No patrols yet", color = TtNavy, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "There are no scheduled or recorded patrols to display.",
                    color = TtMuted,
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else if (shown.isEmpty()) {
            TtCard {
                Text("No matching patrols", color = TtNavy, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Try a different name, status, or route.",
                    color = TtMuted,
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        shown.forEach { item ->
            when (item) {
                is TrackerItem.PatrolItem -> TrackerPatrolCard(c, item.patrol, item.status)
                is TrackerItem.NoPatrolItem -> TrackerNoPatrolCard(item.schedule, item.memberName)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PersonHeader(name: String, subtitle: String, tag: String, tone: TtTone) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).background(TtIce, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(initialsOf(name), color = TtNavy, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).padding(end = 6.dp)) {
                Text(name, color = TtNavy, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = TtMuted, fontSize = 10.sp)
            }
        }
        TtTag(tag, tone)
    }
}

@Composable
private fun TrackerPatrolCard(c: OfficialController, patrol: Patrol, status: TrackerStatus) {
    val route = PatrolData.routes.find { it.id == patrol.routeId }
    val cps = route?.checkpoints.orEmpty()
    val visited = c.visitedMap(patrol.id)
    val done = visited.size
    val missedNames = cps.filter { it.id !in visited }.joinToString { it.name }

    TtCard {
        PersonHeader(
            name = patrol.tanodName,
            subtitle = "${route?.name ?: patrol.routeId} · ${route?.area ?: ""}",
            tag = status.label,
            tone = trackerTone(status)
        )
        val sched = c.schedules.find { it.id == patrol.scheduleId }
        if (sched != null && sched.memberUids.size > 1) {
            Text(
                "Batch of ${sched.memberUids.size} · Head ${headName(sched)}",
                color = TtMuted,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val tail = when {
                patrol.endTime > 0L -> " · Ended ${fmtMillisClock(patrol.endTime)}"
                status == TrackerStatus.InProgress -> " · Still patrolling"
                patrol.scheduledEnd > 0L -> " · Window ended ${fmtMillisClock(patrol.scheduledEnd)}"
                else -> ""
            }
            Text("Started ${fmtMillisClock(patrol.startTime)}$tail", color = TtMuted, fontSize = 10.sp)
            Text("$done of ${cps.size}", color = TtNavy, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(9.dp))
        TtProgress(
            if (cps.isEmpty()) 0f else done.toFloat() / cps.size,
            fill = when (status) {
                TrackerStatus.Complete -> TtGreen
                TrackerStatus.Incomplete -> TtOrange
                else -> TtNavy
            }
        )
        cps.forEachIndexed { index, cp ->
            val checkIn = visited[cp.id]
            val missed = checkIn == null && status != TrackerStatus.InProgress
            TtCheckRow(
                number = cp.order,
                title = "${cp.id} · ${cp.name}",
                sub = when {
                    checkIn != null -> "Verified · ${fmtMillisClock(checkIn.deviceTime)}"
                    missed -> "Not visited"
                    else -> "Not yet visited"
                },
                state = when {
                    checkIn != null -> CpState.Visited
                    missed -> CpState.Missed
                    else -> CpState.Pending
                },
                tagText = when {
                    checkIn != null -> "Visited"
                    missed -> "Missed"
                    else -> "Unvisited"
                },
                showDivider = index < cps.lastIndex
            )
        }
        if (status == TrackerStatus.Incomplete && missedNames.isNotEmpty()) {
            TtNote("Patrol ended with missed checkpoints: $missedNames", TtNoteTone.Danger)
        }
    }
}

@Composable
private fun TrackerNoPatrolCard(schedule: Schedule, memberName: String) {
    val route = PatrolData.routes.find { it.id == schedule.routeId }
    TtCard {
        PersonHeader(
            name = memberName,
            subtitle = "${route?.name ?: schedule.routeId} · ${route?.area ?: ""}",
            tag = TrackerStatus.NotStarted.label,
            tone = TtTone.Red
        )
        Text(
            "Scheduled ${fmtShortDate(scheduleStartMillis(schedule))} · " +
                    "${fmtClock(schedule.startTime)} – ${fmtClock(schedule.endTime)}",
            color = TtMuted,
            fontSize = 10.sp,
            modifier = Modifier.padding(top = 11.dp)
        )
        if (schedule.memberUids.size > 1) {
            Text(
                "Batch of ${schedule.memberUids.size} · Head ${headName(schedule)}",
                color = TtMuted,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        TtNote("No patrol was started by this Tanod.", TtNoteTone.Danger)
    }
}