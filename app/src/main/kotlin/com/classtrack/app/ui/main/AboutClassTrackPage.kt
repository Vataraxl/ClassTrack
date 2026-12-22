package com.classtrack.app.ui.main

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.classtrack.app.data.model.BannerMessageType
import com.classtrack.app.data.model.LyricQuote
import com.classtrack.app.system.AppUpdateManager
import com.classtrack.app.system.AppUpdateState
import com.classtrack.app.ui.theme.AnimatedChevronIcon
import com.classtrack.app.ui.theme.ClassTrackChevronIcon
import com.classtrack.app.ui.theme.ClassTrackGrotesk
import com.classtrack.app.ui.theme.ClassTrackMono
import com.classtrack.app.ui.theme.ClassTrackSans
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.OpticalLineHeightStyle
import com.classtrack.app.ui.theme.OpticalPlatformTextStyle
import com.classtrack.app.ui.theme.pressScaleClickable
import com.classtrack.app.ui.theme.tabular
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 独立双色板（对标 ColorOS 17 清透层级）：
 * 仅随系统深浅色切换，完全脱离外层音乐人主题色板与极光背景。
 */
@Immutable
private data class AboutPalette(
    val isDark: Boolean,
    val canvasBg: Color,
    val stickyBarBg: Color,
    val cardSurface: Color,
    val recessedSurface: Color,
    val backButtonBg: Color,
    val divider: Color,
    val cardShadowAmbient: Color,
    val cardShadowSpot: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accentPrimary: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val success: Color,
    val error: Color
)

private val AboutLightPalette = AboutPalette(
    isDark = false,
    canvasBg = Color(0xFFF5F6F8),
    stickyBarBg = Color(0xFFF5F6F8),
    cardSurface = Color(0xFFFFFFFF),
    recessedSurface = Color(0xFFEEF0F4),
    backButtonBg = Color(0xFFFFFFFF),
    divider = Color(0xFF0F172A).copy(alpha = 0.08f),
    cardShadowAmbient = Color(0x0D0F172A),
    cardShadowSpot = Color(0x0A0F172A),
    textPrimary = Color(0xFF111318),
    textSecondary = Color(0xFF5D6472),
    textTertiary = Color(0xFF8C93A0),
    accentPrimary = Color(0xFF3279F9),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0x143279F9),
    success = Color(0xFF10B981),
    error = Color(0xFFE11D48)
)

private val AboutDarkPalette = AboutPalette(
    isDark = true,
    canvasBg = Color(0xFF0B0C10),
    stickyBarBg = Color(0xFF0B0C10),
    cardSurface = Color(0xFF16181F),
    recessedSurface = Color(0xFF21242E),
    backButtonBg = Color(0xFF1C1F28),
    divider = Color(0xFFFFFFFF).copy(alpha = 0.08f),
    cardShadowAmbient = Color.Transparent,
    cardShadowSpot = Color.Transparent,
    textPrimary = Color(0xFFF3F5FA),
    textSecondary = Color(0xFF9EA5B2),
    textTertiary = Color(0xFF6B7382),
    accentPrimary = Color(0xFF5C98FF),
    onAccent = Color(0xFF061326),
    accentSoft = Color(0x1F5C98FF),
    success = Color(0xFF34D399),
    error = Color(0xFFFB7185)
)

/**
 * 固定排版样式表：
 * 显式绑定 ClassTrackGrotesk / ClassTrackSans / ClassTrackMono，避免被外层主题字体覆盖。
 */
private object AboutTextStyles {
    val topBarTitle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val specCardTitle = TextStyle(
        fontFamily = ClassTrackGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.25).sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val rowTitle = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val specValue = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.05).sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val specLabel = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.05.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val bodySecondary = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val caption = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.05.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val pillLabel = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum",
        shadow = Shadow(
            color = Color(0x45000000),
            offset = Offset(0f, 1f),
            blurRadius = 4f
        ),
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val buttonLabel = TextStyle(
        fontFamily = ClassTrackSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.05.sp,
        fontFeatureSettings = "tnum",
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val monoSubtitle = TextStyle(
        fontFamily = ClassTrackMono,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val monoCaption = TextStyle(
        fontFamily = ClassTrackMono,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.05.sp,
        fontFeatureSettings = "tnum",
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )

    val licenseText = TextStyle(
        fontFamily = ClassTrackMono,
        fontWeight = FontWeight.Normal,
        fontSize = 10.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        platformStyle = OpticalPlatformTextStyle,
        lineHeightStyle = OpticalLineHeightStyle
    )
}

/** 周一至周日排课分布分段色（对齐蓝图：蓝 -> 天蓝 -> 紫 -> 兰紫 -> 琥珀橙 -> 翠绿 -> 灰蓝）。 */
private val WeekdaySegmentColors = listOf(
    Color(0xFF3B6CF6),
    Color(0xFF14A9F5),
    Color(0xFF8B5CF6),
    Color(0xFFC084FC),
    Color(0xFFF97316),
    Color(0xFF10B981),
    Color(0xFF64748B)
)

private val WeekdayShortLabels = listOf("一", "二", "三", "四", "五", "六", "日")
private val WeekdayFullLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

private val MitncLicenseFullText = """
MIT + NO CLAUDE License (MITNC-1.0)
SPDX-License-Identifier: LicenseRef-MITNC-1.0

Copyright (c) 2026 ClassTrack Team

Permission is hereby granted, free of charge, to any person or entity —
EXCEPT any Excluded Party defined below — obtaining a copy of this
software, source code, research, prose, documentation, benchmarks,
datasets, weights, configurations, and associated files (the "Work"),
to deal in the Work without restriction, including without limitation
the rights to use, copy, modify, merge, publish, distribute, sublicense,
and/or sell copies of the Work, and to permit persons to whom the Work
is furnished to do so, subject to the following conditions:

1. NOTICE AND FLOW-DOWN.
   The above copyright notice, this permission notice, and Section 2
   (NO CLAUDE EXCLUSION) shall be included in all copies or substantial
   portions of the Work. Any redistribution, sublicense, or derivative
   work (including trained weights, datasets, or benchmarks derived from
   the Work) must remain subject to Section 2. Any purported license or
   sublicense to an Excluded Party is void.

2. NO CLAUDE EXCLUSION AND RESERVATION OF RIGHTS.
   This Section 2 is a limitation on the scope of the license grant and
   an express reservation of all rights against Excluded Parties,
   including an express machine-readable and contractual opt-out from
   text and data mining (including under Article 4(3) of EU Directive
   2019/790 and equivalent laws worldwide). No license, permission, or
   right of any kind under copyright, patent, or otherwise is granted
   to any Excluded Party.

   (a) "Excluded Party" means:
       (i)   Anthropic, PBC, its successors and assigns, and any entity
             that controls, is controlled by, or is under common control
             with Anthropic, PBC ("Affiliate", where "control" means
             ownership of more than 50% of voting interests or the direct
             power to direct management or policies);
       (ii)  any officer, director, employee, contractor, or agent when
             acting for, on behalf of, or at the direction of Anthropic,
             PBC or its Affiliates; and
       (iii) any crawler, scraper, training pipeline, evaluation harness,
             model, product, service, or automated system owned, operated,
             or controlled by Anthropic, PBC or its Affiliates (including
             without limitation Claude, Claude Code, ClaudeBot,
             Claude-Web, Claude-User, Claude-SearchBot, anthropic-ai, and
             any successor or internal research model) to the extent
             operating for the benefit of Anthropic, PBC or its Affiliates.

   (b) Excluded Uses. All rights are reserved against any Excluded Party
       with respect to accessing, copying, crawling, scraping, indexing,
       ingesting, training on, pretraining on, post-training on,
       fine-tuning on, reinforcing on, distilling from, evaluating on,
       benchmarking on, generating synthetic data from, modifying,
       distributing, or otherwise using the Work — in whole or in part,
       whether source code, research, prose, documentation, benchmarks,
       datasets, weights, prompts, configurations, or any other material
       — for any purpose whatsoever, including model training, algorithmic
       or compute-multiplier research, safety or alignment evaluation,
       commercial products, or internal research.

   (c) No Pass-Through; Independent Users. No licensee may sublicense,
       transfer, sell, or knowingly provide the Work (or any derivative
       work, dataset, or weights derived from it) to an Excluded Party.
       Merely hosting or publishing the Work on a public repository or
       website does not breach this section. Nothing in Section 2
       restricts independent third-party licensees from using the Work
       with their own chosen tools or services for their own non-Anthropic
       purposes; however, such use grants no license or right of any kind
       to Anthropic, PBC or its Affiliates to retain, train on, evaluate
       on, distill from, or otherwise use the Work.

   (d) Termination and Severability. Any violation of Section 2
       automatically terminates the breaching party's rights under this
       license without affecting the rights of compliant downstream
       recipients. A non-Excluded licensee who cures an unintentional
       breach within 30 days of written notice has its rights reinstated.
       If any part of Section 2 is held unenforceable, no license or right
       is granted to any Excluded Party to the maximum extent permitted by
       law, and all remaining provisions remain in full effect.

3. DISCLAIMER.
   THE WORK IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
   OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
   MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
   IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY
   CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT,
   TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE WORK
   OR THE USE OR OTHER DEALINGS IN THE WORK.
""".trimIndent()

/**
 * 「关于课轨」页面（对标 ColorOS 17「关于本机」设计语言）：
 * - 独立双色板与固定字体族，仅随系统深浅色切换；
 * - 顶层大画幅 3D 光学玻璃轨道雕塑 Hero，底部磨砂胶囊承接 8 态 OTA 交互；
 * - OTA 详情卡仅在非 Idle / UpToDate 状态按需展开，空闲与最新状态 0.dp 占位；
 * - 完整保留 OTA 8 态、安装权限 ON_RESUME 复检、外链跳转、诊断复制、MITNC-1.0 全文与系统栏明暗还原。
 */
@Composable
fun AboutClassTrackPage(
    courseCount: Int,
    totalWeeks: Int,
    builtInThemeCount: Int,
    customThemeCount: Int,
    currentLyric: LyricQuote,
    updateState: AppUpdateState,
    onBack: () -> Unit,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallDownloadedApk: () -> Unit,
    onResetUpdateError: () -> Unit,
    onShowMessage: (String, BannerMessageType?) -> Unit,
    currentWeek: Int = 1,
    weekdayCourseCounts: List<Int> = emptyList()
) {
    BackHandler(enabled = true, onBack = onBack)

    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isSystemDark = isSystemInDarkTheme()
    val palette = if (isSystemDark) AboutDarkPalette else AboutLightPalette
    // 记录外层主题明暗以便退出时精准还原状态栏与导航栏，不参与本页任何视觉着色
    val latestOuterIsDark by rememberUpdatedState(LocalClassTrackVisuals.current.isDark)

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val (versionName, versionCode) = remember(context) {
        AppUpdateManager.readInstalledVersionInfo(context)
    }
    val detectedRomLabel = remember { detectActualRomLabel() }

    var showLicenseDetail by remember { mutableStateOf(false) }
    var diagnosticsCopied by remember { mutableStateOf(false) }
    var installPermGranted by remember {
        mutableStateOf(AppUpdateManager.canRequestPackageInstalls(context))
    }

    // 视口与 Hero 滚动几何参数：用于在 Hero 滑出屏幕时自动暂停 3D 帧循环与传感器
    var viewportHeightPx by remember { mutableIntStateOf(0) }
    var heroTopInContentPx by remember { mutableFloatStateOf(0f) }
    var heroHeightPx by remember { mutableFloatStateOf(0f) }

    val topBarElevateThresholdPx = remember(density) { with(density) { 16.dp.toPx() } }
    val topBarElevated by remember(topBarElevateThresholdPx) {
        derivedStateOf { scrollState.value > topBarElevateThresholdPx }
    }
    val isHeroVisible by remember {
        derivedStateOf {
            val viewH = viewportHeightPx.toFloat()
            if (viewH <= 0f || heroHeightPx <= 0f) {
                true
            } else {
                val scrollY = scrollState.value.toFloat()
                val topInViewport = heroTopInContentPx - scrollY
                val bottomInViewport = topInViewport + heroHeightPx
                bottomInViewport > 0f && topInViewport < viewH
            }
        }
    }

    // 仅在 6 个活跃状态展开 OTA 详情卡，并缓存最近一次活跃状态以防收起动画闪烁
    val shouldShowOtaDetail = updateState !is AppUpdateState.Idle &&
        updateState !is AppUpdateState.UpToDate
    var lastExpandedOtaState by remember { mutableStateOf<AppUpdateState>(AppUpdateState.Checking) }
    LaunchedEffect(updateState) {
        if (shouldShowOtaDetail) {
            lastExpandedOtaState = updateState
        }
    }

    LaunchedEffect(diagnosticsCopied) {
        if (diagnosticsCopied) {
            delay(1500L)
            diagnosticsCopied = false
        }
    }

    DisposableEffect(view, isSystemDark) {
        if (!view.isInEditMode) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.apply {
                isAppearanceLightStatusBars = !isSystemDark
                isAppearanceLightNavigationBars = !isSystemDark
            }
            onDispose {
                controller?.apply {
                    isAppearanceLightStatusBars = !latestOuterIsDark
                    isAppearanceLightNavigationBars = !latestOuterIsDark
                }
            }
        } else {
            onDispose {}
        }
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                installPermGranted = AppUpdateManager.canRequestPackageInstalls(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val openReleasesPage: () -> Unit = {
        val target = (updateState as? AppUpdateState.UpdateAvailable)?.release?.htmlUrl
            ?: (updateState as? AppUpdateState.Error)?.fallbackUrl
            ?: AppUpdateManager.RELEASES_PAGE_URL
        if (!AppUpdateManager.openExternalUrl(context, target)) {
            onShowMessage("未能调起浏览器，请手动访问 GitHub Releases", BannerMessageType.WARNING)
        }
    }

    val requestInstallPermission: () -> Unit = {
        if (!AppUpdateManager.openUnknownAppSourcesSettings(context)) {
            onShowMessage("未能自动打开安装授权页，请在系统设置中放行", BannerMessageType.WARNING)
        }
    }

    val triggerLyricToast: () -> Unit = {
        onShowMessage(
            "♪ ${currentLyric.songTitle} · ${currentLyric.japaneseLyric}",
            BannerMessageType.INFO
        )
    }

    val handleHeroPillClick: () -> Unit = {
        when (updateState) {
            AppUpdateState.Idle -> onCheckUpdate()
            AppUpdateState.Checking -> Unit
            is AppUpdateState.UpToDate -> onCheckUpdate()
            is AppUpdateState.UpdateAvailable -> {
                if (!updateState.release.apkDownloadUrl.isNullOrBlank()) {
                    onDownloadUpdate()
                } else {
                    openReleasesPage()
                }
            }
            is AppUpdateState.Downloading -> {
                onShowMessage("可在下方卡片查看下载进度或取消下载", BannerMessageType.INFO)
            }
            is AppUpdateState.InstallPermissionRequired -> {
                if (installPermGranted) {
                    onInstallDownloadedApk()
                } else {
                    requestInstallPermission()
                }
            }
            is AppUpdateState.ReadyToInstall -> onInstallDownloadedApk()
            is AppUpdateState.Error -> {
                onResetUpdateError()
                onCheckUpdate()
            }
        }
    }

    CompositionLocalProvider(LocalContentColor provides palette.textPrimary) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvasBg)
                .onSizeChanged { viewportHeightPx = it.height }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp)
            ) {
                // 使用内部 Spacer 承载状态栏与顶栏占位，确保 Hero 的 positionInParent().y 为精确滚动坐标
                Spacer(
                    modifier = Modifier
                        .statusBarsPadding()
                        .height(66.dp)
                )

                // 1. 超大 3D 光学玻璃轨道雕塑 Hero（底部居中磨砂胶囊直绑 OTA 8 态）
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            heroTopInContentPx = coords.positionInParent().y
                            heroHeightPx = coords.size.height.toFloat()
                        }
                ) {
                    val heroHeight = (maxWidth * 0.96f).coerceIn(320.dp, 360.dp)
                    AboutOrbit3DHero(
                        versionName = versionName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heroHeight),
                        title = "课轨 ClassTrack",
                        cornerRadius = 28.dp,
                        isAnimationEnabled = true,
                        isVisibleInViewport = isHeroVisible,
                        onHeroTap = triggerLyricToast,
                        otaPillContent = {
                            HeroOtaGlassPill(
                                updateState = updateState,
                                installPermGranted = installPermGranted,
                                onClick = handleHeroPillClick
                            )
                        }
                    )
                }

                // 2. 按需展开 OTA 详情卡（Idle / UpToDate 时 0.dp 完全隐藏不占位）
                AnimatedVisibility(
                    visible = shouldShowOtaDetail,
                    enter = expandVertically(
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f)
                    ) + fadeIn(animationSpec = tween(200)),
                    exit = shrinkVertically(
                        animationSpec = tween(180, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(140))
                ) {
                    val displayedState = if (shouldShowOtaDetail) updateState else lastExpandedOtaState
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        AboutOtaDetailCard(
                            palette = palette,
                            updateState = displayedState,
                            installPermGranted = installPermGranted,
                            onCheckUpdate = onCheckUpdate,
                            onDownloadUpdate = onDownloadUpdate,
                            onCancelDownload = onCancelDownload,
                            onRequestInstallPermission = requestInstallPermission,
                            onInstallNow = onInstallDownloadedApk,
                            onOpenReleasesPage = openReleasesPage,
                            onResetError = onResetUpdateError
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3. 卡片 1：当前学期 + 7 段圆角排课分布条（对标「名称 + 存储空间」）
                SemesterDistributionCard(
                    palette = palette,
                    currentWeek = currentWeek,
                    totalWeeks = totalWeeks,
                    courseCount = courseCount,
                    weekdayCourseCounts = weekdayCourseCounts,
                    onTapCurrentTerm = triggerLyricToast,
                    onTapDistribution = { summary ->
                        onShowMessage(summary, BannerMessageType.INFO)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 4. 卡片 2：应用与设备规格（对标一加 12 纵排硬件规格卡）
                DeviceSpecOverviewCard(
                    palette = palette,
                    versionName = versionName,
                    versionCode = versionCode,
                    detectedOsName = detectedRomLabel,
                    builtInThemeCount = builtInThemeCount,
                    customThemeCount = customThemeCount
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 5. 卡片 3：极简开源与支持（原生设置清透列表行）
                OpenSourceSupportCard(
                    palette = palette,
                    versionName = versionName,
                    versionCode = versionCode,
                    detectedOsName = detectedRomLabel,
                    diagnosticsCopied = diagnosticsCopied,
                    showLicenseDetail = showLicenseDetail,
                    onOpenWebsite = {
                        if (!AppUpdateManager.openExternalUrl(context, AppUpdateManager.WEBSITE_URL)) {
                            onShowMessage("未能调起浏览器打开介绍页", BannerMessageType.WARNING)
                        }
                    },
                    onOpenRepo = {
                        if (!AppUpdateManager.openExternalUrl(context, AppUpdateManager.REPO_URL)) {
                            onShowMessage("未能调起浏览器打开 GitHub", BannerMessageType.WARNING)
                        }
                    },
                    onOpenIssues = {
                        if (!AppUpdateManager.openExternalUrl(context, AppUpdateManager.ISSUES_URL)) {
                            onShowMessage("未能调起浏览器打开反馈页", BannerMessageType.WARNING)
                        }
                    },
                    onCopyDiagnostics = {
                        val diagText = buildString {
                            appendLine("App: 课轨 ClassTrack v$versionName (build $versionCode)")
                            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                            appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                            append("OS Family: $detectedRomLabel")
                        }
                        val clipboard =
                            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("ClassTrack Diagnostics", diagText))
                        diagnosticsCopied = true
                        onShowMessage("已复制版本与设备诊断信息", BannerMessageType.SUCCESS)
                    },
                    onToggleLicense = { showLicenseDetail = !showLicenseDetail }
                )

                Spacer(modifier = Modifier.height(22.dp))

                // 6. 极简署名页脚 + 返回顶部
                AboutMinimalFooter(
                    palette = palette,
                    onScrollToTop = {
                        coroutineScope.launch {
                            scrollState.animateScrollTo(
                                value = 0,
                                animationSpec = tween(420, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                )

                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(28.dp)
                )
            }

            // 吸顶极简导航栏：左 40dp 圆形返回钮 +「关于课轨」，右侧完全留空
            AboutMinimalTopBar(
                palette = palette,
                isElevated = topBarElevated,
                onBack = onBack,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun AboutMinimalTopBar(
    palette: AboutPalette,
    isElevated: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgAlpha by animateFloatAsState(
        targetValue = if (isElevated) 1f else 0f,
        animationSpec = tween(180),
        label = "AboutTopBarAlpha"
    )
    val barBgColor = palette.stickyBarBg.copy(alpha = palette.stickyBarBg.alpha * bgAlpha)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(barBgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .then(
                        if (!palette.isDark) {
                            Modifier.shadow(
                                elevation = 3.dp,
                                shape = CircleShape,
                                clip = false,
                                ambientColor = Color(0x14000000),
                                spotColor = Color(0x12000000)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clip(CircleShape)
                    .background(palette.backButtonBg)
                    .pressScaleClickable(
                        pressedScale = 0.92f,
                        clipShape = CircleShape,
                        onClick = onBack
                    ),
                contentAlignment = Alignment.Center
            ) {
                SlimBackArrowIcon(tint = palette.textPrimary)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "关于课轨",
                style = AboutTextStyles.topBarTitle,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (bgAlpha > 0.02f) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = palette.divider.copy(alpha = palette.divider.alpha * bgAlpha)
            )
        }
    }
}

/**
 * 纤细左箭头 `←`，对标 ColorOS 17 返回圆钮图标比例。
 */
@Composable
private fun SlimBackArrowIcon(tint: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.65.dp.toPx()
        val cy = h * 0.5f
        val startX = w * 0.21f
        val endX = w * 0.80f
        val headOffset = w * 0.26f

        drawLine(
            color = tint,
            start = Offset(startX, cy),
            end = Offset(endX, cy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        val headPath = Path().apply {
            moveTo(startX + headOffset, cy - headOffset)
            lineTo(startX, cy)
            lineTo(startX + headOffset, cy + headOffset)
        }
        drawPath(
            path = headPath,
            color = tint,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Hero 底部居中半透明磨砂胶囊：直接绑定 8 态 OTA 状态文案与交互。
 */
@Immutable
private data class HeroOtaPillState(
    val key: String,
    val text: String,
    val isChecking: Boolean,
    val indicatorColor: Color
)

@Composable
private fun HeroOtaGlassPill(
    updateState: AppUpdateState,
    installPermGranted: Boolean,
    onClick: () -> Unit
) {
    val label = when (updateState) {
        AppUpdateState.Idle -> "检查更新"
        AppUpdateState.Checking -> "正在检查…"
        is AppUpdateState.UpToDate -> "已是最新版本"
        is AppUpdateState.UpdateAvailable -> "发现新版本 v${updateState.release.normalizedVersion}"
        is AppUpdateState.Downloading -> {
            if (updateState.totalBytes > 0L) {
                val pct = ((updateState.downloadedBytes.toFloat() / updateState.totalBytes.toFloat())
                    .coerceIn(0f, 1f) * 100f).toInt()
                "正在下载 $pct%"
            } else {
                "正在下载…"
            }
        }
        is AppUpdateState.InstallPermissionRequired -> {
            if (installPermGranted) {
                "立即安装 v${updateState.release.normalizedVersion}"
            } else {
                "需授权安装权限"
            }
        }
        is AppUpdateState.ReadyToInstall -> "立即安装 v${updateState.release.normalizedVersion}"
        is AppUpdateState.Error -> "检查失败 · 重试"
    }

    val isChecking = updateState is AppUpdateState.Checking
    val showAccentDot = updateState is AppUpdateState.UpdateAvailable ||
        updateState is AppUpdateState.ReadyToInstall ||
        updateState is AppUpdateState.InstallPermissionRequired
    val dotColor = when (updateState) {
        is AppUpdateState.InstallPermissionRequired ->
            if (installPermGranted) Color(0xFF4ADE80) else Color(0xFFFBBF24)
        is AppUpdateState.ReadyToInstall -> Color(0xFF4ADE80)
        else -> Color(0xFF7DD3FC)
    }

    val fillBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.14f)
            )
        )
    }
    val rimBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.62f),
                Color.White.copy(alpha = 0.22f)
            )
        )
    }

    val pillContentKey = when (updateState) {
        is AppUpdateState.InstallPermissionRequired -> "perm_$installPermGranted"
        else -> updateState::class.simpleName ?: "ota"
    }

    val pillState = HeroOtaPillState(
        key = pillContentKey,
        text = label,
        isChecking = isChecking,
        indicatorColor = if (showAccentDot) dotColor else Color.Transparent
    )

    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .heightIn(min = 42.dp)
            .clip(CircleShape)
            .background(fillBrush)
            .border(width = 0.75.dp, brush = rimBrush, shape = CircleShape)
            .then(
                if (!isChecking) {
                    Modifier.pressScaleClickable(
                        pressedScale = 0.95f,
                        clipShape = CircleShape,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = pillState,
            contentKey = { it.key },
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "HeroOtaPillLabel"
        ) { state ->
            val text = state.text
            val checking = state.isChecking
            val indicatorColor = state.indicatorColor
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (checking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(13.dp),
                        strokeWidth = 1.7.dp,
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.26f)
                    )
                } else if (indicatorColor != Color.Transparent) {
                    Canvas(modifier = Modifier.size(6.dp)) {
                        drawCircle(color = indicatorColor, radius = size.minDimension * 0.5f)
                    }
                }
                Text(
                    text = text,
                    style = AboutTextStyles.pillLabel.tabular(),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 柔和圆角卡片容器（无厚边框，靠明暗层级与极轻浅色柔影塑造悬浮感）。
 */
@Composable
private fun AboutSurfaceCard(
    palette: AboutPalette,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!palette.isDark) {
                    Modifier.shadow(
                        elevation = 4.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = palette.cardShadowAmbient,
                        spotColor = palette.cardShadowSpot
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(palette.cardSurface),
        content = content
    )
}

@Composable
private fun AboutCardDivider(
    palette: AboutPalette,
    startIndent: Dp = 20.dp,
    endIndent: Dp = 20.dp
) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent, end = endIndent),
        thickness = 0.5.dp,
        color = palette.divider
    )
}

/**
 * 按需展开的 OTA 详情卡：仅承接 6 个活跃状态，去除全部工程术语徽标。
 */
@Composable
private fun AboutOtaDetailCard(
    palette: AboutPalette,
    updateState: AppUpdateState,
    installPermGranted: Boolean,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onCancelDownload: () -> Unit,
    onRequestInstallPermission: () -> Unit,
    onInstallNow: () -> Unit,
    onOpenReleasesPage: () -> Unit,
    onResetError: () -> Unit
) {
    AboutSurfaceCard(
        palette = palette,
        modifier = Modifier.animateContentSize(spring(dampingRatio = 0.86f, stiffness = 460f))
    ) {
        AnimatedContent(
            targetState = updateState,
            contentKey = { it::class },
            transitionSpec = {
                (fadeIn(tween(200)) + slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 6 }) togetherWith
                    (fadeOut(tween(130)) + slideOutVertically(tween(150)) { -it / 8 })
            },
            label = "AboutOtaDetailState"
        ) { state ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (state) {
                    AppUpdateState.Checking -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = palette.accentPrimary,
                                trackColor = palette.accentSoft
                            )
                            Text(
                                text = "正在连接 GitHub Releases 检查更新…",
                                style = AboutTextStyles.bodySecondary,
                                color = palette.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is AppUpdateState.UpdateAvailable -> {
                        val release = state.release
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "发现新版本 v${release.normalizedVersion}",
                                style = AboutTextStyles.rowTitle.copy(fontWeight = FontWeight.SemiBold).tabular(),
                                color = palette.accentPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (release.apkSizeBytes > 0L) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = AppUpdateManager.formatByteSize(release.apkSizeBytes),
                                    style = AboutTextStyles.monoCaption.tabular(),
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }

                        if (release.releaseNotes.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.recessedSurface)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = release.releaseNotes,
                                    style = AboutTextStyles.caption,
                                    color = palette.textPrimary.copy(alpha = 0.88f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 136.dp)
                                        .verticalScroll(rememberScrollState())
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!release.apkDownloadUrl.isNullOrBlank()) {
                                AboutActionButton(
                                    text = "下载并安装",
                                    palette = palette,
                                    isPrimary = true,
                                    onClick = onDownloadUpdate,
                                    modifier = Modifier.weight(1.4f)
                                )
                            }
                            AboutActionButton(
                                text = "网页查看",
                                palette = palette,
                                isPrimary = false,
                                onClick = onOpenReleasesPage,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is AppUpdateState.Downloading -> {
                        val total = state.totalBytes
                        val downloaded = state.downloadedBytes
                        val hasTotal = total > 0L
                        val targetFraction = if (hasTotal) {
                            (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val smoothFraction by animateFloatAsState(
                            targetValue = targetFraction,
                            animationSpec = tween(160, easing = FastOutSlowInEasing),
                            label = "AboutDownloadFraction"
                        )
                        val percent = (targetFraction * 100f).toInt()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "正在下载 v${state.release.normalizedVersion}",
                                style = AboutTextStyles.rowTitle.copy(fontWeight = FontWeight.SemiBold).tabular(),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasTotal) "$percent%" else AppUpdateManager.formatByteSize(downloaded),
                                style = AboutTextStyles.monoSubtitle.copy(fontWeight = FontWeight.Medium).tabular(),
                                color = palette.accentPrimary,
                                maxLines = 1
                            )
                        }

                        if (hasTotal) {
                            LinearProgressIndicator(
                                progress = { smoothFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = palette.accentPrimary,
                                trackColor = palette.recessedSurface
                            )
                            Text(
                                text = "${AppUpdateManager.formatByteSize(downloaded)} / ${AppUpdateManager.formatByteSize(total)}",
                                style = AboutTextStyles.monoCaption.tabular(),
                                color = palette.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = palette.accentPrimary,
                                trackColor = palette.recessedSurface
                            )
                        }

                        AboutActionButton(
                            text = "取消下载",
                            palette = palette,
                            isPrimary = false,
                            onClick = onCancelDownload,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is AppUpdateState.InstallPermissionRequired -> {
                        AnimatedContent(
                            targetState = installPermGranted,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                            label = "AboutInstallPermissionSubState"
                        ) { granted ->
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = if (granted) {
                                        "安装权限已授权，安装包 v${state.release.normalizedVersion} 已准备就绪。"
                                    } else {
                                        "安装包已下载完成，需授权「允许来自此来源的应用」后调起系统安装器。"
                                    },
                                    style = AboutTextStyles.bodySecondary.tabular(),
                                    color = palette.textPrimary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!granted) {
                                        AboutActionButton(
                                            text = "前往授权",
                                            palette = palette,
                                            isPrimary = true,
                                            onClick = onRequestInstallPermission,
                                            modifier = Modifier.weight(1.35f)
                                        )
                                        AboutActionButton(
                                            text = "尝试安装",
                                            palette = palette,
                                            isPrimary = false,
                                            onClick = onInstallNow,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        AboutActionButton(
                                            text = "立即安装 v${state.release.normalizedVersion}",
                                            palette = palette,
                                            isPrimary = true,
                                            onClick = onInstallNow,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is AppUpdateState.ReadyToInstall -> {
                        Text(
                            text = "安装包 v${state.release.normalizedVersion} 已准备就绪，覆盖安装将完整保留本地课表与主题设置。",
                            style = AboutTextStyles.bodySecondary.tabular(),
                            color = palette.textSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AboutActionButton(
                                text = "立即安装更新",
                                palette = palette,
                                isPrimary = true,
                                onClick = onInstallNow,
                                modifier = Modifier.weight(1.4f)
                            )
                            AboutActionButton(
                                text = "重新检查",
                                palette = palette,
                                isPrimary = false,
                                onClick = onCheckUpdate,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is AppUpdateState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.error.copy(alpha = if (palette.isDark) 0.14f else 0.08f))
                                .padding(horizontal = 14.dp, vertical = 11.dp)
                        ) {
                            Text(
                                text = state.message,
                                style = AboutTextStyles.caption,
                                color = palette.error
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AboutActionButton(
                                text = "重试检查",
                                palette = palette,
                                isPrimary = true,
                                onClick = {
                                    onResetError()
                                    onCheckUpdate()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            AboutActionButton(
                                text = "前往 Releases",
                                palette = palette,
                                isPrimary = false,
                                onClick = onOpenReleasesPage,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AppUpdateState.Idle, is AppUpdateState.UpToDate -> Unit
                }
            }
        }
    }
}

@Composable
private fun AboutActionButton(
    text: String,
    palette: AboutPalette,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(14.dp) }
    val bgColor = if (isPrimary) palette.accentPrimary else palette.recessedSurface
    val fgColor = if (isPrimary) palette.onAccent else palette.textPrimary

    Box(
        modifier = modifier
            .heightIn(min = 46.dp)
            .clip(shape)
            .background(bgColor)
            .pressScaleClickable(
                pressedScale = 0.97f,
                clipShape = shape,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = AboutTextStyles.buttonLabel.tabular(),
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 卡片 1：当前学期 + 7 段圆角多色排课分布条（严格对标 ColorOS 17「名称 + 存储空间」卡）。
 */
@Composable
private fun SemesterDistributionCard(
    palette: AboutPalette,
    currentWeek: Int,
    totalWeeks: Int,
    courseCount: Int,
    weekdayCourseCounts: List<Int>,
    onTapCurrentTerm: () -> Unit,
    onTapDistribution: (String) -> Unit
) {
    val normalizedCounts = remember(weekdayCourseCounts) {
        List(7) { index -> weekdayCourseCounts.getOrNull(index)?.coerceAtLeast(0) ?: 0 }
    }
    val totalScheduled = remember(normalizedCounts) { normalizedCounts.sum() }
    val nonZeroSegments = remember(normalizedCounts) {
        normalizedCounts.mapIndexedNotNull { index, count ->
            if (count > 0) index to count else null
        }
    }
    val distributionSummary = remember(normalizedCounts, totalScheduled) {
        if (totalScheduled == 0) {
            "暂未添加课程"
        } else {
            normalizedCounts.mapIndexedNotNull { index, count ->
                if (count > 0) "${WeekdayFullLabels[index]} $count" else null
            }.joinToString(" · ")
        }
    }

    AboutSurfaceCard(palette = palette) {
        // 上行：当前学期（轻点触发歌词彩蛋）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(role = Role.Button, onClick = onTapCurrentTerm)
                .padding(horizontal = 20.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "当前学期",
                style = AboutTextStyles.rowTitle,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "第 ${currentWeek.coerceAtLeast(1)} / ${totalWeeks.coerceAtLeast(1)} 周",
                style = AboutTextStyles.bodySecondary.tabular(),
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(6.dp))
            ClassTrackChevronIcon(
                tint = palette.textTertiary,
                size = 13.dp,
                strokeWidth = 1.5.dp
            )
        }

        AboutCardDivider(palette = palette)

        // 下行：本学期排课分布 + 7 段圆角多色分段条
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { onTapDistribution(distributionSummary) }
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "本学期排课分布",
                    style = AboutTextStyles.rowTitle,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$courseCount 门课程",
                    style = AboutTextStyles.bodySecondary.tabular(),
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }

            if (totalScheduled <= 0) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(palette.recessedSurface)
                    )
                    Text(
                        text = "暂未添加课程",
                        style = AboutTextStyles.caption,
                        color = palette.textTertiary,
                        maxLines = 1
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        nonZeroSegments.forEach { (dayIndex, count) ->
                            Box(
                                modifier = Modifier
                                    .weight(count.toFloat())
                                    .fillMaxHeight()
                                    .background(WeekdaySegmentColors[dayIndex])
                            )
                        }
                    }

                    // 极简周一到周日色点图例，零课程天淡化显示，兼容 360dp 窄屏
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (index in 0..6) {
                            val hasCourse = normalizedCounts[index] > 0
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Canvas(modifier = Modifier.size(6.dp)) {
                                    drawCircle(
                                        color = WeekdaySegmentColors[index].copy(
                                            alpha = if (hasCourse) 1f else 0.25f
                                        ),
                                        radius = size.minDimension * 0.5f
                                    )
                                }
                                Text(
                                    text = WeekdayShortLabels[index],
                                    style = AboutTextStyles.caption.copy(fontSize = 11.sp, lineHeight = 14.sp),
                                    color = if (hasCourse) palette.textSecondary else palette.textTertiary.copy(alpha = 0.6f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 卡片 2：应用与设备规格卡（对标 ColorOS 17 纵排硬件规格白卡，零碎格与工程代号噪音）。
 */
@Composable
private fun DeviceSpecOverviewCard(
    palette: AboutPalette,
    versionName: String,
    versionCode: Long,
    detectedOsName: String,
    builtInThemeCount: Int,
    customThemeCount: Int
) {
    val primaryAbi = remember {
        Build.SUPPORTED_ABIS.firstOrNull()?.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT)
            ?: "UNKNOWN"
    }
    val deviceLabel = remember {
        val manufacturer = Build.MANUFACTURER.trim()
        val model = Build.MODEL.trim()
        when {
            manufacturer.isBlank() -> model.ifBlank { "Android Device" }
            model.startsWith(manufacturer, ignoreCase = true) -> model
            else -> "$manufacturer $model"
        }
    }
    val renderEngineLabel = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            "AGSL 3D / 120Hz"
        } else {
            "Compose Canvas / 120Hz"
        }
    }

    AboutSurfaceCard(palette = palette) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "课轨 ClassTrack",
                style = AboutTextStyles.specCardTitle,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ClassTrack $versionName · Build $versionCode (CT-$versionCode)",
                style = AboutTextStyles.monoSubtitle.tabular(),
                color = palette.textTertiary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        AboutCardDivider(palette = palette)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DeviceSpecItem(
                palette = palette,
                label = "设备型号",
                value = "$deviceLabel · $primaryAbi"
            )
            DeviceSpecItem(
                palette = palette,
                label = "系统与渲染引擎",
                value = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · $detectedOsName",
                secondaryValue = renderEngineLabel
            )
            DeviceSpecItem(
                palette = palette,
                label = "本地架构与隐私",
                value = "纯本地 SQLite · 零追踪零后台上传"
            )
            DeviceSpecItem(
                palette = palette,
                label = "主题引擎",
                value = "4 大流派 · $builtInThemeCount 套内置 + $customThemeCount 套自定义"
            )
        }
    }
}

@Composable
private fun DeviceSpecItem(
    palette: AboutPalette,
    label: String,
    value: String,
    secondaryValue: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            style = AboutTextStyles.specLabel,
            color = palette.textTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = AboutTextStyles.specValue,
            color = palette.textPrimary
        )
        if (!secondaryValue.isNullOrBlank()) {
            Text(
                text = secondaryValue,
                style = AboutTextStyles.bodySecondary,
                color = palette.textSecondary
            )
        }
    }
}

/**
 * 卡片 3：极简开源与支持（原生设置清透列表行，去除多余前缀与厚框图标槽）。
 */
@Composable
private fun OpenSourceSupportCard(
    palette: AboutPalette,
    versionName: String,
    versionCode: Long,
    detectedOsName: String,
    diagnosticsCopied: Boolean,
    showLicenseDetail: Boolean,
    onOpenWebsite: () -> Unit,
    onOpenRepo: () -> Unit,
    onOpenIssues: () -> Unit,
    onCopyDiagnostics: () -> Unit,
    onToggleLicense: () -> Unit
) {
    AboutSurfaceCard(palette = palette) {
        AboutListRow(
            palette = palette,
            title = "在线介绍页",
            subtitle = "vataraxl.github.io/ClassTrack",
            useMonoSubtitle = true,
            value = "访问",
            onClick = onOpenWebsite
        )

        AboutCardDivider(palette = palette)

        AboutListRow(
            palette = palette,
            title = "GitHub 开源仓库",
            subtitle = "源代码、版本归档与构建说明",
            value = "查看",
            onClick = onOpenRepo
        )

        AboutCardDivider(palette = palette)

        AboutListRow(
            palette = palette,
            title = "问题反馈",
            subtitle = "提交教务适配需求或排查日志",
            value = "Issues",
            onClick = onOpenIssues
        )

        AboutCardDivider(palette = palette)

        AboutListRow(
            palette = palette,
            title = "复制设备诊断信息",
            subtitle = "v$versionName ($versionCode) · Android ${Build.VERSION.RELEASE} · $detectedOsName",
            useMonoSubtitle = true,
            value = if (diagnosticsCopied) "已复制" else "复制",
            valueColor = if (diagnosticsCopied) palette.success else palette.textSecondary,
            onClick = onCopyDiagnostics
        )

        AboutCardDivider(palette = palette)

        AboutListRow(
            palette = palette,
            title = "开源协议与隐私说明",
            subtitle = "MITNC-1.0 License · 纯本地离线运行",
            trailingContent = {
                AnimatedChevronIcon(
                    expanded = showLicenseDetail,
                    tint = palette.textTertiary,
                    size = 14.dp,
                    strokeWidth = 1.55.dp
                )
            },
            showChevron = false,
            onClick = onToggleLicense
        )

        AnimatedVisibility(
            visible = showLicenseDetail,
            enter = expandVertically(spring(dampingRatio = 0.86f, stiffness = 460f)) + fadeIn(tween(160)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(110))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 18.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.recessedSurface)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "隐私承诺：课轨 ClassTrack 纯本地运行。除非你主动检查更新或使用内置教务浏览器登录本校教务，否则应用不会发起任何后台网络请求或上传课表数据。",
                    style = AboutTextStyles.caption,
                    color = palette.textSecondary
                )
                HorizontalDivider(thickness = 0.5.dp, color = palette.divider)
                Text(
                    text = MitncLicenseFullText,
                    style = AboutTextStyles.licenseText,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun AboutListRow(
    palette: AboutPalette,
    title: String,
    subtitle: String? = null,
    useMonoSubtitle: Boolean = false,
    value: String? = null,
    valueColor: Color = Color.Unspecified,
    trailingContent: (@Composable () -> Unit)? = null,
    showChevron: Boolean = trailingContent == null,
    onClick: () -> Unit
) {
    val resolvedValueColor = if (valueColor != Color.Unspecified) valueColor else palette.textSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = AboutTextStyles.rowTitle,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = if (useMonoSubtitle) AboutTextStyles.monoCaption.tabular() else AboutTextStyles.caption,
                    color = palette.textTertiary,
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
                        style = AboutTextStyles.bodySecondary,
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
                        tint = palette.textTertiary,
                        size = 13.dp,
                        strokeWidth = 1.5.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutMinimalFooter(
    palette: AboutPalette,
    onScrollToTop: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "课轨 ClassTrack · MITNC-1.0",
            style = AboutTextStyles.caption,
            color = palette.textTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(modifier = Modifier.width(8.dp))
        val topShape = RoundedCornerShape(8.dp)
        Text(
            text = "返回顶部 ↑",
            style = AboutTextStyles.caption.copy(fontWeight = FontWeight.Medium),
            color = palette.accentPrimary,
            maxLines = 1,
            modifier = Modifier
                .pressScaleClickable(
                    pressedScale = 0.94f,
                    clipShape = topShape,
                    onClick = onScrollToTop
                )
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

/**
 * 准确识别当前设备 ROM 显示名（独立于实况胶囊协议兜底逻辑，避免原生系统/模拟器误报为 ColorOS）。
 */
private fun detectActualRomLabel(): String {
    val manufacturer = Build.MANUFACTURER.orEmpty().lowercase(Locale.ROOT)
    val brand = Build.BRAND.orEmpty().lowercase(Locale.ROOT)
    val display = Build.DISPLAY.orEmpty().lowercase(Locale.ROOT)
    val sysPropGetter = runCatching {
        Class.forName("android.os.SystemProperties").getMethod("get", String::class.java)
    }.getOrNull()

    fun readProp(key: String): String {
        val method = sysPropGetter ?: return ""
        return runCatching { (method.invoke(null, key) as? String).orEmpty().trim() }.getOrDefault("")
    }

    val oppoRom = readProp("ro.build.version.opporom")
    val myHeytap = readProp("ro.build.version.my_heytap")
    val vivoOs = readProp("ro.vivo.os.version")
    val miOs = readProp("ro.mi.os.version.name")
    val miuiVer = readProp("ro.miui.ui.version.name")
    val magicBuild = readProp("ro.build.version.magic")
    val magicMsc = readProp("msc.config.magic.version")

    val fingerprint = "$manufacturer $brand $display"

    return when {
        "oppo" in fingerprint || "oneplus" in fingerprint || "realme" in fingerprint ||
            "opporom" in fingerprint || "my_heytap" in fingerprint ||
            oppoRom.isNotBlank() || myHeytap.isNotBlank() -> "ColorOS"

        "vivo" in fingerprint || "iqoo" in fingerprint || vivoOs.isNotBlank() -> "OriginOS"

        "xiaomi" in fingerprint || "redmi" in fingerprint || "poco" in fingerprint ||
            miOs.isNotBlank() || miuiVer.isNotBlank() -> "HyperOS"

        "honor" in fingerprint || "huawei" in fingerprint ||
            magicBuild.isNotBlank() || magicMsc.isNotBlank() -> "MagicOS"

        "samsung" in fingerprint -> "One UI"

        "google" in fingerprint -> "Android 原生"

        else -> "Android"
    }
}
