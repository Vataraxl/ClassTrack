package com.classtrack.app.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.LyricQuote
import com.classtrack.app.data.model.TimeSlot
import com.classtrack.app.data.model.TrackPlayState
import com.classtrack.app.data.model.WeekParity
import com.classtrack.app.ui.theme.ClassTrackCard
import com.classtrack.app.ui.theme.ClassTrackFloatingSurface
import com.classtrack.app.ui.theme.ClassTrackSubSurface
import com.classtrack.app.ui.theme.LiquidGlassDefaults
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.LocalIsTabActive
import com.classtrack.app.ui.theme.PulsingStatusDot
import com.classtrack.app.ui.theme.SurfaceLevel
import com.classtrack.app.ui.theme.liquidGlassBlendSurface
import com.classtrack.app.ui.theme.liquidGlassElevationShadow
import com.classtrack.app.ui.theme.pressScaleClickable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val DayShortLabels = listOf("一", "二", "三", "四", "五", "六", "日")
private val DayFullLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
private val TimelineTimeColumnWidth = 50.dp
private val TimelineNodeColumnWidth = 20.dp
private val TimelineConnectorOverlap = 5.5.dp

/**
 * 日视图单节/连堂课程展示条目（包含真实起止时刻、状态与前序空闲时长）
 */
internal data class DayCourseEntry(
    val course: CourseItem,
    val startTime: String,
    val endTime: String,
    val playState: TrackPlayState,
    val progressFraction: Float,
    val minutesUntilStartOrEnd: Int,
    val gapMinutesBefore: Int
)

/**
 * 日视图纯计算工具：负责按周次与星期筛选、节次排序、课间空档统计及当前时刻进度计算
 */
internal object DayScheduleHelper {

    const val MIN_GAP_DISPLAY_MINUTES = 45

    fun buildDayEntries(
        courses: List<CourseItem>,
        timeSlots: List<TimeSlot>,
        viewingWeek: Int,
        currentWeek: Int,
        dayOfWeek: Int,
        now: LocalDateTime = LocalDateTime.now()
    ): List<DayCourseEntry> {
        val sortedRaw = courses
            .filter { it.isActiveInWeek(viewingWeek) && it.dayOfWeek == dayOfWeek }
            .sortedWith(compareBy<CourseItem> { it.startSection }.thenByDescending { it.endSection })

        if (sortedRaw.isEmpty()) return emptyList()

        // 过滤与更早开始课程完全重叠的冲突子项
        val filtered = mutableListOf<CourseItem>()
        var cursor = 1
        for (c in sortedRaw) {
            if (c.startSection >= cursor) {
                filtered.add(c)
                cursor = c.endSection + 1
            }
        }

        val slotMap = timeSlots.associateBy { it.section }
        val todayDay = now.dayOfWeek.value
        val isPastDay = viewingWeek < currentWeek || (viewingWeek == currentWeek && dayOfWeek < todayDay)
        val isToday = viewingWeek == currentWeek && dayOfWeek == todayDay
        val nowSeconds = now.hour * 3600 + now.minute * 60 + now.second
        val nowMinutes = now.hour * 60 + now.minute

        var prevEndMinutes: Int? = null

        return filtered.map { course ->
            val startStr = slotMap[course.startSection]?.startTime ?: "08:00"
            val endStr = slotMap[course.endSection]?.endTime ?: "09:35"
            val startMin = parseHhMmMinutes(startStr)
            val endMin = parseHhMmMinutes(endStr).coerceAtLeast(startMin + 1)

            val prevEnd = prevEndMinutes
            val gapBefore = if (prevEnd != null) {
                (startMin - prevEnd).coerceAtLeast(0)
            } else {
                0
            }
            prevEndMinutes = endMin

            val startSec = startMin * 60
            val endSec = endMin * 60

            val (state, progress, remainMin) = when {
                isPastDay -> Triple(TrackPlayState.COMPLETED, 1f, 0)
                !isToday -> Triple(TrackPlayState.UPCOMING, 0f, 0)
                nowSeconds < startSec -> Triple(
                    TrackPlayState.UPCOMING,
                    0f,
                    (startMin - nowMinutes).coerceAtLeast(1)
                )
                nowSeconds in startSec until endSec -> {
                    val frac = ((nowSeconds - startSec).toFloat() / (endSec - startSec).coerceAtLeast(1).toFloat())
                        .coerceIn(0f, 1f)
                    Triple(
                        TrackPlayState.NOW_PLAYING,
                        frac,
                        (endMin - nowMinutes).coerceAtLeast(1)
                    )
                }
                else -> Triple(TrackPlayState.COMPLETED, 1f, 0)
            }

            DayCourseEntry(
                course = course,
                startTime = startStr,
                endTime = endStr,
                playState = state,
                progressFraction = progress,
                minutesUntilStartOrEnd = remainMin,
                gapMinutesBefore = gapBefore
            )
        }
    }

    fun formatGapDuration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "空闲 ${h} 小时 ${m} 分钟"
            h > 0 -> "空闲 ${h} 小时"
            else -> "空闲 ${m} 分钟"
        }
    }

    internal fun parseHhMmMinutes(time: String): Int {
        val parts = time.trim().split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }
}

/**
 * 课表「日视图」主体界面：
 * 支持周内 7 天横向滑屏切换、实时上课/下节课焦点状态栏、纵向时间轴课程卡与课间空档提示。
 */
@Composable
fun DayScheduleSection(
    viewingWeek: Int,
    currentWeek: Int,
    selectedDayOfWeek: Int,
    courses: List<CourseItem>,
    timeSlots: List<TimeSlot>,
    lyricQuote: LyricQuote,
    onNextLyric: () -> Unit,
    onOpenThemeCabinet: () -> Unit = {},
    onSelectDay: (Int) -> Unit,
    onReturnToCurrentWeek: () -> Unit,
    onSetAsCurrentWeek: (Int) -> Unit,
    onReturnToToday: () -> Unit,
    onEditCourse: (CourseItem) -> Unit,
    onAddCourseForDay: (dayOfWeek: Int) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current

    // 每 30 秒自动刷新一次当前时间，保证正在上课的进度条与倒计时无需手动刷新
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            now = LocalDateTime.now()
        }
    }

    val todayDayOfWeek = now.dayOfWeek.value
    val baseMondayDate = remember(now.toLocalDate()) {
        now.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
    val weekOffset = viewingWeek - currentWeek
    val weekMondayDate = remember(baseMondayDate, weekOffset) {
        baseMondayDate.plusWeeks(weekOffset.toLong())
    }
    val isCurrentWeek = viewingWeek == currentWeek
    val isViewingToday = isCurrentWeek && selectedDayOfWeek == todayDayOfWeek

    val currentSelectedDay by rememberUpdatedState(selectedDayOfWeek)
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = (selectedDayOfWeek - 1).coerceIn(0, 6),
        pageCount = { 7 }
    )
    var programmaticTargetPage by remember { mutableStateOf<Int?>(null) }

    // 手势滑动静止后同步选中星期（避免动画中途与状态回写互打造成反复回弹）
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.isScrollInProgress to pagerState.currentPage }
            .collect { (scrolling, currentPage) ->
                if (!scrolling) {
                    val lockedTarget = programmaticTargetPage
                    if (lockedTarget != null) {
                        if (currentPage == lockedTarget) {
                            programmaticTargetPage = null
                        }
                    } else {
                        val day = currentPage + 1
                        if (day != currentSelectedDay) {
                            onSelectDay(day)
                        }
                    }
                }
            }
    }

    // 外部点击「回今天」等非点击日期条触发的状态变更，平滑动画翻页而非瞬切
    LaunchedEffect(selectedDayOfWeek) {
        val targetPage = (selectedDayOfWeek - 1).coerceIn(0, 6)
        if (programmaticTargetPage == null && !pagerState.isScrollInProgress && pagerState.currentPage != targetPage) {
            programmaticTargetPage = targetPage
            try {
                pagerState.animateScrollToPage(
                    page = targetPage,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = 520f
                    )
                )
            } finally {
                if (programmaticTargetPage == targetPage) {
                    programmaticTargetPage = null
                }
            }
        }
    }

    val jumpToDay: (Int) -> Unit = { dayNum ->
        val clampedDay = dayNum.coerceIn(1, 7)
        val targetPage = clampedDay - 1
        onSelectDay(clampedDay)
        if (pagerState.currentPage != targetPage) {
            programmaticTargetPage = targetPage
            coroutineScope.launch {
                try {
                    pagerState.animateScrollToPage(
                        page = targetPage,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = 520f
                        )
                    )
                } finally {
                    if (programmaticTargetPage == targetPage) {
                        programmaticTargetPage = null
                    }
                }
            }
        }
    }

    val activeDisplayDay = (programmaticTargetPage ?: pagerState.currentPage) + 1

    val weekCourses = remember(courses, viewingWeek) {
        courses.filter { it.isActiveInWeek(viewingWeek) }
    }
    val dayHasCourseMap = remember(weekCourses) {
        (1..7).associateWith { day -> weekCourses.count { it.dayOfWeek == day } }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 1. 非本周轻量悬浮横幅提示（L3_SUBTLE_FLOAT，与周视图保持一致）
        AnimatedVisibility(
            visible = !isCurrentWeek,
            enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
            exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
        ) {
            ClassTrackFloatingSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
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
                        label = "DayPreviewWeekBannerText"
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
                            Text("设为本周", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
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

        // 2. 横向 7 天日期胶片条
        DayWeekStripBar(
            weekMondayDate = weekMondayDate,
            isCurrentWeek = isCurrentWeek,
            todayDayOfWeek = todayDayOfWeek,
            selectedDayOfWeek = activeDisplayDay,
            dayHasCourseMap = dayHasCourseMap,
            showBackToToday = !isViewingToday,
            onSelectDay = jumpToDay,
            onReturnToToday = onReturnToToday
        )

        HorizontalDivider(
            thickness = 0.5.dp,
            color = visuals.cardBorderColor.copy(alpha = if (visuals.isGlass) 0.26f else 0.45f)
        )

        // 3. 左右滑屏单日课程时间轴
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            key = { page -> page + 1 }
        ) { page ->
            val pageDay = page + 1
            val pageDate = weekMondayDate.plusDays(page.toLong())
            val entries = remember(courses, timeSlots, viewingWeek, currentWeek, pageDay, now.minute, now.hour) {
                DayScheduleHelper.buildDayEntries(
                    courses = courses,
                    timeSlots = timeSlots,
                    viewingWeek = viewingWeek,
                    currentWeek = currentWeek,
                    dayOfWeek = pageDay,
                    now = now
                )
            }
            val pageIsToday = isCurrentWeek && pageDay == todayDayOfWeek

            DayTimelinePage(
                pageDate = pageDate,
                dayOfWeek = pageDay,
                viewingWeek = viewingWeek,
                isToday = pageIsToday,
                entries = entries,
                onEditCourse = onEditCourse,
                onAddCourseForDay = { onAddCourseForDay(pageDay) }
            )
        }

        // 4. 底部黑胶歌词条
        MinimalLyricTickerBar(
            lyricQuote = lyricQuote,
            onNextLyric = onNextLyric,
            onOpenThemeCabinet = onOpenThemeCabinet
        )
    }
}

@Composable
private fun DayWeekStripBar(
    weekMondayDate: LocalDate,
    isCurrentWeek: Boolean,
    todayDayOfWeek: Int,
    selectedDayOfWeek: Int,
    dayHasCourseMap: Map<Int, Int>,
    showBackToToday: Boolean,
    onSelectDay: (Int) -> Unit,
    onReturnToToday: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val selectedIdx = (selectedDayOfWeek - 1).coerceIn(0, 6)
    val animatedSelectedIdxState = animateFloatAsState(
        targetValue = selectedIdx.toFloat(),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 540f),
        label = "DayStripSlidingThumb"
    )
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "DayStripGlassBlend"
    )
    val trackShape = remember { RoundedCornerShape(16.dp) }
    val thumbShape = remember { RoundedCornerShape(12.dp) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // L1 无硬框微凹滑轨 + L3 带顶部细高光与轻柔外沿微影的物理跟随滑块
        ClassTrackSubSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = trackShape,
            recessed = true
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                val slotWidth = maxWidth / 7f

                // 物理跟随滑动的日期选中 L3 Thumb（严格采用外沿挖空投影，严禁 Modifier.shadow）
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (slotWidth.toPx() * animatedSelectedIdxState.value).roundToInt(),
                                y = 0
                            )
                        }
                        .width(slotWidth)
                        .height(52.dp)
                        .padding(horizontal = 1.5.dp)
                        .liquidGlassElevationShadow(
                            shape = thumbShape,
                            palette = visuals.glassPalette,
                            level = SurfaceLevel.L3_SUBTLE_FLOAT,
                            glassBlendProvider = { glassBlendState.value },
                            classicShadowAlpha = if (visuals.isDark) 0.18f else 0.06f,
                            shadowTintColor = primaryColor
                        )
                        .clip(thumbShape)
                        .drawWithCache {
                            val w = size.width
                            val h = size.height
                            val cornerPx = 12.dp.toPx()
                            val rimWidthPx = 0.65.dp.toPx()
                            val halfRim = rimWidthPx * 0.5f
                            val topSheenBrush = Brush.verticalGradient(
                                colors = listOf(
                                    visuals.glassPalette.specularHighlightTint.copy(
                                        alpha = if (visuals.isDark) 0.24f else 0.34f
                                    ),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = (h * 0.48f).coerceAtLeast(1f)
                            )
                            val topRimBrush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.36f),
                                    Color.White.copy(alpha = 0.05f)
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
                                val blend = glassBlendState.value.coerceIn(0f, 1f)
                                drawRect(color = primaryColor)
                                drawRect(
                                    brush = topSheenBrush,
                                    size = Size(w, h * 0.48f),
                                    alpha = 0.48f + 0.52f * blend
                                )
                                drawRoundRect(
                                    brush = topRimBrush,
                                    topLeft = Offset(halfRim, halfRim),
                                    size = insetSize,
                                    cornerRadius = insetRadius,
                                    alpha = 0.66f + 0.34f * blend,
                                    style = rimStroke
                                )
                            }
                        }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (idx in 0 until 7) {
                        val dayNum = idx + 1
                        val date = weekMondayDate.plusDays(idx.toLong())
                        val isToday = isCurrentWeek && dayNum == todayDayOfWeek
                        val isSelected = dayNum == selectedDayOfWeek
                        val count = dayHasCourseMap[dayNum] ?: 0

                        val todayHintBg by animateColorAsState(
                            targetValue = if (isToday && !isSelected) {
                                primaryColor.copy(alpha = if (visuals.isDark) 0.16f else 0.12f)
                            } else {
                                Color.Transparent
                            },
                            animationSpec = tween(180),
                            label = "DayStripTodayHint_$dayNum"
                        )
                        val labelColor by animateColorAsState(
                            targetValue = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                                isToday -> primaryColor
                                else -> visuals.mutedTextColor
                            },
                            animationSpec = tween(160),
                            label = "DayStripLabel_$dayNum"
                        )
                        val dateColor by animateColorAsState(
                            targetValue = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                isToday -> primaryColor
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            animationSpec = tween(160),
                            label = "DayStripDate_$dayNum"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.95f)
                            } else {
                                primaryColor.copy(alpha = 0.72f)
                            },
                            animationSpec = tween(160),
                            label = "DayStripDot_$dayNum"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .padding(horizontal = 1.5.dp)
                                .pressScaleClickable(
                                    pressedScale = 0.92f,
                                    clipShape = thumbShape,
                                    showRipple = false
                                ) { onSelectDay(dayNum) }
                                .background(todayHintBg)
                                .padding(vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = DayShortLabels[idx],
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                color = labelColor
                            )
                            Text(
                                text = "%02d".format(date.dayOfMonth),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = dateColor
                            )
                            Box(
                                modifier = Modifier.height(5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (count > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.5.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val selectedDate = weekMondayDate.plusDays(selectedIdx.toLong())
        val selectedCount = dayHasCourseMap[selectedDayOfWeek] ?: 0
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = "${selectedDate.monthValue}月${selectedDate.dayOfMonth}日 ${DayFullLabels[selectedIdx]} · 共 $selectedCount 门课",
                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                label = "DaySummaryText"
            ) { summary ->
                Text(
                    text = summary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = visuals.mutedTextColor
                )
            }
            AnimatedVisibility(
                visible = showBackToToday,
                enter = fadeIn(tween(150)) + scaleIn(
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 560f),
                    initialScale = 0.86f
                ),
                exit = fadeOut(tween(110)) + scaleOut(tween(110), targetScale = 0.86f)
            ) {
                val pillShape = remember { RoundedCornerShape(999.dp) }
                // 「回今天」升级为 L3_SUBTLE_FLOAT 轻量悬浮胶囊（clipShape=null 避免裁切外沿浮影）
                ClassTrackFloatingSurface(
                    modifier = Modifier.pressScaleClickable(
                        pressedScale = 0.92f,
                        clipShape = null,
                        showRipple = false,
                        onClick = onReturnToToday
                    ),
                    level = SurfaceLevel.L3_SUBTLE_FLOAT,
                    shape = pillShape,
                    tintColor = primaryColor,
                    accentRimOverride = true
                ) {
                    Text(
                        text = "回今天",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DayTimelinePage(
    pageDate: LocalDate,
    dayOfWeek: Int,
    viewingWeek: Int,
    isToday: Boolean,
    entries: List<DayCourseEntry>,
    onEditCourse: (CourseItem) -> Unit,
    onAddCourseForDay: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current

    Crossfade(
        targetState = entries.isEmpty(),
        animationSpec = tween(220),
        label = "DayPageEmptyCrossfade"
    ) { isEmpty ->
        if (isEmpty) {
            // 空课态降阶为无硬框 L1_RECESSED 宁静凹槽，保持呼吸感
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ClassTrackSubSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(visuals.cardCornerRadius),
                    recessed = true
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isToday) "今天没有课程安排" else "${pageDate.monthValue}月${pageDate.dayOfMonth}日无排课",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "第 $viewingWeek 周${DayFullLabels[(dayOfWeek - 1).coerceIn(0, 6)]}为自由时间，可在需要时手动补充课程。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = visuals.mutedTextColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onAddCourseForDay,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("+ 添加本日课程", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            val activeNow = entries.firstOrNull { it.playState == TrackPlayState.NOW_PLAYING }
            val nextUp = entries.firstOrNull { it.playState == TrackPlayState.UPCOMING }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isToday) {
                    item(key = "today_focus_banner") {
                        TodayStatusFocusCard(
                            activeEntry = activeNow,
                            nextEntry = nextUp,
                            onClickEntry = { entry -> onEditCourse(entry.course) },
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(180),
                                placementSpec = spring(dampingRatio = 0.85f, stiffness = 460f),
                                fadeOutSpec = tween(140)
                            )
                        )
                    }
                }

                // 去掉 key 中导致重建错位的 $index，启用稳定唯一键 + animateItem 位移补间
                itemsIndexed(
                    items = entries,
                    key = { _, item -> "${item.course.id}_${item.course.dayOfWeek}_${item.course.startSection}" }
                ) { index, entry ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.animateItem(
                            fadeInSpec = tween(180),
                            placementSpec = spring(dampingRatio = 0.85f, stiffness = 460f),
                            fadeOutSpec = tween(140)
                        )
                    ) {
                        if (index > 0 && entry.gapMinutesBefore >= DayScheduleHelper.MIN_GAP_DISPLAY_MINUTES) {
                            GapDividerRow(gapMinutes = entry.gapMinutesBefore)
                        }

                        DayTimelineRow(
                            entry = entry,
                            isToday = isToday,
                            isFirst = index == 0,
                            isLast = index == entries.lastIndex,
                            onClick = { onEditCourse(entry.course) }
                        )
                    }
                }

                item(key = "day_footer_add") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(onClick = onAddCourseForDay) {
                            Text(
                                text = "+ 为今天添加课程",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayStatusFocusCard(
    activeEntry: DayCourseEntry?,
    nextEntry: DayCourseEntry?,
    onClickEntry: (DayCourseEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current
    val isTabActive = LocalIsTabActive.current
    val targetEntry = activeEntry ?: nextEntry

    // 今日全部结束：自动降阶为无硬框 L1_RECESSED 宁静凹槽，让夜晚页面恢复呼吸感
    if (targetEntry == null) {
        ClassTrackSubSurface(
            modifier = modifier
                .fillMaxWidth()
                .animateContentSize(spring(dampingRatio = 0.85f, stiffness = 480f)),
            shape = RoundedCornerShape(visuals.cardCornerRadius),
            recessed = true
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(visuals.mutedTextColor.copy(alpha = 0.45f))
                    )
                    Text(
                        text = "今日课程已全部结束",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
                    )
                }
                Text(
                    text = "COMPLETED",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = visuals.mutedTextColor
                )
            }
        }
        return
    }

    // 进行中 / 下一节：升阶为 L2_HERO 绝对视觉焦点卡（主色/次色柔光漫射 + 双层外沿投影）
    val focusAccent = if (activeEntry != null) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }
    val focusModeKey = if (activeEntry != null) {
        "ACTIVE_${activeEntry.course.id}"
    } else {
        "NEXT_${targetEntry.course.id}"
    }

    ClassTrackCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring(dampingRatio = 0.85f, stiffness = 480f))
            .pressScaleClickable(
                pressedScale = 0.975f,
                clipShape = null,
                showRipple = false
            ) { onClickEntry(targetEntry) },
        level = SurfaceLevel.L2_HERO,
        tintColor = focusAccent
    ) {
        AnimatedContent(
            targetState = focusModeKey,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "TodayFocusStateSwitch"
        ) { _ ->
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (activeEntry != null) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val animatedProgressState = animateFloatAsState(
                        targetValue = activeEntry.progressFraction.coerceIn(0f, 1f),
                        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                        label = "ActiveCourseProgress"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PulsingStatusDot(
                                color = primaryColor,
                                active = isTabActive,
                                dotSize = 6.5.dp
                            )
                            Text(
                                text = "正在上课",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = primaryColor.copy(alpha = if (visuals.isDark) 0.18f else 0.13f)
                        ) {
                            Text(
                                text = "距下课 ${activeEntry.minutesUntilStartOrEnd} 分钟",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                            )
                        }
                    }

                    Text(
                        text = activeEntry.course.name,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${activeEntry.startTime}–${activeEntry.endTime} · ${activeEntry.course.room.ifBlank { "地点待定" }}",
                        fontSize = 12.sp,
                        color = visuals.mutedTextColor
                    )

                    // 6.dp 圆角音轨进度条 + 末端柔和微光圆点（drawWithCache 缓存常量，零逐帧分配）
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .drawWithCache {
                                val w = size.width
                                val h = size.height
                                val trackH = 6.dp.toPx()
                                val trackTop = (h - trackH) * 0.5f
                                val trackRadius = CornerRadius(trackH * 0.5f, trackH * 0.5f)
                                val trackBgColor = primaryColor.copy(alpha = if (visuals.isDark) 0.20f else 0.15f)
                                val progressBrush = Brush.horizontalGradient(
                                    colors = listOf(primaryColor.copy(alpha = 0.84f), primaryColor),
                                    startX = 0f,
                                    endX = w.coerceAtLeast(1f)
                                )
                                val haloColor = primaryColor.copy(alpha = if (visuals.isDark) 0.42f else 0.28f)
                                val haloRadius = 5.dp.toPx()
                                val coreRadius = 2.2.dp.toPx()
                                onDrawBehind {
                                    drawRoundRect(
                                        color = trackBgColor,
                                        topLeft = Offset(0f, trackTop),
                                        size = Size(w, trackH),
                                        cornerRadius = trackRadius
                                    )
                                    val progress = animatedProgressState.value.coerceIn(0f, 1f)
                                    if (progress > 0.005f && w > trackH) {
                                        val fillW = (w * progress).coerceIn(trackH, w)
                                        drawRoundRect(
                                            brush = progressBrush,
                                            topLeft = Offset(0f, trackTop),
                                            size = Size(fillW, trackH),
                                            cornerRadius = trackRadius
                                        )
                                        val dotX = (fillW - trackH * 0.5f).coerceIn(trackH * 0.5f, w - trackH * 0.5f)
                                        val dotCenter = Offset(dotX, h * 0.5f)
                                        drawCircle(color = haloColor, radius = haloRadius, center = dotCenter)
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.90f),
                                            radius = coreRadius,
                                            center = dotCenter
                                        )
                                    }
                                }
                            }
                    )
                } else if (nextEntry != null) {
                    val secondaryColor = MaterialTheme.colorScheme.secondary
                    val waitText = if (nextEntry.minutesUntilStartOrEnd >= 60) {
                        val h = nextEntry.minutesUntilStartOrEnd / 60
                        val m = nextEntry.minutesUntilStartOrEnd % 60
                        if (m > 0) "${h} 小时 ${m} 分钟后上课" else "${h} 小时后上课"
                    } else {
                        "${nextEntry.minutesUntilStartOrEnd} 分钟后上课"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(secondaryColor)
                            )
                            Text(
                                text = "下一节课",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = secondaryColor
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = secondaryColor.copy(alpha = if (visuals.isDark) 0.18f else 0.12f)
                        ) {
                            Text(
                                text = waitText,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = secondaryColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                    Text(
                        text = nextEntry.course.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${nextEntry.startTime}–${nextEntry.endTime} · ${nextEntry.course.room.ifBlank { "地点待定" }}",
                        fontSize = 12.sp,
                        color = visuals.mutedTextColor
                    )
                }
            }
        }
    }
}

@Composable
private fun GapDividerRow(gapMinutes: Int) {
    val visuals = LocalClassTrackVisuals.current
    val verticalDashColor = visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.44f else 0.48f)
    val horizontalDashColor = visuals.mutedTextColor.copy(alpha = if (visuals.isDark) 0.28f else 0.24f)

    // 在 x = 60.dp（时间列 50.dp + 圆点列中心 10.dp）绘制无缝衔接上下课程的纵向虚线，消除空档断线
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val trackCenterX = TimelineTimeColumnWidth.roundToPx().toFloat() +
                    TimelineNodeColumnWidth.roundToPx() / 2f
                val overlapPx = TimelineConnectorOverlap.toPx()
                val dashPx = 3.5.dp.toPx()
                val gapPx = 3.5.dp.toPx()
                drawLine(
                    color = verticalDashColor,
                    start = Offset(trackCenterX, -overlapPx),
                    end = Offset(trackCenterX, size.height + overlapPx),
                    strokeWidth = 1.3.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx))
                )
                drawCircle(
                    color = visuals.mutedTextColor.copy(alpha = 0.42f),
                    radius = 2.dp.toPx(),
                    center = Offset(trackCenterX, size.height / 2f)
                )
            }
            .padding(start = TimelineTimeColumnWidth + TimelineNodeColumnWidth, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
        ) {
            drawLine(
                color = horizontalDashColor,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 0.8.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
        }
        // 课间空档文字放入极轻无硬框 L1 胶囊，视觉更通透克制
        ClassTrackSubSurface(
            shape = RoundedCornerShape(999.dp),
            recessed = true
        ) {
            Text(
                text = DayScheduleHelper.formatGapDuration(gapMinutes),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = visuals.mutedTextColor.copy(alpha = 0.86f),
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.5.dp)
            )
        }
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
        ) {
            drawLine(
                color = horizontalDashColor,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 0.8.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
        }
    }
}

@Composable
private fun DayTimelineRow(
    entry: DayCourseEntry,
    isToday: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val isTabActive = LocalIsTabActive.current
    val accent = visuals.trackAccent(entry.course.trackColorIndex)
    val bgTint = visuals.trackBackground(entry.course.trackColorIndex)
    val isLive = entry.playState == TrackPlayState.NOW_PLAYING
    val isDone = isToday && entry.playState == TrackPlayState.COMPLETED

    val nodeColorState = animateColorAsState(
        targetValue = when {
            isLive -> colorScheme.primary
            isDone -> visuals.mutedTextColor.copy(alpha = 0.45f)
            else -> accent
        },
        animationSpec = tween(220),
        label = "TimelineNodeColor"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (isDone) 0.62f else 1f,
        animationSpec = tween(220),
        label = "TimelineDoneAlpha"
    )
    // 保留 State<Float>? 引用仅在 Canvas 绘制阶段读取，避免进行中行触发 120Hz 全行重组
    val liveHaloPhaseState: State<Float>? = if (isLive && isTabActive) {
        val infinite = rememberInfiniteTransition(label = "LiveNodeHalo")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "LiveNodeHaloPhase"
        )
    } else {
        null
    }

    val trackLineColor = visuals.cardBorderColor.copy(
        alpha = when {
            isDone -> if (visuals.isDark) 0.32f else 0.36f
            else -> if (visuals.isDark) 0.48f else 0.52f
        }
    )

    // 严禁 IntrinsicSize.Min（R7）：在最外层 Row.drawBehind 中于中心轨道位置绘制连续竖线，
    // 上下延伸覆盖 spacedBy(10.dp) 彻底消除断线，并与中间圆点列像素级对齐。
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val trackCenterX = TimelineTimeColumnWidth.roundToPx().toFloat() +
                    TimelineNodeColumnWidth.roundToPx() / 2f
                val centerY = size.height / 2f
                val dotGapPx = 6.dp.toPx()
                val overlapPx = TimelineConnectorOverlap.toPx()
                val strokePx = 1.4.dp.toPx()

                if (!isFirst) {
                    val topEndY = (centerY - dotGapPx).coerceAtLeast(-overlapPx)
                    drawLine(
                        color = trackLineColor,
                        start = Offset(trackCenterX, -overlapPx),
                        end = Offset(trackCenterX, topEndY),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                }
                if (!isLast) {
                    val bottomStartY = (centerY + dotGapPx).coerceAtMost(size.height + overlapPx)
                    drawLine(
                        color = trackLineColor,
                        start = Offset(trackCenterX, bottomStartY),
                        end = Offset(trackCenterX, size.height + overlapPx),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                }
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左侧时间时刻栏
        Column(
            modifier = Modifier.width(TimelineTimeColumnWidth),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = entry.startTime,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface.copy(alpha = contentAlpha)
            )
            Text(
                text = entry.endTime,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = visuals.mutedTextColor.copy(alpha = if (isDone) 0.58f else 0.78f)
            )
            Text(
                text = "${entry.course.startSection}-${entry.course.endSection}节",
                fontSize = 9.5.sp,
                color = visuals.mutedTextColor.copy(alpha = if (isDone) 0.52f else 0.68f)
            )
        }

        // 中央节拍节点（仅绘制圆点与进行中脉冲环，纵向连线由外层 Row.drawBehind 连续渲染）
        Box(
            modifier = Modifier
                .width(TimelineNodeColumnWidth)
                .height(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val currentNodeColor = nodeColorState.value
                val phase = liveHaloPhaseState?.value
                if (phase != null) {
                    val pulseRadius = (4.5f + 5.2f * phase).dp.toPx()
                    drawCircle(
                        color = currentNodeColor.copy(alpha = (1f - phase) * 0.40f),
                        radius = pulseRadius,
                        center = Offset(cx, cy)
                    )
                }
                drawCircle(
                    color = currentNodeColor,
                    radius = 3.8.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }

        // 右侧课程详情卡片（建立清晰三态空间景深：NOW_PLAYING L2_HERO > UPCOMING 轻染 L2_CARD > COMPLETED 无框 L1_RECESSED）
        val cardShape = RoundedCornerShape(visuals.cardCornerRadius)
        when {
            isLive -> {
                ClassTrackCard(
                    modifier = Modifier
                        .weight(1f)
                        .pressScaleClickable(
                            pressedScale = 0.97f,
                            clipShape = null,
                            showRipple = false,
                            onClick = onClick
                        ),
                    shape = cardShape,
                    level = SurfaceLevel.L2_HERO,
                    tintColor = accent
                ) {
                    DayTimelineCardBody(
                        entry = entry,
                        accent = accent,
                        isToday = isToday,
                        isLive = true,
                        isDone = false,
                        contentAlpha = contentAlpha
                    )
                }
            }

            isDone -> {
                // 已结束课程退入无硬框 L1_RECESSED 微凹槽，自然降权收尾
                ClassTrackSubSurface(
                    modifier = Modifier
                        .weight(1f)
                        .pressScaleClickable(
                            pressedScale = 0.97f,
                            clipShape = cardShape,
                            onClick = onClick
                        ),
                    shape = cardShape,
                    recessed = true,
                    isHighlighted = false
                ) {
                    DayTimelineCardBody(
                        entry = entry,
                        accent = accent,
                        isToday = isToday,
                        isLive = false,
                        isDone = true,
                        contentAlpha = contentAlpha
                    )
                }
            }

            else -> {
                // 待上课程采用轻染 L2_CARD（浅色 lerp 30% / 深色 lerp 40%），避免浓饱和色块压过顶部焦点卡
                val glassBlendState = animateFloatAsState(
                    targetValue = if (visuals.isGlass) 1f else 0f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    label = "TimelineUpcomingGlassBlend"
                )
                val upcomingClassicBg = lerp(
                    colorScheme.surface,
                    bgTint,
                    if (visuals.isDark) 0.40f else 0.30f
                )
                val upcomingBorderColor = visuals.cardBorderColor.copy(
                    alpha = if (visuals.isDark) 0.48f else 0.55f
                )
                val upcomingBorderWidth = if (visuals.isDark) 0.75.dp else 0.6.dp
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .pressScaleClickable(
                            pressedScale = 0.97f,
                            clipShape = null,
                            showRipple = false,
                            onClick = onClick
                        )
                        .liquidGlassElevationShadow(
                            shape = cardShape,
                            palette = visuals.glassPalette,
                            level = SurfaceLevel.L2_CARD,
                            glassBlendProvider = { glassBlendState.value },
                            classicShadowAlpha = LiquidGlassDefaults.classicShadowAlpha(
                                SurfaceLevel.L2_CARD,
                                visuals.isDark
                            )
                        )
                        .clip(cardShape)
                        .liquidGlassBlendSurface(
                            palette = visuals.glassPalette,
                            level = SurfaceLevel.L2_CARD,
                            shape = cardShape,
                            accentColor = accent,
                            classicBackgroundColor = upcomingClassicBg,
                            classicBorderColor = upcomingBorderColor,
                            classicBorderWidth = upcomingBorderWidth,
                            tintColor = bgTint,
                            glassBlendProvider = { glassBlendState.value },
                            classicTopSheen = visuals.isDark
                        )
                ) {
                    CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
                        DayTimelineCardBody(
                            entry = entry,
                            accent = accent,
                            isToday = isToday,
                            isLive = false,
                            isDone = false,
                            contentAlpha = contentAlpha
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayTimelineCardBody(
    entry: DayCourseEntry,
    accent: Color,
    isToday: Boolean,
    isLive: Boolean,
    isDone: Boolean,
    contentAlpha: Float
) {
    val visuals = LocalClassTrackVisuals.current
    val barWidth = when {
        isLive -> 4.dp
        isDone -> 2.5.dp
        else -> 3.5.dp
    }
    val barHeight = when {
        isLive -> 46.dp
        isDone -> 40.dp
        else -> 44.dp
    }
    val barColor = if (isDone) {
        visuals.mutedTextColor.copy(alpha = 0.36f)
    } else {
        accent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(barWidth)
                .height(barHeight)
                .clip(RoundedCornerShape(999.dp))
                .background(barColor)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.course.name,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (isToday) {
                    val badgeColor by animateColorAsState(
                        targetValue = when (entry.playState) {
                            TrackPlayState.NOW_PLAYING -> MaterialTheme.colorScheme.primary
                            TrackPlayState.UPCOMING -> accent
                            TrackPlayState.COMPLETED -> visuals.mutedTextColor
                        },
                        animationSpec = tween(200),
                        label = "DayBadgeColor"
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeColor.copy(alpha = if (isLive) 0.18f else 0.13f)
                    ) {
                        AnimatedContent(
                            targetState = entry.playState,
                            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                            label = "DayBadgeText"
                        ) { state ->
                            val badgeText = when (state) {
                                TrackPlayState.NOW_PLAYING -> "进行中"
                                TrackPlayState.UPCOMING -> "待上"
                                TrackPlayState.COMPLETED -> "已结束"
                            }
                            Text(
                                text = badgeText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            val metaParts = buildList {
                if (entry.course.room.isNotBlank()) add(entry.course.room)
                if (entry.course.teacher.isNotBlank()) add(entry.course.teacher)
                val weekSpan = "${entry.course.startWeek}-${entry.course.endWeek}周"
                val paritySuffix = when (entry.course.weekParity) {
                    WeekParity.ALL -> ""
                    WeekParity.ODD -> "·单周"
                    WeekParity.EVEN -> "·双周"
                }
                add(weekSpan + paritySuffix)
            }.joinToString(" · ")

            Text(
                text = metaParts,
                fontSize = 11.5.sp,
                color = visuals.mutedTextColor.copy(alpha = if (isDone) 0.65f else 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
