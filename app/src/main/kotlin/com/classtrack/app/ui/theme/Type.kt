package com.classtrack.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.classtrack.app.R
import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.CustomThemeConfig
import com.classtrack.app.data.model.ThemeFontPreset

/**
 * 全局光学排版基底：
 * - 关闭旧版 Android 额外上下字体内边距（includeFontPadding = false），根治中英混排在按钮/时间轴/列表中的垂直偏移；
 * - 行高严格按字形中心对齐，保证单行/多行节奏一致。
 */
@Suppress("DEPRECATION")
val OpticalPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)

val OpticalLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

/**
 * ClassTrack 混合可变无衬线字体族（APK 增量 < 50 KB）：
 * - 拉丁字母、阿拉伯数字与常用标点走官方 SIL OFL 1.1 `Plus Jakarta Sans` 可变子集（支持 wght 200..800 与 OpenType tnum/kern/liga）；
 * - 中文 CJK 字符按同字重无损回退至设备原生系统中文黑体（MiSans / HarmonyOS Sans / OPPO Sans / Noto Sans CJK），零豆腐块、零臃肿体积。
 */
@OptIn(ExperimentalTextApi::class)
val ClassTrackSans: FontFamily = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans_var,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.plus_jakarta_sans_var,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.plus_jakarta_sans_var,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.plus_jakarta_sans_var,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Medium),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.SemiBold),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Bold)
)

/**
 * 杂志衬线展示字体族（Lora 可变子集 + 系统衬线中文回退）：文艺黑胶 / 手记专辑风格
 */
@OptIn(ExperimentalTextApi::class)
val ClassTrackSerif: FontFamily = FontFamily(
    Font(
        resId = R.font.lora_var,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.lora_var,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.lora_var,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.lora_var,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(DeviceFontFamilyName("serif"), weight = FontWeight.Normal),
    Font(DeviceFontFamilyName("serif"), weight = FontWeight.Medium),
    Font(DeviceFontFamilyName("serif"), weight = FontWeight.SemiBold),
    Font(DeviceFontFamilyName("serif"), weight = FontWeight.Bold)
)

/**
 * 复古潮黑展示字体族（Space Grotesk 可变子集 + 系统黑体中文回退）：R&B 律动 / 极简几何张力
 */
@OptIn(ExperimentalTextApi::class)
val ClassTrackGrotesk: FontFamily = FontFamily(
    Font(
        resId = R.font.space_grotesk_var,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.space_grotesk_var,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.space_grotesk_var,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.space_grotesk_var,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Medium),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.SemiBold),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Bold)
)

/**
 * 精密等宽数字与音轨字体族（JetBrains Mono 可变子集 + 系统干净黑体中文回退，绝不套 Droid Mono 破坏汉字基线）
 */
@OptIn(ExperimentalTextApi::class)
val ClassTrackMono: FontFamily = FontFamily(
    Font(
        resId = R.font.jetbrains_mono_var,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.jetbrains_mono_var,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.jetbrains_mono_var,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.jetbrains_mono_var,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    ),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Medium),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.SemiBold),
    Font(DeviceFontFamilyName("sans-serif"), weight = FontWeight.Bold)
)

/**
 * 解析展示标题字体族：SERIF 用杂志衬线、GROTESK 用复古潮黑、MONO 用精密等宽、SANS 用现代无衬线
 */
fun displayFontFamilyFor(preset: ThemeFontPreset): FontFamily = when (preset) {
    ThemeFontPreset.SANS -> ClassTrackSans
    ThemeFontPreset.SERIF -> ClassTrackSerif
    ThemeFontPreset.GROTESK -> ClassTrackGrotesk
    ThemeFontPreset.MONO -> ClassTrackMono
}

/**
 * 解析时间轴/日期/节次数字字体族：SERIF 保持与标题协调且数字读感干净，GROTESK/MONO 突显仪器几何质感
 */
fun numericFontFamilyFor(preset: ThemeFontPreset): FontFamily = when (preset) {
    ThemeFontPreset.SANS -> ClassTrackSans
    ThemeFontPreset.SERIF -> ClassTrackSerif
    ThemeFontPreset.GROTESK -> ClassTrackGrotesk
    ThemeFontPreset.MONO -> ClassTrackMono
}

/**
 * 将页首标题/小节标题切换至当前主题匹配字体族
 */
fun TextStyle.withDisplayFont(preset: ThemeFontPreset): TextStyle =
    copy(fontFamily = displayFontFamilyFor(preset))

/**
 * 将时间刻度与等宽数字切换至当前主题匹配字体族并保留 tnum 对齐
 */
fun TextStyle.withNumericFont(preset: ThemeFontPreset): TextStyle =
    copy(fontFamily = numericFontFamilyFor(preset), fontFeatureSettings = "tnum")

/**
 * 启用 OpenType 等宽表格数字（tnum），用于时间轴、节次、周次、日期与步进数值，杜绝列对齐锯齿与倒计时抖动。
 */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

/**
 * 跨页面统一语义排版样式（供课表网格、日视图、设置分组列表、主题工作室与弹窗直接调用，彻底消灭散装硬编码字号）。
 */
object ClassTrackTextStyles {
    /** 页首主标题锚点（24sp SemiBold，含等宽数字） */
    val pageDisplay: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    /** 二级页/弹窗/分节主标题（20sp SemiBold，含等宽数字） */
    val sectionTitle: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    /** 原生分组列表外置组标题（12sp Medium，+0.2sp 微呼吸字距） */
    val groupHeader: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.2.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    /** 列表主行标题 / 日视图课程主名（15sp Medium，1.47x 中文行高） */
    val rowTitle: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    /** 辅助正文与次级值（13sp Normal，1.46x 中文行高） */
    val bodySecondary: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.05.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    /** 组底脚注、次级说明与元数据（12sp Normal，1.50x 中文行高） */
    val caption: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    /** 课表左侧节次号与日期序数（11sp Medium，强制 tnum） */
    val axisNumber: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    /** 课表左侧起止时刻刻度（9.5sp Normal，强制 tnum） */
    val axisTime: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Normal,
        fontSize = 9.5.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    /** 周课表紧凑课程块主课程名（11.5sp SemiBold，紧凑防折碎） */
    val courseTitle: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    /** 周课表紧凑课程块教室/元信息（10sp Normal，强制 tnum） */
    val courseMeta: TextStyle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.05.sp,
        fontFeatureSettings = "tnum",
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )
}

/**
 * 现代移动端光学排版系统（完整覆盖 Material 3 全部 15 个槽位）：
 * - 依据用户字体覆写 > 自定义主题 fontStyle > 内置主题 defaultStyleSpec 解析 4 套字体族，正文恒定清晰可读；
 * - 严禁对中文正文强套 Droid Sans Mono；严格收敛至 7 档整数光学字阶与 1.42x–1.50x 中文行高。
 */
fun buildArtistTypography(
    theme: ArtistTheme,
    customTheme: CustomThemeConfig? = null,
    fontOverride: ThemeFontPreset? = null
): Typography {
    val resolvedFont = fontOverride ?: if (theme == ArtistTheme.CUSTOM_JSON) {
        ThemeFontPreset.fromCode(customTheme?.fontStyle)
    } else {
        theme.defaultStyleSpec.fontPreset
    }

    // 正文在 SERIF 下保持 ClassTrackSans 形成杂志混排；GROTESK / MONO 时在展示与数字位呈现鲜明气质且正文稳固可读
    val bodyFamily = when (resolvedFont) {
        ThemeFontPreset.SERIF -> ClassTrackSans
        ThemeFontPreset.GROTESK -> ClassTrackGrotesk
        else -> ClassTrackSans
    }
    val displayFamily = displayFontFamilyFor(resolvedFont)
    val displayNumericFeatures = "tnum"
    val bodyNumericFeatures = if (resolvedFont == ThemeFontPreset.MONO) "tnum" else null

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.15).sp,
            fontFeatureSettings = displayNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = displayNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = displayNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = displayNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = displayNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = displayNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = displayNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        titleMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 23.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = bodyNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = bodyNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = bodyNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            letterSpacing = 0.05.sp,
            fontFeatureSettings = bodyNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.1.sp,
            fontFeatureSettings = bodyNumericFeatures,
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.05.sp,
            fontFeatureSettings = "tnum",
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.15.sp,
            fontFeatureSettings = "tnum",
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 0.1.sp,
            fontFeatureSettings = "tnum",
            platformStyle = OpticalPlatformTextStyle,
            lineHeightStyle = OpticalLineHeightStyle
        )
    )
}
