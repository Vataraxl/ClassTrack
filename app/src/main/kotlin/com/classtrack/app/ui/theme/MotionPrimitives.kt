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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
 * 展开时以平滑弹簧从 0° 旋转至 180°。
 */
@Composable
fun AnimatedChevronIcon(
    expanded: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.8.dp
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 540f),
        label = "ChevronRotation"
    )
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = rotation }
    ) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.22f, h * 0.36f)
            lineTo(w * 0.50f, h * 0.66f)
            lineTo(w * 0.78f, h * 0.36f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = strokeWidth.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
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
 * 物理滑动胶囊分段选择器：
 * 与底部导航栏保持一致的弹簧滑块与颜色过渡手感，适用于「周/日」切换与提醒提前量分段器。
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
    fontSize: TextUnit = 12.sp
) {
    if (items.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val animatedIndex by animateFloatAsState(
        targetValue = clampedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 560f),
        label = "SegmentedPillThumb"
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
    val innerShape = RoundedCornerShape((cornerRadius - innerPadding).coerceAtLeast(6.dp))

    Surface(
        modifier = modifier.height(height),
        shape = outerShape,
        color = animatedContainer
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val slotWidth = maxWidth / items.size
            // 物理滑动高亮胶囊
            Box(
                modifier = Modifier
                    .offset(x = slotWidth * animatedIndex)
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(innerShape)
                    .background(animatedIndicator)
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
