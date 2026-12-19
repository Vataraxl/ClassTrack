package com.classtrack.app.ui.theme

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 下一代统一液态玻璃 + 经典模式原位无重建渲染修饰符（支持四角独立圆角 CornerRadii）：
 * - 基于 ModifierNodeElement + DrawModifierNode 实现节点级缓存分层，彻底根治主题动画期 RuntimeShader 重复编译；
 * - API 33+ 仅在首次需要绘制玻璃态（blend > 0.005f 且非 L2_COMPACT_CELL）时懒创建一次 RuntimeShader，
 *   此后在节点整个生命周期内永久复用，Classic 模式 0 次 Shader 编译，颜色/色板变化 0 Paint/Path 分配；
 * - API 26–32 自动优雅降级为节点内复用的 Canvas 多层光学绘制 + 单例 128×128 瓦片微颗粒；
 * - 经典描边与菲涅尔折射边连续交叉淡化，彻底消除 0.5f 跳变；L1_RECESSED 非高亮态强制 0.dp 无外框。
 */
fun Modifier.liquidGlassBlendSurface(
    palette: GlassThemePalette,
    level: SurfaceLevel,
    cornerRadii: CornerRadii,
    accentColor: Color,
    classicBackgroundColor: Color,
    classicBorderColor: Color,
    classicBorderWidth: Dp = 0.7.dp,
    tintColor: Color = Color.Unspecified,
    glassBlendProvider: () -> Float,
    highlightProvider: () -> Float = { 0f },
    accentRimOverride: Boolean = false,
    classicTopSheen: Boolean = false
): Modifier = liquidGlassBlendSurfaceInternal(
    palette = palette,
    level = level,
    cornerRadii = cornerRadii,
    shape = null,
    accentColor = accentColor,
    classicBackgroundColor = classicBackgroundColor,
    classicBorderColor = classicBorderColor,
    classicBorderWidth = classicBorderWidth,
    tintColor = tintColor,
    glassBlendProvider = glassBlendProvider,
    highlightProvider = highlightProvider,
    accentRimOverride = accentRimOverride,
    classicTopSheen = classicTopSheen
)

/**
 * 统一圆角半径重载版本（委托至四角 CornerRadii.uniform）。
 */
fun Modifier.liquidGlassBlendSurface(
    palette: GlassThemePalette,
    level: SurfaceLevel,
    cornerRadius: Dp,
    accentColor: Color,
    classicBackgroundColor: Color,
    classicBorderColor: Color,
    classicBorderWidth: Dp = 0.7.dp,
    tintColor: Color = Color.Unspecified,
    glassBlendProvider: () -> Float,
    highlightProvider: () -> Float = { 0f },
    accentRimOverride: Boolean = false,
    classicTopSheen: Boolean = false
): Modifier = liquidGlassBlendSurface(
    palette = palette,
    level = level,
    cornerRadii = CornerRadii.uniform(cornerRadius),
    accentColor = accentColor,
    classicBackgroundColor = classicBackgroundColor,
    classicBorderColor = classicBorderColor,
    classicBorderWidth = classicBorderWidth,
    tintColor = tintColor,
    glassBlendProvider = glassBlendProvider,
    highlightProvider = highlightProvider,
    accentRimOverride = accentRimOverride,
    classicTopSheen = classicTopSheen
)

/**
 * Compose Shape 重载版本（按实际尺寸解析 RoundedCornerShape / CircleShape / RectangleShape 四角像素半径）。
 */
fun Modifier.liquidGlassBlendSurface(
    palette: GlassThemePalette,
    level: SurfaceLevel,
    shape: Shape,
    accentColor: Color,
    classicBackgroundColor: Color,
    classicBorderColor: Color,
    classicBorderWidth: Dp = 0.7.dp,
    tintColor: Color = Color.Unspecified,
    glassBlendProvider: () -> Float,
    highlightProvider: () -> Float = { 0f },
    accentRimOverride: Boolean = false,
    classicTopSheen: Boolean = false
): Modifier = liquidGlassBlendSurfaceInternal(
    palette = palette,
    level = level,
    cornerRadii = null,
    shape = shape,
    accentColor = accentColor,
    classicBackgroundColor = classicBackgroundColor,
    classicBorderColor = classicBorderColor,
    classicBorderWidth = classicBorderWidth,
    tintColor = tintColor,
    glassBlendProvider = glassBlendProvider,
    highlightProvider = highlightProvider,
    accentRimOverride = accentRimOverride,
    classicTopSheen = classicTopSheen
)

private fun Modifier.liquidGlassBlendSurfaceInternal(
    palette: GlassThemePalette,
    level: SurfaceLevel,
    cornerRadii: CornerRadii?,
    shape: Shape?,
    accentColor: Color,
    classicBackgroundColor: Color,
    classicBorderColor: Color,
    classicBorderWidth: Dp,
    tintColor: Color,
    glassBlendProvider: () -> Float,
    highlightProvider: () -> Float,
    accentRimOverride: Boolean,
    classicTopSheen: Boolean
): Modifier = this.then(
    LiquidGlassSurfaceElement(
        palette = palette,
        level = level,
        cornerRadii = cornerRadii,
        shape = shape,
        accentColor = accentColor,
        classicBackgroundColor = classicBackgroundColor,
        classicBorderColor = classicBorderColor,
        classicBorderWidth = classicBorderWidth,
        tintColor = tintColor,
        glassBlendProvider = glassBlendProvider,
        highlightProvider = highlightProvider,
        accentRimOverride = accentRimOverride,
        classicTopSheen = classicTopSheen
    )
)

private class LiquidGlassSurfaceElement(
    private val palette: GlassThemePalette,
    private val level: SurfaceLevel,
    private val cornerRadii: CornerRadii?,
    private val shape: Shape?,
    private val accentColor: Color,
    private val classicBackgroundColor: Color,
    private val classicBorderColor: Color,
    private val classicBorderWidth: Dp,
    private val tintColor: Color,
    private val glassBlendProvider: () -> Float,
    private val highlightProvider: () -> Float,
    private val accentRimOverride: Boolean,
    private val classicTopSheen: Boolean
) : ModifierNodeElement<LiquidGlassSurfaceNode>() {

    override fun create(): LiquidGlassSurfaceNode = LiquidGlassSurfaceNode(
        palette = palette,
        level = level,
        cornerRadii = cornerRadii,
        shape = shape,
        accentColor = accentColor,
        classicBackgroundColor = classicBackgroundColor,
        classicBorderColor = classicBorderColor,
        classicBorderWidth = classicBorderWidth,
        tintColor = tintColor,
        glassBlendProvider = glassBlendProvider,
        highlightProvider = highlightProvider,
        accentRimOverride = accentRimOverride,
        classicTopSheen = classicTopSheen
    )

    override fun update(node: LiquidGlassSurfaceNode) {
        node.update(
            palette = palette,
            level = level,
            cornerRadii = cornerRadii,
            shape = shape,
            accentColor = accentColor,
            classicBackgroundColor = classicBackgroundColor,
            classicBorderColor = classicBorderColor,
            classicBorderWidth = classicBorderWidth,
            tintColor = tintColor,
            glassBlendProvider = glassBlendProvider,
            highlightProvider = highlightProvider,
            accentRimOverride = accentRimOverride,
            classicTopSheen = classicTopSheen
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidGlassBlendSurface"
        properties["level"] = level
        properties["cornerRadii"] = cornerRadii
        properties["shape"] = shape
        properties["classicBorderWidth"] = classicBorderWidth
        properties["accentRimOverride"] = accentRimOverride
        properties["classicTopSheen"] = classicTopSheen
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LiquidGlassSurfaceElement) return false
        if (palette != other.palette) return false
        if (level != other.level) return false
        if (cornerRadii != other.cornerRadii) return false
        if (shape != other.shape) return false
        if (accentColor != other.accentColor) return false
        if (classicBackgroundColor != other.classicBackgroundColor) return false
        if (classicBorderColor != other.classicBorderColor) return false
        if (classicBorderWidth != other.classicBorderWidth) return false
        if (tintColor != other.tintColor) return false
        if (glassBlendProvider != other.glassBlendProvider) return false
        if (highlightProvider != other.highlightProvider) return false
        if (accentRimOverride != other.accentRimOverride) return false
        if (classicTopSheen != other.classicTopSheen) return false
        return true
    }

    override fun hashCode(): Int {
        var result = palette.hashCode()
        result = 31 * result + level.hashCode()
        result = 31 * result + (cornerRadii?.hashCode() ?: 0)
        result = 31 * result + (shape?.hashCode() ?: 0)
        result = 31 * result + accentColor.hashCode()
        result = 31 * result + classicBackgroundColor.hashCode()
        result = 31 * result + classicBorderColor.hashCode()
        result = 31 * result + classicBorderWidth.hashCode()
        result = 31 * result + tintColor.hashCode()
        result = 31 * result + glassBlendProvider.hashCode()
        result = 31 * result + highlightProvider.hashCode()
        result = 31 * result + accentRimOverride.hashCode()
        result = 31 * result + classicTopSheen.hashCode()
        return result
    }
}

/**
 * 液态玻璃表面渲染节点：
 * - 独占并永久复用单个 AgslSurfaceDrawer（仅首次真正绘制玻璃层时懒创建，绝不随主题/尺寸重编）；
 * - 将几何 Path 缓存与颜色/Brush 缓存解耦，主题色渐变期间 API 33+ 零分配、API 26–32 零几何 Path 重建。
 */
private class LiquidGlassSurfaceNode(
    private var palette: GlassThemePalette,
    private var level: SurfaceLevel,
    private var cornerRadii: CornerRadii?,
    private var shape: Shape?,
    private var accentColor: Color,
    private var classicBackgroundColor: Color,
    private var classicBorderColor: Color,
    private var classicBorderWidth: Dp,
    private var tintColor: Color,
    private var glassBlendProvider: () -> Float,
    private var highlightProvider: () -> Float,
    private var accentRimOverride: Boolean,
    private var classicTopSheen: Boolean
) : Modifier.Node(), DrawModifierNode {

    // API 33+ 节点级永久复用 AGSL 着色器（仅首次进入玻璃态绘制时懒初始化一次）
    private var agslDrawer: AgslSurfaceDrawer? = null
    private var agslAttempted: Boolean = false

    // 尺寸与密度跟踪
    private var cachedSize: Size = Size.Unspecified
    private var cachedDensity: Float = Float.NaN

    // 脏标志：几何与画刷分层失效，避免变色触发几何重建
    private var geometryDirty: Boolean = true
    private var classicBrushesDirty: Boolean = true
    private var fallbackGeomDirty: Boolean = true
    private var fallbackBrushesDirty: Boolean = true

    // 通用几何缓存
    private var radiiPx: FloatArray = floatArrayOf(0f, 0f, 0f, 0f)
    private var classicBorderPx: Float = 0f
    private var classicBorderPath: Path? = null
    private var classicBorderStroke: Stroke? = null
    private var highlightBorderPx: Float = 0f
    private var highlightBorderPath: Path? = null
    private var highlightBorderStroke: Stroke? = null
    private var rimWidthTargetPx: Float = 0f
    private var recess6DpPx: Float = 0f
    private var recess8DpPx: Float = 0f

    // Classic 通道按需缓存画刷（仅在 classicAlpha > 0.005f 时懒刷新）
    private var classicDarkBorderBrush: Brush? = null
    private var classicTopSheenBrush: Brush? = null
    private var classicHeroGlowBrush: Brush? = null
    private var classicRecessBrush: Brush? = null

    // API 26–32 降级通道几何缓存（仅在 agslDrawer == null && blend > 0.005f 时懒构建）
    private var fallbackMeniscusPath: Path? = null
    private var fallbackRimPath: Path? = null
    private var fallbackRimStroke: Stroke? = null
    private var fallbackOuterHairlinePath: Path? = null
    private var fallbackOuterHairlineStroke: Stroke? = null

    // API 26–32 降级通道画刷缓存（颜色变化时仅刷新画刷，不重建几何 Path）
    private var fallbackGlassBodyBrush: Brush? = null
    private var fallbackRecessedElevatedBrush: Brush? = null
    private var fallbackAccentGlowBrush: Brush? = null
    private var fallbackMeniscusBrush: Brush? = null
    private var fallbackBottomBounceBrush: Brush? = null
    private var fallbackTopRecessBrush: Brush? = null
    private var fallbackFresnelRimBrush: Brush? = null
    private var fallbackHighlightRimBrush: Brush? = null

    fun update(
        palette: GlassThemePalette,
        level: SurfaceLevel,
        cornerRadii: CornerRadii?,
        shape: Shape?,
        accentColor: Color,
        classicBackgroundColor: Color,
        classicBorderColor: Color,
        classicBorderWidth: Dp,
        tintColor: Color,
        glassBlendProvider: () -> Float,
        highlightProvider: () -> Float,
        accentRimOverride: Boolean,
        classicTopSheen: Boolean
    ) {
        val geomChanged = this.level != level ||
            this.cornerRadii != cornerRadii ||
            this.shape != shape ||
            this.classicBorderWidth != classicBorderWidth ||
            this.palette.isDark != palette.isDark

        val classicVisualChanged = geomChanged ||
            this.accentColor != accentColor ||
            this.classicBorderColor != classicBorderColor ||
            this.classicTopSheen != classicTopSheen

        val fallbackVisualChanged = geomChanged ||
            this.palette != palette ||
            this.accentColor != accentColor ||
            this.tintColor != tintColor ||
            this.accentRimOverride != accentRimOverride

        val anyChanged = classicVisualChanged ||
            fallbackVisualChanged ||
            this.classicBackgroundColor != classicBackgroundColor ||
            this.glassBlendProvider != glassBlendProvider ||
            this.highlightProvider != highlightProvider

        this.palette = palette
        this.level = level
        this.cornerRadii = cornerRadii
        this.shape = shape
        this.accentColor = accentColor
        this.classicBackgroundColor = classicBackgroundColor
        this.classicBorderColor = classicBorderColor
        this.classicBorderWidth = classicBorderWidth
        this.tintColor = tintColor
        this.glassBlendProvider = glassBlendProvider
        this.highlightProvider = highlightProvider
        this.accentRimOverride = accentRimOverride
        this.classicTopSheen = classicTopSheen

        if (geomChanged) {
            geometryDirty = true
            fallbackGeomDirty = true
        }
        if (classicVisualChanged) {
            classicBrushesDirty = true
        }
        if (fallbackVisualChanged) {
            fallbackBrushesDirty = true
        }
        if (anyChanged) {
            invalidateDraw()
        }
    }

    private fun getOrCreateAgslDrawer(): AgslSurfaceDrawer? {
        if (level == SurfaceLevel.L2_COMPACT_CELL) return null
        if (!agslAttempted) {
            agslAttempted = true
            agslDrawer = LiquidGlassRuntimeSupport.createSurfaceDrawer()
        }
        return agslDrawer
    }

    private fun ContentDrawScope.ensureGeometry(spec: GlassOpticalSpec) {
        val sizeOrDensityChanged = size != cachedSize || density != cachedDensity
        if (!geometryDirty && !sizeOrDensityChanged) return

        cachedSize = size
        cachedDensity = density
        val w = size.width
        val h = size.height
        val isRecessed = level == SurfaceLevel.L1_RECESSED

        radiiPx = resolveNodeCornerRadiiPx(cornerRadii, shape)
        classicBorderPx = classicBorderWidth.toPx()
        if (classicBorderPx > 0.05f) {
            classicBorderPath = updateInsetRoundRectPath(
                target = classicBorderPath,
                width = w,
                height = h,
                radiiPx = radiiPx,
                insetPx = classicBorderPx * 0.5f
            )
            classicBorderStroke = Stroke(width = classicBorderPx)
        } else {
            classicBorderPath = null
            classicBorderStroke = null
        }

        highlightBorderPx = 1.0.dp.toPx()
        if (isRecessed) {
            highlightBorderPath = updateInsetRoundRectPath(
                target = highlightBorderPath,
                width = w,
                height = h,
                radiiPx = radiiPx,
                insetPx = highlightBorderPx * 0.5f
            )
            highlightBorderStroke = Stroke(width = highlightBorderPx)
        } else {
            highlightBorderPath = null
            highlightBorderStroke = null
        }

        rimWidthTargetPx = if (spec.rimWidthDp > 0.dp) spec.rimWidthDp.toPx() else highlightBorderPx
        recess6DpPx = 6.dp.toPx()
        recess8DpPx = 8.dp.toPx()

        geometryDirty = false
        if (sizeOrDensityChanged) {
            classicBrushesDirty = true
            fallbackGeomDirty = true
            fallbackBrushesDirty = true
        }
    }

    private fun ensureClassicBrushes(w: Float, h: Float) {
        if (!classicBrushesDirty) return
        val isRecessed = level == SurfaceLevel.L1_RECESSED
        val isHero = level == SurfaceLevel.L2_HERO

        classicDarkBorderBrush = if (
            classicBorderPath != null &&
            classicBorderColor.alpha > 0.001f &&
            palette.isDark &&
            (level == SurfaceLevel.L2_CARD || level == SurfaceLevel.L2_HERO || level == SurfaceLevel.L4_MODAL)
        ) {
            Brush.verticalGradient(
                colors = listOf(
                    if (isHero) accentColor.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.08f),
                    classicBorderColor
                ),
                startY = 0f,
                endY = h.coerceAtLeast(1f)
            )
        } else {
            null
        }

        classicTopSheenBrush = if (classicTopSheen && palette.isDark) {
            Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.028f), Color.Transparent),
                startY = 0f,
                endY = (h * 0.28f).coerceAtLeast(1f)
            )
        } else {
            null
        }

        classicHeroGlowBrush = if (isHero) {
            Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = if (palette.isDark) 0.055f else 0.04f),
                    Color.Transparent
                ),
                center = Offset(w * 0.86f, h * 0.16f),
                radius = (w * 0.78f).coerceAtLeast(24f)
            )
        } else {
            null
        }

        classicRecessBrush = if (isRecessed) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = if (palette.isDark) 0.15f else 0.045f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = recess6DpPx.coerceAtLeast(1f)
            )
        } else {
            null
        }

        classicBrushesDirty = false
    }

    private fun ContentDrawScope.ensureFallbackGeometry(w: Float, h: Float, spec: GlassOpticalSpec) {
        if (!fallbackGeomDirty) return
        val isRecessed = level == SurfaceLevel.L1_RECESSED

        fallbackMeniscusPath = if (spec.meniscusSheenAlpha > 0.001f) {
            val arcHeight = (h * spec.meniscusHeightRatio.coerceAtLeast(0.14f)).coerceAtLeast(2f)
            (fallbackMeniscusPath?.apply { reset() } ?: Path()).apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, arcHeight * 0.62f)
                quadraticTo(w * 0.5f, arcHeight * 1.15f, 0f, arcHeight * 0.62f)
                close()
            }
        } else {
            null
        }

        if (spec.rimPrimaryCornerAlpha > 0.001f || isRecessed) {
            fallbackRimPath = updateInsetRoundRectPath(
                target = fallbackRimPath,
                width = w,
                height = h,
                radiiPx = radiiPx,
                insetPx = rimWidthTargetPx * 0.5f
            )
            fallbackRimStroke = Stroke(width = rimWidthTargetPx)
        } else {
            fallbackRimPath = null
            fallbackRimStroke = null
        }

        if (spec.outerHairlineAlpha > 0.001f) {
            fallbackOuterHairlinePath = updateInsetRoundRectPath(
                target = fallbackOuterHairlinePath,
                width = w,
                height = h,
                radiiPx = radiiPx,
                insetPx = 0.45.dp.toPx()
            )
            fallbackOuterHairlineStroke = Stroke(width = 0.9.dp.toPx())
        } else {
            fallbackOuterHairlinePath = null
            fallbackOuterHairlineStroke = null
        }

        fallbackGeomDirty = false
    }

    private fun ensureFallbackBrushes(w: Float, h: Float, spec: GlassOpticalSpec, accentRimMix: Float) {
        if (!fallbackBrushesDirty) return
        val isRecessed = level == SurfaceLevel.L1_RECESSED

        val fallbackBaseTop = if (isRecessed) palette.recessedCore else palette.glassCoreTop
        val fallbackBaseBottom = if (isRecessed) palette.recessedCore else palette.glassCoreBottom
        val bottomTint = if (tintColor != Color.Unspecified) {
            lerp(fallbackBaseBottom, tintColor, if (palette.isDark) 0.22f else 0.14f)
        } else {
            fallbackBaseBottom
        }
        fallbackGlassBodyBrush = Brush.linearGradient(
            colors = listOf(
                fallbackBaseTop.copy(alpha = spec.coreTopAlpha),
                bottomTint.copy(alpha = spec.coreBottomAlpha)
            ),
            start = Offset.Zero,
            end = Offset(w, h)
        )

        fallbackRecessedElevatedBrush = if (isRecessed) {
            val topCol = lerp(palette.recessedCore, palette.glassCoreTop, 0.75f)
            val botCol = lerp(palette.recessedCore, palette.glassCoreBottom, 0.75f)
            Brush.linearGradient(
                colors = listOf(
                    topCol.copy(alpha = (spec.coreTopAlpha + 0.18f).coerceAtMost(0.90f)),
                    botCol.copy(alpha = (spec.coreBottomAlpha + 0.14f).coerceAtMost(0.84f))
                ),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        } else {
            null
        }

        fallbackAccentGlowBrush = Brush.radialGradient(
            colors = listOf(
                accentColor.copy(alpha = (spec.accentGlowAlpha + if (isRecessed) 0.04f else 0f).coerceAtMost(0.16f)),
                Color.Transparent
            ),
            center = Offset(w * 0.88f, h * 0.14f),
            radius = (w * 0.72f).coerceAtLeast(28f)
        )

        fallbackMeniscusBrush = if (fallbackMeniscusPath != null) {
            val arcHeight = (h * spec.meniscusHeightRatio.coerceAtLeast(0.14f)).coerceAtLeast(2f)
            Brush.verticalGradient(
                colors = listOf(
                    palette.specularHighlightTint.copy(alpha = spec.meniscusSheenAlpha),
                    palette.specularHighlightTint.copy(alpha = spec.meniscusSheenAlpha * 0.25f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = arcHeight.coerceAtLeast(1f)
            )
        } else {
            null
        }

        fallbackBottomBounceBrush = if (spec.bottomBounceAlpha > 0.001f) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    palette.secondaryCausticTint.copy(alpha = spec.bottomBounceAlpha * 0.45f)
                ),
                startY = h * 0.74f,
                endY = h.coerceAtLeast(1f)
            )
        } else {
            null
        }

        fallbackTopRecessBrush = if (spec.innerRecessAlpha > 0.001f) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = spec.innerRecessAlpha),
                    Color.Transparent
                ),
                startY = 0f,
                endY = recess8DpPx.coerceAtLeast(1f)
            )
        } else {
            null
        }

        fallbackFresnelRimBrush = if (spec.rimPrimaryCornerAlpha > 0.001f) {
            val primaryEdgeColor = if (accentRimMix > 0.01f) {
                lerp(palette.specularHighlightTint, accentColor, accentRimMix)
            } else {
                palette.specularHighlightTint
            }
            val secondaryEdgeColor = if (accentRimMix > 0.01f) {
                lerp(palette.secondaryCausticTint, accentColor, accentRimMix * 0.85f)
            } else {
                palette.secondaryCausticTint
            }
            Brush.linearGradient(
                0.0f to primaryEdgeColor.copy(alpha = spec.rimPrimaryCornerAlpha),
                0.42f to primaryEdgeColor.copy(alpha = spec.rimMidAlpha),
                0.68f to secondaryEdgeColor.copy(alpha = spec.rimMidAlpha * 0.85f),
                1.0f to secondaryEdgeColor.copy(alpha = spec.rimSecondaryCornerAlpha),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        } else {
            null
        }

        fallbackHighlightRimBrush = if (isRecessed) {
            Brush.linearGradient(
                0.0f to accentColor.copy(alpha = if (palette.isDark) 0.40f else 0.44f),
                0.5f to palette.specularHighlightTint.copy(alpha = if (palette.isDark) 0.18f else 0.36f),
                1.0f to accentColor.copy(alpha = if (palette.isDark) 0.26f else 0.30f),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        } else {
            null
        }

        fallbackBrushesDirty = false
    }

    override fun ContentDrawScope.draw() {
        val w = size.width
        val h = size.height
        if (w > 0f && h > 0f) {
            val spec = LiquidGlassDefaults.opticalSpec(level, palette.isDark)
            val isRecessed = level == SurfaceLevel.L1_RECESSED
            val isHero = level == SurfaceLevel.L2_HERO
            val accentRimMix = if (accentRimOverride || isHero) 0.48f else 0f

            ensureGeometry(spec)

            val blend = glassBlendProvider().coerceIn(0f, 1f)
            val highlight = highlightProvider().coerceIn(0f, 1f)
            val classicAlpha = (1f - blend).coerceIn(0f, 1f)

            // 1. Classic 渲染通道（按 1 - glassBlend 连续平滑淡出）
            if (classicAlpha > 0.005f) {
                ensureClassicBrushes(w, h)

                if (classicBackgroundColor.alpha > 0.001f) {
                    drawRect(color = classicBackgroundColor.copy(alpha = classicBackgroundColor.alpha * classicAlpha))
                }
                if (isRecessed && highlight > 0.005f) {
                    val hlTintAlpha = (if (palette.isDark) 0.11f else 0.08f) * highlight * classicAlpha
                    drawRect(color = accentColor.copy(alpha = hlTintAlpha))
                }
                val topSheenBrush = classicTopSheenBrush
                if (topSheenBrush != null) {
                    drawRect(
                        brush = topSheenBrush,
                        size = Size(w, h * 0.28f),
                        alpha = classicAlpha
                    )
                }
                val heroGlowBrush = classicHeroGlowBrush
                if (heroGlowBrush != null) {
                    drawRect(brush = heroGlowBrush, alpha = classicAlpha)
                }
                val recessBrush = classicRecessBrush
                if (recessBrush != null && highlight < 0.98f) {
                    drawRect(
                        brush = recessBrush,
                        size = Size(w, recess6DpPx),
                        alpha = classicAlpha * (1f - highlight * 0.75f)
                    )
                }

                val borderPath = classicBorderPath
                val borderStroke = classicBorderStroke
                val hlBorderPath = highlightBorderPath
                val hlBorderStroke = highlightBorderStroke
                if (classicBorderColor.alpha > 0.001f && borderPath != null && borderStroke != null) {
                    val darkBorderBrush = classicDarkBorderBrush
                    if (darkBorderBrush != null) {
                        drawPath(
                            path = borderPath,
                            brush = darkBorderBrush,
                            alpha = classicAlpha,
                            style = borderStroke
                        )
                    } else {
                        drawPath(
                            path = borderPath,
                            color = classicBorderColor.copy(alpha = classicBorderColor.alpha * classicAlpha),
                            style = borderStroke
                        )
                    }
                } else if (hlBorderPath != null && hlBorderStroke != null && highlight > 0.005f) {
                    drawPath(
                        path = hlBorderPath,
                        color = accentColor.copy(alpha = 0.46f * highlight * classicAlpha),
                        style = hlBorderStroke
                    )
                }
            }

            // 2. Liquid Glass 渲染通道（按 glassBlend 连续平滑淡入，Classic 模式绝不触发 AGSL 编译）
            if (blend > 0.005f) {
                val drawer = getOrCreateAgslDrawer()
                if (drawer != null) {
                    val effectiveCoreTop = if (isRecessed) {
                        if (highlight > 0.005f) {
                            lerp(palette.recessedCore, palette.glassCoreTop, highlight * 0.75f)
                        } else {
                            palette.recessedCore
                        }
                    } else {
                        palette.glassCoreTop
                    }
                    val effectiveCoreBottom = if (isRecessed) {
                        if (highlight > 0.005f) {
                            lerp(palette.recessedCore, palette.glassCoreBottom, highlight * 0.75f)
                        } else {
                            palette.recessedCore
                        }
                    } else {
                        palette.glassCoreBottom
                    }
                    drawIntoCanvas { canvas ->
                        drawer.draw(
                            nativeCanvas = canvas.nativeCanvas,
                            width = w,
                            height = h,
                            radiiPx = radiiPx,
                            rimWidthPx = rimWidthTargetPx,
                            glassBlend = blend,
                            highlight = highlight,
                            accentRimMix = accentRimMix,
                            isDark = palette.isDark,
                            spec = spec,
                            coreTop = effectiveCoreTop,
                            coreBottom = effectiveCoreBottom,
                            tintColor = tintColor,
                            accentColor = accentColor,
                            specularTint = palette.specularHighlightTint,
                            causticTint = palette.secondaryCausticTint,
                            outerHairline = palette.outerHairlineColor
                        )
                    }
                } else {
                    // API 26–32（或 L2_COMPACT_CELL）缓存 Canvas 多层光学降级通道
                    ensureFallbackGeometry(w, h, spec)
                    ensureFallbackBrushes(w, h, spec, accentRimMix)

                    fallbackGlassBodyBrush?.let { drawRect(brush = it, alpha = blend) }
                    if (highlight > 0.005f) {
                        fallbackRecessedElevatedBrush?.let { drawRect(brush = it, alpha = blend * highlight) }
                    }
                    fallbackAccentGlowBrush?.let { brush ->
                        val glowAlpha = if (isRecessed) blend * highlight else blend
                        if (glowAlpha > 0.005f) {
                            drawRect(brush = brush, alpha = glowAlpha)
                        }
                    }
                    val meniscusPath = fallbackMeniscusPath
                    val meniscusBrush = fallbackMeniscusBrush
                    if (meniscusPath != null && meniscusBrush != null) {
                        drawPath(path = meniscusPath, brush = meniscusBrush, alpha = blend)
                    }
                    fallbackBottomBounceBrush?.let { drawRect(brush = it, alpha = blend) }
                    val topRecessBrush = fallbackTopRecessBrush
                    if (topRecessBrush != null && highlight < 0.98f) {
                        drawRect(
                            brush = topRecessBrush,
                            size = Size(w, recess8DpPx),
                            alpha = blend * (1f - highlight * 0.75f)
                        )
                    }
                    if (spec.grainAlpha > 0.001f) {
                        LiquidGrainCache.grainBrush?.let { grainBrush ->
                            drawRect(
                                brush = grainBrush,
                                alpha = (blend * spec.grainAlpha * 1.6f).coerceIn(0f, 0.12f)
                            )
                        }
                    }
                    val rimPath = fallbackRimPath
                    val rimStroke = fallbackRimStroke
                    if (rimPath != null && rimStroke != null) {
                        val fresnelBrush = fallbackFresnelRimBrush
                        val hlRimBrush = fallbackHighlightRimBrush
                        if (fresnelBrush != null) {
                            drawPath(
                                path = rimPath,
                                brush = fresnelBrush,
                                alpha = blend,
                                style = rimStroke
                            )
                        } else if (hlRimBrush != null && highlight > 0.005f) {
                            drawPath(
                                path = rimPath,
                                brush = hlRimBrush,
                                alpha = blend * highlight,
                                style = rimStroke
                            )
                        }
                    }
                    val hairlinePath = fallbackOuterHairlinePath
                    val hairlineStroke = fallbackOuterHairlineStroke
                    if (hairlinePath != null && hairlineStroke != null) {
                        drawPath(
                            path = hairlinePath,
                            color = palette.outerHairlineColor.copy(alpha = spec.outerHairlineAlpha * blend),
                            style = hairlineStroke
                        )
                    }
                }
            }
        }
        drawContent()
    }
}

/**
 * 外沿挖空式双层投影修饰符（严格遵守铁律 R1 / R3 / R4，彻底替代 Modifier.dropShadow 与 Modifier.shadow）：
 * - 必须挂载在 .clip(shape) 之前；
 * - 基于 ModifierNodeElement + DrawModifierNode 实现节点级永久复用，彻底消除主题动画期 Shader/Paint/Path 重复创建；
 * - API 33–36：首次真正需要绘制阴影时懒创建单 Pass 解析式 LIQUID_GLASS_SHADOW_AGSL 并永久复用，卡片内部 dInner <= -0.5 早退全透明；
 * - API 26–32：节点内复用内挖 Path + 硬件 BlurMaskFilter Paint，颜色变化仅更新 paint.color/alpha，0 Path/BlurMaskFilter 重建；
 * - L0_CANVAS / L1_RECESSED / L2_COMPACT_CELL 且 classicShadowAlpha <= 0 时零开销原样返回。
 */
fun Modifier.liquidGlassElevationShadow(
    cornerRadii: CornerRadii,
    palette: GlassThemePalette,
    level: SurfaceLevel,
    glassBlendProvider: () -> Float,
    classicShadowAlpha: Float = 0f,
    shadowTintColor: Color = Color.Unspecified
): Modifier = liquidGlassElevationShadowInternal(
    cornerRadii = cornerRadii,
    shape = null,
    palette = palette,
    level = level,
    glassBlendProvider = glassBlendProvider,
    classicShadowAlpha = classicShadowAlpha,
    shadowTintColor = shadowTintColor
)

fun Modifier.liquidGlassElevationShadow(
    cornerRadius: Dp,
    palette: GlassThemePalette,
    level: SurfaceLevel,
    glassBlendProvider: () -> Float,
    classicShadowAlpha: Float = 0f,
    shadowTintColor: Color = Color.Unspecified
): Modifier = liquidGlassElevationShadow(
    cornerRadii = CornerRadii.uniform(cornerRadius),
    palette = palette,
    level = level,
    glassBlendProvider = glassBlendProvider,
    classicShadowAlpha = classicShadowAlpha,
    shadowTintColor = shadowTintColor
)

fun Modifier.liquidGlassElevationShadow(
    shape: Shape,
    palette: GlassThemePalette,
    level: SurfaceLevel,
    glassBlendProvider: () -> Float,
    classicShadowAlpha: Float = 0f,
    shadowTintColor: Color = Color.Unspecified
): Modifier = liquidGlassElevationShadowInternal(
    cornerRadii = null,
    shape = shape,
    palette = palette,
    level = level,
    glassBlendProvider = glassBlendProvider,
    classicShadowAlpha = classicShadowAlpha,
    shadowTintColor = shadowTintColor
)

private fun Modifier.liquidGlassElevationShadowInternal(
    cornerRadii: CornerRadii?,
    shape: Shape?,
    palette: GlassThemePalette,
    level: SurfaceLevel,
    glassBlendProvider: () -> Float,
    classicShadowAlpha: Float,
    shadowTintColor: Color
): Modifier {
    val shadowSpec = LiquidGlassDefaults.opticalSpec(level, palette.isDark).shadow
    if (!shadowSpec.enabled && classicShadowAlpha <= 0.001f) {
        return this
    }
    return this.then(
        LiquidGlassShadowElement(
            cornerRadii = cornerRadii,
            shape = shape,
            palette = palette,
            level = level,
            glassBlendProvider = glassBlendProvider,
            classicShadowAlpha = classicShadowAlpha,
            shadowTintColor = shadowTintColor
        )
    )
}

private class LiquidGlassShadowElement(
    private val cornerRadii: CornerRadii?,
    private val shape: Shape?,
    private val palette: GlassThemePalette,
    private val level: SurfaceLevel,
    private val glassBlendProvider: () -> Float,
    private val classicShadowAlpha: Float,
    private val shadowTintColor: Color
) : ModifierNodeElement<LiquidGlassShadowNode>() {

    override fun create(): LiquidGlassShadowNode = LiquidGlassShadowNode(
        cornerRadii = cornerRadii,
        shape = shape,
        palette = palette,
        level = level,
        glassBlendProvider = glassBlendProvider,
        classicShadowAlpha = classicShadowAlpha,
        shadowTintColor = shadowTintColor
    )

    override fun update(node: LiquidGlassShadowNode) {
        node.update(
            cornerRadii = cornerRadii,
            shape = shape,
            palette = palette,
            level = level,
            glassBlendProvider = glassBlendProvider,
            classicShadowAlpha = classicShadowAlpha,
            shadowTintColor = shadowTintColor
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidGlassElevationShadow"
        properties["level"] = level
        properties["cornerRadii"] = cornerRadii
        properties["shape"] = shape
        properties["classicShadowAlpha"] = classicShadowAlpha
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LiquidGlassShadowElement) return false
        if (cornerRadii != other.cornerRadii) return false
        if (shape != other.shape) return false
        if (palette != other.palette) return false
        if (level != other.level) return false
        if (glassBlendProvider != other.glassBlendProvider) return false
        if (classicShadowAlpha != other.classicShadowAlpha) return false
        if (shadowTintColor != other.shadowTintColor) return false
        return true
    }

    override fun hashCode(): Int {
        var result = cornerRadii?.hashCode() ?: 0
        result = 31 * result + (shape?.hashCode() ?: 0)
        result = 31 * result + palette.hashCode()
        result = 31 * result + level.hashCode()
        result = 31 * result + glassBlendProvider.hashCode()
        result = 31 * result + classicShadowAlpha.hashCode()
        result = 31 * result + shadowTintColor.hashCode()
        return result
    }
}

/**
 * 液态玻璃外沿挖空投影渲染节点：
 * - 仅在首次真正需要绘制阴影（effectiveAmbAlpha > 0.002f || effectiveKeyAlpha > 0.002f）时懒创建 AgslShadowDrawer 并永久复用；
 * - API 26–32 降级通道在节点内永久复用 innerPath / keyPath / ambPaint / keyPaint，
 *   半径未变时不重建 BlurMaskFilter，颜色变化时仅更新 paint.color 与 paint.alpha。
 */
private class LiquidGlassShadowNode(
    private var cornerRadii: CornerRadii?,
    private var shape: Shape?,
    private var palette: GlassThemePalette,
    private var level: SurfaceLevel,
    private var glassBlendProvider: () -> Float,
    private var classicShadowAlpha: Float,
    private var shadowTintColor: Color
) : Modifier.Node(), DrawModifierNode {

    // API 33+ 节点级永久复用 AGSL 阴影着色器
    private var agslShadowDrawer: AgslShadowDrawer? = null
    private var agslAttempted: Boolean = false

    // 尺寸与密度跟踪
    private var cachedSize: Size = Size.Unspecified
    private var cachedDensity: Float = Float.NaN

    // 脏标志
    private var geometryDirty: Boolean = true
    private var shadowColorsDirty: Boolean = true
    private var fallbackGeomDirty: Boolean = true
    private var fallbackColorsDirty: Boolean = true

    // 几何与阴影参数缓存
    private var radiiPx: FloatArray = floatArrayOf(0f, 0f, 0f, 0f)
    private var isUniformCorner: Boolean = true
    private var ambRadiusMaxPx: Float = 0f
    private var ambOffsetMaxPx: Float = 0f
    private var keyRadiusMaxPx: Float = 0f
    private var keyOffsetMaxPx: Float = 0f
    private var keySpreadPx: Float = 0f
    private var maxPadPx: Float = 0f

    // 颜色缓存
    private var ambientColor: Color = Color.Transparent
    private var keyColor: Color = Color.Transparent
    private var ambientArgb: Int = 0
    private var keyArgb: Int = 0

    // API 26–32 降级复用资源（按需懒创建并在节点生命周期内原地复用）
    private var innerPath: android.graphics.Path? = null
    private var ambPaint: Paint? = null
    private var cachedAmbBlurPx: Float = Float.NaN
    private val ambRectF: RectF = RectF()
    private var keyPaint: Paint? = null
    private var cachedKeyBlurPx: Float = Float.NaN
    private val keyRectF: RectF = RectF()
    private val keyRadiiPx: FloatArray = FloatArray(4)
    private var keyPath: android.graphics.Path? = null
    private val tempNativeRadii8: FloatArray = FloatArray(8)

    fun update(
        cornerRadii: CornerRadii?,
        shape: Shape?,
        palette: GlassThemePalette,
        level: SurfaceLevel,
        glassBlendProvider: () -> Float,
        classicShadowAlpha: Float,
        shadowTintColor: Color
    ) {
        val geomChanged = this.cornerRadii != cornerRadii ||
            this.shape != shape ||
            this.level != level ||
            this.palette.isDark != palette.isDark

        val colorChanged = this.palette.isDark != palette.isDark ||
            this.palette.shadowAmbientColor != palette.shadowAmbientColor ||
            this.palette.shadowKeyColor != palette.shadowKeyColor ||
            this.shadowTintColor != shadowTintColor

        val anyChanged = geomChanged ||
            colorChanged ||
            this.glassBlendProvider != glassBlendProvider ||
            this.classicShadowAlpha != classicShadowAlpha

        this.cornerRadii = cornerRadii
        this.shape = shape
        this.palette = palette
        this.level = level
        this.glassBlendProvider = glassBlendProvider
        this.classicShadowAlpha = classicShadowAlpha
        this.shadowTintColor = shadowTintColor

        if (geomChanged) {
            geometryDirty = true
            fallbackGeomDirty = true
        }
        if (colorChanged) {
            shadowColorsDirty = true
        }
        if (anyChanged) {
            invalidateDraw()
        }
    }

    private fun getOrCreateAgslShadowDrawer(): AgslShadowDrawer? {
        if (!agslAttempted) {
            agslAttempted = true
            agslShadowDrawer = LiquidGlassRuntimeSupport.createShadowDrawer()
        }
        return agslShadowDrawer
    }

    private fun ContentDrawScope.ensureGeometry(shadowSpec: GlassShadowSpec) {
        val sizeOrDensityChanged = size != cachedSize || density != cachedDensity
        if (!geometryDirty && !sizeOrDensityChanged) return

        cachedSize = size
        cachedDensity = density
        radiiPx = resolveNodeCornerRadiiPx(cornerRadii, shape)
        isUniformCorner =
            abs(radiiPx[0] - radiiPx[1]) < 0.25f &&
                abs(radiiPx[1] - radiiPx[2]) < 0.25f &&
                abs(radiiPx[2] - radiiPx[3]) < 0.25f

        ambRadiusMaxPx = shadowSpec.ambientRadius.toPx().coerceAtLeast(4.dp.toPx())
        ambOffsetMaxPx = shadowSpec.ambientOffsetY.toPx()
        keyRadiusMaxPx = if (shadowSpec.keyEnabled) shadowSpec.keyRadius.toPx() else 0f
        keyOffsetMaxPx = if (shadowSpec.keyEnabled) shadowSpec.keyOffsetY.toPx() else 0f
        keySpreadPx = if (shadowSpec.keyEnabled) shadowSpec.keySpread.toPx() else 0f
        maxPadPx = ambRadiusMaxPx * 1.55f + abs(ambOffsetMaxPx) + 6f

        geometryDirty = false
        fallbackGeomDirty = true
    }

    private fun ensureColors() {
        if (!shadowColorsDirty) return
        ambientColor = if (shadowTintColor != Color.Unspecified) {
            lerp(palette.shadowAmbientColor, shadowTintColor, if (palette.isDark) 0.18f else 0.15f)
        } else {
            palette.shadowAmbientColor
        }
        keyColor = palette.shadowKeyColor
        ambientArgb = ambientColor.toArgb()
        keyArgb = keyColor.toArgb()
        shadowColorsDirty = false
        fallbackColorsDirty = true
    }

    private fun ContentDrawScope.ensureFallbackResources(shadowSpec: GlassShadowSpec) {
        val w = size.width
        val h = size.height

        if (fallbackGeomDirty || innerPath == null || ambPaint == null) {
            ambRectF.set(0f, 0f, w, h)
            val resolvedInnerPath = (innerPath ?: android.graphics.Path().also { innerPath = it })
            fillNativeRoundRectPath(resolvedInnerPath, ambRectF, radiiPx, tempNativeRadii8)

            val maxBlurCapPx = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.O_MR1) {
                16.dp.toPx()
            } else {
                Float.MAX_VALUE
            }
            val ambBlurPx = (ambRadiusMaxPx * 0.65f).coerceIn(1f, maxBlurCapPx)
            val resolvedAmbPaint = ambPaint ?: Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = ambientArgb
            }.also {
                ambPaint = it
                fallbackColorsDirty = true
            }
            if (ambBlurPx != cachedAmbBlurPx) {
                resolvedAmbPaint.maskFilter = BlurMaskFilter(ambBlurPx, BlurMaskFilter.Blur.NORMAL)
                cachedAmbBlurPx = ambBlurPx
            }

            if (shadowSpec.keyEnabled && keyRadiusMaxPx > 0.5f) {
                val keyBlurPx = (keyRadiusMaxPx * 0.65f).coerceIn(1f, maxBlurCapPx)
                val resolvedKeyPaint = keyPaint ?: Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = keyArgb
                }.also {
                    keyPaint = it
                    fallbackColorsDirty = true
                }
                if (keyBlurPx != cachedKeyBlurPx) {
                    resolvedKeyPaint.maskFilter = BlurMaskFilter(keyBlurPx, BlurMaskFilter.Blur.NORMAL)
                    cachedKeyBlurPx = keyBlurPx
                }

                val keyInset = -keySpreadPx
                keyRadiiPx[0] = (radiiPx[0] + keySpreadPx).coerceAtLeast(0f)
                keyRadiiPx[1] = (radiiPx[1] + keySpreadPx).coerceAtLeast(0f)
                keyRadiiPx[2] = (radiiPx[2] + keySpreadPx).coerceAtLeast(0f)
                keyRadiiPx[3] = (radiiPx[3] + keySpreadPx).coerceAtLeast(0f)
                keyRectF.set(
                    keyInset.coerceAtMost(w * 0.45f),
                    keyInset.coerceAtMost(h * 0.45f),
                    (w - keyInset).coerceAtLeast(w * 0.55f),
                    (h - keyInset).coerceAtLeast(h * 0.55f)
                )
                if (!isUniformCorner) {
                    val resolvedKeyPath = keyPath ?: android.graphics.Path().also { keyPath = it }
                    fillNativeRoundRectPath(resolvedKeyPath, keyRectF, keyRadiiPx, tempNativeRadii8)
                }
            }

            fallbackGeomDirty = false
        }

        if (fallbackColorsDirty) {
            ambPaint?.color = ambientArgb
            keyPaint?.color = keyArgb
            fallbackColorsDirty = false
        }
    }

    override fun ContentDrawScope.draw() {
        val w = size.width
        val h = size.height
        if (w > 0f && h > 0f) {
            val shadowSpec = LiquidGlassDefaults.opticalSpec(level, palette.isDark).shadow
            val blend = glassBlendProvider().coerceIn(0f, 1f)
            val targetAmbAlpha = if (shadowSpec.enabled) shadowSpec.ambientAlpha else 0f
            val keyClassicRatio = if (shadowSpec.keyEnabled && shadowSpec.ambientAlpha > 0.001f) {
                (shadowSpec.keyAlpha / shadowSpec.ambientAlpha) * 0.75f
            } else {
                0f
            }
            val effectiveAmbAlpha = lerpFloat(classicShadowAlpha, targetAmbAlpha, blend)
            val effectiveKeyAlpha = if (shadowSpec.keyEnabled) {
                lerpFloat(classicShadowAlpha * keyClassicRatio, shadowSpec.keyAlpha, blend)
            } else {
                0f
            }

            if (effectiveAmbAlpha > 0.002f || effectiveKeyAlpha > 0.002f) {
                ensureGeometry(shadowSpec)
                ensureColors()

                val effectiveAmbRadius = lerpFloat(ambRadiusMaxPx * 0.72f, ambRadiusMaxPx, blend)
                val effectiveAmbOffsetY = lerpFloat(ambOffsetMaxPx * 0.75f, ambOffsetMaxPx, blend)
                val effectiveKeyRadius = if (shadowSpec.keyEnabled) {
                    lerpFloat(keyRadiusMaxPx * 0.75f, keyRadiusMaxPx, blend)
                } else {
                    0f
                }
                val effectiveKeyOffsetY = if (shadowSpec.keyEnabled) {
                    lerpFloat(keyOffsetMaxPx * 0.75f, keyOffsetMaxPx, blend)
                } else {
                    0f
                }

                val drawer = getOrCreateAgslShadowDrawer()
                if (drawer != null) {
                    drawIntoCanvas { canvas ->
                        drawer.draw(
                            nativeCanvas = canvas.nativeCanvas,
                            width = w,
                            height = h,
                            padPx = maxPadPx,
                            radiiPx = radiiPx,
                            ambientRadiusPx = effectiveAmbRadius,
                            ambientOffsetYPx = effectiveAmbOffsetY,
                            ambientAlpha = effectiveAmbAlpha,
                            keyRadiusPx = effectiveKeyRadius,
                            keyOffsetYPx = effectiveKeyOffsetY,
                            keySpreadPx = keySpreadPx,
                            keyAlpha = effectiveKeyAlpha,
                            ambientColor = ambientColor,
                            keyColor = keyColor
                        )
                    }
                } else {
                    ensureFallbackResources(shadowSpec)
                    val resolvedInnerPath = innerPath
                    val resolvedAmbPaint = ambPaint
                    if (resolvedInnerPath != null && resolvedAmbPaint != null) {
                        drawIntoCanvas { canvas ->
                            val nc = canvas.nativeCanvas
                            val outerSave = nc.save()
                            // API 26 原生挖空：屏蔽卡片内部，彻底防止半透浅色玻璃被阴影染脏
                            nc.clipOutPath(resolvedInnerPath)

                            if (effectiveAmbAlpha > 0.002f) {
                                resolvedAmbPaint.alpha = (effectiveAmbAlpha * 255f).roundToInt().coerceIn(0, 255)
                                val ambSave = nc.save()
                                nc.translate(0f, effectiveAmbOffsetY)
                                if (isUniformCorner) {
                                    nc.drawRoundRect(ambRectF, radiiPx[0], radiiPx[0], resolvedAmbPaint)
                                } else {
                                    nc.drawPath(resolvedInnerPath, resolvedAmbPaint)
                                }
                                nc.restoreToCount(ambSave)
                            }

                            val resolvedKeyPaint = keyPaint
                            if (
                                shadowSpec.keyEnabled &&
                                keyRadiusMaxPx > 0.5f &&
                                resolvedKeyPaint != null &&
                                effectiveKeyAlpha > 0.002f
                            ) {
                                resolvedKeyPaint.alpha = (effectiveKeyAlpha * 255f).roundToInt().coerceIn(0, 255)
                                val keySave = nc.save()
                                nc.translate(0f, effectiveKeyOffsetY)
                                if (isUniformCorner) {
                                    nc.drawRoundRect(keyRectF, keyRadiiPx[0], keyRadiiPx[0], resolvedKeyPaint)
                                } else {
                                    keyPath?.let { nc.drawPath(it, resolvedKeyPaint) }
                                }
                                nc.restoreToCount(keySave)
                            }

                            nc.restoreToCount(outerSave)
                        }
                    }
                }
            }
        }
        drawContent()
    }
}

/**
 * 顶栏向下 / 底栏向上柔和过渡渐变带（零模糊开销）：
 * - isTopEdge = true：用于顶栏（TopBar），从容器底缘 (y = size.height) 向下绘制 fadeHeight 的柔和渐隐影；
 * - isTopEdge = false：用于底栏（BottomBar），从容器顶缘 (y = 0) 向上绘制 fadeHeight 的柔和渐隐影。
 * 建议挂载在 .clip(...) 之前以确保渐变带延伸到栏体外部。
 */
fun Modifier.liquidGlassEdgeFade(
    isTopEdge: Boolean,
    isDark: Boolean,
    alphaProvider: () -> Float = { 1f },
    fadeHeight: Dp = 6.dp
): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val fadePx = fadeHeight.toPx().coerceAtLeast(1f)
    val peakAlpha = if (isDark) 0.24f else 0.06f
    val midAlpha = peakAlpha * 0.38f

    val topY = if (isTopEdge) h else -fadePx
    val brush = if (isTopEdge) {
        Brush.verticalGradient(
            0.0f to Color.Black.copy(alpha = peakAlpha),
            0.45f to Color.Black.copy(alpha = midAlpha),
            1.0f to Color.Transparent,
            startY = topY,
            endY = topY + fadePx
        )
    } else {
        Brush.verticalGradient(
            0.0f to Color.Transparent,
            0.55f to Color.Black.copy(alpha = midAlpha),
            1.0f to Color.Black.copy(alpha = peakAlpha),
            startY = topY,
            endY = topY + fadePx
        )
    }

    onDrawBehind {
        if (w <= 0f) return@onDrawBehind
        val a = alphaProvider().coerceIn(0f, 1f)
        if (a <= 0.005f) return@onDrawBehind
        drawRect(
            brush = brush,
            topLeft = Offset(0f, topY),
            size = Size(w, fadePx),
            alpha = a
        )
    }
}

private fun ContentDrawScope.resolveNodeCornerRadiiPx(
    cornerRadii: CornerRadii?,
    shape: Shape?
): FloatArray = when {
    cornerRadii != null -> clampCornerRadiiPx(
        topLeft = cornerRadii.topStart.toPx(),
        topRight = cornerRadii.topEnd.toPx(),
        bottomRight = cornerRadii.bottomEnd.toPx(),
        bottomLeft = cornerRadii.bottomStart.toPx(),
        width = size.width,
        height = size.height
    )
    shape != null -> resolveCornerRadiiPx(shape, size, this)
    else -> floatArrayOf(0f, 0f, 0f, 0f)
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

private fun updateInsetRoundRectPath(
    target: Path?,
    width: Float,
    height: Float,
    radiiPx: FloatArray,
    insetPx: Float
): Path {
    val path = target?.apply { reset() } ?: Path()
    val left = insetPx
    val top = insetPx
    val right = (width - insetPx).coerceAtLeast(left)
    val bottom = (height - insetPx).coerceAtLeast(top)
    val tl = (radiiPx[0] - insetPx).coerceAtLeast(0f)
    val tr = (radiiPx[1] - insetPx).coerceAtLeast(0f)
    val br = (radiiPx[2] - insetPx).coerceAtLeast(0f)
    val bl = (radiiPx[3] - insetPx).coerceAtLeast(0f)
    path.addRoundRect(
        RoundRect(
            left = left,
            top = top,
            right = right,
            bottom = bottom,
            topLeftCornerRadius = CornerRadius(tl, tl),
            topRightCornerRadius = CornerRadius(tr, tr),
            bottomRightCornerRadius = CornerRadius(br, br),
            bottomLeftCornerRadius = CornerRadius(bl, bl)
        )
    )
    return path
}

private fun fillNativeRoundRectPath(
    path: android.graphics.Path,
    rect: RectF,
    radiiPx: FloatArray,
    buffer8: FloatArray
) {
    buffer8[0] = radiiPx[0]
    buffer8[1] = radiiPx[0]
    buffer8[2] = radiiPx[1]
    buffer8[3] = radiiPx[1]
    buffer8[4] = radiiPx[2]
    buffer8[5] = radiiPx[2]
    buffer8[6] = radiiPx[3]
    buffer8[7] = radiiPx[3]
    path.reset()
    path.addRoundRect(rect, buffer8, android.graphics.Path.Direction.CW)
}
