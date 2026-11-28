package com.example.tanodtrack_v2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =====================================================================
// MY PATROLS
// =====================================================================

@Composable
fun ColumnScope.MyPatrolsContent(
    c: TanodController,
    onStart: (Schedule) -> Unit,
    activePatrol: Patrol? = null,
    onResume: () -> Unit = {}
) {
    val now = rememberNow()
    val upcoming = c.upcoming(now)
    val history = c.history(now)

    TtHeadline(
        "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
        "My Patrols",
        "Your schedule and past rounds."
    )

    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        if (activePatrol != null) ResumePatrolBanner(c, activePatrol, onResume)

        TtSectionHeader("My Schedule", "Soonest first")
        if (c.message.isNotEmpty()) TtNote(c.message, TtNoteTone.Danger)

        if (upcoming.isEmpty()) {
            TtCard {
                Text("No upcoming patrol", color = TtNavy, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Your barangay official will assign your next round.",
                    color = TtMuted,
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        upcoming.forEach { s -> UpcomingScheduleCard(s, now, onStart, startLocked = activePatrol != null) }

        TtSectionHeader("My Patrol History", "Recent rounds")
        if (history.isEmpty()) {
            TtCard {
                Text("No patrol history yet", color = TtNavy, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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

/** Shown on My Patrols while a patrol is still running, so you can jump back to it. */
@Composable
private fun ResumePatrolBanner(c: TanodController, patrol: Patrol, onResume: () -> Unit) {
    val route = PatrolData.routes.find { it.id == patrol.routeId }
    val total = route?.checkpoints?.size ?: 0
    val done = c.visitedMap(patrol.id).size
    TtCard(navy = true) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    "PATROL IN PROGRESS",
                    color = Color(0xFFCDD7E7),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    route?.name ?: patrol.routeId,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Text(
                    "$done of $total checkpoints",
                    color = Color(0xFFE2EAF5),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
            TtTag("In Progress", TtTone.Yellow)
        }
        Spacer(Modifier.height(12.dp))
        TtButton(
            "Back to Active Patrol",
            onResume,
            TtButtonStyle.Yellow,
            icon = Icons.AutoMirrored.Rounded.ArrowForward
        )
    }
}

@Composable
fun UpcomingScheduleCard(
    s: Schedule,
    now: Long,
    onStart: (Schedule) -> Unit,
    startLocked: Boolean = false
) {
    val route = PatrolData.routes.find { it.id == s.routeId }
    val cps = route?.checkpoints.orEmpty()
    val start = scheduleStartMillis(s)
    val isBatch = s.memberUids.size > 1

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
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            TtTag(if (isBatch) "Batch" else "Solo", TtTone.Yellow)
        }
        Text(
            route?.name ?: s.routeId,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 9.dp)
        )

        Row(
            Modifier.fillMaxWidth().padding(top = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Schedule,
                contentDescription = null,
                tint = Color(0xFFE2EAF5),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "${fmtClock(s.startTime)} – ${fmtClock(s.endTime)}",
                color = Color(0xFFE2EAF5),
                fontSize = 11.sp
            )
            Box(
                Modifier
                    .padding(horizontal = 10.dp)
                    .width(1.dp)
                    .height(12.dp)
                    .background(Color.White.copy(alpha = 0.3f))
            )
            Icon(
                Icons.Outlined.Map,
                contentDescription = null,
                tint = Color(0xFFE2EAF5),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                route?.area ?: "",
                color = Color(0xFFE2EAF5),
                fontSize = 11.sp,
                modifier = Modifier.weight(1f)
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

    if (isBatch) BatchMembersCard(s)

    val canStart = PatrolTime.canStart(s, now) && !startLocked
    TtButton(
        text = "Start Patrol",
        onClick = { onStart(s) },
        style = TtButtonStyle.Yellow,
        enabled = canStart,
        icon = Icons.Outlined.PlayArrow
    )
    if (startLocked) {
        Spacer(Modifier.height(10.dp))
        ClockNote("Finish your current patrol before starting another one.")
    } else if (!canStart) {
        val minutes = PatrolTime.EARLY_START_MS / 60000
        Spacer(Modifier.height(10.dp))
        ClockNote(
            "You can start this patrol at ${fmtMillisClock(start - PatrolTime.EARLY_START_MS)} " +
                    "($minutes minutes before the window)."
        )
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun BatchMembersCard(s: Schedule) {
    val head = headName(s)
    TtCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Batch members", color = TtNavy, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Surface(shape = CircleShape, color = TtOrangeBg) {
                Row(
                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.StarBorder,
                        contentDescription = null,
                        tint = TtOrange,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Head Tanod", color = TtOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        s.memberNames.forEach { name ->
            val isHead = name == head
            Row(
                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(32.dp).background(TtIce, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    // initialsOf() already exists in OfficialController.kt
                    Text(initialsOf(name), color = TtNavy, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, color = TtNavy, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (isHead) "Assigned Tanod" else "Batch member",
                        color = TtMuted,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                if (isHead) {
                    Icon(
                        Icons.Outlined.StarBorder,
                        contentDescription = null,
                        tint = TtOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Head", color = TtOrange, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/** Light note with a clock icon, used under the Start Patrol button. */
@Composable
private fun ClockNote(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        color = TtIce
    ) {
        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.Schedule,
                contentDescription = null,
                tint = TtNavy,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(text, color = TtNavy, fontSize = 10.5.sp)
        }
    }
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
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${fmtDate(patrol.startTime)} · ${route?.area ?: ""}",
                    color = TtMuted,
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(top = 2.dp)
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
            Text("$done of ${cps.size}", color = TtNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(9.dp))
        TtProgress(
            if (cps.isEmpty()) 0f else done.toFloat() / cps.size,
            fill = if (complete) TtGreen else TtOrange
        )
        Spacer(Modifier.height(6.dp))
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
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${fmtShortDate(scheduleStartMillis(s))} · ${fmtClock(s.startTime)} – ${fmtClock(s.endTime)}",
                    color = TtMuted,
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(top = 2.dp)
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
    onEnd: () -> Unit,
    onBack: () -> Unit = {}
) {
    val route = PatrolData.routes.find { it.id == patrol.routeId }
    val cps = route?.checkpoints.orEmpty()
    val visited = c.visitedMap(patrol.id)
    val done = visited.size
    val fraction = if (cps.isEmpty()) 0f else done.toFloat() / cps.size
    val schedule = c.schedules.find { it.id == patrol.scheduleId }
    val nextCp = cps.firstOrNull { it.id !in visited }
    var logOpen by remember { mutableStateOf(false) }

    // Back to My Patrols (the patrol keeps running)
    Row(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onBack() }
            .padding(end = 10.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Rounded.ChevronLeft,
            contentDescription = null,
            tint = TtNavy,
            modifier = Modifier.size(20.dp)
        )
        Text("My Patrols", color = TtNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }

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
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                TtTag("In Progress", TtTone.Yellow)
            }
            Text(
                route?.name ?: patrol.routeId,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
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
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${(fraction * 100).toInt()}%",
                    color = TtYellow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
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
        TtSectionHeader("Bluetooth scanning", "Automatic detection")
        Surface(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            shape = RoundedCornerShape(19.dp),
            color = TtIce,
            border = BorderStroke(1.dp, TtStroke)
        ) {
            Row(
                Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(40.dp).background(TtYellow, RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Bluetooth,
                        contentDescription = null,
                        tint = TtNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (c.scanning) "Scanning for nearby beacons" else "Scanning is paused",
                        color = TtNavy,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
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
                Spacer(Modifier.width(8.dp))
                TtTag(
                    if (c.scanning) "Scanning" else "Paused",
                    if (c.scanning) TtTone.Amber else TtTone.Gray
                )
            }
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
            TtButton(
                "End Patrol",
                onEnd,
                TtButtonStyle.Navy,
                Modifier.weight(1f),
                icon = Icons.Outlined.Stop
            )
        }

        // ----- Scan log -----
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { logOpen = !logOpen }
                .padding(top = 18.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Scan log", color = TtNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Recent detections", color = TtMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Icon(
                    if (logOpen) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TtMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        if (logOpen) {
            TtCard {
                val latest = c.log.firstOrNull { it.result == "verified" }
                Text(
                    if (latest != null)
                        "Latest: ${latest.checkpointId} beacon verified · ${fmtMillisClockSec(latest.time)}"
                    else
                        "No checkpoint verified yet",
                    color = TtMuted,
                    fontSize = 10.sp
                )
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