package com.fenghaohao.a202305100107.mytest

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.fenghaohao.a202305100107.mytest.databinding.ActivityMainBinding
import com.fenghaohao.a202305100107.mytest.service.FocusService
import com.fenghaohao.a202305100107.mytest.ui.view.CountdownView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var focusService: FocusService? = null
    private var isServiceBound = false

    private lateinit var countdownView: CountdownView
    private lateinit var btnStart: MaterialButton
    private lateinit var btnPause: MaterialButton
    private lateinit var btnReset: MaterialButton
    private lateinit var chipGroupNoise: ChipGroup
    private lateinit var seekBarVolume: SeekBar

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as FocusService.FocusBinder
            focusService = binder.getService()
            isServiceBound = true
            setupServiceListeners()
            updateUI()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            focusService = null
            isServiceBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        setupClickListeners()
        bindService()
    }

    private fun initViews() {
        countdownView = binding.countdownView
        btnStart = binding.btnStart
        btnPause = binding.btnPause
        btnReset = binding.btnReset
        chipGroupNoise = binding.chipGroupNoise
        seekBarVolume = binding.seekBarVolume

        // 设置默认时间（25分钟）
        countdownView.setTotalTime(25 * 60 * 1000L)
        
        // 设置音量条
        seekBarVolume.max = 100
        seekBarVolume.progress = 50
    }

    private fun setupClickListeners() {
        // 时间选择按钮
        binding.btnFocusTime.setOnClickListener {
            setTime(25 * 60 * 1000L, "专注时间")
        }
        binding.btnShortBreak.setOnClickListener {
            setTime(5 * 60 * 1000L, "短休息")
        }
        binding.btnLongBreak.setOnClickListener {
            setTime(15 * 60 * 1000L, "长休息")
        }

        // 控制按钮
        btnStart.setOnClickListener {
            focusService?.startCountdown()
            updateUI()
        }

        btnPause.setOnClickListener {
            focusService?.pauseCountdown()
            updateUI()
        }

        btnReset.setOnClickListener {
            focusService?.resetCountdown()
            updateUI()
        }

        // 白噪音选择
        chipGroupNoise.setOnCheckedChangeListener { _, checkedId ->
            val noiseType = when (checkedId) {
                R.id.chipRain -> FocusService.NoiseType.RAIN
                R.id.chipForest -> FocusService.NoiseType.FOREST
                R.id.chipOcean -> FocusService.NoiseType.OCEAN
                R.id.chipFire -> FocusService.NoiseType.FIRE
                else -> FocusService.NoiseType.NONE
            }
            focusService?.playNoise(noiseType)
        }

        // 音量调节
        seekBarVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val volume = progress / 100f
                    focusService?.setNoiseVolume(volume)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setTime(time: Long, label: String) {
        if (focusService?.getIsRunning() == true) {
            Toast.makeText(this, "请先停止当前计时", Toast.LENGTH_SHORT).show()
            return
        }
        countdownView.setTotalTime(time)
        focusService?.setTotalTime(time)
        binding.tvCurrentMode.text = label
    }

    private fun bindService() {
        val intent = Intent(this, FocusService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private fun setupServiceListeners() {
        focusService?.setOnTimeUpdateListener { remainingTime ->
            lifecycleScope.launch {
                countdownView.setRemainingTime(remainingTime)
            }
        }

        focusService?.setOnTimeCompleteListener {
            lifecycleScope.launch {
                Toast.makeText(this@MainActivity, "时间到！", Toast.LENGTH_LONG).show()
                focusService?.stopNoise()
                chipGroupNoise.clearCheck()
                updateUI()
            }
        }
    }

    private fun updateUI() {
        if (!isServiceBound || focusService == null) return

        val isRunning = focusService!!.getIsRunning()
        val remainingTime = focusService!!.getRemainingTime()

        countdownView.setRemainingTime(remainingTime)
        countdownView.setRunning(isRunning)

        btnStart.isEnabled = !isRunning
        btnPause.isEnabled = isRunning
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isServiceBound) {
            unbindService(serviceConnection)
            isServiceBound = false
        }
    }
}
