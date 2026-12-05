package com.shortstop.app

import android.content.Context
import java.time.LocalDateTime

internal val Context.shortStopPreferences
    get() = getSharedPreferences("shortstop", Context.MODE_PRIVATE)

internal enum class BlockTarget(
    val packageName: String,
    private val preferenceKey: String,
    val label: Int,
    val message: Int,
    val testInstruction: Int,
    vararg playerIds: String,
    alternatePackage: String? = null,
) {
    YOUTUBE(
        "com.google.android.youtube", "blocking", R.string.switch_label, R.string.blocked,
        R.string.test_youtube, "reel_watch_fragment_root", "reel_player_page_container", "reel_player_overlay",
    ),
    INSTAGRAM(
        "com.instagram.android", "block_instagram", R.string.instagram_switch_label,
        R.string.instagram_blocked, R.string.test_instagram, "clips_viewer_view_pager", "clips_viewer_root",
    ),
    FACEBOOK(
        "com.facebook.katana", "block_facebook", R.string.facebook_switch_label,
        R.string.facebook_blocked, R.string.test_facebook,
    ),
    TIKTOK(
        "com.zhiliaoapp.musically", "block_tiktok", R.string.tiktok_switch_label,
        R.string.tiktok_blocked, R.string.test_tiktok, alternatePackage = "com.ss.android.ugc.trill",
    );

    // Match dedicated viewers, not navigation tabs or inline videos in the regular feed.
    val viewerIds = playerIds.map { "$packageName:id/$it" }
    val packageNames = listOfNotNull(packageName, alternatePackage)

    fun isEnabled(context: Context): Boolean = context.shortStopPreferences.getBoolean(preferenceKey, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.shortStopPreferences.edit().putBoolean(preferenceKey, enabled).apply()
    }

    fun schedule(context: Context): WeeklySchedule = context.shortStopPreferences.let {
        WeeklySchedule(
            enabled = it.getBoolean("${preferenceKey}_scheduled", false),
            days = it.getInt("${preferenceKey}_days", 0b11111),
            startMinute = it.getInt("${preferenceKey}_start", 9 * 60),
            endMinute = it.getInt("${preferenceKey}_end", 17 * 60),
        )
    }

    fun setSchedule(context: Context, schedule: WeeklySchedule) {
        context.shortStopPreferences.edit()
            .putBoolean("${preferenceKey}_scheduled", schedule.enabled)
            .putInt("${preferenceKey}_days", schedule.days)
            .putInt("${preferenceKey}_start", schedule.startMinute)
            .putInt("${preferenceKey}_end", schedule.endMinute)
            .apply()
    }

    fun isScheduledNow(context: Context, now: LocalDateTime): Boolean =
        isEnabled(context) && schedule(context).includes(now.dayOfWeek, now.hour * 60 + now.minute)
}

internal var Context.closeAfterBlocking: Boolean
    get() = shortStopPreferences.getBoolean("close_after_blocking", false)
    set(value) = shortStopPreferences.edit().putBoolean("close_after_blocking", value).apply()
