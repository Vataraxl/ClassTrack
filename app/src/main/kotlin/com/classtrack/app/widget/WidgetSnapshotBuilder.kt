package com.classtrack.app.widget

import com.classtrack.app.data.DataRepository
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.TimeSlot
import com.classtrack.app.data.model.TodayTrackUiModel
import com.classtrack.app.data.model.TrackPlayState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * 桌面小组件所处的当日课表阶段
 */
enum class WidgetDayPhase {
    EMPTY_DAY,
    IN_PROGRESS,
    HAS_UPCOMING,
    ALL_COMPLETED
}

/**
 * 静态多行布局窗口裁剪结果（用于超过最大展示行数时保留焦点与待上课程）
 */
data class VisibleScheduleSlice(
    val rows: List<TodayTrackUiModel>,
    val hiddenCompletedCount: Int,
    val hiddenUpcomingCount: Int
)

/**
 * 今日课表桌面小组件的完整只读快照（全部 4 款小组件共用同一真值数据）
 */
data class TodayWidgetSnapshot(
    val todayDate: LocalDate,
    val effectiveWeek: Int,
    val weekdayLabel: String,
    val dateShortText: String,
    val weekBadgeText: String,
    val phase: WidgetDayPhase,
    val allTodayTracks: List<TodayTrackUiModel>,
    val totalCount: Int,
    val remainingCount: Int,
    val focusTrack: TodayTrackUiModel?,
    val nextAfterFocusTrack: TodayTrackUiModel?,
    val summaryBadgeText: String,
    val focusStatusLabel: String,
    val tomorrowPreviewText: String
)

object WidgetSnapshotBuilder {

    private val DATE_SHORT_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MM/dd")

    fun buildSnapshot(
        courses: List<CourseItem>,
        timeSlots: List<TimeSlot>,
        todayDate: LocalDate = LocalDate.now(),
        nowTime: LocalTime = LocalTime.now(),
        weekResolver: (LocalDate) -> Int = { 1 }
    ): TodayWidgetSnapshot {
        val effectiveWeek = weekResolver(todayDate).coerceAtLeast(1)
        val todayTracks = DataRepository.computeTracksForDay(
            courses = courses,
            timeSlots = timeSlots,
            dayOfWeek = todayDate.dayOfWeek.value,
            week = effectiveWeek,
            nowTime = nowTime
        )

        val nowPlaying = todayTracks.firstOrNull { it.playState == TrackPlayState.NOW_PLAYING }
        val firstUpcoming = todayTracks.firstOrNull { it.playState == TrackPlayState.UPCOMING }
        val lastCompleted = todayTracks.lastOrNull { it.playState == TrackPlayState.COMPLETED }

        val phase = when {
            todayTracks.isEmpty() -> WidgetDayPhase.EMPTY_DAY
            nowPlaying != null -> WidgetDayPhase.IN_PROGRESS
            firstUpcoming != null -> WidgetDayPhase.HAS_UPCOMING
            else -> WidgetDayPhase.ALL_COMPLETED
        }

        val focusTrack = nowPlaying ?: firstUpcoming ?: lastCompleted
        val nextAfterFocusTrack = if (focusTrack != null) {
            val focusIdx = todayTracks.indexOf(focusTrack)
            todayTracks
                .drop((focusIdx + 1).coerceAtLeast(0))
                .firstOrNull { it.playState == TrackPlayState.UPCOMING }
        } else {
            null
        }

        val totalCount = todayTracks.size
        val remainingCount = todayTracks.count {
            it.playState == TrackPlayState.NOW_PLAYING || it.playState == TrackPlayState.UPCOMING
        }

        val summaryBadgeText = when (phase) {
            WidgetDayPhase.EMPTY_DAY -> "今日无课"
            WidgetDayPhase.ALL_COMPLETED -> "共${totalCount}节 · 已结课"
            WidgetDayPhase.IN_PROGRESS,
            WidgetDayPhase.HAS_UPCOMING -> "共${totalCount}节 · 剩${remainingCount}节"
        }

        val focusStatusLabel = buildFocusStatusLabel(phase, focusTrack)

        val tomorrowDate = todayDate.plusDays(1)
        val tomorrowWeek = weekResolver(tomorrowDate).coerceAtLeast(1)
        val tomorrowTracks = DataRepository.computeTracksForDay(
            courses = courses,
            timeSlots = timeSlots,
            dayOfWeek = tomorrowDate.dayOfWeek.value,
            week = tomorrowWeek,
            nowTime = LocalTime.MIDNIGHT
        )
        val tomorrowWeekday = formatWeekday(tomorrowDate.dayOfWeek)
        val tomorrowPreviewText = buildTomorrowPreview(tomorrowWeekday, tomorrowTracks)

        return TodayWidgetSnapshot(
            todayDate = todayDate,
            effectiveWeek = effectiveWeek,
            weekdayLabel = formatWeekday(todayDate.dayOfWeek),
            dateShortText = todayDate.format(DATE_SHORT_FORMATTER),
            weekBadgeText = "第${effectiveWeek}周",
            phase = phase,
            allTodayTracks = todayTracks,
            totalCount = totalCount,
            remainingCount = remainingCount,
            focusTrack = focusTrack,
            nextAfterFocusTrack = nextAfterFocusTrack,
            summaryBadgeText = summaryBadgeText,
            focusStatusLabel = focusStatusLabel,
            tomorrowPreviewText = tomorrowPreviewText
        )
    }

    /**
     * 在固定行数限制下智能挑选展示行：
     * - 未超出时原样展示；
     * - 超出时优先折叠最早已结束的课程，保证正在上课与接下来的待上课程优先入窗。
     */
    fun selectVisibleRows(tracks: List<TodayTrackUiModel>, maxRows: Int): VisibleScheduleSlice {
        if (maxRows <= 0 || tracks.isEmpty()) {
            return VisibleScheduleSlice(emptyList(), hiddenCompletedCount = 0, hiddenUpcomingCount = tracks.size.coerceAtLeast(0))
        }
        if (tracks.size <= maxRows) {
            return VisibleScheduleSlice(rows = tracks, hiddenCompletedCount = 0, hiddenUpcomingCount = 0)
        }

        val firstActiveOrUpcomingIdx = tracks.indexOfFirst {
            it.playState == TrackPlayState.NOW_PLAYING || it.playState == TrackPlayState.UPCOMING
        }
        val startIdx = if (firstActiveOrUpcomingIdx < 0) {
            (tracks.size - maxRows).coerceAtLeast(0)
        } else {
            (tracks.size - maxRows).coerceAtMost(firstActiveOrUpcomingIdx).coerceAtLeast(0)
        }
        val endIdx = (startIdx + maxRows).coerceAtMost(tracks.size)
        val rows = tracks.subList(startIdx, endIdx)
        val hiddenCompleted = tracks.take(startIdx).count { it.playState == TrackPlayState.COMPLETED }
        val hiddenUpcoming = tracks.drop(endIdx).count { it.playState != TrackPlayState.COMPLETED }
        return VisibleScheduleSlice(
            rows = rows,
            hiddenCompletedCount = hiddenCompleted,
            hiddenUpcomingCount = hiddenUpcoming
        )
    }

    fun cleanCourseTitle(raw: String): String {
        val cleaned = raw
            .replace(Regex("(?:[\\(（\\[【](?:必修|选修|公选|校选|通选|专选|限选|任选|考查|考试|线上|线下)[\\)）\\]】])+$"), "")
            .trim()
        return cleaned.ifBlank { raw.trim().ifBlank { "未命名课程" } }
    }

    fun cleanRoomLabel(raw: String): String {
        val cleaned = raw.removePrefix("@").trim()
        return if (cleaned.isBlank() || cleaned == "待定教室" || cleaned == "教室") {
            ""
        } else {
            cleaned
        }
    }

    fun formatRowStatusText(track: TodayTrackUiModel): String {
        val m = track.minutesUntilStartOrEnd.coerceAtLeast(1)
        return when (track.playState) {
            TrackPlayState.NOW_PLAYING -> "上课中 · ${m}m"
            TrackPlayState.UPCOMING -> if (m <= 90) "${m}m后" else "待上课"
            TrackPlayState.COMPLETED -> "已下课"
        }
    }

    private fun buildFocusStatusLabel(
        phase: WidgetDayPhase,
        focusTrack: TodayTrackUiModel?
    ): String {
        if (focusTrack == null) {
            return if (phase == WidgetDayPhase.EMPTY_DAY) "今日无课" else "今日已结课"
        }
        val m = focusTrack.minutesUntilStartOrEnd.coerceAtLeast(1)
        return when (focusTrack.playState) {
            TrackPlayState.NOW_PLAYING -> "上课中 · 剩${m}m"
            TrackPlayState.UPCOMING -> if (m <= 90) "${m}m 后上课" else "${focusTrack.startTime} 待上课"
            TrackPlayState.COMPLETED -> "今日已结课"
        }
    }

    private fun buildTomorrowPreview(
        tomorrowWeekday: String,
        tomorrowTracks: List<TodayTrackUiModel>
    ): String {
        val first = tomorrowTracks.firstOrNull()
            ?: return "明日${tomorrowWeekday}无课，可以安排自习或休息"
        val firstName = cleanCourseTitle(first.course.name)
        val firstRoom = cleanRoomLabel(first.course.room)
        val roomSuffix = if (firstRoom.isNotBlank()) " · $firstRoom" else ""
        return "明日${tomorrowWeekday}共 ${tomorrowTracks.size} 节 · 首节 ${first.startTime} $firstName$roomSuffix"
    }

    fun formatWeekday(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "周一"
        DayOfWeek.TUESDAY -> "周二"
        DayOfWeek.WEDNESDAY -> "周三"
        DayOfWeek.THURSDAY -> "周四"
        DayOfWeek.FRIDAY -> "周五"
        DayOfWeek.SATURDAY -> "周六"
        DayOfWeek.SUNDAY -> "周日"
    }
}
