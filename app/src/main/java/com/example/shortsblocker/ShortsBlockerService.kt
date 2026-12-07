package com.example.shortsblocker

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.view.accessibility.AccessibilityEvent

class ShortsBlockerService : AccessibilityService() {

    private var lastBlockTime: Long = 0
    private val blockCooldownMs = 700L

    private val shortsViewIds = listOf(
        "com.google.android.youtube:id/reel_recycler",
        "com.google.android.youtube:id/reel_watch_fragment_root",
        "com.google.android.youtube:id/reel_player_page_container",
        "com.google.android.youtube:id/shorts_player_container"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.packageName?.toString() != "com.google.android.youtube") return

        val prefs = getSharedPreferences("blocker_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("is_enabled", true)) return

        val currentTime = System.currentTimeMillis()
        if (currentTime - lastBlockTime < blockCooldownMs) return

        val rootNode = rootInActiveWindow ?: return

        for (viewId in shortsViewIds) {
            val nodes = rootNode.findAccessibilityNodeInfosByViewId(viewId)
            if (!nodes.isNullOrEmpty() && nodes.any { it.isVisibleToUser }) {
                lastBlockTime = currentTime
                performGlobalAction(GLOBAL_ACTION_BACK)
                return
            }
        }
    }

    override fun onInterrupt() {
    }
}
