package com.classtrack.app.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.WeekParity
import com.classtrack.app.ui.theme.ClassTrackModalDialog
import com.classtrack.app.ui.theme.ClassTrackSubSurface
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.pressScaleClickable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val DialogWeekDays = listOf(
    1 to "周一", 2 to "周二", 3 to "周三", 4 to "周四", 5 to "周五", 6 to "周六", 7 to "周日"
)

@Composable
fun CourseEditDialog(
    initialCourse: CourseItem,
    maxSections: Int = 12,
    onDismiss: () -> Unit,
    onSave: (CourseItem) -> Unit,
    onDelete: (Long) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val isEditingExisting = initialCourse.id > 0L
    val sectionLimit = maxSections.coerceIn(4, 18)
    val coroutineScope = rememberCoroutineScope()
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = visuals.recessedSurfaceColor(colorScheme).copy(alpha = if (visuals.isGlass) 0.50f else 0.62f),
        unfocusedContainerColor = visuals.recessedSurfaceColor(colorScheme).copy(alpha = if (visuals.isGlass) 0.36f else 0.48f),
        unfocusedBorderColor = visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.36f else 0.42f),
        focusedBorderColor = colorScheme.primary,
        errorBorderColor = colorScheme.error
    )

    var name by remember(initialCourse) { mutableStateOf(initialCourse.name) }
    var room by remember(initialCourse) { mutableStateOf(initialCourse.room) }
    var teacher by remember(initialCourse) { mutableStateOf(initialCourse.teacher) }
    var dayOfWeek by remember(initialCourse) { mutableIntStateOf(initialCourse.dayOfWeek) }
    var startSection by remember(initialCourse) { mutableIntStateOf(initialCourse.startSection) }
    var endSection by remember(initialCourse) { mutableIntStateOf(initialCourse.endSection) }
    var startWeek by remember(initialCourse) { mutableIntStateOf(initialCourse.startWeek) }
    var endWeek by remember(initialCourse) { mutableIntStateOf(initialCourse.endWeek) }
    var weekParity by remember(initialCourse) { mutableStateOf(initialCourse.weekParity) }
    var weeksSpec by remember(initialCourse) { mutableStateOf(initialCourse.weeksSpec) }
    var colorIndex by remember(initialCourse) { mutableIntStateOf(initialCourse.trackColorIndex) }
    var note by remember(initialCourse) { mutableStateOf(initialCourse.note) }

    var showNameError by remember(initialCourse) { mutableStateOf(false) }
    val nameShakeOffset = remember { Animatable(0f) }
    var confirmingDelete by remember(initialCourse) { mutableStateOf(false) }

    LaunchedEffect(confirmingDelete) {
        if (confirmingDelete) {
            delay(3000L)
            confirmingDelete = false
        }
    }

    ClassTrackModalDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditingExisting) "编辑课程" else "添加课程",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (showNameError && it.isNotBlank()) showNameError = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationX = nameShakeOffset.value },
                        singleLine = true,
                        isError = showNameError,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        label = { Text("课程名称 (必填)") }
                    )
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showNameError,
                        enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(140)),
                        exit = shrinkVertically(tween(130)) + fadeOut(tween(100))
                    ) {
                        Text(
                            text = "请先填写课程名称后再保存",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.error,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = room,
                        onValueChange = { room = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        label = { Text("上课教室") }
                    )
                    OutlinedTextField(
                        value = teacher,
                        onValueChange = { teacher = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        label = { Text("任课教师") }
                    )
                }

                // 星期选择：L1 无硬框轻胶囊（替代原生 FilterChip）
                Text(
                    text = "上课星期",
                    style = MaterialTheme.typography.labelMedium,
                    color = visuals.mutedTextColor
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DialogWeekDays.forEach { (d, label) ->
                        CourseDialogCapsuleChip(
                            label = label,
                            selected = dayOfWeek == d,
                            onClick = { dayOfWeek = d }
                        )
                    }
                }

                // 节次范围一体式双行 L1 微凹槽（严守 v1.1.1 双行 4 等宽步进钮不裁切不变量）
                ClassTrackSubSurface(
                    shape = RoundedCornerShape(14.dp),
                    recessed = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "节次范围",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = visuals.mutedTextColor
                            )
                            AnimatedContent(
                                targetState = startSection to endSection,
                                transitionSpec = {
                                    (fadeIn(tween(130)) + scaleIn(initialScale = 0.94f, animationSpec = tween(130))) togetherWith
                                        fadeOut(tween(90))
                                },
                                label = "SectionRangeText"
                            ) { (s, e) ->
                                Text(
                                    text = "第 %02d - %02d 节".format(s, e),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colorScheme.primary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SectionStepChip(
                                label = "起−",
                                enabled = startSection > 1,
                                onClick = {
                                    startSection = (startSection - 1).coerceAtLeast(1)
                                    if (endSection < startSection) endSection = startSection
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SectionStepChip(
                                label = "起+",
                                enabled = startSection < sectionLimit,
                                onClick = {
                                    startSection = (startSection + 1).coerceAtMost(sectionLimit)
                                    if (endSection < startSection) endSection = startSection
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SectionStepChip(
                                label = "止−",
                                enabled = endSection > startSection,
                                onClick = {
                                    endSection = (endSection - 1).coerceAtLeast(startSection)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SectionStepChip(
                                label = "止+",
                                enabled = endSection < sectionLimit,
                                onClick = {
                                    endSection = (endSection + 1).coerceAtMost(sectionLimit)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = weeksSpec,
                    onValueChange = { weeksSpec = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    label = { Text("上课周次 (如: 1-16 或 2,6,8-9,12-18)") }
                )

                // 单双周选择：L1 无硬框轻胶囊（替代原生 FilterChip）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WeekParity.entries.forEach { parity ->
                        CourseDialogCapsuleChip(
                            label = parity.label,
                            selected = weekParity == parity,
                            onClick = { weekParity = parity },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "课程色标",
                    style = MaterialTheme.typography.labelMedium,
                    color = visuals.mutedTextColor
                )
                // 固定外槽尺寸 + graphicsLayer 缩放 + 选中态柔和外光环，消除切换色标时的横向跳动
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (idx in 0 until 6) {
                        val accent = visuals.trackAccent(idx)
                        val isChosen = idx == colorIndex
                        val dotScale by animateFloatAsState(
                            targetValue = if (isChosen) 1f else 0.78f,
                            animationSpec = spring(dampingRatio = 0.68f, stiffness = 540f),
                            label = "ColorDotScale_$idx"
                        )
                        val haloColor by animateColorAsState(
                            targetValue = if (isChosen) {
                                accent.copy(alpha = if (visuals.isDark) 0.28f else 0.18f)
                            } else {
                                Color.Transparent
                            },
                            animationSpec = tween(180),
                            label = "ColorDotHalo_$idx"
                        )
                        val ringWidth by animateDpAsState(
                            targetValue = if (isChosen) 2.2.dp else 0.dp,
                            animationSpec = tween(160),
                            label = "ColorDotRing_$idx"
                        )
                        val ringColor by animateColorAsState(
                            targetValue = if (isChosen) colorScheme.onSurface else Color.Transparent,
                            animationSpec = tween(160),
                            label = "ColorDotRingColor_$idx"
                        )

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .pressScaleClickable(
                                    pressedScale = 0.88f,
                                    clipShape = CircleShape,
                                    showRipple = false
                                ) { colorIndex = idx }
                                .background(haloColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .graphicsLayer {
                                        scaleX = dotScale
                                        scaleY = dotScale
                                    }
                                    .clip(CircleShape)
                                    .background(accent)
                                    .then(
                                        if (ringWidth > 0.1.dp) {
                                            Modifier.border(ringWidth, ringColor, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = isChosen,
                                    enter = scaleIn(spring(dampingRatio = 0.65f, stiffness = 580f)) + fadeIn(tween(120)),
                                    exit = scaleOut(tween(100)) + fadeOut(tween(100))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.92f))
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    label = { Text("课程备注 (选填)") }
                )
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(12.dp),
                onClick = {
                    if (name.trim().isEmpty()) {
                        showNameError = true
                        coroutineScope.launch {
                            for (dx in listOf(-12f, 12f, -8f, 8f, -4f, 0f)) {
                                nameShakeOffset.animateTo(dx, tween(38, easing = FastOutSlowInEasing))
                            }
                        }
                        return@Button
                    }
                    onSave(
                        initialCourse.copy(
                            name = name.trim(),
                            room = room.trim(),
                            teacher = teacher.trim(),
                            dayOfWeek = dayOfWeek,
                            startSection = startSection,
                            endSection = endSection.coerceAtLeast(startSection),
                            startWeek = startWeek,
                            endWeek = endWeek.coerceAtLeast(startWeek),
                            weekParity = weekParity,
                            weeksSpec = weeksSpec.trim(),
                            trackColorIndex = colorIndex,
                            note = note.trim()
                        )
                    )
                }
            ) {
                Text("保存", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isEditingExisting) {
                    val deleteBg by animateColorAsState(
                        targetValue = if (confirmingDelete) {
                            colorScheme.error.copy(alpha = 0.16f)
                        } else {
                            Color.Transparent
                        },
                        animationSpec = tween(180),
                        label = "DeleteConfirmBg"
                    )
                    val deleteTextColor by animateColorAsState(
                        targetValue = if (confirmingDelete) {
                            colorScheme.error
                        } else {
                            colorScheme.secondary
                        },
                        animationSpec = tween(180),
                        label = "DeleteConfirmText"
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = deleteBg,
                        modifier = Modifier.pressScaleClickable(
                            pressedScale = 0.94f,
                            clipShape = RoundedCornerShape(10.dp)
                        ) {
                            if (confirmingDelete) {
                                onDelete(initialCourse.id)
                            } else {
                                confirmingDelete = true
                            }
                        }
                    ) {
                        AnimatedContent(
                            targetState = confirmingDelete,
                            transitionSpec = {
                                (fadeIn(tween(130)) + scaleIn(initialScale = 0.92f, animationSpec = tween(130))) togetherWith
                                    fadeOut(tween(100))
                            },
                            label = "DeleteConfirmLabel"
                        ) { confirming ->
                            Text(
                                text = if (confirming) "确认删除" else "删除",
                                fontSize = 13.sp,
                                fontWeight = if (confirming) FontWeight.Bold else FontWeight.Medium,
                                color = deleteTextColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
            }
        }
    )
}

/**
 * 加课弹窗 L1 无硬框轻胶囊选项（替代原生 FilterChip，未选无硬框微凹底，选中为主色胶囊）
 */
@Composable
private fun CourseDialogCapsuleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val chipShape = RoundedCornerShape(999.dp)
    val unselectedBg = if (visuals.isGlass) {
        visuals.glassPalette.recessedCore.copy(alpha = if (visuals.isDark) 0.56f else 0.66f)
    } else {
        visuals.recessedSurfaceColor(colorScheme)
    }
    val bgColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else unselectedBg,
        animationSpec = tween(180),
        label = "CourseDialogChipBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
        animationSpec = tween(180),
        label = "CourseDialogChipText"
    )

    Box(
        modifier = modifier
            .pressScaleClickable(
                pressedScale = 0.94f,
                clipShape = chipShape,
                onClick = onClick
            )
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SectionStepChip(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val contentAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.36f,
        animationSpec = tween(160),
        label = "SectionStepAlpha"
    )
    // 深色模式提亮至 surfaceVariant、浅色保持亮白键帽，配合柔和细沿提升窄屏辨识锐度
    val chipBg = if (visuals.isDark) {
        colorScheme.surfaceVariant.copy(
            alpha = if (enabled) (if (visuals.isGlass) 0.86f else 0.96f) else 0.42f
        )
    } else {
        Color.White.copy(
            alpha = if (enabled) (if (visuals.isGlass) 0.90f else 0.96f) else 0.48f
        )
    }
    val chipRimColor = if (visuals.isDark) {
        Color.White.copy(alpha = if (enabled) 0.12f else 0.04f)
    } else {
        visuals.cardBorderColor.copy(alpha = if (enabled) 0.28f else 0.12f)
    }
    val chipShape = RoundedCornerShape(9.dp)

    Surface(
        modifier = modifier
            .height(32.dp)
            .pressScaleClickable(
                enabled = enabled,
                pressedScale = 0.92f,
                clipShape = chipShape,
                onClick = onClick
            ),
        shape = chipShape,
        color = chipBg,
        border = BorderStroke(0.6.dp, chipRimColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary.copy(alpha = contentAlpha),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
