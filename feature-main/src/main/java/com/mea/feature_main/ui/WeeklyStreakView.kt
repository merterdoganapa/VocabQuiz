package com.mea.feature_main.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import com.mea.feature_main.R
import com.mea.feature_main.data.model.UpdateUserActivityResponse

class WeeklyStreakView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val days = listOf(
        context.getString(com.mea.core_data.R.string.sun),
        context.getString(com.mea.core_data.R.string.mon),
        context.getString(com.mea.core_data.R.string.tue),
        context.getString(com.mea.core_data.R.string.wed),
        context.getString(com.mea.core_data.R.string.thu),
        context.getString(com.mea.core_data.R.string.fri),
        context.getString(com.mea.core_data.R.string.sat)
    )
    var checked: BooleanArray = BooleanArray(7) { false }
        set(value) {
            field = value
            invalidate()
        }

    private val circleRadius = 32f
    private val circleSpacing = 36f
    private val checkedLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD54F")
        strokeWidth = 8f
        style = Paint.Style.STROKE
    }
    private val uncheckedLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#55C3C3C3")
        strokeWidth = 8f
        style = Paint.Style.STROKE
    }
    private val checkedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFC107")
        style = Paint.Style.FILL
    }
    private val uncheckedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFC107")
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8C7B5A")
        textSize = 32f
        textAlign = Paint.Align.CENTER
    }
    private val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 6f
        style = Paint.Style.STROKE
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
//        val width = (paddingLeft + paddingRight + (circleRadius * 2 * days.size) + (circleSpacing * (days.size - 1))).toInt()
        val height = (paddingTop + paddingBottom + 100 + circleRadius * 2 + 32).toInt()
        setMeasuredDimension(widthMeasureSpec, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val totalWidth = width - paddingLeft - paddingRight
        val startX = paddingLeft + circleRadius
        val centerY = paddingTop + 80f + circleRadius
        val step = (totalWidth - 2 * circleRadius) / (days.size - 1)

        for (i in 0 until days.size - 1) {
            val cx = startX + i * step
            canvas.drawLine(
                cx,
                centerY,
                cx + step,
                centerY,
                if (checked[i] && checked[i + 1]) checkedLinePaint else uncheckedLinePaint
            )
        }

        for (i in days.indices) {
            val cx = startX + i * step
            val cy = centerY
            // Daire
            if (checked[i]) {
                canvas.drawCircle(cx, cy, circleRadius, checkedPaint)
            } else {
                canvas.drawCircle(cx, cy, circleRadius, uncheckedPaint)
                canvas.drawCircle(cx, cy, circleRadius, strokePaint)
            }
            // Gün ismi
            val textBounds = Rect()
            textPaint.getTextBounds(days[i], 0, days[i].length, textBounds)
            canvas.drawText(days[i], cx, cy - circleRadius - 16, textPaint)
            // Tik işareti
            if (checked[i]) {
                val tickSize = circleRadius * 0.8f
                canvas.drawLine(cx - tickSize / 2, cy, cx, cy + tickSize / 2, checkPaint)
                canvas.drawLine(
                    cx,
                    cy + tickSize / 2,
                    cx + tickSize / 2,
                    cy - tickSize / 3,
                    checkPaint
                )
            }
        }
    }

    fun setUserActivity(updateUserActivity: UpdateUserActivityResponse) {
        checked = updateUserActivity.weekActivity.toBooleanArray()

        // Redraw the view
        invalidate()
    }

} 