package com.example.tanodtrack_v2

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sensors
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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

private val officialTabs = listOf(
    TtTab("tracker", "Tracker", icon = Icons.Outlined.Sensors),
    TtTab("findings", "Findings", icon = Icons.Outlined.Description),
    TtTab("schedules", "Schedules", icon = Icons.Outlined.CalendarMonth),
    TtTab("profile", "Profile", icon = Icons.Outlined.Person)
)

// ---------- Shared small pieces (used by Tracker and Schedules) ----------

@Composable
fun TtChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = CircleShape,
        color = if (selected) TtNavy else Color.White,
        border = BorderStroke(1.dp, if (selected) TtNavy else Color(0xFFCDD9E1))
    ) {
        Text(
            text,
            color = if (selected) Color.White else TtNavy,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun TtLabel(text: String) {
    Text(
        text,
        color = TtMuted,
        fontSize = 9.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.sp
    )
}

// ---------- Shell ----------

@Composable
fun OfficialScreen(user: AppUser, onLogout: () -> Unit) {
    val controller = remember(user.uid) { OfficialController(user) }
    var tab by remember { mutableStateOf("tracker") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    DisposableEffect(controller) {
        controller.attach()
        onDispose { controller.detach() }
    }

    TtScaffold(
        roleTag = "OFFICIAL MODE",
        tabs = officialTabs,
        selected = tab,
        onSelect = { tab = it }
    ) {
        when (tab) {
            "tracker" -> TrackerContent(controller)
            "findings" -> OfficialFindingsScreen()
            "schedules" -> SchedulesContent(controller)
            else -> OfficialProfileContent(user, controller, onLogoutClick = { showLogoutDialog = true })
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color.White,
            title = { Text("Log out?", color = TtNavy, fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    "You will need to sign in again to monitor patrols.",
                    color = TtMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text("Log Out", color = TtRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TtNavy)
                }
            }
        )
    }
}

// ---------- Profile ----------

@Composable
fun ColumnScope.OfficialProfileContent(
    user: AppUser,
    c: OfficialController,
    onLogoutClick: () -> Unit
) {
    val email = remember { AuthRepository.currentEmail() ?: "-" }

    TtHeadline(
        "BARANGAY ${PatrolData.BARANGAY.uppercase()}",
        "My profile",
        "Your account and role information."
    )

    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
        TtCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).background(TtNavy, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        initialsOf(user.name),
                        color = TtYellow,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    TtLabel("ACCOUNT PROFILE")
                    Text(
                        user.name,
                        color = TtNavy,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                TtTag("Official", TtTone.Navy)
            }
        }

        TtSectionHeader("Account details", "Read-only")
        TtCard {
            OfficialDetailRow("Name", user.name, true)
            OfficialDetailRow("Role", "Barangay Official", true)
            OfficialDetailRow("Barangay", user.barangay.ifBlank { PatrolData.BARANGAY }, true)
            OfficialDetailRow("Email", email, false)
        }

        TtSectionHeader("Overview", "Barangay activity")
        TtCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OfficialStatBox(c.tanods.size.toString(), "Tanods", Modifier.weight(1f))
                OfficialStatBox(c.schedules.size.toString(), "Schedules", Modifier.weight(1f))
                OfficialStatBox(
                    c.patrols.count { c.statusOf(it) == TrackerStatus.Complete }.toString(),
                    "Patrols completed",
                    Modifier.weight(1f)
                )
            }
        }

        TtSectionHeader("Application", "Version information")
        TtCard {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TanodTrack for Android", color = TtNavy, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                Text("v1.0", color = TtMuted, fontSize = 11.sp)
            }
        }

        TtButton("Log Out", onLogoutClick, TtButtonStyle.Red)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun OfficialDetailRow(label: String, value: String, divider: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TtMuted, fontSize = 11.sp)
        Text(
            value,
            color = TtNavy,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
    if (divider) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEFF2F4)))
    }
}

@Composable
private fun OfficialStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(13.dp), color = TtIce) {
        Column(
            Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = TtNavy, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                label,
                color = TtMuted,
                fontSize = 9.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }
}