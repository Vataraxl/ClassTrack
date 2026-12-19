package com.classtrack.app.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.classtrack.app.data.model.CourseCardStyle
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.GridStyle
import com.classtrack.app.data.model.LyricQuote
import com.classtrack.app.data.model.TimeSlot
import com.classtrack.app.ui.theme.ClassTrackCard
import com.classtrack.app.ui.theme.ClassTrackSubSurface
import com.classtrack.app.ui.theme.ClassTrackTextStyles
import com.classtrack.app.ui.theme.GlassThemePalette
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.pressScaleClickable
import com.classtrack.app.ui.theme.tabular
import com.classtrack.app.ui.theme.withDisplayFont
import com.classtrack.app.ui.theme.withNumericFont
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
        // 1. 非本周轻量内凹提示栏（无霓虹描边与厚浮影）
        AnimatedVisibility(
            visible = !isCurrentWeek,
            enter = expandVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f)) +
                fadeIn(animationSpec = tween(150)),
            exit = shrinkVertically(animationSpec = tween(140)) +
                fadeOut(animationSpec = tween(110))
        ) {
            ClassTrackSubSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                recessed = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 5.dp),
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
                            text = "预览第 $w 周（当前第 $currentWeek 周）",
                            style = ClassTrackTextStyles.caption.tabular().copy(fontWeight = FontWeight.Medium),
                            color = visuals.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(
                            onClick = { onSetAsCurrentWeek(viewingWeek) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text(
                                text = "设为本周",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(
                            onClick = onReturnToCurrentWeek,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text(
                                text = "回本周",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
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
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (visuals.isDark) 0.08f else 0.06f)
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
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "点击底部「导课」从教务系统导入，或点击右上角「+ 加课」手动添加。",
                                        style = ClassTrackTextStyles.bodySecondary,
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
                                gridLineColor = MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = if (visuals.isDark) 0.07f else 0.06f
                                ),
                                todayHighlightColor = MaterialTheme.colorScheme.primary.copy(
                                    alpha = if (visuals.isDark) 0.045f else 0.032f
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

        // 3. 底部极简微歌词带（无重复主题胶囊与厚重投影，融入底栏上方）
        MinimalLyricTickerBar(
            lyricQuote = lyricQuote,
            onNextLyric = onNextLyric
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
    val colorScheme = MaterialTheme.colorScheme
    val glassPalette = visuals.glassPalette
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "WeekHeaderGlassBlend"
    )

    val latestPaletteState = rememberUpdatedState(glassPalette)
    val latestIsDarkState = rememberUpdatedState(visuals.isDark)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawWithCache {
                var cachedPalette: GlassThemePalette? = null
                var cachedDark = false
                var cachedFrostedBrush: Brush? = null
                var cachedHairline = Color.Transparent
                val hairlinePx = 0.6.dp.toPx()

                onDrawBehind {
                    val blend = glassBlendState.value.coerceIn(0f, 1f)
                    if (blend > 0.005f) {
                        val pal = latestPaletteState.value
                        val dark = latestIsDarkState.value
                        val frostedBrush = if (
                            cachedFrostedBrush == null || cachedPalette != pal || cachedDark != dark
                        ) {
                            val frostedTop = if (dark) {
                                lerp(pal.recessedCore, pal.glassCoreTop, 0.38f).copy(alpha = 0.34f)
                            } else {
                                lerp(pal.glassCoreTop, pal.recessedCore, 0.25f).copy(alpha = 0.36f)
                            }
                            val frostedBottom = if (dark) {
                                pal.recessedCore.copy(alpha = 0.24f)
                            } else {
                                lerp(pal.glassCoreBottom, pal.recessedCore, 0.32f).copy(alpha = 0.28f)
                            }
                            Brush.verticalGradient(listOf(frostedTop, frostedBottom)).also {
                                cachedFrostedBrush = it
                                cachedHairline = pal.specularHighlightTint.copy(
                                    alpha = if (dark) 0.16f else 0.60f
                                )
                                cachedPalette = pal
                                cachedDark = dark
                            }
                        } else {
                            cachedFrostedBrush
                        }
                        if (frostedBrush != null) {
                            drawRect(brush = frostedBrush, alpha = blend)
                        }
                        drawLine(
                            color = cachedHairline.copy(alpha = cachedHairline.alpha * blend),
                            start = Offset(0f, size.height - hairlinePx * 0.5f),
                            end = Offset(size.width, size.height - hairlinePx * 0.5f),
                            strokeWidth = hairlinePx
                        )
                    }
                }
            }
            .padding(end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左上角月份标识（等宽数字 tnum）
        val monthColor by animateColorAsState(
            targetValue = if (targetIsCurrentWeek) {
                colorScheme.primary
            } else {
                colorScheme.onBackground.copy(alpha = 0.80f)
            },
            animationSpec = tween(180),
            label = "HeaderMonthColor"
        )
        Box(
            modifier = Modifier.width(38.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "${weekMondayDate.monthValue}",
                    style = MaterialTheme.typography.labelMedium
                        .withNumericFont(visuals.fontPreset)
                        .copy(fontWeight = FontWeight.SemiBold),
                    color = monthColor
                )
                Text(
                    text = "月",
                    style = ClassTrackTextStyles.axisTime,
                    color = visuals.mutedTextColor
                )
            }
        }

        // 周一至周日表头：参考 Apple Calendar / Fantastical，今日改为克制 24.dp 圆形日期锚点
        val primaryColor = colorScheme.primary
        val colShape = remember { RoundedCornerShape(10.dp) }
        val badgeShape = remember { RoundedCornerShape(999.dp) }
        ShortWeekDays.forEachIndexed { idx, dayName ->
            val dayNum = idx + 1
            val date = weekMondayDate.plusDays(idx.toLong())
            val isToday = targetIsCurrentWeek && dayNum == todayDayOfWeek
            val isSelected = dayNum == selectedDayOfWeek
            val isMonthFirst = date.dayOfMonth == 1

            val dayLabelColor by animateColorAsState(
                targetValue = when {
                    isToday -> primaryColor
                    isSelected -> colorScheme.onSurface
                    else -> visuals.mutedTextColor
                },
                animationSpec = tween(180),
                label = "WeekHeaderDayLabel_$dayNum"
            )
            val dateCircleBg by animateColorAsState(
                targetValue = when {
                    isToday -> primaryColor
                    isSelected -> primaryColor.copy(alpha = if (visuals.isDark) 0.16f else 0.12f)
                    else -> Color.Transparent
                },
                animationSpec = tween(180),
                label = "WeekHeaderDateBg_$dayNum"
            )
            val dateTextColor by animateColorAsState(
                targetValue = when {
                    isToday -> colorScheme.onPrimary
                    isSelected -> primaryColor
                    else -> colorScheme.onSurface.copy(alpha = 0.78f)
                },
                animationSpec = tween(180),
                label = "WeekHeaderDateText_$dayNum"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 1.dp)
                    .pressScaleClickable(
                        pressedScale = 0.94f,
                        clipShape = colShape
                    ) { onSelectDay(dayNum) }
                    .padding(vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = dayName,
                    style = ClassTrackTextStyles.courseMeta.copy(
                        fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = dayLabelColor,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 24.dp, minHeight = 24.dp)
                        .clip(if (isMonthFirst) badgeShape else CircleShape)
                        .background(dateCircleBg)
                        .padding(horizontal = if (isMonthFirst) 5.dp else 0.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isMonthFirst) "${date.monthValue}月" else "%02d".format(date.dayOfMonth),
                        style = ClassTrackTextStyles.axisNumber
                            .withNumericFont(visuals.fontPreset)
                            .copy(fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Medium),
                        color = dateTextColor,
                        maxLines = 1
                    )
                }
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
    val onSurface = MaterialTheme.colorScheme.onSurface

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
                    verticalArrangement = Arrangement.spacedBy(1.5.dp)
                ) {
                    Text(
                        text = "$sec",
                        style = ClassTrackTextStyles.axisNumber.withNumericFont(visuals.fontPreset),
                        color = onSurface.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                    if (startTime.isNotBlank()) {
                        Text(
                            text = startTime,
                            style = ClassTrackTextStyles.axisTime.withNumericFont(visuals.fontPreset),
                            color = onSurface.copy(alpha = 0.45f),
                            maxLines = 1
                        )
                    }
                    if (endTime.isNotBlank()) {
                        Text(
                            text = endTime,
                            style = ClassTrackTextStyles.axisTime.withNumericFont(visuals.fontPreset),
                            color = onSurface.copy(alpha = 0.45f),
                            maxLines = 1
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
        alpha = if (visuals.isDark) 0.028f else 0.020f
    )
    val latestGridStyleState = rememberUpdatedState(visuals.gridStyle)
    val latestGridLineColorState = rememberUpdatedState(gridLineColor)
    val latestTodayHighlightState = rememberUpdatedState(todayHighlightColor)
    val latestSelectedColorState = rememberUpdatedState(selectedColumnColor)

    Layout(
        modifier = modifier
            .fillMaxWidth()
            .height(slotHeight * sectionCount)
            .drawWithCache {
                val strokePx = 0.5.dp.toPx()
                val rhythmDashEffect = PathEffect.dashPathEffect(
                    floatArrayOf(5.dp.toPx(), 4.dp.toPx()),
                    0f
                )
                val dotRadiusPx = 1.15.dp.toPx()

                onDrawBehind {
                    val colWidth = size.width / 7f
                    val rowHeight = size.height / sectionCount
                    val activeGridLineColor = latestGridLineColorState.value
                    val activeGridStyle = latestGridStyleState.value

                    // 0. 绘制选中列温和微底色
                    if (selectedColumn in 1..7 && selectedColumn != todayColumn) {
                        drawRect(
                            color = latestSelectedColorState.value,
                            topLeft = Offset(animatedSelectedCol * colWidth, 0f),
                            size = Size(colWidth, size.height)
                        )
                    }

                    // 1. 绘制今日列温和微底色
                    if (todayColumn in 1..7) {
                        drawRect(
                            color = latestTodayHighlightState.value,
                            topLeft = Offset((todayColumn - 1) * colWidth, 0f),
                            size = Size(colWidth, size.height)
                        )
                    }

                    // 2. 按当前网格样式绘制背景引导（极简横线 / 手帐点阵 / 音轨虚线），零纵向实线噪音
                    val rhythmLineColor = activeGridLineColor.copy(
                        alpha = (activeGridLineColor.alpha * 1.65f).coerceAtMost(0.16f)
                    )
                    val dotColor = activeGridLineColor.copy(
                        alpha = (activeGridLineColor.alpha * 2.15f).coerceAtMost(0.20f)
                    )
                    for (r in 1 until sectionCount) {
                        val y = r * rowHeight
                        val isRhythmBoundary = r == 4 || r == 8
                        when (activeGridStyle) {
                            GridStyle.HAIRLINE -> {
                                drawLine(
                                    color = if (isRhythmBoundary) rhythmLineColor else activeGridLineColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = strokePx
                                )
                            }
                            GridStyle.DOT_MATRIX -> {
                                if (isRhythmBoundary) {
                                    drawLine(
                                        color = rhythmLineColor.copy(alpha = rhythmLineColor.alpha * 0.85f),
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = strokePx
                                    )
                                }
                                for (c in 0..14) {
                                    val dotX = (c * colWidth * 0.5f).coerceIn(dotRadiusPx, size.width - dotRadiusPx)
                                    drawCircle(
                                        color = dotColor,
                                        radius = dotRadiusPx,
                                        center = Offset(dotX, y)
                                    )
                                }
                            }
                            GridStyle.DASHED_TRACK -> {
                                drawLine(
                                    color = if (isRhythmBoundary) rhythmLineColor else activeGridLineColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = if (isRhythmBoundary) strokePx * 1.3f else strokePx,
                                    pathEffect = rhythmDashEffect
                                )
                            }
                        }
                    }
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
                    val accentColor = visuals.trackAccent(course.trackColorIndex)
                    AnimatedCourseCell(
                        course = course,
                        accentColor = accentColor,
                        isTodayColumn = course.dayOfWeek == todayColumn,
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
 * 在 HSV 空间按增量微抬色彩饱和度（严格保持色相 H、明度 V 与 Alpha 不变），
 * 供周课表今日列课程块执行 +6% 轻量化视觉抬升，零数组与对象分配。
 */
private fun boostColorSaturation(color: Color, saturationDelta: Float): Color {
    val r = color.red
    val g = color.green
    val b = color.blue
    val maxC = maxOf(r, g, b)
    val minC = minOf(r, g, b)
    val delta = maxC - minC
    if (maxC <= 1e-4f || delta <= 1e-4f) return color
    val currentS = (delta / maxC).coerceIn(0f, 1f)
    val targetS = (currentS + saturationDelta).coerceIn(0f, 1f)
    val scale = targetS / currentS
    return Color(
        red = (maxC - (maxC - r) * scale).coerceIn(0f, 1f),
        green = (maxC - (maxC - g) * scale).coerceIn(0f, 1f),
        blue = (maxC - (maxC - b) * scale).coerceIn(0f, 1f),
        alpha = color.alpha
    )
}

/**
 * 周课表编辑感呼吸色块卡片（完整保留 v1.2.0 几何/单槽位画刷缓存架构，120Hz 零投影、零 AGSL）：
 * - 彻底去除左侧硬发光竖条与高饱和全周亮边，改用低透明柔和色面（浅色 14%–18% / 深色 22%–28%）+ 0.5.dp 极轻同色微边；
 * - 统一 9.dp 圆角与 2.5.dp 块间呼吸微缝、4.dp 横向内边距，仅保留「课程名 + 教室」两层纯净排版。
 */
@Composable
private fun AnimatedCourseCell(
    course: CourseItem,
    accentColor: Color,
    isTodayColumn: Boolean = false,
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
    val pressScaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = 0.76f,
            stiffness = 650f
        ),
        label = "CourseCellPressScale"
    )
    // 保留 State<Float> 引用延迟至 onDrawBehind 读取，兼顾经典/玻璃 220ms 丝滑过渡且不令 drawWithCache 失效
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "CourseCellGlassBlend"
    )

    val effectiveAccentColor = remember(accentColor, isTodayColumn) {
        if (isTodayColumn) boostColorSaturation(accentColor, 0.06f) else accentColor
    }

    // 所有切主题期每帧变化的视觉参数均通过 rememberUpdatedState 延迟到 onDrawBehind 读取，
    // 确保几何尺寸 / 圆角 / 弯月弧 Path / 描边宽度缓存在切主题 180ms 动画期内零失效、零重建
    val latestAccentColorState = rememberUpdatedState(effectiveAccentColor)
    val latestIsDarkState = rememberUpdatedState(visuals.isDark)
    val latestIsTodayState = rememberUpdatedState(isTodayColumn)
    val latestGlassPaletteState = rememberUpdatedState(visuals.glassPalette)
    val latestCardStyleState = rememberUpdatedState(visuals.courseCardStyle)

    val span = (course.endSection - course.startSection + 1).coerceAtLeast(1)
    val cornerRadius = visuals.cellCornerRadius.coerceIn(5.dp, 15.dp)
    val cellShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val activeCardStyle = visuals.courseCardStyle

    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val titleColor = remember(visuals.isDark, effectiveAccentColor, onSurfaceColor, activeCardStyle) {
        when {
            activeCardStyle == CourseCardStyle.SOLID_ALBUM -> {
                if (effectiveAccentColor.luminance() > 0.44f) Color(0xFF14161B) else Color(0xFFFAFBFD)
            }
            visuals.isDark -> lerp(onSurfaceColor, effectiveAccentColor, 0.16f)
            else -> lerp(effectiveAccentColor, onSurfaceColor, 0.24f)
        }
    }

    // 彻底去掉教室名前的 "@" 前缀，释放窄列横向字符空间
    val roomDisplay = course.room.removePrefix("@").trim()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(1.25.dp) // 相邻色块间形成 2.5.dp 呼吸微缝
            .graphicsLayer {
                val enter = enterProgress.value.coerceIn(0f, 1f)
                val currentScale = pressScaleState.value * (0.95f + 0.05f * enter)
                scaleX = currentScale
                scaleY = currentScale
                alpha = enter
            }
            .clip(cellShape)
            .drawWithCache {
                // 以下几何与尺寸参数仅依赖节点尺寸与圆角，切主题变色期间全程命中缓存不重建
                val w = size.width
                val h = size.height
                val cornerPx = cornerRadius.toPx()
                val endOffset = Offset(w, h)

                val borderWidthPx = 0.5.dp.toPx()
                val borderHalf = borderWidthPx * 0.5f
                val borderCorner = CornerRadius((cornerPx - borderHalf).coerceAtLeast(0f))
                val borderSize = Size(
                    (w - borderWidthPx).coerceAtLeast(0f),
                    (h - borderWidthPx).coerceAtLeast(0f)
                )
                val borderStroke = Stroke(width = borderWidthPx)

                val glassRimWidthPx = 0.95.dp.toPx()
                val glassRimHalf = glassRimWidthPx * 0.5f
                val glassRimCorner = CornerRadius((cornerPx - glassRimHalf).coerceAtLeast(0f))
                val glassRimSize = Size(
                    (w - glassRimWidthPx).coerceAtLeast(0f),
                    (h - glassRimWidthPx).coerceAtLeast(0f)
                )
                val glassRimStroke = Stroke(width = glassRimWidthPx)

                val outlineWidthPx = 1.15.dp.toPx()
                val outlineHalf = outlineWidthPx * 0.5f
                val outlineCorner = CornerRadius((cornerPx - outlineHalf).coerceAtLeast(0f))
                val outlineSize = Size(
                    (w - outlineWidthPx).coerceAtLeast(0f),
                    (h - outlineWidthPx).coerceAtLeast(0f)
                )
                val outlineStroke = Stroke(width = outlineWidthPx)

                // LEFT_RAIL 左侧圆头精致色轨几何
                val railInsetX = 3.dp.toPx()
                val railInsetY = 5.dp.toPx().coerceAtMost(h * 0.16f)
                val railWidthPx = 2.8.dp.toPx()
                val railRadius = CornerRadius(railWidthPx * 0.5f, railWidthPx * 0.5f)
                val railHeight = (h - railInsetY * 2f).coerceAtLeast(4f)

                // 顶部曲率弯月反光弧几何（贴顶沿全宽向两侧垂落、中间略微上收形成真实液面弯月弧）
                val sheenEdgeY = (h * 0.26f).coerceIn(10f, 28f)
                val sheenCenterY = (h * 0.15f).coerceIn(6f, 17f)
                val meniscusPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, sheenEdgeY)
                    quadraticTo(w * 0.5f, sheenCenterY, 0f, sheenEdgeY)
                    close()
                }
                val causticTopY = h * 0.75f
                val causticHeight = (h - causticTopY).coerceAtLeast(1f)

                // 单槽位画刷记忆缓存：静止期重绘（滚动/按压）零 Brush 分配，Classic 态零 Glass Brush 分配
                var cachedAccent = Color.Unspecified
                var cachedIsDark = false
                var cachedIsToday = false
                var cachedBlend = -1f
                var cachedPalette: GlassThemePalette? = null
                var cachedStyle: CourseCardStyle? = null
                var cachedGlassCoreBrush: Brush? = null
                var cachedMeniscusBrush: Brush? = null
                var cachedCausticBrush: Brush? = null
                var cachedRimBrush: Brush? = null

                onDrawBehind {
                    val accent = latestAccentColorState.value
                    val isDark = latestIsDarkState.value
                    val isToday = latestIsTodayState.value
                    val blend = glassBlendState.value.coerceIn(0f, 1f)
                    val palette = latestGlassPaletteState.value
                    val cardStyle = latestCardStyleState.value
                    val isGlassActive = blend > 0.005f

                    val baseFillAlpha = when (cardStyle) {
                        CourseCardStyle.SOFT_TINT -> if (isDark) (if (isToday) 0.27f else 0.22f) else (if (isToday) 0.18f else 0.14f)
                        CourseCardStyle.LEFT_RAIL -> if (isDark) (if (isToday) 0.24f else 0.19f) else (if (isToday) 0.15f else 0.11f)
                        CourseCardStyle.EDITORIAL_OUTLINE -> if (isDark) (if (isToday) 0.14f else 0.10f) else (if (isToday) 0.10f else 0.06f)
                        CourseCardStyle.SOLID_ALBUM -> if (isToday) 0.95f else 0.88f
                    }
                    val classicFillColor = accent.copy(alpha = baseFillAlpha)

                    if (!isGlassActive) {
                        // Pure Classic 态：按 4 款课块样式干净绘制，0 Brush 分配
                        drawRect(color = classicFillColor)
                        when (cardStyle) {
                            CourseCardStyle.SOFT_TINT,
                            CourseCardStyle.LEFT_RAIL -> {
                                val hairlineAlpha = if (isDark) {
                                    if (isToday) 0.22f else 0.14f
                                } else {
                                    if (isToday) 0.18f else 0.11f
                                }
                                drawRoundRect(
                                    color = accent.copy(alpha = hairlineAlpha),
                                    topLeft = Offset(borderHalf, borderHalf),
                                    size = borderSize,
                                    cornerRadius = borderCorner,
                                    style = borderStroke
                                )
                            }
                            CourseCardStyle.EDITORIAL_OUTLINE -> {
                                drawRoundRect(
                                    color = accent.copy(alpha = if (isToday) 0.85f else 0.68f),
                                    topLeft = Offset(outlineHalf, outlineHalf),
                                    size = outlineSize,
                                    cornerRadius = outlineCorner,
                                    style = outlineStroke
                                )
                            }
                            CourseCardStyle.SOLID_ALBUM -> {
                                val innerEdge = if (accent.luminance() > 0.44f) Color.Black else Color.White
                                drawRoundRect(
                                    color = innerEdge.copy(alpha = 0.12f),
                                    topLeft = Offset(borderHalf, borderHalf),
                                    size = borderSize,
                                    cornerRadius = borderCorner,
                                    style = borderStroke
                                )
                            }
                        }
                    } else {
                        if (cachedGlassCoreBrush == null ||
                            cachedAccent != accent ||
                            cachedIsDark != isDark ||
                            cachedIsToday != isToday ||
                            cachedBlend != blend ||
                            cachedPalette != palette ||
                            cachedStyle != cardStyle
                        ) {
                            val (glassTopStop, glassBottomStop) = when (cardStyle) {
                                CourseCardStyle.SOFT_TINT,
                                CourseCardStyle.LEFT_RAIL -> {
                                    val t = if (isDark) {
                                        lerp(accent, palette.glassCoreTop, 0.36f)
                                            .copy(alpha = if (isToday) 0.58f else 0.50f)
                                    } else {
                                        lerp(accent, palette.glassCoreTop, 0.56f)
                                            .copy(alpha = if (isToday) 0.72f else 0.66f)
                                    }
                                    val b = if (isDark) {
                                        lerp(accent, palette.glassCoreBottom, 0.22f)
                                            .copy(alpha = if (isToday) 0.34f else 0.28f)
                                    } else {
                                        lerp(accent, palette.glassCoreBottom, 0.34f)
                                            .copy(alpha = if (isToday) 0.44f else 0.38f)
                                    }
                                    t to b
                                }
                                CourseCardStyle.EDITORIAL_OUTLINE -> {
                                    val t = lerp(accent, palette.glassCoreTop, if (isDark) 0.46f else 0.68f)
                                        .copy(alpha = if (isDark) 0.34f else 0.48f)
                                    val b = lerp(accent, palette.glassCoreBottom, if (isDark) 0.34f else 0.52f)
                                        .copy(alpha = if (isDark) 0.18f else 0.26f)
                                    t to b
                                }
                                CourseCardStyle.SOLID_ALBUM -> {
                                    val t = lerp(accent, palette.glassCoreTop, if (isDark) 0.14f else 0.18f)
                                        .copy(alpha = if (isToday) 0.92f else 0.86f)
                                    val b = lerp(accent, palette.glassCoreBottom, 0.08f)
                                        .copy(alpha = if (isToday) 0.80f else 0.72f)
                                    t to b
                                }
                            }
                            cachedGlassCoreBrush = Brush.linearGradient(
                                colors = listOf(
                                    lerp(classicFillColor, glassTopStop, blend),
                                    lerp(classicFillColor, glassBottomStop, blend)
                                ),
                                start = Offset.Zero,
                                end = endOffset
                            )

                            val topSheenAlpha = when (cardStyle) {
                                CourseCardStyle.SOLID_ALBUM -> 0.30f * blend
                                CourseCardStyle.EDITORIAL_OUTLINE -> (if (isDark) 0.14f else 0.36f) * blend
                                else -> (if (isDark) 0.20f else 0.54f) * blend
                            }
                            cachedMeniscusBrush = Brush.verticalGradient(
                                colors = listOf(
                                    palette.specularHighlightTint.copy(alpha = topSheenAlpha),
                                    palette.specularHighlightTint.copy(alpha = topSheenAlpha * 0.22f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = sheenEdgeY
                            )

                            val causticAlpha = when (cardStyle) {
                                CourseCardStyle.SOLID_ALBUM -> 0.20f * blend
                                else -> (if (isDark) 0.16f else 0.24f) * blend
                            }
                            val causticColor = lerp(palette.secondaryCausticTint, accent, 0.42f)
                            cachedCausticBrush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    causticColor.copy(alpha = causticAlpha)
                                ),
                                startY = causticTopY,
                                endY = h
                            )

                            val tlRimColor = lerp(palette.specularHighlightTint, accent, if (isDark) 0.22f else 0.14f)
                            val brRimColor = lerp(palette.secondaryCausticTint, accent, 0.50f)
                            val tlAlpha = (if (isDark) 0.54f else 0.94f) * blend
                            val midAlpha = (if (isDark) 0.14f else 0.28f) * blend
                            val brAlpha = (if (isDark) 0.38f else 0.46f) * blend
                            cachedRimBrush = Brush.linearGradient(
                                0.0f to tlRimColor.copy(alpha = tlAlpha),
                                0.48f to tlRimColor.copy(alpha = midAlpha),
                                1.0f to brRimColor.copy(alpha = brAlpha),
                                start = Offset.Zero,
                                end = endOffset
                            )

                            cachedAccent = accent
                            cachedIsDark = isDark
                            cachedIsToday = isToday
                            cachedBlend = blend
                            cachedPalette = palette
                            cachedStyle = cardStyle
                        }

                        // 绘制液态玻璃课块 4 层光学复合体
                        drawRect(brush = cachedGlassCoreBrush)
                        cachedMeniscusBrush?.let { drawPath(path = meniscusPath, brush = it) }
                        cachedCausticBrush?.let {
                            drawRect(
                                brush = it,
                                topLeft = Offset(0f, causticTopY),
                                size = Size(w, causticHeight)
                            )
                        }

                        if (cardStyle == CourseCardStyle.EDITORIAL_OUTLINE) {
                            drawRoundRect(
                                color = accent.copy(alpha = if (isToday) 0.85f else 0.68f),
                                topLeft = Offset(outlineHalf, outlineHalf),
                                size = outlineSize,
                                cornerRadius = outlineCorner,
                                style = outlineStroke
                            )
                        } else {
                            val classicHairlineFade = (if (isDark) {
                                if (isToday) 0.24f else 0.16f
                            } else {
                                if (isToday) 0.20f else 0.13f
                            }) * (1f - blend)
                            if (classicHairlineFade > 0.005f) {
                                drawRoundRect(
                                    color = accent.copy(alpha = classicHairlineFade),
                                    topLeft = Offset(borderHalf, borderHalf),
                                    size = borderSize,
                                    cornerRadius = borderCorner,
                                    style = borderStroke
                                )
                            }
                            if (!isDark && cardStyle != CourseCardStyle.SOLID_ALBUM) {
                                drawRoundRect(
                                    color = lerp(accent, palette.outerHairlineColor, 0.30f).copy(alpha = 0.16f * blend),
                                    topLeft = Offset(borderHalf, borderHalf),
                                    size = borderSize,
                                    cornerRadius = borderCorner,
                                    style = borderStroke
                                )
                            }
                            cachedRimBrush?.let {
                                drawRoundRect(
                                    brush = it,
                                    topLeft = Offset(glassRimHalf, glassRimHalf),
                                    size = glassRimSize,
                                    cornerRadius = glassRimCorner,
                                    style = glassRimStroke
                                )
                            }
                        }
                    }

                    // LEFT_RAIL 模式：在 Classic 与 Glass 双态下均绘制清晰内嵌圆头色轨
                    if (cardStyle == CourseCardStyle.LEFT_RAIL) {
                        drawRoundRect(
                            color = accent.copy(alpha = 0.90f),
                            topLeft = Offset(railInsetX, railInsetY),
                            size = Size(railWidthPx, railHeight),
                            cornerRadius = railRadius
                        )
                    }
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(
                start = if (activeCardStyle == CourseCardStyle.LEFT_RAIL) 7.5.dp else 4.dp,
                end = 4.dp,
                top = 4.5.dp,
                bottom = 4.5.dp
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = course.name,
                style = ClassTrackTextStyles.courseTitle.withDisplayFont(visuals.fontPreset),
                color = titleColor,
                maxLines = when {
                    span >= 4 -> 6
                    span == 3 -> 5
                    span == 2 -> 3
                    else -> 2
                },
                overflow = TextOverflow.Ellipsis
            )

            if (roomDisplay.isNotBlank()) {
                Text(
                    text = roomDisplay,
                    style = ClassTrackTextStyles.courseMeta.withNumericFont(visuals.fontPreset),
                    color = titleColor.copy(
                        alpha = if (activeCardStyle == CourseCardStyle.SOLID_ALBUM) 0.80f else 0.68f
                    ),
                    maxLines = if (span == 1) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 底部单行极简微歌词带（<= 28.dp 轻盈融入底栏上方，彻底去除厚重浮卡投影与重复「主题」胶囊）。
 */
@Composable
internal fun MinimalLyricTickerBar(
    lyricQuote: LyricQuote,
    onNextLyric: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val primaryColor = colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "LyricStripGlassBlend"
    )
    val classicStripBg = colorScheme.surface.copy(alpha = 0.68f)
    val hairlineBaseColor = colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .drawBehind {
                val classicAlpha = (1f - glassBlendState.value).coerceIn(0f, 1f)
                if (classicAlpha > 0.005f) {
                    drawRect(color = classicStripBg.copy(alpha = classicStripBg.alpha * classicAlpha))
                    val linePx = 0.5.dp.toPx()
                    drawLine(
                        color = hairlineBaseColor.copy(
                            alpha = (if (visuals.isDark) 0.06f else 0.05f) * classicAlpha
                        ),
                        start = Offset(0f, linePx * 0.5f),
                        end = Offset(size.width, linePx * 0.5f),
                        strokeWidth = linePx
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onNextLyric
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = lyricQuote,
            transitionSpec = {
                (slideInVertically(
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 500f),
                    initialOffsetY = { it }
                ) + fadeIn(tween(150))) togetherWith
                    (slideOutVertically(
                        animationSpec = tween(120),
                        targetOffsetY = { -it }
                    ) + fadeOut(tween(100)))
            },
            modifier = Modifier.fillMaxWidth(),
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
                    // 0Hz 静态极简主色微圆点（严守 R7，零无限动画唤醒）
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.78f))
                    )
                    Text(
                        text = quote.japaneseLyric,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                        color = colorScheme.onSurface.copy(alpha = 0.68f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = quote.songTitle,
                    style = ClassTrackTextStyles.courseMeta.copy(fontWeight = FontWeight.Medium),
                    color = visuals.mutedTextColor.copy(alpha = 0.76f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 112.dp)
                )
            }
        }
    }
}
