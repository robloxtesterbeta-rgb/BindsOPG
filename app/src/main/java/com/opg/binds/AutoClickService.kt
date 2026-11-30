package com.opg.binds

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Path
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoClickService : AccessibilityService() {

    companion object {
        var instance: AutoClickService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun executeBind(
        text: String,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        delayMs: Long,
        extraX: Float = 0f,
        extraY: Float = 0f
    ) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("bind", text))

        // 1. Тап по полю ввода чата (Точка 1)
        performClick(x1, y1)

        Handler(Looper.getMainLooper()).postDelayed({
            // 2. Вставка текста
            val focusedNode = rootInActiveWindow?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
            if (focusedNode != null) {
                val args = Bundle()
                args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
                focusedNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
            }

            // 3. Тап по кнопке отправки (Точка 2)
            Handler(Looper.getMainLooper()).postDelayed({
                performClick(x2, y2)

                // 4. Если это бинд оружия — жмём Точку 3 (Кобура) или Точку 4 (Спина)
                if (extraX > 0f || extraY > 0f) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        performClick(extraX, extraY)
                    }, delayMs + 40L)
                }
            }, delayMs)
        }, delayMs)
    }

    private fun performClick(x: Float, y: Float) {
        if (x <= 0f && y <= 0f) return
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 25))
            .build()
        dispatchGesture(gesture, null, null)
    }
}
