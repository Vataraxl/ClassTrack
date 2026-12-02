package com.classtrack.app.ui.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import com.classtrack.app.data.model.UiStyle
import com.classtrack.app.ui.main.UiStyleTransitionEvent

/**
 * 零延迟跟手质感切换容器：
 * 配合统一容器架构原位渐变材质（不销毁重建子树），叠加极轻柔的呼吸压缩回弹与触觉反馈。
 */
@Composable
fun UiStyleOpticalTransitionContainer(
    targetUiStyle: UiStyle,
    event: UiStyleTransitionEvent?,
    onTransitionFinished: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (displayedUiStyle: UiStyle) -> Unit
) {
    val view = LocalView.current
    var displayedStyle by remember { mutableStateOf(targetUiStyle) }

    LaunchedEffect(targetUiStyle) {
        displayedStyle = targetUiStyle
    }

    val contentScale = remember { Animatable(1f) }

    LaunchedEffect(event?.timestamp) {
        val currentEvent = event ?: return@LaunchedEffect
        displayedStyle = currentEvent.toStyle

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }

        // 柔顺微压后弹簧回位，取代生硬 snapTo 跳帧感
        contentScale.animateTo(
            targetValue = 0.992f,
            animationSpec = tween(durationMillis = 70, easing = FastOutSlowInEasing)
        )
        contentScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.82f,
                stiffness = 520f
            )
        )
        onTransitionFinished()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = contentScale.value
                    scaleY = contentScale.value
                }
        ) {
            content(displayedStyle)
        }
    }
}
