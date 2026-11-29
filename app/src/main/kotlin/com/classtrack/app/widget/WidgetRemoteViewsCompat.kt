package com.classtrack.app.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import com.classtrack.app.MainActivity
import com.classtrack.app.R

/**
 * 桌面小组件 RemoteViews 兼容工具：
 * 1. API 31+ 使用 setColorStateList 动态着色白色圆角 Shape，零大 Bitmap 内存/Binder 开销；
 * 2. API 26~30 自动回退到静态深/浅色圆角 Drawable，保障兼容性。
 */
object WidgetRemoteViewsCompat {

    fun applyShapeTint(
        views: RemoteViews,
        @IdRes viewId: Int,
        @DrawableRes baseWhiteShapeRes: Int,
        colorArgb: Int,
        isDark: Boolean,
        @DrawableRes fallbackDarkRes: Int,
        @DrawableRes fallbackLightRes: Int
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            views.setInt(viewId, "setBackgroundResource", baseWhiteShapeRes)
            views.setColorStateList(viewId, "setBackgroundTintList", ColorStateList.valueOf(colorArgb))
        } else {
            views.setInt(
                viewId,
                "setBackgroundResource",
                if (isDark) fallbackDarkRes else fallbackLightRes
            )
        }
    }

    fun applyAccentBarColor(
        views: RemoteViews,
        @IdRes viewId: Int,
        colorArgb: Int
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            views.setInt(viewId, "setBackgroundResource", R.drawable.widget_shape_accent_bar)
            views.setColorStateList(viewId, "setBackgroundTintList", ColorStateList.valueOf(colorArgb))
        } else {
            views.setInt(viewId, "setBackgroundColor", colorArgb)
        }
    }

    fun applyDividerColor(
        views: RemoteViews,
        @IdRes viewId: Int,
        colorArgb: Int
    ) {
        views.setInt(viewId, "setBackgroundColor", colorArgb)
    }

    fun applyCardFrame(
        views: RemoteViews,
        @IdRes borderViewId: Int,
        @IdRes surfaceViewId: Int,
        palette: WidgetPalette
    ) {
        applyShapeTint(
            views = views,
            viewId = borderViewId,
            baseWhiteShapeRes = R.drawable.widget_shape_card_border,
            colorArgb = palette.borderArgb,
            isDark = palette.isDark,
            fallbackDarkRes = R.drawable.widget_fallback_card_dark,
            fallbackLightRes = R.drawable.widget_fallback_card_light
        )
        applyShapeTint(
            views = views,
            viewId = surfaceViewId,
            baseWhiteShapeRes = R.drawable.widget_shape_card_surface,
            colorArgb = palette.surfaceArgb,
            isDark = palette.isDark,
            fallbackDarkRes = R.drawable.widget_fallback_card_dark,
            fallbackLightRes = R.drawable.widget_fallback_card_light
        )
    }

    fun applyPanelTint(
        views: RemoteViews,
        @IdRes viewId: Int,
        colorArgb: Int,
        isDark: Boolean
    ) {
        applyShapeTint(
            views = views,
            viewId = viewId,
            baseWhiteShapeRes = R.drawable.widget_shape_sub_panel,
            colorArgb = colorArgb,
            isDark = isDark,
            fallbackDarkRes = R.drawable.widget_fallback_panel_dark,
            fallbackLightRes = R.drawable.widget_fallback_panel_light
        )
    }

    fun applyPillTint(
        views: RemoteViews,
        @IdRes viewId: Int,
        colorArgb: Int,
        isDark: Boolean
    ) {
        applyShapeTint(
            views = views,
            viewId = viewId,
            baseWhiteShapeRes = R.drawable.widget_shape_pill,
            colorArgb = colorArgb,
            isDark = isDark,
            fallbackDarkRes = R.drawable.widget_fallback_pill_dark,
            fallbackLightRes = R.drawable.widget_fallback_pill_light
        )
    }

    fun createOpenAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun createManualRefreshPendingIntent(
        context: Context,
        targetProviderClass: Class<*>,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, targetProviderClass).apply {
            action = WidgetRefreshDispatcher.ACTION_REFRESH_ALL_WIDGETS
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
