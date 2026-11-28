package com.example.tanodtrack_v2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

object TimeDisplay {
    /** "20:00" -> "8:00 PM". Returns the input unchanged if it can't be read. */
    fun to12h(time24: String): String {
        val parts = time24.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: return time24
        val m = parts.getOrNull(1)?.toIntOrNull() ?: return time24
        val suffix = if (h >= 12) "PM" else "AM"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, suffix)
    }

    /** Hour 1-12, minute 0-59 and AM/PM -> "HH:mm" for saving. Null if invalid. */
    fun to24h(hourText: String, minuteText: String, pm: Boolean): String? {
        val h = hourText.trim().toIntOrNull() ?: return null
        val m = minuteText.trim().toIntOrNull() ?: return null
        if (h !in 1..12 || m !in 0..59) return null
        val h24 = (h % 12) + if (pm) 12 else 0
        return String.format(Locale.US, "%02d:%02d", h24, m)
    }
}

@Composable
fun TimeInput(
    label: String,
    hour: String,
    minute: String,
    pm: Boolean,
    onHour: (String) -> Unit,
    onMinute: (String) -> Unit,
    onPm: (Boolean) -> Unit
) {
    Column {
        Text(label)
        Spacer(Modifier.height(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = hour,
                onValueChange = { if (it.length <= 2 && it.all { c -> c.isDigit() }) onHour(it) },
                label = { Text("Hour") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            Text(":")
            OutlinedTextField(
                value = minute,
                onValueChange = { if (it.length <= 2 && it.all { c -> c.isDigit() }) onMinute(it) },
                label = { Text("Min") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = pm, onClick = { onPm(false) }) { Text("AM") }
            Button(enabled = !pm, onClick = { onPm(true) }) { Text("PM") }
        }
    }
}