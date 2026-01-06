package com.fenghaohao.a202305100107.mytest.ui.view

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.BitmapShader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import com.fenghaohao.a202305100107.mytest.R
import com.fenghaohao.a202305100107.mytest.service.FocusService

/**
 * 自定义倒计时View - 圆形进度条显示 + 旋转唱片
 */
class CountdownView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var totalTime: Long = 0 // 总时间（毫秒）
    private var remainingTime: Long = 0 // 剩余时间（毫秒）
    private var isRunning: Boolean = false
    private var currentNoiseType: FocusService.NoiseType = FocusService.NoiseType.NONE

    // 旋转动画
    private var rotationAnimator: ObjectAnimator? = null
    private var rotationAngle: Float = 0f

    // 唱片图片
    private var recordBitmap: Bitmap? = null
    private var recordBitmapWidth: Int = 0
    private var recordBitmapHeight: Int = 0

    // 新增：绘制唱片的Paint（支持圆形裁剪）
    private val recordPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isAntiAlias = true
        style = Paint.Style.FILL
    }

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
        if (running && currentNoiseType != FocusService.NoiseType.NONE) {
            startRotation()
        } else {
            stopRotation()
        }
        invalidate()
    }

    /**
     * 设置当前白噪音类型，用于显示对应的唱片图片
     */
    fun setNoiseType(noiseType: FocusService.NoiseType) {
        this.currentNoiseType = noiseType
        loadRecordBitmap(noiseType)
        if (isRunning && noiseType != FocusService.NoiseType.NONE) {
            startRotation()
        } else {
            stopRotation()
        }
        invalidate()
    }

    /**
     * 根据白噪音类型加载对应的唱片图片
     */
    private fun loadRecordBitmap(noiseType: FocusService.NoiseType) {
        val resourceName = when (noiseType) {
            FocusService.NoiseType.RAIN -> "record_rain"
            FocusService.NoiseType.FOREST -> "record_forest"
            FocusService.NoiseType.OCEAN -> "record_ocean"
            FocusService.NoiseType.FIRE -> "record_fire"
            FocusService.NoiseType.NONE -> null
        }

        if (resourceName == null) {
            recordBitmap = null
            return
        }

        try {
            val resourceId = resources.getIdentifier(resourceName, "drawable", context.packageName)
            if (resourceId != 0) {
                recordBitmap = BitmapFactory.decodeResource(resources, resourceId)
                recordBitmap?.let {
                    recordBitmapWidth = it.width
                    recordBitmapHeight = it.height
                }
            } else {
                recordBitmap = null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            recordBitmap = null
        }
    }

    /**
     * 开始旋转动画
     */
    private fun startRotation() {
        if (rotationAnimator?.isRunning == true) return

        rotationAnimator = ObjectAnimator.ofFloat(this, "rotationAngle", rotationAngle, rotationAngle + 360f).apply {
            duration = 5000 // 5秒转一圈（更慢更优雅）
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator() // 匀速旋转
        }
        rotationAnimator?.start()
    }

    /**
     * 停止旋转动画
     */
    private fun stopRotation() {
        rotationAnimator?.cancel()
        rotationAnimator = null
    }

    /**
     * 设置旋转角度（用于动画）
     */
    fun setRotationAngle(angle: Float) {
        this.rotationAngle = angle
        invalidate()
    }

    fun getRotationAngle(): Float = rotationAngle

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 计算实际可用区域（排除下方文本空间）
        val availableHeight = height - 120f  // 减去文本区域
        val size = minOf(width.toFloat(), availableHeight)

        val centerX = width / 2f
        val centerY = size / 2f  // 圆圈在可用区域的正中心
        val radius = (size / 2f) - 30f

        rectF.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        // 绘制背景圆（在View正中心）
        canvas.drawCircle(centerX, centerY, radius, backgroundPaint)

        // 绘制进度
        if (totalTime > 0) {
            val progress = 1f - (remainingTime.toFloat() / totalTime.toFloat())
            val sweepAngle = progress * 360f
            canvas.drawArc(rectF, -90f, sweepAngle, false, progressPaint)
        }

        // 绘制旋转的图片（如果有）- 精准居中，支持两种显示模式：
        // 1. 圆形裁剪显示（注释掉下方方形绘制，启用这段）
        // 2. 方形原图显示（当前启用）
        recordBitmap?.let { bitmap ->
            // ========== 方案1：圆形裁剪显示（推荐） ==========
            // 如需显示圆形唱片，注释掉下方方形绘制代码，启用这段
            /*
            val recordRadius = radius * 0.4f  // 圆形唱片半径为进度圆的40%

            // 保存画布状态
            canvas.save()

            // 移动到进度圆正中心
            canvas.translate(centerX, centerY)

            // 旋转画布（旋转中心就是进度圆中心）
            canvas.rotate(rotationAngle)

            // 创建圆形Shader
            val shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            val matrix = Matrix()

            // 计算缩放比例，保持宽高比
            val scale = (recordRadius * 2) / minOf(bitmap.width, bitmap.height)
            matrix.setScale(scale, scale)

            // 居中偏移：让图片中心和画布原点（进度圆中心）重合
            val translateX = -(bitmap.width / 2f)
            val translateY = -(bitmap.height / 2f)
            matrix.postTranslate(translateX, translateY)

            shader.setLocalMatrix(matrix)
            recordPaint.shader = shader

            // 在画布原点绘制圆形唱片（精准居中）
            canvas.drawCircle(0f, 0f, recordRadius, recordPaint)

            // 恢复画布状态
            canvas.restore()

            // 重置shader避免复用问题
            recordPaint.shader = null
            */

            // ========== 方案2：方形原图显示（你当前的需求） ==========
            // 计算图片显示尺寸（适应进度圆的大小）
            val targetSize = radius * 0.8f  // 图片大小为进度圆的80%

            // 保存画布状态
            canvas.save()

            // 移动到进度圆正中心（关键修复：用centerX/centerY而不是View中心）
            canvas.translate(centerX, centerY)

            // 旋转画布（旋转中心精准对齐进度圆中心）
            canvas.rotate(rotationAngle)

            // 计算缩放比例，保持图片宽高比
            val scale = targetSize / maxOf(bitmap.width, bitmap.height)
            val scaledWidth = bitmap.width * scale
            val scaledHeight = bitmap.height * scale

            // 绘制图片（居中，保持宽高比，原点在进度圆中心）
            val dstRect = RectF(
                -scaledWidth / 2f,      // 左：原点左移半宽
                -scaledHeight / 2f,     // 上：原点上移半高
                scaledWidth / 2f,       // 右：原点右移半宽
                scaledHeight / 2f       // 下：原点下移半高
            )
            canvas.drawBitmap(bitmap, null, dstRect, null)

            // 恢复画布状态
            canvas.restore()
        }

        // 绘制时间文本（在圆圈下方）
        val timeText = formatTime(remainingTime)
        val textY = centerY + radius + 60f  // 圆圈下方60dp
        canvas.drawText(timeText, centerX, textY, textPaint)

        // 绘制状态文本（在时间文本下方）
        val statusText = if (isRunning) "进行中" else if (remainingTime == totalTime) "就绪" else "已暂停"
        val statusPaint = Paint(textPaint).apply {
            textSize = 24f
            color = ContextCompat.getColor(context, android.R.color.darker_gray)
        }
        canvas.drawText(statusText, centerX, textY + 40f, statusPaint)
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = (millis / 1000).toInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    // 修复测量逻辑：解决高度强制修改导致的布局错位问题
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        // 默认尺寸（dp转px，适配不同设备）
        val defaultSize = dp2px(200) // 进度圆默认200dp
        val extraHeight = dp2px(120) // 文本区120dp

        // 布局指定了确切尺寸则使用，否则用默认尺寸
        val finalWidth = if (widthMode == MeasureSpec.EXACTLY) widthSize else defaultSize
        val finalHeight = if (heightMode == MeasureSpec.EXACTLY) heightSize else (defaultSize + extraHeight)

        setMeasuredDimension(finalWidth, finalHeight)
    }

    // 辅助方法：dp转px（解决不同设备尺寸适配）
    private fun dp2px(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density + 0.5f).toInt()
    }
}