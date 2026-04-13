package com.signbridge.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

/**
 * Custom view that draws animated corner tracking brackets
 * over the camera preview — matching the SignBridge design.
 */
class TrackingOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A56DB")
        strokeWidth = 5f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val dimPaint = Paint().apply {
        color = Color.parseColor("#33000000")
        style = Paint.Style.FILL
    }

    // Box that frames the center of the view
    private var boxLeft = 0f
    private var boxTop = 0f
    private var boxRight = 0f
    private var boxBottom = 0f

    // Corner arm length as fraction of box size
    private val cornerFraction = 0.12f
    private val boxFraction = 0.7f  // box occupies 70% of width

    // Pulse animation
    private var pulseAlpha = 255
    private var pulseIncreasing = false
    private val pulseRunnable = object : Runnable {
        override fun run() {
            if (pulseIncreasing) {
                pulseAlpha = (pulseAlpha + 8).coerceAtMost(255)
                if (pulseAlpha >= 255) pulseIncreasing = false
            } else {
                pulseAlpha = (pulseAlpha - 8).coerceAtLeast(130)
                if (pulseAlpha <= 130) pulseIncreasing = true
            }
            cornerPaint.alpha = pulseAlpha
            invalidate()
            postDelayed(this, 30)
        }
    }

    init {
        post(pulseRunnable)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val boxW = w * boxFraction
        val boxH = boxW * 1.1f  // slightly taller than wide
        boxLeft = (w - boxW) / 2f
        boxTop = (h - boxH) / 2f
        boxRight = boxLeft + boxW
        boxBottom = boxTop + boxH
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Dim the area outside the tracking box
        // Top
        canvas.drawRect(0f, 0f, width.toFloat(), boxTop, dimPaint)
        // Bottom
        canvas.drawRect(0f, boxBottom, width.toFloat(), height.toFloat(), dimPaint)
        // Left
        canvas.drawRect(0f, boxTop, boxLeft, boxBottom, dimPaint)
        // Right
        canvas.drawRect(boxRight, boxTop, width.toFloat(), boxBottom, dimPaint)

        val armLen = (boxRight - boxLeft) * cornerFraction

        // Top-Left corner
        canvas.drawLine(boxLeft, boxTop + armLen, boxLeft, boxTop, cornerPaint)
        canvas.drawLine(boxLeft, boxTop, boxLeft + armLen, boxTop, cornerPaint)

        // Top-Right corner
        canvas.drawLine(boxRight - armLen, boxTop, boxRight, boxTop, cornerPaint)
        canvas.drawLine(boxRight, boxTop, boxRight, boxTop + armLen, cornerPaint)

        // Bottom-Left corner
        canvas.drawLine(boxLeft, boxBottom - armLen, boxLeft, boxBottom, cornerPaint)
        canvas.drawLine(boxLeft, boxBottom, boxLeft + armLen, boxBottom, cornerPaint)

        // Bottom-Right corner
        canvas.drawLine(boxRight - armLen, boxBottom, boxRight, boxBottom, cornerPaint)
        canvas.drawLine(boxRight, boxBottom, boxRight, boxBottom - armLen, cornerPaint)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(pulseRunnable)
    }
}