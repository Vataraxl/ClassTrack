package com.classtrack.app.ui.main

import android.content.Context
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.RuntimeShader
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.classtrack.app.ui.theme.ClassTrackGrotesk
import com.classtrack.app.ui.theme.LiquidGrainCache
import com.classtrack.app.ui.theme.OpticalLineHeightStyle
import com.classtrack.app.ui.theme.OpticalPlatformTextStyle
import com.classtrack.app.ui.theme.tabular
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// =========================================================================
// 独立于应用主题的「关于课轨」3D 光学玻璃轨道雕塑色板（午夜靛紫 + 暖琥珀 + 幻紫）
// =========================================================================
private val OrbitSpaceTop = Color(0xFF161238)
private val OrbitSpaceMid = Color(0xFF291F63)
private val OrbitSpaceDeep = Color(0xFF0C0B22)
private val OrbitWarmCore = Color(0xFFFF6B2B)
private val OrbitWarmGlow = Color(0xFFFF9B3D)
private val OrbitVioletCore = Color(0xFFA855F7)
private val OrbitLavenderRim = Color(0xFFC4B5FD)

private val OrbitSpaceTopArgb = OrbitSpaceTop.toArgb()
private val OrbitSpaceMidArgb = OrbitSpaceMid.toArgb()
private val OrbitSpaceDeepArgb = OrbitSpaceDeep.toArgb()
private val OrbitWarmCoreArgb = OrbitWarmCore.toArgb()
private val OrbitWarmGlowArgb = OrbitWarmGlow.toArgb()
private val OrbitVioletCoreArgb = OrbitVioletCore.toArgb()
private val OrbitLavenderRimArgb = OrbitLavenderRim.toArgb()

// =========================================================================
// API 33+ 单 Pass 闭式解析 3D 光学玻璃轨道雕塑 AGSL 着色器
// 严格遵守 R1–R4：
// - R1：零 pow(x, 2.0) 与负数 pow；高次幂全部连乘，小数次幂经 safePow
// - R2：零除零；分辨率、归一化、平面求交、光学厚度与 atan 均做安全护栏
// - R3：全部颜色走 layout(color) uniform half4 + setColorUniform，独占 RuntimeShader + Paint
// - R4：严格预乘 Alpha 输出；不透明卡片内区直接返回 alpha = 1.0，圆角交由 Compose clip AA
// - 零循环 / 零 raymarch / 零外部纹理，兼容 Adreno 120Hz 与 SwiftShader 稳定首帧
// =========================================================================
private const val ABOUT_ORBIT_3D_HERO_AGSL = """
uniform float2 uResolution;
uniform float4 uViewParams;       // (timeSec, yawRad, pitchRad, breath01)
uniform float4 uParallaxRipple;   // (parallaxX, parallaxY, rippleProgress, rippleStrength)
uniform float2 uRippleOrigin;     // normalized UV [0..1]

layout(color) uniform half4 uSpaceTop;
layout(color) uniform half4 uSpaceMid;
layout(color) uniform half4 uSpaceDeep;
layout(color) uniform half4 uWarmCore;
layout(color) uniform half4 uWarmGlow;
layout(color) uniform half4 uVioletCore;
layout(color) uniform half4 uLavenderRim;

float safePow(float x, float p) {
    return x > 1e-4 ? pow(x, p) : 0.0;
}

float ignNoise(float2 p) {
    return fract(52.9829189 * fract(dot(p, float2(0.06711056, 0.00583715))));
}

float2 rot2(float2 p, float c, float s) {
    return float2(p.x * c - p.y * s, p.x * s + p.y * c);
}

float3 safeNorm3(float3 v) {
    return v / max(length(v), 1e-4);
}

float3 safeRefract(float3 inc, float3 n, float eta) {
    float cosi = clamp(-dot(n, inc), 0.0, 1.0);
    float k = 1.0 - eta * eta * (1.0 - cosi * cosi);
    return k > 0.0 ? safeNorm3(eta * inc + (eta * cosi - sqrt(k)) * n) : safeNorm3(reflect(inc, n));
}

// 闭式解析环境：午夜靛紫空间基底 + 丝绸域扭曲 + 对角暗影景深带 + 失焦 bokeh 光弧
half3 sampleBackdrop(float3 dir, float timeSec) {
    float2 skyUv = clamp(float2(dir.x * 0.88 + 0.5, -dir.y * 0.88 + 0.5), float2(0.0), float2(1.0));
    float2 warp = float2(
        sin(skyUv.y * 3.1 + timeSec * 0.19) * 0.042,
        cos(skyUv.x * 2.6 - timeSec * 0.16) * 0.036
    );
    float2 wuv = skyUv + warp;

    // 1. 三段柔和纵向午夜靛紫渐变
    half3 baseCol = wuv.y < 0.48
        ? mix(uSpaceTop.rgb, uSpaceMid.rgb, half(smoothstep(0.0, 0.48, wuv.y)))
        : mix(uSpaceMid.rgb, uSpaceDeep.rgb, half(smoothstep(0.48, 1.0, wuv.y)));

    // 2. 上部两侧柔光大气层（模拟旗舰光学棚顶漫射光，保留中心深邃靛紫保字标纯净对比）
    float dTopGlow = length((wuv - float2(0.56, 0.22)) * float2(0.84, 1.28));
    float topGlow = clamp(1.0 - dTopGlow, 0.0, 1.0);
    topGlow = topGlow * topGlow;
    baseCol = mix(baseCol, mix(uSpaceMid.rgb, uLavenderRim.rgb, half(0.24)), half(topGlow * 0.36));

    // 3. 左上与右侧失焦景深光弧（薰衣草紫 + 远景暖珊瑚晕）
    float dBokehV = length((wuv - float2(0.86, 0.20)) * float2(1.08, 0.90));
    float bV = clamp(1.0 - dBokehV / 0.88, 0.0, 1.0);
    baseCol += uVioletCore.rgb * half((bV * bV) * 0.18);

    float dBokehW = length((wuv - float2(0.20, 0.86)) * float2(0.90, 1.12));
    float bW = clamp(1.0 - dBokehW / 0.72, 0.0, 1.0);
    baseCol += uWarmCore.rgb * half((bW * bW) * 0.26);

    // 4. ColorOS 17 标志性对角深靛黑负空间折带（更利落的景深切面，衬托前景暖橙与幻紫交叠弧）
    float diagLine = wuv.y - (0.43 + wuv.x * 0.36);
    float darkSweep = smoothstep(-0.015, 0.055, diagLine) * (1.0 - smoothstep(0.32, 0.88, wuv.x));
    baseCol = mix(baseCol, uSpaceDeep.rgb * half(0.62), half(darkSweep * 0.86));

    return clamp(baseCol, half3(0.0), half3(1.0));
}

// 闭式 Ray-Ellipsoid 求交，返回 float4(tNear, tFar, coverage, hitFlag)
// 无 struct、无 out 参数，保证全版本 SkSL/SwiftShader 稳过
float4 intersectEllipsoid(
    float3 ro,
    float3 rd,
    float3 center,
    float3 invScale,
    float cRoll,
    float sRoll,
    float cTilt,
    float sTilt,
    float dofWidth
) {
    float3 roL = ro - center;
    float3 rdL = rd;

    float2 roXY = rot2(roL.xy, cRoll, -sRoll);
    roL = float3(roXY.x, roXY.y, roL.z);
    float2 rdXY = rot2(rdL.xy, cRoll, -sRoll);
    rdL = float3(rdXY.x, rdXY.y, rdL.z);

    float2 roYZ = rot2(roL.yz, cTilt, -sTilt);
    roL = float3(roL.x, roYZ.x, roYZ.y);
    float2 rdYZ = rot2(rdL.yz, cTilt, -sTilt);
    rdL = float3(rdL.x, rdYZ.x, rdYZ.y);

    float3 oc = roL * invScale;
    float3 rds = rdL * invScale;
    float a = max(dot(rds, rds), 1e-4);
    float b = dot(oc, rds);
    float cVal = dot(oc, oc) - 1.0;
    float disc = b * b - a * cVal;

    float hitFlag = disc > 0.0 ? 1.0 : 0.0;
    float safeRoot = sqrt(max(disc, 0.0));
    float tNear = (-b - safeRoot) / a;
    float tFar = (-b + safeRoot) / a;
    float cov = smoothstep(0.0, max(dofWidth, 1e-3), disc);
    return float4(tNear, tFar, cov, hitFlag);
}

// 计算椭球世界空间外法线（与 intersectEllipsoid 变换严格对称）
float3 ellipsoidNormal(
    float3 ro,
    float3 rd,
    float tHit,
    float3 center,
    float3 invScale,
    float cRoll,
    float sRoll,
    float cTilt,
    float sTilt
) {
    float3 pL = ro + rd * tHit - center;
    float2 pXY = rot2(pL.xy, cRoll, -sRoll);
    pL = float3(pXY.x, pXY.y, pL.z);
    float2 pYZ = rot2(pL.yz, cTilt, -sTilt);
    pL = float3(pL.x, pYZ.x, pYZ.y);

    float3 nL = safeNorm3(pL * invScale * invScale);
    float2 nYZ = rot2(nL.yz, cTilt, sTilt);
    nL = float3(nL.x, nYZ.x, nYZ.y);
    float2 nXY = rot2(nL.xy, cRoll, sRoll);
    nL = float3(nXY.x, nXY.y, nL.z);

    float3 nW = safeNorm3(nL);
    return dot(rd, nW) > 0.0 ? -nW : nW;
}

// 闭式 Ray-Plane 发光轨道环求交：返回 float4(tPlane, intensity, angleRad, valid)
float4 evalOrbitRing(
    float3 ro,
    float3 rd,
    float3 center,
    float3 uAxis,
    float3 vAxis,
    float3 normal,
    float radius,
    float coreWidth,
    float haloDecay
) {
    float denom = dot(rd, normal);
    float validPlane = abs(denom) > 1e-4 ? 1.0 : 0.0;
    float safeDenom = abs(denom) > 1e-4 ? denom : 1.0;
    float tPlane = dot(center - ro, normal) / safeDenom;
    float frontValid = validPlane * (tPlane > 0.12 ? 1.0 : 0.0);

    float3 rel = ro + rd * max(tPlane, 0.0) - center;
    float u = dot(rel, uAxis);
    float v = dot(rel, vAxis);
    float rDist = length(float2(u, v));
    float dr = abs(rDist - radius);

    float coreLin = clamp(1.0 - dr / max(coreWidth, 1e-4), 0.0, 1.0);
    float core = coreLin * coreLin * coreLin;
    float halo = exp(-dr * haloDecay) * 0.42;
    float ang = (abs(u) + abs(v)) > 1e-4 ? atan(v, u) : 0.0;
    return float4(tPlane, (core + halo) * frontValid, ang, frontValid);
}

// Schlick Fresnel（纯连乘，零 pow）
float schlickFresnel(float ndv) {
    float f1 = clamp(1.0 - ndv, 0.0, 1.0);
    float f2 = f1 * f1;
    return 0.04 + 0.96 * (f2 * f2 * f1);
}

// Blinn-Phong ndh^16 高光（纯 4 次平方连乘，零 pow）
float spec16(float3 n, float3 lDir, float3 viewDir) {
    float3 h = safeNorm3(lDir + viewDir);
    float ndh = clamp(dot(n, h), 0.0, 1.0);
    float s2 = ndh * ndh;
    float s4 = s2 * s2;
    float s8 = s4 * s4;
    return s8 * s8;
}

half4 main(float2 fragCoord) {
    float2 res = max(uResolution, float2(1.0));
    float minDim = max(min(res.x, res.y), 1.0);
    float aspect = res.x / res.y;
    float2 uv = fragCoord / res;
    float2 p = (fragCoord - res * 0.5) / minDim;
    p.y = -p.y; // 右手坐标系：+X 右，+Y 上，+Z 朝向相机

    float timeSec = uViewParams.x;
    float dragYaw = uViewParams.y;
    float dragPitch = uViewParams.z;
    float breath01 = clamp(uViewParams.w, 0.0, 1.0);

    float px = clamp(uParallaxRipple.x, -1.0, 1.0);
    float py = clamp(uParallaxRipple.y, -1.0, 1.0);
    float rippleP = clamp(uParallaxRipple.z, 0.0, 1.0);
    float rippleS = clamp(uParallaxRipple.w, 0.0, 1.0);

    // 轻触 3D 光学涟漪（零循环解析高斯波包）
    float2 ripDelta = (uv - uRippleOrigin) * float2(aspect, 1.0);
    float ripDist = length(ripDelta);
    float ripArg = (ripDist - rippleP * 1.18) * 13.5;
    float ripFade = 1.0 - rippleP;
    float rippleWave = exp(-min(ripArg * ripArg, 40.0)) * (ripFade * ripFade) * rippleS;
    float2 ripDir = ripDelta / max(ripDist, 1e-4);

    // 融合拖拽、陀螺仪低通视差与慢呼吸微摆，绕雕塑中心旋转
    float yaw = dragYaw + px * 0.28 + sin(timeSec * 0.42) * 0.09;
    float pitch = dragPitch + py * 0.20 + cos(timeSec * 0.34) * 0.05;
    float cy = cos(yaw);
    float sy = sin(yaw);
    float cp = cos(pitch);
    float sp = sin(pitch);

    float3 pivot = float3(0.0, 0.0, -0.14);
    float3 ro = float3(0.0, 0.0, 3.20) - pivot;
    float2 rayScreen = p * 1.15 + ripDir * (rippleWave * 0.032);
    float3 rd = safeNorm3(float3(rayScreen, -1.0));

    float2 roXZ = rot2(ro.xz, cy, sy);
    ro = float3(roXZ.x, ro.y, roXZ.y);
    float2 rdXZ = rot2(rd.xz, cy, sy);
    rd = float3(rdXZ.x, rd.y, rdXZ.y);

    float2 roYZ = rot2(ro.yz, cp, sp);
    ro = float3(ro.x, roYZ.x, roYZ.y);
    float2 rdYZ = rot2(rd.yz, cp, sp);
    rd = float3(rd.x, rdYZ.x, rdYZ.y);
    ro += pivot;

    float3 viewDir = -rd;
    float3 keyLight = safeNorm3(float3(-0.56, 0.68, 0.48));
    float3 warmLight = safeNorm3(float3(0.62, -0.58, 0.52));

    // 字标纯净保护带：平滑衰减穿行文字区的高光锐边与轨道细线，确保「课轨 ClassTrack」与版本号零割裂
    float2 glyphDelta = (uv - float2(0.5, 0.44)) / float2(0.36, 0.135);
    float glyphClear = smoothstep(0.58, 1.38, length(glyphDelta));

    // =========================================================================
    // 1. 午夜靛紫空间基底 + 失焦 bokeh 光弧
    // =========================================================================
    half3 col = sampleBackdrop(rd, timeSec);

    // =========================================================================
    // 2. 三层交叠闭式解析折射玻璃体（严格后 → 中 → 前合成）
    //    A：后层大幅暖琥珀穹顶（左下饱满升起，托起底部磨砂胶囊并向中层投射暖橙背光）
    //    B：中层丝绒幻紫大穹顶（斜跨中央至右上，下腹饱含暖橙透紫新月、上弧克制冷白棱边）
    //    C：前层宽幅环抱光学穹镜（完整框住字标，仅在外缘呈精致 Snell 色散与微棱光，绝不切字）
    // =========================================================================
    // ---- 透镜 A（大幅暖琥珀主穹顶，左下饱满包裹） ----
    float3 cA = float3(-0.34 + sin(timeSec * 0.36) * 0.032, -1.78 + breath01 * 0.038, -0.44);
    float3 invA = float3(1.0 / 2.05, 1.0 / 1.32, 1.0 / 0.92);
    float cRA = cos(0.22);
    float sRA = sin(0.22);
    float cTA = cos(-0.08);
    float sTA = sin(-0.08);
    float4 hitA = intersectEllipsoid(ro, rd, cA, invA, cRA, sRA, cTA, sTA, 0.052);
    half3 transA = half3(1.0);
    if (hitA.z > 0.001) {
        float tHitA = hitA.x > 0.0 ? hitA.x : 0.0;
        float thickA = max(hitA.y - tHitA, 0.0);
        float3 nA = ellipsoidNormal(ro, rd, tHitA, cA, invA, cRA, sRA, cTA, sTA);
        float ndvA = clamp(dot(viewDir, nA), 0.0, 1.0);
        float fresA = schlickFresnel(ndvA);
        float f1A = clamp(1.0 - ndvA, 0.0, 1.0);

        float3 rR = safeRefract(rd, nA, 1.0 / 1.46);
        float3 rG = safeRefract(rd, nA, 1.0 / 1.485);
        float3 rB = safeRefract(rd, nA, 1.0 / 1.515);
        half3 refrA = half3(
            sampleBackdrop(rR, timeSec).r,
            sampleBackdrop(rG, timeSec).g,
            sampleBackdrop(rB, timeSec).b
        );

        // Beer-Lambert 丝绒暖琥珀体透射：深部饱和朱橘，弧顶炽亮桃金，不发白发糊
        float attenA = exp(-thickA * 0.92);
        transA = half3(
            half(mix(0.96, 0.78, 1.0 - attenA)),
            half(mix(0.72, 0.30, 1.0 - attenA)),
            half(mix(0.56, 0.16, 1.0 - attenA))
        );
        float crestA = clamp(nA.y * 0.68 + 0.32, 0.0, 1.0);
        float crestGlow = crestA * crestA;
        half3 deepTangerine = mix(uWarmCore.rgb, half3(0.95, 0.28, 0.08), half(0.32));
        half3 amberBody = mix(deepTangerine, uWarmGlow.rgb, half(clamp(crestGlow * 0.78 + f1A * 0.38, 0.0, 1.0)));
        // 顶部柔和白桃高光弧，克制防过曝
        half3 rimCream = mix(uWarmGlow.rgb, half3(1.0, 0.90, 0.76), half(0.52));
        half3 glassA = mix(refrA * transA, amberBody, half(0.88));
        glassA += rimCream * half(clamp(safePow(f1A, 1.85) * crestA * 0.64, 0.0, 0.48));
        glassA += mix(uWarmGlow.rgb, half3(1.0, 0.95, 0.90), half(0.42)) * half(fresA * 0.34 + spec16(nA, keyLight, viewDir) * 0.26);
        glassA += uWarmGlow.rgb * half(rippleWave * 0.22);

        col = mix(col, glassA, half(hitA.z * 0.98));
    }

    // ---- 透镜 B（丝绒幻紫半透大穹顶，斜跨中央至右上，下腹饱和暖橙透紫新月） ----
    float3 cB = float3(0.52 + cos(timeSec * 0.30) * 0.028, 0.06 + breath01 * 0.032, -0.14);
    float3 invB = float3(1.0 / 2.14, 1.0 / 1.18, 1.0 / 0.86);
    float cRB = cos(0.38);
    float sRB = sin(0.38);
    float cTB = cos(0.10);
    float sTB = sin(0.10);
    float4 hitB = intersectEllipsoid(ro, rd, cB, invB, cRB, sRB, cTB, sTB, 0.032);
    half3 transB = half3(1.0);
    if (hitB.z > 0.001) {
        float tHitB = hitB.x > 0.0 ? hitB.x : 0.0;
        float thickB = max(hitB.y - tHitB, 0.0);
        float3 nB = ellipsoidNormal(ro, rd, tHitB, cB, invB, cRB, sRB, cTB, sTB);
        float3 hpB = ro + rd * tHitB;
        float ndvB = clamp(dot(viewDir, nB), 0.0, 1.0);
        float fresB = schlickFresnel(ndvB);
        float f1B = clamp(1.0 - ndvB, 0.0, 1.0);

        float3 rR = safeRefract(rd, nB, 1.0 / 1.46);
        float3 rG = safeRefract(rd, nB, 1.0 / 1.485);
        float3 rB = safeRefract(rd, nB, 1.0 / 1.515);
        half3 refrEnvB = half3(
            sampleBackdrop(rR, timeSec).r,
            sampleBackdrop(rG, timeSec).g,
            sampleBackdrop(rB, timeSec).b
        );
        // 混合当前底色（已含暖琥珀 Dome A），透射形成温润紫红交叠新月
        half3 behindMix = mix(refrEnvB, col, half(hitA.z > 0.01 ? 0.82 : 0.44));

        // 穹顶光学色温梯度：上弧深沉丝绒靛紫衬托白字，下腹饱和暖橙→品红透光
        float warmZone = clamp(-nB.y * 0.90 + 0.28 + hpB.x * 0.14, 0.0, 1.0);
        float warmEdge = safePow(clamp(f1B * 1.08, 0.0, 1.0), 1.35) * warmZone;
        float upperArc = clamp(nB.y * 0.78 + 0.22, 0.0, 1.0);

        float attenB = exp(-thickB * 0.68);
        transB = half3(
            half(mix(0.92, 0.62, 1.0 - attenB)),
            half(mix(0.72, 0.36, 1.0 - attenB)),
            half(mix(0.94, 0.76, 1.0 - attenB))
        );
        half3 deepVaultViolet = mix(uSpaceMid.rgb, uVioletCore.rgb, half(0.46 + upperArc * 0.14));
        half3 violetTint = mix(deepVaultViolet, uLavenderRim.rgb, half(upperArc * f1B * 0.46));
        half3 magentaBridge = mix(uVioletCore.rgb, uWarmCore.rgb, half(0.58));
        half3 internalGlow = mix(violetTint, magentaBridge, half(clamp(warmZone * (0.34 + f1B * 0.56), 0.0, 0.82)));
        internalGlow = mix(internalGlow, uWarmCore.rgb, half(clamp(warmEdge * 1.05, 0.0, 0.94)));

        half3 glassB = behindMix * transB;
        float opacityB = clamp(0.30 + (1.0 - attenB) * 0.32 + f1B * 0.24, 0.0, 0.86);
        glassB = mix(glassB, internalGlow, half(opacityB * 0.78));
        // 饱和暖橙内反射（克制系数防止过曝成粉白霓虹边）
        glassB += mix(uWarmCore.rgb, uWarmGlow.rgb, half(clamp(warmEdge * 0.85, 0.0, 1.0))) * half(clamp(warmEdge * warmEdge * 0.66, 0.0, 0.52));
        // 克制清冷白紫菲涅尔棱边
        half3 rimB = mix(uLavenderRim.rgb, half3(0.96, 0.95, 1.0), half(upperArc * 0.52));
        glassB += rimB * half(clamp(safePow(f1B, 2.35) * (0.28 + upperArc * 0.42), 0.0, 0.42));
        glassB += mix(uLavenderRim.rgb, half3(1.0), half(0.45)) * half(fresB * 0.28);
        // 双光源柔和丝绒高光
        glassB += half3(0.94, 0.92, 1.0) * half(spec16(nB, keyLight, viewDir) * 0.22);
        glassB += uWarmGlow.rgb * half(spec16(nB, warmLight, viewDir) * 0.22);
        glassB += mix(uLavenderRim.rgb, uWarmGlow.rgb, half(0.42)) * half(rippleWave * 0.24);

        // A 与 B 交叠新月区：柔润品红-珊瑚紫光学透辉
        float overlapCrescent = hitA.z * hitB.z * (1.0 - abs(f1B - 0.50) * 1.45);
        glassB += mix(uVioletCore.rgb, uWarmCore.rgb, half(0.44)) * half(clamp(overlapCrescent, 0.0, 1.0) * 0.22);

        col = mix(col, glassB, half(hitB.z * 0.95));
    }

    // ---- 透镜 C（前层宽幅环抱光学穹镜，完整框住字标，边缘微色散不切笔画） ----
    float breathScale = 1.0 + 0.020 * breath01;
    float3 cC = float3(-0.06, 0.02, 0.30);
    float3 invC = float3(1.0 / (1.42 * breathScale), 1.0 / (1.10 * breathScale), 1.0 / 0.72);
    float cRC = cos(-0.16);
    float sRC = sin(-0.16);
    float4 hitC = intersectEllipsoid(ro, rd, cC, invC, cRC, sRC, 1.0, 0.0, 0.068);
    half3 transC = half3(1.0);
    if (hitC.z > 0.001) {
        float tHitC = hitC.x > 0.0 ? hitC.x : 0.0;
        float thickC = max(hitC.y - tHitC, 0.0);
        float3 nC = ellipsoidNormal(ro, rd, tHitC, cC, invC, cRC, sRC, 1.0, 0.0);
        float ndvC = clamp(dot(viewDir, nC), 0.0, 1.0);
        float fresC = schlickFresnel(ndvC);
        float f1C = clamp(1.0 - ndvC, 0.0, 1.0);

        float3 rR = safeRefract(rd, nC, 1.0 / 1.46);
        float3 rG = safeRefract(rd, nC, 1.0 / 1.485);
        float3 rB = safeRefract(rd, nC, 1.0 / 1.515);
        half3 refrC = half3(
            sampleBackdrop(rR, timeSec).r,
            sampleBackdrop(rG, timeSec).g,
            sampleBackdrop(rB, timeSec).b
        );
        // 广角穹镜高度通透，仅在外缘产生微弱 Snell 色散与冷紫菲涅尔，字标带额外柔和退让
        float rimFadeC = 0.24 + 0.76 * glyphClear;
        transC = half3(0.95, 0.94, 0.98);
        float dispBand = safePow(f1C, 2.8) * rimFadeC;
        half3 glassC = mix(col * transC, refrC, half(0.08 + dispBand * 0.20));
        half3 chromaEdge = half3(
            half(clamp(float(uWarmGlow.r) * f1C * 0.72, 0.0, 1.0)),
            half(clamp(float(uLavenderRim.g) * f1C * 0.68, 0.0, 1.0)),
            half(clamp(float(uVioletCore.b) * f1C * 0.98, 0.0, 1.0))
        );
        glassC += chromaEdge * half(dispBand * 0.30);
        half3 rimC = mix(uLavenderRim.rgb, half3(0.98, 0.97, 1.0), half(0.58));
        glassC += rimC * half((fresC * 0.30 + safePow(f1C, 3.8) * 0.18) * rimFadeC);
        glassC += half3(0.96, 0.95, 1.0) * half(spec16(nC, keyLight, viewDir) * 0.18 * rimFadeC);
        glassC += uWarmGlow.rgb * half(spec16(nC, warmLight, viewDir) * 0.12 * rimFadeC);
        glassC += uLavenderRim.rgb * half(rippleWave * 0.22 + exp(-thickC * 1.8) * 0.015);

        col = mix(col, glassC, half(hitC.z * (0.14 + f1C * 0.36 * rimFadeC)));
    }

    // =========================================================================
    // 3. 两条微倾丝光轨道环（Ray-Plane 解析求交 + 真实前后透射遮挡 + 字标带柔和避让）
    // =========================================================================
    float ringGlyphMask = 0.08 + 0.92 * glyphClear;

    // 轨道 1：主暖金-薰衣草宽幅斜环（优雅环抱托起字标）
    float3 r1U = float3(0.9135, -0.4067, 0.0);
    float3 r1V = float3(0.1474, 0.3310, 0.9320);
    float3 r1N = safeNorm3(float3(-0.3791, -0.8514, 0.3624));
    float4 ring1 = evalOrbitRing(ro, rd, float3(0.0, 0.04, -0.06), r1U, r1V, r1N, 1.68, 0.018, 11.5);
    if (ring1.y > 0.002) {
        float wave1 = 0.5 + 0.5 * sin(ring1.z - timeSec * 1.10);
        float w1_2 = wave1 * wave1;
        float comet1 = w1_2 * w1_2 * w1_2 * w1_2;
        float warmArc = 0.5 + 0.5 * sin(ring1.z + 0.65);
        half3 r1Col = mix(uLavenderRim.rgb, uWarmGlow.rgb, half(warmArc * 0.72));
        r1Col = mix(r1Col, half3(1.0, 0.97, 0.92), half(comet1 * 0.68));

        half3 occl1 = half3(1.0);
        if (hitA.w > 0.5 && ring1.x > max(hitA.x, 0.0)) {
            occl1 *= mix(half3(1.0), transA * half(0.45), half(hitA.z));
        }
        if (hitB.w > 0.5 && ring1.x > max(hitB.x, 0.0)) {
            occl1 *= mix(half3(1.0), transB * half(0.56), half(hitB.z));
        }
        if (hitC.w > 0.5 && ring1.x > max(hitC.x, 0.0)) {
            occl1 *= mix(half3(1.0), transC * half(0.88), half(hitC.z));
        }
        float boost1 = (0.28 + comet1 * 0.52) * (1.0 + rippleWave * 1.25) * ringGlyphMask;
        col += r1Col * occl1 * half(clamp(ring1.y * boost1, 0.0, 0.64));
    }

    // 轨道 2：次冷白-幻紫反向轻盈细环（外围交织层次）
    float3 r2U = float3(0.8678, 0.4969, 0.0);
    float3 r2V = float3(-0.2342, 0.4090, 0.8820);
    float3 r2N = safeNorm3(float3(0.4383, -0.7654, 0.4713));
    float4 ring2 = evalOrbitRing(ro, rd, float3(-0.02, 0.06, -0.06), r2U, r2V, r2N, 1.44, 0.013, 14.5);
    if (ring2.y > 0.002) {
        float wave2 = 0.5 + 0.5 * sin(-ring2.z - timeSec * 0.85 + 2.1);
        float w2_2 = wave2 * wave2;
        float comet2 = w2_2 * w2_2 * w2_2 * w2_2;
        half3 r2Col = mix(uLavenderRim.rgb, half3(0.96, 0.95, 1.0), half(0.46 + comet2 * 0.42));
        r2Col = mix(r2Col, uWarmGlow.rgb, half(comet2 * 0.22));

        half3 occl2 = half3(1.0);
        if (hitA.w > 0.5 && ring2.x > max(hitA.x, 0.0)) {
            occl2 *= mix(half3(1.0), transA * half(0.42), half(hitA.z));
        }
        if (hitB.w > 0.5 && ring2.x > max(hitB.x, 0.0)) {
            occl2 *= mix(half3(1.0), transB * half(0.54), half(hitB.z));
        }
        if (hitC.w > 0.5 && ring2.x > max(hitC.x, 0.0)) {
            occl2 *= mix(half3(1.0), transC * half(0.90), half(hitC.z));
        }
        float boost2 = (0.20 + comet2 * 0.40) * (1.0 + rippleWave * 1.15) * ringGlyphMask;
        col += r2Col * occl2 * half(clamp(ring2.y * boost2, 0.0, 0.48));
    }

    // =========================================================================
    // 4. 字标纯净护航 + 轻触余辉 + 电影感高光滚降（彻底消除霓虹过曝与双层胶囊重影）
    // =========================================================================
    float dText = length((uv - float2(0.5, 0.44)) * float2(1.10, 1.95));
    float textShield = clamp(1.0 - dText / 0.56, 0.0, 1.0);
    col = mix(col, col * half(0.88) + uSpaceTop.rgb * half(0.10), half(textShield * textShield * 0.28));

    // 轻触光波柔和泛光环
    col += mix(uLavenderRim.rgb, uWarmGlow.rgb, half(0.45)) * half(rippleWave * 0.18);

    // C1 连续高光软滚降（保持暗部午夜深邃与暖橙/幻紫丝绒饱和度，零发白破边）
    half3 overCol = max(col - half3(0.76), half3(0.0));
    col = min(col, half3(0.76)) + overCol / (overCol + half3(0.24)) * half3(0.24);

    // 极克制的边缘暗角与顶部 1.5px 冷紫微棱光
    float2 edgeDist = abs(uv - float2(0.5)) * 2.0;
    float vig = edgeDist.x * edgeDist.x * 0.08 + edgeDist.y * edgeDist.y * 0.10;
    col *= half(1.0 - clamp(vig, 0.0, 0.16));
    float topSheen = exp(-max(fragCoord.y, 0.0) / 3.0);
    col += uLavenderRim.rgb * half(topSheen * 0.11);

    // 5. IGN 抖动压制深紫渐变 8-bit 色带
    float grain = (ignNoise(fragCoord) - 0.5) * (1.8 / 255.0);
    col += half3(half(grain));

    // 6. 严格预乘 Alpha 输出（卡片内区不透明，外圆角交由 Compose 硬件 clip AA）
    return half4(clamp(col, half3(0.0), half3(1.0)), half(1.0));
}
"""

// =========================================================================
// API 33+ AGSL 隔离后端（防 API 26–32 VerifyError + 节点独占 RuntimeShader + Paint）
// =========================================================================
private interface OrbitAgslDrawer {
    fun draw(
        nativeCanvas: AndroidCanvas,
        width: Float,
        height: Float,
        timeSec: Float,
        yawRad: Float,
        pitchRad: Float,
        breath01: Float,
        parallaxX: Float,
        parallaxY: Float,
        rippleProgress: Float,
        rippleStrength: Float,
        rippleOriginX: Float,
        rippleOriginY: Float
    )
}

private object OrbitAgslRuntimeSupport {
    fun createDrawer(): OrbitAgslDrawer? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            AboutOrbitAgslBackend.createDrawer()
        } else {
            null
        }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private object AboutOrbitAgslBackend {
    fun createDrawer(): OrbitAgslDrawer? = runCatching {
        val shader = RuntimeShader(ABOUT_ORBIT_3D_HERO_AGSL)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        object : OrbitAgslDrawer {
            override fun draw(
                nativeCanvas: AndroidCanvas,
                width: Float,
                height: Float,
                timeSec: Float,
                yawRad: Float,
                pitchRad: Float,
                breath01: Float,
                parallaxX: Float,
                parallaxY: Float,
                rippleProgress: Float,
                rippleStrength: Float,
                rippleOriginX: Float,
                rippleOriginY: Float
            ) {
                shader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
                shader.setFloatUniform("uViewParams", timeSec, yawRad, pitchRad, breath01)
                shader.setFloatUniform(
                    "uParallaxRipple",
                    parallaxX.coerceIn(-1f, 1f),
                    parallaxY.coerceIn(-1f, 1f),
                    rippleProgress.coerceIn(0f, 1f),
                    rippleStrength.coerceIn(0f, 1f)
                )
                shader.setFloatUniform(
                    "uRippleOrigin",
                    rippleOriginX.coerceIn(0f, 1f),
                    rippleOriginY.coerceIn(0f, 1f)
                )
                shader.setColorUniform("uSpaceTop", OrbitSpaceTopArgb)
                shader.setColorUniform("uSpaceMid", OrbitSpaceMidArgb)
                shader.setColorUniform("uSpaceDeep", OrbitSpaceDeepArgb)
                shader.setColorUniform("uWarmCore", OrbitWarmCoreArgb)
                shader.setColorUniform("uWarmGlow", OrbitWarmGlowArgb)
                shader.setColorUniform("uVioletCore", OrbitVioletCoreArgb)
                shader.setColorUniform("uLavenderRim", OrbitLavenderRimArgb)
                // R3：每次绘制显式重绑独占 shader 与 nativeCanvas.drawRect，绕开 ShaderBrush 刷新陷阱
                paint.shader = shader
                nativeCanvas.drawRect(0f, 0f, width, height, paint)
            }
        }
    }.getOrNull()
}

// =========================================================================
// Draw 阶段零重组动画状态容器
// =========================================================================
private class OrbitHeroMotionState {
    var timeSec by mutableFloatStateOf(0f)
    var dragYaw by mutableFloatStateOf(0f)
    var dragPitch by mutableFloatStateOf(0f)
    var parallaxX by mutableFloatStateOf(0f)
    var parallaxY by mutableFloatStateOf(0f)
    var targetParallaxX: Float = 0f
    var targetParallaxY: Float = 0f

    var rippleProgress by mutableFloatStateOf(1f)
    var rippleStrength by mutableFloatStateOf(0f)
    var rippleOriginX by mutableFloatStateOf(0.5f)
    var rippleOriginY by mutableFloatStateOf(0.44f)

    // 布局测量缓存与协程引用（非快照字段，更新零重组）
    var heroWidthPx: Float = 1f
    var heroHeightPx: Float = 1f
    var reboundJob: Job? = null
    var rippleJob: Job? = null

    // 复用的回弹/光波动画器
    val yawRebound = Animatable(0f)
    val pitchRebound = Animatable(0f)
    val rippleAnim = Animatable(1f)
}

/**
 * 「关于课轨」ColorOS 17 级 3D 光学玻璃轨道雕塑 Hero 组件：
 * - API 33+ 走单 Pass 闭式解析 AGSL（Ray-Ellipsoid 三层交叠折射透镜 + Snell 色散 + Schlick Fresnel +
 *   双微倾发光轨道环真实前后遮挡 + 字标带纯净避让 + 电影感高光滚降 + IGN 抗色带）；
 * - API 26–32 及异常环境自动回退至同交互驱动的 Compose Canvas 多层光学渐变 + 前后半环拆分绘制 + 噪点瓦片；
 * - 独立于应用主题配色与字体（固定使用 `ClassTrackGrotesk`），确保品牌雕塑在任意主题下均呈现旗舰质感；
 * - 双闸门启停（开关 + 视口相交 + Lifecycle RESUMED）与传感器低通视差，后台/滑出即零耗电；
 * - 水平拖拽阻尼回弹且绝不抢占外层 `verticalScroll`；`otaPillContent` 独立位于手势层之上。
 */
@Composable
fun AboutOrbit3DHero(
    versionName: String,
    modifier: Modifier = Modifier,
    title: String = "课轨 ClassTrack",
    cornerRadius: Dp = 28.dp,
    isAnimationEnabled: Boolean = true,
    isVisibleInViewport: Boolean = true,
    onHeroTap: () -> Unit = {},
    otaPillContent: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val latestOnHeroTap by rememberUpdatedState(onHeroTap)
    val latestIsAnimationEnabled by rememberUpdatedState(isAnimationEnabled)

    val motion = remember { OrbitHeroMotionState() }
    val agslDrawer = remember { OrbitAgslRuntimeSupport.createDrawer() }
    val grainBrush = remember(agslDrawer) {
        if (agslDrawer == null) LiquidGrainCache.grainBrush else null
    }

    // 生命周期闸门（仅 ON_RESUME 时允许帧时钟与传感器运行）
    var isLifecycleResumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isLifecycleResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isLifecycleResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 视口可见闸门（检测组件 bounds 是否与窗口相交）
    var isOnScreen by remember { mutableStateOf(true) }
    val isActive = isAnimationEnabled && isVisibleInViewport && isLifecycleResumed && isOnScreen

    // 120Hz Draw 阶段帧时钟（dt 夹紧 [0, 0.05s]，退出/滑出立即取消协程零耗电）
    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) {
                    0.016f
                } else {
                    ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                }
                lastNanos = frameNanos
                motion.timeSec += dt
                // 帧率无关指数低通平滑传感器视差
                val smooth = 1f - exp(-dt * 7.5f)
                motion.parallaxX += (motion.targetParallaxX - motion.parallaxX) * smooth
                motion.parallaxY += (motion.targetParallaxY - motion.parallaxY) * smooth
            }
        }
    }

    // 传感器低通视差：ROTATION_VECTOR -> GRAVITY -> ACCELEROMETER -> 静默零
    DisposableEffect(isActive, context, view) {
        if (!isActive) {
            motion.targetParallaxX = 0f
            motion.targetParallaxY = 0f
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val activeSensor = rotationSensor ?: gravitySensor ?: accelSensor
        if (sensorManager == null || activeSensor == null) {
            motion.targetParallaxX = 0f
            motion.targetParallaxY = 0f
            return@DisposableEffect onDispose {}
        }

        val rotMatrix = FloatArray(9)
        var hasBaseline = false
        var baseX = 0f
        var baseY = 0f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rawGx: Float
                val rawGy: Float
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        // 从旋转矩阵直接提取屏幕坐标系重力投影，零万向节死锁与 ±π 跳变
                        rawGx = rotMatrix[6]
                        rawGy = rotMatrix[7]
                    }
                    Sensor.TYPE_GRAVITY, Sensor.TYPE_ACCELEROMETER -> {
                        rawGx = (event.values.getOrNull(0) ?: 0f) / 9.81f
                        rawGy = (event.values.getOrNull(1) ?: 0f) / 9.81f
                    }
                    else -> return
                }

                // 适配横竖屏显示方向
                val displayRot = view.display?.rotation ?: Surface.ROTATION_0
                val orientedX: Float
                val orientedY: Float
                when (displayRot) {
                    Surface.ROTATION_90 -> {
                        orientedX = -rawGy
                        orientedY = rawGx
                    }
                    Surface.ROTATION_180 -> {
                        orientedX = -rawGx
                        orientedY = -rawGy
                    }
                    Surface.ROTATION_270 -> {
                        orientedX = rawGy
                        orientedY = -rawGx
                    }
                    else -> {
                        orientedX = rawGx
                        orientedY = rawGy
                    }
                }

                if (!hasBaseline) {
                    baseX = orientedX
                    baseY = orientedY
                    hasBaseline = true
                } else {
                    // 极慢漂移自适应平放/斜握姿势
                    baseX += (orientedX - baseX) * 0.008f
                    baseY += (orientedY - baseY) * 0.008f
                }

                motion.targetParallaxX = ((orientedX - baseX) * 2.1f).coerceIn(-1f, 1f)
                motion.targetParallaxY = ((orientedY - baseY) * 2.1f).coerceIn(-1f, 1f)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        runCatching {
            sensorManager.registerListener(listener, activeSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            runCatching { sensorManager.unregisterListener(listener) }
        }
    }

    // 复用回弹/光波协程引用，避免手势打断时产生跳变或堆积
    fun launchRebound() {
        motion.reboundJob?.cancel()
        val startYaw = motion.dragYaw
        val startPitch = motion.dragPitch
        motion.reboundJob = coroutineScope.launch {
            launch {
                motion.yawRebound.snapTo(startYaw)
                motion.yawRebound.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.58f, stiffness = 240f)
                ) {
                    motion.dragYaw = value
                }
            }
            launch {
                motion.pitchRebound.snapTo(startPitch)
                motion.pitchRebound.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = 240f)
                ) {
                    motion.dragPitch = value
                }
            }
        }
    }

    fun triggerRipple(originPx: Offset) {
        if (!latestIsAnimationEnabled) return
        motion.rippleOriginX = (originPx.x / motion.heroWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        motion.rippleOriginY = (originPx.y / motion.heroHeightPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        motion.rippleStrength = 1f
        motion.rippleJob?.cancel()
        motion.rippleJob = coroutineScope.launch {
            motion.rippleAnim.snapTo(0f)
            motion.rippleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950)
            ) {
                motion.rippleProgress = value
            }
            motion.rippleStrength = 0f
        }
    }

    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val fallbackPaths = remember { OrbitFallbackScratch() }

    BoxWithConstraints(
        modifier = modifier
            .onGloballyPositioned { coords ->
                if (!coords.isAttached) {
                    isOnScreen = false
                    return@onGloballyPositioned
                }
                motion.heroWidthPx = coords.size.width.toFloat().coerceAtLeast(1f)
                motion.heroHeightPx = coords.size.height.toFloat().coerceAtLeast(1f)

                val rootCoords = coords.findRootCoordinates()
                val winBounds = coords.boundsInWindow()
                val rootRect = Rect(
                    left = 0f,
                    top = 0f,
                    right = rootCoords.size.width.toFloat(),
                    bottom = rootCoords.size.height.toFloat()
                )
                isOnScreen = winBounds.width > 1f &&
                    winBounds.height > 1f &&
                    winBounds.overlaps(rootRect)
            }
            .clip(shape)
    ) {
        // 窄屏字标等比防护，确保 360dp 屏幕及大字号下仍单行舒展不折行
        val widthDp = maxWidth
        val titleFontSp = when {
            widthDp < 300.dp -> 26.sp
            widthDp < 340.dp -> 28.sp
            else -> 30.sp
        }
        val titleLineHeightSp = when {
            widthDp < 300.dp -> 31.sp
            widthDp < 340.dp -> 33.sp
            else -> 36.sp
        }
        val versionFontSp = if (widthDp < 300.dp) 17.5.sp else 19.sp
        val versionLineHeightSp = if (widthDp < 300.dp) 22.sp else 24.sp
        val heroShadowRadiusPx = with(density) { 12.dp.toPx() }

        // 1. 底层 3D 光学玻璃渲染与手势层（与上层 otaPillContent 严格兄弟分离，零点击冲突）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val touchSlop = viewConfiguration.touchSlop
                        var totalDx = 0f
                        var totalDy = 0f
                        var lockedHorizontal = false
                        var startYaw = motion.dragYaw
                        var startPitch = motion.dragPitch
                        var dragged = false

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                    ?: break

                                if (!change.pressed) {
                                    if (!lockedHorizontal && hypot(totalDx, totalDy) < touchSlop) {
                                        triggerRipple(down.position)
                                        latestOnHeroTap()
                                    } else if (lockedHorizontal) {
                                        launchRebound()
                                    }
                                    break
                                }

                                if (!lockedHorizontal && change.isConsumed) {
                                    break
                                }

                                val dx = change.position.x - change.previousPosition.x
                                val dy = change.position.y - change.previousPosition.y
                                totalDx += dx
                                totalDy += dy

                                if (!lockedHorizontal) {
                                    if (abs(totalDx) > touchSlop || abs(totalDy) > touchSlop) {
                                        if (abs(totalDy) >= abs(totalDx) * 1.05f) {
                                            // 纵向滑动完全不消费事件，丝滑让渡给外层 verticalScroll
                                            return@awaitEachGesture
                                        }
                                        if (abs(totalDx) > abs(totalDy) * 1.05f) {
                                            lockedHorizontal = true
                                            dragged = true
                                            motion.reboundJob?.cancel()
                                            startYaw = motion.dragYaw
                                            startPitch = motion.dragPitch
                                            change.consume()
                                        }
                                    }
                                } else {
                                    change.consume()
                                }

                                if (lockedHorizontal) {
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val rawYaw = startYaw + (totalDx / w) * 1.65f
                                    // 软阻尼夹紧至 ±0.85 rad，手感厚重顺滑无硬撞墙
                                    val clampedYaw = (rawYaw / (1f + abs(rawYaw) * 0.42f))
                                        .coerceIn(-0.85f, 0.85f)
                                    val rawPitch = startPitch + (-totalDy / h) * 0.45f + clampedYaw * 0.08f
                                    motion.dragYaw = clampedYaw
                                    motion.dragPitch = rawPitch.coerceIn(-0.28f, 0.28f)
                                }
                            }
                        } catch (e: CancellationException) {
                            if (dragged) {
                                launchRebound()
                            }
                            throw e
                        }
                    }
                }
                .drawWithCache {
                    onDrawBehind {
                        if (size.width <= 1f || size.height <= 1f) return@onDrawBehind
                        // Draw 阶段读取全部动画状态，120Hz 旋转/呼吸/视差零重组
                        val t = motion.timeSec
                        val breath = 0.5f + 0.5f * sin(t * 0.85f)
                        if (agslDrawer != null) {
                            drawIntoCanvas { canvas ->
                                agslDrawer.draw(
                                    nativeCanvas = canvas.nativeCanvas,
                                    width = size.width,
                                    height = size.height,
                                    timeSec = t,
                                    yawRad = motion.dragYaw,
                                    pitchRad = motion.dragPitch,
                                    breath01 = breath,
                                    parallaxX = motion.parallaxX,
                                    parallaxY = motion.parallaxY,
                                    rippleProgress = motion.rippleProgress,
                                    rippleStrength = motion.rippleStrength,
                                    rippleOriginX = motion.rippleOriginX,
                                    rippleOriginY = motion.rippleOriginY
                                )
                            }
                        } else {
                            drawOrbitFallbackScene(
                                timeSec = t,
                                yawRad = motion.dragYaw,
                                pitchRad = motion.dragPitch,
                                breath01 = breath,
                                parallaxX = motion.parallaxX,
                                parallaxY = motion.parallaxY,
                                rippleProgress = motion.rippleProgress,
                                rippleStrength = motion.rippleStrength,
                                rippleOriginX = motion.rippleOriginX,
                                rippleOriginY = motion.rippleOriginY,
                                scratch = fallbackPaths,
                                grainBrush = grainBrush
                            )
                        }
                    }
                }
        )

        // 2. 居中字标与版本号（独立固定 ClassTrackGrotesk，柔和暗影防眩光）
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                color = Color(0xF8FFFFFF),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = ClassTrackGrotesk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = titleFontSp,
                    lineHeight = titleLineHeightSp,
                    letterSpacing = (-0.2).sp,
                    platformStyle = OpticalPlatformTextStyle,
                    lineHeightStyle = OpticalLineHeightStyle,
                    shadow = Shadow(
                        color = Color(0x5A0A081E),
                        offset = Offset(0f, 3f),
                        blurRadius = heroShadowRadiusPx
                    )
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = versionName,
                color = Color(0xEBFFFFFF),
                maxLines = 1,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = ClassTrackGrotesk,
                    fontWeight = FontWeight.Medium,
                    fontSize = versionFontSp,
                    lineHeight = versionLineHeightSp,
                    letterSpacing = 0.6.sp,
                    platformStyle = OpticalPlatformTextStyle,
                    lineHeightStyle = OpticalLineHeightStyle,
                    shadow = Shadow(
                        color = Color(0x4D0A081E),
                        offset = Offset(0f, 2f),
                        blurRadius = heroShadowRadiusPx * 0.7f
                    )
                ).tabular()
            )
        }

        // 3. 底部居中 OTA 状态磨砂胶囊槽位（置于 pointerInput 上层兄弟 Box，单一清透胶囊贴合 3D 玻璃曲面）
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp, start = 20.dp, end = 20.dp),
            content = otaPillContent
        )
    }
}

// =========================================================================
// API 26–32 高品质 Compose Canvas 光学回退引擎（零帧内分配 + 前后半环真实遮挡）
// =========================================================================
private class OrbitFallbackScratch {
    val shadowPath = Path()
    val backRing1 = Path()
    val frontRing1 = Path()
    val backRing2 = Path()
    val frontRing2 = Path()
}

private fun DrawScope.drawOrbitFallbackScene(
    timeSec: Float,
    yawRad: Float,
    pitchRad: Float,
    breath01: Float,
    parallaxX: Float,
    parallaxY: Float,
    rippleProgress: Float,
    rippleStrength: Float,
    rippleOriginX: Float,
    rippleOriginY: Float,
    scratch: OrbitFallbackScratch,
    grainBrush: Brush?
) {
    val w = size.width
    val h = size.height
    val minDim = min(w, h)
    val shiftX = (yawRad * 0.42f + parallaxX * 0.22f) * minDim * 0.28f
    val shiftY = (pitchRad * 0.35f + parallaxY * 0.18f) * minDim * 0.22f

    // 1. 午夜靛紫三段纵向空间基底
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to OrbitSpaceTop,
            0.46f to OrbitSpaceMid,
            1.0f to OrbitSpaceDeep
        )
    )

    // 2. 失焦 bokeh 光弧（随视差反向微移）
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(OrbitVioletCore.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(w * 0.84f - shiftX * 0.25f, h * 0.22f - shiftY * 0.20f),
            radius = minDim * 0.72f
        ),
        radius = minDim * 0.72f,
        center = Offset(w * 0.84f - shiftX * 0.25f, h * 0.22f - shiftY * 0.20f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(OrbitWarmCore.copy(alpha = 0.32f), Color.Transparent),
            center = Offset(w * 0.18f - shiftX * 0.30f, h * 0.88f - shiftY * 0.25f),
            radius = minDim * 0.62f
        ),
        radius = minDim * 0.62f,
        center = Offset(w * 0.18f - shiftX * 0.30f, h * 0.88f - shiftY * 0.25f)
    )

    // 3. 对角深靛黑负空间折带（衬托前景暖橙与幻紫交叠弧）
    scratch.shadowPath.apply {
        reset()
        moveTo(0f, h * 0.44f)
        lineTo(w * 0.82f, h * 0.78f)
        lineTo(w * 0.82f, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = scratch.shadowPath,
        brush = Brush.linearGradient(
            colors = listOf(OrbitSpaceDeep.copy(alpha = 0.86f), OrbitSpaceDeep.copy(alpha = 0.28f)),
            start = Offset(0f, h * 0.56f),
            end = Offset(w * 0.78f, h * 0.82f)
        )
    )

    val center = Offset(w * 0.5f + shiftX * 0.15f, h * 0.48f + shiftY * 0.15f)
    val tilt1Deg = -23f + yawRad * 8f
    val tilt2Deg = 29f + yawRad * 6f

    // 4. 后半轨道环（位于透镜后方，柔和环抱不割裂字标）
    val r1XWide = minDim * 0.49f
    val r1YWide = minDim * (0.18f + pitchRad * 0.04f).coerceIn(0.10f, 0.28f)
    val r2XWide = minDim * 0.43f
    val r2YWide = minDim * (0.15f - pitchRad * 0.03f).coerceIn(0.08f, 0.24f)
    buildSplitOrbitPaths(center, r1XWide, r1YWide, scratch.backRing1, scratch.frontRing1)
    buildSplitOrbitPaths(center, r2XWide, r2YWide, scratch.backRing2, scratch.frontRing2)

    rotate(degrees = tilt1Deg, pivot = center) {
        drawPath(
            path = scratch.backRing1,
            color = OrbitLavenderRim.copy(alpha = 0.22f),
            style = Stroke(width = minDim * 0.007f, cap = StrokeCap.Round)
        )
    }
    rotate(degrees = tilt2Deg, pivot = center) {
        drawPath(
            path = scratch.backRing2,
            color = OrbitLavenderRim.copy(alpha = 0.16f),
            style = Stroke(width = minDim * 0.005f, cap = StrokeCap.Round)
        )
    }

    // 5. 后层大幅暖琥珀穹顶（左下饱满升起，托起底部单一磨砂胶囊）
    val amberCenter = Offset(w * 0.38f + shiftX * 0.28f, h * 0.96f + shiftY * 0.20f - breath01 * minDim * 0.015f)
    val amberW = minDim * 1.12f
    val amberH = minDim * 0.74f
    rotate(degrees = -12f, pivot = amberCenter) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFD3A0), OrbitWarmGlow, OrbitWarmCore, Color(0xFFF25216).copy(alpha = 0f)),
                center = Offset(amberCenter.x - amberW * 0.02f, amberCenter.y - amberH * 0.34f),
                radius = amberW * 0.58f
            ),
            topLeft = Offset(amberCenter.x - amberW * 0.5f, amberCenter.y - amberH * 0.5f),
            size = Size(amberW, amberH)
        )
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.30f), Color.Transparent),
                startY = amberCenter.y - amberH * 0.5f,
                endY = amberCenter.y - amberH * 0.12f
            ),
            topLeft = Offset(amberCenter.x - amberW * 0.5f, amberCenter.y - amberH * 0.5f),
            size = Size(amberW, amberH),
            style = Stroke(width = minDim * 0.0035f)
        )
    }

    // 6. 中层丝绒幻紫半透大穹顶（斜跨中央至右上，下腹饱含暖橙透紫新月）
    val violetCenter = Offset(w * 0.65f + shiftX * 0.44f, h * 0.47f + shiftY * 0.30f - breath01 * minDim * 0.012f)
    val violetW = minDim * 1.16f
    val violetH = minDim * 0.66f
    rotate(degrees = -22f, pivot = violetCenter) {
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(
                    OrbitSpaceMid.copy(alpha = 0.68f),
                    OrbitVioletCore.copy(alpha = 0.46f),
                    OrbitWarmCore.copy(alpha = 0.88f)
                ),
                startY = violetCenter.y - violetH * 0.5f,
                endY = violetCenter.y + violetH * 0.5f
            ),
            topLeft = Offset(violetCenter.x - violetW * 0.5f, violetCenter.y - violetH * 0.5f),
            size = Size(violetW, violetH)
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(OrbitWarmCore.copy(alpha = 0.44f), Color.Transparent),
                center = Offset(violetCenter.x + violetW * 0.06f, violetCenter.y + violetH * 0.38f),
                radius = violetW * 0.44f
            ),
            topLeft = Offset(violetCenter.x - violetW * 0.5f, violetCenter.y - violetH * 0.5f),
            size = Size(violetW, violetH),
            blendMode = BlendMode.Screen
        )
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.34f),
                    OrbitLavenderRim.copy(alpha = 0.16f),
                    OrbitWarmGlow.copy(alpha = 0.36f)
                ),
                startY = violetCenter.y - violetH * 0.5f,
                endY = violetCenter.y + violetH * 0.5f
            ),
            topLeft = Offset(violetCenter.x - violetW * 0.5f, violetCenter.y - violetH * 0.5f),
            size = Size(violetW, violetH),
            style = Stroke(width = minDim * 0.0038f)
        )
    }

    // 7. 前层宽幅环抱光学穹镜（完整框住字标，边缘轻柔绝不割裂文字）
    val coreCenter = Offset(w * 0.48f + shiftX * 0.72f, h * 0.46f + shiftY * 0.54f)
    val coreW = minDim * (0.86f + breath01 * 0.014f)
    val coreH = minDim * (0.66f + breath01 * 0.010f)
    rotate(degrees = 9f, pivot = coreCenter) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    OrbitLavenderRim.copy(alpha = 0.06f),
                    OrbitVioletCore.copy(alpha = 0.12f)
                ),
                center = coreCenter,
                radius = coreW * 0.52f
            ),
            topLeft = Offset(coreCenter.x - coreW * 0.5f, coreCenter.y - coreH * 0.5f),
            size = Size(coreW, coreH)
        )
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.24f),
                    OrbitLavenderRim.copy(alpha = 0.08f),
                    OrbitWarmGlow.copy(alpha = 0.16f)
                ),
                start = Offset(coreCenter.x - coreW * 0.5f, coreCenter.y - coreH * 0.5f),
                end = Offset(coreCenter.x + coreW * 0.5f, coreCenter.y + coreH * 0.5f)
            ),
            topLeft = Offset(coreCenter.x - coreW * 0.5f, coreCenter.y - coreH * 0.5f),
            size = Size(coreW, coreH),
            style = Stroke(width = minDim * 0.0032f)
        )
    }

    // 8. 前半轨道环 + 行波流光亮点（宽幅环抱托起字标）
    val waveAngle1 = timeSec * 1.10f
    val comet1X = cos(waveAngle1) * r1XWide
    val comet1Y = sin(waveAngle1).coerceAtLeast(0f) * r1YWide
    rotate(degrees = tilt1Deg, pivot = center) {
        drawPath(
            path = scratch.frontRing1,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    OrbitLavenderRim.copy(alpha = 0.48f),
                    OrbitWarmGlow.copy(alpha = 0.64f),
                    Color.White.copy(alpha = 0.50f)
                ),
                startX = center.x - r1XWide,
                endX = center.x + r1XWide
            ),
            style = Stroke(width = minDim * 0.007f, cap = StrokeCap.Round)
        )
        if (sin(waveAngle1) > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.72f), OrbitWarmGlow.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(center.x + comet1X, center.y + comet1Y),
                    radius = minDim * 0.048f
                ),
                radius = minDim * 0.048f,
                center = Offset(center.x + comet1X, center.y + comet1Y),
                blendMode = BlendMode.Screen
            )
        }
    }
    rotate(degrees = tilt2Deg, pivot = center) {
        drawPath(
            path = scratch.frontRing2,
            color = Color.White.copy(alpha = 0.30f),
            style = Stroke(width = minDim * 0.0045f, cap = StrokeCap.Round)
        )
    }

    // 9. 轻触光学涟漪环
    if (rippleStrength > 0.01f && rippleProgress < 0.999f) {
        val ripCenter = Offset(w * rippleOriginX, h * rippleOriginY)
        val ripRadius = minDim * (0.06f + rippleProgress * 0.95f)
        val ripAlpha = ((1f - rippleProgress) * (1f - rippleProgress) * rippleStrength * 0.55f).coerceIn(0f, 1f)
        drawCircle(
            color = OrbitLavenderRim.copy(alpha = ripAlpha),
            radius = ripRadius,
            center = ripCenter,
            style = Stroke(width = minDim * 0.016f)
        )
    }

    // 10. 复用 LiquidGrainCache 128×128 瓦片微颗粒压制色带（0 额外内存分配）
    if (grainBrush != null) {
        drawRect(brush = grainBrush, alpha = 0.032f)
    }
}

private fun buildSplitOrbitPaths(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    backPath: Path,
    frontPath: Path
) {
    backPath.reset()
    frontPath.reset()
    val steps = 36
    // 后半环：π -> 2π（上半椭圆）
    for (i in 0..steps) {
        val angle = PI + (PI * i / steps)
        val x = center.x + (cos(angle) * radiusX).toFloat()
        val y = center.y + (sin(angle) * radiusY).toFloat()
        if (i == 0) backPath.moveTo(x, y) else backPath.lineTo(x, y)
    }
    // 前半环：0 -> π（下半椭圆）
    for (i in 0..steps) {
        val angle = PI * i / steps
        val x = center.x + (cos(angle) * radiusX).toFloat()
        val y = center.y + (sin(angle) * radiusY).toFloat()
        if (i == 0) frontPath.moveTo(x, y) else frontPath.lineTo(x, y)
    }
}
