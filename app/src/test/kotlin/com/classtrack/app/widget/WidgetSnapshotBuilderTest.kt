package com.classtrack.app.widget

import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.CustomThemeConfig
import com.classtrack.app.data.model.DefaultPresets
import com.classtrack.app.data.model.TrackPlayState
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetSnapshotBuilderTest {

    private val defaultSlots = DefaultPresets.defaultTimeSlots

    private fun sampleCourse(
        id: Long,
        name: String,
        dayOfWeek: Int = 1,
        startSection: Int,
        endSection: Int,
        room: String = "二教208"
    ) = CourseItem(
        id = id,
        name = name,
        room = room,
        dayOfWeek = dayOfWeek,
        startSection = startSection,
        endSection = endSection,
        startWeek = 1,
        endWeek = 18
    )

    @Test
    fun `empty day shows empty phase and tomorrow preview`() {
        val monday = LocalDate.of(2026, 3, 2)
        val tuesdayCourses = listOf(
            sampleCourse(id = 1, name = "高等数学(必修)", dayOfWeek = 2, startSection = 1, endSection = 2, room = "@一教102"),
            sampleCourse(id = 2, name = "大学英语", dayOfWeek = 2, startSection = 3, endSection = 4, room = "外语楼201")
        )

        val snapshot = WidgetSnapshotBuilder.buildSnapshot(
            courses = tuesdayCourses,
            timeSlots = defaultSlots,
            todayDate = monday,
            nowTime = LocalTime.of(10, 0),
            weekResolver = { 3 }
        )

        assertEquals(WidgetDayPhase.EMPTY_DAY, snapshot.phase)
        assertEquals(3, snapshot.effectiveWeek)
        assertEquals("周一", snapshot.weekdayLabel)
        assertEquals("03/02", snapshot.dateShortText)
        assertEquals("今日无课", snapshot.summaryBadgeText)
        assertNull(snapshot.focusTrack)
        assertTrue(snapshot.tomorrowPreviewText.contains("明日周二共 2 节"))
        assertTrue(snapshot.tomorrowPreviewText.contains("高等数学"))
        assertTrue(snapshot.tomorrowPreviewText.contains("一教102"))
    }

    @Test
    fun `day transitions across upcoming, in progress, and all completed`() {
        val monday = LocalDate.of(2026, 3, 2)
        val mondayCourses = listOf(
            sampleCourse(id = 1, name = "高等数学", dayOfWeek = 1, startSection = 1, endSection = 2, room = "A101"),
            sampleCourse(id = 2, name = "数据结构", dayOfWeek = 1, startSection = 3, endSection = 4, room = "B203")
        )

        // 课前（07:40，早八前 20 分钟）
        val upcomingSnapshot = WidgetSnapshotBuilder.buildSnapshot(
            courses = mondayCourses,
            timeSlots = defaultSlots,
            todayDate = monday,
            nowTime = LocalTime.of(7, 40),
            weekResolver = { 2 }
        )
        assertEquals(WidgetDayPhase.HAS_UPCOMING, upcomingSnapshot.phase)
        assertEquals(2, upcomingSnapshot.remainingCount)
        assertEquals("高等数学", upcomingSnapshot.focusTrack?.course?.name)
        assertEquals("数据结构", upcomingSnapshot.nextAfterFocusTrack?.course?.name)
        assertEquals("共2节 · 剩2节", upcomingSnapshot.summaryBadgeText)
        assertEquals("20m 后上课", upcomingSnapshot.focusStatusLabel)

        // 上课中（08:30）
        val playingSnapshot = WidgetSnapshotBuilder.buildSnapshot(
            courses = mondayCourses,
            timeSlots = defaultSlots,
            todayDate = monday,
            nowTime = LocalTime.of(8, 30),
            weekResolver = { 2 }
        )
        assertEquals(WidgetDayPhase.IN_PROGRESS, playingSnapshot.phase)
        assertEquals(2, playingSnapshot.remainingCount)
        assertEquals(TrackPlayState.NOW_PLAYING, playingSnapshot.focusTrack?.playState)
        assertEquals("数据结构", playingSnapshot.nextAfterFocusTrack?.course?.name)
        assertTrue(playingSnapshot.focusStatusLabel.startsWith("上课中 · 剩"))

        // 全天已结课（22:00）
        val completedSnapshot = WidgetSnapshotBuilder.buildSnapshot(
            courses = mondayCourses,
            timeSlots = defaultSlots,
            todayDate = monday,
            nowTime = LocalTime.of(22, 0),
            weekResolver = { 2 }
        )
        assertEquals(WidgetDayPhase.ALL_COMPLETED, completedSnapshot.phase)
        assertEquals(0, completedSnapshot.remainingCount)
        assertEquals("共2节 · 已结课", completedSnapshot.summaryBadgeText)
        assertEquals("今日已结课", completedSnapshot.focusStatusLabel)
        assertNotNull(completedSnapshot.focusTrack)
        assertEquals("数据结构", completedSnapshot.focusTrack?.course?.name)
        assertNull(completedSnapshot.nextAfterFocusTrack)
    }

    @Test
    fun `selectVisibleRows folds earliest completed courses when exceeding capacity`() {
        val mondayCourses = listOf(
            sampleCourse(id = 1, name = "第1课", startSection = 1, endSection = 2),   // 08:00-09:35
            sampleCourse(id = 2, name = "第2课", startSection = 3, endSection = 4),   // 09:50-11:25
            sampleCourse(id = 3, name = "第3课", startSection = 5, endSection = 5),   // 13:30-14:15
            sampleCourse(id = 4, name = "第4课", startSection = 6, endSection = 7),   // 14:25-16:00
            sampleCourse(id = 5, name = "第5课", startSection = 8, endSection = 9),   // 16:15-17:50
            sampleCourse(id = 6, name = "第6课", startSection = 10, endSection = 11), // 18:30-20:05
            sampleCourse(id = 7, name = "第7课", startSection = 12, endSection = 12)  // 20:15-21:00
        )

        val tracks = WidgetSnapshotBuilder.buildSnapshot(
            courses = mondayCourses,
            timeSlots = defaultSlots,
            todayDate = LocalDate.of(2026, 3, 2),
            nowTime = LocalTime.of(14, 30), // 第 1、2、3 课已结束，第 4 课正在上课，第 5、6、7 待上
            weekResolver = { 1 }
        ).allTodayTracks

        val listSlice = WidgetSnapshotBuilder.selectVisibleRows(tracks, maxRows = 5)
        assertEquals(listOf("第3课", "第4课", "第5课", "第6课", "第7课"), listSlice.rows.map { it.course.name })
        assertEquals(2, listSlice.hiddenCompletedCount)
        assertEquals(0, listSlice.hiddenUpcomingCount)

        val dualSlice = WidgetSnapshotBuilder.selectVisibleRows(tracks, maxRows = 4)
        assertEquals(listOf("第4课", "第5课", "第6课", "第7课"), dualSlice.rows.map { it.course.name })
        assertEquals(3, dualSlice.hiddenCompletedCount)
        assertEquals(0, dualSlice.hiddenUpcomingCount)

        // 若清晨有 7 门待上课程、限高 4 行，则展示前 4 门并准确统计 hiddenUpcomingCount = 3
        val morningTracks = WidgetSnapshotBuilder.buildSnapshot(
            courses = mondayCourses,
            timeSlots = defaultSlots,
            todayDate = LocalDate.of(2026, 3, 2),
            nowTime = LocalTime.of(7, 30),
            weekResolver = { 1 }
        ).allTodayTracks
        val morningSlice = WidgetSnapshotBuilder.selectVisibleRows(morningTracks, maxRows = 4)
        assertEquals(listOf("第1课", "第2课", "第3课", "第4课"), morningSlice.rows.map { it.course.name })
        assertEquals(0, morningSlice.hiddenCompletedCount)
        assertEquals(3, morningSlice.hiddenUpcomingCount)
    }

    @Test
    fun `theme palette resolves all built-in and custom themes cleanly`() {
        ArtistTheme.builtInThemes.forEach { theme ->
            val palette = WidgetThemePalette.resolve(theme)
            assertEquals(theme.isDarkPreset, palette.isDark)
            assertEquals(6, palette.trackAccentArgbs.size)
            assertTrue(palette.themeTitle.isNotBlank())
        }

        val customLight = CustomThemeConfig(
            themeName = "晴日微风",
            artistName = "Tester",
            isDark = false,
            surfaceHex = "#FFFFFF",
            primaryHex = "#2563EB",
            onSurfaceHex = "#111827"
        )
        val resolvedCustom = WidgetThemePalette.resolve(ArtistTheme.CUSTOM_JSON, customLight)
        assertFalse(resolvedCustom.isDark)
        assertEquals("晴日微风", resolvedCustom.themeTitle)
        assertEquals(0xFFFFFFFF.toInt(), resolvedCustom.surfaceArgb)
        assertEquals(0xFF2563EB.toInt(), resolvedCustom.primaryArgb)
    }
}
