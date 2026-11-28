package com.example.tanodtrack_v2

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val SchedGold = Color(0xFFB88700)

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

// =====================================================================
// SMALL PIECES
// =====================================================================

@Composable
private fun TtPickerField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    trailing: ImageVector? = null,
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
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    value,
                    color = TtNavy,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (trailing != null) {
                    Icon(trailing, contentDescription = null, tint = TtMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/** Checkbox row with an initials avatar, used for the Tanod and Head Tanod lists. */
@Composable
private fun SchedTanodRow(
    name: String,
    subtitle: String,
    checked: Boolean,
    showHead: Boolean,
    onClick: () -> Unit
) {
    val boxShape = RoundedCornerShape(7.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(24.dp)
                .clip(boxShape)
                .background(if (checked) TtYellow else Color.White)
                .border(1.5.dp, if (checked) TtYellow else Color(0xFFCDD9E1), boxShape),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = TtNavy, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier.size(36.dp).background(TtIce, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(initialsOf(name), color = TtNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = TtNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TtMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
        }
        if (showHead) {
            Icon(Icons.Outlined.StarBorder, contentDescription = null, tint = SchedGold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Head", color = SchedGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SchedRouteChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = if (selected) TtYellow else Color.White,
        border = BorderStroke(1.dp, if (selected) TtYellow else Color(0xFFCDD9E1))
    ) {
        Text(
            text,
            color = TtNavy,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)
        )
    }
}

@Composable
private fun SchedInfoNote(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        shape = RoundedCornerShape(13.dp),
        color = TtIce
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = TtNavy, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(text, color = TtNavy, fontSize = 10.5.sp)
        }
    }
}

@Composable
private fun SchedIconAction(icon: ImageVector, tint: Color, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(36.dp).clip(CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(18.dp))
    }
}

// =====================================================================
// CALENDAR POPUP
// =====================================================================

@Composable
private fun SchedCalendarDialog(
    selected: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val initial = remember(selected) {
        Calendar.getInstance().also { cal ->
            try {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(selected)?.let { cal.time = it }
            } catch (e: Exception) {
                // keep today's date
            }
        }
    }
    val selYear = initial.get(Calendar.YEAR)
    val selMonth = initial.get(Calendar.MONTH)
    val selDay = initial.get(Calendar.DAY_OF_MONTH)

    var year by remember { mutableStateOf(selYear) }
    var month by remember { mutableStateOf(selMonth) }

    fun shift(delta: Int) {
        var m = month + delta
        var y = year
        if (m < 0) { m = 11; y -= 1 } else if (m > 11) { m = 0; y += 1 }
        month = m
        year = y
    }

    val first = Calendar.getInstance().apply { clear(); set(year, month, 1) }
    val offset = first.get(Calendar.DAY_OF_WEEK) - 1 // Sunday = 0
    val daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH)
    val rows = (offset + daysInMonth + 6) / 7
    val title = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(first.time)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(1.dp, TtStroke)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, color = TtNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape).clickable { shift(-1) },
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month", tint = TtNavy) }
                        Box(
                            Modifier.size(36.dp).clip(CircleShape).clickable { shift(1) },
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month", tint = TtNavy) }
                    }
                }
                Spacer(Modifier.height(12.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                        Text(
                            d,
                            color = TtMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(rows) { r ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(7) { col ->
                                val day = r * 7 + col - offset + 1
                                if (day in 1..daysInMonth) {
                                    val isSelected = year == selYear && month == selMonth && day == selDay
                                    val cell = RoundedCornerShape(12.dp)
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(cell)
                                            .background(if (isSelected) TtYellow else Color.White)
                                            .border(1.dp, if (isSelected) TtYellow else TtStroke, cell)
                                            .clickable { onPick("%04d-%02d-%02d".format(year, month + 1, day)) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(day.toString(), color = TtNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TtNavy, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

// =====================================================================
// LIST CARD
// =====================================================================

@Composable
private fun SchedListCard(
    s: Schedule,
    status: ScheduleStatus,
    canEdit: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val route = PatrolData.routes.find { it.id == s.routeId }
    val isBatch = s.memberUids.size > 1
    val names = scheduleMembers(s).joinToString { it.second }

    TtCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                route?.name ?: s.routeId,
                color = TtNavy,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TtTag(if (isBatch) "Batch" else "Solo", TtTone.Gray)
                TtTag(status.label, scheduleTone(status))
            }
        }
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = TtMuted, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(5.dp))
            Text(fmtDate(scheduleStartMillis(s)), color = TtMuted, fontSize = 10.5.sp)
            Spacer(Modifier.width(10.dp))
            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = TtMuted, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                "${fmtClock(s.startTime)} – ${fmtClock(s.endTime)}",
                color = TtMuted,
                fontSize = 10.5.sp
            )
        }

        TtDivider()

        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Assigned: ") }
                append(names)
            },
            color = TtNavy,
            fontSize = 11.5.sp
        )
        if (isBatch) {
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.StarBorder, contentDescription = null, tint = SchedGold, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Head:", color = SchedGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(4.dp))
                Text(headName(s), color = TtNavy, fontSize = 11.sp)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${PatrolData.BARANGAY} · Assigned patrol area",
                color = TtMuted,
                fontSize = 10.sp,
                modifier = Modifier.weight(1f)
            )
            if (canEdit) {
                SchedIconAction(Icons.Outlined.Edit, TtNavy, "Edit schedule", onEdit)
            }
            SchedIconAction(Icons.Outlined.Delete, TtRed, "Delete schedule", onDelete)
        }
    }
}

// =====================================================================
// SCREEN
// =====================================================================

@Composable
fun ColumnScope.SchedulesContent(c: OfficialController) {
    val context = LocalContext.current
    val now = rememberNow()
    val todayText = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val firstRouteId = PatrolData.routes.first().id

    var formOpen by remember { mutableStateOf(false) }
    var showCalendar by remember { mutableStateOf(false) }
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
    val listScroll = rememberScrollState()
    val formScroll = rememberScrollState()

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

    fun closeForm() {
        resetForm()
        message = ""
        formOpen = false
    }

    fun openCreate() {
        resetForm()
        message = ""
        formOpen = true
    }

    fun openEdit(s: Schedule) {
        selectedUids = scheduleMembers(s).map { it.first }.toSet()
        headUid = if (s.memberUids.size > 1) s.headUid else ""
        routeId = s.routeId
        date = s.date
        startTime = s.startTime
        endTime = s.endTime
        editing = s
        message = ""
        formOpen = true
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
                formOpen = false
            }
        }
    }

    BackHandler(enabled = formOpen) { closeForm() }

    val ordered = c.orderedSchedules(now)
    val selectedRoute = PatrolData.routes.find { it.id == routeId } ?: PatrolData.routes.first()
    val editingHasPatrols = editing?.let { e -> c.patrols.any { it.scheduleId == e.id } } == true

    if (formOpen) {
        // =============== CREATE / EDIT SCREEN ===============
        TtHeadline(
            "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
            if (editing != null) "Edit Schedule" else "Create Schedule",
            if (members.size == 1) "One Tanod is a solo patrol."
            else "Select accounts, head Tanod and route."
        )

        Column(Modifier.weight(1f).verticalScroll(formScroll)) {

            TtCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                        TtLabel("SCHEDULE MANAGEMENT")
                        Text(
                            if (editing != null) "Edit Schedule" else "Create Schedule",
                            color = TtNavy,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        Text(
                            "Assign one or more Tanods to a fixed patrol route.",
                            color = TtMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    TtTag(
                        if (members.size > 1) "Batch %02d".format(members.size) else "Solo",
                        TtTone.Yellow
                    )
                }
            }

            // ----- 1 · Tanods -----
            TtSectionHeader("1 · Select Tanods", "Multi-select")
            TtCard {
                if (c.tanods.isEmpty()) {
                    Text("No Tanod accounts found.", color = TtMuted, fontSize = 11.sp)
                }
                c.tanods.forEach { t ->
                    val picked = t.uid in selectedUids
                    SchedTanodRow(
                        name = t.name,
                        subtitle = "Tanod account",
                        checked = picked,
                        showHead = picked && members.size > 1 && headUid == t.uid
                    ) {
                        selectedUids = if (picked) selectedUids - t.uid else selectedUids + t.uid
                        if (picked && headUid == t.uid) headUid = ""
                    }
                }
            }
            SchedInfoNote(
                when (members.size) {
                    0 -> "No Tanod selected · Select one for a solo patrol or several for a batch."
                    1 -> "1 selected · Solo patrol. Select multiple Tanods for a batch."
                    else -> "${members.size} selected · Batch patrol. Select multiple Tanods for a batch."
                }
            )

            // ----- 2 · Head Tanod (batch only) -----
            if (members.size > 1) {
                TtSectionHeader("2 · Head Tanod", "Required for batch")
                TtCard {
                    members.forEach { m ->
                        val isHead = headUid == m.uid
                        SchedTanodRow(
                            name = m.name,
                            subtitle = if (isHead) "Selected Head Tanod" else "Selected batch member",
                            checked = isHead,
                            showHead = isHead
                        ) { headUid = m.uid }
                    }
                }
            }

            // ----- 3 · Route -----
            TtSectionHeader("3 · Route", "Assigned area")
            TtCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PatrolData.routes.forEach { r ->
                        SchedRouteChip(r.name, r.id == routeId) { routeId = r.id }
                    }
                }
                Text(
                    "${selectedRoute.name} · ${selectedRoute.area}",
                    color = TtMuted,
                    fontSize = 10.5.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(
                    "${selectedRoute.checkpoints.size} checkpoints: " +
                            selectedRoute.checkpoints.joinToString(" → ") { it.name },
                    color = TtMuted,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // ----- 4 · Date and time -----
            TtSectionHeader("4 · Date and time", "Patrol window")
            TtCard {
                TtPickerField("Date", fmtDateLong(date), trailing = Icons.Outlined.CalendarMonth) {
                    showCalendar = true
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
            }

            if (editingHasPatrols) {
                TtNote(
                    "Patrols have already started on this schedule. Changing the route or time will not change them.",
                    TtNoteTone.Warn
                )
            }
            if (message.isNotEmpty()) {
                TtNote(message, if (messageIsError) TtNoteTone.Danger else TtNoteTone.Green)
            }

            Spacer(Modifier.height(6.dp))
            TtButton(
                if (editing != null) "Update Schedule" else "Save Schedule",
                { saveSchedule() },
                TtButtonStyle.Yellow
            )
            Spacer(Modifier.height(8.dp))
            TtButton("Cancel", { closeForm() }, TtButtonStyle.Outline)
            Spacer(Modifier.height(16.dp))
        }
    } else {
        // =============== LIST SCREEN ===============
        TtHeadline(
            "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
            "Schedules",
            "Create and manage patrol assignments."
        )

        Column(Modifier.weight(1f).verticalScroll(listScroll)) {
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { openCreate() },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TtYellow, contentColor = TtNavy),
                    elevation = null,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Create Schedule", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "${ordered.size} scheduled patrol${if (ordered.size == 1) "" else "s"}",
                    color = TtMuted,
                    fontSize = 11.sp
                )
            }

            if (message.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                TtNote(message, if (messageIsError) TtNoteTone.Danger else TtNoteTone.Green)
            }

            TtSectionHeader("All Schedules", "Upcoming first")
            if (ordered.isEmpty()) {
                TtCard {
                    Text("No schedules yet", color = TtNavy, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Create a schedule to assign a route and time window to a Tanod.",
                        color = TtMuted,
                        fontSize = 10.5.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            ordered.forEach { s ->
                SchedListCard(
                    s = s,
                    status = c.scheduleStatus(s, now),
                    // Editable until the window is over (so a head can be replaced mid-patrol)
                    canEdit = scheduleEndMillis(s) > now,
                    onEdit = { openEdit(s) },
                    onDelete = { deleteTarget = s }
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showCalendar) {
        SchedCalendarDialog(
            selected = date,
            onPick = {
                date = it
                showCalendar = false
            },
            onDismiss = { showCalendar = false }
        )
    }

    val target = deleteTarget
    if (target != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = Color.White,
            title = { Text("Delete this schedule?", color = TtNavy, fontWeight = FontWeight.Bold) },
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
                    if (editing?.id == target.id) closeForm()
                    deleteTarget = null
                }) { Text("Delete", color = TtRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel", color = TtNavy) }
            }
        )
    }
}