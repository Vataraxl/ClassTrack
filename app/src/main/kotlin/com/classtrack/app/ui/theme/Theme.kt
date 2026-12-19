package com.classtrack.app.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.CornerStyle
import com.classtrack.app.data.model.CourseCardStyle
import com.classtrack.app.data.model.CustomThemeConfig
import com.classtrack.app.data.model.GridStyle
import com.classtrack.app.data.model.ThemeFontPreset
import com.classtrack.app.data.model.ThemeStyleOverride
import com.classtrack.app.data.model.UiStyle

fun parseHexColor(hex: String, fallback: Color): Color {
    val clean = hex.trim().removePrefix("#").removePrefix("0x").removePrefix("0X")
    return runCatching {
        when (clean.length) {
            6 -> Color(("FF$clean").toLong(16))
            8 -> Color(clean.toLong(16))
            else -> fallback
        }
    }.getOrDefault(fallback)
}

/**
 * 标记当前页面/Tab 是否处于前台激活态（由 MainScreen KeepAliveTabLayer 向下提供）：
 * 后台隐藏的保活 Tab 内动效（如主题工作台黑胶盘旋转）应消费此状态自动停转，杜绝隐性 120Hz 空转耗电。
 */
val LocalIsTabActive = compositionLocalOf { true }

@Immutable
data class ClassTrackVisuals(
    val artistTheme: ArtistTheme,
    val themeDisplayName: String,
    val artistDisplayName: String,
    val isDark: Boolean,
    val cardBorderColor: Color,
    val mutedTextColor: Color,
    val cardCornerRadius: Dp,
    val trackBackgroundPalette: List<Color>,
    val trackAccentPalette: List<Color>,
    val uiStyle: UiStyle = UiStyle.CLASSIC,
    val glassPalette: GlassThemePalette = LiquidGlassDefaults.paletteFor(artistTheme, isDark),
    val fontPreset: ThemeFontPreset = ThemeFontPreset.SANS,
    val courseCardStyle: CourseCardStyle = CourseCardStyle.SOFT_TINT,
    val gridStyle: GridStyle = GridStyle.HAIRLINE,
    val cellCornerRadius: Dp = 9.dp
) {
    val isGlass: Boolean get() = uiStyle == UiStyle.GLASS

    /** L4 模态弹窗 / 底抽统一背景压暗 Scrim 色 */
    val scrimColor: Color
        get() = if (isDark) {
            Color.Black.copy(alpha = if (isGlass) 0.62f else 0.58f)
        } else {
            Color.Black.copy(alpha = if (isGlass) 0.38f else 0.36f)
        }

    /** L1 内凹槽经典模式底色（深色比 L2 surface 更暗实现真内凹，浅色取柔和 surfaceVariant） */
    fun recessedSurfaceColor(colorScheme: ColorScheme): Color = if (isDark) {
        lerp(colorScheme.background, Color.Black, 0.24f).copy(alpha = 0.78f)
    } else {
        colorScheme.surfaceVariant.copy(alpha = 0.62f)
    }

    /** L4 模态弹窗 / 底抽经典模式底色（深色明显高于 L2 surface，避免与底层融为一体） */
    fun modalSurfaceColor(colorScheme: ColorScheme): Color = if (isDark) {
        lerp(colorScheme.surface, colorScheme.surfaceVariant, 0.35f)
    } else {
        colorScheme.surface
    }

    /** Classic 模式 L2 卡片精雕轻描边（深色顶微亮底柔暗，浅色克制发丝边） */
    val classicCardBorder: BorderStroke
        get() = if (isDark) {
            BorderStroke(
                width = 0.55.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f),
                        cardBorderColor.copy(alpha = 0.28f)
                    )
                )
            )
        } else {
            BorderStroke(
                width = 0.5.dp,
                color = cardBorderColor.copy(alpha = 0.36f)
            )
        }

    fun trackBackground(index: Int): Color =
        trackBackgroundPalette[index.mod(trackBackgroundPalette.size.coerceAtLeast(1))]

    fun trackAccent(index: Int): Color =
        trackAccentPalette[index.mod(trackAccentPalette.size.coerceAtLeast(1))]

    val glassCardBorder: BorderStroke
        get() = BorderStroke(
            width = 0.75.dp,
            brush = Brush.linearGradient(
                0.0f to glassPalette.specularHighlightTint.copy(alpha = if (isDark) 0.28f else 0.85f),
                0.45f to glassPalette.specularHighlightTint.copy(alpha = if (isDark) 0.07f else 0.28f),
                1.0f to glassPalette.secondaryCausticTint.copy(alpha = if (isDark) 0.15f else 0.52f)
            )
        )

    fun glassAccentBorder(accent: Color, width: Dp = 0.95.dp): BorderStroke =
        BorderStroke(
            width = width,
            brush = Brush.linearGradient(
                0.0f to accent.copy(alpha = if (isDark) 0.46f else 0.55f),
                0.5f to glassPalette.specularHighlightTint.copy(alpha = if (isDark) 0.22f else 0.65f),
                1.0f to accent.copy(alpha = if (isDark) 0.30f else 0.40f)
            )
        )
}

// 使用 compositionLocalOf 而非 staticCompositionLocalOf，配合全局主题色渐变时仅重组读取方
val LocalClassTrackVisuals = compositionLocalOf {
    ClassTrackVisuals(
        artistTheme = ArtistTheme.JAY_CHOU,
        themeDisplayName = ArtistTheme.JAY_CHOU.displayName,
        artistDisplayName = ArtistTheme.JAY_CHOU.artistName,
        isDark = false,
        cardBorderColor = JayBorder,
        mutedTextColor = JayMutedText,
        cardCornerRadius = 16.dp,
        trackBackgroundPalette = JayTrackPalette,
        trackAccentPalette = JayTrackAccentPalette,
        uiStyle = UiStyle.CLASSIC,
        glassPalette = LiquidGlassDefaults.JayChouGlassPalette
    )
}

private val ZtmyColorScheme = darkColorScheme(
    primary = ZtmyPrimary,
    onPrimary = Color(0xFF041E13),
    primaryContainer = ZtmySurfaceVariant,
    onPrimaryContainer = ZtmyPrimary,
    secondary = ZtmySecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF351527),
    onSecondaryContainer = Color(0xFFFFB3C8),
    tertiary = ZtmyTertiary,
    background = ZtmyBackground,
    onBackground = ZtmyOnBackground,
    surface = ZtmySurface,
    onSurface = ZtmyOnSurface,
    surfaceVariant = ZtmySurfaceVariant,
    onSurfaceVariant = ZtmyMutedText,
    outline = ZtmyBorder
)

private val YorushikaColorScheme = lightColorScheme(
    primary = YoruPrimary,
    onPrimary = Color.White,
    primaryContainer = YoruSurfaceVariant,
    onPrimaryContainer = YoruPrimary,
    secondary = YoruSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9F3EE),
    onSecondaryContainer = Color(0xFF0D4F48),
    tertiary = YoruTertiary,
    background = YoruBackground,
    onBackground = YoruOnBackground,
    surface = YoruSurface,
    onSurface = YoruOnSurface,
    surfaceVariant = YoruSurfaceVariant,
    onSurfaceVariant = YoruMutedText,
    outline = YoruBorder
)

private val FujiiKazeColorScheme = lightColorScheme(
    primary = KazePrimary,
    onPrimary = Color.White,
    primaryContainer = KazeSurfaceVariant,
    onPrimaryContainer = KazePrimary,
    secondary = KazeSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEEE4),
    onSecondaryContainer = Color(0xFF17402D),
    tertiary = KazeTertiary,
    background = KazeBackground,
    onBackground = KazeOnBackground,
    surface = KazeSurface,
    onSurface = KazeOnSurface,
    surfaceVariant = KazeSurfaceVariant,
    onSurfaceVariant = KazeMutedText,
    outline = KazeBorder
)

private val JayChouColorScheme = lightColorScheme(
    primary = JayPrimary,
    onPrimary = Color.White,
    primaryContainer = JaySurfaceVariant,
    onPrimaryContainer = JayPrimary,
    secondary = JaySecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDECE6),
    onSecondaryContainer = Color(0xFF15382E),
    tertiary = JayTertiary,
    background = JayBackground,
    onBackground = JayOnBackground,
    surface = JaySurface,
    onSurface = JayOnSurface,
    surfaceVariant = JaySurfaceVariant,
    onSurfaceVariant = JayMutedText,
    outline = JayBorder
)

private val DavidTaoColorScheme = darkColorScheme(
    primary = TaoPrimary,
    onPrimary = Color(0xFF1F0A00),
    primaryContainer = TaoSurfaceVariant,
    onPrimaryContainer = TaoPrimary,
    secondary = TaoSecondary,
    onSecondary = Color(0xFF1E1300),
    secondaryContainer = Color(0xFF33240C),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = TaoTertiary,
    background = TaoBackground,
    onBackground = TaoOnBackground,
    surface = TaoSurface,
    onSurface = TaoOnSurface,
    surfaceVariant = TaoSurfaceVariant,
    onSurfaceVariant = TaoMutedText,
    outline = TaoBorder
)

private val TaylorSwiftColorScheme = darkColorScheme(
    primary = SwiftPrimary,
    onPrimary = Color(0xFF280619),
    primaryContainer = SwiftSurfaceVariant,
    onPrimaryContainer = SwiftPrimary,
    secondary = SwiftSecondary,
    onSecondary = Color(0xFF1B0B3B),
    secondaryContainer = Color(0xFF2B2152),
    onSecondaryContainer = Color(0xFFDDD6FE),
    tertiary = SwiftTertiary,
    background = SwiftBackground,
    onBackground = SwiftOnBackground,
    surface = SwiftSurface,
    onSurface = SwiftOnSurface,
    surfaceVariant = SwiftSurfaceVariant,
    onSurfaceVariant = SwiftMutedText,
    outline = SwiftBorder
)

private val AespaColorScheme = darkColorScheme(
    primary = AespaPrimary,
    onPrimary = Color(0xFF21073B),
    primaryContainer = AespaSurfaceVariant,
    onPrimaryContainer = AespaPrimary,
    secondary = AespaSecondary,
    onSecondary = Color(0xFF04262E),
    secondaryContainer = Color(0xFF10313D),
    onSecondaryContainer = Color(0xFFA5F3FC),
    tertiary = AespaTertiary,
    background = AespaBackground,
    onBackground = AespaOnBackground,
    surface = AespaSurface,
    onSurface = AespaOnSurface,
    surfaceVariant = AespaSurfaceVariant,
    onSurfaceVariant = AespaMutedText,
    outline = AespaBorder
)

private val FayeWongColorScheme = darkColorScheme(
    primary = FayePrimary,
    onPrimary = Color(0xFF042320),
    primaryContainer = FayeSurfaceVariant,
    onPrimaryContainer = FayePrimary,
    secondary = FayeSecondary,
    onSecondary = Color(0xFF330814),
    secondaryContainer = Color(0xFF361A23),
    onSecondaryContainer = Color(0xFFFFD6DF),
    tertiary = FayeTertiary,
    background = FayeBackground,
    onBackground = FayeOnBackground,
    surface = FayeSurface,
    onSurface = FayeOnSurface,
    surfaceVariant = FayeSurfaceVariant,
    onSurfaceVariant = FayeMutedText,
    outline = FayeBorder
)

private val EasonChanColorScheme = lightColorScheme(
    primary = EasonPrimary,
    onPrimary = Color.White,
    primaryContainer = EasonSurfaceVariant,
    onPrimaryContainer = EasonPrimary,
    secondary = EasonSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE8EE),
    onSecondaryContainer = Color(0xFF133344),
    tertiary = EasonTertiary,
    background = EasonBackground,
    onBackground = EasonOnBackground,
    surface = EasonSurface,
    onSurface = EasonOnSurface,
    surfaceVariant = EasonSurfaceVariant,
    onSurfaceVariant = EasonMutedText,
    outline = EasonBorder
)

private val TheWeekndColorScheme = darkColorScheme(
    primary = WeekndPrimary,
    onPrimary = Color(0xFF330612),
    primaryContainer = WeekndSurfaceVariant,
    onPrimaryContainer = WeekndPrimary,
    secondary = WeekndSecondary,
    onSecondary = Color(0xFF2B1304),
    secondaryContainer = Color(0xFF382012),
    onSecondaryContainer = Color(0xFFFFDEC8),
    tertiary = WeekndTertiary,
    background = WeekndBackground,
    onBackground = WeekndOnBackground,
    surface = WeekndSurface,
    onSurface = WeekndOnSurface,
    surfaceVariant = WeekndSurfaceVariant,
    onSurfaceVariant = WeekndMutedText,
    outline = WeekndBorder
)

private val FrankOceanColorScheme = lightColorScheme(
    primary = FrankPrimary,
    onPrimary = Color.White,
    primaryContainer = FrankSurfaceVariant,
    onPrimaryContainer = FrankPrimary,
    secondary = FrankSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE5DC),
    onSecondaryContainer = Color(0xFF7C2808),
    tertiary = FrankTertiary,
    background = FrankBackground,
    onBackground = FrankOnBackground,
    surface = FrankSurface,
    onSurface = FrankOnSurface,
    surfaceVariant = FrankSurfaceVariant,
    onSurfaceVariant = FrankMutedText,
    outline = FrankBorder
)

private val LanaDelReyColorScheme = lightColorScheme(
    primary = LanaPrimary,
    onPrimary = Color.White,
    primaryContainer = LanaSurfaceVariant,
    onPrimaryContainer = LanaPrimary,
    secondary = LanaSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE0E6),
    onSecondaryContainer = Color(0xFF7A0D28),
    tertiary = LanaTertiary,
    background = LanaBackground,
    onBackground = LanaOnBackground,
    surface = LanaSurface,
    onSurface = LanaOnSurface,
    surfaceVariant = LanaSurfaceVariant,
    onSurfaceVariant = LanaMutedText,
    outline = LanaBorder
)

private val NewJeansColorScheme = lightColorScheme(
    primary = NewJeansPrimary,
    onPrimary = Color.White,
    primaryContainer = NewJeansSurfaceVariant,
    onPrimaryContainer = NewJeansPrimary,
    secondary = NewJeansSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE2EE),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = NewJeansTertiary,
    background = NewJeansBackground,
    onBackground = NewJeansOnBackground,
    surface = NewJeansSurface,
    onSurface = NewJeansOnSurface,
    surfaceVariant = NewJeansSurfaceVariant,
    onSurfaceVariant = NewJeansMutedText,
    outline = NewJeansBorder
)

private val IuColorScheme = lightColorScheme(
    primary = IuPrimary,
    onPrimary = Color.White,
    primaryContainer = IuSurfaceVariant,
    onPrimaryContainer = IuPrimary,
    secondary = IuSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE2EE),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = IuTertiary,
    background = IuBackground,
    onBackground = IuOnBackground,
    surface = IuSurface,
    onSurface = IuOnSurface,
    surfaceVariant = IuSurfaceVariant,
    onSurfaceVariant = IuMutedText,
    outline = IuBorder
)

private val BlackpinkColorScheme = darkColorScheme(
    primary = BlackpinkPrimary,
    onPrimary = Color(0xFF33061A),
    primaryContainer = BlackpinkSurfaceVariant,
    onPrimaryContainer = BlackpinkPrimary,
    secondary = BlackpinkSecondary,
    onSecondary = Color(0xFF2B0D1D),
    secondaryContainer = Color(0xFF341827),
    onSecondaryContainer = Color(0xFFFCE7F3),
    tertiary = BlackpinkTertiary,
    background = BlackpinkBackground,
    onBackground = BlackpinkOnBackground,
    surface = BlackpinkSurface,
    onSurface = BlackpinkOnSurface,
    surfaceVariant = BlackpinkSurfaceVariant,
    onSurfaceVariant = BlackpinkMutedText,
    outline = BlackpinkBorder
)

private val YoasobiColorScheme = darkColorScheme(
    primary = YoasobiPrimary,
    onPrimary = Color(0xFF042235),
    primaryContainer = YoasobiSurfaceVariant,
    onPrimaryContainer = YoasobiPrimary,
    secondary = YoasobiSecondary,
    onSecondary = Color(0xFF320612),
    secondaryContainer = Color(0xFF361726),
    onSecondaryContainer = Color(0xFFFFD6E0),
    tertiary = YoasobiTertiary,
    background = YoasobiBackground,
    onBackground = YoasobiOnBackground,
    surface = YoasobiSurface,
    onSurface = YoasobiOnSurface,
    surfaceVariant = YoasobiSurfaceVariant,
    onSurfaceVariant = YoasobiMutedText,
    outline = YoasobiBorder
)

fun themePreviewSwatches(
    theme: ArtistTheme,
    customThemeConfig: CustomThemeConfig = CustomThemeConfig()
): List<Color> = when (theme) {
    ArtistTheme.ZTMY -> listOf(ZtmyBackground, ZtmyPrimary, ZtmySecondary, ZtmyTertiary)
    ArtistTheme.YORUSHIKA -> listOf(YoruBackground, YoruPrimary, YoruSecondary, YoruTertiary)
    ArtistTheme.FUJII_KAZE -> listOf(KazeBackground, KazePrimary, KazeSecondary, KazeTertiary)
    ArtistTheme.JAY_CHOU -> listOf(JayBackground, JayPrimary, JaySecondary, JayTertiary)
    ArtistTheme.DAVID_TAO -> listOf(TaoBackground, TaoPrimary, TaoSecondary, TaoTertiary)
    ArtistTheme.TAYLOR_SWIFT -> listOf(SwiftBackground, SwiftPrimary, SwiftSecondary, SwiftTertiary)
    ArtistTheme.AESPA -> listOf(AespaBackground, AespaPrimary, AespaSecondary, AespaTertiary)
    ArtistTheme.FAYE_WONG -> listOf(FayeBackground, FayePrimary, FayeSecondary, FayeTertiary)
    ArtistTheme.EASON_CHAN -> listOf(EasonBackground, EasonPrimary, EasonSecondary, EasonTertiary)
    ArtistTheme.THE_WEEKND -> listOf(WeekndBackground, WeekndPrimary, WeekndSecondary, WeekndTertiary)
    ArtistTheme.FRANK_OCEAN -> listOf(FrankBackground, FrankPrimary, FrankSecondary, FrankTertiary)
    ArtistTheme.LANA_DEL_REY -> listOf(LanaBackground, LanaPrimary, LanaSecondary, LanaTertiary)
    ArtistTheme.NEWJEANS -> listOf(NewJeansBackground, NewJeansPrimary, NewJeansSecondary, NewJeansTertiary)
    ArtistTheme.IU -> listOf(IuBackground, IuPrimary, IuSecondary, IuTertiary)
    ArtistTheme.BLACKPINK -> listOf(BlackpinkBackground, BlackpinkPrimary, BlackpinkSecondary, BlackpinkTertiary)
    ArtistTheme.YOASOBI -> listOf(YoasobiBackground, YoasobiPrimary, YoasobiSecondary, YoasobiTertiary)
    ArtistTheme.CUSTOM_JSON -> listOf(
        parseHexColor(customThemeConfig.backgroundHex, ZtmyBackground),
        parseHexColor(customThemeConfig.primaryHex, ZtmyPrimary),
        parseHexColor(customThemeConfig.secondaryHex, ZtmySecondary),
        parseHexColor(customThemeConfig.tertiaryHex, ZtmyTertiary)
    )
}

private fun buildCustomColorScheme(cfg: CustomThemeConfig): ColorScheme {
    val bg = parseHexColor(cfg.backgroundHex, ZtmyBackground)
    val surface = parseHexColor(cfg.surfaceHex, ZtmySurface)
    val surfaceVar = parseHexColor(cfg.surfaceVariantHex, ZtmySurfaceVariant)
    val primary = parseHexColor(cfg.primaryHex, ZtmyPrimary)
    val secondary = parseHexColor(cfg.secondaryHex, ZtmySecondary)
    val tertiary = parseHexColor(cfg.tertiaryHex, ZtmyTertiary)
    val onBg = parseHexColor(cfg.onBackgroundHex, if (cfg.isDark) Color.White else Color.Black)
    val onSurface = parseHexColor(cfg.onSurfaceHex, if (cfg.isDark) Color.White else Color.Black)
    val muted = parseHexColor(cfg.mutedTextHex, ZtmyMutedText)
    val border = parseHexColor(cfg.borderHex, ZtmyBorder)

    return if (cfg.isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF0A0F18),
            primaryContainer = surfaceVar,
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = Color.White,
            tertiary = tertiary,
            background = bg,
            onBackground = onBg,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVar,
            onSurfaceVariant = muted,
            outline = border
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = surfaceVar,
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = Color.White,
            tertiary = tertiary,
            background = bg,
            onBackground = onBg,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVar,
            onSurfaceVariant = muted,
            outline = border
        )
    }
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

/**
 * 对 Material3 ColorScheme 的核心主题色通道执行单进度线性插值。
 */
private fun lerpColorScheme(
    from: ColorScheme,
    to: ColorScheme,
    fraction: Float
): ColorScheme {
    val t = fraction.coerceIn(0f, 1f)
    return to.copy(
        primary = lerp(from.primary, to.primary, t),
        onPrimary = lerp(from.onPrimary, to.onPrimary, t),
        primaryContainer = lerp(from.primaryContainer, to.primaryContainer, t),
        onPrimaryContainer = lerp(from.onPrimaryContainer, to.onPrimaryContainer, t),
        secondary = lerp(from.secondary, to.secondary, t),
        onSecondary = lerp(from.onSecondary, to.onSecondary, t),
        secondaryContainer = lerp(from.secondaryContainer, to.secondaryContainer, t),
        onSecondaryContainer = lerp(from.onSecondaryContainer, to.onSecondaryContainer, t),
        tertiary = lerp(from.tertiary, to.tertiary, t),
        background = lerp(from.background, to.background, t),
        onBackground = lerp(from.onBackground, to.onBackground, t),
        surface = lerp(from.surface, to.surface, t),
        onSurface = lerp(from.onSurface, to.onSurface, t),
        surfaceVariant = lerp(from.surfaceVariant, to.surfaceVariant, t),
        onSurfaceVariant = lerp(from.onSurfaceVariant, to.onSurfaceVariant, t),
        outline = lerp(from.outline, to.outline, t)
    )
}

/**
 * 对液态玻璃光学色板核心色温与极光通道执行单进度线性插值。
 */
private fun lerpGlassThemePalette(
    from: GlassThemePalette,
    to: GlassThemePalette,
    fraction: Float
): GlassThemePalette {
    val t = fraction.coerceIn(0f, 1f)
    return to.copy(
        glassCoreTop = lerp(from.glassCoreTop, to.glassCoreTop, t),
        glassCoreBottom = lerp(from.glassCoreBottom, to.glassCoreBottom, t),
        recessedCore = lerp(from.recessedCore, to.recessedCore, t),
        specularHighlightTint = lerp(from.specularHighlightTint, to.specularHighlightTint, t),
        secondaryCausticTint = lerp(from.secondaryCausticTint, to.secondaryCausticTint, t),
        outerHairlineColor = lerp(from.outerHairlineColor, to.outerHairlineColor, t),
        shadowAmbientColor = lerp(from.shadowAmbientColor, to.shadowAmbientColor, t),
        shadowKeyColor = lerp(from.shadowKeyColor, to.shadowKeyColor, t),
        backdropBaseTop = lerp(from.backdropBaseTop, to.backdropBaseTop, t),
        backdropBaseMid = lerp(from.backdropBaseMid, to.backdropBaseMid, t),
        backdropBaseBottom = lerp(from.backdropBaseBottom, to.backdropBaseBottom, t),
        auroraPolePrimary = lerp(from.auroraPolePrimary, to.auroraPolePrimary, t),
        auroraPolePrimaryAlpha = lerpFloat(from.auroraPolePrimaryAlpha, to.auroraPolePrimaryAlpha, t),
        auroraPoleSecondary = lerp(from.auroraPoleSecondary, to.auroraPoleSecondary, t),
        auroraPoleSecondaryAlpha = lerpFloat(from.auroraPoleSecondaryAlpha, to.auroraPoleSecondaryAlpha, t),
        auroraPoleTertiary = lerp(from.auroraPoleTertiary, to.auroraPoleTertiary, t),
        auroraPoleTertiaryAlpha = lerpFloat(from.auroraPoleTertiaryAlpha, to.auroraPoleTertiaryAlpha, t),
        grainStrength = lerpFloat(from.grainStrength, to.grainStrength, t)
    )
}

/**
 * 对 ClassTrackVisuals 执行单进度插值；纯 Classic 态跳过玻璃色板 16+ 通道插值以减少每帧分配。
 */
private fun lerpClassTrackVisuals(
    from: ClassTrackVisuals,
    to: ClassTrackVisuals,
    fraction: Float
): ClassTrackVisuals {
    val t = fraction.coerceIn(0f, 1f)
    val interpolatedGlassPalette = if (!from.isGlass && !to.isGlass) {
        to.glassPalette
    } else {
        lerpGlassThemePalette(from.glassPalette, to.glassPalette, t)
    }

    val interpolatedTrackBgs = if (from.trackBackgroundPalette.isEmpty() || to.trackBackgroundPalette.isEmpty()) {
        to.trackBackgroundPalette
    } else {
        val fromSize = from.trackBackgroundPalette.size
        List(to.trackBackgroundPalette.size) { idx ->
            lerp(from.trackBackgroundPalette[idx.mod(fromSize)], to.trackBackgroundPalette[idx], t)
        }
    }

    val interpolatedTrackAccents = if (from.trackAccentPalette.isEmpty() || to.trackAccentPalette.isEmpty()) {
        to.trackAccentPalette
    } else {
        val fromSize = from.trackAccentPalette.size
        List(to.trackAccentPalette.size) { idx ->
            lerp(from.trackAccentPalette[idx.mod(fromSize)], to.trackAccentPalette[idx], t)
        }
    }

    return to.copy(
        cardBorderColor = lerp(from.cardBorderColor, to.cardBorderColor, t),
        mutedTextColor = lerp(from.mutedTextColor, to.mutedTextColor, t),
        cardCornerRadius = lerp(from.cardCornerRadius, to.cardCornerRadius, t),
        cellCornerRadius = lerp(from.cellCornerRadius, to.cellCornerRadius, t),
        trackBackgroundPalette = interpolatedTrackBgs,
        trackAccentPalette = interpolatedTrackAccents,
        glassPalette = interpolatedGlassPalette
    )
}

@Composable
fun ClassTrackTheme(
    artistTheme: ArtistTheme = ArtistTheme.JAY_CHOU,
    customThemeConfig: CustomThemeConfig = CustomThemeConfig(),
    uiStyle: UiStyle = UiStyle.CLASSIC,
    styleOverride: ThemeStyleOverride = ThemeStyleOverride(),
    content: @Composable () -> Unit
) {
    val resolvedFontPreset = remember(artistTheme, customThemeConfig.fontStyle, styleOverride.fontPreset) {
        styleOverride.fontPreset ?: if (artistTheme == ArtistTheme.CUSTOM_JSON) {
            ThemeFontPreset.fromCode(customThemeConfig.fontStyle)
        } else {
            artistTheme.defaultStyleSpec.fontPreset
        }
    }
    val resolvedCardStyle = remember(artistTheme, customThemeConfig.courseCardStyle, styleOverride.courseCardStyle) {
        styleOverride.courseCardStyle ?: if (artistTheme == ArtistTheme.CUSTOM_JSON) {
            CourseCardStyle.fromCode(customThemeConfig.courseCardStyle)
        } else {
            artistTheme.defaultStyleSpec.courseCardStyle
        }
    }
    val resolvedGridStyle = remember(artistTheme, customThemeConfig.gridStyle, styleOverride.gridStyle) {
        styleOverride.gridStyle ?: if (artistTheme == ArtistTheme.CUSTOM_JSON) {
            GridStyle.fromCode(customThemeConfig.gridStyle)
        } else {
            artistTheme.defaultStyleSpec.gridStyle
        }
    }
    val resolvedContainerCorner = remember(artistTheme, customThemeConfig.cardCornerDp, uiStyle, styleOverride.cornerStyle) {
        when {
            styleOverride.cornerStyle != null -> styleOverride.cornerStyle.containerDp.dp
            artistTheme == ArtistTheme.CUSTOM_JSON -> customThemeConfig.cardCornerDp.coerceIn(8, 24).dp
            else -> artistTheme.defaultStyleSpec.cornerStyle.containerDp.dp
        }
    }
    val resolvedCellCorner = remember(artistTheme, customThemeConfig.cardCornerDp, styleOverride.cornerStyle) {
        when {
            styleOverride.cornerStyle != null -> styleOverride.cornerStyle.cellDp.dp
            artistTheme == ArtistTheme.CUSTOM_JSON -> CornerStyle.fromDp(customThemeConfig.cardCornerDp).cellDp.dp
            else -> artistTheme.defaultStyleSpec.cornerStyle.cellDp.dp
        }
    }
    // 缓存目标色板与视觉配置，避免动画帧或重组期重复 parseHexColor 与构造对象
    val targetColorScheme = remember(artistTheme, customThemeConfig, uiStyle) {
        when (artistTheme) {
            ArtistTheme.ZTMY -> ZtmyColorScheme
            ArtistTheme.YORUSHIKA -> YorushikaColorScheme
            ArtistTheme.FUJII_KAZE -> FujiiKazeColorScheme
            ArtistTheme.JAY_CHOU -> JayChouColorScheme
            ArtistTheme.DAVID_TAO -> DavidTaoColorScheme
            ArtistTheme.TAYLOR_SWIFT -> TaylorSwiftColorScheme
            ArtistTheme.AESPA -> AespaColorScheme
            ArtistTheme.FAYE_WONG -> FayeWongColorScheme
            ArtistTheme.EASON_CHAN -> EasonChanColorScheme
            ArtistTheme.THE_WEEKND -> TheWeekndColorScheme
            ArtistTheme.FRANK_OCEAN -> FrankOceanColorScheme
            ArtistTheme.LANA_DEL_REY -> LanaDelReyColorScheme
            ArtistTheme.NEWJEANS -> NewJeansColorScheme
            ArtistTheme.IU -> IuColorScheme
            ArtistTheme.BLACKPINK -> BlackpinkColorScheme
            ArtistTheme.YOASOBI -> YoasobiColorScheme
            ArtistTheme.CUSTOM_JSON -> buildCustomColorScheme(customThemeConfig)
        }
    }

    val targetGlassPalette = remember(artistTheme, customThemeConfig, uiStyle) {
        when (artistTheme) {
            ArtistTheme.CUSTOM_JSON -> LiquidGlassDefaults.buildCustomPalette(targetColorScheme, customThemeConfig.isDark)
            else -> LiquidGlassDefaults.paletteFor(artistTheme, artistTheme.isDarkPreset)
        }
    }

    val targetVisuals = remember(
        artistTheme,
        customThemeConfig,
        uiStyle,
        resolvedFontPreset,
        resolvedCardStyle,
        resolvedGridStyle,
        resolvedContainerCorner,
        resolvedCellCorner
    ) {
        when (artistTheme) {
            ArtistTheme.ZTMY -> ClassTrackVisuals(
                artistTheme = ArtistTheme.ZTMY,
                themeDisplayName = ArtistTheme.ZTMY.displayName,
                artistDisplayName = ArtistTheme.ZTMY.artistName,
                isDark = true,
                cardBorderColor = ZtmyBorder,
                mutedTextColor = ZtmyMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = ZtmyTrackPalette,
                trackAccentPalette = ZtmyTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.YORUSHIKA -> ClassTrackVisuals(
                artistTheme = ArtistTheme.YORUSHIKA,
                themeDisplayName = ArtistTheme.YORUSHIKA.displayName,
                artistDisplayName = ArtistTheme.YORUSHIKA.artistName,
                isDark = false,
                cardBorderColor = YoruBorder,
                mutedTextColor = YoruMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = YoruTrackPalette,
                trackAccentPalette = YoruTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.FUJII_KAZE -> ClassTrackVisuals(
                artistTheme = ArtistTheme.FUJII_KAZE,
                themeDisplayName = ArtistTheme.FUJII_KAZE.displayName,
                artistDisplayName = ArtistTheme.FUJII_KAZE.artistName,
                isDark = false,
                cardBorderColor = KazeBorder,
                mutedTextColor = KazeMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = KazeTrackPalette,
                trackAccentPalette = KazeTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.JAY_CHOU -> ClassTrackVisuals(
                artistTheme = ArtistTheme.JAY_CHOU,
                themeDisplayName = ArtistTheme.JAY_CHOU.displayName,
                artistDisplayName = ArtistTheme.JAY_CHOU.artistName,
                isDark = false,
                cardBorderColor = JayBorder,
                mutedTextColor = JayMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = JayTrackPalette,
                trackAccentPalette = JayTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.DAVID_TAO -> ClassTrackVisuals(
                artistTheme = ArtistTheme.DAVID_TAO,
                themeDisplayName = ArtistTheme.DAVID_TAO.displayName,
                artistDisplayName = ArtistTheme.DAVID_TAO.artistName,
                isDark = true,
                cardBorderColor = TaoBorder,
                mutedTextColor = TaoMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = TaoTrackPalette,
                trackAccentPalette = TaoTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.TAYLOR_SWIFT -> ClassTrackVisuals(
                artistTheme = ArtistTheme.TAYLOR_SWIFT,
                themeDisplayName = ArtistTheme.TAYLOR_SWIFT.displayName,
                artistDisplayName = ArtistTheme.TAYLOR_SWIFT.artistName,
                isDark = true,
                cardBorderColor = SwiftBorder,
                mutedTextColor = SwiftMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = SwiftTrackPalette,
                trackAccentPalette = SwiftTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.AESPA -> ClassTrackVisuals(
                artistTheme = ArtistTheme.AESPA,
                themeDisplayName = ArtistTheme.AESPA.displayName,
                artistDisplayName = ArtistTheme.AESPA.artistName,
                isDark = true,
                cardBorderColor = AespaBorder,
                mutedTextColor = AespaMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = AespaTrackPalette,
                trackAccentPalette = AespaTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.FAYE_WONG -> ClassTrackVisuals(
                artistTheme = ArtistTheme.FAYE_WONG,
                themeDisplayName = ArtistTheme.FAYE_WONG.displayName,
                artistDisplayName = ArtistTheme.FAYE_WONG.artistName,
                isDark = true,
                cardBorderColor = FayeBorder,
                mutedTextColor = FayeMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = FayeTrackPalette,
                trackAccentPalette = FayeTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.EASON_CHAN -> ClassTrackVisuals(
                artistTheme = ArtistTheme.EASON_CHAN,
                themeDisplayName = ArtistTheme.EASON_CHAN.displayName,
                artistDisplayName = ArtistTheme.EASON_CHAN.artistName,
                isDark = false,
                cardBorderColor = EasonBorder,
                mutedTextColor = EasonMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = EasonTrackPalette,
                trackAccentPalette = EasonTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.THE_WEEKND -> ClassTrackVisuals(
                artistTheme = ArtistTheme.THE_WEEKND,
                themeDisplayName = ArtistTheme.THE_WEEKND.displayName,
                artistDisplayName = ArtistTheme.THE_WEEKND.artistName,
                isDark = true,
                cardBorderColor = WeekndBorder,
                mutedTextColor = WeekndMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = WeekndTrackPalette,
                trackAccentPalette = WeekndTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.FRANK_OCEAN -> ClassTrackVisuals(
                artistTheme = ArtistTheme.FRANK_OCEAN,
                themeDisplayName = ArtistTheme.FRANK_OCEAN.displayName,
                artistDisplayName = ArtistTheme.FRANK_OCEAN.artistName,
                isDark = false,
                cardBorderColor = FrankBorder,
                mutedTextColor = FrankMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = FrankTrackPalette,
                trackAccentPalette = FrankTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.LANA_DEL_REY -> ClassTrackVisuals(
                artistTheme = ArtistTheme.LANA_DEL_REY,
                themeDisplayName = ArtistTheme.LANA_DEL_REY.displayName,
                artistDisplayName = ArtistTheme.LANA_DEL_REY.artistName,
                isDark = false,
                cardBorderColor = LanaBorder,
                mutedTextColor = LanaMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = LanaTrackPalette,
                trackAccentPalette = LanaTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.NEWJEANS -> ClassTrackVisuals(
                artistTheme = ArtistTheme.NEWJEANS,
                themeDisplayName = ArtistTheme.NEWJEANS.displayName,
                artistDisplayName = ArtistTheme.NEWJEANS.artistName,
                isDark = false,
                cardBorderColor = NewJeansBorder,
                mutedTextColor = NewJeansMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = NewJeansTrackPalette,
                trackAccentPalette = NewJeansTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.IU -> ClassTrackVisuals(
                artistTheme = ArtistTheme.IU,
                themeDisplayName = ArtistTheme.IU.displayName,
                artistDisplayName = ArtistTheme.IU.artistName,
                isDark = false,
                cardBorderColor = IuBorder,
                mutedTextColor = IuMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = IuTrackPalette,
                trackAccentPalette = IuTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.BLACKPINK -> ClassTrackVisuals(
                artistTheme = ArtistTheme.BLACKPINK,
                themeDisplayName = ArtistTheme.BLACKPINK.displayName,
                artistDisplayName = ArtistTheme.BLACKPINK.artistName,
                isDark = true,
                cardBorderColor = BlackpinkBorder,
                mutedTextColor = BlackpinkMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = BlackpinkTrackPalette,
                trackAccentPalette = BlackpinkTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.YOASOBI -> ClassTrackVisuals(
                artistTheme = ArtistTheme.YOASOBI,
                themeDisplayName = ArtistTheme.YOASOBI.displayName,
                artistDisplayName = ArtistTheme.YOASOBI.artistName,
                isDark = true,
                cardBorderColor = YoasobiBorder,
                mutedTextColor = YoasobiMutedText,
                cardCornerRadius = resolvedContainerCorner,
                trackBackgroundPalette = YoasobiTrackPalette,
                trackAccentPalette = YoasobiTrackAccentPalette,
                uiStyle = uiStyle,
                glassPalette = targetGlassPalette,
                fontPreset = resolvedFontPreset,
                courseCardStyle = resolvedCardStyle,
                gridStyle = resolvedGridStyle,
                cellCornerRadius = resolvedCellCorner
            )
            ArtistTheme.CUSTOM_JSON -> {
                val trackBgs = customThemeConfig.trackBackgroundHexList
                    .map { parseHexColor(it, ZtmySurfaceVariant) }
                    .ifEmpty { ZtmyTrackPalette }
                val trackAccents = customThemeConfig.trackAccentHexList
                    .map { parseHexColor(it, ZtmyPrimary) }
                    .ifEmpty { ZtmyTrackAccentPalette }

                ClassTrackVisuals(
                    artistTheme = ArtistTheme.CUSTOM_JSON,
                    themeDisplayName = customThemeConfig.themeName.ifBlank { "自定义主题" },
                    artistDisplayName = customThemeConfig.artistName.ifBlank { "Custom Artist" },
                    isDark = customThemeConfig.isDark,
                    cardBorderColor = parseHexColor(customThemeConfig.borderHex, ZtmyBorder),
                    mutedTextColor = parseHexColor(customThemeConfig.mutedTextHex, ZtmyMutedText),
                    cardCornerRadius = resolvedContainerCorner,
                    trackBackgroundPalette = trackBgs,
                    trackAccentPalette = trackAccents,
                    uiStyle = uiStyle,
                    glassPalette = targetGlassPalette,
                    fontPreset = resolvedFontPreset,
                    courseCardStyle = resolvedCardStyle,
                    gridStyle = resolvedGridStyle,
                    cellCornerRadius = resolvedCellCorner
                )
            }
        }
    }

    val typography = remember(artistTheme, customThemeConfig.fontStyle, resolvedFontPreset) {
        buildArtistTypography(artistTheme, customThemeConfig, resolvedFontPreset)
    }

    // 单一 Animatable(1f) 驱动全部主题色、色板与圆角过渡，替代原有 47 路并发动画协程
    val transitionProgress = remember { Animatable(1f) }
    var fromColorScheme by remember { mutableStateOf(targetColorScheme) }
    var fromVisuals by remember { mutableStateOf(targetVisuals) }
    var activeTargetColorScheme by remember { mutableStateOf(targetColorScheme) }
    var activeTargetVisuals by remember { mutableStateOf(targetVisuals) }

    LaunchedEffect(artistTheme, customThemeConfig, uiStyle, styleOverride) {
        if (targetColorScheme == activeTargetColorScheme && targetVisuals == activeTargetVisuals) {
            return@LaunchedEffect
        }
        val currentFraction = transitionProgress.value.coerceIn(0f, 1f)
        // 捕获当前屏幕已插值出的实时画面态作为新起点，支持快速连点中途打断无缝衔接
        val capturedColorScheme = if (currentFraction >= 0.999f) {
            activeTargetColorScheme
        } else {
            lerpColorScheme(fromColorScheme, activeTargetColorScheme, currentFraction)
        }
        val capturedVisuals = if (currentFraction >= 0.999f) {
            activeTargetVisuals
        } else {
            lerpClassTrackVisuals(fromVisuals, activeTargetVisuals, currentFraction)
        }

        // 先固定起点并归零进度，再切换目标态，保证任意 Snapshot 读取均严格连续、杜绝首帧闪烁
        fromColorScheme = capturedColorScheme
        fromVisuals = capturedVisuals
        transitionProgress.snapTo(0f)
        activeTargetColorScheme = targetColorScheme
        activeTargetVisuals = targetVisuals
        transitionProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
        )
    }

    val fraction = transitionProgress.value.coerceIn(0f, 1f)
    // 静止态零插值零拷贝直接返回目标引用，避免额外对象分配
    val animatedColorScheme = if (fraction >= 0.999f) {
        activeTargetColorScheme
    } else {
        lerpColorScheme(fromColorScheme, activeTargetColorScheme, fraction)
    }
    val visuals = if (fraction >= 0.999f) {
        activeTargetVisuals
    } else {
        lerpClassTrackVisuals(fromVisuals, activeTargetVisuals, fraction)
    }

    CompositionLocalProvider(LocalClassTrackVisuals provides visuals) {
        MaterialTheme(
            colorScheme = animatedColorScheme,
            typography = typography,
            content = content
        )
    }
}

/**
 * 向后兼容的纯液态玻璃表面绘制修饰符：
 * 保留既有 4 参数签名 100% 兼容，内部委派至新一代单 Pass 光学渲染引擎（liquidGlassBlendSurface）。
 */
fun Modifier.liquidGlassSurface(
    isDark: Boolean,
    accentColor: Color,
    tintColor: Color = Color.Unspecified,
    elevated: Boolean = true,
    level: SurfaceLevel = if (elevated) SurfaceLevel.L2_CARD else SurfaceLevel.L3_FLOATING,
    cornerRadii: CornerRadii = CornerRadii.uniform(20.dp),
    palette: GlassThemePalette = LiquidGlassDefaults.defaultPalette(isDark)
): Modifier = this.liquidGlassBlendSurface(
    palette = palette,
    level = level,
    cornerRadii = cornerRadii,
    accentColor = accentColor,
    classicBackgroundColor = Color.Transparent,
    classicBorderColor = Color.Transparent,
    classicBorderWidth = 0.dp,
    tintColor = tintColor,
    glassBlendProvider = { 1f }
)

/**
 * 跨界面统一一级分组容器（L2_CARD / L2_HERO，零子树销毁重构，原位连续插值经典/液态玻璃）：
 * - 通过 Draw 阶段 Lambda 延迟读取 glassBlend，杜绝 220ms 动画期逐帧重分配与 0.5f 边框硬跳变；
 * - 严格采用外沿挖空式投影 Modifier.liquidGlassElevationShadow，0% 透脏半透玻璃、0 Bitmap 缓存泄漏。
 */
@Composable
fun ClassTrackCard(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    border: BorderStroke? = null,
    tintColor: Color = Color.Unspecified,
    level: SurfaceLevel = SurfaceLevel.L2_CARD,
    shadowEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val effectiveShape = shape ?: RoundedCornerShape(visuals.cardCornerRadius)
    val effectiveAccent = if (tintColor != Color.Unspecified && level == SurfaceLevel.L2_HERO) {
        tintColor
    } else {
        colorScheme.primary
    }

    // 保留 State<Float> 引用仅在 Draw 阶段 Lambda 读取，避免动画期父组件重组
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "CardGlassBlend"
    )

    val classicBorderColor = when {
        border != null -> Color.Transparent
        level == SurfaceLevel.L2_HERO -> effectiveAccent.copy(alpha = if (visuals.isDark) 0.30f else 0.28f)
        else -> visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.28f else 0.34f)
    }
    val classicBorderWidth = when {
        border != null -> 0.dp
        level == SurfaceLevel.L2_HERO -> 0.8.dp
        visuals.isDark -> 0.55.dp
        else -> 0.5.dp
    }
    val classicShadowAlpha = if (shadowEnabled) {
        LiquidGlassDefaults.classicShadowAlpha(level, visuals.isDark)
    } else {
        0f
    }

    Box(
        modifier = modifier
            .then(
                if (shadowEnabled) {
                    Modifier.liquidGlassElevationShadow(
                        shape = effectiveShape,
                        palette = visuals.glassPalette,
                        level = level,
                        glassBlendProvider = { glassBlendState.value },
                        classicShadowAlpha = classicShadowAlpha,
                        shadowTintColor = if (level == SurfaceLevel.L2_HERO) effectiveAccent else Color.Unspecified
                    )
                } else {
                    Modifier
                }
            )
            .clip(effectiveShape)
            .liquidGlassBlendSurface(
                palette = visuals.glassPalette,
                level = level,
                shape = effectiveShape,
                accentColor = effectiveAccent,
                classicBackgroundColor = colorScheme.surface,
                classicBorderColor = classicBorderColor,
                classicBorderWidth = classicBorderWidth,
                tintColor = tintColor,
                glassBlendProvider = { glassBlendState.value },
                accentRimOverride = level == SurfaceLevel.L2_HERO,
                classicTopSheen = visuals.isDark
            )
            .then(if (border != null) Modifier.border(border, effectiveShape) else Modifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
            Column(content = content)
        }
    }
}

/**
 * L1 内嵌轻量子表面（真内凹去噪容器，默认 0.dp 无外框，严格遵守 R6）：
 * - recessed = true 时采用深色更暗、浅色微沉的真内凹基底与顶部隐形暗沿，消除深色反向凸起与“盒中盒”噪音；
 * - 仅在 isHighlighted = true 或 isError = true 时平滑升阶并渐显 1.2.dp 主色/语义折射边；
 * - 全部动画态走 Draw 阶段 Lambda 读取，原位平滑过渡经典与液态玻璃，零子树重建。
 */
@Composable
fun ClassTrackSubSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    classicColor: Color = Color.Unspecified,
    classicBorder: BorderStroke? = null,
    glassTintColor: Color = Color.Unspecified,
    isHighlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    recessed: Boolean = true,
    isError: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val effectiveAccent = if (isError) colorScheme.error else colorScheme.primary

    val cornerDp by animateDpAsState(
        targetValue = if (visuals.isGlass) 14.dp else 12.dp,
        animationSpec = tween(200),
        label = "SubSurfaceCorner"
    )
    val effectiveShape = shape ?: RoundedCornerShape(cornerDp)

    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "SubSurfaceGlassBlend"
    )
    val highlightState = animateFloatAsState(
        targetValue = if (isHighlighted || isError) 1f else 0f,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "SubSurfaceHighlight"
    )

    // 底色本身已随 ClassTrackTheme 单动画平滑推进，直接消费以消除切主题期每张子卡叠加 animateColorAsState 协程风暴
    val resolvedClassicBg = when {
        classicColor != Color.Unspecified -> classicColor
        recessed -> visuals.recessedSurfaceColor(colorScheme)
        else -> colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }

    Box(
        modifier = modifier
            .clip(effectiveShape)
            .liquidGlassBlendSurface(
                palette = visuals.glassPalette,
                level = SurfaceLevel.L1_RECESSED,
                shape = effectiveShape,
                accentColor = effectiveAccent,
                classicBackgroundColor = resolvedClassicBg,
                classicBorderColor = Color.Transparent,
                classicBorderWidth = 0.dp,
                tintColor = glassTintColor,
                glassBlendProvider = { glassBlendState.value },
                highlightProvider = { highlightState.value },
                accentRimOverride = isError
            )
            .then(if (classicBorder != null) Modifier.border(classicBorder, effectiveShape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
            content()
        }
    }
}

/**
 * L3 / L4 统一悬浮交互层容器（适用于顶栏、悬浮 Dock、底部歌词条、非本周提示条、悬浮胶囊与浮层）：
 * 内置外沿挖空式双层投影 + 连续 glassBlend 光学厚玻璃材质切换。
 */
@Composable
fun ClassTrackFloatingSurface(
    modifier: Modifier = Modifier,
    level: SurfaceLevel = SurfaceLevel.L3_FLOATING,
    shape: Shape = RoundedCornerShape(16.dp),
    tintColor: Color = Color.Unspecified,
    accentRimOverride: Boolean = false,
    shadowEnabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val effectiveAccent = if (accentRimOverride && tintColor != Color.Unspecified) {
        tintColor
    } else {
        colorScheme.primary
    }

    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "FloatingGlassBlend"
    )

    val baseClassicBg = when (level) {
        SurfaceLevel.L3_SUBTLE_FLOAT -> if (visuals.isDark) {
            lerp(colorScheme.surface, colorScheme.surfaceVariant, 0.35f)
        } else {
            colorScheme.surface
        }
        SurfaceLevel.L4_MODAL -> visuals.modalSurfaceColor(colorScheme)
        else -> colorScheme.surface
    }
    val classicBg = if (tintColor != Color.Unspecified) {
        lerp(baseClassicBg, tintColor, if (visuals.isDark) 0.14f else 0.10f)
    } else {
        baseClassicBg
    }
    val classicBorderColor = if (accentRimOverride && tintColor != Color.Unspecified) {
        tintColor.copy(alpha = if (visuals.isDark) 0.30f else 0.24f)
    } else {
        visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.36f else 0.34f)
    }
    val classicBorderWidth = if (accentRimOverride) 0.65.dp else 0.5.dp
    val classicShadowAlpha = if (shadowEnabled) {
        LiquidGlassDefaults.classicShadowAlpha(level, visuals.isDark)
    } else {
        0f
    }

    Box(
        modifier = modifier
            .then(
                if (shadowEnabled) {
                    Modifier.liquidGlassElevationShadow(
                        shape = shape,
                        palette = visuals.glassPalette,
                        level = level,
                        glassBlendProvider = { glassBlendState.value },
                        classicShadowAlpha = classicShadowAlpha,
                        shadowTintColor = if (accentRimOverride && tintColor != Color.Unspecified) tintColor else Color.Unspecified
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .liquidGlassBlendSurface(
                palette = visuals.glassPalette,
                level = level,
                shape = shape,
                accentColor = effectiveAccent,
                classicBackgroundColor = classicBg,
                classicBorderColor = classicBorderColor,
                classicBorderWidth = classicBorderWidth,
                tintColor = tintColor,
                glassBlendProvider = { glassBlendState.value },
                accentRimOverride = accentRimOverride,
                classicTopSheen = visuals.isDark && level == SurfaceLevel.L4_MODAL
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
            content()
        }
    }
}

/**
 * L4 全应用统一模态弹窗容器：
 * - 统一 24.dp 同心圆角、高阻隔冰晶厚玻璃（Glass）或抬升底面（Classic）、顶部提亮轮廓边与深景深双层挖空外影；
 * - 清除平台默认重复暗幕，统一消费 visuals.scrimColor 压暗遮罩并内建 systemBarsPadding + imePadding 防软键盘遮挡。
 */
@Composable
fun ClassTrackModalDialog(
    onDismissRequest: () -> Unit,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    properties: DialogProperties = DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false
    )
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val modalRadii = remember { CornerRadii.uniform(24.dp) }
    val modalShape = remember { modalRadii.toRoundedCornerShape() }
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "ModalDialogGlassBlend"
    )

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        // 清除 Android Dialog 默认 FLAG_DIM 暗幕，改由下方 visuals.scrimColor 统一精确渲染，杜绝双重变黑
        val dialogView = LocalView.current
        SideEffect {
            val window = (dialogView.parent as? DialogWindowProvider)?.window
            window?.setDimAmount(0f)
        }

        val scrimInteraction = remember { MutableInteractionSource() }
        val cardInteraction = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(visuals.scrimColor)
                .clickable(
                    interactionSource = scrimInteraction,
                    indication = null
                ) {
                    if (properties.dismissOnClickOutside) {
                        onDismissRequest()
                    }
                }
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 280.dp, max = 420.dp)
                    .fillMaxWidth()
                    .then(modifier)
                    .liquidGlassElevationShadow(
                        cornerRadii = modalRadii,
                        palette = visuals.glassPalette,
                        level = SurfaceLevel.L4_MODAL,
                        glassBlendProvider = { glassBlendState.value },
                        classicShadowAlpha = LiquidGlassDefaults.classicShadowAlpha(SurfaceLevel.L4_MODAL, visuals.isDark)
                    )
                    .clip(modalShape)
                    .liquidGlassBlendSurface(
                        palette = visuals.glassPalette,
                        level = SurfaceLevel.L4_MODAL,
                        cornerRadii = modalRadii,
                        accentColor = colorScheme.primary,
                        classicBackgroundColor = visuals.modalSurfaceColor(colorScheme),
                        classicBorderColor = if (visuals.isDark) {
                            Color.White.copy(alpha = 0.12f)
                        } else {
                            visuals.cardBorderColor.copy(alpha = 0.38f)
                        },
                        classicBorderWidth = 0.6.dp,
                        glassBlendProvider = { glassBlendState.value },
                        classicTopSheen = visuals.isDark
                    )
                    .clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = {}
                    )
            ) {
                CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        if (title != null) {
                            ProvideTextStyle(MaterialTheme.typography.titleLarge) {
                                title()
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        if (text != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                            ) {
                                ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                                    text()
                                }
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dismissButton?.invoke()
                            confirmButton()
                        }
                    }
                }
            }
        }
    }
}

/**
 * L4 模态底抽（ModalBottomSheet）无缝厚玻璃壳体（严格遵守 R4 / R8）：
 * - 采用非对称圆角 (28.dp, 28.dp, 0.dp, 0.dp)，顶部呈现精确弧顶高光，底部直角无缝贴合屏底；
 * - 内置 36×4.dp 精致拖动手柄与 navigationBarsPadding()，供 ModalBottomSheet(dragHandle=null,
 *   containerColor=Color.Transparent, tonalElevation=0.dp, contentWindowInsets={ WindowInsets(0) }) 内部直接包裹，杜绝底缝断层。
 */
@Composable
fun ClassTrackModalSheetSurface(
    modifier: Modifier = Modifier,
    showDragHandle: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val sheetRadii = remember { CornerRadii.topOnly(28.dp) }
    val sheetShape = remember { sheetRadii.toRoundedCornerShape() }
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "ModalSheetGlassBlend"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassElevationShadow(
                cornerRadii = sheetRadii,
                palette = visuals.glassPalette,
                level = SurfaceLevel.L4_MODAL,
                glassBlendProvider = { glassBlendState.value },
                classicShadowAlpha = LiquidGlassDefaults.classicShadowAlpha(SurfaceLevel.L4_MODAL, visuals.isDark)
            )
            .clip(sheetShape)
            .liquidGlassBlendSurface(
                palette = visuals.glassPalette,
                level = SurfaceLevel.L4_MODAL,
                cornerRadii = sheetRadii,
                accentColor = colorScheme.primary,
                classicBackgroundColor = visuals.modalSurfaceColor(colorScheme),
                classicBorderColor = if (visuals.isDark) {
                    Color.White.copy(alpha = 0.12f)
                } else {
                    visuals.cardBorderColor.copy(alpha = 0.36f)
                },
                classicBorderWidth = 0.6.dp,
                glassBlendProvider = { glassBlendState.value },
                classicTopSheen = visuals.isDark
            )
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                if (showDragHandle) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    colorScheme.onSurface.copy(
                                        alpha = if (visuals.isDark) 0.24f else 0.20f
                                    )
                                )
                        )
                    }
                }
                content()
            }
        }
    }
}

/**
 * L0 丝绸极光网格环境背景（静止 0Hz 零功耗 + Tab 切换 320ms 轻柔漂移）：
 * - API 33+：单 Pass 无 FBO LIQUID_AURORA_BACKDROP_AGSL（3 极黄金三角域扭曲 + IGN 防 8-bit 色带），
 *   节点独占 RuntimeShader + nativePaint 强制刷新，1.0x 过绘；
 * - API 26–32：主题色温校准 3 段纵向渐变 + 3 极弥散光斑 + 单例 128×128 噪点平铺优雅降级。
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    focusPhase: Float = 0f
) {
    val visuals = LocalClassTrackVisuals.current
    val latestPaletteState = rememberUpdatedState(visuals.glassPalette)
    val latestFocusPhaseState = rememberUpdatedState(focusPhase.coerceIn(0f, 1f))

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val auroraDrawer = LiquidGlassRuntimeSupport.createAuroraDrawer()

                // 仅在 API 26–32 降级路径读取 latestPaletteState 构建静态渐变缓存，API 33+ 路径在 onDrawBehind 直接刷新 Uniform 零重分配
                val fallbackPalette = if (auroraDrawer == null) latestPaletteState.value else null
                val fallbackBgBrush = if (fallbackPalette != null) {
                    Brush.verticalGradient(
                        0.0f to fallbackPalette.backdropBaseTop,
                        0.52f to fallbackPalette.backdropBaseMid,
                        1.0f to fallbackPalette.backdropBaseBottom
                    )
                } else {
                    null
                }
                val orb1Center = Offset(w * 0.84f, h * 0.11f)
                val orb1Radius = (w * 0.92f).coerceAtLeast(16f)
                val orb1Brush = if (fallbackPalette != null) {
                    Brush.radialGradient(
                        colors = listOf(
                            fallbackPalette.auroraPolePrimary.copy(alpha = fallbackPalette.auroraPolePrimaryAlpha),
                            fallbackPalette.auroraPolePrimary.copy(alpha = fallbackPalette.auroraPolePrimaryAlpha * 0.28f),
                            Color.Transparent
                        ),
                        center = orb1Center,
                        radius = orb1Radius
                    )
                } else {
                    null
                }

                val orb2Center = Offset(w * 0.12f, h * 0.48f)
                val orb2Radius = (w * 0.86f).coerceAtLeast(16f)
                val orb2Brush = if (fallbackPalette != null) {
                    Brush.radialGradient(
                        colors = listOf(
                            fallbackPalette.auroraPoleSecondary.copy(alpha = fallbackPalette.auroraPoleSecondaryAlpha),
                            fallbackPalette.auroraPoleSecondary.copy(alpha = fallbackPalette.auroraPoleSecondaryAlpha * 0.25f),
                            Color.Transparent
                        ),
                        center = orb2Center,
                        radius = orb2Radius
                    )
                } else {
                    null
                }

                val orb3Center = Offset(w * 0.76f, h * 0.87f)
                val orb3Radius = (w * 0.94f).coerceAtLeast(16f)
                val orb3Brush = if (fallbackPalette != null) {
                    Brush.radialGradient(
                        colors = listOf(
                            fallbackPalette.auroraPoleTertiary.copy(alpha = fallbackPalette.auroraPoleTertiaryAlpha),
                            fallbackPalette.auroraPoleTertiary.copy(alpha = fallbackPalette.auroraPoleTertiaryAlpha * 0.22f),
                            Color.Transparent
                        ),
                        center = orb3Center,
                        radius = orb3Radius
                    )
                } else {
                    null
                }
                val fallbackGrainBrush = if (fallbackPalette != null) LiquidGrainCache.grainBrush else null

                onDrawBehind {
                    if (w <= 0f || h <= 0f) return@onDrawBehind

                    val phase = latestFocusPhaseState.value
                    if (auroraDrawer != null) {
                        val currentPalette = latestPaletteState.value
                        drawIntoCanvas { canvas ->
                            auroraDrawer.draw(
                                nativeCanvas = canvas.nativeCanvas,
                                width = w,
                                height = h,
                                focusPhase = phase,
                                palette = currentPalette
                            )
                        }
                    } else if (fallbackBgBrush != null && fallbackPalette != null) {
                        drawRect(brush = fallbackBgBrush)
                        val shiftPx = (phase - 0.5f) * w * 0.12f
                        if (orb1Brush != null) {
                            withTransform({ translate(left = -shiftPx, top = 0f) }) {
                                drawCircle(brush = orb1Brush, radius = orb1Radius, center = orb1Center)
                            }
                        }
                        if (orb2Brush != null) {
                            withTransform({ translate(left = shiftPx * 0.8f, top = 0f) }) {
                                drawCircle(brush = orb2Brush, radius = orb2Radius, center = orb2Center)
                            }
                        }
                        if (orb3Brush != null) {
                            withTransform({ translate(left = -shiftPx * 0.6f, top = 0f) }) {
                                drawCircle(brush = orb3Brush, radius = orb3Radius, center = orb3Center)
                            }
                        }
                        if (fallbackGrainBrush != null) {
                            drawRect(
                                brush = fallbackGrainBrush,
                                alpha = (fallbackPalette.grainStrength * 1.5f).coerceIn(0f, 0.06f)
                            )
                        }
                    }
                }
            }
    )
}

/**
 * 沉稳克制的主操作按钮（12.dp 紧凑圆角、48.dp 标准触控热区、杜绝刺眼荧光外发光）：
 * - 深色模式自动微降纯度融合表层色温，保持高对比度可读性而不刺眼；
 * - 统一采用弹性按压缩放反馈与 `labelLarge SemiBold` 光学排版。
 */
@Composable
fun ClassTrackPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val shape = remember { RoundedCornerShape(12.dp) }
    val resolvedContainer = when {
        containerColor != Color.Unspecified -> containerColor
        else -> colorScheme.primary
    }
    val resolvedContent = if (contentColor != Color.Unspecified) contentColor else colorScheme.onPrimary
    val effectiveBg = if (enabled) resolvedContainer else colorScheme.surfaceVariant
    val effectiveFg = if (enabled) resolvedContent else visuals.mutedTextColor

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(effectiveBg)
            .pressScaleClickable(
                enabled = enabled,
                pressedScale = 0.97f,
                clipShape = shape,
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides effectiveFg) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = effectiveFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 原生 Grouped List 纤细右向箭头 `>`（矢量 Canvas 缓存绘制，免字形基线漂移与图标库膨胀）。
 */
@Composable
fun ClassTrackChevronIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.5.dp
) {
    val tintState = rememberUpdatedState(tint)
    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val chevronPath = Path().apply {
                    moveTo(w * 0.36f, h * 0.22f)
                    lineTo(w * 0.66f, h * 0.50f)
                    lineTo(w * 0.36f, h * 0.78f)
                }
                val stroke = Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                onDrawBehind {
                    drawPath(
                        path = chevronPath,
                        color = tintState.value,
                        style = stroke
                    )
                }
            }
    )
}

/**
 * 原生分组列表外置组标题（位于分组容器外部上方）：
 * - 12.sp Medium 次级灰、无图标、无彩色装饰条、无边框；
 * - 与容器内列表主文、分割线共享同一 16.dp 左右对齐基线，上方默认留白 20.dp 建立清晰组间节奏。
 */
@Composable
fun ClassTrackGroupHeader(
    title: String,
    modifier: Modifier = Modifier,
    topPadding: Dp = 20.dp
) {
    val visuals = LocalClassTrackVisuals.current
    Text(
        text = title,
        style = ClassTrackTextStyles.groupHeader,
        color = visuals.mutedTextColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .fillMaxWidth()
            .semantics { heading() }
            .padding(start = 16.dp, end = 16.dp, top = topPadding, bottom = 8.dp)
    )
}

/**
 * 原生分组列表外置组底说明脚注（位于分组容器外部下方）：
 * - 12.sp Normal 淡灰文字、1.5x 高可读行高，仅在需要交代生效条件或风险提示时使用。
 */
@Composable
fun ClassTrackGroupFooter(
    text: String,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current
    Text(
        text = text,
        style = ClassTrackTextStyles.caption,
        color = visuals.mutedTextColor.copy(alpha = 0.86f),
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
    )
}

/**
 * 原生单层分组列表容器（圆角 16.dp，严格禁止在内部套娃子卡片）：
 * - Classic 态：零厚边框、零沉重阴影，仅靠画布与表面的柔和色差自然区分层级（深色配极微 0.5.dp 发丝分离线）；
 * - Glass 态：克制的单层磨砂玻璃表面（无厚重悬浮投影与霓虹亮边），双模式原位连续平滑过渡。
 */
@Composable
fun ClassTrackGroupedContainer(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = LocalClassTrackVisuals.current.cardCornerRadius.coerceIn(12.dp, 22.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "GroupedContainerGlassBlend"
    )

    val classicBorderColor = if (visuals.isDark) {
        visuals.cardBorderColor.copy(alpha = 0.22f)
    } else {
        Color.Transparent
    }
    val classicBorderWidth = if (visuals.isDark) 0.5.dp else 0.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassElevationShadow(
                shape = shape,
                palette = visuals.glassPalette,
                level = SurfaceLevel.L2_CARD,
                glassBlendProvider = { glassBlendState.value },
                classicShadowAlpha = 0f
            )
            .clip(shape)
            .liquidGlassBlendSurface(
                palette = visuals.glassPalette,
                level = SurfaceLevel.L2_CARD,
                shape = shape,
                accentColor = colorScheme.primary,
                classicBackgroundColor = colorScheme.surface,
                classicBorderColor = classicBorderColor,
                classicBorderWidth = classicBorderWidth,
                glassBlendProvider = { glassBlendState.value },
                accentRimOverride = false,
                classicTopSheen = false
            )
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}

/**
 * 原生分组列表行间极轻发丝分割线（0.5.dp，alpha = 0.08f，默认左侧缩进 16.dp 与主文对齐）。
 */
@Composable
fun ClassTrackGroupedDivider(
    startIndent: Dp = 16.dp,
    modifier: Modifier = Modifier,
    endIndent: Dp = 0.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent, end = endIndent)
            .height(0.5.dp)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    )
}

/**
 * 原生分组列表标准行组件（最小行高 52.dp，完整点击态与无障碍语义合并）：
 * - 左侧主标题（15.sp Medium）+ 可选单行简短副文（12.sp Normal，仅非自解释项使用）；
 * - 右侧次级灰纯值文本（13.sp Normal 等宽数字 tnum）+ 可选自定义 trailing 插槽 + 纤细 `>` 箭头；
 * - 当 `onClick != null && trailingContent == null` 时默认展示右向箭头，亦可显式指定 `showChevron`。
 */
@Composable
fun ClassTrackGroupedRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    valueColor: Color = Color.Unspecified,
    titleColor: Color = Color.Unspecified,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    showChevron: Boolean = onClick != null && trailingContent == null
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val baseTitleColor = if (titleColor != Color.Unspecified) titleColor else colorScheme.onSurface
    val resolvedTitleColor = if (enabled) baseTitleColor else baseTitleColor.copy(alpha = 0.45f)
    val baseValueColor = if (valueColor != Color.Unspecified) valueColor else visuals.mutedTextColor
    val resolvedValueColor = if (enabled) baseValueColor else baseValueColor.copy(alpha = 0.45f)

    val rowModifier = modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .semantics(mergeDescendants = true) {}
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick
                )
            } else {
                Modifier
            }
        )
        .padding(horizontal = 16.dp, vertical = 12.dp)

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingContent != null) {
            leadingContent()
            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = ClassTrackTextStyles.rowTitle,
                color = resolvedTitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = ClassTrackTextStyles.caption,
                    color = visuals.mutedTextColor.copy(alpha = if (enabled) 0.90f else 0.45f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (!value.isNullOrBlank() || trailingContent != null || showChevron) {
            Spacer(modifier = Modifier.width(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!value.isNullOrBlank()) {
                    Text(
                        text = value,
                        style = ClassTrackTextStyles.bodySecondary.tabular(),
                        color = resolvedValueColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (trailingContent != null) {
                    trailingContent()
                }
                if (showChevron) {
                    ClassTrackChevronIcon(
                        tint = visuals.mutedTextColor.copy(alpha = if (enabled) 0.55f else 0.30f)
                    )
                }
            }
        }
    }
}

@Composable
fun Theme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    ClassTrackTheme(
        artistTheme = if (darkTheme) ArtistTheme.ZTMY else ArtistTheme.JAY_CHOU,
        content = content
    )
}
