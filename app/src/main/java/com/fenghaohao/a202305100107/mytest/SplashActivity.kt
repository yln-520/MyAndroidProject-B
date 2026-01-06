package com.fenghaohao.a202305100107.mytest

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.android.material.button.MaterialButton

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 隐藏状态栏，实现全屏效果
        hideSystemUI()
        
        setContentView(R.layout.activity_splash)

        // 启动动画
        startAnimations()

        // 设置启动按钮点击事件
        val btnStart = findViewById<MaterialButton>(R.id.btnStart)
        btnStart.setOnClickListener {
            navigateToMain()
        }
    }

    /**
     * 启动动画效果
     */
    private fun startAnimations() {
        val logo = findViewById<ImageView>(R.id.ivLogo)
        val appName = findViewById<TextView>(R.id.tvAppName)
        val studentId = findViewById<TextView>(R.id.tvStudentId)
        val studentName = findViewById<TextView>(R.id.tvStudentName)
        val btnStart = findViewById<MaterialButton>(R.id.btnStart)

        // Logo淡入动画
        logo.alpha = 0f
        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(800)
            .start()

        // 应用名称淡入动画
        appName.alpha = 0f
        appName.animate()
            .alpha(1f)
            .setStartDelay(300)
            .setDuration(600)
            .start()

        // 学号淡入动画
        studentId.alpha = 0f
        studentId.animate()
            .alpha(1f)
            .setStartDelay(500)
            .setDuration(600)
            .start()

        // 姓名淡入动画
        studentName.alpha = 0f
        studentName.animate()
            .alpha(1f)
            .setStartDelay(700)
            .setDuration(600)
            .start()

        // 启动按钮淡入动画
        btnStart.alpha = 0f
        btnStart.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(1000)
            .setDuration(600)
            .start()
    }

    /**
     * 跳转到主界面
     */
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    /**
     * 隐藏系统UI（状态栏和导航栏）
     */
    private fun hideSystemUI() {
        val windowInsetsController = ViewCompat.getWindowInsetsController(window.decorView)
        windowInsetsController?.let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
}

