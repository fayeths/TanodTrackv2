package com.example.tanodtrack_v2

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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

data class TtTab(val id: String, val label: String, val glyph: String)

// ---------- Layout pieces ----------

@Composable
fun TtScaffold(
    roleTag: String,
    tabs: List<TtTab>,
    selected: String,
    onSelect: (String) -> Unit,
    content: @Composable ColumnScope.() -> Unit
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

@Composable
fun TtBrandBar(roleTag: String) {
    Row(
        Modifier.fillMaxWidth().height(52.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(29.dp).background(TtNavy, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = TtYellow, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(8.dp))
            Text("TanodTrack", color = TtNavy, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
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
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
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
        Text(title, color = TtNavy, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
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
        Text(title, color = TtNavy, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        Text(meta, color = TtMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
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
    val bg = when (state) {
        CpState.Visited -> TtGreenBg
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
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(31.dp).background(bg, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (state == CpState.Visited) "✓" else "%02d".format(number),
                color = fg,
                fontSize = if (state == CpState.Visited) 14.sp else 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TtNavy, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
            Text(sub, color = TtMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
        TtTag(tagText, tone)
    }
    if (showDivider) {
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
    enabled: Boolean = true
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
        Text(
            text,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TtBottomNav(tabs: List<TtTab>, selected: String, onSelect: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 21.dp, topEnd = 21.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, Color(0xFFE7EDF0))
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 19.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            tabs.forEach { tab ->
                val active = tab.id == selected
                val tint = if (active) TtNavy else Color(0xFF8492A0)
                Column(
                    Modifier.clickable { onSelect(tab.id) }.padding(horizontal = 14.dp),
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
                        Text(tab.glyph, fontSize = 16.sp, color = tint)
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(tab.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tint)
                }
            }
        }
    }
}