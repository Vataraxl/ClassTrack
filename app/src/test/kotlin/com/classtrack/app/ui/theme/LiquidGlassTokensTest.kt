package com.classtrack.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.classtrack.app.data.CourseImporter
import com.classtrack.app.data.ThemePaletteGenerator
import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.CornerStyle
import com.classtrack.app.data.model.CourseCardStyle
import com.classtrack.app.data.model.CustomThemeConfig
import com.classtrack.app.data.model.DefaultPresets
import com.classtrack.app.data.model.GridStyle
import com.classtrack.app.data.model.MusicGenre
import com.classtrack.app.data.model.ScheduleBackup
import com.classtrack.app.data.model.ThemeFontPreset
import com.classtrack.app.data.model.ThemeStyleOverride
import com.classtrack.app.data.model.UiStyle
import com.classtrack.app.widget.WidgetThemePalette
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class LiquidGlassTokensTest {

    private val legacyThemeJson = Json { ignoreUnknownKeys = true }

    private data class BuiltInThemeSpec(
        val theme: ArtistTheme,
        val isDark: Boolean,
        val background: Color,
        val surface: Color,
        val surfaceVariant: Color,
        val onSurface: Color,
        val mutedText: Color,
        val border: Color
    )

    private val allBuiltInSpecs = listOf(
        BuiltInThemeSpec(
            ArtistTheme.ZTMY, true,
            ZtmyBackground, ZtmySurface, ZtmySurfaceVariant, ZtmyOnSurface, ZtmyMutedText, ZtmyBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.DAVID_TAO, true,
            TaoBackground, TaoSurface, TaoSurfaceVariant, TaoOnSurface, TaoMutedText, TaoBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.TAYLOR_SWIFT, true,
            SwiftBackground, SwiftSurface, SwiftSurfaceVariant, SwiftOnSurface, SwiftMutedText, SwiftBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.AESPA, true,
            AespaBackground, AespaSurface, AespaSurfaceVariant, AespaOnSurface, AespaMutedText, AespaBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.YORUSHIKA, false,
            YoruBackground, YoruSurface, YoruSurfaceVariant, YoruOnSurface, YoruMutedText, YoruBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.FUJII_KAZE, false,
            KazeBackground, KazeSurface, KazeSurfaceVariant, KazeOnSurface, KazeMutedText, KazeBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.JAY_CHOU, false,
            JayBackground, JaySurface, JaySurfaceVariant, JayOnSurface, JayMutedText, JayBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.FAYE_WONG, true,
            FayeBackground, FayeSurface, FayeSurfaceVariant, FayeOnSurface, FayeMutedText, FayeBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.EASON_CHAN, false,
            EasonBackground, EasonSurface, EasonSurfaceVariant, EasonOnSurface, EasonMutedText, EasonBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.THE_WEEKND, true,
            WeekndBackground, WeekndSurface, WeekndSurfaceVariant, WeekndOnSurface, WeekndMutedText, WeekndBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.FRANK_OCEAN, false,
            FrankBackground, FrankSurface, FrankSurfaceVariant, FrankOnSurface, FrankMutedText, FrankBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.LANA_DEL_REY, false,
            LanaBackground, LanaSurface, LanaSurfaceVariant, LanaOnSurface, LanaMutedText, LanaBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.NEWJEANS, false,
            NewJeansBackground, NewJeansSurface, NewJeansSurfaceVariant, NewJeansOnSurface, NewJeansMutedText, NewJeansBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.IU, false,
            IuBackground, IuSurface, IuSurfaceVariant, IuOnSurface, IuMutedText, IuBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.BLACKPINK, true,
            BlackpinkBackground, BlackpinkSurface, BlackpinkSurfaceVariant, BlackpinkOnSurface, BlackpinkMutedText, BlackpinkBorder
        ),
        BuiltInThemeSpec(
            ArtistTheme.YOASOBI, true,
            YoasobiBackground, YoasobiSurface, YoasobiSurfaceVariant, YoasobiOnSurface, YoasobiMutedText, YoasobiBorder
        )
    )

    // WCAG 2.1 sRGB 相对亮度与对比度精确计算（纯 JVM 数学实现，无 Android 运行时依赖）
    private fun linearizeSrgb(channel: Float): Double {
        val c = channel.coerceIn(0f, 1f).toDouble()
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun relativeLuminance(color: Color): Double =
        0.2126 * linearizeSrgb(color.red) +
            0.7152 * linearizeSrgb(color.green) +
            0.0722 * linearizeSrgb(color.blue)

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun compositeOver(fg: Color, fgAlpha: Float, bg: Color): Color {
        val a = fgAlpha.coerceIn(0f, 1f)
        val inv = 1f - a
        return Color(
            red = (fg.red * a + bg.red * inv).coerceIn(0f, 1f),
            green = (fg.green * a + bg.green * inv).coerceIn(0f, 1f),
            blue = (fg.blue * a + bg.blue * inv).coerceIn(0f, 1f),
            alpha = 1f
        )
    }

    private fun addClamped(base: Color, add: Color, factor: Float): Color = Color(
        red = (base.red + add.red * factor).coerceIn(0f, 1f),
        green = (base.green + add.green * factor).coerceIn(0f, 1f),
        blue = (base.blue + add.blue * factor).coerceIn(0f, 1f),
        alpha = 1f
    )

    @Test
    fun allBuiltInThemes_meetWcagContrast_inClassicAndGlassL1L2PeakZones() {
        for (item in allBuiltInSpecs) {
            val palette = LiquidGlassDefaults.paletteFor(item.theme, item.isDark)
            val l1Spec = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L1_RECESSED, item.isDark)
            val l2Spec = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L2_CARD, item.isDark)

            val scheme = if (item.isDark) {
                darkColorScheme(
                    background = item.background,
                    surface = item.surface,
                    surfaceVariant = item.surfaceVariant
                )
            } else {
                lightColorScheme(
                    background = item.background,
                    surface = item.surface,
                    surfaceVariant = item.surfaceVariant
                )
            }
            val visuals = ClassTrackVisuals(
                artistTheme = item.theme,
                themeDisplayName = item.theme.displayName,
                artistDisplayName = item.theme.artistName,
                isDark = item.isDark,
                cardBorderColor = item.border,
                mutedTextColor = item.mutedText,
                cardCornerRadius = 16.dp,
                trackBackgroundPalette = ZtmyTrackPalette,
                trackAccentPalette = ZtmyTrackAccentPalette,
                uiStyle = UiStyle.GLASS,
                glassPalette = palette
            )

            // 1. Classic L2 surface 对比度
            val classicOnSurface = contrastRatio(item.onSurface, item.surface)
            val classicMuted = contrastRatio(item.mutedText, item.surface)
            assertTrue("${item.theme} Classic L2 onSurface=$classicOnSurface < 9.0", classicOnSurface >= 9.0)
            assertTrue("${item.theme} Classic L2 muted=$classicMuted < 4.6", classicMuted >= 4.6)

            // 2. Classic L1 recessed 凹槽对比度（叠于 surface 之上）
            val recessedColor = visuals.recessedSurfaceColor(scheme)
            val classicRecessedComposed = compositeOver(recessedColor, recessedColor.alpha, item.surface)
            val classicRecessedOnSurface = contrastRatio(item.onSurface, classicRecessedComposed)
            val classicRecessedMuted = contrastRatio(item.mutedText, classicRecessedComposed)
            assertTrue("${item.theme} Classic L1 onSurface=$classicRecessedOnSurface < 9.0", classicRecessedOnSurface >= 9.0)
            assertTrue("${item.theme} Classic L1 muted=$classicRecessedMuted < 4.6", classicRecessedMuted >= 4.6)

            // 3. Glass L0 极光峰值区（最极端极光叠加底色）
            val peakBackdrop = compositeOver(
                palette.auroraPolePrimary,
                palette.auroraPolePrimaryAlpha,
                palette.backdropBaseTop
            )

            // 4. Glass L1 凹槽峰值区
            val glassL1Body = compositeOver(palette.recessedCore, l1Spec.coreTopAlpha, peakBackdrop)
            val glassL1OnSurface = contrastRatio(item.onSurface, glassL1Body)
            val glassL1Muted = contrastRatio(item.mutedText, glassL1Body)
            assertTrue("${item.theme} Glass L1 onSurface=$glassL1OnSurface < 9.0", glassL1OnSurface >= 9.0)
            assertTrue("${item.theme} Glass L1 muted=$glassL1Muted < 4.6", glassL1Muted >= 4.6)

            // 5. Glass L2 卡片顶部弯月弧最极端峰值区（同时叠加极光峰值 + 顶部弯月高光）
            val glassL2Core = compositeOver(palette.glassCoreTop, l2Spec.coreTopAlpha, peakBackdrop)
            val glassL2PeakMeniscus = addClamped(
                glassL2Core,
                palette.specularHighlightTint,
                l2Spec.meniscusSheenAlpha
            )
            val glassL2OnSurface = contrastRatio(item.onSurface, glassL2PeakMeniscus)
            val glassL2Muted = contrastRatio(item.mutedText, glassL2PeakMeniscus)
            assertTrue("${item.theme} Glass L2 peak onSurface=$glassL2OnSurface < 9.0", glassL2OnSurface >= 9.0)
            assertTrue("${item.theme} Glass L2 peak muted=$glassL2Muted < 4.6", glassL2Muted >= 4.6)
        }
    }

    @Test
    fun calibratedPrimaryAndSecondaryAccents_meetWcagAaPlus() {
        val kazeOnWhite = contrastRatio(KazePrimary, Color.White)
        val kazeOnPaper = contrastRatio(KazePrimary, KazeBackground)
        assertTrue("KazePrimary on White=$kazeOnWhite < 5.0", kazeOnWhite >= 5.0)
        assertTrue("KazePrimary on Paper=$kazeOnPaper < 4.7", kazeOnPaper >= 4.7)

        val yoruOnWhite = contrastRatio(YoruSecondary, Color.White)
        val yoruOnPaper = contrastRatio(YoruSecondary, YoruBackground)
        assertTrue("YoruSecondary on White=$yoruOnWhite < 5.0", yoruOnWhite >= 5.0)
        assertTrue("YoruSecondary on Paper=$yoruOnPaper < 5.0", yoruOnPaper >= 5.0)
    }

    @Test
    fun warmThemes_preserveWarmTemperature_withoutColdBlueShift() {
        val kaze = LiquidGlassDefaults.paletteFor(ArtistTheme.FUJII_KAZE, isDark = false)
        assertTrue("FUJII_KAZE glassCoreTop 必须偏暖 (R > B)", kaze.glassCoreTop.red > kaze.glassCoreTop.blue)
        assertTrue("FUJII_KAZE glassCoreBottom 必须偏暖 (R > B)", kaze.glassCoreBottom.red > kaze.glassCoreBottom.blue)
        assertTrue("FUJII_KAZE backdropBaseMid 必须偏暖 (R > B)", kaze.backdropBaseMid.red > kaze.backdropBaseMid.blue)

        val jay = LiquidGlassDefaults.paletteFor(ArtistTheme.JAY_CHOU, isDark = false)
        assertTrue("JAY_CHOU glassCoreTop 必须偏暖 (R > B)", jay.glassCoreTop.red > jay.glassCoreTop.blue)
        assertTrue("JAY_CHOU glassCoreBottom 必须偏暖 (R > B)", jay.glassCoreBottom.red > jay.glassCoreBottom.blue)
        assertTrue("JAY_CHOU backdropBaseMid 必须偏暖 (R > B)", jay.backdropBaseMid.red > jay.backdropBaseMid.blue)

        val tao = LiquidGlassDefaults.paletteFor(ArtistTheme.DAVID_TAO, isDark = true)
        assertTrue("DAVID_TAO glassCoreTop 必须保持暖曜石 (R >= B)", tao.glassCoreTop.red >= tao.glassCoreTop.blue)
        assertTrue("DAVID_TAO glassCoreBottom 必须保持暖曜石 (R >= B)", tao.glassCoreBottom.red >= tao.glassCoreBottom.blue)
    }

    @Test
    fun extremeCustomJsonThemes_areClampedSafelyWithNoNanOrOverflow() {
        val extremeSchemes: List<Pair<ColorScheme, Boolean>> = listOf(
            darkColorScheme(
                background = Color(0xFF000000),
                surface = Color(0xFF000000),
                surfaceVariant = Color(0xFF000000),
                primary = Color(0xFF000000),
                secondary = Color(0xFFFFFFFF),
                tertiary = Color(0xFF00FF00),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFFFFFFF)
            ) to true,
            lightColorScheme(
                background = Color(0xFFFFFFFF),
                surface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFFFFFFFF),
                primary = Color(0xFF000000),
                secondary = Color(0xFFFFFFFF),
                tertiary = Color(0xFF00FF00),
                onBackground = Color(0xFF000000),
                onSurface = Color(0xFF000000)
            ) to false,
            darkColorScheme(
                background = Color(0xFF0A0A0A),
                surface = Color(0xFF121212),
                surfaceVariant = Color(0xFF1F1F1F),
                primary = Color(0xFFFFFFFF),
                secondary = Color(0xFF80FF00),
                tertiary = Color(0xFF00FFFF),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFFFFFFF)
            ) to true
        )

        for ((scheme, isDark) in extremeSchemes) {
            val p = LiquidGlassDefaults.buildCustomPalette(scheme, isDark)
            listOf(
                p.auroraPolePrimaryAlpha,
                p.auroraPoleSecondaryAlpha,
                p.auroraPoleTertiaryAlpha,
                p.grainStrength
            ).forEach { alpha ->
                assertTrue("Alpha 必须为有限数值", alpha.isFinite())
                assertTrue("Alpha 必须位于 [0, 1] 区间，实得 $alpha", alpha in 0f..1f)
            }
            listOf(
                p.glassCoreTop,
                p.glassCoreBottom,
                p.recessedCore,
                p.specularHighlightTint,
                p.secondaryCausticTint,
                p.backdropBaseTop,
                p.backdropBaseMid,
                p.backdropBaseBottom
            ).forEach { color ->
                assertTrue(color.red in 0f..1f && color.green in 0f..1f && color.blue in 0f..1f)
            }
            if (isDark) {
                assertTrue(
                    "深色 CUSTOM_JSON 的 L1 recessedCore 亮度不得高于 L2 glassCoreTop",
                    relativeLuminance(p.recessedCore) <= relativeLuminance(p.glassCoreTop)
                )
            }
        }

        // 验证亮度安全夹钳在纯黑浅色 / 纯白深色下准确生效
        val lightBlackPole = LiquidGlassDefaults.buildCustomPalette(
            lightColorScheme(primary = Color.Black, secondary = Color.Black, tertiary = Color.Black),
            isDark = false
        )
        assertEquals(0.12f * 0.65f, lightBlackPole.auroraPolePrimaryAlpha, 1e-4f)

        val darkWhitePole = LiquidGlassDefaults.buildCustomPalette(
            darkColorScheme(primary = Color.White, secondary = Color.White, tertiary = Color.White),
            isDark = true
        )
        assertEquals(0.19f * 0.78f, darkWhitePole.auroraPolePrimaryAlpha, 1e-4f)
    }

    @Test
    fun surfaceLevelSpecs_enforceOpacityMonotonicityAndR5R6Invariants() {
        assertEquals(8, SurfaceLevel.entries.size)

        for (isDark in listOf(true, false)) {
            val l1 = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L1_RECESSED, isDark)
            val l2 = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L2_CARD, isDark)
            val l3 = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L3_FLOATING, isDark)
            val l4 = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L4_MODAL, isDark)
            val compact = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L2_COMPACT_CELL, isDark)
            val canvas = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L0_CANVAS, isDark)

            // 阻隔度严格单调递增：L1 < L2 < L3 < L4
            assertTrue("isDark=$isDark coreTopAlpha 需满足 L1 < L2", l1.coreTopAlpha < l2.coreTopAlpha)
            assertTrue("isDark=$isDark coreTopAlpha 需满足 L2 < L3", l2.coreTopAlpha < l3.coreTopAlpha)
            assertTrue("isDark=$isDark coreTopAlpha 需满足 L3 < L4", l3.coreTopAlpha < l4.coreTopAlpha)
            assertTrue("isDark=$isDark coreBottomAlpha 需满足 L1 < L2", l1.coreBottomAlpha < l2.coreBottomAlpha)
            assertTrue("isDark=$isDark coreBottomAlpha 需满足 L2 < L3", l2.coreBottomAlpha < l3.coreBottomAlpha)
            assertTrue("isDark=$isDark coreBottomAlpha 需满足 L3 < L4", l3.coreBottomAlpha < l4.coreBottomAlpha)

            // R6：L1_RECESSED 非高亮态默认 0.dp 无外框且严禁投影
            assertEquals(0.dp, l1.rimWidthDp)
            assertEquals(0f, l1.rimPrimaryCornerAlpha, 0f)
            assertEquals(0f, l1.rimSecondaryCornerAlpha, 0f)
            assertEquals(0f, l1.rimMidAlpha, 0f)
            assertEquals(0f, l1.outerHairlineAlpha, 0f)
            assertFalse("L1_RECESSED 严禁开启投影", l1.shadow.enabled)
            assertFalse("L2_COMPACT_CELL 严禁开启投影", compact.shadow.enabled)
            assertFalse("L0_CANVAS 严禁开启投影", canvas.shadow.enabled)
        }

        // R5：锁定 L2 深色晶透极光校准数值
        val l2Dark = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L2_CARD, isDark = true)
        assertEquals(0.66f, l2Dark.coreTopAlpha, 1e-4f)
        assertEquals(0.50f, l2Dark.coreBottomAlpha, 1e-4f)
        assertEquals(0.082f, l2Dark.meniscusSheenAlpha, 1e-4f)

        // L4_MODAL 抗透字重影高阻隔校准锁定（浅色 0.988/0.982，深色 0.980/0.968）
        val l4Dark = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L4_MODAL, isDark = true)
        assertEquals(0.980f, l4Dark.coreTopAlpha, 1e-4f)
        assertEquals(0.968f, l4Dark.coreBottomAlpha, 1e-4f)
        val l4Light = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L4_MODAL, isDark = false)
        assertEquals(0.988f, l4Light.coreTopAlpha, 1e-4f)
        assertEquals(0.982f, l4Light.coreBottomAlpha, 1e-4f)
    }

    @Test
    fun agslShaderSources_enforceR1R2R4SafetyInvariants() {
        val allShaders = listOf(
            "LIQUID_AURORA_BACKDROP_AGSL" to LIQUID_AURORA_BACKDROP_AGSL,
            "LIQUID_GLASS_SURFACE_AGSL" to LIQUID_GLASS_SURFACE_AGSL,
            "LIQUID_GLASS_SHADOW_AGSL" to LIQUID_GLASS_SHADOW_AGSL
        )
        val forbiddenPowSquare = Regex("""pow\s*\([^;]*,\s*2(?:\.0)?\s*\)""")
        val rawPowCall = Regex("""(?<![A-Za-z0-9_])pow\s*\(""")

        for ((name, source) in allShaders) {
            assertFalse("$name 禁止包含 pow(expr, 2.0)（违反 R2）", forbiddenPowSquare.containsMatchIn(source))
            // 除了 safePow 函数体自身定义行，其他任何位置严禁裸调用 pow(...)
            val stripped = source.replace("return x > 1e-4 ? pow(x, p) : 0.0;", "")
            assertFalse("$name 存在未经 safePow 保护的裸 pow 调用（违反 R2）", rawPowCall.containsMatchIn(stripped))
        }

        // R4：表面与阴影着色器均使用四角 uCornerRadiiPx + sdRoundedBox4
        assertTrue(LIQUID_GLASS_SURFACE_AGSL.contains("uniform float4 uCornerRadiiPx"))
        assertTrue(LIQUID_GLASS_SURFACE_AGSL.contains("sdRoundedBox4"))
        assertTrue(LIQUID_GLASS_SURFACE_AGSL.contains("max(length(np), 1e-4)"))

        assertTrue(LIQUID_GLASS_SHADOW_AGSL.contains("uniform float4 uCornerRadiiPx"))
        assertTrue(LIQUID_GLASS_SHADOW_AGSL.contains("sdRoundedBox4"))
        // R1：阴影着色器必须内沿早退挖空
        assertTrue(LIQUID_GLASS_SHADOW_AGSL.contains("if (dInner <= -0.5) return half4(0.0);"))
        // 去霓虹内发光晕 & L4 0.995 clamp 上限校验
        assertFalse("LIQUID_GLASS_SURFACE_AGSL 必须移除毛茸茸的 rimInnerHalo 霓虹内发光", LIQUID_GLASS_SURFACE_AGSL.contains("rimInnerHalo"))
        assertTrue("LIQUID_GLASS_SURFACE_AGSL 必须支持 0.995 高阻隔上限", LIQUID_GLASS_SURFACE_AGSL.contains("half(0.995)"))
    }

    @Test
    fun typographyScaleAndDefaultTheme_matchDesignFoundationContract() {
        // 决策 2B：全新默认主题切换为温润浅色 JAY_CHOU
        assertEquals(ArtistTheme.JAY_CHOU, ScheduleBackup().artistTheme)

        val defaultTypo = buildArtistTypography(ArtistTheme.JAY_CHOU)
        // JAY_CHOU 默认搭配杂志衬线 (ClassTrackSerif)，正文保持无衬线 (ClassTrackSans) 混排
        assertEquals(ClassTrackSerif, defaultTypo.headlineMedium.fontFamily)
        assertEquals(ClassTrackSerif, defaultTypo.titleMedium.fontFamily)
        assertEquals(ClassTrackSans, defaultTypo.bodyLarge.fontFamily)
        assertEquals(ClassTrackSans, defaultTypo.labelLarge.fontFamily)
        assertEquals(28.sp, defaultTypo.displaySmall.fontSize)
        assertEquals(24.sp, defaultTypo.headlineMedium.fontSize)
        assertEquals(20.sp, defaultTypo.headlineSmall.fontSize)
        assertEquals(20.sp, defaultTypo.titleLarge.fontSize)
        assertEquals(16.sp, defaultTypo.titleMedium.fontSize)
        assertEquals(15.sp, defaultTypo.titleSmall.fontSize)
        assertEquals(15.sp, defaultTypo.bodyLarge.fontSize)
        assertEquals(13.sp, defaultTypo.bodyMedium.fontSize)
        assertEquals(12.sp, defaultTypo.bodySmall.fontSize)
        assertEquals(14.sp, defaultTypo.labelLarge.fontSize)
        assertEquals(12.sp, defaultTypo.labelMedium.fontSize)
        assertEquals(11.sp, defaultTypo.labelSmall.fontSize)
        assertEquals(0.sp, defaultTypo.headlineMedium.letterSpacing)
        assertEquals(false, defaultTypo.bodyLarge.platformStyle?.paragraphStyle?.includeFontPadding)

        // 各预设主题专属字体族 + fontOverride 自由混搭验证
        val kazeTypo = buildArtistTypography(ArtistTheme.FUJII_KAZE)
        assertEquals(ClassTrackSans, kazeTypo.headlineMedium.fontFamily)
        assertEquals(ClassTrackSans, kazeTypo.bodyLarge.fontFamily)

        val taoTypo = buildArtistTypography(ArtistTheme.DAVID_TAO)
        assertEquals(ClassTrackGrotesk, taoTypo.headlineMedium.fontFamily)
        assertEquals(ClassTrackGrotesk, taoTypo.bodyLarge.fontFamily)

        val aespaTypo = buildArtistTypography(ArtistTheme.AESPA)
        assertEquals(ClassTrackMono, aespaTypo.headlineMedium.fontFamily)
        assertEquals(ClassTrackSans, aespaTypo.bodyLarge.fontFamily)

        val overriddenTypo = buildArtistTypography(
            theme = ArtistTheme.JAY_CHOU,
            fontOverride = ThemeFontPreset.MONO
        )
        assertEquals(ClassTrackMono, overriddenTypo.headlineMedium.fontFamily)

        // CUSTOM_JSON 显式 MONO 严禁对中文正文强套 Droid Mono
        val customMono = buildArtistTypography(
            ArtistTheme.CUSTOM_JSON,
            CustomThemeConfig(fontStyle = "MONO")
        )
        assertEquals(ClassTrackSans, customMono.bodyLarge.fontFamily)
        assertEquals("tnum", customMono.bodyLarge.fontFeatureSettings)

        // ClassTrackTextStyles 与 tabular() 辅助契约
        assertEquals("tnum", ClassTrackTextStyles.axisNumber.fontFeatureSettings)
        assertEquals("tnum", ClassTrackTextStyles.axisTime.fontFeatureSettings)
        assertEquals("tnum", defaultTypo.bodyLarge.tabular().fontFeatureSettings)
    }

    @Test
    fun themeStyleLibraryEnumsAndBackwardCompat_workAsExpected() {
        assertEquals(ThemeFontPreset.GROTESK, ThemeFontPreset.fromCode("grotesk"))
        assertEquals(ThemeFontPreset.SANS, ThemeFontPreset.fromCode("unknown"))
        assertEquals(CourseCardStyle.LEFT_RAIL, CourseCardStyle.fromCode("LEFT_RAIL"))
        assertEquals(CourseCardStyle.SOLID_ALBUM, CourseCardStyle.fromCode("solid_album"))
        assertEquals(CourseCardStyle.SOFT_TINT, CourseCardStyle.fromCode(null))
        assertEquals(GridStyle.DOT_MATRIX, GridStyle.fromCode("dot_matrix"))
        assertEquals(GridStyle.DASHED_TRACK, GridStyle.fromCode("DASHED_TRACK"))
        assertEquals(GridStyle.HAIRLINE, GridStyle.fromCode("other"))
        assertEquals(CornerStyle.SHARP, CornerStyle.fromDp(6))
        assertEquals(CornerStyle.STANDARD, CornerStyle.fromDp(14))
        assertEquals(CornerStyle.SOFT, CornerStyle.fromDp(20))
        assertNull(CornerStyle.fromNullableCode("INVALID"))

        assertTrue(ThemeStyleOverride().isAuto)
        assertFalse(ThemeStyleOverride(fontPreset = ThemeFontPreset.SERIF).isAuto)
        assertFalse(ThemeStyleOverride(cornerStyle = CornerStyle.SOFT).isAuto)

        assertEquals(ThemeFontPreset.SERIF, ArtistTheme.JAY_CHOU.defaultStyleSpec.fontPreset)
        assertEquals(ThemeFontPreset.GROTESK, ArtistTheme.DAVID_TAO.defaultStyleSpec.fontPreset)
        assertEquals(ThemeFontPreset.MONO, ArtistTheme.AESPA.defaultStyleSpec.fontPreset)
        assertEquals(ThemeFontPreset.SANS, ArtistTheme.FUJII_KAZE.defaultStyleSpec.fontPreset)
        assertEquals(16, ArtistTheme.builtInThemes.size)
        assertEquals(16, allBuiltInSpecs.size)

        val genreTargets = listOf(
            MusicGenre.MANDOPOP,
            MusicGenre.ENGLISH,
            MusicGenre.KPOP,
            MusicGenre.JPOP
        )
        genreTargets.forEach { genre ->
            val items = ArtistTheme.builtInThemes.filter { it.genre == genre }
            assertEquals("流派 $genre 内置主题数应为 4", 4, items.size)
            assertEquals("流派 $genre 深色主题数应为 2", 2, items.count { it.isDarkPreset })
            assertEquals("流派 $genre 浅色主题数应为 2", 2, items.count { !it.isDarkPreset })
        }

        ArtistTheme.builtInThemes.forEach { theme ->
            val lyrics = DefaultPresets.defaultLyrics.filter { it.artistTheme == theme }
            assertTrue("主题 $theme 歌词数应 >= 4，实际 ${lyrics.size}", lyrics.size >= 4)
            assertEquals(4, themePreviewSwatches(theme).size)
            val widgetPalette = WidgetThemePalette.resolve(theme)
            assertEquals(theme.displayName, widgetPalette.themeTitle)
            assertTrue(widgetPalette.trackAccentArgbs.size >= 6)
        }

        // 向后兼容：旧版无 courseCardStyle / gridStyle 字段的 JSON 仍可安全反序列化
        val legacyJson = """{"id":"legacy_1","themeName":"旧版主题","primaryHex":"#2563EB"}"""
        val decodedLegacy = legacyThemeJson.decodeFromString<CustomThemeConfig>(legacyJson)
        assertEquals("SOFT_TINT", decodedLegacy.courseCardStyle)
        assertEquals("HAIRLINE", decodedLegacy.gridStyle)

        // 色板推演保留 GROTESK、EDITORIAL_OUTLINE、DOT_MATRIX 与手动辅助色
        val derived = ThemePaletteGenerator.deriveCompleteTheme(
            buildJsonObject {
                put("themeName", "工业节拍")
                put("isDark", true)
                put("backgroundHex", "#0E1320")
                put("primaryHex", "#38BDF8")
                put("fontStyle", "GROTESK")
                put("courseCardStyle", "EDITORIAL_OUTLINE")
                put("gridStyle", "DOT_MATRIX")
            }
        )
        assertEquals("GROTESK", derived.fontStyle)
        assertEquals("EDITORIAL_OUTLINE", derived.courseCardStyle)
        assertEquals("DOT_MATRIX", derived.gridStyle)

        val recomputed = ThemePaletteGenerator.recomputeFromEditedCore(
            base = derived.copy(secondaryHex = "#F59E0B"),
            recomputeColors = true,
            preserveSecondary = true
        )
        assertEquals("#F59E0B", recomputed.secondaryHex)
        assertEquals("EDITORIAL_OUTLINE", recomputed.courseCardStyle)
        assertEquals("DOT_MATRIX", recomputed.gridStyle)

        val aiPrompt = CourseImporter.buildDeepSeekThemePrompt("复古黑胶")
        assertTrue(aiPrompt.contains("GROTESK"))
        assertTrue(aiPrompt.contains("courseCardStyle"))
        assertTrue(aiPrompt.contains("gridStyle"))
    }

    @Test
    fun clampCornerRadiiPx_supportsSharpZeroAsymmetricBottomSheetAndPillClamping() {
        // 0.0 直角保持精确 0f 不被强行圆化
        val zero = clampCornerRadiiPx(0f, 0f, 0f, 0f, 360f, 56f)
        assertEquals(0f, zero[0], 0f)
        assertEquals(0f, zero[1], 0f)
        assertEquals(0f, zero[2], 0f)
        assertEquals(0f, zero[3], 0f)

        // 底抽非对称圆角 (28, 28, 0, 0) 精确保留底角直角
        val sheet = clampCornerRadiiPx(28f, 28f, 0f, 0f, 400f, 500f)
        assertEquals(28f, sheet[0], 1e-4f)
        assertEquals(28f, sheet[1], 1e-4f)
        assertEquals(0f, sheet[2], 0f)
        assertEquals(0f, sheet[3], 0f)

        // 超大胶囊半径 999f 等比收敛至 min(w, h) / 2
        val pill = clampCornerRadiiPx(999f, 999f, 999f, 999f, 200f, 48f)
        assertEquals(24f, pill[0], 1e-4f)
        assertEquals(24f, pill[1], 1e-4f)
        assertEquals(24f, pill[2], 1e-4f)
        assertEquals(24f, pill[3], 1e-4f)
    }
}
