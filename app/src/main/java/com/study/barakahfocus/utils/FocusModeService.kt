package com.study.barakahfocus.utils

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class FocusModeService : AccessibilityService() {
    companion object {
        var isActive = false
        val blockedPackages = mutableSetOf<String>()
    }
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        if (!isActive || e?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = e.packageName?.toString() ?: return
        if (pkg in blockedPackages && pkg != packageName) performGlobalAction(GLOBAL_ACTION_HOME)
    }
    override fun onInterrupt() {}
}
