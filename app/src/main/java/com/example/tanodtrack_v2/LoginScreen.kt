package com.example.tanodtrack_v2

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ProvideTextStyle

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_bold, FontWeight.Bold)
)

@Composable
fun LoginScreen(onLoggedIn: (AppUser) -> Unit, onBeaconDemo: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    ProvideTextStyle(LocalTextStyle.current.copy(fontFamily = Inter)) {
        Box(Modifier.fillMaxSize().background(CanvasBg)) {

            // ---------- Navy header with decorative circles ----------
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(366.dp)
                    .background(SpaceCadet)
                    .clipToBounds()
                    .drawBehind {
                        val center = Offset(size.width - 8.dp.toPx(), 120.dp.toPx())
                        drawCircle(
                            color = Color.White.copy(alpha = 0.04f),
                            radius = 200.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.12f),
                            radius = 135.dp.toPx(),
                            center = Offset(size.width + 20.dp.toPx(), 150.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
            ) {
                // ---------- Header content ----------
                Column(Modifier.padding(horizontal = 31.dp).padding(top = 22.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.tanod_logo),
                                contentDescription = "TanodTrack logo",
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(Modifier.width(18.dp))
                            Column {
                                Text(
                                    "TanodTrack",
                                    color = White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Every patrol. Verified.",
                                    color = AliceBlue.copy(alpha = 0.8f),
                                    fontSize = 12.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        Surface(shape = CircleShape, color = GargoyleGas) {
                            Text(
                                "Barangay ${PatrolData.BARANGAY}",
                                color = SpaceCadet,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(44.dp))
                    Text(
                        "Patrols you can\ncount on.",
                        color = White,
                        fontSize = 34.sp,
                        lineHeight = 37.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Secure, dependable verification for every\nbarangay round.",
                        color = AliceBlue.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        lineHeight = 19.sp
                    )
                }

                Spacer(Modifier.height(40.dp))

                // ---------- Login card ----------
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 19.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = CardBg,
                    shadowElevation = 10.dp
                ) {
                    Column(Modifier.padding(horizontal = 23.dp).padding(top = 28.dp, bottom = 28.dp)) {
                        Text(
                            "Welcome back",
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Sign in with your authorized account.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(22.dp))

                        FieldLabel("Email address")
                        Spacer(Modifier.height(8.dp))
                        LoginField(
                            value = email,
                            onValueChange = { email = it },
                            placeholder = "Enter email address",
                            leadingIcon = Icons.Outlined.Mail,
                            keyboardType = KeyboardType.Email
                        )

                        Spacer(Modifier.height(16.dp))

                        FieldLabel("Password")
                        Spacer(Modifier.height(8.dp))
                        LoginField(
                            value = password,
                            onValueChange = { password = it },
                            placeholder = "Enter password",
                            leadingIcon = Icons.Outlined.Lock,
                            keyboardType = KeyboardType.Password,
                            isPassword = true,
                            passwordVisible = showPassword,
                            onTogglePassword = { showPassword = !showPassword }
                        )

                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Your role is automatically determined by your account.",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(4.dp))

                        val shape = RoundedCornerShape(16.dp)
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
                            shape = shape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GargoyleGas,
                                contentColor = SpaceCadet,
                                disabledContainerColor = GargoyleGas.copy(alpha = 0.5f),
                                disabledContentColor = SpaceCadet.copy(alpha = 0.5f)
                            ),
                            elevation = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(
                                    elevation = 14.dp,
                                    shape = shape,
                                    ambientColor = GargoyleGas,
                                    spotColor = GargoyleGas
                                )
                        ) {
                            Text(
                                if (loading) "Logging in..." else "Log In",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (!loading) {
                                Spacer(Modifier.width(14.dp))
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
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

                        Spacer(Modifier.height(10.dp))
                        TextButton(
                            onClick = onBeaconDemo,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(
                                Icons.Outlined.Sensors,
                                contentDescription = null,
                                tint = SpaceCadet,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Beacon Demo (No Login)",
                                color = SpaceCadet,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }

                Spacer(Modifier.height(40.dp))
                Text(
                    "TanodTrack • Barangay patrol verification",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 40.dp)
                )
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {}
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)

    Row(
        Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .background(CanvasBg)
            .border(1.dp, if (focused) SpaceCadet else BorderColor, shape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            leadingIcon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(placeholder, color = TextSecondary, fontSize = 13.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = Inter,
                    fontSize = 13.sp,
                    color = TextPrimary
                ),
                cursorBrush = SolidColor(SpaceCadet),
                visualTransformation =
                    if (isPassword && !passwordVisible) PasswordVisualTransformation()
                    else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
            )
        }
        if (isPassword) {
            Spacer(Modifier.width(8.dp))
            Icon(
                if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                tint = TextSecondary,
                modifier = Modifier
                    .size(20.dp)
                    .clickable(onClick = onTogglePassword)
            )
        }
    }
}