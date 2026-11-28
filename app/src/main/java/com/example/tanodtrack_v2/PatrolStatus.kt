package com.example.tanodtrack_v2

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale

object PatrolTime {
    /** Start of the schedule window as epoch millis, or 0 if the date/time can't be read. */
    fun startOf(schedule: Schedule): Long {
        return try {
            val f = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            f.isLenient = false
            f.parse("${schedule.date} ${schedule.startTime}")?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    /** End of the schedule window as epoch millis, or 0 if the date/time can't be read. */
    fun endOf(schedule: Schedule): Long {
        return try {
            val f = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            f.isLenient = false
            val start = f.parse("${schedule.date} ${schedule.startTime}")?.time ?: return 0L
            var end = f.parse("${schedule.date} ${schedule.endTime}")?.time ?: return 0L
            if (end <= start) end += 24L * 60 * 60 * 1000 // overnight shift
            end
        } catch (e: Exception) {
            0L
        }
    }

    const val EARLY_START_MS = 10L * 60 * 1000

    /** True from 10 minutes before the start time until the window ends. */
    fun canStart(schedule: Schedule, now: Long): Boolean {
        val start = startOf(schedule)
        val end = endOf(schedule)
        return start > 0L && end > 0L && now >= start - EARLY_START_MS && now <= end
    }

    fun isScheduleOver(schedule: Schedule, now: Long): Boolean {
        val end = endOf(schedule)
        return end > 0L && now > end
    }

    fun isExpired(patrol: Patrol, now: Long): Boolean =
        patrol.scheduledEnd > 0L && now > patrol.scheduledEnd
}

/** Current time that refreshes every few seconds, so screens update when a window closes. */
@Composable
fun rememberNow(intervalMs: Long = 15_000L): Long {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(intervalMs)
            now = System.currentTimeMillis()
        }
    }
    return now
}