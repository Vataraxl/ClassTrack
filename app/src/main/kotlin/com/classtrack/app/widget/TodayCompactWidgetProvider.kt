package com.classtrack.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.RemoteViews
import com.classtrack.app.R
import com.classtrack.app.data.model.TrackPlayState

/**
 * 《课轨》今日速览方卡桌面小组件 (2×2)：
 * 紧凑呈现今日星期与周次、当前或下一节课程、教室与后续预告。
 */
class TodayCompactWidgetProvider : BaseClassTrackWidgetProvider() {

    companion object {
        internal fun updateInstances(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            snapshot: TodayWidgetSnapshot,
            palette: WidgetPalette
        ) {
            val openAppIntent = WidgetRemoteViewsCompat.createOpenAppPendingIntent(context, 400)

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_today_compact)

                WidgetRemoteViewsCompat.applyCardFrame(
                    views = views,
                    borderViewId = R.id.widget_compact_root,
                    surfaceViewId = R.id.widget_compact_surface,
                    palette = palette
                )
                WidgetRemoteViewsCompat.applyPillTint(
                    views = views,
                    viewId = R.id.widget_compact_badge,
                    colorArgb = palette.pillBgArgb,
                    isDark = palette.isDark
                )
                WidgetRemoteViewsCompat.applyDividerColor(
                    views,
                    R.id.widget_compact_divider,
                    palette.dividerArgb
                )

                views.setTextViewText(
                    R.id.widget_compact_header,
                    "${snapshot.weekdayLabel} · ${snapshot.weekBadgeText}"
                )
                views.setTextColor(R.id.widget_compact_header, palette.primaryArgb)

                val badgeText = when (snapshot.phase) {
                    WidgetDayPhase.EMPTY_DAY -> "无课"
                    WidgetDayPhase.ALL_COMPLETED -> "已结课"
                    WidgetDayPhase.IN_PROGRESS,
                    WidgetDayPhase.HAS_UPCOMING -> "剩${snapshot.remainingCount}节"
                }
                views.setTextViewText(R.id.widget_compact_badge, badgeText)
                views.setTextColor(R.id.widget_compact_badge, palette.pillTextArgb)

                val focus = snapshot.focusTrack
                if (focus != null && snapshot.phase != WidgetDayPhase.ALL_COMPLETED) {
                    val accent = palette.trackAccent(focus.course.trackColorIndex)
                    WidgetRemoteViewsCompat.applyAccentBarColor(
                        views,
                        R.id.widget_compact_accent_bar,
                        accent
                    )
                    views.setTextViewText(
                        R.id.widget_compact_course_title,
                        WidgetSnapshotBuilder.cleanCourseTitle(focus.course.name)
                    )
                    views.setTextColor(R.id.widget_compact_course_title, palette.onSurfaceArgb)

                    val cleanRoom = WidgetSnapshotBuilder.cleanRoomLabel(focus.course.room)
                    val timeRoom = listOfNotNull(
                        "${focus.startTime}-${focus.endTime}",
                        cleanRoom.ifBlank { null }
                    ).joinToString(" · ")
                    views.setTextViewText(R.id.widget_compact_time_room, timeRoom)
                    views.setTextColor(R.id.widget_compact_time_room, palette.mutedTextArgb)

                    views.setTextViewText(R.id.widget_compact_status, snapshot.focusStatusLabel)
                    views.setTextColor(
                        R.id.widget_compact_status,
                        if (focus.playState == TrackPlayState.NOW_PLAYING) palette.primaryArgb else accent
                    )

                    val next = snapshot.nextAfterFocusTrack
                    val nextLine = if (next != null) {
                        val nextRoom = WidgetSnapshotBuilder.cleanRoomLabel(next.course.room)
                        val roomSuffix = if (nextRoom.isNotBlank()) " · $nextRoom" else ""
                        "随后 ${next.startTime} ${WidgetSnapshotBuilder.cleanCourseTitle(next.course.name)}$roomSuffix"
                    } else {
                        "本节为今日最后一课"
                    }
                    views.setTextViewText(R.id.widget_compact_next_line, nextLine)
                    views.setTextColor(R.id.widget_compact_next_line, palette.mutedTextArgb)
                } else if (snapshot.phase == WidgetDayPhase.ALL_COMPLETED) {
                    WidgetRemoteViewsCompat.applyAccentBarColor(
                        views,
                        R.id.widget_compact_accent_bar,
                        palette.secondaryArgb
                    )
                    views.setTextViewText(R.id.widget_compact_course_title, "今日课程已全部结束")
                    views.setTextColor(R.id.widget_compact_course_title, palette.onSurfaceArgb)

                    views.setTextViewText(
                        R.id.widget_compact_time_room,
                        "今日共完成 ${snapshot.totalCount} 节课"
                    )
                    views.setTextColor(R.id.widget_compact_time_room, palette.mutedTextArgb)

                    views.setTextViewText(R.id.widget_compact_status, "明日课表预告")
                    views.setTextColor(R.id.widget_compact_status, palette.primaryArgb)

                    views.setTextViewText(R.id.widget_compact_next_line, snapshot.tomorrowPreviewText)
                    views.setTextColor(R.id.widget_compact_next_line, palette.mutedTextArgb)
                } else {
                    WidgetRemoteViewsCompat.applyAccentBarColor(
                        views,
                        R.id.widget_compact_accent_bar,
                        palette.primaryArgb
                    )
                    views.setTextViewText(R.id.widget_compact_course_title, "今日无课")
                    views.setTextColor(R.id.widget_compact_course_title, palette.onSurfaceArgb)

                    views.setTextViewText(R.id.widget_compact_time_room, "${snapshot.dateShortText} 自由时间")
                    views.setTextColor(R.id.widget_compact_time_room, palette.mutedTextArgb)

                    views.setTextViewText(R.id.widget_compact_status, "明日课表预告")
                    views.setTextColor(R.id.widget_compact_status, palette.primaryArgb)

                    views.setTextViewText(R.id.widget_compact_next_line, snapshot.tomorrowPreviewText)
                    views.setTextColor(R.id.widget_compact_next_line, palette.mutedTextArgb)
                }

                views.setOnClickPendingIntent(R.id.widget_compact_root, openAppIntent)
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
