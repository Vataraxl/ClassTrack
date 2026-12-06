package com.classtrack.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * 统一弹性指尖按压缩放修饰符（60/120Hz 高刚度弹簧）：
 * 为全应用按钮、列表卡与交互入口提供一致的按压微缩反馈。
 */
fun Modifier.pressScaleClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    clipShape: Shape? = null,
    showRipple: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 620f),
        label = "PressScale"
    )
    val base = this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(if (clipShape != null) Modifier.clip(clipShape) else Modifier)

    if (showRipple) {
        base.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.foundation.LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
    } else {
        base.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
    }
}

/**
 * 可旋转矢量折叠箭头（替代静态硬切字符 `"▾"` / `"▴"`）：
 * 展开时以平滑弹簧从 0° 旋转至 180°；使用 drawWithCache 缓存 Path 与 Stroke，杜绝 120Hz 旋转逐帧对象分配（R7）。
 */
@Composable
fun AnimatedChevronIcon(
    expanded: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.8.dp
) {
    val rotationState = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 540f),
        label = "ChevronRotation"
    )
    val tintState = rememberUpdatedState(tint)

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = rotationState.value }
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val chevronPath = Path().apply {
                    moveTo(w * 0.22f, h * 0.36f)
                    lineTo(w * 0.50f, h * 0.66f)
                    lineTo(w * 0.78f, h * 0.36f)
                }
                val chevronStroke = Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                onDrawBehind {
                    drawPath(
                        path = chevronPath,
                        color = tintState.value,
                        style = chevronStroke
                    )
                }
            }
    )
}

/**
 * 带呼吸光晕的状态指示圆点：
 * - active = true：呈现轻柔扩散的雷达脉冲光晕（进行中课程、新版本提醒、实况运行态）
 * - active = false：纯净静态实心点
 */
@Composable
fun PulsingStatusDot(
    color: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
    dotSize: Dp = 7.dp
) {
    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = tween(220),
        label = "StatusDotColor"
    )
    val pulseProgress = if (active) {
        val infinite = rememberInfiniteTransition(label = "StatusDotPulse")
        val value by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "StatusDotPulsePhase"
        )
        value
    } else {
        0f
    }

    Canvas(modifier = modifier.size(dotSize * 2.2f)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = dotSize.toPx() / 2f
        if (active) {
            val haloRadius = baseRadius * (1f + pulseProgress * 1.15f)
            val haloAlpha = (1f - pulseProgress).coerceIn(0f, 1f) * 0.42f
            drawCircle(
                color = animatedColor.copy(alpha = haloAlpha),
                radius = haloRadius,
                center = center
            )
        }
        drawCircle(
            color = animatedColor,
            radius = baseRadius,
            center = center
        )
    }
}

/**
 * 物理滑动胶囊分段选择器（L1 微凹滑轨 + L3 浮起推杆 Thumb）：
 * - 向后兼容新增 useGlassStyle 参数：开启时滑轨使用 L1_RECESSED 玻璃微凹槽，滑块具备外沿微影与顶高光光学质感；
 * - 全程无 Modifier.shadow / Modifier.dropShadow，严守 R1 外沿挖空投影规范。
 */
@Composable
fun <T> SlidingSegmentedPillBar(
    items: List<T>,
    selectedIndex: Int,
    labelProvider: (T) -> String,
    onSelect: (Int, T) -> Unit,
    containerColor: Color,
    indicatorColor: Color,
    selectedTextColor: Color,
    unselectedTextColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp,
    cornerRadius: Dp = 999.dp,
    innerPadding: Dp = 3.dp,
    fontSize: TextUnit = 12.sp,
    useGlassStyle: Boolean = false
) {
    if (items.isEmpty()) return
    val visuals = LocalClassTrackVisuals.current
    val clampedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val animatedIndexState = animateFloatAsState(
        targetValue = clampedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 560f),
        label = "SegmentedPillThumb"
    )
    val glassBlendState = animateFloatAsState(
        targetValue = if (useGlassStyle) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "SegmentedGlassBlend"
    )
    val animatedContainer by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(200),
        label = "SegmentedContainerBg"
    )
    val animatedIndicator by animateColorAsState(
        targetValue = indicatorColor,
        animationSpec = tween(200),
        label = "SegmentedIndicatorBg"
    )

    val outerShape = RoundedCornerShape(cornerRadius)
    val innerCornerDp = (cornerRadius - innerPadding).coerceAtLeast(6.dp)
    val innerShape = RoundedCornerShape(innerCornerDp)

    Box(
        modifier = modifier
            .height(height)
            .clip(outerShape)
            .liquidGlassBlendSurface(
                palette = visuals.glassPalette,
                level = SurfaceLevel.L1_RECESSED,
                shape = outerShape,
                accentColor = animatedIndicator,
                classicBackgroundColor = animatedContainer,
                classicBorderColor = Color.Transparent,
                classicBorderWidth = 0.dp,
                glassBlendProvider = { glassBlendState.value }
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val slotWidth = maxWidth / items.size
            // 物理滑动高亮胶囊 Thumb（带外沿轻影与顶部高光折射边，offset Lambda 避免布局期重组）
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (slotWidth.toPx() * animatedIndexState.value).roundToInt(),
                            y = 0
                        )
                    }
                    .width(slotWidth)
                    .fillMaxHeight()
                    .liquidGlassElevationShadow(
                        shape = innerShape,
                        palette = visuals.glassPalette,
                        level = SurfaceLevel.L3_SUBTLE_FLOAT,
                        glassBlendProvider = { glassBlendState.value },
                        classicShadowAlpha = if (visuals.isDark) 0.16f else 0.055f,
                        shadowTintColor = animatedIndicator
                    )
                    .clip(innerShape)
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val radii = resolveCornerRadiiPx(innerShape, size, this)
                        val sheenBrush = Brush.verticalGradient(
                            colors = listOf(
                                visuals.glassPalette.specularHighlightTint.copy(
                                    alpha = if (visuals.isDark) 0.24f else 0.34f
                                ),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = (h * 0.52f).coerceAtLeast(1f)
                        )
                        val rimWidthPx = 0.65.dp.toPx()
                        val halfRim = rimWidthPx * 0.5f
                        val rimPath = Path().apply {
                            addRoundRect(
                                RoundRect(
                                    left = halfRim,
                                    top = halfRim,
                                    right = (w - halfRim).coerceAtLeast(halfRim),
                                    bottom = (h - halfRim).coerceAtLeast(halfRim),
                                    topLeftCornerRadius = CornerRadius((radii[0] - halfRim).coerceAtLeast(0f)),
                                    topRightCornerRadius = CornerRadius((radii[1] - halfRim).coerceAtLeast(0f)),
                                    bottomRightCornerRadius = CornerRadius((radii[2] - halfRim).coerceAtLeast(0f)),
                                    bottomLeftCornerRadius = CornerRadius((radii[3] - halfRim).coerceAtLeast(0f))
                                )
                            )
                        }
                        val rimBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.32f),
                                Color.White.copy(alpha = 0.05f)
                            ),
                            startY = 0f,
                            endY = h.coerceAtLeast(1f)
                        )
                        val rimStroke = Stroke(width = rimWidthPx)

                        onDrawBehind {
                            val glassBlend = glassBlendState.value.coerceIn(0f, 1f)
                            drawRect(color = animatedIndicator)
                            drawRect(
                                brush = sheenBrush,
                                size = Size(w, h * 0.52f),
                                alpha = 0.45f + 0.55f * glassBlend
                            )
                            drawPath(
                                path = rimPath,
                                brush = rimBrush,
                                alpha = 0.65f + 0.35f * glassBlend,
                                style = rimStroke
                            )
                        }
                    }
            )
            // 前景可点击项
            Row(modifier = Modifier.fillMaxSize()) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == clampedIndex
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) selectedTextColor else unselectedTextColor,
                        animationSpec = tween(160),
                        label = "SegmentedItemText"
                    )
                    val interaction = remember { MutableInteractionSource() }
                    val isPressed by interaction.collectIsPressedAsState()
                    val pressScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.93f else 1f,
                        animationSpec = spring(dampingRatio = 0.76f, stiffness = 620f),
                        label = "SegmentedItemScale"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(innerShape)
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) { onSelect(idx, item) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelProvider(item),
                            fontSize = fontSize,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}
