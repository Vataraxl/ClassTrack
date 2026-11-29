package com.classtrack.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.classtrack.app.system.CourseAlarmWatchdogJobService

/**
 * 课轨桌面小组件公共基类：
 * 统一处理桌面添加、尺寸拖拽、跨日/改时自动重绘与手动点击刷新。
 */
abstract class BaseClassTrackWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        runCatching {
            CourseAlarmWatchdogJobService.ensureScheduled(context.applicationContext)
        }
        WidgetRefreshDispatcher.refreshAllWidgets(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        WidgetRefreshDispatcher.refreshAllWidgets(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        WidgetRefreshDispatcher.refreshAllWidgets(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            WidgetRefreshDispatcher.ACTION_REFRESH_ALL_WIDGETS,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                WidgetRefreshDispatcher.refreshAllWidgets(context)
            }
        }
    }
}
