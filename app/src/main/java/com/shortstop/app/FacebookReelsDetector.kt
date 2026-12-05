package com.shortstop.app

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/** Match the dedicated Reels viewer, not the Reels shortcut or inline feed videos. */
internal object FacebookReelsDetector {
    private val composerMarkers = setOf(
        "FbShortsComposerAttachmentComponentSpec_STICKER",
        "FbShortsComposerAttachmentComponentSpec_GIF",
    )

    fun isViewerOpen(root: AccessibilityNodeInfo): Boolean {
        val window = Rect().also(root::getBoundsInScreen)
        val bounds = Rect()
        val pending = ArrayDeque<Visit>()
        pending.add(Visit(root, Stage.NONE))
        var inspected = 0
        while (pending.isNotEmpty() && inspected++ < 600) {
            val (node, stage) = pending.removeFirst()
            var nextStage = stage
            if (node.isVisibleToUser) {
                val description = node.contentDescription?.toString()
                if (description in composerMarkers ||
                    (node.isSelected && description?.startsWith("Reels,", ignoreCase = true) == true)
                ) return true

                node.getBoundsInScreen(bounds)
                val nearFullScreen = !window.isEmpty &&
                    bounds.width() >= window.width() * 0.9 && bounds.height() >= window.height() * 0.75
                if (nearFullScreen) {
                    nextStage = when {
                        stage == Stage.ITEM && node.className == "android.view.SurfaceView" -> return true
                        stage == Stage.LIST && node.className == "android.widget.Button" && node.isLongClickable -> Stage.ITEM
                        stage == Stage.NONE && node.className == "androidx.recyclerview.widget.RecyclerView" && node.isScrollable -> Stage.LIST
                        else -> stage
                    }
                }
            }
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let { pending.add(Visit(it, nextStage)) }
            }
        }
        return false
    }

    private enum class Stage { NONE, LIST, ITEM }
    private data class Visit(val node: AccessibilityNodeInfo, val stage: Stage)
}
