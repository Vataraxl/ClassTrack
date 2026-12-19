package com.classtrack.app.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.WeekParity
import com.classtrack.app.ui.theme.ClassTrackModalDialog
import com.classtrack.app.ui.theme.ClassTrackPrimaryButton
import com.classtrack.app.ui.theme.ClassTrackSubSurface
import com.classtrack.app.ui.theme.ClassTrackTextStyles
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.pressScaleClickable
import com.classtrack.app.ui.theme.tabular
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class DialogWeekDayOption(
    val dayOfWeek: Int,
    val shortLabel: String,
    val fullLabel: String
)

private val DialogWeekDays = listOf(
    DialogWeekDayOption(1, "一", "周一"),
    DialogWeekDayOption(2, "二", "周二"),
    DialogWeekDayOption(3, "三", "周三"),
    DialogWeekDayOption(4, "四", "周四"),
    DialogWeekDayOption(5, "五", "周五"),
    DialogWeekDayOption(6, "六", "周六"),
    DialogWeekDayOption(7, "日", "周日")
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

    // 与 ClassTrackPrimaryButton 一致的克制主色，深色态微降纯度防荧光刺眼
    val activeSegmentColor = if (visuals.isDark) {
        lerp(colorScheme.primary, colorScheme.surface, 0.08f)
    } else {
        colorScheme.primary
    }
    val segmentedTrackColor = if (visuals.isDark) {
        lerp(visuals.modalSurfaceColor(colorScheme), Color.Black, 0.28f)
    } else {
        lerp(visuals.modalSurfaceColor(colorScheme), colorScheme.surfaceVariant, 0.68f)
    }

    ClassTrackModalDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditingExisting) "编辑课程" else "添加课程",
                style = ClassTrackTextStyles.sectionTitle,
                color = colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CourseDialogFilledField(
                        label = "课程名称",
                        value = name,
                        onValueChange = {
                            name = it
                            if (showNameError && it.isNotBlank()) showNameError = false
                        },
                        placeholder = "输入课程名称",
                        requiredHint = "必填",
                        isError = showNameError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationX = nameShakeOffset.value }
                    )
                    AnimatedVisibility(
                        visible = showNameError,
                        enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(140)),
                        exit = shrinkVertically(tween(130)) + fadeOut(tween(100))
                    ) {
                        Text(
                            text = "请先填写课程名称后再保存",
                            style = ClassTrackTextStyles.caption.copy(fontWeight = FontWeight.Medium),
                            color = colorScheme.error,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CourseDialogFilledField(
                        label = "上课教室",
                        value = room,
                        onValueChange = { room = it },
                        placeholder = "如 一教 305",
                        modifier = Modifier.weight(1f)
                    )
                    CourseDialogFilledField(
                        label = "任课教师",
                        value = teacher,
                        onValueChange = { teacher = it },
                        placeholder = "选填",
                        modifier = Modifier.weight(1f)
                    )
                }

                // 星期选择：7 等宽一行分段条（一 二 三 四 五 六 日），360dp 窄屏 100% 同屏可见
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "上课星期",
                        style = ClassTrackTextStyles.groupHeader,
                        color = visuals.mutedTextColor
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(segmentedTrackColor)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DialogWeekDays.forEach { option ->
                            CourseDialogSegmentItem(
                                label = option.shortLabel,
                                semanticDescription = option.fullLabel,
                                isSelected = dayOfWeek == option.dayOfWeek,
                                activeColor = activeSegmentColor,
                                onClick = { dayOfWeek = option.dayOfWeek },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 节次范围一体式双行 L1 微凹槽（严守双行 4 等宽步进钮 360dp 不裁切不变量）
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
                                style = ClassTrackTextStyles.groupHeader,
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
                                    style = MaterialTheme.typography.labelLarge
                                        .tabular()
                                        .copy(fontWeight = FontWeight.SemiBold),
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

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CourseDialogFilledField(
                        label = "上课周次",
                        value = weeksSpec,
                        onValueChange = { weeksSpec = it },
                        placeholder = "如 1-16 或 2,6,8-9,12-18",
                        tabularNumbers = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 单双周统一分段条（与 7 日分段条共享同套视觉语言，消除散落药丸）
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(segmentedTrackColor)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WeekParity.entries.forEach { parity ->
                            CourseDialogSegmentItem(
                                label = parity.label,
                                semanticDescription = parity.label,
                                isSelected = weekParity == parity,
                                activeColor = activeSegmentColor,
                                onClick = { weekParity = parity },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "课程色标",
                        style = ClassTrackTextStyles.groupHeader,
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
                                    accent.copy(alpha = if (visuals.isDark) 0.26f else 0.16f)
                                } else {
                                    Color.Transparent
                                },
                                animationSpec = tween(180),
                                label = "ColorDotHalo_$idx"
                            )
                            val ringWidth by animateDpAsState(
                                targetValue = if (isChosen) 2.dp else 0.dp,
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
                }

                CourseDialogFilledField(
                    label = "课程备注",
                    value = note,
                    onValueChange = { note = it },
                    placeholder = "选填，如分组、考勤或携带资料",
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = null,
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧：弱化删除文字钮，含两步内联防误触确认
                if (isEditingExisting) {
                    val deleteBg by animateColorAsState(
                        targetValue = if (confirmingDelete) {
                            colorScheme.error.copy(alpha = 0.14f)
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
                            visuals.mutedTextColor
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
                                style = ClassTrackTextStyles.bodySecondary.copy(
                                    fontWeight = if (confirming) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = deleteTextColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                // 右侧：弱化取消文字钮 + 沉稳主色保存按钮
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "取消",
                            style = MaterialTheme.typography.labelLarge,
                            color = visuals.mutedTextColor
                        )
                    }
                    ClassTrackPrimaryButton(
                        text = "保存",
                        onClick = {
                            if (name.trim().isEmpty()) {
                                showNameError = true
                                coroutineScope.launch {
                                    for (dx in listOf(-12f, 12f, -8f, 8f, -4f, 0f)) {
                                        nameShakeOffset.animateTo(dx, tween(38, easing = FastOutSlowInEasing))
                                    }
                                }
                            } else {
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
                        }
                    )
                }
            }
        }
    )
}

/**
 * 柔和填充式表单输入槽（无默认硬框噪音）：
 * - 顶部置顶克制标签（12sp Medium 次级灰）与槽内输入值（15sp Normal 高对比正文）拉开明确层次；
 * - 未聚焦零边框，仅聚焦或校验报错时平滑呈现清晰单色高亮边。
 */
@Composable
private fun CourseDialogFilledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    requiredHint: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    tabularNumbers: Boolean = false
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val fieldShape = remember { RoundedCornerShape(12.dp) }

    val modalBase = visuals.modalSurfaceColor(colorScheme)
    val baseFill = if (visuals.isDark) {
        lerp(modalBase, Color.Black, if (isFocused) 0.18f else 0.30f)
    } else {
        lerp(modalBase, colorScheme.surfaceVariant, if (isFocused) 0.44f else 0.68f)
    }
    val targetFill = if (isError) {
        lerp(baseFill, colorScheme.error, if (visuals.isDark) 0.12f else 0.06f)
    } else {
        baseFill
    }
    val containerColor by animateColorAsState(
        targetValue = targetFill,
        animationSpec = tween(160),
        label = "CourseFieldFill"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            isFocused -> colorScheme.primary.copy(alpha = if (visuals.isDark) 0.84f else 0.90f)
            else -> Color.Transparent
        },
        animationSpec = tween(160),
        label = "CourseFieldBorder"
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            isFocused -> colorScheme.primary
            else -> visuals.mutedTextColor
        },
        animationSpec = tween(160),
        label = "CourseFieldLabel"
    )

    val valueTextStyle = (if (tabularNumbers) {
        MaterialTheme.typography.bodyLarge.tabular()
    } else {
        MaterialTheme.typography.bodyLarge
    }).copy(color = colorScheme.onSurface)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = ClassTrackTextStyles.groupHeader,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!requiredHint.isNullOrBlank()) {
                Text(
                    text = requiredHint,
                    style = ClassTrackTextStyles.caption,
                    color = if (isError) colorScheme.error else visuals.mutedTextColor.copy(alpha = 0.62f),
                    maxLines = 1
                )
            }
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else maxLines,
            textStyle = valueTextStyle,
            cursorBrush = SolidColor(if (isError) colorScheme.error else colorScheme.primary),
            interactionSource = interactionSource,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (singleLine) 44.dp else 56.dp)
                        .clip(fieldShape)
                        .background(containerColor)
                        .then(
                            if (borderColor.alpha > 0.01f) {
                                Modifier.border(1.2.dp, borderColor, fieldShape)
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = ClassTrackTextStyles.bodySecondary,
                            color = visuals.mutedTextColor.copy(alpha = 0.56f),
                            maxLines = if (singleLine) 1 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

/**
 * 弹窗统一分段条单片选项（用于 7 日等宽星期条与单双周分段条，零硬框、舒适点击热区）
 */
@Composable
private fun CourseDialogSegmentItem(
    label: String,
    semanticDescription: String,
    isSelected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val itemShape = remember { RoundedCornerShape(9.dp) }
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else Color.Transparent,
        animationSpec = tween(170),
        label = "DialogSegmentBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface.copy(alpha = 0.78f),
        animationSpec = tween(170),
        label = "DialogSegmentText"
    )

    Box(
        modifier = modifier
            .height(36.dp)
            .semantics {
                contentDescription = semanticDescription
                selected = isSelected
            }
            .pressScaleClickable(
                pressedScale = 0.94f,
                clipShape = itemShape,
                onClick = onClick
            )
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = ClassTrackTextStyles.bodySecondary.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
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
    val chipBg = if (visuals.isDark) {
        colorScheme.surfaceVariant.copy(
            alpha = if (enabled) (if (visuals.isGlass) 0.84f else 0.94f) else 0.40f
        )
    } else {
        Color.White.copy(
            alpha = if (enabled) (if (visuals.isGlass) 0.92f else 0.98f) else 0.48f
        )
    }
    val chipRimColor = if (visuals.isDark) {
        Color.White.copy(alpha = if (enabled) 0.10f else 0.04f)
    } else {
        visuals.cardBorderColor.copy(alpha = if (enabled) 0.24f else 0.10f)
    }
    val chipShape = remember { RoundedCornerShape(9.dp) }

    Surface(
        modifier = modifier
            .height(34.dp)
            .pressScaleClickable(
                enabled = enabled,
                pressedScale = 0.92f,
                clipShape = chipShape,
                onClick = onClick
            ),
        shape = chipShape,
        color = chipBg,
        border = BorderStroke(0.5.dp, chipRimColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = ClassTrackTextStyles.caption.copy(fontWeight = FontWeight.SemiBold),
                color = colorScheme.primary.copy(alpha = contentAlpha),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
