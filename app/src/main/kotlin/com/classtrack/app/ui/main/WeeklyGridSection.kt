package com.classtrack.app.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.LyricQuote
import com.classtrack.app.data.model.TimeSlot
import com.classtrack.app.ui.theme.ClassTrackCard
import com.classtrack.app.ui.theme.ClassTrackSubSurface
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.pressScaleClickable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt

private val ShortWeekDays = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

@Composable
fun WeeklyGridSection(
    viewingWeek: Int,
    currentWeek: Int,
    totalWeeks: Int,
    maxSections: Int,
    selectedDayOfWeek: Int,
    courses: List<CourseItem>,
    timeSlots: List<TimeSlot>,
    lyricQuote: LyricQuote,
    onNextLyric: () -> Unit,
    onOpenThemeCabinet: () -> Unit = {},
    onChangeWeek: (Int) -> Unit = {},
    onSelectWeek: (Int) -> Unit = {},
    onReturnToCurrentWeek: () -> Unit,
    onSetAsCurrentWeek: (Int) -> Unit,
    onSelectDay: (Int) -> Unit,
    onOpenDayView: (Int) -> Unit = {},
    onEditCourse: (CourseItem) -> Unit,
    onAddCourseAt: (dayOfWeek: Int, startSection: Int) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val slotHeight = 58.dp
    val slotMap = remember(timeSlots) { timeSlots.associateBy { it.section } }
    val sectionCount = maxSections.coerceIn(4, 18)

    val todayDayOfWeek = remember { LocalDate.now().dayOfWeek.value }
    val baseMondayDate = remember {
        LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }

    val isCurrentWeek = viewingWeek == currentWeek
    val currentViewingWeek by rememberUpdatedState(viewingWeek)

    val pagerState = rememberPagerState(
        initialPage = (viewingWeek - 1).coerceIn(0, (totalWeeks - 1).coerceAtLeast(0)),
        pageCount = { totalWeeks.coerceAtLeast(1) }
    )
    var programmaticTargetWeekPage by remember { mutableStateOf<Int?>(null) }

    // 1. 手势滑动静止后同步周次（消除快速滑翻时与外部驱动互抢造成的回弹）
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.isScrollInProgress to pagerState.currentPage }
            .collect { (scrolling, currentPage) ->
                if (!scrolling) {
                    val lockedTarget = programmaticTargetWeekPage
                    if (lockedTarget != null) {
                        if (currentPage == lockedTarget) {
                            programmaticTargetWeekPage = null
                        }
                    } else {
                        val targetWeek = currentPage + 1
                        if (targetWeek != currentViewingWeek) {
                            onSelectWeek(targetWeek)
                        }
                    }
                }
            }
    }

    // 2. 顶栏或外部按钮切换周次时平滑驱动 Pager
    LaunchedEffect(viewingWeek, totalWeeks) {
        val targetPage = (viewingWeek - 1).coerceIn(0, (totalWeeks - 1).coerceAtLeast(0))
        if (!pagerState.isScrollInProgress && pagerState.currentPage != targetPage) {
            programmaticTargetWeekPage = targetPage
            try {
                pagerState.animateScrollToPage(
                    page = targetPage,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = 520f
                    )
                )
            } finally {
                if (programmaticTargetWeekPage == targetPage) {
                    programmaticTargetWeekPage = null
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. 非本周轻量横幅提示栏
        AnimatedVisibility(
            visible = !isCurrentWeek,
            enter = expandVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f)) +
                fadeIn(animationSpec = tween(150)),
            exit = shrinkVertically(animationSpec = tween(140)) +
                fadeOut(animationSpec = tween(110))
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedContent(
                        targetState = viewingWeek,
                        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                        modifier = Modifier.weight(1f),
                        label = "PreviewWeekBannerText"
                    ) { w ->
                        Text(
                            text = "正在预览第 $w 周（当前为第 $currentWeek 周）",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = { onSetAsCurrentWeek(viewingWeek) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text(
                                text = "设为本周",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(
                            onClick = onReturnToCurrentWeek,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text(
                                text = "回到本周",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 2. 120Hz 高性能周课表横向 Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            key = { page -> page + 1 }
        ) { page ->
            val pageWeek = page + 1
            val weekOffset = pageWeek - currentWeek
            val weekMondayDate = remember(weekOffset) {
                baseMondayDate.plusWeeks(weekOffset.toLong())
            }
            val targetIsCurrentWeek = pageWeek == currentWeek
            val weekCourses = remember(courses, pageWeek) {
                courses.filter { it.isActiveInWeek(pageWeek) }
            }
            // 每页独立 ScrollState，彻底避免跨页滑动时的布局争用与重排卡顿
            val pageScrollState = rememberScrollState()

            Column(modifier = Modifier.fillMaxSize()) {
                // 瑞士极简星期与日期表头
                WeekDayHeaderBar(
                    weekMondayDate = weekMondayDate,
                    targetIsCurrentWeek = targetIsCurrentWeek,
                    todayDayOfWeek = todayDayOfWeek,
                    selectedDayOfWeek = selectedDayOfWeek,
                    onSelectDay = { clickedDay ->
                        if (clickedDay == selectedDayOfWeek) {
                            onOpenDayView(clickedDay)
                        } else {
                            onSelectDay(clickedDay)
                        }
                    }
                )

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = visuals.cardBorderColor.copy(alpha = if (visuals.isGlass) 0.28f else 0.45f)
                )

                Crossfade(
                    targetState = courses.isEmpty(),
                    animationSpec = tween(220),
                    label = "WeeklyEmptyStateCrossfade"
                ) { isEmpty ->
                    if (isEmpty) {
                        // 纯净空状态引导
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ClassTrackCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "还没有添加课程",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "点击底部「导课」从教务系统导入，或点击右上角「+ 加课」手动添加。",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = visuals.mutedTextColor,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        // 单层自定义 Layout 课表网格（将 84 个格子降维至仅渲染实际课程节点，性能提升 8 倍）
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds()
                                .verticalScroll(pageScrollState)
                                .padding(end = 6.dp, bottom = 8.dp)
                        ) {
                            // 左侧节次与时间轴栏 (38.dp)
                            TimeAxisColumn(
                                sectionCount = sectionCount,
                                slotHeight = slotHeight,
                                slotMap = slotMap
                            )

                            // 右侧 7 天单遍绘制与精确定位网格
                            ScheduleWeekCanvasGrid(
                                sectionCount = sectionCount,
                                slotHeight = slotHeight,
                                weekCourses = weekCourses,
                                todayColumn = if (targetIsCurrentWeek) todayDayOfWeek else -1,
                                selectedColumn = selectedDayOfWeek,
                                gridLineColor = visuals.cardBorderColor.copy(
                                    alpha = if (visuals.isGlass) 0.18f else 0.32f
                                ),
                                todayHighlightColor = MaterialTheme.colorScheme.primary.copy(
                                    alpha = if (visuals.isDark) 0.05f else 0.035f
                                ),
                                onEmptySlotTap = onAddCourseAt,
                                onEditCourse = onEditCourse,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 3. 底部极简黑胶歌词状态条
        MinimalLyricTickerBar(
            lyricQuote = lyricQuote,
            onNextLyric = onNextLyric,
            onOpenThemeCabinet = onOpenThemeCabinet
        )
    }
}

@Composable
private fun WeekDayHeaderBar(
    weekMondayDate: LocalDate,
    targetIsCurrentWeek: Boolean,
    todayDayOfWeek: Int,
    selectedDayOfWeek: Int,
    onSelectDay: (Int) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左上角月份标识
        val monthColor by animateColorAsState(
            targetValue = if (targetIsCurrentWeek) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onBackground
            },
            animationSpec = tween(180),
            label = "HeaderMonthColor"
        )
        Box(
            modifier = Modifier.width(38.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${weekMondayDate.monthValue}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 14.sp,
                    color = monthColor
                )
                Text(
                    text = "月",
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    color = visuals.mutedTextColor
                )
            }
        }

        // 周一至周日表头（补齐颜色平滑过渡与按压缩放反馈）
        ShortWeekDays.forEachIndexed { idx, dayName ->
            val dayNum = idx + 1
            val date = weekMondayDate.plusDays(idx.toLong())
            val isToday = targetIsCurrentWeek && dayNum == todayDayOfWeek
            val isSelected = dayNum == selectedDayOfWeek

            val bgShape = RoundedCornerShape(10.dp)
            val pillBg by animateColorAsState(
                targetValue = when {
                    isToday -> MaterialTheme.colorScheme.primary
                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    else -> Color.Transparent
                },
                animationSpec = tween(180),
                label = "WeekHeaderPillBg_$dayNum"
            )
            val titleColor by animateColorAsState(
                targetValue = when {
                    isToday -> MaterialTheme.colorScheme.onPrimary
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface
                },
                animationSpec = tween(180),
                label = "WeekHeaderTitle_$dayNum"
            )
            val dateColor by animateColorAsState(
                targetValue = when {
                    isToday -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.90f)
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> visuals.mutedTextColor
                },
                animationSpec = tween(180),
                label = "WeekHeaderDate_$dayNum"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .pressScaleClickable(
                        pressedScale = 0.93f,
                        clipShape = bgShape
                    ) { onSelectDay(dayNum) }
                    .background(pillBg)
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = dayName,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = titleColor
                )
                Text(
                    text = if (date.dayOfMonth == 1) "${date.monthValue}月" else "%02d".format(date.dayOfMonth),
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = dateColor
                )
            }
        }
    }
}

@Composable
private fun TimeAxisColumn(
    sectionCount: Int,
    slotHeight: Dp,
    slotMap: Map<Int, TimeSlot>
) {
    val visuals = LocalClassTrackVisuals.current

    Column(modifier = Modifier.width(38.dp)) {
        for (sec in 1..sectionCount) {
            val slot = slotMap[sec]
            val startTime = slot?.startTime ?: ""
            val endTime = slot?.endTime ?: ""
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(slotHeight),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = "$sec",
                        fontSize = 12.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (startTime.isNotBlank()) {
                        Text(
                            text = startTime,
                            fontSize = 8.5.sp,
                            lineHeight = 9.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = visuals.mutedTextColor
                        )
                    }
                    if (endTime.isNotBlank()) {
                        Text(
                            text = endTime,
                            fontSize = 8.sp,
                            lineHeight = 9.sp,
                            color = visuals.mutedTextColor.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 120Hz 高性能单层课表网格 Layout：
 * 1. 使用单一 drawBehind 绘制全周参考线与今日列高亮（告别 84 个 Box border 修饰符）；
 * 2. 使用单一 pointerInput 捕获空白格点击（告别 70 个独立 clickable 节点）；
 * 3. 仅组合当周实际存在的课程卡片并按 (dayOfWeek, startSection..endSection) 精确测量定位。
 */
@Composable
private fun ScheduleWeekCanvasGrid(
    sectionCount: Int,
    slotHeight: Dp,
    weekCourses: List<CourseItem>,
    todayColumn: Int,
    selectedColumn: Int,
    gridLineColor: Color,
    todayHighlightColor: Color,
    onEmptySlotTap: (dayOfWeek: Int, startSection: Int) -> Unit,
    onEditCourse: (CourseItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current

    // 过滤被同天更早开始课程覆盖的冲突子项，确保同一时间格只渲染主课程块
    val resolvedCourses = remember(weekCourses, sectionCount) {
        val result = mutableListOf<CourseItem>()
        for (day in 1..7) {
            val dayList = weekCourses
                .filter { it.dayOfWeek == day }
                .sortedWith(compareBy<CourseItem> { it.startSection }.thenByDescending { it.endSection })
            var cursor = 1
            for (c in dayList) {
                val start = c.startSection.coerceIn(1, sectionCount)
                val end = c.endSection.coerceIn(start, sectionCount)
                if (start >= cursor) {
                    result.add(c.copy(startSection = start, endSection = end))
                    cursor = end + 1
                }
            }
        }
        result
    }

    // 选中列丝滑横向滑移微光高亮（激活之前未使用的 selectedColumn 参数）
    val animatedSelectedCol by animateFloatAsState(
        targetValue = (selectedColumn.coerceIn(1, 7) - 1).toFloat(),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
        label = "SelectedColumnHighlight"
    )
    val selectedColumnColor = MaterialTheme.colorScheme.primary.copy(
        alpha = if (visuals.isDark) 0.045f else 0.030f
    )

    Layout(
        modifier = modifier
            .fillMaxWidth()
            .height(slotHeight * sectionCount)
            .drawBehind {
                val colWidth = size.width / 7f
                val rowHeight = size.height / sectionCount

                // 0. 绘制选中列平滑跟随微光
                if (selectedColumn in 1..7 && selectedColumn != todayColumn) {
                    drawRect(
                        color = selectedColumnColor,
                        topLeft = Offset(animatedSelectedCol * colWidth, 0f),
                        size = Size(colWidth, size.height)
                    )
                }

                // 1. 绘制今日列微光背景
                if (todayColumn in 1..7) {
                    drawRect(
                        color = todayHighlightColor,
                        topLeft = Offset((todayColumn - 1) * colWidth, 0f),
                        size = Size(colWidth, size.height)
                    )
                }

                // 2. 绘制横向节次极细分割线
                val strokePx = 0.5.dp.toPx()
                for (r in 1..sectionCount) {
                    val y = r * rowHeight
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = strokePx
                    )
                }

                // 3. 绘制纵向星期极细分割线
                for (c in 0..7) {
                    val x = c * colWidth
                    drawLine(
                        color = gridLineColor.copy(alpha = gridLineColor.alpha * 0.65f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = strokePx
                    )
                }
            }
            .pointerInput(sectionCount, onEmptySlotTap) {
                detectTapGestures { offset ->
                    val day = ((offset.x / size.width) * 7f).toInt().coerceIn(0, 6) + 1
                    val sec = ((offset.y / size.height) * sectionCount).toInt().coerceIn(0, sectionCount - 1) + 1
                    onEmptySlotTap(day, sec)
                }
            },
        content = {
            resolvedCourses.forEach { course ->
                key(course.id, course.dayOfWeek, course.startSection, course.endSection) {
                    val bgColor = visuals.trackBackground(course.trackColorIndex)
                    val accentColor = visuals.trackAccent(course.trackColorIndex)
                    AnimatedCourseCell(
                        course = course,
                        bgColor = bgColor,
                        accentColor = accentColor,
                        onClick = { onEditCourse(course) }
                    )
                }
            }
        }
    ) { measurables, constraints ->
        val totalWidth = constraints.maxWidth
        val totalHeight = (slotHeight * sectionCount).roundToPx()
        val colWidth = totalWidth / 7f
        val rowHeight = totalHeight.toFloat() / sectionCount

        val placeables = measurables.mapIndexed { index, measurable ->
            val course = resolvedCourses[index]
            val span = (course.endSection - course.startSection + 1).coerceAtLeast(1)
            val cellWidth = colWidth.roundToInt().coerceAtLeast(1)
            val cellHeight = (span * rowHeight).roundToInt().coerceAtLeast(1)
            measurable.measure(Constraints.fixed(cellWidth, cellHeight))
        }

        layout(totalWidth, totalHeight) {
            placeables.forEachIndexed { index, placeable ->
                val course = resolvedCourses[index]
                val x = ((course.dayOfWeek - 1) * colWidth).roundToInt()
                val y = ((course.startSection - 1) * rowHeight).roundToInt()
                placeable.placeRelative(x, y)
            }
        }
    }
}

/**
 * 现代编辑部风格课程卡片（Apple Calendar / Notion Calendar 设计语言）：
 * - 柔和色调底面 + 左侧 3.dp 垂直高饱和指示色条（Accent Bar）；
 * - 摒弃浮夸粗笨的 1.dp 霓虹外框，文字对比度清晰锐利；
 * - 650f 高刚度微缩弹簧实现指尖零延迟跟手按压反馈。
 */
@Composable
private fun AnimatedCourseCell(
    course: CourseItem,
    bgColor: Color,
    accentColor: Color,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val enterProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 560f)
        )
    }
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = 650f
        ),
        label = "CourseCellPressScale"
    )
    val scale = pressScale * (0.94f + 0.06f * enterProgress.value)

    val span = (course.endSection - course.startSection + 1).coerceAtLeast(1)
    val cornerRadius = if (visuals.isGlass) 10.dp else 8.dp
    val cellShape = RoundedCornerShape(cornerRadius)

    val titleColor = if (visuals.isDark) {
        MaterialTheme.colorScheme.onSurface
    } else {
        accentColor
    }

    val roomClean = course.room.removePrefix("@").trim()
    val roomDisplay = when {
        roomClean.isBlank() -> ""
        roomClean == "待定教室" -> "待定教室"
        else -> "@$roomClean"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 1.2.dp, vertical = 1.5.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = enterProgress.value.coerceIn(0f, 1f)
            }
            .clip(cellShape)
            .drawWithCache {
                val h = size.height
                val barWidth = 2.2.dp.toPx()
                val barMarginY = 5.dp.toPx()
                val barX = 2.dp.toPx()

                val fillBrush = if (visuals.isGlass) {
                    Brush.verticalGradient(
                        listOf(
                            bgColor.copy(alpha = if (visuals.isDark) 0.78f else 0.90f),
                            bgColor.copy(alpha = if (visuals.isDark) 0.56f else 0.74f)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(bgColor, bgColor)
                    )
                }

                onDrawBehind {
                    drawRect(brush = fillBrush)
                    // 左侧标志性圆角色轨条
                    if (h > barMarginY * 2 + 4f) {
                        drawRoundRect(
                            color = accentColor,
                            topLeft = Offset(barX, barMarginY),
                            size = Size(barWidth, h - barMarginY * 2),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    }
                }
            }
            .border(
                width = 0.6.dp,
                color = accentColor.copy(alpha = if (visuals.isGlass) 0.42f else 0.22f),
                shape = cellShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(start = 5.8.dp, end = 2.dp, top = 4.5.dp, bottom = 4.5.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = if (span >= 3) Arrangement.SpaceBetween else Arrangement.Top
        ) {
            // 顶部主信息区：课程名紧接 @教室（避免 3~4 节长课中间出现巨大空白断层，且每行稳容 3 个汉字）
            Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                Text(
                    text = course.name,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 12.2.sp,
                    color = titleColor,
                    maxLines = when {
                        span >= 4 -> 5
                        span == 3 -> 4
                        span == 2 -> 4
                        else -> 2
                    },
                    overflow = TextOverflow.Ellipsis
                )

                if (roomDisplay.isNotBlank() && span >= 2) {
                    Text(
                        text = roomDisplay,
                        fontSize = 9.sp,
                        lineHeight = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor.copy(alpha = if (visuals.isDark) 0.92f else 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 底部长课专属信息区（span >= 3 时展示教师与连排节次胶囊，直观区分 3 节/4 节加长课）
            if (span >= 3) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (course.teacher.isNotBlank()) {
                        Text(
                            text = course.teacher,
                            fontSize = 8.5.sp,
                            lineHeight = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = visuals.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = accentColor.copy(alpha = if (visuals.isDark) 0.22f else 0.13f)
                    ) {
                        Text(
                            text = "${course.startSection}-${course.endSection}节·${span}节",
                            fontSize = 7.8.sp,
                            lineHeight = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = titleColor,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 3.5.dp, vertical = 1.5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MinimalLyricTickerBar(
    lyricQuote: LyricQuote,
    onNextLyric: () -> Unit,
    onOpenThemeCabinet: () -> Unit = {}
) {
    val visuals = LocalClassTrackVisuals.current

    ClassTrackSubSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        classicColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        onClick = onNextLyric
    ) {
        // 仅对左侧歌词与歌名执行滚动切换，右侧「主题」按钮锚定不动避免误跟随抖动
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = lyricQuote,
                transitionSpec = {
                    (slideInVertically(
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
                        initialOffsetY = { it }
                    ) + fadeIn(tween(150))) togetherWith
                        (slideOutVertically(
                            animationSpec = tween(120),
                            targetOffsetY = { -it }
                        ) + fadeOut(tween(100)))
                },
                modifier = Modifier.weight(1f),
                label = "LyricRollTransition"
            ) { quote ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            text = quote.japaneseLyric,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = quote.songTitle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                modifier = Modifier.pressScaleClickable(
                    pressedScale = 0.92f,
                    clipShape = RoundedCornerShape(10.dp),
                    onClick = onOpenThemeCabinet
                ),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                ) {
                    VinylRecordDisc(
                        primaryColor = MaterialTheme.colorScheme.primary,
                        secondaryColor = MaterialTheme.colorScheme.secondary,
                        size = 11.dp,
                        spinning = false
                    )
                    Text(
                        text = "主题",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
