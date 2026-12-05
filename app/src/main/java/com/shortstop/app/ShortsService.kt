package com.shortstop.app

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import java.time.LocalDateTime

private const val RETRY_DELAY_MS = 1_000L
private const val DISMISS_CHECK_INTERVAL_MS = 100L
private const val DISMISS_TIMEOUT_MS = 900L

class ShortsService : AccessibilityService() {
    private val nextAttemptAt = mutableMapOf<BlockTarget, Long>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val eventPackage = event.packageName?.toString() ?: return
        val target = BlockTarget.entries.firstOrNull { eventPackage in it.packageNames } ?: return
        val test = BlockerTest.activeAttempt()?.takeIf { it.target == target && it.packageName == eventPackage }
        if (test == null && !shouldBlock(target)) return
        val now = SystemClock.uptimeMillis()
        if (now < (nextAttemptAt[target] ?: 0L)) return

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != eventPackage) return
        val wholeApp = target == BlockTarget.TIKTOK
        if (!wholeApp && !root.hasViewer(target)) return

        nextAttemptAt[target] = now + RETRY_DELAY_MS
        if (!performGlobalAction(if (wholeApp) GLOBAL_ACTION_HOME else GLOBAL_ACTION_BACK)) return
        if (test != null) {
            confirmDismissal(target, eventPackage, test)
            return
        }
        LocalStatus.recordBlock(this)
        Toast.makeText(this, target.message, Toast.LENGTH_SHORT).show()
        if (!wholeApp && closeAfterBlocking) confirmDismissal(target, eventPackage)
    }

    private fun shouldBlock(target: BlockTarget): Boolean =
        LocalStatus.remainingPauseMs(this) == 0L && target.isScheduledNow(this, LocalDateTime.now())

    private fun confirmDismissal(target: BlockTarget, eventPackage: String, test: BlockerTest.Attempt? = null) {
        handler.removeCallbacksAndMessages(null)
        val deadline = SystemClock.uptimeMillis() + DISMISS_TIMEOUT_MS
        val check = object : Runnable {
            override fun run() {
                if (test != null && BlockerTest.activeAttempt() !== test) return
                if (test == null && (!closeAfterBlocking || !shouldBlock(target))) return
                val root = rootInActiveWindow
                val activePackage = root?.packageName?.toString()
                if (root != null && activePackage != null) {
                    if (activePackage != eventPackage) {
                        // Back already left the app (or Home took us out of TikTok).
                        if (test != null) BlockerTest.pass(test)
                        return
                    }
                    if (target != BlockTarget.TIKTOK && !root.hasViewer(target)) {
                        if (test == null) performGlobalAction(GLOBAL_ACTION_HOME) else BlockerTest.pass(test)
                        return
                    }
                }
                if (SystemClock.uptimeMillis() < deadline) handler.postDelayed(this, DISMISS_CHECK_INTERVAL_MS)
            }
        }
        handler.postDelayed(check, DISMISS_CHECK_INTERVAL_MS)
    }

    private fun AccessibilityNodeInfo.hasViewer(target: BlockTarget): Boolean =
        if (target == BlockTarget.FACEBOOK) {
            FacebookReelsDetector.isViewerOpen(this)
        } else {
            target.viewerIds.any { id ->
                findAccessibilityNodeInfosByViewId(id).any { it.isVisibleToUser }
            }
        }

    override fun onInterrupt() {
        handler.removeCallbacksAndMessages(null)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
