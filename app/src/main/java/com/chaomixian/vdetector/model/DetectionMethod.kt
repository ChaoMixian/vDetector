package com.chaomixian.vdetector.model

import android.content.Context
import android.content.Intent

/**
 * 检测方式数据类
 * @param id 检测方式唯一标识
 * @param title 标题
 * @param description 描述
 * @param targetActivity 目标Activity的Class对象
 */
data class DetectionMethod(
    val id: String,
    val title: String,
    val description: String,
    val targetActivity: Class<*>
) {
    /**
     * 创建启动目标Activity的Intent
     */
    fun createIntent(context: Context): Intent {
        return Intent(context, targetActivity)
    }
}
