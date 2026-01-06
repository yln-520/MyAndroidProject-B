package com.fenghaohao.a202305100107.mytest.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.fenghaohao.a202305100107.mytest.MainActivity
import com.fenghaohao.a202305100107.mytest.R
import kotlinx.coroutines.*

/**
 * 专注服务 - 处理倒计时和白噪音播放
 * 支持后台运行和保活
 */
class FocusService : Service() {

    private val binder = FocusBinder()
    private var mediaPlayer: MediaPlayer? = null
    private var alertPlayer: MediaPlayer? = null  // 结束提醒声音播放器
    private var currentNoiseType: NoiseType = NoiseType.NONE
    private var isPlaying = false
    private var volume: Float = 0.5f

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var countdownJob: Job? = null

    // 倒计时相关
    private var totalTime: Long = 25 * 60 * 1000 // 默认25分钟
    private var remainingTime: Long = totalTime
    private var isRunning: Boolean = false
    private var onTimeUpdateListener: ((Long) -> Unit)? = null
    private var onTimeCompleteListener: (() -> Unit)? = null

    inner class FocusBinder : Binder() {
        fun getService(): FocusService = this@FocusService
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 返回START_STICKY确保服务被系统杀死后自动重启
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopNoise()
        stopAlertSound()
        countdownJob?.cancel()
        serviceScope.cancel()
    }

    /**
     * 设置总时间
     */
    fun setTotalTime(time: Long) {
        this.totalTime = time
        this.remainingTime = time
        updateNotification()
    }

    /**
     * 开始倒计时
     */
    fun startCountdown() {
        if (isRunning) return
        
        isRunning = true
        countdownJob?.cancel()
        countdownJob = serviceScope.launch {
            while (remainingTime > 0 && isRunning) {
                delay(1000)
                remainingTime -= 1000
                onTimeUpdateListener?.invoke(remainingTime)
                updateNotification()
            }
            
            if (remainingTime <= 0) {
                isRunning = false
                playAlertSound()  // 播放结束提醒声音
                onTimeCompleteListener?.invoke()
                updateNotification()
            }
        }
        updateNotification()
    }

    /**
     * 暂停倒计时
     */
    fun pauseCountdown() {
        isRunning = false
        countdownJob?.cancel()
        updateNotification()
    }

    /**
     * 重置倒计时
     */
    fun resetCountdown() {
        isRunning = false
        countdownJob?.cancel()
        remainingTime = totalTime
        onTimeUpdateListener?.invoke(remainingTime)
        updateNotification()
    }

    /**
     * 设置时间更新监听器
     */
    fun setOnTimeUpdateListener(listener: (Long) -> Unit) {
        this.onTimeUpdateListener = listener
    }

    /**
     * 设置时间完成监听器
     */
    fun setOnTimeCompleteListener(listener: () -> Unit) {
        this.onTimeCompleteListener = listener
    }

    fun getRemainingTime(): Long = remainingTime
    fun getIsRunning(): Boolean = isRunning

    /**
     * 播放白噪音
     */
    fun playNoise(type: NoiseType) {
        stopNoise()
        currentNoiseType = type
        
        if (type == NoiseType.NONE) {
            return
        }

        try {
            // 获取资源ID（如果资源不存在，返回0）
            val resourceId = when (type) {
                NoiseType.RAIN -> {
                    try {
                        val id = resources.getIdentifier("rain", "raw", packageName)
                        if (id != 0) id else 0
                    } catch (e: Exception) { 0 }
                }
                NoiseType.FOREST -> {
                    try {
                        val id = resources.getIdentifier("forest", "raw", packageName)
                        if (id != 0) id else 0
                    } catch (e: Exception) { 0 }
                }
                NoiseType.OCEAN -> {
                    try {
                        val id = resources.getIdentifier("ocean", "raw", packageName)
                        if (id != 0) id else 0
                    } catch (e: Exception) { 0 }
                }
                NoiseType.FIRE -> {
                    try {
                        val id = resources.getIdentifier("fire", "raw", packageName)
                        if (id != 0) id else 0
                    } catch (e: Exception) { 0 }
                }
                NoiseType.NONE -> return
            }

            // 如果资源不存在，直接返回
            if (resourceId == 0) {
                android.util.Log.w("FocusService", "音频资源不存在: ${type.name}")
                return
            }

            // 检查资源是否存在
            try {
                val inputStream = resources.openRawResource(resourceId)
                inputStream.close()
            } catch (e: Exception) {
                // 资源不存在，使用静默模式
                android.util.Log.w("FocusService", "无法打开音频资源: ${e.message}")
                return
            }

            // 创建MediaPlayer（明确指定使用Int类型的重载）
            val player = MediaPlayer.create(this@FocusService, resourceId)
            if (player != null) {
                player.isLooping = true
                player.setVolume(volume, volume) // MediaPlayer的setVolume方法
                player.start()
                player.setOnErrorListener { mp: MediaPlayer, what: Int, extra: Int ->
                    android.util.Log.e("FocusService", "MediaPlayer错误: what=$what, extra=$extra")
                    this@FocusService.isPlaying = false
                    false
                }
                mediaPlayer = player
                isPlaying = true
            } else {
                android.util.Log.w("FocusService", "MediaPlayer创建失败")
                isPlaying = false
                return
            }
        } catch (e: Exception) {
            android.util.Log.e("FocusService", "播放白噪音失败: ${e.message}", e)
            isPlaying = false
        }
    }

    /**
     * 停止白噪音
     */
    fun stopNoise() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        mediaPlayer = null
        isPlaying = false
        currentNoiseType = NoiseType.NONE
    }

    /**
     * 设置音量
     * 注意：方法名与MediaPlayer.setVolume()冲突，但参数不同，Kotlin可以区分
     */
    fun setNoiseVolume(volume: Float) {
        this.volume = volume.coerceIn(0f, 1f)
        mediaPlayer?.setVolume(this.volume, this.volume)
    }

    fun getVolume(): Float = volume
    fun getCurrentNoiseType(): NoiseType = currentNoiseType
    fun isNoisePlaying(): Boolean = isPlaying

    /**
     * 播放结束提醒声音
     */
    private fun playAlertSound() {
        try {
            // 尝试获取提醒声音资源ID
            val alertResourceId = resources.getIdentifier("alert_complete", "raw", packageName)
            if (alertResourceId == 0) {
                android.util.Log.w("FocusService", "提醒声音资源不存在")
                return
            }

            // 检查资源是否存在
            try {
                val inputStream = resources.openRawResource(alertResourceId)
                inputStream.close()
            } catch (e: Exception) {
                android.util.Log.w("FocusService", "无法打开提醒声音资源: ${e.message}")
                return
            }

            // 停止之前的提醒声音
            stopAlertSound()

            // 创建并播放提醒声音
            alertPlayer = MediaPlayer.create(this, alertResourceId)?.apply {
                setOnCompletionListener {
                    // 播放完成后释放资源
                    it.release()
                    alertPlayer = null
                }
                setOnErrorListener { mp, what, extra ->
                    android.util.Log.e("FocusService", "提醒声音播放错误: what=$what, extra=$extra")
                    mp.release()
                    alertPlayer = null
                    false
                }
                start()
            }
        } catch (e: Exception) {
            android.util.Log.e("FocusService", "播放提醒声音失败: ${e.message}", e)
        }
    }

    /**
     * 停止提醒声音
     */
    private fun stopAlertSound() {
        alertPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        alertPlayer = null
    }

    /**
     * 创建通知渠道
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_description)
                setSound(null, null)
                enableVibration(false)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * 创建通知
     */
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(formatTime(remainingTime))
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    /**
     * 更新通知
     */
    private fun updateNotification() {
        val notification = createNotification()
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = (millis / 1000).toInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    companion object {
        private const val CHANNEL_ID = "focus_service_channel"
        private const val NOTIFICATION_ID = 1
    }

    enum class NoiseType {
        NONE, RAIN, FOREST, OCEAN, FIRE
    }
}

