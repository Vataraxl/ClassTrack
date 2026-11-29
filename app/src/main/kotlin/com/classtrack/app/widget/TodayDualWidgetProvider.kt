package com.classtrack.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.classtrack.app.R
import com.classtrack.app.data.model.TrackPlayState

/**
 * 《课轨》今日双栏课表桌面小组件 (4×2)：
 * 左侧突出展示当前或下一节焦点课与倒计时，右侧紧凑列出今日全天课程时间线。
 */
class TodayDualWidgetProvider : BaseClassTrackWidgetProvider() {

    companion object {
        private const val MAX_MINI_ROWS = 4

        internal fun updateInstances(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            snapshot: TodayWidgetSnapshot,
            palette: WidgetPalette
        ) {
            val openAppIntent = WidgetRemoteViewsCompat.createOpenAppPendingIntent(context, 300)
            val refreshIntent = WidgetRemoteViewsCompat.createManualRefreshPendingIntent(
                context = context,
                targetProviderClass = TodayDualWidgetProvider::class.java,
                requestCode = 301
            )

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_today_dual)

                WidgetRemoteViewsCompat.applyCardFrame(
                    views = views,
                    borderViewId = R.id.widget_dual_root,
                    surfaceViewId = R.id.widget_dual_surface,
                    palette = palette
                )
                WidgetRemoteViewsCompat.applyPanelTint(
                    views = views,
                    viewId = R.id.widget_dual_left_panel,
                    colorArgb = palette.surfaceElevatedArgb,
                    isDark = palette.isDark
                )
                WidgetRemoteViewsCompat.applyPillTint(
                    views = views,
                    viewId = R.id.widget_dual_focus_status,
                    colorArgb = palette.pillBgArgb,
                    isDark = palette.isDark
                )

                views.setTextViewText(
                    R.id.widget_dual_week_day,
                    "${snapshot.weekdayLabel} · ${snapshot.weekBadgeText}"
                )
                views.setTextColor(R.id.widget_dual_week_day, palette.primaryArgb)
                views.setInt(R.id.widget_dual_refresh_icon, "setColorFilter", palette.mutedTextArgb)

                val focus = snapshot.focusTrack
                if (focus != null && snapshot.phase != WidgetDayPhase.ALL_COMPLETED) {
                    val cleanRoom = WidgetSnapshotBuilder.cleanRoomLabel(focus.course.room)
                    views.setTextViewText(
                        R.id.widget_dual_focus_title,
                        WidgetSnapshotBuilder.cleanCourseTitle(focus.course.name)
                    )
                    views.setTextColor(R.id.widget_dual_focus_title, palette.onSurfaceArgb)

                    val meta = listOfNotNull(
                        "${focus.startTime}-${focus.endTime}",
                        cleanRoom.ifBlank { null }
                    ).joinToString(" · ")
                    views.setTextViewText(R.id.widget_dual_focus_meta, meta)
                    views.setTextColor(R.id.widget_dual_focus_meta, palette.mutedTextArgb)
                } else if (snapshot.phase == WidgetDayPhase.ALL_COMPLETED) {
                    views.setTextViewText(R.id.widget_dual_focus_title, "今日已结课")
                    views.setTextColor(R.id.widget_dual_focus_title, palette.onSurfaceArgb)
                    views.setTextViewText(R.id.widget_dual_focus_meta, snapshot.tomorrowPreviewText)
                    views.setTextColor(R.id.widget_dual_focus_meta, palette.mutedTextArgb)
                } else {
                    views.setTextViewText(R.id.widget_dual_focus_title, "今日无课")
                    views.setTextColor(R.id.widget_dual_focus_title, palette.onSurfaceArgb)
                    views.setTextViewText(R.id.widget_dual_focus_meta, snapshot.tomorrowPreviewText)
                    views.setTextColor(R.id.widget_dual_focus_meta, palette.mutedTextArgb)
                }

                views.setTextViewText(R.id.widget_dual_focus_status, snapshot.focusStatusLabel)
                views.setTextColor(R.id.widget_dual_focus_status, palette.pillTextArgb)

                views.setTextViewText(R.id.widget_dual_right_header, "今日课表")
                views.setTextColor(R.id.widget_dual_right_header, palette.onSurfaceArgb)
                views.setTextViewText(R.id.widget_dual_count_text, snapshot.summaryBadgeText)
                views.setTextColor(R.id.widget_dual_count_text, palette.mutedTextArgb)

                if (snapshot.allTodayTracks.isEmpty()) {
                    views.setViewVisibility(R.id.widget_dual_rows_container, View.GONE)
                    views.setViewVisibility(R.id.widget_dual_more_hint, View.GONE)
                    views.setViewVisibility(R.id.widget_dual_right_empty, View.VISIBLE)
                    views.setTextViewText(
                        R.id.widget_dual_right_empty,
                        "今天没有课程安排\n${snapshot.tomorrowPreviewText}"
                    )
                    views.setTextColor(R.id.widget_dual_right_empty, palette.mutedTextArgb)
                } else {
                    views.setViewVisibility(R.id.widget_dual_rows_container, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_dual_right_empty, View.GONE)
                    views.removeAllViews(R.id.widget_dual_rows_container)

                    val slice = WidgetSnapshotBuilder.selectVisibleRows(snapshot.allTodayTracks, MAX_MINI_ROWS)
                    slice.rows.forEach { track ->
                        val rowViews = RemoteViews(context.packageName, R.layout.widget_item_dual_mini_row)
                        val isPlaying = track.playState == TrackPlayState.NOW_PLAYING
                        val isCompleted = track.playState == TrackPlayState.COMPLETED
                        val accent = palette.trackAccent(track.course.trackColorIndex)

                        if (isPlaying) {
                            WidgetRemoteViewsCompat.applyPanelTint(
                                views = rowViews,
                                viewId = R.id.widget_mini_row_root,
                                colorArgb = palette.activeRowBgArgb,
                                isDark = palette.isDark
                            )
                        } else {
                            rowViews.setInt(R.id.widget_mini_row_root, "setBackgroundResource", 0)
                        }

                        WidgetRemoteViewsCompat.applyAccentBarColor(
                            views = rowViews,
                            viewId = R.id.widget_mini_accent_bar,
                            colorArgb = if (isCompleted) palette.completedTextArgb else accent
                        )

                        val primaryText = if (isCompleted) palette.completedTextArgb else palette.onSurfaceArgb
                        val subText = if (isCompleted) palette.completedTextArgb else palette.mutedTextArgb

                        rowViews.setTextViewText(R.id.widget_mini_time, track.startTime)
                        rowViews.setTextColor(R.id.widget_mini_time, if (isPlaying) palette.primaryArgb else subText)

                        rowViews.setTextViewText(
                            R.id.widget_mini_name,
                            WidgetSnapshotBuilder.cleanCourseTitle(track.course.name)
                        )
                        rowViews.setTextColor(R.id.widget_mini_name, primaryText)

                        val roomOrStatus = WidgetSnapshotBuilder.cleanRoomLabel(track.course.room)
                            .ifBlank { track.course.sectionRangeText() }
                        rowViews.setTextViewText(R.id.widget_mini_room, roomOrStatus)
                        rowViews.setTextColor(R.id.widget_mini_room, subText)

                        views.addView(R.id.widget_dual_rows_container, rowViews)
                    }

                    val moreHint = when {
                        slice.hiddenUpcomingCount > 0 -> "+${slice.hiddenUpcomingCount} 节后续课程"
                        slice.hiddenCompletedCount > 0 -> "已折叠前 ${slice.hiddenCompletedCount} 节已下课"
                        else -> ""
                    }
                    if (moreHint.isNotBlank()) {
                        views.setViewVisibility(R.id.widget_dual_more_hint, View.VISIBLE)
                        views.setTextViewText(R.id.widget_dual_more_hint, moreHint)
                        views.setTextColor(R.id.widget_dual_more_hint, palette.mutedTextArgb)
                    } else {
                        views.setViewVisibility(R.id.widget_dual_more_hint, View.GONE)
                    }
                }

                views.setOnClickPendingIntent(R.id.widget_dual_root, openAppIntent)
                views.setOnClickPendingIntent(R.id.widget_dual_refresh_btn, refreshIntent)

                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
