package com.classtrack.app.ui.main

import com.classtrack.app.data.model.BannerMessageType
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.DefaultPresets
import com.classtrack.app.data.model.TrackPlayState
import com.classtrack.app.data.model.WeekParity
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DayScheduleAndBannerTest {

    @Test
    fun buildDayEntries_filtersWeekAndDay_sortsSections_andComputesGapAndLiveProgress() {
        val slots = DefaultPresets.defaultTimeSlots
        // 测试用时间设为本周周三（dayOfWeek = 3）10:10，正好处于第 3-4 节（09:50-11:25）上课中
        val now = LocalDateTime.of(2026, 11, 25, 10, 10)
        val courses = listOf(
            CourseItem(
                id = 1L,
                name = "晚间专业课",
                room = "一教102",
                dayOfWeek = 3,
                startSection = 10,
                endSection = 11,
                startWeek = 1,
                endWeek = 16
            ),
            CourseItem(
                id = 2L,
                name = "高等数学",
                room = "二教305",
                dayOfWeek = 3,
                startSection = 3,
                endSection = 4,
                startWeek = 1,
                endWeek = 16
            ),
            CourseItem(
                id = 3L,
                name = "单周跳过课程",
                room = "实验楼",
                dayOfWeek = 3,
                startSection = 1,
                endSection = 2,
                startWeek = 1,
                endWeek = 16,
                weekParity = WeekParity.ODD
            ),
            CourseItem(
                id = 4L,
                name = "周四课程",
                room = "三教201",
                dayOfWeek = 4,
                startSection = 1,
                endSection = 2,
                startWeek = 1,
                endWeek = 16
            )
        )

        val entries = DayScheduleHelper.buildDayEntries(
            courses = courses,
            timeSlots = slots,
            viewingWeek = 12, // 偶数周：过滤掉单周课程与周四课程
            currentWeek = 12,
            dayOfWeek = 3,
            now = now
        )

        assertEquals(2, entries.size)
        assertEquals("高等数学", entries[0].course.name)
        assertEquals("09:50", entries[0].startTime)
        assertEquals("11:25", entries[0].endTime)
        assertEquals(TrackPlayState.NOW_PLAYING, entries[0].playState)
        assertTrue(entries[0].progressFraction > 0.15f && entries[0].progressFraction < 0.30f)

        assertEquals("晚间专业课", entries[1].course.name)
        assertEquals("18:30", entries[1].startTime)
        assertEquals(TrackPlayState.UPCOMING, entries[1].playState)
        // 11:25 到 18:30 = 425 分钟空闲
        assertEquals(425, entries[1].gapMinutesBefore)
        assertEquals("空闲 7 小时 5 分钟", DayScheduleHelper.formatGapDuration(entries[1].gapMinutesBefore))
    }

    @Test
    fun inferBannerMessageType_mapsSemanticKeywordsAccurately() {
        assertEquals(BannerMessageType.SUCCESS, inferBannerMessageType("已切换为液态玻璃风格"))
        assertEquals(BannerMessageType.SUCCESS, inferBannerMessageType("已保存《线性代数》"))
        assertEquals(BannerMessageType.WARNING, inferBannerMessageType("请先开启流体云提醒总开关"))
        assertEquals(BannerMessageType.WARNING, inferBannerMessageType("请输入课程名称"))
        assertEquals(BannerMessageType.ERROR, inferBannerMessageType("下载安装包失败（HTTP 404）"))
        assertEquals(BannerMessageType.INFO, inferBannerMessageType("发现新版本 v1.1.0"))
    }
}
