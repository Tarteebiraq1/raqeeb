package com.raqeeb.app.child

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.raqeeb.app.core.Store

/**
 * Fallback enforcement when the app is not device owner: during rest time,
 * any app that is not allowed (phone, keyboard, system bar) is covered again
 * by the rest screen. It reads no screen content.
 */
class BlockerService : AccessibilityService() {
    override fun onServiceConnected() {
        Store.init(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (!Store.childLocked()) return
        if (LockCtl.allowedDuringRest(this, pkg)) return
        Store.sosUntil = 0
        runCatching {
            startActivity(
                Intent(this, RestActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            )
        }
    }

    override fun onInterrupt() {}
}
