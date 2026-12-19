package com.classtrack.app.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.classtrack.app.data.model.AppBannerMessage
import com.classtrack.app.data.model.BannerMessageType
import com.classtrack.app.ui.theme.ClassTrackTextStyles
import com.classtrack.app.ui.theme.LiquidGlassDefaults
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.SurfaceLevel
import com.classtrack.app.ui.theme.liquidGlassBlendSurface
import com.classtrack.app.ui.theme.liquidGlassElevationShadow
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
                // 显式关闭 SizeTransform 裁剪，防止 L4 外沿双层投影在切换消息时被裁成方框（R8）
                AnimatedContent(
                    targetState = active,
                    transitionSpec = {
                        ((fadeIn(tween(130)) + scaleIn(initialScale = 0.96f, animationSpec = tween(130))) togetherWith
                            fadeOut(tween(90)))
                            .using(SizeTransform(clip = false))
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
    val colorScheme = MaterialTheme.colorScheme
    // 严格保留关于页独立深浅色不变量：forceDarkModeOverride 非空时强制跟随系统明暗并走经典简洁材质
    val useDark = forceDarkModeOverride ?: visuals.isDark
    val useGlass = if (forceDarkModeOverride != null) false else visuals.isGlass
    val effectivePalette = if (forceDarkModeOverride != null) {
        LiquidGlassDefaults.defaultPalette(isDark = useDark)
    } else {
        visuals.glassPalette
    }
    val coroutineScope = rememberCoroutineScope()

    val targetAccent = when (message.type) {
        BannerMessageType.SUCCESS -> if (useDark) Color(0xFF34D399) else Color(0xFF10B981)
        BannerMessageType.WARNING -> if (useDark) Color(0xFFFBBF24) else Color(0xFFF59E0B)
        BannerMessageType.ERROR -> if (useDark) Color(0xFFFB7185) else Color(0xFFE11D48)
        BannerMessageType.INFO -> if (forceDarkModeOverride != null) {
            if (useDark) Color(0xFF5C98FF) else Color(0xFF3279F9)
        } else {
            colorScheme.primary
        }
    }
    val semanticAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(180),
        label = "ToastSemanticAccent"
    )
    // 保留 State<Float> 引用仅在绘制阶段 Lambda 读取，原位平滑过渡经典与 L4 厚玻璃
    val glassBlendState = animateFloatAsState(
        targetValue = if (useGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "ToastGlassBlend"
    )
    val classicBgColor by animateColorAsState(
        targetValue = if (forceDarkModeOverride != null) {
            if (useDark) Color(0xFF161B28) else Color(0xFFFFFFFF)
        } else {
            visuals.modalSurfaceColor(colorScheme)
        },
        animationSpec = tween(200),
        label = "ToastClassicBg"
    )
    val classicBorderColor by animateColorAsState(
        targetValue = if (forceDarkModeOverride != null) {
            if (useDark) Color(0x22FFFFFF) else Color(0x1C212226)
        } else {
            semanticAccent.copy(alpha = if (useDark) 0.30f else 0.22f)
        },
        animationSpec = tween(200),
        label = "ToastClassicBorder"
    )
    val textColor = if (forceDarkModeOverride != null) {
        if (useDark) Color(0xFFF3F5FA) else Color(0xFF121317)
    } else {
        colorScheme.onSurface
    }

    val shape = remember { RoundedCornerShape(999.dp) }
    val dismissInteraction = remember { MutableInteractionSource() }
    val dragOffsetY = remember(message.id) { Animatable(0f) }
    val classicShadowAlpha = LiquidGlassDefaults.classicShadowAlpha(SurfaceLevel.L4_MODAL, useDark)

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

    // 单容器 L4_MODAL 架构：外沿挖空双层投影 → clip → 高阻隔冰晶厚玻璃（融合语义折射边，移除死板纯色背板）
    Box(
        modifier = Modifier
            .widthIn(min = 128.dp, max = 332.dp)
            .then(dragGestureModifier)
            .liquidGlassElevationShadow(
                shape = shape,
                palette = effectivePalette,
                level = SurfaceLevel.L4_MODAL,
                glassBlendProvider = { glassBlendState.value },
                classicShadowAlpha = classicShadowAlpha,
                shadowTintColor = if (forceDarkModeOverride == null) semanticAccent else Color.Unspecified
            )
            .clip(shape)
            .liquidGlassBlendSurface(
                palette = effectivePalette,
                level = SurfaceLevel.L4_MODAL,
                shape = shape,
                accentColor = semanticAccent,
                classicBackgroundColor = classicBgColor,
                classicBorderColor = classicBorderColor,
                classicBorderWidth = 0.65.dp,
                tintColor = Color.Unspecified,
                glassBlendProvider = { glassBlendState.value },
                accentRimOverride = true,
                classicTopSheen = useDark
            )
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
            textColor = textColor
        )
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
            style = ClassTrackTextStyles.bodySecondary.copy(fontWeight = FontWeight.Medium),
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
    // 使用 drawWithCache 静态缓存对勾 Path、描边与径向语义光晕画刷，消除逐帧对象分配
    Box(
        modifier = Modifier
            .size(18.dp)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f
                val center = Offset(cx, cy)
                val radius = size.minDimension / 2f
                val haloRadius = radius * 1.45f

                val radialGlowBrush = Brush.radialGradient(
                    0.0f to accentColor.copy(alpha = 0.28f),
                    0.62f to accentColor.copy(alpha = 0.14f),
                    1.0f to Color.Transparent,
                    center = center,
                    radius = haloRadius.coerceAtLeast(1f)
                )
                val strokeWidthPx = 1.9.dp.toPx()
                val checkPath = if (type == BannerMessageType.SUCCESS) {
                    Path().apply {
                        moveTo(w * 0.29f, h * 0.52f)
                        lineTo(w * 0.44f, h * 0.67f)
                        lineTo(w * 0.72f, h * 0.35f)
                    }
                } else {
                    null
                }
                val checkStroke = Stroke(
                    width = strokeWidthPx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val infoRingStroke = Stroke(width = 1.4.dp.toPx())
                val exclamStart = Offset(cx, h * 0.28f)
                val exclamEnd = Offset(cx, h * 0.56f)
                val exclamDotCenter = Offset(cx, h * 0.71f)
                val exclamDotRadius = 1.15.dp.toPx()

                onDrawBehind {
                    drawCircle(
                        brush = radialGlowBrush,
                        radius = haloRadius,
                        center = center
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.14f),
                        radius = radius,
                        center = center
                    )

                    when (type) {
                        BannerMessageType.SUCCESS -> {
                            if (checkPath != null) {
                                drawPath(
                                    path = checkPath,
                                    color = accentColor,
                                    style = checkStroke
                                )
                            }
                        }
                        BannerMessageType.WARNING, BannerMessageType.ERROR -> {
                            drawLine(
                                color = accentColor,
                                start = exclamStart,
                                end = exclamEnd,
                                strokeWidth = strokeWidthPx,
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = accentColor,
                                radius = exclamDotRadius,
                                center = exclamDotCenter
                            )
                        }
                        BannerMessageType.INFO -> {
                            drawCircle(
                                color = accentColor,
                                radius = radius * 0.62f,
                                center = center,
                                style = infoRingStroke
                            )
                            drawCircle(
                                color = accentColor,
                                radius = radius * 0.24f,
                                center = center
                            )
                        }
                    }
                }
            }
    )
}
