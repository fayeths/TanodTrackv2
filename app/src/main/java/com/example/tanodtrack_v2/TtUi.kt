package com.example.tanodtrack_v2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- Colors (from the Figma stylesheet) ----------
val TtNavy = Color(0xFF192853)
val TtYellow = Color(0xFFFFE14F)
val TtIce = Color(0xFFECF4F7)
val TtCanvas = Color(0xFFF7FAFB)
val TtMuted = Color(0xFF68788B)
val TtStroke = Color(0xFFE1EAF0)
val TtGreen = Color(0xFF267753)
val TtGreenBg = Color(0xFFE8F5EE)
val TtOrange = Color(0xFFA56819)
val TtOrangeBg = Color(0xFFFFF2DC)
val TtRed = Color(0xFFB84242)
val TtRedBg = Color(0xFFFDECEC)
val TtGray = Color(0xFF687584)
val TtGrayBg = Color(0xFFEFF2F4)

enum class TtTone { Default, Green, Amber, Red, Gray, Yellow, Navy }
enum class TtButtonStyle { Yellow, Navy, Outline, Red }
enum class TtNoteTone { Info, Danger, Warn, Green }
enum class CpState { Visited, Missed, Pending }

/** glyph is the old emoji fallback (used by screens that haven't switched to icons yet). */
data class TtTab(
    val id: String,
    val label: String,
    val glyph: String = "",
    val icon: ImageVector? = null
)

// ---------- Layout pieces ----------

@Composable
fun TtScaffold(
    roleTag: String,
    tabs: List<TtTab>,
    selected: String,
    onSelect: (String) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    ProvideTextStyle(
        LocalTextStyle.current.copy(
            fontFamily = Inter,
            lineHeight = TextUnit.Unspecified,
            letterSpacing = 0.sp
        )
    ) {
        Column(Modifier.fillMaxSize().background(TtCanvas)) {
            Column(
                Modifier.weight(1f).fillMaxWidth().statusBarsPadding().padding(horizontal = 24.dp)
            ) {
                TtBrandBar(roleTag)
                content()
            }
            TtBottomNav(tabs, selected, onSelect)
        }
    }
}

@Composable
fun TtBrandBar(roleTag: String) {
    Row(
        Modifier.fillMaxWidth().height(52.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.tanod_logo),
                contentDescription = "TanodTrack logo",
                modifier = Modifier.size(29.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("TanodTrack", color = TtNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Surface(
            shape = CircleShape,
            color = TtIce,
            border = BorderStroke(1.dp, Color(0xFFDFE9EF))
        ) {
            Text(
                roleTag,
                color = TtNavy,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun TtHeadline(eyebrow: String, title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp)) {
        Text(
            eyebrow,
            color = TtMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.75.sp
        )
        Spacer(Modifier.height(5.dp))
        Text(title, color = TtNavy, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = TtMuted, fontSize = 12.sp)
    }
}

@Composable
fun TtSectionHeader(title: String, meta: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = TtNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(meta, color = TtMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TtCard(
    modifier: Modifier = Modifier,
    navy: Boolean = false,
    padding: Dp = 15.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(bottom = 10.dp),
        shape = RoundedCornerShape(19.dp),
        color = if (navy) TtNavy else Color.White,
        border = BorderStroke(1.dp, if (navy) TtNavy else TtStroke)
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

@Composable
fun TtDivider(onNavy: Boolean = false) {
    Box(
        Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(if (onNavy) Color.White.copy(alpha = 0.17f) else TtStroke)
    )
}

@Composable
fun TtTag(text: String, tone: TtTone = TtTone.Default) {
    val bg = when (tone) {
        TtTone.Default -> TtIce
        TtTone.Green -> TtGreenBg
        TtTone.Amber -> TtOrangeBg
        TtTone.Red -> TtRedBg
        TtTone.Gray -> TtGrayBg
        TtTone.Yellow -> TtYellow
        TtTone.Navy -> TtNavy
    }
    val fg = when (tone) {
        TtTone.Default -> TtNavy
        TtTone.Green -> TtGreen
        TtTone.Amber -> TtOrange
        TtTone.Red -> TtRed
        TtTone.Gray -> TtGray
        TtTone.Yellow -> TtNavy
        TtTone.Navy -> Color.White
    }
    Surface(shape = CircleShape, color = bg) {
        Text(
            text,
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun TtProgress(
    fraction: Float,
    fill: Color = TtGreen,
    track: Color = Color(0xFFE6EDF1),
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(50))
            .background(track)
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(fill, RoundedCornerShape(50))
        )
    }
}

@Composable
fun TtCheckRow(
    number: Int,
    title: String,
    sub: String,
    state: CpState,
    tagText: String,
    showDivider: Boolean
) {
    val visited = state == CpState.Visited
    val bg = when (state) {
        CpState.Visited -> Color.Transparent
        CpState.Missed -> TtRedBg
        CpState.Pending -> TtIce
    }
    val fg = when (state) {
        CpState.Visited -> TtGreen
        CpState.Missed -> TtRed
        CpState.Pending -> TtNavy
    }
    val tone = when (state) {
        CpState.Visited -> TtTone.Green
        CpState.Missed -> TtTone.Red
        CpState.Pending -> TtTone.Gray
    }
    Row(
        Modifier
            .fillMaxWidth()
            .then(
                if (visited) Modifier
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(TtGreenBg)
                else Modifier
            )
            .padding(horizontal = if (visited) 8.dp else 0.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(31.dp).background(bg, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (visited) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = TtGreen,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    "%02d".format(number),
                    color = fg,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TtNavy, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = TtMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
        if (visited) {
            // Figma shows "Visited" as plain green text, not a pill
            Text(tagText, color = TtGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        } else {
            TtTag(tagText, tone)
        }
    }
    if (showDivider && !visited) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEFF2F4)))
    }
}

@Composable
fun TtNote(text: String, tone: TtNoteTone = TtNoteTone.Info) {
    val bg = when (tone) {
        TtNoteTone.Info -> TtIce
        TtNoteTone.Danger -> TtRedBg
        TtNoteTone.Warn -> TtOrangeBg
        TtNoteTone.Green -> TtGreenBg
    }
    val fg = when (tone) {
        TtNoteTone.Info -> TtNavy
        TtNoteTone.Danger -> TtRed
        TtNoteTone.Warn -> TtOrange
        TtNoteTone.Green -> TtGreen
    }
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        shape = RoundedCornerShape(13.dp),
        color = bg
    ) {
        Text(text, color = fg, fontSize = 10.5.sp, modifier = Modifier.padding(11.dp))
    }
}

@Composable
fun TtButton(
    text: String,
    onClick: () -> Unit,
    style: TtButtonStyle = TtButtonStyle.Yellow,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val container = when (style) {
        TtButtonStyle.Yellow -> TtYellow
        TtButtonStyle.Navy -> TtNavy
        TtButtonStyle.Outline -> Color.White
        TtButtonStyle.Red -> TtRedBg
    }
    val content = when (style) {
        TtButtonStyle.Yellow -> TtNavy
        TtButtonStyle.Navy -> Color.White
        TtButtonStyle.Outline -> TtNavy
        TtButtonStyle.Red -> TtRed
    }
    val border = when (style) {
        TtButtonStyle.Outline -> BorderStroke(1.dp, Color(0xFFCDD9E1))
        TtButtonStyle.Red -> BorderStroke(1.dp, Color(0xFFF2CCCC))
        else -> null
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(15.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = Color(0xFFE8EDF1),
            disabledContentColor = Color(0xFF8B96A1)
        ),
        border = border,
        elevation = null,
        modifier = modifier.fillMaxWidth().heightIn(min = 49.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TtBottomNav(tabs: List<TtTab>, selected: String, onSelect: (String) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = TtNavy,
            shadowElevation = 8.dp
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                tabs.forEach { tab ->
                    val active = tab.id == selected
                    val inactive = Color.White.copy(alpha = 0.5f)
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelect(tab.id) }
                            .padding(horizontal = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(width = 42.dp, height = 32.dp)
                                .background(
                                    if (active) TtYellow else Color.Transparent,
                                    RoundedCornerShape(13.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (tab.icon != null) {
                                Icon(
                                    tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (active) TtNavy else inactive,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(tab.glyph, fontSize = 16.sp)
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            tab.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) TtYellow else inactive
                        )
                    }
                }
            }
        }
    }
}