package com.example.tanodtrack_v2

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun scheduleTone(status: ScheduleStatus): TtTone =
    when (status) {
        ScheduleStatus.Upcoming -> TtTone.Default
        ScheduleStatus.InProgress -> TtTone.Navy
        ScheduleStatus.Completed -> TtTone.Green
        ScheduleStatus.Incomplete -> TtTone.Amber
        ScheduleStatus.NotStarted -> TtTone.Red
    }

private fun fmtDateLong(date: String): String =
    try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(parsed!!)
    } catch (e: Exception) {
        date
    }

private fun pickDate(context: Context, current: String, onPicked: (String) -> Unit) {
    val cal = Calendar.getInstance()
    try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(current)?.let { cal.time = it }
    } catch (e: Exception) {
        // keep today's date
    }
    android.app.DatePickerDialog(
        context,
        { _, year, month, day -> onPicked("%04d-%02d-%02d".format(year, month + 1, day)) },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}

private fun pickTime(context: Context, current: String, onPicked: (String) -> Unit) {
    val parts = current.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: 20
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
    android.app.TimePickerDialog(
        context,
        { _, h, m -> onPicked("%02d:%02d".format(h, m)) },
        hour,
        minute,
        false
    ).show()
}

@Composable
private fun TtPickerField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(modifier) {
        TtLabel(label)
        Spacer(Modifier.height(5.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().clickable { onClick() },
            shape = RoundedCornerShape(12.dp),
            color = TtCanvas,
            border = BorderStroke(1.dp, TtStroke)
        ) {
            Text(
                value,
                color = TtNavy,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
fun ColumnScope.SchedulesContent(c: OfficialController) {
    val context = LocalContext.current
    val now = rememberNow()
    val todayText = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val firstRouteId = PatrolData.routes.first().id

    var selectedUids by remember { mutableStateOf<Set<String>>(emptySet()) }
    var headUid by remember { mutableStateOf("") }
    var routeId by remember { mutableStateOf(firstRouteId) }
    var date by remember { mutableStateOf(todayText) }
    var startTime by remember { mutableStateOf("20:00") }
    var endTime by remember { mutableStateOf("22:00") }
    var editing by remember { mutableStateOf<Schedule?>(null) }
    var message by remember { mutableStateOf("") }
    var messageIsError by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Schedule?>(null) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    val members = c.tanods.filter { it.uid in selectedUids }

    fun resetForm() {
        selectedUids = emptySet()
        headUid = ""
        routeId = firstRouteId
        date = todayText
        startTime = "20:00"
        endTime = "22:00"
        editing = null
    }

    fun saveSchedule() {
        val head = if (members.size == 1) members[0] else members.find { it.uid == headUid }
        when {
            members.isEmpty() -> {
                message = "Choose at least one Tanod."
                messageIsError = true
            }
            head == null -> {
                message = "Choose a head Tanod for the batch."
                messageIsError = true
            }
            endTime == startTime -> {
                message = "The start and end time cannot be the same."
                messageIsError = true
            }
            else -> {
                val base = Schedule(
                    tanodUid = head.uid,   // the head (or the only tanod)
                    tanodName = head.name,
                    routeId = routeId,
                    date = date,
                    startTime = startTime,
                    endTime = endTime,
                    memberUids = members.map { it.uid },
                    memberNames = members.map { it.name },
                    headUid = head.uid
                )
                val current = editing
                if (current != null) {
                    message = "Updating..."
                    messageIsError = false
                    ScheduleRepository.update(base.copy(id = current.id)) { error ->
                        messageIsError = error != null
                        message = error ?: "Your changes were saved."
                    }
                } else {
                    ScheduleRepository.create(base)
                    message = "Your patrol schedule was created successfully."
                    messageIsError = false
                }
                resetForm()
            }
        }
    }

    val ordered = c.orderedSchedules(now)
    val selectedRoute = PatrolData.routes.find { it.id == routeId } ?: PatrolData.routes.first()
    val editingHasPatrols = editing?.let { e -> c.patrols.any { it.scheduleId == e.id } } == true

    TtHeadline(
        "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
        "Schedules",
        "Create and manage patrol assignments."
    )

    Column(Modifier.weight(1f).verticalScroll(scrollState)) {

        // ----- Form -----
        TtSectionHeader(
            if (editing != null) "Edit Schedule" else "Create Schedule",
            when {
                editing != null -> "Editing"
                members.size > 1 -> "Batch of ${members.size}"
                else -> "Solo or batch"
            }
        )
        TtCard {
            TtLabel("1 · SELECT TANODS (ONE = SOLO, SEVERAL = BATCH)")
            Spacer(Modifier.height(8.dp))
            if (c.tanods.isEmpty()) {
                Text("No Tanod accounts found.", color = TtMuted, fontSize = 11.sp)
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                c.tanods.forEach { t ->
                    val picked = t.uid in selectedUids
                    TtChip(if (picked) "✓ ${t.name}" else t.name, picked) {
                        selectedUids = if (picked) selectedUids - t.uid else selectedUids + t.uid
                        if (picked && headUid == t.uid) headUid = ""
                    }
                }
            }
            Text(
                when (members.size) {
                    0 -> "Selected: none"
                    1 -> "Solo patrol: ${members[0].name}"
                    else -> "Batch of ${members.size}: ${members.joinToString { it.name }}"
                },
                color = TtMuted,
                fontSize = 10.5.sp,
                modifier = Modifier.padding(top = 6.dp)
            )

            if (members.size > 1) {
                Spacer(Modifier.height(16.dp))
                TtLabel("HEAD TANOD (SUBMITS FINDINGS FOR THE BATCH)")
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    members.forEach { m ->
                        TtChip(
                            if (headUid == m.uid) "★ ${m.name}" else m.name,
                            headUid == m.uid
                        ) { headUid = m.uid }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            TtLabel("2 · ROUTE")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PatrolData.routes.forEach { r ->
                    TtChip(r.name, r.id == routeId) { routeId = r.id }
                }
            }
            Text(
                "${selectedRoute.name} · ${selectedRoute.area}",
                color = TtMuted,
                fontSize = 10.5.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                "${selectedRoute.checkpoints.size} checkpoints: " +
                        selectedRoute.checkpoints.joinToString(" → ") { it.name },
                color = TtMuted,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(Modifier.height(16.dp))
            TtLabel("3 · DATE AND TIME")
            Spacer(Modifier.height(8.dp))
            TtPickerField("Date", fmtDateLong(date)) {
                pickDate(context, date) { date = it }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TtPickerField("Start time", fmtClock(startTime), Modifier.weight(1f)) {
                    pickTime(context, startTime) { startTime = it }
                }
                TtPickerField("End time", fmtClock(endTime), Modifier.weight(1f)) {
                    pickTime(context, endTime) { endTime = it }
                }
            }
            if (endTime < startTime) {
                Text(
                    "The patrol ends the next day.",
                    color = TtMuted,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (editingHasPatrols) {
                TtNote(
                    "Patrols have already started on this schedule. Changing the route or time will not change them.",
                    TtNoteTone.Warn
                )
            }

            Spacer(Modifier.height(14.dp))
            TtButton(
                if (editing != null) "Update Schedule" else "Save Schedule",
                { saveSchedule() },
                TtButtonStyle.Yellow
            )
            if (editing != null) {
                Spacer(Modifier.height(8.dp))
                TtButton("Cancel Edit", {
                    resetForm()
                    message = ""
                }, TtButtonStyle.Outline)
            }
        }
        if (message.isNotEmpty()) {
            TtNote(message, if (messageIsError) TtNoteTone.Danger else TtNoteTone.Green)
        }

        // ----- List -----
        TtSectionHeader("All Schedules", "${ordered.size} scheduled · upcoming first")
        if (ordered.isEmpty()) {
            TtCard {
                Text("No schedules yet", color = TtNavy, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Create a schedule to assign a route and time window to a Tanod.",
                    color = TtMuted,
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        ordered.forEach { s ->
            val status = c.scheduleStatus(s, now)
            val route = PatrolData.routes.find { it.id == s.routeId }
            val isBatch = s.memberUids.size > 1
            TtCard {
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
                            "${fmtDate(scheduleStartMillis(s))} · ${fmtClock(s.startTime)} – ${fmtClock(s.endTime)}",
                            color = TtMuted,
                            fontSize = 10.5.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        TtTag(status.label, scheduleTone(status))
                        if (isBatch) {
                            Spacer(Modifier.height(4.dp))
                            TtTag("Batch of ${s.memberUids.size}", TtTone.Yellow)
                        }
                    }
                }
                if (isBatch) {
                    Text(
                        "Members: ${s.memberNames.joinToString()}",
                        color = TtNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 9.dp)
                    )
                    Text(
                        "★ Head: ${headName(s)}",
                        color = TtOrange,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                } else {
                    Text(
                        "Assigned: ${s.tanodName}",
                        color = TtNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 9.dp)
                    )
                }
                Text(
                    "${PatrolData.BARANGAY} · ${route?.area ?: ""}",
                    color = TtMuted,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Editable until the window is over (so a head can be replaced mid-patrol)
                    if (scheduleEndMillis(s) > now) {
                        TtButton("Edit", {
                            selectedUids = scheduleMembers(s).map { it.first }.toSet()
                            headUid = if (isBatch) s.headUid else ""
                            routeId = s.routeId
                            date = s.date
                            startTime = s.startTime
                            endTime = s.endTime
                            editing = s
                            message = ""
                            scope.launch { scrollState.animateScrollTo(0) }
                        }, TtButtonStyle.Outline, Modifier.weight(1f))
                    }
                    TtButton("Delete", { deleteTarget = s }, TtButtonStyle.Red, Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    val target = deleteTarget
    if (target != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = Color.White,
            title = { Text("Delete this schedule?", color = TtNavy, fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    (if (target.memberUids.size > 1) "Every assigned Tanod (${target.memberNames.joinToString()})"
                    else target.tanodName) +
                            " will lose this assignment. " +
                            "Patrol records that were already made are kept. This action cannot be undone.",
                    color = TtMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    ScheduleRepository.delete(target.id)
                    if (editing?.id == target.id) resetForm()
                    deleteTarget = null
                }) { Text("Delete", color = TtRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel", color = TtNavy) }
            }
        )
    }
}