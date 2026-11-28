package com.example.tanodtrack_v2

import android.Manifest
import android.app.Activity
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TanodTheme {
                AppRoot()
            }
        }
    }

    @Composable
    fun AppRoot() {
        var user by remember { mutableStateOf<AppUser?>(null) }
        var beaconDemo by remember { mutableStateOf(false) }
        var checking by remember { mutableStateOf(true) }
        val current = user
        val onLogin = !checking && !beaconDemo && current == null

        // Restore the Firebase session on launch
        LaunchedEffect(Unit) {
            AuthRepository.restoreSession {
                user = it
                checking = false
            }
        }

        // Login has a dark header, so the status bar icons must be light there
        val view = LocalView.current
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                    !onLogin
            }
        }

        if (checking) {
            Box(
                Modifier.fillMaxSize().background(CanvasBg),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading...", color = TextSecondary)
            }
        } else if (onLogin) {
            LoginScreen(
                onLoggedIn = { user = it },
                onBeaconDemo = { beaconDemo = true }
            )
        } else if (beaconDemo) {
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(24.dp)) {
                Button(onClick = { beaconDemo = false }) { Text("Back") }
                Spacer(Modifier.height(24.dp))
                BeaconTestScreen()
            }
        } else if (current != null && current.role == "official") {
            OfficialScreen(
                user = current,
                onLogout = {
                    AuthRepository.logout()
                    user = null
                }
            )
        } else if (current != null) {
            TanodScreen(
                user = current,
                onLogout = {
                    AuthRepository.logout()
                    user = null
                }
            )
        }
    }

    @Composable
    fun LoginScreen(onLoggedIn: (AppUser) -> Unit, onBeaconDemo: () -> Unit) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var showPassword by remember { mutableStateOf(false) }
        var loading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf("") }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CanvasBg,
            unfocusedContainerColor = CanvasBg,
            focusedBorderColor = SpaceCadet,
            unfocusedBorderColor = BorderColor,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = SpaceCadet,
            focusedPlaceholderColor = TextSecondary,
            unfocusedPlaceholderColor = TextSecondary
        )

        Box(Modifier.fillMaxSize().background(CanvasBg)) {
            // Dark header with the decorative circles
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(370.dp)
                    .background(SpaceCadet)
                    .clipToBounds()
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.05f),
                            radius = size.width * 0.62f,
                            center = Offset(size.width * 1.0f, size.height * 0.10f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.10f),
                            radius = size.width * 0.50f,
                            center = Offset(size.width * 1.0f, size.height * 0.10f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
            ) {
                // ----- Header content -----
                Column(Modifier.padding(horizontal = 24.dp).padding(top = 24.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Placeholder logo. Swap for your real logo image later.
                            Box(
                                Modifier.size(52.dp)
                                    .background(GargoyleGas, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📍", fontSize = 26.sp)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(
                                    "TanodTrack",
                                    color = White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    "Every patrol. Verified.",
                                    color = AliceBlue.copy(alpha = 0.8f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Surface(shape = CircleShape, color = GargoyleGas) {
                            Text(
                                "Barangay ${PatrolData.BARANGAY}",
                                color = SpaceCadet,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(36.dp))
                    Text(
                        "Patrols you can\ncount on.",
                        color = White,
                        fontSize = 34.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Secure, dependable verification for every\nbarangay round.",
                        color = AliceBlue.copy(alpha = 0.85f),
                        fontSize = 14.sp
                    )
                }

                Spacer(Modifier.height(32.dp))

                // ----- Login card -----
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = CardBg,
                    shadowElevation = 10.dp
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Text(
                            "Welcome back",
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Sign in with your authorized account.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(20.dp))

                        Text(
                            "Email address",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            placeholder = { Text("Enter email address") },
                            leadingIcon = { Text("✉", fontSize = 18.sp, color = TextSecondary) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Password",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            placeholder = { Text("Enter password") },
                            leadingIcon = { Text("🔒", fontSize = 16.sp) },
                            trailingIcon = {
                                TextButton(onClick = { showPassword = !showPassword }) {
                                    Text(
                                        if (showPassword) "Hide" else "Show",
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation =
                                if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Your role is automatically determined by your account.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(20.dp))

                        Button(
                            enabled = !loading && email.isNotBlank() && password.isNotBlank(),
                            onClick = {
                                loading = true
                                error = ""
                                AuthRepository.login(email.trim(), password) { loggedIn, message ->
                                    loading = false
                                    if (loggedIn != null) onLoggedIn(loggedIn)
                                    else error = message ?: "Login failed"
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GargoyleGas,
                                contentColor = SpaceCadet,
                                disabledContainerColor = GargoyleGas.copy(alpha = 0.5f),
                                disabledContentColor = SpaceCadet.copy(alpha = 0.5f)
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            modifier = Modifier.fillMaxWidth().height(54.dp)
                        ) {
                            Text(
                                if (loading) "Logging in..." else "Log In",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (!loading) {
                                Spacer(Modifier.width(8.dp))
                                Text("→", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        if (error.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Surface(shape = RoundedCornerShape(12.dp), color = ChipRedBg) {
                                Text(
                                    error,
                                    color = ChipRedText,
                                    fontSize = 13.sp,
                                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = onBeaconDemo,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                "Beacon Demo (No Login)",
                                color = SpaceCadet,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
                Text(
                    "TanodTrack • Barangay patrol verification",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp)
                )
            }
        }
    }

    @Composable
    fun BeaconTestScreen() {
        val context = LocalContext.current
        val beacon = remember { BleBeacon(context) }
        var running by remember { mutableStateOf(false) }
        var selected by remember { mutableStateOf(PatrolData.allCheckpoints.first()) }

        val launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            if (result.values.all { it }) {
                beacon.start(selected.id)
                running = true
            }
        }

        Column {
            Text("Pick the checkpoint this phone plays:")
            Spacer(Modifier.height(8.dp))
            PatrolData.routes.forEach { route ->
                Text(route.name)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    route.checkpoints.forEach { cp ->
                        Button(
                            enabled = !running && cp.id != selected.id,
                            onClick = { selected = cp }
                        ) { Text(cp.id) }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Text("Selected: ${selected.id} - ${selected.name}")
            Spacer(Modifier.height(8.dp))
            Text(if (running) "Beacon ${selected.id} is advertising" else "Beacon is off")
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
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
            }) { Text(if (running) "Stop beacon" else "Start beacon") }
        }
    }
}