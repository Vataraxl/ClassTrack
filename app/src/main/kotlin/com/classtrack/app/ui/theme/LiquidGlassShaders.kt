package com.classtrack.app.ui.theme

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb

// =========================================================================
// API 33+ 三大无 FBO 单 Pass AGSL 着色器源码
// 严格遵守审查铁律 R1 / R2 / R3 / R4：
// - 零 pow(expr, 2.0) 与负数 pow（全部平方改 t * t，小数次幂经 safePow）
// - 零中心除零（max(length(np), 1e-4)）
// - 全部颜色走 layout(color) uniform half4 + setColorUniform
// - 严格输出预乘 Alpha：half4(rgb * a, a)
// - 表面与投影均支持 uCornerRadiiPx (tl, tr, br, bl) 四角非对称与 0.0 直角
// =========================================================================

internal const val LIQUID_AURORA_BACKDROP_AGSL = """
uniform float2 uResolution;
uniform float uFocusPhase;
uniform float uGrainStrength;
layout(color) uniform half4 uBaseTop;
layout(color) uniform half4 uBaseMid;
layout(color) uniform half4 uBaseBottom;
layout(color) uniform half4 uPole1;
layout(color) uniform half4 uPole2;
layout(color) uniform half4 uPole3;
uniform float3 uPoleAlphas;

float safePow(float x, float p) {
    return x > 1e-4 ? pow(x, p) : 0.0;
}

float ignNoise(float2 p) {
    return fract(52.9829189 * fract(dot(p, float2(0.06711056, 0.00583715))));
}

half4 main(float2 fragCoord) {
    float2 res = max(uResolution, float2(1.0));
    float2 uv = fragCoord / res;
    float aspect = res.x / res.y;

    // 1. 三段柔和纵向基底（避免单线性断层）
    half3 baseCol = uv.y < 0.52
        ? mix(uBaseTop.rgb, uBaseMid.rgb, half(smoothstep(0.0, 0.52, uv.y)))
        : mix(uBaseMid.rgb, uBaseBottom.rgb, half(smoothstep(0.52, 1.0, uv.y)));

    // 2. 低频丝绸域扭曲（把正圆光斑拉展为柔和丝绸极光带）
    float phaseRad = uFocusPhase * 1.570796;
    float2 warp = float2(
        sin(uv.y * 3.1 + phaseRad) * 0.055,
        cos(uv.x * 2.7 - phaseRad * 0.8) * 0.045
    );
    float2 wuv = uv + warp;

    // 3. 黄金三角非对称 3 极柔和弥散（校正纵横比避免椭圆拉伸与互补色泥灰）
    float shiftX = (uFocusPhase - 0.5) * 0.14;
    float2 p1 = float2(0.84 - shiftX, 0.11);
    float2 p2 = float2(0.12 + shiftX * 0.8, 0.48);
    float2 p3 = float2(0.76 - shiftX * 0.6, 0.87);

    float2 scale = float2(aspect, 1.0);
    float d1 = length((wuv - p1) * scale) / 0.92;
    float d2 = length((wuv - p2) * scale) / 0.86;
    float d3 = length((wuv - p3) * scale) / 0.94;

    half w1 = half(safePow(clamp(1.0 - d1, 0.0, 1.0), 2.35) * uPoleAlphas.x);
    half w2 = half(safePow(clamp(1.0 - d2, 0.0, 1.0), 2.45) * uPoleAlphas.y);
    half w3 = half(safePow(clamp(1.0 - d3, 0.0, 1.0), 2.40) * uPoleAlphas.z);

    half3 col = mix(baseCol, uPole1.rgb, w1);
    col = mix(col, uPole2.rgb, w2);
    col = mix(col, uPole3.rgb, w3);

    // 4. IGN 抗 8-bit 梯度色带抖动 + 胶片微颗粒
    float n = ignNoise(fragCoord) - 0.5;
    col += half3(n * (uGrainStrength + 1.5 / 255.0));

    return half4(clamp(col, half3(0.0), half3(1.0)), half(1.0));
}
"""

internal const val LIQUID_GLASS_SURFACE_AGSL = """
uniform float2 uResolution;
uniform float4 uCornerRadiiPx;
uniform float uRimWidthPx;
uniform float uGlassBlend;
uniform float uHighlight;
uniform float uAccentRimMix;
uniform float uIsDark;
uniform float4 uAlphaParams;
uniform float4 uRimParams;
uniform float4 uDepthParams;

layout(color) uniform half4 uCoreTop;
layout(color) uniform half4 uCoreBottom;
layout(color) uniform half4 uTintColor;
layout(color) uniform half4 uAccentColor;
layout(color) uniform half4 uSpecularTint;
layout(color) uniform half4 uCausticTint;
layout(color) uniform half4 uOuterHairline;

float safePow(float x, float p) {
    return x > 1e-4 ? pow(x, p) : 0.0;
}

// 四角独立圆角矩形 SDF：r = (topLeft, topRight, bottomRight, bottomLeft)，支持 0.0 直角
float sdRoundedBox4(float2 p, float2 b, float4 r) {
    float2 rr = (p.x > 0.0) ? float2(r.z, r.y) : float2(r.w, r.x);
    float rad = (p.y > 0.0) ? rr.x : rr.y;
    float2 q = abs(p) - b + float2(rad);
    return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - rad;
}

float ignNoise(float2 p) {
    return fract(52.9829189 * fract(dot(p, float2(0.06711056, 0.00583715))));
}

half4 main(float2 fragCoord) {
    if (uGlassBlend <= 0.003) return half4(0.0);

    float2 res = max(uResolution, float2(1.0));
    float2 halfSize = res * 0.5;
    float2 p = fragCoord - halfSize;
    float2 uv = fragCoord / res;

    // 1. 精确四角 SDF（用于内沿折射边距离，外缘裁剪交由 Compose clip 硬件 AA，消除双重衰减发虚）
    float d = sdRoundedBox4(p, halfSize, uCornerRadiiPx);

    // 2. 主题色温校准 135° 纵深基底
    float diag = clamp(uv.x * 0.42 + uv.y * 0.58, 0.0, 1.0);
    half coreAlpha = half(mix(uAlphaParams.x, uAlphaParams.y, diag));
    coreAlpha = clamp(coreAlpha + half(uHighlight * (uIsDark > 0.5 ? 0.18 : 0.14)), half(0.0), half(0.99));

    half3 bodyRgb = mix(uCoreTop.rgb, uCoreBottom.rgb, half(diag));
    if (uTintColor.a > 0.01) {
        half tintMix = half((uIsDark > 0.5 ? 0.22 : 0.14) * uTintColor.a);
        bodyRgb = mix(bodyRgb, uTintColor.rgb, tintMix * half(0.35 + 0.65 * diag));
    }

    // 3. 右上角柔和内部主色漫射（Subsurface Ambient Glow）
    float2 glowCenter = float2(res.x * 0.88, res.y * 0.14);
    float glowRadius = max(res.x * 0.72, 28.0);
    float glowRaw = clamp(1.0 - length(fragCoord - glowCenter) / glowRadius, 0.0, 1.0);
    float glowFalloff = safePow(glowRaw, 2.1);
    half glowFactor = half(glowFalloff * (uAlphaParams.w + uHighlight * (uIsDark > 0.5 ? 0.12 : 0.08)));
    bodyRgb = mix(bodyRgb, uAccentColor.rgb, clamp(glowFactor, half(0.0), half(0.35)));

    // 4. 顶部曲率弯月反光弧（纯 t*t 杜绝负数 pow NaN）
    if (uAlphaParams.z > 0.001) {
        float meniscusH = max(uDepthParams.x, 0.12);
        float xc = (uv.x - 0.5) * 2.0;
        float xCurve = 1.0 - (xc * xc) * 0.42;
        float yNorm = clamp(uv.y / max(meniscusH * xCurve, 1e-3), 0.0, 1.0);
        float oneMinusY = 1.0 - yNorm;
        float meniscus = (oneMinusY * oneMinusY) * (0.72 + 0.28 * (1.0 - abs(uv.x - 0.42)));
        bodyRgb += uSpecularTint.rgb * half(meniscus * uAlphaParams.z);
    }

    // 5. 底部内部焦散微回光 + L1 顶部隐形内凹暗沿
    if (uDepthParams.y > 0.001) {
        float bNorm = clamp((uv.y - 0.76) / 0.24, 0.0, 1.0);
        float bottomBand = bNorm * bNorm;
        bodyRgb += uCausticTint.rgb * half(bottomBand * uDepthParams.y * 0.45);
    }

    if (uDepthParams.z > 0.001) {
        float topRecess = exp(-max(fragCoord.y, 0.0) / 8.0);
        bodyRgb *= half(1.0 - topRecess * uDepthParams.z * (1.0 - uHighlight * 0.75));
    }

    // 6. 菲涅尔双角折射边（L1_RECESSED 非高亮态 uRimParams.x <= 0.001 且 uHighlight <= 0.001 时完全跳过，严格 0.dp 无外框）
    float effRimPrimary = max(uRimParams.x, uHighlight * (uIsDark > 0.5 ? 0.80 : 0.85));
    float effRimSecondary = max(uRimParams.y, uHighlight * (uIsDark > 0.5 ? 0.48 : 0.58));
    float effRimMid = max(uRimParams.z, uHighlight * (uIsDark > 0.5 ? 0.28 : 0.36));

    if (effRimPrimary > 0.001 || effRimMid > 0.001 || uRimParams.w > 0.001) {
        float rimDist = max(-d, 0.0);
        float rimW = max(uRimWidthPx, 1.0);
        float rimCore = 1.0 - smoothstep(0.0, rimW, rimDist);
        float rimInnerHalo = (1.0 - smoothstep(0.0, max(rimW * 2.5, 2.5), rimDist)) * 0.26;

        float2 np = p / max(halfSize, float2(1.0));
        float2 dir = np / max(length(np), 1e-4);
        float tlDot = clamp(dot(dir, float2(-0.75987, -0.65007)), 0.0, 1.0);
        float brDot = clamp(dot(dir, float2(0.75987, 0.65007)), 0.0, 1.0);
        float topEdge = clamp(-dir.y, 0.0, 1.0) * 0.45;

        float fresnelWeight = max(
            effRimMid,
            max(
                safePow(tlDot, 1.35) * effRimPrimary + topEdge * effRimPrimary * 0.45,
                safePow(brDot, 1.85) * effRimSecondary
            )
        );
        fresnelWeight = clamp(fresnelWeight, 0.0, 1.0);

        float accentMix = clamp(max(uHighlight * 0.78, uAccentRimMix) + brDot * 0.14, 0.0, 0.88);
        half3 rimRgb = mix(
            mix(uSpecularTint.rgb, uCausticTint.rgb, half(brDot * 0.55)),
            uAccentColor.rgb,
            half(accentMix)
        );

        float rimStrength = clamp((rimCore + rimInnerHalo) * fresnelWeight, 0.0, 1.0);
        bodyRgb = mix(bodyRgb, rimRgb, half(rimStrength));
        coreAlpha = max(coreAlpha, half(rimCore * fresnelWeight * 0.92));

        // 浅色主题最外沿 0..1.15px 微对比分离线（防止白玻璃边缘融进浅色背景）
        if (uRimParams.w > 0.001) {
            float outerLine = 1.0 - smoothstep(0.0, 1.15, rimDist);
            bodyRgb = mix(bodyRgb, uOuterHairline.rgb, half(outerLine * uRimParams.w * (1.0 - tlDot * 0.5)));
        }
    }

    // 7. IGN 微颗粒防色带
    if (uDepthParams.w > 0.001) {
        float grain = (ignNoise(fragCoord) - 0.5) * uDepthParams.w;
        bodyRgb += half3(grain);
    }

    // 8. 严格预乘 Alpha 输出
    half finalAlpha = clamp(coreAlpha * half(uGlassBlend), half(0.0), half(1.0));
    half3 finalRgb = clamp(bodyRgb, half3(0.0), half3(1.0));
    return half4(finalRgb * finalAlpha, finalAlpha);
}
"""

internal const val LIQUID_GLASS_SHADOW_AGSL = """
uniform float2 uBoxSize;
uniform float4 uCornerRadiiPx;
uniform float4 uAmbientParams;
uniform float4 uKeyParams;
layout(color) uniform half4 uAmbientColor;
layout(color) uniform half4 uKeyColor;

// 四角独立圆角矩形 SDF：r = (topLeft, topRight, bottomRight, bottomLeft)
float sdRoundedBox4(float2 p, float2 b, float4 r) {
    float2 rr = (p.x > 0.0) ? float2(r.z, r.y) : float2(r.w, r.x);
    float rad = (p.y > 0.0) ? rr.x : rr.y;
    float2 q = abs(p) - b + float2(rad);
    return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - rad;
}

// 平滑解析高斯 CDF 近似（0 Bitmap 分配、120Hz 动画零缓存击穿）
float gaussianEdge(float d, float radiusPx) {
    float s = max(radiusPx * 0.42, 1.0);
    return 1.0 / (1.0 + exp(clamp((d / s) * 1.75, -14.0, 14.0)));
}

half4 main(float2 fragCoord) {
    float2 halfSize = max(uBoxSize * 0.5, float2(1.0));
    float2 p = fragCoord - halfSize;

    // 内沿精确挖空：卡片内部像素立即早退返回全透明，0% 阴影穿透半透玻璃
    float dInner = sdRoundedBox4(p, halfSize, uCornerRadiiPx);
    if (dInner <= -0.5) return half4(0.0);

    float outsideMask = smoothstep(-0.5, 0.5, dInner);

    // Ambient 宽扩散柔和外影
    float ambA = 0.0;
    if (uAmbientParams.z > 0.001 && uAmbientParams.x > 0.5) {
        float2 pAmb = p - float2(0.0, uAmbientParams.y);
        float dAmb = sdRoundedBox4(pAmb, halfSize, uCornerRadiiPx);
        ambA = gaussianEdge(dAmb, uAmbientParams.x) * uAmbientParams.z;
    }

    // Key 近距接触外影（支持 spreadPx 收缩）
    float keyA = 0.0;
    if (uKeyParams.w > 0.001 && uKeyParams.x > 0.5) {
        float2 keyHalf = max(halfSize + float2(uKeyParams.z), float2(1.0));
        float4 keyR = max(uCornerRadiiPx + float4(uKeyParams.z), float4(0.0));
        float2 pKey = p - float2(0.0, uKeyParams.y);
        float dKey = sdRoundedBox4(pKey, keyHalf, keyR);
        keyA = gaussianEdge(dKey, uKeyParams.x) * uKeyParams.w;
    }

    ambA *= outsideMask;
    keyA *= outsideMask;

    // Porter-Duff SrcOver 单 Pass 合成 Key 叠于 Ambient 之上，输出预乘 Alpha
    float totalA = clamp(keyA + ambA * (1.0 - keyA), 0.0, 1.0);
    if (totalA <= 0.001) return half4(0.0);

    half3 premulRgb = uKeyColor.rgb * half(keyA) + uAmbientColor.rgb * half(ambA * (1.0 - keyA));
    return half4(clamp(premulRgb, half3(0.0), half3(1.0)), half(totalA));
}
"""

// =========================================================================
// 渲染能力检测与节点独占绘制接口（彻底隔离 API 33+ RuntimeShader 类加载）
// =========================================================================

internal object LiquidGlassRuntimeSupport {
    val supportsAgsl: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    fun createAuroraDrawer(): AgslAuroraDrawer? =
        if (supportsAgsl) LiquidGlassAgslBackend.createAuroraDrawer() else null

    fun createSurfaceDrawer(): AgslSurfaceDrawer? =
        if (supportsAgsl) LiquidGlassAgslBackend.createSurfaceDrawer() else null

    fun createShadowDrawer(): AgslShadowDrawer? =
        if (supportsAgsl) LiquidGlassAgslBackend.createShadowDrawer() else null
}

internal interface AgslAuroraDrawer {
    fun draw(
        nativeCanvas: Canvas,
        width: Float,
        height: Float,
        focusPhase: Float,
        palette: GlassThemePalette
    )
}

internal interface AgslSurfaceDrawer {
    fun draw(
        nativeCanvas: Canvas,
        width: Float,
        height: Float,
        radiiPx: FloatArray,
        rimWidthPx: Float,
        glassBlend: Float,
        highlight: Float,
        accentRimMix: Float,
        isDark: Boolean,
        spec: GlassOpticalSpec,
        coreTop: Color,
        coreBottom: Color,
        tintColor: Color,
        accentColor: Color,
        specularTint: Color,
        causticTint: Color,
        outerHairline: Color
    )
}

internal interface AgslShadowDrawer {
    fun draw(
        nativeCanvas: Canvas,
        width: Float,
        height: Float,
        padPx: Float,
        radiiPx: FloatArray,
        ambientRadiusPx: Float,
        ambientOffsetYPx: Float,
        ambientAlpha: Float,
        keyRadiusPx: Float,
        keyOffsetYPx: Float,
        keySpreadPx: Float,
        keyAlpha: Float,
        ambientColor: Color,
        keyColor: Color
    )
}

private fun Color.toSafeArgb(): Int =
    if (this == Color.Unspecified) android.graphics.Color.TRANSPARENT else this.toArgb()

/**
 * API 33+ AGSL 独占实现后端：
 * - 严格隔离在 @RequiresApi(TIRAMISU) 内部对象中并用 runCatching 兜底，保证 API 26–32 零 VerifyError；
 * - 每个实例由渲染节点独占并永久复用 RuntimeShader + android.graphics.Paint，每次绘制通过
 *   nativePaint.shader = shader + nativeCanvas.drawRect 绕开 Compose ShaderBrush 跳过 setShader 的刷新陷阱（R3）。
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object LiquidGlassAgslBackend {

    fun createAuroraDrawer(): AgslAuroraDrawer? = runCatching {
        val shader = RuntimeShader(LIQUID_AURORA_BACKDROP_AGSL)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        object : AgslAuroraDrawer {
            override fun draw(
                nativeCanvas: Canvas,
                width: Float,
                height: Float,
                focusPhase: Float,
                palette: GlassThemePalette
            ) {
                shader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
                shader.setFloatUniform("uFocusPhase", focusPhase.coerceIn(0f, 1f))
                shader.setFloatUniform("uGrainStrength", palette.grainStrength)
                shader.setColorUniform("uBaseTop", palette.backdropBaseTop.toSafeArgb())
                shader.setColorUniform("uBaseMid", palette.backdropBaseMid.toSafeArgb())
                shader.setColorUniform("uBaseBottom", palette.backdropBaseBottom.toSafeArgb())
                shader.setColorUniform("uPole1", palette.auroraPolePrimary.toSafeArgb())
                shader.setColorUniform("uPole2", palette.auroraPoleSecondary.toSafeArgb())
                shader.setColorUniform("uPole3", palette.auroraPoleTertiary.toSafeArgb())
                shader.setFloatUniform(
                    "uPoleAlphas",
                    palette.auroraPolePrimaryAlpha,
                    palette.auroraPoleSecondaryAlpha,
                    palette.auroraPoleTertiaryAlpha
                )
                paint.shader = shader
                nativeCanvas.drawRect(0f, 0f, width, height, paint)
            }
        }
    }.getOrNull()

    fun createSurfaceDrawer(): AgslSurfaceDrawer? = runCatching {
        val shader = RuntimeShader(LIQUID_GLASS_SURFACE_AGSL)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        object : AgslSurfaceDrawer {
            override fun draw(
                nativeCanvas: Canvas,
                width: Float,
                height: Float,
                radiiPx: FloatArray,
                rimWidthPx: Float,
                glassBlend: Float,
                highlight: Float,
                accentRimMix: Float,
                isDark: Boolean,
                spec: GlassOpticalSpec,
                coreTop: Color,
                coreBottom: Color,
                tintColor: Color,
                accentColor: Color,
                specularTint: Color,
                causticTint: Color,
                outerHairline: Color
            ) {
                shader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
                shader.setFloatUniform("uCornerRadiiPx", radiiPx[0], radiiPx[1], radiiPx[2], radiiPx[3])
                shader.setFloatUniform("uRimWidthPx", rimWidthPx.coerceAtLeast(1f))
                shader.setFloatUniform("uGlassBlend", glassBlend.coerceIn(0f, 1f))
                shader.setFloatUniform("uHighlight", highlight.coerceIn(0f, 1f))
                shader.setFloatUniform("uAccentRimMix", accentRimMix.coerceIn(0f, 1f))
                shader.setFloatUniform("uIsDark", if (isDark) 1f else 0f)
                shader.setFloatUniform(
                    "uAlphaParams",
                    spec.coreTopAlpha,
                    spec.coreBottomAlpha,
                    spec.meniscusSheenAlpha,
                    spec.accentGlowAlpha
                )
                shader.setFloatUniform(
                    "uRimParams",
                    spec.rimPrimaryCornerAlpha,
                    spec.rimSecondaryCornerAlpha,
                    spec.rimMidAlpha,
                    spec.outerHairlineAlpha
                )
                shader.setFloatUniform(
                    "uDepthParams",
                    spec.meniscusHeightRatio,
                    spec.bottomBounceAlpha,
                    spec.innerRecessAlpha,
                    spec.grainAlpha
                )
                shader.setColorUniform("uCoreTop", coreTop.toSafeArgb())
                shader.setColorUniform("uCoreBottom", coreBottom.toSafeArgb())
                shader.setColorUniform("uTintColor", tintColor.toSafeArgb())
                shader.setColorUniform("uAccentColor", accentColor.toSafeArgb())
                shader.setColorUniform("uSpecularTint", specularTint.toSafeArgb())
                shader.setColorUniform("uCausticTint", causticTint.toSafeArgb())
                shader.setColorUniform("uOuterHairline", outerHairline.toSafeArgb())
                paint.shader = shader
                nativeCanvas.drawRect(0f, 0f, width, height, paint)
            }
        }
    }.getOrNull()

    fun createShadowDrawer(): AgslShadowDrawer? = runCatching {
        val shader = RuntimeShader(LIQUID_GLASS_SHADOW_AGSL)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        object : AgslShadowDrawer {
            override fun draw(
                nativeCanvas: Canvas,
                width: Float,
                height: Float,
                padPx: Float,
                radiiPx: FloatArray,
                ambientRadiusPx: Float,
                ambientOffsetYPx: Float,
                ambientAlpha: Float,
                keyRadiusPx: Float,
                keyOffsetYPx: Float,
                keySpreadPx: Float,
                keyAlpha: Float,
                ambientColor: Color,
                keyColor: Color
            ) {
                shader.setFloatUniform("uBoxSize", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
                shader.setFloatUniform("uCornerRadiiPx", radiiPx[0], radiiPx[1], radiiPx[2], radiiPx[3])
                shader.setFloatUniform(
                    "uAmbientParams",
                    ambientRadiusPx.coerceAtLeast(0f),
                    ambientOffsetYPx,
                    ambientAlpha.coerceIn(0f, 1f),
                    0f
                )
                shader.setFloatUniform(
                    "uKeyParams",
                    keyRadiusPx.coerceAtLeast(0f),
                    keyOffsetYPx,
                    keySpreadPx,
                    keyAlpha.coerceIn(0f, 1f)
                )
                shader.setColorUniform("uAmbientColor", ambientColor.toSafeArgb())
                shader.setColorUniform("uKeyColor", keyColor.toSafeArgb())
                paint.shader = shader
                nativeCanvas.drawRect(-padPx, -padPx, width + padPx, height + padPx, paint)
            }
        }
    }.getOrNull()
}

// =========================================================================
// API 26–32 单例 128×128 瓦片微颗粒噪点缓存（全进程总内存 <= 64 KB）
// =========================================================================

internal object LiquidGrainCache {
    private const val TILE_SIZE = 128

    /**
     * 静态可平铺 IGN 蓝噪近似微颗粒画刷（仅在 API 26–32 降级路径按需懒创建一次，
     * 静态 ImageShader 不依赖动态 Uniform，无 ShaderBrush 刷新陷阱）。
     */
    val grainBrush: Brush? by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        runCatching {
            val pixels = IntArray(TILE_SIZE * TILE_SIZE)
            for (y in 0 until TILE_SIZE) {
                for (x in 0 until TILE_SIZE) {
                    val dotVal = x * 0.06711056 + y * 0.00583715
                    val frac1 = dotVal - kotlin.math.floor(dotVal)
                    val raw = 52.9829189 * frac1
                    val ign = raw - kotlin.math.floor(raw)
                    // 构造双向微妙灰白噪点（高光像素偏白、暗点偏黑），在深浅玻璃上均可压制 8-bit 梯度色带
                    val lum = if (ign > 0.5) 255 else 0
                    val alpha = (kotlin.math.abs(ign - 0.5) * 2.0 * 255.0).toInt().coerceIn(0, 255)
                    pixels[y * TILE_SIZE + x] = (alpha shl 24) or (lum shl 16) or (lum shl 8) or lum
                }
            }
            val bitmap = Bitmap.createBitmap(TILE_SIZE, TILE_SIZE, Bitmap.Config.ARGB_8888)
            bitmap.setPixels(pixels, 0, TILE_SIZE, 0, 0, TILE_SIZE, TILE_SIZE)
            ShaderBrush(
                ImageShader(
                    image = bitmap.asImageBitmap(),
                    tileModeX = TileMode.Repeated,
                    tileModeY = TileMode.Repeated
                )
            )
        }.getOrNull()
    }
}
