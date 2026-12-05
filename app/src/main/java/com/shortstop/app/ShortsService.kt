package com.shortstop.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

internal enum class BlockTarget(
    val packageName: String,
    private val preferenceKey: String,
    val label: Int,
    val message: Int,
    vararg playerIds: String,
) {
    YOUTUBE(
        "com.google.android.youtube", "blocking", R.string.switch_label, R.string.blocked,
        "reel_watch_fragment_root", "reel_player_page_container", "reel_player_overlay",
    ),
    INSTAGRAM(
        "com.instagram.android", "block_instagram", R.string.instagram_switch_label,
        R.string.instagram_blocked, "clips_viewer_view_pager", "clips_viewer_root",
    ),
    FACEBOOK(
        "com.facebook.katana", "block_facebook", R.string.facebook_switch_label,
        R.string.facebook_blocked,
    );

    // Match dedicated viewers, not navigation tabs or inline videos in the regular feed.
    val viewerIds = playerIds.map { "$packageName:id/$it" }

    fun isEnabled(context: Context): Boolean = context.shortStopPreferences.getBoolean(preferenceKey, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.shortStopPreferences.edit().putBoolean(preferenceKey, enabled).apply()
    }
}

private val Context.shortStopPreferences
    get() = getSharedPreferences("shortstop", Context.MODE_PRIVATE)

internal var Context.closeAfterBlocking: Boolean
    get() = shortStopPreferences.getBoolean("close_after_blocking", false)
    set(value) = shortStopPreferences.edit().putBoolean("close_after_blocking", value).apply()

private const val RETRY_DELAY_MS = 1_000L
private const val DISMISS_CHECK_INTERVAL_MS = 100L
private const val DISMISS_TIMEOUT_MS = 900L

class ShortsService : AccessibilityService() {
    private val nextAttemptAt = mutableMapOf<BlockTarget, Long>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val eventPackage = event.packageName?.toString() ?: return
        val target = BlockTarget.entries.firstOrNull { it.packageName == eventPackage } ?: return
        if (!target.isEnabled(this) || LocalStatus.remainingPauseMs(this) > 0) return
        val now = SystemClock.uptimeMillis()
        if (now < (nextAttemptAt[target] ?: 0L)) return

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != target.packageName) return
        if (!root.hasViewer(target)) return

        nextAttemptAt[target] = now + RETRY_DELAY_MS
        if (performGlobalAction(GLOBAL_ACTION_BACK)) {
            LocalStatus.recordBlock(this)
            Toast.makeText(this, target.message, Toast.LENGTH_SHORT).show()
            if (closeAfterBlocking) goHomeAfterDismissal(target)
        }
    }

    private fun AccessibilityNodeInfo.hasViewer(target: BlockTarget): Boolean =
        if (target == BlockTarget.FACEBOOK) {
            FacebookReelsDetector.isViewerOpen(this)
        } else {
            target.viewerIds.any { id ->
                findAccessibilityNodeInfosByViewId(id).any { it.isVisibleToUser }
            }
        }

    private fun goHomeAfterDismissal(target: BlockTarget) {
        handler.removeCallbacksAndMessages(null)
        val deadline = SystemClock.uptimeMillis() + DISMISS_TIMEOUT_MS
        val check = object : Runnable {
            override fun run() {
                if (!closeAfterBlocking || !target.isEnabled(this@ShortsService) ||
                    LocalStatus.remainingPauseMs(this@ShortsService) > 0
                ) return
                val root = rootInActiveWindow
                if (root != null) {
                    // Don't send Home if Back already left the app or the user switched apps.
                    if (root.packageName?.toString() != target.packageName) return
                    // Don't background a viewer that hasn't been dismissed; it would resume later.
                    if (!root.hasViewer(target)) {
                        performGlobalAction(GLOBAL_ACTION_HOME)
                        return
                    }
                }
                if (SystemClock.uptimeMillis() < deadline) {
                    handler.postDelayed(this, DISMISS_CHECK_INTERVAL_MS)
                }
            }
        }
        handler.postDelayed(check, DISMISS_CHECK_INTERVAL_MS)
    }

    override fun onInterrupt() {
        handler.removeCallbacksAndMessages(null)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
