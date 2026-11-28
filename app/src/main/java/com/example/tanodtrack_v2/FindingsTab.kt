package com.example.tanodtrack_v2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

private const val DAY_MS = 24L * 60 * 60 * 1000

private fun findingsDateFrom(filter: String, now: Long): Long = when (filter) {
    "Today" -> Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    "7 Days" -> now - 7 * DAY_MS
    "30 Days" -> now - 30 * DAY_MS
    else -> 0L
}

@Composable
private fun FindingsEmpty(title: String, body: String) {
    TtCard {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(46.dp).background(TtIce, CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("📝", fontSize = 20.sp) }
            Text(
                title,
                color = TtNavy,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                body,
                color = TtMuted,
                fontSize = 10.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/** One incident report, used by both the Tanod and Official screens. */
@Composable
fun FindingCard(f: Finding) {
    val route = PatrolData.routes.find { it.id == f.routeId }
    val where = if (f.checkpointName.isNotEmpty()) "${f.checkpointId} · ${f.checkpointName}"
    else "Anywhere on Route"

    TtCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                FindingCategories.tagalog(f.category),
                color = TtNavy,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            TtTag(route?.name ?: f.routeId, TtTone.Gray)
        }
        Text(
            "${fmtShortDate(f.deviceTime)} · ${fmtMillisClock(f.deviceTime)} · $where",
            color = TtMuted,
            fontSize = 10.5.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
        if (f.note.isNotEmpty()) {
            Text(
                f.note,
                color = TtNavy,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
        TtDivider()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(29.dp).background(TtIce, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    initialsOf(f.reporterName),
                    color = TtNavy,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(Modifier.width(8.dp))
            Text("Reported by ${f.reporterName}", color = TtMuted, fontSize = 10.5.sp)
        }
    }
}

// =====================================================================
// TANOD FINDINGS TAB
// =====================================================================

@Composable
fun ColumnScope.TanodFindingsTab(
    user: AppUser,
    schedules: List<Schedule>,
    ongoing: Patrol?,
    expired: Boolean
) {
    val scheduleIds = schedules.map { it.id }
    var findings by remember { mutableStateOf<List<Finding>>(emptyList()) }
    DisposableEffect(user.uid, scheduleIds) {
        val registration = FindingRepository.listenForTanod(user.uid, scheduleIds) { findings = it }
        onDispose { registration.remove() }
    }

    val schedule = ongoing?.let { p -> schedules.find { it.id == p.scheduleId } }
    val canReport = ongoing != null && FindingRules.canReport(schedule, user)
    val isBatch = (schedule?.memberUids?.size ?: 0) > 1

    TtHeadline(
        "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
        "Findings",
        when {
            ongoing == null -> "Submit and review patrol findings."
            !canReport -> "Batch member reporting permissions."
            else -> "Report during your active patrol."
        }
    )

    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        TtSectionHeader("Report a Finding", "Mag-ulat")
        when {
            ongoing == null ->
                TtNote("Start a patrol first. Findings are attached to your patrol.", TtNoteTone.Info)
            !canReport ->
                TtNote(
                    "Only the Head Tanod can submit findings for a batch. " +
                            "Tanging Head Tanod lamang ang maaaring mag-ulat para sa grupo.",
                    TtNoteTone.Warn
                )
            else ->
                FindingForm(
                    patrol = ongoing,
                    user = user,
                    isBatch = isBatch,
                    enabled = !expired
                )
        }

        TtSectionHeader("My Findings", "Previous reports")
        if (findings.isEmpty()) {
            FindingsEmpty(
                "No findings yet",
                "Incidents you report during a patrol will appear here."
            )
        }
        findings.forEach { f ->
            key(f.id) { FindingCard(f) }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// =====================================================================
// OFFICIAL FINDINGS TAB
// =====================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColumnScope.OfficialFindingsScreen() {
    val now = rememberNow()
    var findings by remember { mutableStateOf<List<Finding>>(emptyList()) }
    var filtersOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf<String?>(null) }
    var routeId by remember { mutableStateOf<String?>(null) }
    var dateFilter by remember { mutableStateOf("All Time") }

    DisposableEffect(Unit) {
        val registration = FindingRepository.listenRecent { findings = it }
        onDispose { registration.remove() }
    }

    val from = findingsDateFrom(dateFilter, now)
    val q = query.trim()
    val shown = findings.filter { f ->
        (categoryId == null || f.category == categoryId) &&
                (routeId == null || f.routeId == routeId) &&
                f.deviceTime >= from &&
                (q.isEmpty() || f.reporterName.contains(q, ignoreCase = true))
    }
    val activeFilters = listOf(
        categoryId != null,
        routeId != null,
        dateFilter != "All Time",
        q.isNotEmpty()
    ).count { it }

    fun clearFilters() {
        query = ""
        categoryId = null
        routeId = null
        dateFilter = "All Time"
    }

    TtHeadline(
        "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
        "Findings",
        "Review reports submitted by Tanods."
    )

    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {

        // ----- Filters -----
        TtCard(padding = 13.dp) {
            Row(
                Modifier.fillMaxWidth().clickable { filtersOpen = !filtersOpen },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Filters · " + if (activeFilters == 0) "All findings" else "$activeFilters active",
                    color = TtNavy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    if (filtersOpen) "Hide" else "Show",
                    color = TtMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (filtersOpen) {
                Spacer(Modifier.height(12.dp))
                TtLabel("REPORTED BY")
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search reporter name", fontSize = 12.sp) },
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

                Spacer(Modifier.height(14.dp))
                TtLabel("CATEGORY")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TtChip("All", categoryId == null) { categoryId = null }
                    FindingCategories.all.forEach { c ->
                        TtChip(c.tagalog, categoryId == c.id) { categoryId = c.id }
                    }
                }

                Spacer(Modifier.height(14.dp))
                TtLabel("ROUTE")
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TtChip("All", routeId == null) { routeId = null }
                    PatrolData.routes.forEach { r ->
                        TtChip(r.name, routeId == r.id) { routeId = r.id }
                    }
                }

                Spacer(Modifier.height(14.dp))
                TtLabel("DATE")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All Time", "Today", "7 Days", "30 Days").forEach { d ->
                        TtChip(d, dateFilter == d) { dateFilter = d }
                    }
                }

                if (activeFilters > 0) {
                    Spacer(Modifier.height(14.dp))
                    TtButton("Clear Filters", { clearFilters() }, TtButtonStyle.Outline)
                }
            }
        }

        TtSectionHeader("Incident reports", "Showing ${shown.size} of ${findings.size} results")

        if (findings.isEmpty()) {
            FindingsEmpty(
                "No Findings Yet",
                "There are no submitted incident reports to review."
            )
        } else if (shown.isEmpty()) {
            FindingsEmpty(
                "Nothing Matches These Filters",
                "Choose a different category, route, date, or reported-by name."
            )
            TtButton("Clear Filters", { clearFilters() }, TtButtonStyle.Outline)
        }

        shown.forEach { f ->
            key(f.id) { FindingCard(f) }
        }
        Spacer(Modifier.height(16.dp))
    }
}