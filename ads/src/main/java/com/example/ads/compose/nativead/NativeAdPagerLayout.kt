package com.example.ads.compose.nativead

import android.content.Context
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.ViewConfiguration
import android.widget.FrameLayout
import kotlin.math.abs
import kotlin.math.sign

internal class NativeAdPagerLayout(context: Context) : FrameLayout(context) {
    var onVerticalDrag: (Float) -> Unit = {}
    var onVerticalDragStopped: (Float) -> Unit = {}
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var velocityTracker: VelocityTracker? = null
    private var activePointerId = MotionEvent.INVALID_POINTER_ID
    private var startX = 0f
    private var startY = 0f
    private var previousY = 0f
    private var dragging = false

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            velocityTracker?.recycle()
            velocityTracker = VelocityTracker.obtain()
            activePointerId = event.getPointerId(0)
            startX = event.rawX
            startY = event.rawY
            previousY = event.rawY
            dragging = false
        }
        val screenEvent = MotionEvent.obtain(event)
        screenEvent.offsetLocation(event.rawX - event.x, event.rawY - event.y)
        velocityTracker?.addMovement(screenEvent)
        screenEvent.recycle()
        val index = event.findPointerIndex(activePointerId)
        if (!dragging && event.actionMasked == MotionEvent.ACTION_MOVE && index >= 0) {
            val delta = event.screenY(index) - startY
            if (abs(delta) > touchSlop && abs(delta) > abs(event.getX(index) + event.rawX - event.x - startX)) {
                val cancellation = MotionEvent.obtain(event)
                cancellation.action = MotionEvent.ACTION_CANCEL
                super.dispatchTouchEvent(cancellation)
                cancellation.recycle()
                dragging = true
                previousY = startY + sign(delta) * touchSlop
            }
        }
        val handled = if (dragging) onTouchEvent(event) else super.dispatchTouchEvent(event)
        if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
            velocityTracker?.recycle()
            velocityTracker = null
            activePointerId = MotionEvent.INVALID_POINTER_ID
            dragging = false
        }
        return handled || event.actionMasked == MotionEvent.ACTION_DOWN
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!dragging) return super.onTouchEvent(event)
        val index = event.findPointerIndex(activePointerId)
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> if (index >= 0) {
                val y = event.screenY(index)
                onVerticalDrag(y - previousY)
                previousY = y
            }
            MotionEvent.ACTION_POINTER_UP -> if (event.getPointerId(event.actionIndex) == activePointerId) {
                val replacement = if (event.actionIndex == 0) 1 else 0
                activePointerId = event.getPointerId(replacement)
                previousY = event.screenY(replacement)
            }
            MotionEvent.ACTION_UP -> {
                velocityTracker?.computeCurrentVelocity(VELOCITY_UNITS)
                onVerticalDragStopped(velocityTracker?.getYVelocity(activePointerId) ?: 0f)
            }
            MotionEvent.ACTION_CANCEL -> onVerticalDragStopped(0f)
        }
        return true
    }

    override fun requestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
        if (!disallowIntercept) super.requestDisallowInterceptTouchEvent(false)
    }

    override fun onDetachedFromWindow() {
        velocityTracker?.recycle()
        velocityTracker = null
        super.onDetachedFromWindow()
    }

    private fun MotionEvent.screenY(index: Int): Float = getY(index) + rawY - y

    private companion object {
        const val VELOCITY_UNITS = 1_000
    }
}
