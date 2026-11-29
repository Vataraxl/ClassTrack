package com.classtrack.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.util.Log
import com.classtrack.app.data.DataRepository
import com.classtrack.app.system.CourseAlarmWatchdogJobService
import java.time.LocalDate
import java.time.LocalTime

/**
 * 桌面小组件统一刷新调度中心：
 * 一次性生成当日课表快照与主题配色面板，并驱动全部 4 款桌面插件同步重绘。
 */
object WidgetRefreshDispatcher {

    const val ACTION_REFRESH_ALL_WIDGETS = "com.classtrack.app.ACTION_REFRESH_ALL_WIDGETS"
    private const val TAG = "ClassTrackWidget"

    private val providerClasses: List<Class<*>> = listOf(
        ClassTrackWidgetProvider::class.java,
        TodayScheduleListWidgetProvider::class.java,
        TodayDualWidgetProvider::class.java,
        TodayCompactWidgetProvider::class.java
    )

    fun hasAnyActiveWidgets(context: Context): Boolean {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)
        return providerClasses.any { clazz ->
            runCatching {
                manager.getAppWidgetIds(ComponentName(appContext, clazz)).isNotEmpty()
            }.getOrDefault(false)
        }
    }

    @Synchronized
    fun refreshAllWidgets(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)

        val vinylIds = safeGetWidgetIds(manager, appContext, ClassTrackWidgetProvider::class.java)
        val listIds = safeGetWidgetIds(manager, appContext, TodayScheduleListWidgetProvider::class.java)
        val dualIds = safeGetWidgetIds(manager, appContext, TodayDualWidgetProvider::class.java)
        val compactIds = safeGetWidgetIds(manager, appContext, TodayCompactWidgetProvider::class.java)

        if (vinylIds.isEmpty() && listIds.isEmpty() && dualIds.isEmpty() && compactIds.isEmpty()) {
            return
        }

        runCatching {
            CourseAlarmWatchdogJobService.ensureScheduled(appContext)
        }

        val repo = DataRepository.getInstance(appContext)
        val today = LocalDate.now()
        val nowTime = LocalTime.now()
        val snapshot = WidgetSnapshotBuilder.buildSnapshot(
            courses = repo.courses.value,
            timeSlots = repo.timeSlots.value,
            todayDate = today,
            nowTime = nowTime,
            weekResolver = { date -> repo.getEffectiveCurrentWeek(date) }
        )
        val artistTheme = repo.artistTheme.value
        val customConfig = repo.customThemeConfig.value
        val palette = WidgetThemePalette.resolve(artistTheme, customConfig)

        if (vinylIds.isNotEmpty()) {
            runCatching {
                ClassTrackWidgetProvider.updateInstances(
                    context = appContext,
                    appWidgetManager = manager,
                    appWidgetIds = vinylIds,
                    snapshot = snapshot,
                    palette = palette,
                    artistTheme = artistTheme,
                    customConfig = customConfig
                )
            }.onFailure { e ->
                Log.e(TAG, "刷新黑胶焦点小组件失败: ${e.message}", e)
            }
        }

        if (listIds.isNotEmpty()) {
            runCatching {
                TodayScheduleListWidgetProvider.updateInstances(
                    context = appContext,
                    appWidgetManager = manager,
                    appWidgetIds = listIds,
                    snapshot = snapshot,
                    palette = palette
                )
            }.onFailure { e ->
                Log.e(TAG, "刷新今日课表清单小组件失败: ${e.message}", e)
            }
        }

        if (dualIds.isNotEmpty()) {
            runCatching {
                TodayDualWidgetProvider.updateInstances(
                    context = appContext,
                    appWidgetManager = manager,
                    appWidgetIds = dualIds,
                    snapshot = snapshot,
                    palette = palette
                )
            }.onFailure { e ->
                Log.e(TAG, "刷新今日双栏课表小组件失败: ${e.message}", e)
            }
        }

        if (compactIds.isNotEmpty()) {
            runCatching {
                TodayCompactWidgetProvider.updateInstances(
                    context = appContext,
                    appWidgetManager = manager,
                    appWidgetIds = compactIds,
                    snapshot = snapshot,
                    palette = palette
                )
            }.onFailure { e ->
                Log.e(TAG, "刷新今日速览方卡小组件失败: ${e.message}", e)
            }
        }
    }

    private fun safeGetWidgetIds(
        manager: AppWidgetManager,
        context: Context,
        clazz: Class<*>
    ): IntArray {
        return runCatching {
            manager.getAppWidgetIds(ComponentName(context, clazz))
        }.getOrElse { IntArray(0) }
    }
}
