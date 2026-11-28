package com.example.tanodtrack_v2

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =====================================================================
// MY PATROLS
// =====================================================================

@Composable
fun ColumnScope.MyPatrolsContent(c: TanodController, onStart: (Schedule) -> Unit) {
    val now = rememberNow()
    val upcoming = c.upcoming(now)
    val history = c.history(now)

    TtHeadline(
        "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
        "My Patrols",
        "Your schedule and past rounds."
    )

    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        TtSectionHeader("My Schedule", "Soonest first")
        if (c.message.isNotEmpty()) TtNote(c.message, TtNoteTone.Danger)

        if (upcoming.isEmpty()) {
            TtCard {
                Text("No upcoming patrol", color = TtNavy, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Your barangay official will assign your next round.",
                    color = TtMuted,
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        upcoming.forEach { s -> UpcomingScheduleCard(s, now, onStart) }

        TtSectionHeader("My Patrol History", "Recent rounds")
        if (history.isEmpty()) {
            TtCard {
                Text("No patrol history yet", color = TtNavy, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Completed and missed rounds will appear here.",
                    color = TtMuted,
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        history.forEach { item ->
            when (item) {
                is HistoryItem.Done -> HistoryPatrolCard(c, item.patrol)
                is HistoryItem.Missed -> MissedScheduleCard(item.schedule)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun UpcomingScheduleCard(s: Schedule, now: Long, onStart: (Schedule) -> Unit) {
    val route = PatrolData.routes.find { it.id == s.routeId }
    val cps = route?.checkpoints.orEmpty()
    val start = scheduleStartMillis(s)

    TtCard(navy = true) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${fmtDay(start)} · UPCOMING".uppercase(),
                color = Color(0xFFCDD7E7),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            TtTag(if (s.memberUids.size > 1) "Batch" else "Solo", TtTone.Yellow)
        }
        Text(
            route?.name ?: s.routeId,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 9.dp)
        )
        Text(
            "${fmtClock(s.startTime)} – ${fmtClock(s.endTime)}",
            color = Color(0xFFE2EAF5),
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 9.dp)
        )
        Text(
            route?.area ?: "",
            color = Color(0xFFE2EAF5),
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
        if (s.memberUids.size > 1) {
            Text(
                "Batch: ${s.memberNames.joinToString()}",
                color = Color(0xFFE2EAF5),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                "Head: ${headName(s)}",
                color = TtYellow,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        TtDivider(onNavy = true)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "${cps.size} checkpoints · ${cps.firstOrNull()?.id ?: "-"} → ${cps.lastOrNull()?.id ?: "-"}",
                color = Color(0xFFE1E8F5),
                fontSize = 10.5.sp
            )
            Text(startsInText(start, now), color = Color(0xFFE1E8F5), fontSize = 10.5.sp)
        }
        Spacer(Modifier.height(9.dp))
        TtProgress(0f, fill = TtYellow, track = Color.White.copy(alpha = 0.18f))
    }
    if (PatrolTime.canStart(s, now)) {
        TtButton("▶  Start Patrol", { onStart(s) }, TtButtonStyle.Yellow)
    } else {
        TtButton(
            "Opens at ${fmtMillisClock(start - PatrolTime.EARLY_START_MS)}",
            {},
            TtButtonStyle.Outline,
            enabled = false
        )
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
fun HistoryPatrolCard(c: TanodController, patrol: Patrol) {
    val route = PatrolData.routes.find { it.id == patrol.routeId }
    val cps = route?.checkpoints.orEmpty()
    val visited = c.visitedMap(patrol.id)
    val done = visited.size
    val complete = cps.isNotEmpty() && done >= cps.size
    val missedNames = cps.filter { it.id !in visited }.joinToString { it.name }

    TtCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    route?.name ?: patrol.routeId,
                    color = TtNavy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "${fmtDate(patrol.startTime)} · ${route?.area ?: ""}",
                    color = TtMuted,
                    fontSize = 10.5.sp
                )
            }
            TtTag(
                if (complete) "Complete" else "Incomplete",
                if (complete) TtTone.Green else TtTone.Amber
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val ended = if (patrol.endTime > 0L) " · Ended ${fmtMillisClock(patrol.endTime)}" else ""
            Text(
                "Started ${fmtMillisClock(patrol.startTime)}$ended",
                color = TtMuted,
                fontSize = 10.sp
            )
            Text("$done of ${cps.size}", color = TtNavy, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(9.dp))
        TtProgress(
            if (cps.isEmpty()) 0f else done.toFloat() / cps.size,
            fill = if (complete) TtGreen else TtOrange
        )
        cps.forEachIndexed { index, cp ->
            val checkIn = visited[cp.id]
            TtCheckRow(
                number = cp.order,
                title = "${cp.id} · ${cp.name}",
                sub = if (checkIn != null) "Visited · ${fmtMillisClock(checkIn.deviceTime)}" else "Not visited",
                state = if (checkIn != null) CpState.Visited else CpState.Missed,
                tagText = if (checkIn != null) "Visited" else "Missed",
                showDivider = index < cps.lastIndex
            )
        }
        if (!complete && missedNames.isNotEmpty()) {
            TtNote("Patrol ended with missed checkpoints: $missedNames", TtNoteTone.Danger)
        }
    }
}

@Composable
fun MissedScheduleCard(s: Schedule) {
    val route = PatrolData.routes.find { it.id == s.routeId }
    TtCard(padding = 13.dp) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    route?.name ?: s.routeId,
                    color = TtNavy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "${fmtShortDate(scheduleStartMillis(s))} · ${fmtClock(s.startTime)} – ${fmtClock(s.endTime)}",
                    color = TtMuted,
                    fontSize = 10.5.sp
                )
            }
            TtTag("Not Started", TtTone.Red)
        }
        TtNote("No patrol was started for this scheduled round.", TtNoteTone.Danger)
    }
}

// =====================================================================
// ACTIVE PATROL
// =====================================================================

@Composable
fun ColumnScope.ActivePatrolContent(
    c: TanodController,
    patrol: Patrol,
    onPauseResume: () -> Unit,
    onEnd: () -> Unit
) {
    val route = PatrolData.routes.find { it.id == patrol.routeId }
    val cps = route?.checkpoints.orEmpty()
    val visited = c.visitedMap(patrol.id)
    val done = visited.size
    val fraction = if (cps.isEmpty()) 0f else done.toFloat() / cps.size
    val schedule = c.schedules.find { it.id == patrol.scheduleId }
    val nextCp = cps.firstOrNull { it.id !in visited }
    var logOpen by remember { mutableStateOf(false) }

    TtHeadline(
        "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
        "Active patrol",
        "BLE checkpoint verification is running."
    )

    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {

        // ----- Summary card -----
        TtCard(navy = true) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "PATROL IN PROGRESS",
                    color = Color(0xFFCDD7E7),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                TtTag("In Progress", TtTone.Yellow)
            }
            Text(
                route?.name ?: patrol.routeId,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 9.dp)
            )
            Text(
                "${route?.area ?: ""} · Your individual progress",
                color = Color(0xFFE2EAF5),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Started at ${fmtMillisClock(patrol.startTime)}", color = Color(0xFFE2EAF5), fontSize = 11.sp)
                Text(
                    "Ends ${schedule?.let { fmtClock(it.endTime) } ?: "-"}",
                    color = Color(0xFFE2EAF5),
                    fontSize = 11.sp
                )
            }
            TtDivider(onNavy = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "$done of ${cps.size} checkpoints",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "${(fraction * 100).toInt()}%",
                    color = TtYellow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.height(9.dp))
            TtProgress(fraction, fill = TtYellow, track = Color.White.copy(alpha = 0.18f))
        }

        // ----- Checklist -----
        TtSectionHeader("Checkpoint checklist", "Follow route order")
        TtCard {
            cps.forEachIndexed { index, cp ->
                val checkIn = visited[cp.id]
                val sub = when {
                    checkIn != null -> "Verified · ${fmtMillisClock(checkIn.deviceTime)}"
                    index == 0 -> "First checkpoint"
                    index == cps.lastIndex -> "Final checkpoint"
                    else -> "Next checkpoint"
                }
                TtCheckRow(
                    number = cp.order,
                    title = "${cp.id} · ${cp.name}",
                    sub = sub,
                    state = if (checkIn != null) CpState.Visited else CpState.Pending,
                    tagText = if (checkIn != null) "Visited" else "Unvisited",
                    showDivider = index < cps.lastIndex
                )
            }
        }

        // ----- Bluetooth status -----
        TtCard {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Bluetooth scanning", color = TtNavy, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Automatic detection", color = TtMuted, fontSize = 10.5.sp)
                }
                TtTag(
                    if (c.scanning) "Scanning" else "Paused",
                    if (c.scanning) TtTone.Green else TtTone.Gray
                )
            }
            Text(
                if (c.scanning) "Scanning for nearby beacons" else "Scanning is paused",
                color = TtNavy,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                when {
                    nextCp == null -> "All checkpoints verified"
                    c.scanning -> "Waiting for ${nextCp.id} checkpoint signal"
                    else -> "Resume to verify ${nextCp.id}"
                },
                color = TtMuted,
                fontSize = 10.5.sp,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
        if (c.message.isNotEmpty()) TtNote(c.message, TtNoteTone.Danger)

        // ----- Buttons -----
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TtButton(
                if (c.scanning) "Pause Scanning" else "Resume Scanning",
                onPauseResume,
                TtButtonStyle.Outline,
                Modifier.weight(1f)
            )
            TtButton("End Patrol", onEnd, TtButtonStyle.Red, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))

        // ----- Scan log -----
        TtCard {
            Row(
                Modifier.fillMaxWidth().clickable { logOpen = !logOpen },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Scan log", color = TtNavy, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Recent detections", color = TtMuted, fontSize = 10.5.sp)
                }
                Text(
                    if (logOpen) "Hide" else "Show",
                    color = TtMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            val latest = c.log.firstOrNull { it.result == "verified" }
            Text(
                if (latest != null)
                    "Latest: ${latest.checkpointId} beacon verified · ${fmtMillisClockSec(latest.time)}"
                else
                    "No checkpoint verified yet",
                color = TtMuted,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (logOpen) {
                c.log.take(20).forEach { line ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${line.checkpointId} · ${fmtMillisClockSec(line.time)}",
                            color = TtNavy,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${line.rssi} dBm · ${scanResultLabel(line.result)}",
                            color = TtMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}