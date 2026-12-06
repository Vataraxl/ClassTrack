package com.classtrack.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.UiStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class LiquidGlassTokensTest {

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

        // R5：锁定 L2 深色校准数值
        val l2Dark = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L2_CARD, isDark = true)
        assertEquals(0.72f, l2Dark.coreTopAlpha, 1e-4f)
        assertEquals(0.62f, l2Dark.coreBottomAlpha, 1e-4f)
        assertEquals(0.055f, l2Dark.meniscusSheenAlpha, 1e-4f)

        // L4_MODAL 抗透字重影高阻隔校准锁定
        val l4Dark = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L4_MODAL, isDark = true)
        assertEquals(0.94f, l4Dark.coreTopAlpha, 1e-4f)
        assertEquals(0.89f, l4Dark.coreBottomAlpha, 1e-4f)
        val l4Light = LiquidGlassDefaults.opticalSpec(SurfaceLevel.L4_MODAL, isDark = false)
        assertEquals(0.975f, l4Light.coreTopAlpha, 1e-4f)
        assertEquals(0.945f, l4Light.coreBottomAlpha, 1e-4f)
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
