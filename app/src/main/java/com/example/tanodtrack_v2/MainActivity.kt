package com.example.tanodtrack_v2

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()   // dapat BAGO ang super.onCreate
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
            BeaconDemoScreen(onBack = { beaconDemo = false })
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
}