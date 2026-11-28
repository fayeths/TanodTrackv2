package com.example.tanodtrack_v2

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BeaconDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val beacon = remember { BleBeacon(context) }
    var running by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(PatrolData.allCheckpoints.first()) }
    var message by remember { mutableStateOf("") }

    // Stop advertising when leaving the screen
    val runningNow = rememberUpdatedState(running)
    DisposableEffect(Unit) {
        onDispose { if (runningNow.value) beacon.stop() }
    }

    BackHandler { onBack() }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it }) {
            beacon.start(selected.id)
            running = true
            message = ""
        } else {
            message = "Bluetooth permission is needed to play a checkpoint beacon."
        }
    }

    fun toggleBeacon() {
        if (running) {
            beacon.stop()
            running = false
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            launcher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_ADVERTISE,
                    Manifest.permission.BLUETOOTH_CONNECT
                )
            )
        } else {
            beacon.start(selected.id)
            running = true
        }
    }

    val selectedRoute = PatrolData.routes.firstOrNull { r -> r.checkpoints.any { it.id == selected.id } }
    val selectedIndex = selectedRoute?.checkpoints?.indexOfFirst { it.id == selected.id } ?: 0
    val positionLabel = when {
        selectedRoute == null -> ""
        selectedIndex == 0 -> "First checkpoint"
        selectedIndex == selectedRoute.checkpoints.lastIndex -> "Final checkpoint"
        else -> "Next checkpoint"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(TtCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        // ----- Back button -----
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val backShape = RoundedCornerShape(14.dp)
            Box(
                Modifier
                    .size(44.dp)
                    .clip(backShape)
                    .background(Color.White)
                    .border(1.dp, TtStroke, backShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.ChevronLeft,
                    contentDescription = "Back to login",
                    tint = TtNavy,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Text("Back to login", color = TtNavy, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(14.dp))
        TtHeadline(
            "BACK TO LOGIN ‹",
            "Beacon demo",
            "Test a checkpoint without signing in."
        )

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {

            // ----- Header card -----
            TtCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f).padding(end = 10.dp)) {
                        TtLabel("BEACON DEMO · NO LOGIN")
                        Text(
                            "Pick the checkpoint this phone plays.",
                            color = TtNavy,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    if (running) {
                        BeaconPill("Broadcasting", TtGreenBg, TtGreen, Icons.Outlined.Sensors)
                    } else {
                        BeaconPill("Stopped", TtGrayBg, TtGray, Icons.Outlined.Sensors)
                    }
                }
            }

            // ----- One card per route -----
            PatrolData.routes.forEach { route ->
                TtSectionHeader(route.name, "${route.checkpoints.size} checkpoints")
                TtCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        route.checkpoints.forEach { cp ->
                            BeaconChip(
                                text = cp.id,
                                selected = cp.id == selected.id,
                                enabled = !running
                            ) { selected = cp }
                        }
                    }
                }
            }

            // ----- Selected checkpoint -----
            TtSectionHeader("Selected checkpoint", "")
            TtCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp).background(TtYellow, RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = TtNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${selected.id} · ${selected.name}",
                            color = TtNavy,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${selectedRoute?.name ?: ""} · $positionLabel",
                            color = TtMuted,
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TtTag("Selected", TtTone.Yellow)
                }
            }

            // ----- Beacon status -----
            TtCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp).background(TtIce, RoundedCornerShape(13.dp)),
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
                        Text("Beacon status", color = TtNavy, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (running) "Playing ${selected.id} · nearby phones can detect it"
                            else "Ready to simulate a checkpoint",
                            color = TtMuted,
                            fontSize = 10.5.sp,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TtTag(if (running) "On" else "Off", if (running) TtTone.Green else TtTone.Gray)
                }
            }

            if (message.isNotEmpty()) TtNote(message, TtNoteTone.Danger)

            Spacer(Modifier.height(4.dp))
            TtButton(
                text = if (running) "Stop Beacon" else "Start Beacon",
                onClick = { toggleBeacon() },
                style = if (running) TtButtonStyle.Navy else TtButtonStyle.Yellow,
                icon = if (running) Icons.Outlined.Stop else Icons.Outlined.Sensors
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BeaconChip(text: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = Modifier.clip(shape).clickable(enabled = enabled) { onClick() },
        shape = shape,
        color = if (selected) TtYellow else Color.White,
        border = BorderStroke(1.dp, if (selected) TtYellow else Color(0xFFCDD9E1))
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Sensors,
                contentDescription = null,
                tint = TtNavy.copy(alpha = if (enabled || selected) 1f else 0.4f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text,
                color = TtNavy.copy(alpha = if (enabled || selected) 1f else 0.4f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun BeaconPill(text: String, bg: Color, fg: Color, icon: ImageVector) {
    Surface(shape = CircleShape, color = bg) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(5.dp))
            Text(text, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}