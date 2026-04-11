package com.chaomixian.vdetector.utils

import android.content.Context
import android.view.View
import android.view.accessibility.AccessibilityManager
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * 无障碍操作拦截器
 * 拦截来自无障碍服务的API调用
 */
class AccessibilityClickInterceptor(
    private val context: Context,
    private val onAccessibilityClickAttempt: () -> Unit
) : AccessibilityDelegateCompat() {

    private val accessibilityManager: AccessibilityManager =
        context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager

    override fun performAccessibilityAction(
        host: View,
        action: Int,
        args: android.os.Bundle?
    ): Boolean {
        // 拦截常见的点击相关操作
        when (action) {
            AccessibilityNodeInfoCompat.ACTION_CLICK -> {
                // 检测到无障碍服务尝试点击
                onAccessibilityClickAttempt()
                // 返回 false 表示不执行此操作
                return false
            }
            AccessibilityNodeInfoCompat.ACTION_LONG_CLICK -> {
                onAccessibilityClickAttempt()
                return false
            }
            AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD -> {
                onAccessibilityClickAttempt()
                return false
            }
            AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD -> {
                onAccessibilityClickAttempt()
                return false
            }
        }

        // 其他操作正常执行
        return super.performAccessibilityAction(host, action, args)
    }

    companion object {
        /**
         * 为View设置AccessibilityDelegate拦截器（仅拦截API调用）
         */
        fun setupApiInterceptor(
            view: View,
            context: Context,
            onAccessibilityClickAttempt: () -> Unit
        ) {
            val interceptor = AccessibilityClickInterceptor(context, onAccessibilityClickAttempt)
            ViewCompat.setAccessibilityDelegate(view, interceptor)
        }

        /**
         * 检查无障碍服务是否启用
         * 用于在 Compose 中判断是否拦截触摸
         */
        fun isAccessibilityEnabled(context: Context): Boolean {
            val accessibilityManager =
                context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
            return accessibilityManager.isEnabled
        }
    }
}
