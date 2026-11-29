package com.classtrack.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.classtrack.app.R
import com.classtrack.app.data.model.TrackPlayState

/**
 * 《课轨》今日课表清单桌面小组件 (4×3，支持竖向与横向自由缩放)：
 * 纵向展示当日全部课程时段、教室位置与实时上下课状态，超长课表自动优先保留上课中与待上课程。
 */
class TodayScheduleListWidgetProvider : BaseClassTrackWidgetProvider() {

    companion object {
        internal fun updateInstances(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            snapshot: TodayWidgetSnapshot,
            palette: WidgetPalette
        ) {
            val openAppIntent = WidgetRemoteViewsCompat.createOpenAppPendingIntent(context, 200)
            val refreshIntent = WidgetRemoteViewsCompat.createManualRefreshPendingIntent(
                context = context,
                targetProviderClass = TodayScheduleListWidgetProvider::class.java,
                requestCode = 201
            )

            appWidgetIds.forEach { widgetId ->
                val options = appWidgetManager.getAppWidgetOptions(widgetId)
                val maxHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
                val maxRows = resolveMaxRows(maxHeightDp)

                val views = RemoteViews(context.packageName, R.layout.widget_today_list)
                WidgetRemoteViewsCompat.applyCardFrame(
                    views = views,
                    borderViewId = R.id.widget_list_root,
                    surfaceViewId = R.id.widget_list_surface,
                    palette = palette
                )
                WidgetRemoteViewsCompat.applyPillTint(
                    views = views,
                    viewId = R.id.widget_list_summary_pill,
                    colorArgb = palette.pillBgArgb,
                    isDark = palette.isDark
                )
                WidgetRemoteViewsCompat.applyDividerColor(views, R.id.widget_list_divider, palette.dividerArgb)

                views.setTextViewText(
                    R.id.widget_list_date_title,
                    "${snapshot.weekdayLabel} · ${snapshot.dateShortText}"
                )
                views.setTextColor(R.id.widget_list_date_title, palette.onSurfaceArgb)

                views.setTextViewText(R.id.widget_list_week_tag, snapshot.weekBadgeText)
                views.setTextColor(R.id.widget_list_week_tag, palette.primaryArgb)

                views.setTextViewText(R.id.widget_list_summary_pill, snapshot.summaryBadgeText)
                views.setTextColor(R.id.widget_list_summary_pill, palette.pillTextArgb)

                views.setInt(R.id.widget_list_refresh_icon, "setColorFilter", palette.mutedTextArgb)

                if (snapshot.allTodayTracks.isEmpty()) {
                    views.setViewVisibility(R.id.widget_list_rows_container, View.GONE)
                    views.setViewVisibility(R.id.widget_list_empty_panel, View.VISIBLE)
                    WidgetRemoteViewsCompat.applyPanelTint(
                        views = views,
                        viewId = R.id.widget_list_empty_panel,
                        colorArgb = palette.surfaceElevatedArgb,
                        isDark = palette.isDark
                    )
                    views.setTextViewText(R.id.widget_list_empty_title, "今日无课")
                    views.setTextColor(R.id.widget_list_empty_title, palette.onSurfaceArgb)
                    views.setTextViewText(R.id.widget_list_empty_subtitle, snapshot.tomorrowPreviewText)
                    views.setTextColor(R.id.widget_list_empty_subtitle, palette.mutedTextArgb)
                    views.setTextViewText(R.id.widget_list_footer, "${palette.themeTitle} · ${snapshot.weekBadgeText}")
                    views.setTextColor(R.id.widget_list_footer, palette.mutedTextArgb)
                } else {
                    views.setViewVisibility(R.id.widget_list_rows_container, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_list_empty_panel, View.GONE)
                    views.removeAllViews(R.id.widget_list_rows_container)

                    val slice = WidgetSnapshotBuilder.selectVisibleRows(snapshot.allTodayTracks, maxRows)
                    slice.rows.forEach { track ->
                        val rowViews = RemoteViews(context.packageName, R.layout.widget_item_today_row)
                        val isPlaying = track.playState == TrackPlayState.NOW_PLAYING
                        val isCompleted = track.playState == TrackPlayState.COMPLETED
                        val accent = palette.trackAccent(track.course.trackColorIndex)

                        if (isPlaying) {
                            WidgetRemoteViewsCompat.applyPanelTint(
                                views = rowViews,
                                viewId = R.id.widget_row_root,
                                colorArgb = palette.activeRowBgArgb,
                                isDark = palette.isDark
                            )
                        } else {
                            rowViews.setInt(R.id.widget_row_root, "setBackgroundResource", 0)
                        }

                        WidgetRemoteViewsCompat.applyAccentBarColor(
                            views = rowViews,
                            viewId = R.id.widget_row_accent_bar,
                            colorArgb = if (isCompleted) palette.completedTextArgb else accent
                        )

                        val primaryText = if (isCompleted) palette.completedTextArgb else palette.onSurfaceArgb
                        val subText = if (isCompleted) palette.completedTextArgb else palette.mutedTextArgb

                        rowViews.setTextViewText(R.id.widget_row_start_time, track.startTime)
                        rowViews.setTextColor(R.id.widget_row_start_time, primaryText)

                        rowViews.setTextViewText(R.id.widget_row_end_time, track.endTime)
                        rowViews.setTextColor(R.id.widget_row_end_time, subText)

                        rowViews.setTextViewText(
                            R.id.widget_row_course_name,
                            WidgetSnapshotBuilder.cleanCourseTitle(track.course.name)
                        )
                        rowViews.setTextColor(R.id.widget_row_course_name, primaryText)

                        val cleanRoom = WidgetSnapshotBuilder.cleanRoomLabel(track.course.room)
                        val roomMeta = listOfNotNull(
                            cleanRoom.ifBlank { null },
                            track.course.sectionRangeText()
                        ).joinToString(" · ")
                        rowViews.setTextViewText(R.id.widget_row_room_meta, roomMeta)
                        rowViews.setTextColor(R.id.widget_row_room_meta, subText)

                        rowViews.setTextViewText(
                            R.id.widget_row_status,
                            WidgetSnapshotBuilder.formatRowStatusText(track)
                        )
                        if (isPlaying) {
                            WidgetRemoteViewsCompat.applyPillTint(
                                views = rowViews,
                                viewId = R.id.widget_row_status,
                                colorArgb = palette.pillBgArgb,
                                isDark = palette.isDark
                            )
                            rowViews.setTextColor(R.id.widget_row_status, palette.pillTextArgb)
                        } else {
                            rowViews.setInt(R.id.widget_row_status, "setBackgroundResource", 0)
                            rowViews.setTextColor(
                                R.id.widget_row_status,
                                if (isCompleted) palette.completedTextArgb else accent
                            )
                        }

                        views.addView(R.id.widget_list_rows_container, rowViews)
                    }

                    val footerText = when {
                        slice.hiddenUpcomingCount > 0 ->
                            "+${slice.hiddenUpcomingCount} 节后续课程（共 ${snapshot.totalCount} 节）"
                        slice.hiddenCompletedCount > 0 ->
                            "已折叠前 ${slice.hiddenCompletedCount} 节 · ${snapshot.tomorrowPreviewText}"
                        else -> snapshot.tomorrowPreviewText
                    }
                    views.setTextViewText(R.id.widget_list_footer, footerText)
                    views.setTextColor(R.id.widget_list_footer, palette.mutedTextArgb)
                }

                views.setOnClickPendingIntent(R.id.widget_list_root, openAppIntent)
                views.setOnClickPendingIntent(R.id.widget_list_refresh_btn, refreshIntent)

                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        private fun resolveMaxRows(maxHeightDp: Int): Int {
            return when {
                maxHeightDp in 1..155 -> 3
                maxHeightDp in 156..195 -> 4
                maxHeightDp >= 260 -> 6
                else -> 5
            }
        }
    }
}
