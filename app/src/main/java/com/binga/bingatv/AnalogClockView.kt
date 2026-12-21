package com.binga.bingatv

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class AnalogClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#E60F172A")
    }

    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.parseColor("#35FFFFFF")
        strokeWidth = dp(2f)
    }

    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0FFFFFF")
        textSize = dp(13f)
        typeface = try {
            Typeface.create("google-sans", Typeface.BOLD)
        } catch (_: Exception) {
            Typeface.create("sans-serif-medium", Typeface.BOLD)
        }
        textAlign = Paint.Align.CENTER
    }

    private val hourHandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.WHITE
        strokeWidth = dp(5f)
        strokeCap = Paint.Cap.ROUND
    }

    private val minuteHandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.parseColor("#D0E2FE")
        strokeWidth = dp(3.5f)
        strokeCap = Paint.Cap.ROUND
    }

    private val secondHandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.parseColor("#00E5FF")
        strokeWidth = dp(2f)
        strokeCap = Paint.Cap.ROUND
    }

    private val pivotOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val pivotInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#00E5FF")
    }

    private val clockHandler = Handler(Looper.getMainLooper())
    private val clockTicker = object : Runnable {
        override fun run() {
            invalidate()
            clockHandler.postDelayed(this, 1000)
        }
    }

    private fun dp(value: Float): Float {
        return value * resources.displayMetrics.density
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        clockHandler.post(clockTicker)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        clockHandler.removeCallbacks(clockTicker)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = min(centerX, centerY) - dp(4f)

        if (radius <= 0) return

        // 1. Draw dark glass background & rim
        canvas.drawCircle(centerX, centerY, radius, facePaint)
        canvas.drawCircle(centerX, centerY, radius, rimPaint)

        // 2. Draw hour ticks & numbers
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val isMajor = i % 3 == 0

            val innerR = if (isMajor) radius - dp(14f) else radius - dp(8f)
            val outerR = radius - dp(4f)

            tickPaint.color = if (isMajor) Color.WHITE else Color.parseColor("#70FFFFFF")
            tickPaint.strokeWidth = if (isMajor) dp(2.5f) else dp(1.5f)

            val startX = (centerX + innerR * cos(angle)).toFloat()
            val startY = (centerY + innerR * sin(angle)).toFloat()
            val endX = (centerX + outerR * cos(angle)).toFloat()
            val endY = (centerY + outerR * sin(angle)).toFloat()

            canvas.drawLine(startX, startY, endX, endY, tickPaint)

            // Draw numbers for 12, 3, 6, 9
            if (isMajor) {
                val numStr = when (i) {
                    0 -> "12"
                    3 -> "3"
                    6 -> "6"
                    9 -> "9"
                    else -> ""
                }
                val textR = radius - dp(24f)
                val textX = (centerX + textR * cos(angle)).toFloat()
                val textY = (centerY + textR * sin(angle)).toFloat() - ((numberPaint.descent() + numberPaint.ascent()) / 2)
                canvas.drawText(numStr, textX, textY, numberPaint)
            }
        }

        // 3. Time calculation
        val calendar = Calendar.getInstance()
        val hours = calendar.get(Calendar.HOUR)
        val minutes = calendar.get(Calendar.MINUTE)
        val seconds = calendar.get(Calendar.SECOND)

        val hourAngle = Math.toRadians(((hours % 12 + minutes / 60f) * 30 - 90).toDouble())
        val minuteAngle = Math.toRadians(((minutes + seconds / 60f) * 6 - 90).toDouble())
        val secondAngle = Math.toRadians((seconds * 6 - 90).toDouble())

        // 4. Draw Hour Hand
        val hourR = radius * 0.48f
        val hourX = (centerX + hourR * cos(hourAngle)).toFloat()
        val hourY = (centerY + hourR * sin(hourAngle)).toFloat()
        canvas.drawLine(centerX, centerY, hourX, hourY, hourHandPaint)

        // 5. Draw Minute Hand
        val minuteR = radius * 0.70f
        val minuteX = (centerX + minuteR * cos(minuteAngle)).toFloat()
        val minuteY = (centerY + minuteR * sin(minuteAngle)).toFloat()
        canvas.drawLine(centerX, centerY, minuteX, minuteY, minuteHandPaint)

        // 6. Draw Second Hand
        val secondR = radius * 0.82f
        val secondX = (centerX + secondR * cos(secondAngle)).toFloat()
        val secondY = (centerY + secondR * sin(secondAngle)).toFloat()
        canvas.drawLine(centerX, centerY, secondX, secondY, secondHandPaint)

        // 7. Draw Pivot Center Pin
        canvas.drawCircle(centerX, centerY, dp(5f), pivotOuterPaint)
        canvas.drawCircle(centerX, centerY, dp(2.5f), pivotInnerPaint)
    }
}
