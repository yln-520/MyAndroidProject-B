package com.fenghaohao.fhh202305100107.mytest

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var videoView: VideoView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 初始化控件
        videoView = findViewById(R.id.videoView)
        val play: Button = findViewById(R.id.play)
        val pause: Button = findViewById(R.id.pause)
        val replay: Button = findViewById(R.id.replay)

        // 设置视频资源 + 隐藏默认控件栏
        val videoUri = Uri.parse("android.resource://${packageName}/${R.raw.video}")
        videoView.setVideoURI(videoUri)
        videoView.setMediaController(null) // 隐藏VideoView的默认黑色控件栏

        // 按钮点击事件
        play.setOnClickListener {
            if (!videoView.isPlaying) videoView.start()
        }
        pause.setOnClickListener {
            if (videoView.isPlaying) videoView.pause()
        }
        replay.setOnClickListener {
            videoView.seekTo(0)
            if (!videoView.isPlaying) videoView.start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        videoView.stopPlayback()
    }
    }
}