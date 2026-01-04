package com.fenghaohao.a202305100107.mytest.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.fenghaohao.a202305100107.mytest.R

/**
 * 自定义倒计时View - 圆形进度条显示
 */
class CountdownView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var totalTime: Long = 0 // 总时间（毫秒）
    private var remainingTime: Long = 0 // 剩余时间（毫秒）
    private var isRunning: Boolean = false

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, android.R.color.darker_gray)
        style = Paint.Style.STROKE
        strokeWidth = 20f
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.focus_primary)
        style = Paint.Style.STROKE
        strokeWidth = 20f
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, android.R.color.black)
        textSize = 60f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val rectF = RectF()

    fun setTotalTime(time: Long) {
        this.totalTime = time
        this.remainingTime = time
        invalidate()
    }

    fun setRemainingTime(time: Long) {
        this.remainingTime = time
        invalidate()
    }

    fun setRunning(running: Boolean) {
        this.isRunning = running
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = (minOf(width, height) / 2f) - 30f

        rectF.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        // 绘制背景圆
        canvas.drawCircle(centerX, centerY, radius, backgroundPaint)

        // 绘制进度
        if (totalTime > 0) {
            val progress = 1f - (remainingTime.toFloat() / totalTime.toFloat())
            val sweepAngle = progress * 360f
            canvas.drawArc(rectF, -90f, sweepAngle, false, progressPaint)
        }

        // 绘制时间文本
        val timeText = formatTime(remainingTime)
        val textY = centerY + (textPaint.descent() + textPaint.ascent()) / 2
        canvas.drawText(timeText, centerX, textY, textPaint)

        // 绘制状态文本
        val statusText = if (isRunning) "进行中" else if (remainingTime == totalTime) "就绪" else "已暂停"
        val statusPaint = Paint(textPaint).apply {
            textSize = 24f
            color = ContextCompat.getColor(context, android.R.color.darker_gray)
        }
        canvas.drawText(statusText, centerX, textY + 50f, statusPaint)
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = (millis / 1000).toInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = minOf(
            MeasureSpec.getSize(widthMeasureSpec),
            MeasureSpec.getSize(heightMeasureSpec)
        )
        setMeasuredDimension(size, size)
    }
}

