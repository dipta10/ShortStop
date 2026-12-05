package com.shortstop.app

import java.time.DayOfWeek

internal data class WeeklySchedule(
    val enabled: Boolean,
    val days: Int,
    val startMinute: Int,
    val endMinute: Int,
) {
    fun startsOn(day: DayOfWeek): Boolean = days and (1 shl (day.value - 1)) != 0

    fun includes(day: DayOfWeek, minute: Int): Boolean {
        if (!enabled) return true
        if (startMinute == endMinute) return false
        if (startMinute < endMinute) return startsOn(day) && minute in startMinute until endMinute
        // An overnight window belongs to the selected day it starts on.
        return (startsOn(day) && minute >= startMinute) ||
            (startsOn(day.minus(1)) && minute < endMinute)
    }
}
