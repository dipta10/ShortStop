package com.shortstop.app

import android.content.Context
import java.time.LocalDate

private const val PAUSE_MINUTES = "pause_minutes"
private const val PAUSED_UNTIL = "paused_until"
private const val COUNT_DATE = "count_date"
private const val COUNT = "blocked_count"

internal object LocalStatus {
    val pausePresets = listOf(5, 10, 15, 30)

    fun pauseMinutes(context: Context): Int = context.shortStopPreferences.getInt(PAUSE_MINUTES, 10)

    fun setPauseMinutes(context: Context, minutes: Int) {
        require(minutes in pausePresets)
        context.shortStopPreferences.edit().putInt(PAUSE_MINUTES, minutes).apply()
    }

    fun pausedUntil(context: Context): Long = context.shortStopPreferences.getLong(PAUSED_UNTIL, 0L)

    fun remainingPauseMs(context: Context): Long =
        (pausedUntil(context) - System.currentTimeMillis()).coerceAtLeast(0L)

    fun togglePause(context: Context) {
        val now = System.currentTimeMillis()
        val until = if (pausedUntil(context) > now) 0L else now + pauseMinutes(context) * 60_000L
        context.shortStopPreferences.edit().putLong(PAUSED_UNTIL, until).apply()
    }

    fun blockedToday(context: Context): Int = countFor(context, LocalDate.now().toString())

    private fun countFor(context: Context, date: String): Int = context.shortStopPreferences.let {
        if (it.getString(COUNT_DATE, null) == date) it.getInt(COUNT, 0) else 0
    }

    fun recordBlock(context: Context) {
        val date = LocalDate.now().toString()
        context.shortStopPreferences.edit().putString(COUNT_DATE, date)
            .putInt(COUNT, countFor(context, date) + 1).apply()
    }
}
