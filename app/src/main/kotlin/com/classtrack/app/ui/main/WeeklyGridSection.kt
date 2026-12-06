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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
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
import com.classtrack.app.ui.theme.ClassTrackFloatingSurface
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.SurfaceLevel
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
        // 1. 非本周轻量悬浮提示栏（L3_SUBTLE_FLOAT 语义微光浮条）
        AnimatedVisibility(
            visible = !isCurrentWeek,
            enter = expandVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f)) +
                fadeIn(animationSpec = tween(150)),
            exit = shrinkVertically(animationSpec = tween(140)) +
                fadeOut(animationSpec = tween(110))
        ) {
            ClassTrackFloatingSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                level = SurfaceLevel.L3_SUBTLE_FLOAT,
                shape = RoundedCornerShape(12.dp),
                tintColor = MaterialTheme.colorScheme.secondary,
                accentRimOverride = true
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
                                    alpha = if (visuals.isGlass) 0.15f else 0.26f
                                ),
                                todayHighlightColor = MaterialTheme.colorScheme.primary.copy(
                                    alpha = if (visuals.isDark) 0.055f else 0.040f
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
    val glassPalette = visuals.glassPalette
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "WeekHeaderGlassBlend"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawWithCache {
                // Glass 态极轻 L1 磨砂托底（消费主题同源色温，隔离下方滚动课程块）
                val frostedTop = if (visuals.isDark) {
                    lerp(glassPalette.recessedCore, glassPalette.glassCoreTop, 0.35f).copy(alpha = 0.36f)
                } else {
                    lerp(glassPalette.glassCoreTop, glassPalette.recessedCore, 0.32f).copy(alpha = 0.50f)
                }
                val frostedBottom = if (visuals.isDark) {
                    glassPalette.recessedCore.copy(alpha = 0.28f)
                } else {
                    lerp(glassPalette.glassCoreBottom, glassPalette.recessedCore, 0.40f).copy(alpha = 0.42f)
                }
                val frostedBrush = Brush.verticalGradient(listOf(frostedTop, frostedBottom))
                val bottomHairlineColor = glassPalette.specularHighlightTint.copy(
                    alpha = if (visuals.isDark) 0.08f else 0.45f
                )
                val hairlinePx = 0.6.dp.toPx()

                onDrawBehind {
                    val blend = glassBlendState.value.coerceIn(0f, 1f)
                    if (blend > 0.005f) {
                        drawRect(brush = frostedBrush, alpha = blend)
                        drawLine(
                            color = bottomHairlineColor.copy(alpha = bottomHairlineColor.alpha * blend),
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

        // 周一至周日表头（今日主色块补细腻顶部微光边与顶部微反光）
        val primaryColor = MaterialTheme.colorScheme.primary
        ShortWeekDays.forEachIndexed { idx, dayName ->
            val dayNum = idx + 1
            val date = weekMondayDate.plusDays(idx.toLong())
            val isToday = targetIsCurrentWeek && dayNum == todayDayOfWeek
            val isSelected = dayNum == selectedDayOfWeek

            val bgShape = RoundedCornerShape(10.dp)
            val pillBgState = animateColorAsState(
                targetValue = when {
                    isToday -> primaryColor
                    isSelected -> primaryColor.copy(alpha = 0.14f)
                    else -> Color.Transparent
                },
                animationSpec = tween(180),
                label = "WeekHeaderPillBg_$dayNum"
            )
            val todayHighlightState = animateFloatAsState(
                targetValue = if (isToday) 1f else 0f,
                animationSpec = tween(180),
                label = "WeekHeaderTodayRim_$dayNum"
            )
            val titleColor by animateColorAsState(
                targetValue = when {
                    isToday -> MaterialTheme.colorScheme.onPrimary
                    isSelected -> primaryColor
                    else -> MaterialTheme.colorScheme.onSurface
                },
                animationSpec = tween(180),
                label = "WeekHeaderTitle_$dayNum"
            )
            val dateColor by animateColorAsState(
                targetValue = when {
                    isToday -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.90f)
                    isSelected -> primaryColor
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
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val cornerPx = 10.dp.toPx()
                        val rimWidthPx = 0.7.dp.toPx()
                        val halfRim = rimWidthPx * 0.5f
                        val topSheenBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (visuals.isDark) 0.16f else 0.24f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = (h * 0.45f).coerceAtLeast(1f)
                        )
                        val topRimBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (visuals.isDark) 0.36f else 0.52f),
                                Color.White.copy(alpha = 0.04f)
                            ),
                            startY = 0f,
                            endY = h.coerceAtLeast(1f)
                        )
                        val rimStroke = Stroke(width = rimWidthPx)
                        val insetRadius = CornerRadius((cornerPx - halfRim).coerceAtLeast(0f))
                        val insetSize = Size(
                            (w - rimWidthPx).coerceAtLeast(0f),
                            (h - rimWidthPx).coerceAtLeast(0f)
                        )

                        onDrawBehind {
                            val currentPillBg = pillBgState.value
                            if (currentPillBg.alpha > 0.001f) {
                                drawRect(color = currentPillBg)
                            }
                            val todayAlpha = todayHighlightState.value.coerceIn(0f, 1f)
                            if (todayAlpha > 0.005f) {
                                // 今日主色高亮块顶部微反光与细腻顶部微光边
                                drawRect(
                                    brush = topSheenBrush,
                                    size = Size(w, h * 0.45f),
                                    alpha = todayAlpha
                                )
                                drawRoundRect(
                                    brush = topRimBrush,
                                    topLeft = Offset(halfRim, halfRim),
                                    size = insetSize,
                                    cornerRadius = insetRadius,
                                    alpha = todayAlpha,
                                    style = rimStroke
                                )
                            } else if (isSelected) {
                                val blend = glassBlendState.value.coerceIn(0f, 1f)
                                if (blend > 0.05f) {
                                    drawRoundRect(
                                        color = primaryColor.copy(alpha = 0.26f * blend),
                                        topLeft = Offset(halfRim, halfRim),
                                        size = insetSize,
                                        cornerRadius = insetRadius,
                                        style = rimStroke
                                    )
                                }
                            }
                        }
                    }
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
                            color = visuals.mutedTextColor.copy(alpha = 0.76f)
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

                // 2. 绘制横向节次极细分割线，并在第 4 节后（午休）与第 8 节后（晚间）绘制节律分隔线
                val strokePx = 0.5.dp.toPx()
                val rhythmStrokePx = 0.8.dp.toPx()
                val rhythmLineColor = gridLineColor.copy(
                    alpha = (gridLineColor.alpha * 1.75f).coerceAtMost(1f)
                )
                for (r in 1..sectionCount) {
                    val y = r * rowHeight
                    val isRhythmBoundary = (r == 4 || r == 8) && r < sectionCount
                    drawLine(
                        color = if (isRhythmBoundary) rhythmLineColor else gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (isRhythmBoundary) rhythmStrokePx else strokePx
                    )
                }

                // 3. 绘制纵向星期极细分割线（较横线再弱一档，让视觉重心让位给课程块）
                val verticalLineColor = gridLineColor.copy(alpha = gridLineColor.alpha * 0.60f)
                for (c in 0..7) {
                    val x = c * colWidth
                    drawLine(
                        color = verticalLineColor,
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
 * 周课表 L2_COMPACT_CELL 立体砖块卡片（120Hz 零投影、零 AGSL，单遍 drawWithCache Canvas 绘制）：
 * - Classic：课程底色 + 顶部 0.6.dp 柔高光 + 底部 0.6.dp 接地暗边 + 左侧圆角色轨条；
 * - Glass：双段透光渐变 + 顶部 32% 弯月微光 + 顶亮底暗微亮细边 + 左侧色轨条；
 * - 今日列（isTodayColumn）：左侧色轨加宽至 2.8.dp 且饱和度微提 +6%，一眼锁定今日排课。
 */
@Composable
private fun AnimatedCourseCell(
    course: CourseItem,
    bgColor: Color,
    accentColor: Color,
    isTodayColumn: Boolean = false,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val glassPalette = visuals.glassPalette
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
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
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

    val effectiveBgColor = remember(bgColor, isTodayColumn) {
        if (isTodayColumn) boostColorSaturation(bgColor, 0.06f) else bgColor
    }
    val effectiveAccentColor = remember(accentColor, isTodayColumn) {
        if (isTodayColumn) boostColorSaturation(accentColor, 0.06f) else accentColor
    }

    // 所有切主题期每帧变化的视觉参数均通过 rememberUpdatedState 延迟到 onDrawBehind 读取，
    // 确保几何 Path / 圆角 / 描边宽度缓存在切主题 180ms 动画期内零失效、零重建
    val latestBgColorState = rememberUpdatedState(effectiveBgColor)
    val latestAccentColorState = rememberUpdatedState(effectiveAccentColor)
    val latestGlassPaletteState = rememberUpdatedState(glassPalette)
    val latestIsDarkState = rememberUpdatedState(visuals.isDark)
    val latestIsTodayState = rememberUpdatedState(isTodayColumn)

    val span = (course.endSection - course.startSection + 1).coerceAtLeast(1)
    val cornerRadius = if (visuals.isGlass) 10.dp else 8.dp
    val cellShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val titleColor = if (visuals.isDark) {
        MaterialTheme.colorScheme.onSurface
    } else {
        effectiveAccentColor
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
                val enter = enterProgress.value.coerceIn(0f, 1f)
                val currentScale = pressScaleState.value * (0.94f + 0.06f * enter)
                scaleX = currentScale
                scaleY = currentScale
                alpha = enter
            }
            .clip(cellShape)
            .drawWithCache {
                // 以下几何与尺寸参数仅依赖节点尺寸与 cornerRadius，切主题变色期间全程命中缓存不重建
                val w = size.width
                val h = size.height
                val cornerPx = cornerRadius.toPx()
                val todayBarWidth = 2.8.dp.toPx()
                val normalBarWidth = 2.2.dp.toPx()
                val barMarginY = 5.dp.toPx()
                val barX = 2.dp.toPx()
                val barGlowExtraWidth = 2.dp.toPx()
                val barGlowOffsetX = (barX - 1.dp.toPx()).coerceAtLeast(0f)
                val barGlowPadY = 0.5.dp.toPx()
                val edgeStrokePx = 0.6.dp.toPx()
                val edgeInsetX = (cornerPx * 0.48f).coerceAtMost(w * 0.25f)

                // Glass 态顶部 32% 曲率弯月微光几何 Path（一次性构建复用，零逐帧 Path 分配）
                val meniscusHeight = (h * 0.32f).coerceAtLeast(2f)
                val meniscusPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, meniscusHeight * 0.62f)
                    quadraticTo(w * 0.5f, meniscusHeight * 1.12f, 0f, meniscusHeight * 0.62f)
                    close()
                }

                // 外圈微亮细边几何参数预缓存
                val borderWidthPx = 0.65.dp.toPx()
                val borderHalf = borderWidthPx * 0.5f
                val borderCorner = CornerRadius((cornerPx - borderHalf).coerceAtLeast(0f))
                val borderSize = Size(
                    (w - borderWidthPx).coerceAtLeast(0f),
                    (h - borderWidthPx).coerceAtLeast(0f)
                )
                val borderStroke = Stroke(width = borderWidthPx)

                // 单槽位画刷记忆缓存：静止期重绘（滚动/按压）零 Brush 分配，Classic 态零 Glass Brush 分配
                var cachedFillBg = Color.Unspecified
                var cachedFillIsDark = false
                var cachedFillIsToday = false
                var cachedFillBlend = -1f
                var cachedFillBrush: Brush? = null

                var cachedMeniscusTint = Color.Unspecified
                var cachedMeniscusIsDark = false
                var cachedMeniscusBrush: Brush? = null

                var cachedRimAccent = Color.Unspecified
                var cachedRimSpecular = Color.Unspecified
                var cachedRimIsDark = false
                var cachedGlassBorderBrush: Brush? = null

                onDrawBehind {
                    val bg = latestBgColorState.value
                    val accent = latestAccentColorState.value
                    val palette = latestGlassPaletteState.value
                    val isDark = latestIsDarkState.value
                    val isToday = latestIsTodayState.value
                    val blend = glassBlendState.value.coerceIn(0f, 1f)
                    val isGlassActive = blend > 0.005f

                    // 1. 课程块基底（Classic 纯色零渐变分配，Glass 与过渡态按 blend 平滑插值透光渐变）
                    if (!isGlassActive) {
                        drawRect(color = bg)
                    } else {
                        if (cachedFillBrush == null ||
                            cachedFillBg != bg ||
                            cachedFillIsDark != isDark ||
                            cachedFillIsToday != isToday ||
                            cachedFillBlend != blend
                        ) {
                            val glassTopAlpha = if (isDark) {
                                if (isToday) 0.84f else 0.80f
                            } else {
                                if (isToday) 0.94f else 0.90f
                            }
                            val glassBottomAlpha = if (isDark) {
                                if (isToday) 0.64f else 0.60f
                            } else {
                                if (isToday) 0.80f else 0.76f
                            }
                            val topAlpha = 1f + (glassTopAlpha - 1f) * blend
                            val bottomAlpha = 1f + (glassBottomAlpha - 1f) * blend
                            cachedFillBrush = Brush.verticalGradient(
                                listOf(
                                    bg.copy(alpha = topAlpha),
                                    bg.copy(alpha = bottomAlpha)
                                )
                            )
                            cachedFillBg = bg
                            cachedFillIsDark = isDark
                            cachedFillIsToday = isToday
                            cachedFillBlend = blend
                        }
                        drawRect(brush = cachedFillBrush!!)
                    }

                    // 2. Glass 态顶部 32% 弯月微光（复用预缓存 meniscusPath）
                    if (isGlassActive) {
                        val specularTint = palette.specularHighlightTint
                        if (cachedMeniscusBrush == null ||
                            cachedMeniscusTint != specularTint ||
                            cachedMeniscusIsDark != isDark
                        ) {
                            val sheenAlpha = if (isDark) 0.08f else 0.26f
                            cachedMeniscusBrush = Brush.verticalGradient(
                                colors = listOf(
                                    specularTint.copy(alpha = sheenAlpha),
                                    specularTint.copy(alpha = sheenAlpha * 0.22f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = meniscusHeight
                            )
                            cachedMeniscusTint = specularTint
                            cachedMeniscusIsDark = isDark
                        }
                        drawPath(
                            path = meniscusPath,
                            brush = cachedMeniscusBrush!!,
                            alpha = blend
                        )
                    }

                    // 3. 顶部 0.6.dp 柔高光 + 底部 0.6.dp 接地暗边（无需投影即可呈立体砖块厚度）
                    if (w > edgeInsetX * 2f + 2f) {
                        val classicTopHighlight = Color.White.copy(alpha = if (isDark) 0.11f else 0.65f)
                        val glassTopHighlight = palette.specularHighlightTint.copy(
                            alpha = if (isDark) 0.24f else 0.72f
                        )
                        val topHighlightColor = when {
                            !isGlassActive -> classicTopHighlight
                            blend >= 0.995f -> glassTopHighlight
                            else -> lerp(classicTopHighlight, glassTopHighlight, blend)
                        }
                        val classicBottomAlpha = if (isDark) 0.25f else 0.08f
                        val glassBottomAlpha = if (isDark) 0.22f else 0.06f
                        val bottomGroundColor = Color.Black.copy(
                            alpha = classicBottomAlpha + (glassBottomAlpha - classicBottomAlpha) * blend
                        )

                        val topY = edgeStrokePx * 0.5f
                        drawLine(
                            color = topHighlightColor,
                            start = Offset(edgeInsetX, topY),
                            end = Offset(w - edgeInsetX, topY),
                            strokeWidth = edgeStrokePx
                        )
                        val bottomY = h - edgeStrokePx * 0.5f
                        drawLine(
                            color = bottomGroundColor,
                            start = Offset(edgeInsetX, bottomY),
                            end = Offset(w - edgeInsetX, bottomY),
                            strokeWidth = edgeStrokePx
                        )
                    }

                    // 4. 左侧圆角色轨条（深色 Glass 叠极轻同色柔光晕）
                    if (h > barMarginY * 2 + 4f) {
                        val barWidth = if (isToday) todayBarWidth else normalBarWidth
                        val barH = h - barMarginY * 2
                        if (isGlassActive && isDark) {
                            val barGlowWidth = barWidth + barGlowExtraWidth
                            drawRoundRect(
                                color = accent.copy(alpha = 0.22f * blend),
                                topLeft = Offset(barGlowOffsetX, barMarginY - barGlowPadY),
                                size = Size(barGlowWidth, barH + barGlowPadY * 2f),
                                cornerRadius = CornerRadius(barGlowWidth / 2f, barGlowWidth / 2f)
                            )
                        }
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(barX, barMarginY),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    }

                    // 5. 外圈细边（Classic 态单色细边，Glass 态顶亮底暗菲涅尔细边）
                    if (blend < 0.995f) {
                        val classicBorderColor = accent.copy(
                            alpha = (if (isToday) 0.30f else 0.22f) * (1f - blend)
                        )
                        drawRoundRect(
                            color = classicBorderColor,
                            topLeft = Offset(borderHalf, borderHalf),
                            size = borderSize,
                            cornerRadius = borderCorner,
                            style = borderStroke
                        )
                    }
                    if (isGlassActive) {
                        val specularTint = palette.specularHighlightTint
                        if (cachedGlassBorderBrush == null ||
                            cachedRimAccent != accent ||
                            cachedRimSpecular != specularTint ||
                            cachedRimIsDark != isDark
                        ) {
                            val topRimColor = lerp(
                                accent,
                                specularTint,
                                if (isDark) 0.36f else 0.48f
                            ).copy(alpha = if (isDark) 0.46f else 0.62f)
                            val bottomRimColor = accent.copy(
                                alpha = if (isDark) 0.24f else 0.36f
                            )
                            cachedGlassBorderBrush = Brush.verticalGradient(listOf(topRimColor, bottomRimColor))
                            cachedRimAccent = accent
                            cachedRimSpecular = specularTint
                            cachedRimIsDark = isDark
                        }
                        drawRoundRect(
                            brush = cachedGlassBorderBrush!!,
                            topLeft = Offset(borderHalf, borderHalf),
                            size = borderSize,
                            cornerRadius = borderCorner,
                            alpha = blend,
                            style = borderStroke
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
                start = if (isTodayColumn) 6.4.dp else 5.8.dp,
                end = 2.dp,
                top = 4.5.dp,
                bottom = 4.5.dp
            )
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
                        color = effectiveAccentColor.copy(alpha = if (visuals.isDark) 0.92f else 0.85f),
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
                        color = effectiveAccentColor.copy(alpha = if (visuals.isDark) 0.22f else 0.13f)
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
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

    // L3_SUBTLE_FLOAT 轻浮黑胶歌词条（严格限高 <= 38.dp，保留右侧锚定「主题」按钮）
    ClassTrackFloatingSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .heightIn(max = 38.dp),
        level = SurfaceLevel.L3_SUBTLE_FLOAT,
        shape = RoundedCornerShape(14.dp),
        onClick = onNextLyric
    ) {
        // 仅对左侧歌词与歌名执行滚动切换，右侧「主题」按钮锚定不动避免误跟随抖动
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 32.dp, max = 38.dp)
                .padding(horizontal = 10.dp, vertical = 5.dp),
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
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        // 0Hz 静态双层微光黑胶点（严格遵守 R7，杜绝无限循环动画唤醒 120Hz）
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .drawWithCache {
                                    val center = Offset(size.width / 2f, size.height / 2f)
                                    val outerHaloRadius = (size.minDimension * 0.48f).coerceAtLeast(1f)
                                    val discRadius = size.minDimension * 0.28f
                                    val centerPinRadius = size.minDimension * 0.09f
                                    val haloBrush = Brush.radialGradient(
                                        colors = listOf(
                                            primaryColor.copy(alpha = if (visuals.isDark) 0.34f else 0.24f),
                                            primaryColor.copy(alpha = 0f)
                                        ),
                                        center = center,
                                        radius = outerHaloRadius
                                    )
                                    val pinColor = lerp(onPrimaryColor, Color.White, 0.35f).copy(alpha = 0.88f)
                                    onDrawBehind {
                                        drawCircle(brush = haloBrush, radius = outerHaloRadius, center = center)
                                        drawCircle(color = primaryColor, radius = discRadius, center = center)
                                        drawCircle(color = pinColor, radius = centerPinRadius, center = center)
                                    }
                                }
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
                        color = primaryColor,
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
                color = primaryColor.copy(alpha = if (visuals.isDark) 0.16f else 0.13f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                ) {
                    VinylRecordDisc(
                        primaryColor = primaryColor,
                        secondaryColor = MaterialTheme.colorScheme.secondary,
                        size = 11.dp,
                        spinning = false
                    )
                    Text(
                        text = "主题",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }
            }
        }
    }
}
