package com.classtrack.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.classtrack.app.R
import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.CustomThemeConfig
import com.classtrack.app.data.model.DefaultPresets
import com.classtrack.app.data.model.LyricQuote

/**
 * 《课轨》桌面焦点音轨与歌词小组件 Provider (4×2)：
 * 展示当前或下一轨课程实时状态、同步真实教学周与全主题双语歌词签。
 */
class ClassTrackWidgetProvider : BaseClassTrackWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_WIDGET_LYRIC) {
            val prefs = context.getSharedPreferences("classtrack_prefs", Context.MODE_PRIVATE)
            val currentIdx = prefs.getInt("widget_lyric_idx", 0)
            prefs.edit().putInt("widget_lyric_idx", currentIdx + 1).apply()
            WidgetRefreshDispatcher.refreshAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_NEXT_WIDGET_LYRIC = "com.classtrack.app.ACTION_NEXT_WIDGET_LYRIC"

        fun refreshAllWidgets(context: Context) {
            WidgetRefreshDispatcher.refreshAllWidgets(context)
        }

        internal fun updateInstances(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            snapshot: TodayWidgetSnapshot,
            palette: WidgetPalette,
            artistTheme: ArtistTheme,
            customConfig: CustomThemeConfig
        ) {
            val prefs = context.getSharedPreferences("classtrack_prefs", Context.MODE_PRIVATE)
            val lyricIdx = prefs.getInt("widget_lyric_idx", 0)
            val lyric = pickLyric(artistTheme, customConfig, lyricIdx)

            val openAppIntent = WidgetRemoteViewsCompat.createOpenAppPendingIntent(context, 100)
            val nextLyricIntent = Intent(context, ClassTrackWidgetProvider::class.java).apply {
                action = ACTION_NEXT_WIDGET_LYRIC
            }
            val nextLyricPending = PendingIntent.getBroadcast(
                context,
                101,
                nextLyricIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_classtrack_vinyl)

                WidgetRemoteViewsCompat.applyCardFrame(
                    views = views,
                    borderViewId = R.id.widget_root,
                    surfaceViewId = R.id.widget_card_surface,
                    palette = palette
                )
                WidgetRemoteViewsCompat.applyPanelTint(
                    views = views,
                    viewId = R.id.widget_focus_panel,
                    colorArgb = palette.surfaceElevatedArgb,
                    isDark = palette.isDark
                )
                WidgetRemoteViewsCompat.applyPillTint(
                    views = views,
                    viewId = R.id.widget_status_pill,
                    colorArgb = palette.pillBgArgb,
                    isDark = palette.isDark
                )

                views.setTextViewText(
                    R.id.widget_badge,
                    "${palette.themeTitle} · ${snapshot.weekdayLabel} · ${snapshot.weekBadgeText}"
                )
                views.setTextColor(R.id.widget_badge, palette.primaryArgb)

                views.setTextViewText(R.id.widget_status_pill, snapshot.summaryBadgeText)
                views.setTextColor(R.id.widget_status_pill, palette.pillTextArgb)
                views.setTextColor(R.id.widget_next_lyric_btn, palette.mutedTextArgb)

                val focus = snapshot.focusTrack
                if (focus != null) {
                    val accent = palette.trackAccent(focus.course.trackColorIndex)
                    WidgetRemoteViewsCompat.applyAccentBarColor(views, R.id.widget_focus_accent_bar, accent)

                    val title = WidgetSnapshotBuilder.cleanCourseTitle(focus.course.name)
                    views.setTextViewText(R.id.widget_course_title, title)
                    views.setTextColor(R.id.widget_course_title, palette.onSurfaceArgb)

                    val cleanRoom = WidgetSnapshotBuilder.cleanRoomLabel(focus.course.room)
                    val meta = listOfNotNull(
                        "${focus.startTime}-${focus.endTime}",
                        focus.course.sectionRangeText(),
                        cleanRoom.ifBlank { null },
                        snapshot.focusStatusLabel
                    ).joinToString(" · ")
                    views.setTextViewText(R.id.widget_course_meta, meta)
                    views.setTextColor(R.id.widget_course_meta, palette.mutedTextArgb)
                } else {
                    WidgetRemoteViewsCompat.applyAccentBarColor(
                        views,
                        R.id.widget_focus_accent_bar,
                        palette.primaryArgb
                    )
                    views.setTextViewText(R.id.widget_course_title, "今日无课")
                    views.setTextColor(R.id.widget_course_title, palette.onSurfaceArgb)
                    views.setTextViewText(R.id.widget_course_meta, snapshot.tomorrowPreviewText)
                    views.setTextColor(R.id.widget_course_meta, palette.mutedTextArgb)
                }

                views.setTextViewText(
                    R.id.widget_lyric_jp,
                    "「${lyric.japaneseLyric}」— ${lyric.songTitle}"
                )
                views.setTextColor(R.id.widget_lyric_jp, palette.onSurfaceArgb)

                views.setTextViewText(
                    R.id.widget_lyric_cn,
                    lyric.chineseTranslation.ifBlank { palette.artistName }
                )
                views.setTextColor(R.id.widget_lyric_cn, palette.mutedTextArgb)

                views.setOnClickPendingIntent(R.id.widget_root, openAppIntent)
                views.setOnClickPendingIntent(R.id.widget_next_lyric_btn, nextLyricPending)

                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        private fun pickLyric(
            theme: ArtistTheme,
            customConfig: CustomThemeConfig,
            lyricIdx: Int
        ): LyricQuote {
            if (theme == ArtistTheme.CUSTOM_JSON && customConfig.customLyrics.isNotEmpty()) {
                val item = customConfig.customLyrics[lyricIdx.mod(customConfig.customLyrics.size)]
                return LyricQuote(
                    id = 900 + lyricIdx,
                    artistTheme = ArtistTheme.CUSTOM_JSON,
                    songTitle = item.songTitle,
                    japaneseLyric = item.japaneseLyric,
                    chineseTranslation = item.chineseTranslation,
                    moodTag = customConfig.themeName
                )
            }
            val list = DefaultPresets.defaultLyrics.filter { it.artistTheme == theme }
                .ifEmpty { DefaultPresets.defaultLyrics }
            return list[lyricIdx.mod(list.size)]
        }
    }
}
