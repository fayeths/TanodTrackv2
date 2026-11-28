package com.example.tanodtrack_v2

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

private val tanodTabs = listOf(
    TtTab("patrols", "My Patrols", icon = Icons.Outlined.Home),
    TtTab("findings", "Findings", icon = Icons.Outlined.History),
    TtTab("profile", "Profile", icon = Icons.Outlined.Person)
)

@Composable
fun TanodScreen(user: AppUser, onLogout: () -> Unit) {
    val context = LocalContext.current
    val controller = remember(user.uid) { TanodController(context.applicationContext, user) }
    var tab by remember { mutableStateOf("patrols") }
    var viewingPatrols by remember { mutableStateOf(false) }
    var showEndDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    DisposableEffect(controller) {
        controller.attach()
        onDispose {
            controller.detach()
            context.stopService(Intent(context, PatrolService::class.java))
        }
    }

    val ongoing = controller.ongoing
    val clock = rememberNow()
    val expired = ongoing != null && PatrolTime.isExpired(ongoing, clock)

    // Starting or ending a patrol always lands on the right screen
    LaunchedEffect(ongoing?.id) { viewingPatrols = false }

    // Phone Back button: Active Patrol -> My Patrols
    BackHandler(enabled = ongoing != null && tab == "patrols" && !viewingPatrols) {
        viewingPatrols = true
    }

    // Patrol closed -> stop scanning. Time ran out -> stop scanning and close the patrol.
    LaunchedEffect(ongoing?.id, expired) {
        if (ongoing == null) {
            if (controller.scanning) controller.pauseScan()
        } else if (expired) {
            controller.pauseScan()
            PatrolRepository.autoClose(ongoing)
        }
    }

    // Keep the app alive (with a notification) while a patrol is running
    LaunchedEffect(ongoing?.id) {
        val intent = Intent(context, PatrolService::class.java)
        if (ongoing != null) {
            try {
                ContextCompat.startForegroundService(context, intent)
            } catch (e: Exception) {
                // Missing permission: the patrol still works, just without the notification
            }
        } else {
            context.stopService(intent)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val scanGranted = result[Manifest.permission.BLUETOOTH_SCAN] == true ||
                result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (scanGranted) pendingAction?.invoke()
        pendingAction = null
    }

    fun withPermission(action: () -> Unit) {
        pendingAction = action
        val permissions = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(Manifest.permission.BLUETOOTH_SCAN)
            else add(Manifest.permission.ACCESS_FINE_LOCATION)
            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        }.toTypedArray()
        launcher.launch(permissions)
    }

    TtScaffold(
        roleTag = "TANOD MODE",
        tabs = tanodTabs,
        selected = tab,
        onSelect = { tab = it }
    ) {
        if (tab == "profile") {
            TanodProfileContent(user, controller, onLogoutClick = { showLogoutDialog = true })
        } else if (tab == "findings") {
            TanodFindingsTab(user, controller.schedules, ongoing, expired)
        } else if (ongoing == null || viewingPatrols) {
            MyPatrolsContent(
                controller,
                onStart = { schedule ->
                    withPermission { controller.startPatrol(schedule) }
                },
                activePatrol = ongoing,
                onResume = { viewingPatrols = false }
            )
        } else {
            ActivePatrolContent(
                c = controller,
                patrol = ongoing,
                onPauseResume = {
                    if (controller.scanning) controller.pauseScan()
                    else withPermission { controller.resumeScan() }
                },
                onEnd = { showEndDialog = true },
                onBack = { viewingPatrols = true }
            )
        }
    }

    if (showEndDialog) {
        val visitedCount = ongoing?.let { controller.visitedMap(it.id).size } ?: 0
        val total = ongoing?.let { controller.totalFor(it) } ?: 0
        AlertDialog(
            onDismissRequest = { showEndDialog = false },
            containerColor = Color.White,
            title = { Text("End patrol?", color = TtNavy, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "You have visited $visitedCount of $total checkpoints. " +
                            "Checkpoints you have not visited will be recorded as missed.",
                    color = TtMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showEndDialog = false
                    controller.endPatrol()
                }) { Text("End Patrol", color = TtRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDialog = false }) {
                    Text("Keep Patrolling", color = TtNavy)
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color.White,
            title = { Text("Log out?", color = TtNavy, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (ongoing != null)
                        "You have a patrol in progress. Logging out stops scanning on this phone."
                    else
                        "You will need to sign in again to see your patrols.",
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

// =====================================================================
// PROFILE
// =====================================================================

@Composable
fun ColumnScope.TanodProfileContent(
    user: AppUser,
    controller: TanodController,
    onLogoutClick: () -> Unit
) {
    val now = System.currentTimeMillis()
    val email = remember { AuthRepository.currentEmail() ?: "-" }
    val initials = user.name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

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
                    Text(initials, color = TtYellow, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "ACCOUNT PROFILE",
                        color = TtMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        user.name,
                        color = TtNavy,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                TtTag("Tanod", TtTone.Navy)
            }
        }

        TtSectionHeader("Account details", "Read-only")
        TtCard {
            DetailRow("Name", user.name, true)
            DetailRow("Role", "Tanod", true)
            DetailRow("Barangay", user.barangay.ifBlank { PatrolData.BARANGAY }, true)
            DetailRow("Email", email, false)
        }

        TtSectionHeader("Patrol statistics", "Your activity")
        TtCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox(controller.completedCount().toString(), "Patrols completed", Modifier.weight(1f))
                StatBox(controller.missedCount(now).toString(), "Patrols missed", Modifier.weight(1f))
                StatBox(controller.verifiedCheckInCount().toString(), "Checkpoints verified", Modifier.weight(1f))
            }
        }

        TtSectionHeader("Application", "Version information")
        TtCard {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TanodTrack for Android", color = TtNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("v1.0", color = TtMuted, fontSize = 11.sp)
            }
        }

        TtButton("Log Out", onLogoutClick, TtButtonStyle.Red)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String, divider: Boolean) {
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
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
    if (divider) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEFF2F4)))
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(13.dp), color = TtIce) {
        Column(
            Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = TtNavy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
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