package com.example.myapplication

import android.app.Application
import com.example.myapplication.coverage.CoverageCollector

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 初始化覆盖率收集器
        CoverageCollector.init(this)
    }
}