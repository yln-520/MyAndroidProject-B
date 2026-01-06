package com.fenghaohao.a202305100107.mytest

import android.app.Application

class FocusFlowApplication : Application() {
    
    companion object {
        lateinit var instance: FocusFlowApplication
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}






