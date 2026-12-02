package com.classtrack.app.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.LyricQuote
import com.classtrack.app.data.model.TimeSlot
import com.classtrack.app.data.model.TrackPlayState
import com.classtrack.app.data.model.WeekParity
import com.classtrack.app.ui.theme.ClassTrackCard
import com.classtrack.app.ui.theme.ClassTrackSubSurface
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val DayShortLabels = listOf("一", "二", "三", "四", "五", "六", "日")
private val DayFullLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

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

    // 外部点击「回今天」等非点击日期条触发的状态变更，仅在未滑动且无编程跳转时同步落位
    LaunchedEffect(selectedDayOfWeek) {
        val targetPage = (selectedDayOfWeek - 1).coerceIn(0, 6)
        if (programmaticTargetPage == null && !pagerState.isScrollInProgress && pagerState.currentPage != targetPage) {
            pagerState.scrollToPage(targetPage)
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
        // 1. 非本周轻量横幅提示
        AnimatedVisibility(
            visible = !isCurrentWeek,
            enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
            exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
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
                    Text(
                        text = "正在预览第 $viewingWeek 周（当前为第 $currentWeek 周）",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (idx in 0 until 7) {
                val dayNum = idx + 1
                val date = weekMondayDate.plusDays(idx.toLong())
                val isToday = isCurrentWeek && dayNum == todayDayOfWeek
                val isSelected = dayNum == selectedDayOfWeek
                val count = dayHasCourseMap[dayNum] ?: 0

                val bgColor = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    else -> Color.Transparent
                }
                val labelColor = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    isToday -> MaterialTheme.colorScheme.primary
                    else -> visuals.mutedTextColor
                }
                val dateColor = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    isToday -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface
                }
                val dotColor = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    else -> MaterialTheme.colorScheme.primary
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .clickable { onSelectDay(dayNum) }
                        .padding(vertical = 6.dp),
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
                                    .background(dotColor.copy(alpha = if (isSelected) 0.95f else 0.72f))
                            )
                        }
                    }
                }
            }
        }

        val selectedDate = weekMondayDate.plusDays((selectedDayOfWeek - 1).coerceIn(0, 6).toLong())
        val selectedCount = dayHasCourseMap[selectedDayOfWeek] ?: 0
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${selectedDate.monthValue}月${selectedDate.dayOfMonth}日 ${DayFullLabels[(selectedDayOfWeek - 1).coerceIn(0, 6)]} · 共 $selectedCount 门课",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = visuals.mutedTextColor
            )
            if (showBackToToday) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onReturnToToday),
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
                ) {
                    Text(
                        text = "回今天",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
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

    if (entries.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ClassTrackCard(modifier = Modifier.fillMaxWidth()) {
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
        return
    }

    val activeNow = entries.firstOrNull { it.playState == TrackPlayState.NOW_PLAYING }
    val nextUp = entries.firstOrNull { it.playState == TrackPlayState.UPCOMING }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isToday) {
            item(key = "today_focus_banner") {
                TodayStatusFocusCard(
                    activeEntry = activeNow,
                    nextEntry = nextUp,
                    onClickEntry = { entry -> onEditCourse(entry.course) }
                )
            }
        }

        itemsIndexed(
            items = entries,
            key = { index, item -> "${item.course.id}_${item.course.startSection}_$index" }
        ) { index, entry ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

@Composable
private fun TodayStatusFocusCard(
    activeEntry: DayCourseEntry?,
    nextEntry: DayCourseEntry?,
    onClickEntry: (DayCourseEntry) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current

    ClassTrackCard(
        modifier = Modifier
            .fillMaxWidth()
            .let { mod ->
                val target = activeEntry ?: nextEntry
                if (target != null) mod.clickable { onClickEntry(target) } else mod
            }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when {
                activeEntry != null -> {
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
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(
                                text = "正在上课",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "距下课 ${activeEntry.minutesUntilStartOrEnd} 分钟",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = visuals.mutedTextColor
                        )
                    }

                    Text(
                        text = activeEntry.course.name,
                        fontSize = 16.sp,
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

                    LinearProgressIndicator(
                        progress = { activeEntry.progressFraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    )
                }

                nextEntry != null -> {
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
                        Text(
                            text = "下一节课",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = waitText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = nextEntry.course.name,
                        fontSize = 15.5.sp,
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

                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "今日课程已全部结束",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "COMPLETED",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = visuals.mutedTextColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GapDividerRow(gapMinutes: Int) {
    val visuals = LocalClassTrackVisuals.current
    val lineColor = visuals.mutedTextColor.copy(alpha = 0.28f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 66.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
        ) {
            drawLine(
                color = lineColor,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
        }
        Text(
            text = DayScheduleHelper.formatGapDuration(gapMinutes),
            fontSize = 10.5.sp,
            color = visuals.mutedTextColor.copy(alpha = 0.78f)
        )
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
        ) {
            drawLine(
                color = lineColor,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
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
    val accent = visuals.trackAccent(entry.course.trackColorIndex)
    val bgTint = visuals.trackBackground(entry.course.trackColorIndex)
    val isLive = entry.playState == TrackPlayState.NOW_PLAYING
    val isDone = isToday && entry.playState == TrackPlayState.COMPLETED

    val nodeColor = when {
        isLive -> MaterialTheme.colorScheme.primary
        isDone -> visuals.mutedTextColor.copy(alpha = 0.45f)
        else -> accent
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左侧时间时刻栏
        Column(
            modifier = Modifier.width(50.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = entry.startTime,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (isDone) visuals.mutedTextColor else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = entry.endTime,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = visuals.mutedTextColor.copy(alpha = 0.75f)
            )
            Text(
                text = "${entry.course.startSection}-${entry.course.endSection}节",
                fontSize = 9.5.sp,
                color = visuals.mutedTextColor.copy(alpha = 0.65f)
            )
        }

        // 中央垂直轨道连线 + 节拍节点
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(78.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val trackLineColor = visuals.cardBorderColor.copy(alpha = 0.45f)
                if (!isFirst) {
                    drawLine(
                        color = trackLineColor,
                        start = Offset(cx, 0f),
                        end = Offset(cx, cy - 6.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx()
                    )
                }
                if (!isLast) {
                    drawLine(
                        color = trackLineColor,
                        start = Offset(cx, cy + 6.dp.toPx()),
                        end = Offset(cx, size.height),
                        strokeWidth = 1.4.dp.toPx()
                    )
                }
                if (isLive) {
                    drawCircle(
                        color = nodeColor.copy(alpha = 0.25f),
                        radius = 7.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
                drawCircle(
                    color = nodeColor,
                    radius = 3.8.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }

        // 右侧课程详情卡片
        ClassTrackSubSurface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(visuals.cardCornerRadius),
            classicColor = if (visuals.isDark) {
                bgTint.copy(alpha = if (isDone) 0.58f else 0.92f)
            } else {
                bgTint.copy(alpha = if (isDone) 0.60f else 1f)
            },
            glassTintColor = bgTint,
            isHighlighted = isLive,
            onClick = onClick
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(accent.copy(alpha = if (isDone) 0.45f else 1f))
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
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDone) 0.62f else 1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        if (isToday) {
                            val badgeText = when (entry.playState) {
                                TrackPlayState.NOW_PLAYING -> "进行中"
                                TrackPlayState.UPCOMING -> "待上"
                                TrackPlayState.COMPLETED -> "已结束"
                            }
                            val badgeColor = when (entry.playState) {
                                TrackPlayState.NOW_PLAYING -> MaterialTheme.colorScheme.primary
                                TrackPlayState.UPCOMING -> accent
                                TrackPlayState.COMPLETED -> visuals.mutedTextColor
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = badgeColor.copy(alpha = 0.14f)
                            ) {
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
    }
}
