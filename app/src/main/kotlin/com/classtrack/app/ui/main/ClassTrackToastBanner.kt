package com.classtrack.app.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.classtrack.app.data.model.AppBannerMessage
import com.classtrack.app.data.model.BannerMessageType
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.liquidGlassSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 根据消息内容自动推导语义提醒等级，无需逐处改动现有文案调用
 */
internal fun inferBannerMessageType(message: String): BannerMessageType {
    val text = message.trim()
    if (text.isEmpty()) return BannerMessageType.INFO

    val errorKeywords = listOf("失败", "异常", "错误", "无法", "受限", "无网络", "未找到")
    if (errorKeywords.any { text.contains(it) }) {
        return BannerMessageType.ERROR
    }

    val warningKeywords = listOf("请先", "请输入", "请选择", "必填", "为空", "尚未", "需开启", "未开启", "提醒", "格式不符")
    if (warningKeywords.any { text.contains(it) } && !text.contains("已开启") && !text.contains("已发送提醒")) {
        return BannerMessageType.WARNING
    }

    val successKeywords = listOf(
        "已切换", "已保存", "已删除", "已清空", "已更新", "已导入", "已导出",
        "已复制", "已刷新", "已应用", "已选择", "已开启", "已发送", "已是最新",
        "成功", "完成"
    )
    if (successKeywords.any { text.contains(it) }) {
        return BannerMessageType.SUCCESS
    }

    return BannerMessageType.INFO
}

/**
 * 底部导航栏上方居中浮出的定制悬浮胶囊提醒（替代生硬的原生 Snackbar）：
 * - 严格适配「经典纯净」与「液态玻璃」双材质及当前音乐人色板；
 * - 按 INFO / SUCCESS / WARNING / ERROR 渲染左侧语义矢量徽标；
 * - 新消息到达即刻刷新覆盖与倒计时，零阻塞排队，支持轻滑或点击收起。
 */
@Composable
fun ClassTrackFloatingToastHost(
    message: AppBannerMessage?,
    onDismiss: () -> Unit,
    bottomPadding: Dp = 78.dp,
    forceDarkModeOverride: Boolean? = null,
    modifier: Modifier = Modifier
) {
    // 缓存最近一次非空消息，避免 AnimatedVisibility 退场第 0 帧因 message == null 清空子树导致退出动画失效
    var retainedMessage by remember { mutableStateOf(message) }
    if (message != null) {
        retainedMessage = message
    }

    val animatedBottomPadding by animateDpAsState(
        targetValue = bottomPadding,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 520f),
        label = "ToastBottomPadding"
    )

    LaunchedEffect(message?.id) {
        if (message != null) {
            val durationMs = if (message.text.length > 18) 3200L else 2200L
            delay(durationMs)
            onDismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = animatedBottomPadding),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = message != null,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 560f),
                initialOffsetY = { it / 2 }
            ) + fadeIn(tween(150, easing = FastOutSlowInEasing)) + scaleIn(
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 560f),
                initialScale = 0.93f
            ),
            exit = slideOutVertically(
                animationSpec = tween(170, easing = FastOutSlowInEasing),
                targetOffsetY = { it / 2 }
            ) + fadeOut(tween(150, easing = FastOutSlowInEasing)) + scaleOut(
                animationSpec = tween(150),
                targetScale = 0.94f
            )
        ) {
            val active = retainedMessage
            if (active != null) {
                AnimatedContent(
                    targetState = active,
                    transitionSpec = {
                        (fadeIn(tween(130)) + scaleIn(initialScale = 0.96f, animationSpec = tween(130))) togetherWith
                            fadeOut(tween(90))
                    },
                    label = "FloatingBannerSwap"
                ) { activeMsg ->
                    FloatingToastCapsule(
                        message = activeMsg,
                        forceDarkModeOverride = forceDarkModeOverride,
                        onDismiss = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingToastCapsule(
    message: AppBannerMessage,
    forceDarkModeOverride: Boolean?,
    onDismiss: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val useDark = forceDarkModeOverride ?: visuals.isDark
    val useGlass = if (forceDarkModeOverride != null) false else visuals.isGlass
    val coroutineScope = rememberCoroutineScope()

    val targetAccent = when (message.type) {
        BannerMessageType.SUCCESS -> if (useDark) Color(0xFF34D399) else Color(0xFF10B981)
        BannerMessageType.WARNING -> if (useDark) Color(0xFFFBBF24) else Color(0xFFF59E0B)
        BannerMessageType.ERROR -> if (useDark) Color(0xFFFB7185) else Color(0xFFE11D48)
        BannerMessageType.INFO -> if (forceDarkModeOverride != null) {
            if (useDark) Color(0xFF5C98FF) else Color(0xFF3279F9)
        } else {
            MaterialTheme.colorScheme.primary
        }
    }
    val semanticAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(180),
        label = "ToastSemanticAccent"
    )

    val shape = RoundedCornerShape(999.dp)
    val dismissInteraction = remember { MutableInteractionSource() }
    val dragOffsetY = remember(message.id) { Animatable(0f) }

    val dragGestureModifier = Modifier
        .graphicsLayer {
            val offset = dragOffsetY.value
            translationY = offset
            alpha = (1f - (offset / 160f).coerceIn(0f, 0.55f))
        }
        .pointerInput(message.id) {
            detectVerticalDragGestures(
                onDragEnd = {
                    if (dragOffsetY.value > 32f) {
                        onDismiss()
                    } else {
                        coroutineScope.launch {
                            dragOffsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 560f)
                            )
                        }
                    }
                },
                onDragCancel = {
                    coroutineScope.launch {
                        dragOffsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 560f)
                        )
                    }
                },
                onVerticalDrag = { _, dragAmount ->
                    val next = (dragOffsetY.value + dragAmount).coerceIn(-12f, 140f)
                    coroutineScope.launch { dragOffsetY.snapTo(next) }
                }
            )
        }

    if (useGlass) {
        val glassBorder = BorderStroke(
            width = 1.dp,
            color = semanticAccent.copy(alpha = if (useDark) 0.52f else 0.38f)
        )
        // 增强玻璃态背板阻隔度与柔和阴影，避免底部亮色按钮文字透出产生重叠干扰
        val glassBackdropScrim = if (useDark) {
            Color(0xFF0E1422).copy(alpha = 0.90f)
        } else {
            Color(0xFFFFFFFF).copy(alpha = 0.92f)
        }
        Box(
            modifier = Modifier
                .widthIn(min = 128.dp, max = 332.dp)
                .then(dragGestureModifier)
                .shadow(elevation = if (useDark) 14.dp else 10.dp, shape = shape, clip = false)
                .clip(shape)
                .background(glassBackdropScrim)
                .liquidGlassSurface(
                    isDark = useDark,
                    accentColor = semanticAccent,
                    tintColor = if (useDark) Color(0xFF0E1525) else Color.White,
                    elevated = true
                )
                .border(glassBorder, shape)
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            CapsuleInnerRow(
                text = message.text,
                type = message.type,
                accentColor = semanticAccent,
                textColor = if (useDark) Color(0xFFF3F5FA) else Color(0xFF121317)
            )
        }
    } else {
        val containerColor by animateColorAsState(
            targetValue = if (useDark) Color(0xFF131826) else Color(0xFFFFFFFF),
            animationSpec = tween(200),
            label = "ToastClassicBg"
        )
        val borderColor by animateColorAsState(
            targetValue = if (forceDarkModeOverride != null) {
                if (useDark) Color(0x28FFFFFF) else Color(0x24212226)
            } else {
                semanticAccent.copy(alpha = if (useDark) 0.42f else 0.24f)
            },
            animationSpec = tween(200),
            label = "ToastClassicBorder"
        )
        Surface(
            modifier = Modifier
                .widthIn(min = 128.dp, max = 332.dp)
                .then(dragGestureModifier)
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    onClick = onDismiss
                ),
            shape = shape,
            color = containerColor,
            shadowElevation = if (useDark) 12.dp else 10.dp,
            border = BorderStroke(0.9.dp, borderColor)
        ) {
            CapsuleInnerRow(
                text = message.text,
                type = message.type,
                accentColor = semanticAccent,
                textColor = if (useDark) Color(0xFFF3F5FA) else Color(0xFF121317)
            )
        }
    }
}

@Composable
private fun CapsuleInnerRow(
    text: String,
    type: BannerMessageType,
    accentColor: Color,
    textColor: Color
) {
    Row(
        modifier = Modifier.padding(start = 11.dp, end = 15.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        SemanticStatusBadge(
            type = type,
            accentColor = accentColor
        )
        Text(
            text = text,
            fontSize = 12.5.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SemanticStatusBadge(
    type: BannerMessageType,
    accentColor: Color
) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f

        drawCircle(
            color = accentColor.copy(alpha = 0.16f),
            radius = radius
        )

        when (type) {
            BannerMessageType.SUCCESS -> {
                val path = Path().apply {
                    moveTo(size.width * 0.29f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.67f)
                    lineTo(size.width * 0.72f, size.height * 0.35f)
                }
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(
                        width = 1.9.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
            BannerMessageType.WARNING, BannerMessageType.ERROR -> {
                drawLine(
                    color = accentColor,
                    start = Offset(cx, size.height * 0.28f),
                    end = Offset(cx, size.height * 0.56f),
                    strokeWidth = 1.9.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = accentColor,
                    radius = 1.15.dp.toPx(),
                    center = Offset(cx, size.height * 0.71f)
                )
            }
            BannerMessageType.INFO -> {
                drawCircle(
                    color = accentColor,
                    radius = radius * 0.62f,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = accentColor,
                    radius = radius * 0.24f
                )
            }
        }
    }
}
