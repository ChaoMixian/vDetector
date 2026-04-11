package com.chaomixian.vdetector.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.chaomixian.vdetector.utils.AccessibilityClickInterceptor

/**
 * 在Compose中为根View设置无障碍API拦截
 * 只拦截明确的API调用（performAccessibilityAction）
 * 不拦截触摸事件（因为无法准确区分来源）
 */
@Composable
fun SetupAccessibilityInterception(
    onAccessibilityClickAttempt: () -> Unit,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val context = LocalContext.current

    DisposableEffect(view) {
        // 设置AccessibilityDelegate拦截API调用
        AccessibilityClickInterceptor.setupApiInterceptor(view, context, onAccessibilityClickAttempt)

        onDispose {
            // 清理
            androidx.core.view.ViewCompat.setAccessibilityDelegate(view, null)
        }
    }

    content()
}
