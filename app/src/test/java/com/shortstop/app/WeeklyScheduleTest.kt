package com.shortstop.app

import java.time.DayOfWeek.*
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyScheduleTest {
    @Test fun disabledScheduleDoesNotRestrictAnEnabledBlocker() {
        val schedule = WeeklySchedule(enabled = false, days = 0, startMinute = 0, endMinute = 0)
        assertTrue(schedule.includes(SUNDAY, 0))
        assertTrue(schedule.includes(WEDNESDAY, 1439))
    }

    @Test fun daytimeWindowIncludesStartAndExcludesEnd() {
        val schedule = WeeklySchedule(true, 0b0000001, 9 * 60, 17 * 60)
        assertFalse(schedule.includes(MONDAY, 9 * 60 - 1))
        assertTrue(schedule.includes(MONDAY, 9 * 60))
        assertTrue(schedule.includes(MONDAY, 17 * 60 - 1))
        assertFalse(schedule.includes(MONDAY, 17 * 60))
        assertFalse(schedule.includes(TUESDAY, 10 * 60))
    }

    @Test fun overnightWindowUsesTheDayItStartedOn() {
        val schedule = WeeklySchedule(true, 0b0000001, 22 * 60, 7 * 60)
        assertFalse(schedule.includes(MONDAY, 6 * 60))
        assertTrue(schedule.includes(MONDAY, 22 * 60))
        assertTrue(schedule.includes(TUESDAY, 0))
        assertTrue(schedule.includes(TUESDAY, 7 * 60 - 1))
        assertFalse(schedule.includes(TUESDAY, 7 * 60))
        assertFalse(schedule.includes(TUESDAY, 22 * 60))
    }

    @Test fun overnightWindowWrapsFromSundayIntoMonday() {
        val schedule = WeeklySchedule(true, 0b1000000, 23 * 60, 60)
        assertTrue(schedule.includes(SUNDAY, 23 * 60))
        assertTrue(schedule.includes(MONDAY, 0))
        assertFalse(schedule.includes(MONDAY, 60))
    }

    @Test fun midnightEndDoesNotIncludeAnyOfTheNextDay() {
        val schedule = WeeklySchedule(true, 0b0000001, 22 * 60, 0)
        assertTrue(schedule.includes(MONDAY, 1439))
        assertFalse(schedule.includes(TUESDAY, 0))
    }

    @Test fun emptyDaysAndEqualTimesNeverMatch() {
        assertFalse(WeeklySchedule(true, 0, 9 * 60, 17 * 60).includes(MONDAY, 12 * 60))
        assertFalse(WeeklySchedule(true, 0b1111111, 9 * 60, 9 * 60).includes(MONDAY, 9 * 60))
    }
}
