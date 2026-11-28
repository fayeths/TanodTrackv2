package com.example.tanodtrack_v2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FindingCategory(val id: String, val tagalog: String, val english: String) {
    val label: String get() = "$tagalog / $english"
}

object FindingCategories {
    val all = listOf(
        FindingCategory("fight", "Away / Gulo", "Fight / Disturbance"),
        FindingCategory("shirtless_intoxicated", "Walang damit pang-itaas o lasing", "Shirtless or intoxicated person"),
        FindingCategory("suspicious_person", "Kahina-hinalang tao", "Suspicious person"),
        FindingCategory("noise", "Reklamo sa ingay", "Noise complaint"),
        FindingCategory("streetlight", "Sirang ilaw sa kalye", "Broken streetlight"),
        FindingCategory("minors_curfew", "Menor de edad sa labas lampas curfew", "Minors out past curfew"),
        FindingCategory("drinking_gambling", "Pag-inom o sugal sa kalsada", "Public drinking or gambling"),
        FindingCategory("theft", "Nakawan / pagnanakaw", "Theft / break-in"),
        FindingCategory("accident", "Aksidente", "Accident"),
        FindingCategory("fire_flood", "Panganib ng sunog o baha", "Fire or flood hazard"),
        FindingCategory("blocked_road", "Nakaharang sa daan", "Blocked road"),
        FindingCategory("stray_animals", "Gala na hayop", "Stray animals"),
        FindingCategory("other", "Iba pa", "Other")
    )

    fun label(id: String): String = all.find { it.id == id }?.label ?: id

    /** The Tagalog name, used as the title on finding cards. */
    fun tagalog(id: String): String = all.find { it.id == id }?.tagalog ?: id
}

object FindingRules {
    /**
     * Single-tanod schedules (and old ones with no members): the tanod reports.
     * Batch schedules: only the head reports.
     */
    fun canReport(schedule: Schedule?, user: AppUser): Boolean {
        if (schedule == null || schedule.memberUids.size <= 1) return true
        return user.uid == schedule.headUid
    }
}

@Composable
private fun CategoryRow(c: FindingCategory, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) TtIce else Color.White,
        border = BorderStroke(1.dp, if (selected) TtNavy else TtStroke)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(c.tagalog, color = TtNavy, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                Text(c.english, color = TtMuted, fontSize = 10.sp)
            }
            if (selected) {
                Text("✓", color = TtGreen, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/**
 * The "Report a Finding" card shown during a patrol.
 * Only call this when the user is allowed to report (see FindingRules.canReport).
 */
@Composable
fun FindingForm(patrol: Patrol, user: AppUser, isBatch: Boolean, enabled: Boolean) {
    val route = PatrolData.routes.find { it.id == patrol.routeId }

    var open by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf<FindingCategory?>(null) }
    var checkpoint by remember { mutableStateOf<CheckpointInfo?>(null) }
    var note by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    TtCard {
        if (!open) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        "Active · ${route?.name ?: patrol.routeId}",
                        color = TtNavy,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Record incidents during your round.",
                        color = TtMuted,
                        fontSize = 10.5.sp
                    )
                }
                if (isBatch) TtTag("★ Head Tanod", TtTone.Amber)
            }
            Spacer(Modifier.height(12.dp))
            TtButton(
                "Report a Finding / Mag-ulat",
                { open = true; message = "" },
                TtButtonStyle.Yellow,
                enabled = enabled
            )
        } else {
            TtLabel("1 · WHAT DID YOU SEE? / ANO ANG NAKITA MO?")
            Spacer(Modifier.height(8.dp))
            FindingCategories.all.forEach { c ->
                CategoryRow(c, category?.id == c.id) { category = c }
                Spacer(Modifier.height(6.dp))
            }

            Spacer(Modifier.height(10.dp))
            TtLabel("2 · WHERE? / SAAN?")
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TtChip("Anywhere / Kahit saan", checkpoint == null) { checkpoint = null }
                route?.checkpoints?.forEach { cp ->
                    TtChip("${cp.id} · ${cp.name}", checkpoint?.id == cp.id) { checkpoint = cp }
                }
            }

            Spacer(Modifier.height(16.dp))
            TtLabel("3 · NOTE (OPTIONAL) / TALA (OPSYONAL)")
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 300) note = it },
                placeholder = { Text("What happened?", fontSize = 12.sp) },
                minLines = 3,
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
            Text(
                "${note.length}/300",
                color = TtMuted,
                fontSize = 10.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TtButton(
                    "Submit / Ipadala",
                    {
                        val c = category
                        if (c == null) {
                            isError = true
                            message = "Pick what you saw / Pumili ng nakita"
                        } else {
                            val finding = Finding(
                                patrolId = patrol.id,
                                scheduleId = patrol.scheduleId,
                                routeId = patrol.routeId,
                                checkpointId = checkpoint?.id ?: "",
                                checkpointName = checkpoint?.name ?: "",
                                category = c.id,
                                note = note.trim(),
                                reporterUid = user.uid,
                                reporterName = user.name,
                                deviceTime = System.currentTimeMillis()
                            )
                            isError = false
                            message = "Sending... / Ipinapadala..."
                            FindingRepository.save(finding) { error ->
                                isError = error != null
                                message = error ?: "Finding sent / Naipadala na ang ulat"
                            }
                            category = null
                            checkpoint = null
                            note = ""
                            open = false
                        }
                    },
                    TtButtonStyle.Yellow,
                    Modifier.weight(1f),
                    enabled = enabled
                )
                TtButton(
                    "Cancel / Kanselahin",
                    { open = false; message = "" },
                    TtButtonStyle.Outline,
                    Modifier.weight(1f)
                )
            }
        }
    }

    if (!enabled) {
        TtNote("Patrol time is over. You can no longer submit findings.", TtNoteTone.Warn)
    }
    if (message.isNotEmpty()) {
        TtNote(message, if (isError) TtNoteTone.Danger else TtNoteTone.Green)
    }
}