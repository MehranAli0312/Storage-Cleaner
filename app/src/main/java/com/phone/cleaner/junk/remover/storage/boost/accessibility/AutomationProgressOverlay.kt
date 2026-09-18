package com.phone.cleaner.junk.remover.storage.boost.accessibility

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.phone.cleaner.junk.remover.storage.boost.R

internal class AutomationProgressOverlay(private val service: AccessibilityService) {

    private val windowManager: WindowManager? by lazy {
        service.getSystemService(WindowManager::class.java)
    }
    private var container: LinearLayout? = null
    private var messageView: TextView? = null

    fun render(state: CleanerAutomationState) {
        if (!state.isActive) {
            hide()
            return
        }
        val message = service.getString(
            when (state.task) {
                CleanerAutomationTask.AppCache -> R.string.cleaning_app_cache_progress
                CleanerAutomationTask.BrowserData -> R.string.cleaning_browser_data_progress
            },
            state.currentPosition,
            state.totalCount,
        )
        if (container == null) show()
        messageView?.text = message
    }

    fun hide() {
        val view = container ?: return
        runCatching { windowManager?.removeView(view) }
        container = null
        messageView = null
    }

    private fun show() {
        val manager = windowManager ?: return
        val message = TextView(service).apply {
            setTextColor(ContextCompat.getColor(service, R.color.white))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, MESSAGE_TEXT_SP)
        }
        val stop = TextView(service).apply {
            text = service.getString(R.string.stop)
            setTextColor(ContextCompat.getColor(service, R.color.white))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, STOP_TEXT_SP)
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBackground(ContextCompat.getColor(service, R.color.app_main))
            setPadding(dp(STOP_PADDING_H_DP), dp(STOP_PADDING_V_DP), dp(STOP_PADDING_H_DP), dp(STOP_PADDING_V_DP))
            setOnClickListener { CleanerAutomationSession.stopByUser() }
        }
        val layout = LinearLayout(service).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBackground(ContextCompat.getColor(service, R.color.background_dark))
            setPadding(dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP))
            addView(message, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(stop, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { marginStart = dp(CARD_PADDING_DP) })
            layoutDirection = View.LAYOUT_DIRECTION_LOCALE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM
            y = dp(BOTTOM_OFFSET_DP)
        }
        val wrapper = LinearLayout(service).apply {
            setPadding(dp(SIDE_MARGIN_DP), 0, dp(SIDE_MARGIN_DP), 0)
            addView(layout, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ))
        }
        if (runCatching { manager.addView(wrapper, params) }.isSuccess) {
            container = wrapper
            messageView = message
        }
    }

    private fun roundedBackground(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(CORNER_RADIUS_DP).toFloat()
    }

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        service.resources.displayMetrics,
    ).toInt()

    private companion object {
        const val MESSAGE_TEXT_SP = 14f
        const val STOP_TEXT_SP = 14f
        const val CARD_PADDING_DP = 14
        const val STOP_PADDING_H_DP = 18
        const val STOP_PADDING_V_DP = 8
        const val SIDE_MARGIN_DP = 16
        const val CORNER_RADIUS_DP = 16
        const val BOTTOM_OFFSET_DP = 96
    }
}
