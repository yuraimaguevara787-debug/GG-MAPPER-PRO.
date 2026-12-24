package com.ggmapper.pro

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.util.DisplayMetrics
import android.view.KeyEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import kotlin.math.sqrt

/** Experimental keyboard-to-touch bridge. Requires explicit user activation in Android settings. */
class GgTouchAccessibilityService : AccessibilityService() {
    private val pressedDirections = mutableSetOf<Int>()
    private val joystickX = 0.18f
    private val joystickY = 0.78f
    private val joystickRadius = 0.32f

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() {
        pressedDirections.clear()
        moveJoystick(0f, 0f, 140L)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (isDirectionKey(event.keyCode)) {
            when (event.action) {
                KeyEvent.ACTION_DOWN -> if (pressedDirections.add(event.keyCode)) updateJoystickFromPressedKeys()
                KeyEvent.ACTION_UP -> if (pressedDirections.remove(event.keyCode)) updateJoystickFromPressedKeys()
            }
            return true
        }
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount != 0) return false
        val control = FreeFireControls.all.firstOrNull { it.keyCode == event.keyCode } ?: return false
        val prefs = getSharedPreferences("gg_mapper_profiles", MODE_PRIVATE)
        val x = prefs.getFloat("${control.name}_x", control.x)
        val y = prefs.getFloat("${control.name}_y", control.y)
        dispatchTap(x, y)
        return true
    }

    private fun isDirectionKey(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_D -> true
        else -> false
    }

    private fun updateJoystickFromPressedKeys() {
        var dx = 0f
        var dy = 0f
        if (KeyEvent.KEYCODE_A in pressedDirections) dx -= 1f
        if (KeyEvent.KEYCODE_D in pressedDirections) dx += 1f
        if (KeyEvent.KEYCODE_W in pressedDirections) dy -= 1f
        if (KeyEvent.KEYCODE_S in pressedDirections) dy += 1f
        if (dx == 0f && dy == 0f) {
            moveJoystick(0f, 0f, 140L)
            return
        }
        val length = sqrt(dx * dx + dy * dy)
        dx = dx / length * joystickRadius
        dy = dy / length * joystickRadius
        moveJoystick(dx, dy)
    }

    private fun moveJoystick(dx: Float, dy: Float, duration: Long = 60_000L) {
        val metrics = screenMetrics()
        val centerX = metrics.widthPixels * joystickX
        val centerY = metrics.heightPixels * joystickY
        val endX = centerX + metrics.widthPixels * dx
        val endY = centerY + metrics.heightPixels * dy
        val path = Path().apply { moveTo(centerX, centerY); lineTo(endX, endY) }
        val stroke = GestureDescription.StrokeDescription(path, 0, duration.coerceAtMost(60_000L))
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    private fun dispatchTap(xRatio: Float, yRatio: Float) {
        val metrics = screenMetrics()
        val x = metrics.widthPixels * xRatio
        val y = metrics.heightPixels * yRatio
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 75))
            .build()
        dispatchGesture(gesture, null, null)
    }

    @Suppress("DEPRECATION")
    private fun screenMetrics(): DisplayMetrics {
        val metrics = DisplayMetrics()
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        wm.defaultDisplay.getRealMetrics(metrics)
        return metrics
    }
}
