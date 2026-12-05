package com.shortstop.app

import android.content.Context
import java.time.LocalDate

private const val PAUSE_DURATION_MS = 10 * 60 * 1000L
private const val PAUSED_UNTIL = "paused_until"
private const val COUNT_DATE = "count_date"
private const val COUNT = "blocked_count"

internal object LocalStatus {
    private fun preferences(context: Context) =
        context.getSharedPreferences("shortstop", Context.MODE_PRIVATE)

    fun remainingPauseMs(context: Context): Long =
        (preferences(context).getLong(PAUSED_UNTIL, 0L) - System.currentTimeMillis()).coerceAtLeast(0L)

    fun togglePause(context: Context) {
        val until = if (remainingPauseMs(context) > 0) 0L else System.currentTimeMillis() + PAUSE_DURATION_MS
        preferences(context).edit().putLong(PAUSED_UNTIL, until).apply()
    }

    fun blockedToday(context: Context): Int = countFor(context, LocalDate.now().toString())

    private fun countFor(context: Context, date: String): Int = preferences(context).let {
        if (it.getString(COUNT_DATE, null) == date) it.getInt(COUNT, 0) else 0
    }

    fun recordBlock(context: Context) {
        val date = LocalDate.now().toString()
        preferences(context).edit().putString(COUNT_DATE, date)
            .putInt(COUNT, countFor(context, date) + 1).apply()
    }
}
