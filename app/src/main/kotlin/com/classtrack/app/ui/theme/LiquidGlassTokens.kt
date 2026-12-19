package com.classtrack.app.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.classtrack.app.data.model.ArtistTheme
import kotlin.math.min

/**
 * 全应用唯一空间层级枚举（L0–L4 共 8 档，Classic 与 Liquid Glass 双模式共用）：
 * 所有容器与修饰符统一消费此枚举，替代分散手写的透明度、描边与投影参数。
 */
enum class SurfaceLevel {
    /** L0 底层画布 / 全屏丝绸极光氛围场（无投影、无描边） */
    L0_CANVAS,
    /** L1 内凹槽、次级分组、表单槽、已结束课卡（默认 0.dp 无外框、严禁投影） */
    L1_RECESSED,
    /** L2 页面主内容卡片、标准课程卡、高校目录卡（单层轻柔外沿接触影） */
    L2_CARD,
    /** L2-Hero 焦点强调卡片（日视图进行中/下一节焦点卡、主题当前唱盘卡，双层柔和外沿影） */
    L2_HERO,
    /** L2-Compact 周课表高频课程块（纯 Canvas 单遍绘制，绝对禁止投影与 AGSL） */
    L2_COMPACT_CELL,
    /** L3-Subtle 轻量悬浮条（底部黑胶歌词条、非本周提示条、「回今天」胶囊） */
    L3_SUBTLE_FLOAT,
    /** L3 悬浮交互层（顶栏、悬浮 Dock 底栏、主 CTA 胶囊、分段滑块 Thumb） */
    L3_FLOATING,
    /** L4 模态与浮层（悬浮 Toast、加课/作息/确认弹窗、黑胶唱片柜底抽、教务全屏页） */
    L4_MODAL
}

/**
 * 四角独立圆角规格（顺时针：左上、右上、右下、左下）：
 * 支持 0.dp 锐利直角（如顶栏、无圆角自定义主题）与非对称底抽圆角 (28.dp, 28.dp, 0.dp, 0.dp)。
 */
@Immutable
data class CornerRadii(
    val topStart: Dp,
    val topEnd: Dp,
    val bottomEnd: Dp,
    val bottomStart: Dp
) {
    fun toRoundedCornerShape(): RoundedCornerShape = RoundedCornerShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart
    )

    companion object {
        val Zero = CornerRadii(0.dp, 0.dp, 0.dp, 0.dp)

        fun uniform(radius: Dp): CornerRadii = CornerRadii(radius, radius, radius, radius)

        fun topOnly(radius: Dp): CornerRadii = CornerRadii(radius, radius, 0.dp, 0.dp)

        fun bottomOnly(radius: Dp): CornerRadii = CornerRadii(0.dp, 0.dp, radius, radius)
    }
}

/**
 * 像素级四角圆角比例夹钳（符合 CSS/Skia 规范）：
 * 保留 0f 直角不做强行圆化，仅在相邻圆角之和超过对应边长时等比缩放，防止 SDF 与路径绘制越界或 NaN。
 */
internal fun clampCornerRadiiPx(
    topLeft: Float,
    topRight: Float,
    bottomRight: Float,
    bottomLeft: Float,
    width: Float,
    height: Float
): FloatArray {
    val w = width.coerceAtLeast(0f)
    val h = height.coerceAtLeast(0f)
    var tl = if (topLeft.isFinite()) topLeft.coerceAtLeast(0f) else 0f
    var tr = if (topRight.isFinite()) topRight.coerceAtLeast(0f) else 0f
    var br = if (bottomRight.isFinite()) bottomRight.coerceAtLeast(0f) else 0f
    var bl = if (bottomLeft.isFinite()) bottomLeft.coerceAtLeast(0f) else 0f

    if (w <= 0f || h <= 0f) {
        return floatArrayOf(0f, 0f, 0f, 0f)
    }

    var scale = 1f
    val topSum = tl + tr
    if (topSum > w && topSum > 0f) scale = min(scale, w / topSum)
    val bottomSum = bl + br
    if (bottomSum > w && bottomSum > 0f) scale = min(scale, w / bottomSum)
    val leftSum = tl + bl
    if (leftSum > h && leftSum > 0f) scale = min(scale, h / leftSum)
    val rightSum = tr + br
    if (rightSum > h && rightSum > 0f) scale = min(scale, h / rightSum)

    if (scale < 1f) {
        tl *= scale
        tr *= scale
        br *= scale
        bl *= scale
    }
    return floatArrayOf(tl, tr, br, bl)
}

/**
 * 将 Compose [Shape] 在当前绘制尺寸与像素密度下精确解析为像素级四角圆角 [tl, tr, br, bl]。
 */
internal fun resolveCornerRadiiPx(
    shape: Shape,
    size: Size,
    density: Density,
    fallback: CornerRadii = CornerRadii.Zero
): FloatArray {
    if (shape === RectangleShape) {
        return floatArrayOf(0f, 0f, 0f, 0f)
    }
    if (shape is CornerBasedShape) {
        val tl = shape.topStart.toPx(size, density)
        val tr = shape.topEnd.toPx(size, density)
        val br = shape.bottomEnd.toPx(size, density)
        val bl = shape.bottomStart.toPx(size, density)
        return clampCornerRadiiPx(tl, tr, br, bl, size.width, size.height)
    }
    return with(density) {
        clampCornerRadiiPx(
            topLeft = fallback.topStart.toPx(),
            topRight = fallback.topEnd.toPx(),
            bottomRight = fallback.bottomEnd.toPx(),
            bottomLeft = fallback.bottomStart.toPx(),
            width = size.width,
            height = size.height
        )
    }
}

/**
 * 主题专属液态玻璃与极光氛围色板：
 * 针对 16 套内置专辑主题手工校准冷暖色温，并对 CUSTOM_JSON 实施亮度安全夹钳派生，
 * 根治暖调主题发冷发青与深色模式 L1 反向凸起问题。
 */
@Immutable
data class GlassThemePalette(
    val isDark: Boolean,
    /** L2–L4 玻璃实体左上/顶部色温基底（不含层级透明度，由 GlassOpticalSpec 调制） */
    val glassCoreTop: Color,
    /** L2–L4 玻璃实体右下/底部色温基底 */
    val glassCoreBottom: Color,
    /** L1 内凹槽专属基底（深色严守比 L2 更暗以形成真内凹） */
    val recessedCore: Color,
    /** 顶部弯月弧与左上主菲涅尔高光色调 */
    val specularHighlightTint: Color,
    /** 右下副焦散边与底部内部回光色调 */
    val secondaryCausticTint: Color,
    /** 浅色模式外侧极细微对比分离线基色（深色为透明） */
    val outerHairlineColor: Color,
    /** Ambient 宽扩散投影基色 */
    val shadowAmbientColor: Color,
    /** Key 近距接触投影基色 */
    val shadowKeyColor: Color,
    /** L0 极光氛围背景 3 段纵向基色 */
    val backdropBaseTop: Color,
    val backdropBaseMid: Color,
    val backdropBaseBottom: Color,
    /** L0 极光氛围 3 极柔和弥散光斑色与上限透明度 */
    val auroraPolePrimary: Color,
    val auroraPolePrimaryAlpha: Float,
    val auroraPoleSecondary: Color,
    val auroraPoleSecondaryAlpha: Float,
    val auroraPoleTertiary: Color,
    val auroraPoleTertiaryAlpha: Float,
    /** L0 背景防色带 IGN 微颗粒强度 */
    val grainStrength: Float
)

/**
 * 外沿挖空式双层投影规格（用于 API 33+ LIQUID_GLASS_SHADOW_AGSL 与 API 26–32 clipOutPath 降级）：
 * L0 / L1_RECESSED / L2_COMPACT_CELL 强制关闭以守住 120Hz 帧预算。
 */
@Immutable
data class GlassShadowSpec(
    val enabled: Boolean,
    val ambientRadius: Dp,
    val ambientOffsetY: Dp,
    val ambientAlpha: Float,
    val keyEnabled: Boolean,
    val keyRadius: Dp,
    val keyOffsetY: Dp,
    val keySpread: Dp,
    val keyAlpha: Float
) {
    companion object {
        val None = GlassShadowSpec(
            enabled = false,
            ambientRadius = 0.dp,
            ambientOffsetY = 0.dp,
            ambientAlpha = 0f,
            keyEnabled = false,
            keyRadius = 0.dp,
            keyOffsetY = 0.dp,
            keySpread = 0.dp,
            keyAlpha = 0f
        )
    }
}

/**
 * 单级表面的精确光学参数包（对应 SurfaceLevel × 深/浅模式）。
 */
@Immutable
data class GlassOpticalSpec(
    val coreTopAlpha: Float,
    val coreBottomAlpha: Float,
    /** 顶部曲率弯月反光弧峰值 */
    val meniscusSheenAlpha: Float,
    /** 弯月弧纵向覆盖比例 */
    val meniscusHeightRatio: Float,
    /** 右上角内部主色柔和漫射强度 */
    val accentGlowAlpha: Float,
    /** 底部内部焦散微回光强度 */
    val bottomBounceAlpha: Float,
    /** 菲涅尔折射边宽度（L1_RECESSED 非高亮态强制 0.dp） */
    val rimWidthDp: Dp,
    /** 左上主菲涅尔高光峰值（L1_RECESSED 非高亮态强制 0f） */
    val rimPrimaryCornerAlpha: Float,
    /** 右下副菲涅尔焦散峰值 */
    val rimSecondaryCornerAlpha: Float,
    /** 对角腰段折射过渡透明度 */
    val rimMidAlpha: Float,
    /** 浅色模式外微对比分离细线透明度（深色与 L1 为 0f） */
    val outerHairlineAlpha: Float,
    /** L1 顶部隐形内凹阴影强度（其他层级为 0f） */
    val innerRecessAlpha: Float,
    /** 表面微颗粒防色带抖动强度 */
    val grainAlpha: Float,
    /** 外沿挖空双层投影规格 */
    val shadow: GlassShadowSpec
)

/**
 * 下一代液态玻璃与 5 级空间层级的唯一权威 Token 工厂。
 */
object LiquidGlassDefaults {

    // =========================================================================
    // 16 套内置专辑主题手工校准光学色板
    // =========================================================================

    val ZtmyGlassPalette = GlassThemePalette(
        isDark = true,
        glassCoreTop = Color(0xFF1A2236),
        glassCoreBottom = Color(0xFF101524),
        recessedCore = lerp(ZtmyBackground, Color.Black, 0.34f),
        specularHighlightTint = Color(0xFFE4FFF4),
        secondaryCausticTint = Color(0xFFD8CEFF),
        outerHairlineColor = Color.Transparent,
        shadowAmbientColor = Color(0xFF02040A),
        shadowKeyColor = Color(0xFF000000),
        backdropBaseTop = Color(0xFF0A0C13),
        backdropBaseMid = Color(0xFF0E1424),
        backdropBaseBottom = Color(0xFF080B12),
        auroraPolePrimary = ZtmyPrimary,
        auroraPolePrimaryAlpha = 0.195f,
        auroraPoleSecondary = ZtmyTertiary,
        auroraPoleSecondaryAlpha = 0.18f,
        auroraPoleTertiary = ZtmySecondary,
        auroraPoleTertiaryAlpha = 0.13f,
        grainStrength = 0.016f
    )

    val DavidTaoGlassPalette = GlassThemePalette(
        isDark = true,
        glassCoreTop = Color(0xFF231E1C), // 暖曜石修偏（R > B，消除冷蓝串味）
        glassCoreBottom = Color(0xFF151314),
        recessedCore = lerp(TaoBackground, Color.Black, 0.34f),
        specularHighlightTint = Color(0xFFFFE8D6),
        secondaryCausticTint = Color(0xFFFFDFC2),
        outerHairlineColor = Color.Transparent,
        shadowAmbientColor = Color(0xFF080402),
        shadowKeyColor = Color(0xFF000000),
        backdropBaseTop = Color(0xFF0B0A0D),
        backdropBaseMid = Color(0xFF141010),
        backdropBaseBottom = Color(0xFF09090D),
        auroraPolePrimary = TaoPrimary,
        auroraPolePrimaryAlpha = 0.22f,
        auroraPoleSecondary = TaoSecondary,
        auroraPoleSecondaryAlpha = 0.15f,
        auroraPoleTertiary = TaoTertiary,
        auroraPoleTertiaryAlpha = 0.11f,
        grainStrength = 0.016f
    )

    val TaylorSwiftGlassPalette = GlassThemePalette(
        isDark = true,
        glassCoreTop = Color(0xFF1D2548),
        glassCoreBottom = Color(0xFF121833),
        recessedCore = lerp(SwiftBackground, Color.Black, 0.34f),
        specularHighlightTint = Color(0xFFFFE3F2),
        secondaryCausticTint = Color(0xFFD6E6FF),
        outerHairlineColor = Color.Transparent,
        shadowAmbientColor = Color(0xFF040614),
        shadowKeyColor = Color(0xFF000000),
        backdropBaseTop = Color(0xFF0B1024),
        backdropBaseMid = Color(0xFF131A38),
        backdropBaseBottom = Color(0xFF0A0E20),
        auroraPolePrimary = SwiftSecondary,
        auroraPolePrimaryAlpha = 0.22f,
        auroraPoleSecondary = SwiftPrimary,
        auroraPoleSecondaryAlpha = 0.17f,
        auroraPoleTertiary = SwiftTertiary,
        auroraPoleTertiaryAlpha = 0.15f,
        grainStrength = 0.016f
    )

    val AespaGlassPalette = GlassThemePalette(
        isDark = true,
        glassCoreTop = Color(0xFF1C2130), // 冷钛银铬
        glassCoreBottom = Color(0xFF10131F),
        recessedCore = lerp(AespaBackground, Color.Black, 0.34f),
        specularHighlightTint = Color(0xFFDFF9FF),
        secondaryCausticTint = Color(0xFFE7DCFF),
        outerHairlineColor = Color.Transparent,
        shadowAmbientColor = Color(0xFF02030A),
        shadowKeyColor = Color(0xFF000000),
        backdropBaseTop = Color(0xFF080A10),
        backdropBaseMid = Color(0xFF111624),
        backdropBaseBottom = Color(0xFF07090F),
        auroraPolePrimary = AespaPrimary,
        auroraPolePrimaryAlpha = 0.22f,
        auroraPoleSecondary = AespaSecondary,
        auroraPoleSecondaryAlpha = 0.18f,
        auroraPoleTertiary = AespaTertiary,
        auroraPoleTertiaryAlpha = 0.12f,
        grainStrength = 0.016f
    )

    val YorushikaGlassPalette = GlassThemePalette(
        isDark = false,
        glassCoreTop = Color(0xFFFFFFFF),
        glassCoreBottom = Color(0xFFF1F6FD),
        recessedCore = lerp(YoruSurfaceVariant, YoruBackground, 0.45f),
        specularHighlightTint = Color(0xFFFFFFFF),
        secondaryCausticTint = Color(0xFFEBF4FF),
        outerHairlineColor = Color(0xFF1E3A5F),
        shadowAmbientColor = Color(0xFF1B365D),
        shadowKeyColor = Color(0xFF0F172A),
        backdropBaseTop = Color(0xFFF3F7FD),
        backdropBaseMid = Color(0xFFE8F1FC),
        backdropBaseBottom = Color(0xFFF1F5FC),
        auroraPolePrimary = Color(0xFF2563EB),
        auroraPolePrimaryAlpha = 0.20f,
        auroraPoleSecondary = YoruSecondary, // 同步 WCAG 校准后的 #0F766E
        auroraPoleSecondaryAlpha = 0.15f,
        auroraPoleTertiary = Color(0xFFE15B45),
        auroraPoleTertiaryAlpha = 0.10f,
        grainStrength = 0.007f
    )

    val FujiiKazeGlassPalette = GlassThemePalette(
        isDark = false,
        glassCoreTop = Color(0xFFFFFDF9), // 暖胶片米白玉质感（R > B）
        glassCoreBottom = Color(0xFFF8F1E6),
        recessedCore = lerp(KazeSurfaceVariant, KazeBackground, 0.45f),
        specularHighlightTint = Color(0xFFFFFDF8),
        secondaryCausticTint = Color(0xFFFFF5E8),
        outerHairlineColor = Color(0xFF4A3525),
        shadowAmbientColor = Color(0xFF4D3321),
        shadowKeyColor = Color(0xFF29221D),
        backdropBaseTop = Color(0xFFFAF6EE),
        backdropBaseMid = Color(0xFFF4EBDC),
        backdropBaseBottom = Color(0xFFF7F0E4),
        auroraPolePrimary = KazePrimary, // 同步 WCAG 校准后的 #C54025
        auroraPolePrimaryAlpha = 0.17f,
        auroraPoleSecondary = Color(0xFFC88A4B),
        auroraPoleSecondaryAlpha = 0.19f,
        auroraPoleTertiary = Color(0xFF2B6E4E),
        auroraPoleTertiaryAlpha = 0.11f,
        grainStrength = 0.007f
    )

    val JayChouGlassPalette = GlassThemePalette(
        isDark = false,
        glassCoreTop = Color(0xFFFFFDF8), // 暖羊皮纸玉质感（R > B）
        glassCoreBottom = Color(0xFFF6EFE0),
        recessedCore = lerp(JaySurfaceVariant, JayBackground, 0.45f),
        specularHighlightTint = Color(0xFFFFFBF2),
        secondaryCausticTint = Color(0xFFFDF2DF),
        outerHairlineColor = Color(0xFF3F2E1E),
        shadowAmbientColor = Color(0xFF4A341C),
        shadowKeyColor = Color(0xFF211A14),
        backdropBaseTop = Color(0xFFFAF6ED),
        backdropBaseMid = Color(0xFFF3E9D6),
        backdropBaseBottom = Color(0xFFF6EFE1),
        auroraPolePrimary = Color(0xFFC97A2B),
        auroraPolePrimaryAlpha = 0.19f,
        auroraPoleSecondary = Color(0xFF235347),
        auroraPoleSecondaryAlpha = 0.12f,
        auroraPoleTertiary = Color(0xFF991B1B),
        auroraPoleTertiaryAlpha = 0.09f,
        grainStrength = 0.007f
    )

    val FayeWongGlassPalette = GlassThemePalette(
        isDark = true,
        glassCoreTop = Color(0xFF152225),
        glassCoreBottom = Color(0xFF0C1416),
        recessedCore = lerp(FayeBackground, Color.Black, 0.34f),
        specularHighlightTint = Color(0xFFD8FFF8),
        secondaryCausticTint = Color(0xFFFFDCE4),
        outerHairlineColor = Color.Transparent,
        shadowAmbientColor = Color(0xFF020708),
        shadowKeyColor = Color(0xFF000000),
        backdropBaseTop = Color(0xFF080F11),
        backdropBaseMid = Color(0xFF0E1B1E),
        backdropBaseBottom = Color(0xFF070D0F),
        auroraPolePrimary = FayePrimary,
        auroraPolePrimaryAlpha = 0.20f,
        auroraPoleSecondary = FayeSecondary,
        auroraPoleSecondaryAlpha = 0.14f,
        auroraPoleTertiary = FayeTertiary,
        auroraPoleTertiaryAlpha = 0.11f,
        grainStrength = 0.016f
    )

    val EasonChanGlassPalette = GlassThemePalette(
        isDark = false,
        glassCoreTop = Color(0xFFFFFCFA),
        glassCoreBottom = Color(0xFFF5EFEA),
        recessedCore = lerp(EasonSurfaceVariant, EasonBackground, 0.45f),
        specularHighlightTint = Color(0xFFFFFAF6),
        secondaryCausticTint = Color(0xFFEBF2F6),
        outerHairlineColor = Color(0xFF3E262C),
        shadowAmbientColor = Color(0xFF472730),
        shadowKeyColor = Color(0xFF1D1719),
        backdropBaseTop = Color(0xFFF8F4F1),
        backdropBaseMid = Color(0xFFF2E9E4),
        backdropBaseBottom = Color(0xFFF5EFEA),
        auroraPolePrimary = EasonPrimary,
        auroraPolePrimaryAlpha = 0.15f,
        auroraPoleSecondary = EasonSecondary,
        auroraPoleSecondaryAlpha = 0.13f,
        auroraPoleTertiary = EasonTertiary,
        auroraPoleTertiaryAlpha = 0.10f,
        grainStrength = 0.007f
    )

    val TheWeekndGlassPalette = GlassThemePalette(
        isDark = true,
        glassCoreTop = Color(0xFF21161C),
        glassCoreBottom = Color(0xFF130B10),
        recessedCore = lerp(WeekndBackground, Color.Black, 0.34f),
        specularHighlightTint = Color(0xFFFFDDE3),
        secondaryCausticTint = Color(0xFFFFE4CE),
        outerHairlineColor = Color.Transparent,
        shadowAmbientColor = Color(0xFF090204),
        shadowKeyColor = Color(0xFF000000),
        backdropBaseTop = Color(0xFF0C080B),
        backdropBaseMid = Color(0xFF180E14),
        backdropBaseBottom = Color(0xFF0A070A),
        auroraPolePrimary = WeekndPrimary,
        auroraPolePrimaryAlpha = 0.20f,
        auroraPoleSecondary = WeekndSecondary,
        auroraPoleSecondaryAlpha = 0.15f,
        auroraPoleTertiary = WeekndTertiary,
        auroraPoleTertiaryAlpha = 0.12f,
        grainStrength = 0.016f
    )

    val FrankOceanGlassPalette = GlassThemePalette(
        isDark = false,
        glassCoreTop = Color(0xFFFFFDF9),
        glassCoreBottom = Color(0xFFF5F3EB),
        recessedCore = lerp(FrankSurfaceVariant, FrankBackground, 0.45f),
        specularHighlightTint = Color(0xFFFFFEF8),
        secondaryCausticTint = Color(0xFFFFF1E8),
        outerHairlineColor = Color(0xFF293B2E),
        shadowAmbientColor = Color(0xFF273D2D),
        shadowKeyColor = Color(0xFF161816),
        backdropBaseTop = Color(0xFFF7F6F1),
        backdropBaseMid = Color(0xFFEFF2EA),
        backdropBaseBottom = Color(0xFFF5F1EB),
        auroraPolePrimary = FrankPrimary,
        auroraPolePrimaryAlpha = 0.16f,
        auroraPoleSecondary = FrankSecondary,
        auroraPoleSecondaryAlpha = 0.14f,
        auroraPoleTertiary = FrankTertiary,
        auroraPoleTertiaryAlpha = 0.10f,
        grainStrength = 0.007f
    )

    val LanaDelReyGlassPalette = GlassThemePalette(
        isDark = false,
        glassCoreTop = Color(0xFFFFFFFF),
        glassCoreBottom = Color(0xFFEDF3F8),
        recessedCore = lerp(LanaSurfaceVariant, LanaBackground, 0.45f),
        specularHighlightTint = Color(0xFFFFFFFF),
        secondaryCausticTint = Color(0xFFFFECEF),
        outerHairlineColor = Color(0xFF1C3947),
        shadowAmbientColor = Color(0xFF1B3A4B),
        shadowKeyColor = Color(0xFF131C24),
        backdropBaseTop = Color(0xFFF4F7FA),
        backdropBaseMid = Color(0xFFE7EFF5),
        backdropBaseBottom = Color(0xFFF1F5F8),
        auroraPolePrimary = LanaPrimary,
        auroraPolePrimaryAlpha = 0.16f,
        auroraPoleSecondary = LanaSecondary,
        auroraPoleSecondaryAlpha = 0.12f,
        auroraPoleTertiary = LanaTertiary,
        auroraPoleTertiaryAlpha = 0.10f,
        grainStrength = 0.007f
    )

    val NewJeansGlassPalette = GlassThemePalette(
        isDark = false,
        glassCoreTop = Color(0xFFFFFFFF),
        glassCoreBottom = Color(0xFFEEF3FD),
        recessedCore = lerp(NewJeansSurfaceVariant, NewJeansBackground, 0.45f),
        specularHighlightTint = Color(0xFFFFFFFF),
        secondaryCausticTint = Color(0xFFFCECF5),
        outerHairlineColor = Color(0xFF1E3769),
        shadowAmbientColor = Color(0xFF1F3B73),
        shadowKeyColor = Color(0xFF10192B),
        backdropBaseTop = Color(0xFFF3F7FE),
        backdropBaseMid = Color(0xFFE6EEFC),
        backdropBaseBottom = Color(0xFFF0F5FD),
        auroraPolePrimary = NewJeansPrimary,
        auroraPolePrimaryAlpha = 0.18f,
        auroraPoleSecondary = NewJeansSecondary,
        auroraPoleSecondaryAlpha = 0.13f,
        auroraPoleTertiary = NewJeansTertiary,
        auroraPoleTertiaryAlpha = 0.11f,
        grainStrength = 0.007f
    )

    val IuGlassPalette = GlassThemePalette(
        isDark = false,
        glassCoreTop = Color(0xFFFFFDFF),
        glassCoreBottom = Color(0xFFF3EDF9),
        recessedCore = lerp(IuSurfaceVariant, IuBackground, 0.45f),
        specularHighlightTint = Color(0xFFFFFFFF),
        secondaryCausticTint = Color(0xFFFCECF3),
        outerHairlineColor = Color(0xFF3E265B),
        shadowAmbientColor = Color(0xFF472969),
        shadowKeyColor = Color(0xFF1C1524),
        backdropBaseTop = Color(0xFFFAF6FC),
        backdropBaseMid = Color(0xFFF1E9F8),
        backdropBaseBottom = Color(0xFFF7F2FA),
        auroraPolePrimary = IuPrimary,
        auroraPolePrimaryAlpha = 0.15f,
        auroraPoleSecondary = IuSecondary,
        auroraPoleSecondaryAlpha = 0.12f,
        auroraPoleTertiary = IuTertiary,
        auroraPoleTertiaryAlpha = 0.10f,
        grainStrength = 0.007f
    )

    val BlackpinkGlassPalette = GlassThemePalette(
        isDark = true,
        glassCoreTop = Color(0xFF1E1622),
        glassCoreBottom = Color(0xFF110B14),
        recessedCore = lerp(BlackpinkBackground, Color.Black, 0.34f),
        specularHighlightTint = Color(0xFFFFDEF0),
        secondaryCausticTint = Color(0xFFD8F4FF),
        outerHairlineColor = Color.Transparent,
        shadowAmbientColor = Color(0xFF070209),
        shadowKeyColor = Color(0xFF000000),
        backdropBaseTop = Color(0xFF0A080C),
        backdropBaseMid = Color(0xFF150E18),
        backdropBaseBottom = Color(0xFF09070B),
        auroraPolePrimary = BlackpinkPrimary,
        auroraPolePrimaryAlpha = 0.20f,
        auroraPoleSecondary = BlackpinkSecondary,
        auroraPoleSecondaryAlpha = 0.14f,
        auroraPoleTertiary = BlackpinkTertiary,
        auroraPoleTertiaryAlpha = 0.11f,
        grainStrength = 0.016f
    )

    val YoasobiGlassPalette = GlassThemePalette(
        isDark = true,
        glassCoreTop = Color(0xFF172242),
        glassCoreBottom = Color(0xFF0C1226),
        recessedCore = lerp(YoasobiBackground, Color.Black, 0.34f),
        specularHighlightTint = Color(0xFFDDF6FF),
        secondaryCausticTint = Color(0xFFFFDCE4),
        outerHairlineColor = Color.Transparent,
        shadowAmbientColor = Color(0xFF02040D),
        shadowKeyColor = Color(0xFF000000),
        backdropBaseTop = Color(0xFF080E20),
        backdropBaseMid = Color(0xFF111B3B),
        backdropBaseBottom = Color(0xFF070C1B),
        auroraPolePrimary = YoasobiPrimary,
        auroraPolePrimaryAlpha = 0.19f,
        auroraPoleSecondary = YoasobiSecondary,
        auroraPoleSecondaryAlpha = 0.15f,
        auroraPoleTertiary = YoasobiTertiary,
        auroraPoleTertiaryAlpha = 0.10f,
        grainStrength = 0.016f
    )

    /**
     * 获取内置专辑主题的校准色板；CUSTOM_JSON 在未传入 ColorScheme 时回退到对应明暗默认色板。
     */
    fun paletteFor(artistTheme: ArtistTheme, isDark: Boolean): GlassThemePalette = when (artistTheme) {
        ArtistTheme.ZTMY -> ZtmyGlassPalette
        ArtistTheme.DAVID_TAO -> DavidTaoGlassPalette
        ArtistTheme.TAYLOR_SWIFT -> TaylorSwiftGlassPalette
        ArtistTheme.AESPA -> AespaGlassPalette
        ArtistTheme.YORUSHIKA -> YorushikaGlassPalette
        ArtistTheme.FUJII_KAZE -> FujiiKazeGlassPalette
        ArtistTheme.JAY_CHOU -> JayChouGlassPalette
        ArtistTheme.FAYE_WONG -> FayeWongGlassPalette
        ArtistTheme.EASON_CHAN -> EasonChanGlassPalette
        ArtistTheme.THE_WEEKND -> TheWeekndGlassPalette
        ArtistTheme.FRANK_OCEAN -> FrankOceanGlassPalette
        ArtistTheme.LANA_DEL_REY -> LanaDelReyGlassPalette
        ArtistTheme.NEWJEANS -> NewJeansGlassPalette
        ArtistTheme.IU -> IuGlassPalette
        ArtistTheme.BLACKPINK -> BlackpinkGlassPalette
        ArtistTheme.YOASOBI -> YoasobiGlassPalette
        ArtistTheme.CUSTOM_JSON -> defaultPalette(isDark)
    }

    fun defaultPalette(isDark: Boolean): GlassThemePalette =
        if (isDark) ZtmyGlassPalette else JayChouGlassPalette

    /**
     * 为 CUSTOM_JSON 动态派生光学色板，内置极端色彩亮度安全夹钳：
     * - 浅色模式下若极光色相对亮度 < 0.08，自动将其透明度上限乘 0.65 防止脏灰发黑；
     * - 深色模式下若极光色相对亮度 > 0.75，自动将其透明度上限乘 0.78 防止荧光过曝压字；
     * - 深色 L1 recessedCore 严守 lerp(background, Color.Black, 0.34f)，确保比 L2 更暗。
     */
    fun buildCustomPalette(colorScheme: ColorScheme, isDark: Boolean): GlassThemePalette {
        fun safePoleAlpha(pole: Color, baseAlpha: Float): Float {
            val lum = pole.luminance().let { if (it.isFinite()) it.coerceIn(0f, 1f) else 0.5f }
            val factor = when {
                !isDark && lum < 0.08f -> 0.65f
                isDark && lum > 0.75f -> 0.78f
                else -> 1f
            }
            return (baseAlpha * factor).coerceIn(0f, 1f)
        }

        val glassCoreTop = if (isDark) {
            lerp(colorScheme.surface, Color.White, 0.07f)
        } else {
            lerp(Color.White, colorScheme.surface, 0.30f)
        }
        val glassCoreBottom = if (isDark) {
            lerp(colorScheme.background, colorScheme.surface, 0.55f)
        } else {
            lerp(colorScheme.background, Color.White, 0.55f)
        }
        val recessedCore = if (isDark) {
            lerp(colorScheme.background, Color.Black, 0.34f)
        } else {
            lerp(colorScheme.surfaceVariant, colorScheme.background, 0.45f)
        }

        return GlassThemePalette(
            isDark = isDark,
            glassCoreTop = glassCoreTop,
            glassCoreBottom = glassCoreBottom,
            recessedCore = recessedCore,
            specularHighlightTint = lerp(Color.White, colorScheme.primary, 0.18f),
            secondaryCausticTint = lerp(Color.White, colorScheme.secondary, 0.18f),
            outerHairlineColor = if (isDark) {
                Color.Transparent
            } else {
                lerp(colorScheme.onSurface, colorScheme.primary, 0.25f)
            },
            shadowAmbientColor = if (isDark) {
                Color(0xFF03040A)
            } else {
                lerp(colorScheme.onBackground, colorScheme.primary, 0.25f)
            },
            shadowKeyColor = if (isDark) Color(0xFF000000) else colorScheme.onBackground,
            backdropBaseTop = colorScheme.background,
            backdropBaseMid = lerp(colorScheme.background, colorScheme.primary, 0.045f),
            backdropBaseBottom = lerp(colorScheme.background, colorScheme.tertiary, 0.04f),
            auroraPolePrimary = colorScheme.primary,
            auroraPolePrimaryAlpha = safePoleAlpha(colorScheme.primary, if (isDark) 0.19f else 0.12f),
            auroraPoleSecondary = colorScheme.secondary,
            auroraPoleSecondaryAlpha = safePoleAlpha(colorScheme.secondary, if (isDark) 0.15f else 0.095f),
            auroraPoleTertiary = colorScheme.tertiary,
            auroraPoleTertiaryAlpha = safePoleAlpha(colorScheme.tertiary, if (isDark) 0.12f else 0.07f),
            grainStrength = if (isDark) 0.016f else 0.007f
        )
    }

    // =========================================================================
    // 8 档 SurfaceLevel × 深/浅模式光学与阴影精确规格表（严格执行 R5 / R6）
    // =========================================================================

    private val l0Dark = GlassOpticalSpec(
        coreTopAlpha = 1f,
        coreBottomAlpha = 1f,
        meniscusSheenAlpha = 0f,
        meniscusHeightRatio = 0f,
        accentGlowAlpha = 0f,
        bottomBounceAlpha = 0f,
        rimWidthDp = 0.dp,
        rimPrimaryCornerAlpha = 0f,
        rimSecondaryCornerAlpha = 0f,
        rimMidAlpha = 0f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.016f,
        shadow = GlassShadowSpec.None
    )

    private val l0Light = l0Dark.copy(grainAlpha = 0.007f)

    // R6：L1_RECESSED 非高亮态强制 0.dp 无外框（rimPrimary=0 / outerHairline=0），严禁外投影
    private val l1RecessedDark = GlassOpticalSpec(
        coreTopAlpha = 0.50f,
        coreBottomAlpha = 0.44f,
        meniscusSheenAlpha = 0.02f,
        meniscusHeightRatio = 0.24f,
        accentGlowAlpha = 0f,
        bottomBounceAlpha = 0.015f,
        rimWidthDp = 0.dp,
        rimPrimaryCornerAlpha = 0f,
        rimSecondaryCornerAlpha = 0f,
        rimMidAlpha = 0f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0.16f,
        grainAlpha = 0.012f,
        shadow = GlassShadowSpec.None
    )

    private val l1RecessedLight = GlassOpticalSpec(
        coreTopAlpha = 0.58f,
        coreBottomAlpha = 0.50f,
        meniscusSheenAlpha = 0.10f,
        meniscusHeightRatio = 0.24f,
        accentGlowAlpha = 0f,
        bottomBounceAlpha = 0.05f,
        rimWidthDp = 0.dp,
        rimPrimaryCornerAlpha = 0f,
        rimSecondaryCornerAlpha = 0f,
        rimMidAlpha = 0f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0.055f,
        grainAlpha = 0.006f,
        shadow = GlassShadowSpec.None
    )

    // 强化 L2/L3 晶透液态玻璃光学规格：通透核体透出弥散极光 + 清晰曲率弯月反光与双角棱边，严格保持 L1 < L2 < L3 < L4 及 WCAG AA+ (>=9.0)
    private val l2CardDark = GlassOpticalSpec(
        coreTopAlpha = 0.66f,
        coreBottomAlpha = 0.50f,
        meniscusSheenAlpha = 0.082f,
        meniscusHeightRatio = 0.36f,
        accentGlowAlpha = 0.11f,
        bottomBounceAlpha = 0.06f,
        rimWidthDp = 1.05.dp,
        rimPrimaryCornerAlpha = 0.56f,
        rimSecondaryCornerAlpha = 0.30f,
        rimMidAlpha = 0.13f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.018f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 11.dp,
            ambientOffsetY = 3.5.dp,
            ambientAlpha = 0.26f,
            keyEnabled = false,
            keyRadius = 0.dp,
            keyOffsetY = 0.dp,
            keySpread = 0.dp,
            keyAlpha = 0f
        )
    )

    private val l2CardLight = GlassOpticalSpec(
        coreTopAlpha = 0.70f,
        coreBottomAlpha = 0.54f,
        meniscusSheenAlpha = 0.46f,
        meniscusHeightRatio = 0.36f,
        accentGlowAlpha = 0.08f,
        bottomBounceAlpha = 0.22f,
        rimWidthDp = 1.05.dp,
        rimPrimaryCornerAlpha = 0.98f,
        rimSecondaryCornerAlpha = 0.72f,
        rimMidAlpha = 0.38f,
        outerHairlineAlpha = 0.095f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.009f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 11.dp,
            ambientOffsetY = 3.5.dp,
            ambientAlpha = 0.065f,
            keyEnabled = false,
            keyRadius = 0.dp,
            keyOffsetY = 0.dp,
            keySpread = 0.dp,
            keyAlpha = 0f
        )
    )

    private val l2HeroDark = GlassOpticalSpec(
        coreTopAlpha = 0.68f,
        coreBottomAlpha = 0.55f,
        meniscusSheenAlpha = 0.115f,
        meniscusHeightRatio = 0.38f,
        accentGlowAlpha = 0.17f,
        bottomBounceAlpha = 0.075f,
        rimWidthDp = 1.15.dp,
        rimPrimaryCornerAlpha = 0.64f,
        rimSecondaryCornerAlpha = 0.36f,
        rimMidAlpha = 0.16f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.018f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 15.dp,
            ambientOffsetY = 5.5.dp,
            ambientAlpha = 0.30f,
            keyEnabled = true,
            keyRadius = 4.dp,
            keyOffsetY = 1.5.dp,
            keySpread = (-0.5).dp,
            keyAlpha = 0.18f
        )
    )

    private val l2HeroLight = GlassOpticalSpec(
        coreTopAlpha = 0.76f,
        coreBottomAlpha = 0.62f,
        meniscusSheenAlpha = 0.50f,
        meniscusHeightRatio = 0.38f,
        accentGlowAlpha = 0.105f,
        bottomBounceAlpha = 0.24f,
        rimWidthDp = 1.15.dp,
        rimPrimaryCornerAlpha = 1.0f,
        rimSecondaryCornerAlpha = 0.76f,
        rimMidAlpha = 0.42f,
        outerHairlineAlpha = 0.10f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.009f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 15.dp,
            ambientOffsetY = 5.5.dp,
            ambientAlpha = 0.08f,
            keyEnabled = true,
            keyRadius = 4.dp,
            keyOffsetY = 1.5.dp,
            keySpread = (-0.5).dp,
            keyAlpha = 0.06f
        )
    )

    // 周课表高频课程块：零阴影、零噪点、极轻 Canvas 单遍绘制
    private val l2CompactCellDark = GlassOpticalSpec(
        coreTopAlpha = 0.80f,
        coreBottomAlpha = 0.60f,
        meniscusSheenAlpha = 0.06f,
        meniscusHeightRatio = 0.32f,
        accentGlowAlpha = 0f,
        bottomBounceAlpha = 0.03f,
        rimWidthDp = 0.65.dp,
        rimPrimaryCornerAlpha = 0.38f,
        rimSecondaryCornerAlpha = 0.18f,
        rimMidAlpha = 0.10f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0f,
        grainAlpha = 0f,
        shadow = GlassShadowSpec.None
    )

    private val l2CompactCellLight = GlassOpticalSpec(
        coreTopAlpha = 0.90f,
        coreBottomAlpha = 0.76f,
        meniscusSheenAlpha = 0.24f,
        meniscusHeightRatio = 0.32f,
        accentGlowAlpha = 0f,
        bottomBounceAlpha = 0.10f,
        rimWidthDp = 0.65.dp,
        rimPrimaryCornerAlpha = 0.62f,
        rimSecondaryCornerAlpha = 0.35f,
        rimMidAlpha = 0.20f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0f,
        grainAlpha = 0f,
        shadow = GlassShadowSpec.None
    )

    private val l3SubtleFloatDark = GlassOpticalSpec(
        coreTopAlpha = 0.72f,
        coreBottomAlpha = 0.62f,
        meniscusSheenAlpha = 0.10f,
        meniscusHeightRatio = 0.36f,
        accentGlowAlpha = 0.12f,
        bottomBounceAlpha = 0.07f,
        rimWidthDp = 0.95.dp,
        rimPrimaryCornerAlpha = 0.58f,
        rimSecondaryCornerAlpha = 0.34f,
        rimMidAlpha = 0.14f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.018f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 9.dp,
            ambientOffsetY = 3.dp,
            ambientAlpha = 0.30f,
            keyEnabled = false,
            keyRadius = 0.dp,
            keyOffsetY = 0.dp,
            keySpread = 0.dp,
            keyAlpha = 0f
        )
    )

    private val l3SubtleFloatLight = GlassOpticalSpec(
        coreTopAlpha = 0.80f,
        coreBottomAlpha = 0.68f,
        meniscusSheenAlpha = 0.46f,
        meniscusHeightRatio = 0.36f,
        accentGlowAlpha = 0.08f,
        bottomBounceAlpha = 0.22f,
        rimWidthDp = 0.95.dp,
        rimPrimaryCornerAlpha = 0.98f,
        rimSecondaryCornerAlpha = 0.72f,
        rimMidAlpha = 0.38f,
        outerHairlineAlpha = 0.09f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.009f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 9.dp,
            ambientOffsetY = 3.dp,
            ambientAlpha = 0.075f,
            keyEnabled = false,
            keyRadius = 0.dp,
            keyOffsetY = 0.dp,
            keySpread = 0.dp,
            keyAlpha = 0f
        )
    )

    private val l3FloatingDark = GlassOpticalSpec(
        coreTopAlpha = 0.76f,
        coreBottomAlpha = 0.64f,
        meniscusSheenAlpha = 0.11f,
        meniscusHeightRatio = 0.38f,
        accentGlowAlpha = 0.095f,
        bottomBounceAlpha = 0.065f,
        rimWidthDp = 1.05.dp,
        rimPrimaryCornerAlpha = 0.56f,
        rimSecondaryCornerAlpha = 0.32f,
        rimMidAlpha = 0.14f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.018f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 18.dp,
            ambientOffsetY = 6.dp,
            ambientAlpha = 0.36f,
            keyEnabled = true,
            keyRadius = 5.dp,
            keyOffsetY = 2.dp,
            keySpread = (-1).dp,
            keyAlpha = 0.25f
        )
    )

    private val l3FloatingLight = GlassOpticalSpec(
        coreTopAlpha = 0.82f,
        coreBottomAlpha = 0.70f,
        meniscusSheenAlpha = 0.48f,
        meniscusHeightRatio = 0.38f,
        accentGlowAlpha = 0.075f,
        bottomBounceAlpha = 0.22f,
        rimWidthDp = 1.05.dp,
        rimPrimaryCornerAlpha = 0.98f,
        rimSecondaryCornerAlpha = 0.70f,
        rimMidAlpha = 0.38f,
        outerHairlineAlpha = 0.09f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.009f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 18.dp,
            ambientOffsetY = 6.dp,
            ambientAlpha = 0.085f,
            keyEnabled = true,
            keyRadius = 5.dp,
            keyOffsetY = 2.dp,
            keySpread = (-1).dp,
            keyAlpha = 0.07f
        )
    )

    private val l4ModalDark = GlassOpticalSpec(
        coreTopAlpha = 0.980f,
        coreBottomAlpha = 0.968f,
        meniscusSheenAlpha = 0.07f,
        meniscusHeightRatio = 0.32f,
        accentGlowAlpha = 0.045f,
        bottomBounceAlpha = 0.045f,
        rimWidthDp = 0.90.dp,
        rimPrimaryCornerAlpha = 0.38f,
        rimSecondaryCornerAlpha = 0.20f,
        rimMidAlpha = 0.10f,
        outerHairlineAlpha = 0f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.018f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 24.dp,
            ambientOffsetY = 9.dp,
            ambientAlpha = 0.40f,
            keyEnabled = true,
            keyRadius = 7.dp,
            keyOffsetY = 3.dp,
            keySpread = (-1).dp,
            keyAlpha = 0.28f
        )
    )

    private val l4ModalLight = GlassOpticalSpec(
        coreTopAlpha = 0.988f,
        coreBottomAlpha = 0.982f,
        meniscusSheenAlpha = 0.32f,
        meniscusHeightRatio = 0.32f,
        accentGlowAlpha = 0.035f,
        bottomBounceAlpha = 0.16f,
        rimWidthDp = 0.95.dp,
        rimPrimaryCornerAlpha = 0.90f,
        rimSecondaryCornerAlpha = 0.62f,
        rimMidAlpha = 0.32f,
        outerHairlineAlpha = 0.085f,
        innerRecessAlpha = 0f,
        grainAlpha = 0.008f,
        shadow = GlassShadowSpec(
            enabled = true,
            ambientRadius = 24.dp,
            ambientOffsetY = 9.dp,
            ambientAlpha = 0.10f,
            keyEnabled = true,
            keyRadius = 7.dp,
            keyOffsetY = 3.dp,
            keySpread = (-1).dp,
            keyAlpha = 0.08f
        )
    )

    fun opticalSpec(level: SurfaceLevel, isDark: Boolean): GlassOpticalSpec = when (level) {
        SurfaceLevel.L0_CANVAS -> if (isDark) l0Dark else l0Light
        SurfaceLevel.L1_RECESSED -> if (isDark) l1RecessedDark else l1RecessedLight
        SurfaceLevel.L2_CARD -> if (isDark) l2CardDark else l2CardLight
        SurfaceLevel.L2_HERO -> if (isDark) l2HeroDark else l2HeroLight
        SurfaceLevel.L2_COMPACT_CELL -> if (isDark) l2CompactCellDark else l2CompactCellLight
        SurfaceLevel.L3_SUBTLE_FLOAT -> if (isDark) l3SubtleFloatDark else l3SubtleFloatLight
        SurfaceLevel.L3_FLOATING -> if (isDark) l3FloatingDark else l3FloatingLight
        SurfaceLevel.L4_MODAL -> if (isDark) l4ModalDark else l4ModalLight
    }

    /**
     * Classic 模式下的克制外沿接触影透明度（传入 liquidGlassElevationShadow 实现双模式平滑插值）。
     */
    fun classicShadowAlpha(level: SurfaceLevel, isDark: Boolean): Float = when (level) {
        SurfaceLevel.L0_CANVAS,
        SurfaceLevel.L1_RECESSED,
        SurfaceLevel.L2_COMPACT_CELL -> 0f
        SurfaceLevel.L2_CARD -> if (isDark) 0.16f else 0.05f
        SurfaceLevel.L2_HERO -> if (isDark) 0.20f else 0.065f
        SurfaceLevel.L3_SUBTLE_FLOAT -> if (isDark) 0.14f else 0.045f
        SurfaceLevel.L3_FLOATING -> if (isDark) 0.22f else 0.06f
        SurfaceLevel.L4_MODAL -> if (isDark) 0.36f else 0.09f
    }
}
