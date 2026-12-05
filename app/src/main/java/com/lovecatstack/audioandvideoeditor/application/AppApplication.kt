package com.lovecatstack.audioandvideoeditor.application

import TaskRepository
import android.app.Application
import com.lovecatstack.audioandvideoeditor.dao.AppDatabase
import com.lovecatstack.audioandvideoeditor.manager.AdManager

class AppApplication : Application() {

    // 全局单例 Repository（唯一实例）
    lateinit var taskRepository: TaskRepository

    // 🌟 全局单例 AdManager（唯一实例）
    lateinit var adManager: AdManager
        private set

    override fun onCreate() {
        super.onCreate()
        // 1. 初始化全局实例（第一行执行）
        INSTANCE = this
        // 1. 初始化 Room 数据库
        val database = AppDatabase.getDatabase(this)
        val tasksDao = database.taskDao()

        // 2. 创建全局 Repository（初始 Binder = null）
        taskRepository = TaskRepository(
            tasksDao = tasksDao,
            tasksBinder = null
        )

// 🌟 3. 初始化全局 AdManager (传入 ApplicationContext 彻底杜绝内存泄漏)
        adManager = AdManager(this)
    }

    companion object {
        // 全局安全获取 Application 实例
        lateinit var INSTANCE: AppApplication
            private set
    }
}