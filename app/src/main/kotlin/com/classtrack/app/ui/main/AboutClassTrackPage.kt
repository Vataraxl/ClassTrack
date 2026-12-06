package com.classtrack.app.ui.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.classtrack.app.R
import com.classtrack.app.data.model.BannerMessageType
import com.classtrack.app.data.model.LyricQuote
import com.classtrack.app.system.AppUpdateManager
import com.classtrack.app.system.AppUpdateState
import com.classtrack.app.system.ColorOsFluidCloudHelper
import com.classtrack.app.ui.theme.AnimatedChevronIcon
import com.classtrack.app.ui.theme.PulsingStatusDot
import com.classtrack.app.ui.theme.pressScaleClickable
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 独立于应用内部课表主题的 Google Antigravity 视觉色板（仅自动跟随系统深浅色）
 */
private data class AgPalette(
    val isDark: Boolean,
    val surface: Color,
    val surfaceContainer: Color,
    val surfacePill: Color,
    val topBarBg: Color,
    val ink: Color,
    val inkMuted: Color,
    val inkSubtle: Color,
    val outline: Color,
    val outlineSubtle: Color,
    val accentBlue: Color,
    val primaryBtnBg: Color,
    val primaryBtnInk: Color,
    val particleA: Color,
    val particleB: Color,
    val particleC: Color,
    val darkChamberBg: Color,
    val darkChamberInner: Color,
    val badgeOverlayBg: Color
)

private val AgLightPalette = AgPalette(
    isDark = false,
    surface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF6F8FC),
    surfacePill = Color(0xFFEEF1F7),
    topBarBg = Color(0xF2FFFFFF),
    ink = Color(0xFF121317),
    inkMuted = Color(0xFF45474D),
    inkSubtle = Color(0xFF646A76),
    outline = Color(0x1F212226),
    outlineSubtle = Color(0x10212226),
    accentBlue = Color(0xFF3279F9),
    primaryBtnBg = Color(0xFF121317),
    primaryBtnInk = Color(0xFFFFFFFF),
    particleA = Color(0xFF2C64ED),
    particleB = Color(0xFFF84242),
    particleC = Color(0xFFFFCF03),
    darkChamberBg = Color(0xFF0C0F18),
    darkChamberInner = Color(0xFF151B2C),
    badgeOverlayBg = Color(0xECFFFFFF)
)

private val AgDarkPalette = AgPalette(
    isDark = true,
    surface = Color(0xFF0B0D13),
    surfaceContainer = Color(0xFF131826),
    surfacePill = Color(0xFF1C2336),
    topBarBg = Color(0xF20B0D13),
    ink = Color(0xFFF3F5FA),
    inkMuted = Color(0xFFB6BFD2),
    inkSubtle = Color(0xFF8A95AD),
    outline = Color(0x28FFFFFF),
    outlineSubtle = Color(0x18FFFFFF),
    accentBlue = Color(0xFF5C98FF),
    primaryBtnBg = Color(0xFFF3F5FA),
    primaryBtnInk = Color(0xFF0B0D13),
    particleA = Color(0xFF5C8DFF),
    particleB = Color(0xFFFF5B6E),
    particleC = Color(0xFFFFD43B),
    darkChamberBg = Color(0xFF111625),
    darkChamberInner = Color(0xFF182035),
    badgeOverlayBg = Color(0xEB131826)
)

private val AgDarkChamberInk = Color(0xFFF3F6FF)
private val AgDarkChamberMuted = Color(0xFFA7B2C8)
private val AgDarkChamberOutline = Color(0x28FFFFFF)
private val AgDarkParticleA = Color(0xFF7189FF)
private val AgDarkParticleB = Color(0xFF3279F9)
private val AgDarkParticleC = Color(0xFF38BDF8)

private enum class MorphShapeMode(val label: String) {
    VINYL("黑胶唱片 · Vinyl Disc"),
    WAVE("声波律动 · Audio Track"),
    GRID("周课表格 · Class Grid")
}

@Composable
private fun rememberAnimatedAgPalette(isDark: Boolean): AgPalette {
    val target = if (isDark) AgDarkPalette else AgLightPalette
    val spec = tween<Color>(durationMillis = 240)
    return AgPalette(
        isDark = isDark,
        surface = animateColorAsState(target.surface, spec, label = "AgSurface").value,
        surfaceContainer = animateColorAsState(target.surfaceContainer, spec, label = "AgSurfaceContainer").value,
        surfacePill = animateColorAsState(target.surfacePill, spec, label = "AgSurfacePill").value,
        topBarBg = animateColorAsState(target.topBarBg, spec, label = "AgTopBarBg").value,
        ink = animateColorAsState(target.ink, spec, label = "AgInk").value,
        inkMuted = animateColorAsState(target.inkMuted, spec, label = "AgInkMuted").value,
        inkSubtle = animateColorAsState(target.inkSubtle, spec, label = "AgInkSubtle").value,
        outline = animateColorAsState(target.outline, spec, label = "AgOutline").value,
        outlineSubtle = animateColorAsState(target.outlineSubtle, spec, label = "AgOutlineSubtle").value,
        accentBlue = animateColorAsState(target.accentBlue, spec, label = "AgAccentBlue").value,
        primaryBtnBg = animateColorAsState(target.primaryBtnBg, spec, label = "AgPrimaryBtnBg").value,
        primaryBtnInk = animateColorAsState(target.primaryBtnInk, spec, label = "AgPrimaryBtnInk").value,
        particleA = animateColorAsState(target.particleA, spec, label = "AgParticleA").value,
        particleB = animateColorAsState(target.particleB, spec, label = "AgParticleB").value,
        particleC = animateColorAsState(target.particleC, spec, label = "AgParticleC").value,
        darkChamberBg = animateColorAsState(target.darkChamberBg, spec, label = "AgDarkChamberBg").value,
        darkChamberInner = animateColorAsState(target.darkChamberInner, spec, label = "AgDarkChamberInner").value,
        badgeOverlayBg = animateColorAsState(target.badgeOverlayBg, spec, label = "AgBadgeOverlayBg").value
    )
}

@Composable
private fun ScrollRevealBox(
    revealed: Boolean,
    delayMs: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var hasAppeared by remember { mutableStateOf(false) }
    LaunchedEffect(revealed) {
        if (revealed && !hasAppeared) {
            if (delayMs > 0) delay(delayMs.toLong())
            hasAppeared = true
        }
    }
    val progress by animateFloatAsState(
        targetValue = if (hasAppeared) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "AboutSectionReveal"
    )
    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 24.dp.toPx()
        }
    ) {
        content()
    }
}

/**
 * 独立视觉的「关于课轨」二级页面：
 * 不受应用内音乐人主题与液态玻璃影响，自动跟随手机系统深浅色；
 * 融合 Antigravity 宣传页粒子场、交互式点阵变形窗、深空 OTA 更新舱与错位上浮 `Classᵀrack.` 巨幅页脚。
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
    onShowMessage: (String, BannerMessageType?) -> Unit
) {
    BackHandler(enabled = true, onBack = onBack)

    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val isSystemDark = isSystemInDarkTheme()
    val palette = rememberAnimatedAgPalette(isSystemDark)

    // 同步状态栏与导航栏图标明暗至系统深浅色，离开时自动还原
    DisposableEffect(view, isSystemDark) {
        val window = (context as? android.app.Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLightStatus = controller?.isAppearanceLightStatusBars
        val prevLightNav = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = !isSystemDark
        controller?.isAppearanceLightNavigationBars = !isSystemDark
        onDispose {
            if (prevLightStatus != null) controller.isAppearanceLightStatusBars = prevLightStatus
            if (prevLightNav != null) controller.isAppearanceLightNavigationBars = prevLightNav
        }
    }

    val (versionName, versionCode) = remember(context) {
        AppUpdateManager.readInstalledVersionInfo(context)
    }
    val detectedOs = remember { ColorOsFluidCloudHelper.detectDeviceOsFamily() }
    val appIconBitmap = remember(context) { loadLauncherIconBitmap(context, 168) }

    var showLicenseDetail by remember { mutableStateOf(false) }
    var installPermGranted by remember {
        mutableStateOf(AppUpdateManager.canRequestPackageInstalls(context))
    }
    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }

    // 视口与各段落纵向位置（用于按需启停粒子动画 + 滚动入场显现 + 页脚跳转）
    var viewportHeightPx by remember { mutableIntStateOf(2000) }
    var heroBottomPx by remember { mutableIntStateOf(1200) }
    var morphTopPx by remember { mutableIntStateOf(900) }
    var morphBottomPx by remember { mutableIntStateOf(1600) }
    var otaTopPx by remember { mutableIntStateOf(1400) }
    var otaBottomPx by remember { mutableIntStateOf(2200) }
    var licenseTopPx by remember { mutableIntStateOf(2000) }
    var footerTopPx by remember { mutableIntStateOf(2600) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isResumed = true
                    installPermGranted = AppUpdateManager.canRequestPackageInstalls(context)
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isResumed = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hasHighlightUpdate = updateState is AppUpdateState.UpdateAvailable ||
        updateState is AppUpdateState.ReadyToInstall

    val topBarElevated by remember { derivedStateOf { scrollState.value > 20 } }
    val heroVisible by remember {
        derivedStateOf { isResumed && scrollState.value < heroBottomPx + 80 }
    }
    val morphVisible by remember {
        derivedStateOf {
            isResumed &&
                morphBottomPx > scrollState.value - 80 &&
                morphTopPx < scrollState.value + viewportHeightPx + 80
        }
    }
    val otaVisible by remember {
        derivedStateOf {
            isResumed &&
                otaBottomPx > scrollState.value - 80 &&
                otaTopPx < scrollState.value + viewportHeightPx + 80
        }
    }
    val licenseRevealed by remember {
        derivedStateOf { licenseTopPx < scrollState.value + viewportHeightPx + 60 }
    }
    val footerVisible by remember {
        derivedStateOf { isResumed && footerTopPx < scrollState.value + viewportHeightPx + 80 }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.surface)
            .onGloballyPositioned { coords ->
                viewportHeightPx = coords.size.height.coerceAtLeast(600)
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(top = 56.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 2. 全幅触控引力彩色短胶囊粒子场 Hero 区（非消费监听，绝不锁死纵滑）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        heroBottomPx = (coords.positionInParent().y + coords.size.height).roundToInt()
                    }
            ) {
                AntigravityParticleHeroSection(
                    palette = palette,
                    appIconBitmap = appIconBitmap,
                    currentLyric = currentLyric,
                    isActive = heroVisible,
                    onTapLogo = {
                        onShowMessage(
                            "♪ ${currentLyric.songTitle} · ${currentLyric.japaneseLyric}",
                            BannerMessageType.INFO
                        )
                    },
                    onPrimaryCheckUpdate = {
                        onCheckUpdate()
                        if (otaTopPx > 0) {
                            coroutineScope.launch {
                                scrollState.animateScrollTo(
                                    value = (otaTopPx - 140).coerceAtLeast(0),
                                    animationSpec = tween(420, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                    },
                    onOpenWebsite = {
                        if (!AppUpdateManager.openExternalUrl(context, AppUpdateManager.WEBSITE_URL)) {
                            onShowMessage("未能调起浏览器打开介绍页", BannerMessageType.WARNING)
                        }
                    }
                )
            }

            // 3. 极简 Bento 运行态规格带
            ScrollRevealBox(revealed = true, delayMs = 70) {
                AntigravityBentoStatsSection(
                    palette = palette,
                    courseCount = courseCount,
                    totalWeeks = totalWeeks,
                    themeTotalCount = builtInThemeCount + customThemeCount,
                    versionName = versionName,
                    versionCode = versionCode
                )
            }

            // 4. 交互式点阵粒子变形窗
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        val top = coords.positionInParent().y.roundToInt()
                        morphTopPx = top
                        morphBottomPx = top + coords.size.height
                    }
            ) {
                ScrollRevealBox(revealed = morphVisible, delayMs = 40) {
                    InteractiveDotMorphChamber(
                        palette = palette,
                        isActive = morphVisible
                    )
                }
            }

            // 5. 深空暗黑粒子 OTA 更新舱（方案 2B 下载直装）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        val top = coords.positionInParent().y.roundToInt()
                        otaTopPx = top
                        otaBottomPx = top + coords.size.height
                    }
            ) {
                ScrollRevealBox(revealed = otaVisible, delayMs = 40) {
                    AntigravityDarkUpdateChamber(
                        palette = palette,
                        versionName = versionName,
                        updateState = updateState,
                        installPermGranted = installPermGranted,
                        isActive = otaVisible,
                        onCheckUpdate = onCheckUpdate,
                        onDownloadUpdate = onDownloadUpdate,
                        onCancelDownload = onCancelDownload,
                        onRequestInstallPermission = {
                            val opened = AppUpdateManager.openUnknownAppSourcesSettings(context)
                            if (!opened) {
                                onShowMessage("未能自动打开安装授权页，请在系统设置中放行", BannerMessageType.WARNING)
                            }
                        },
                        onInstallNow = onInstallDownloadedApk,
                        onOpenReleasesPage = {
                            val target = (updateState as? AppUpdateState.UpdateAvailable)?.release?.htmlUrl
                                ?: (updateState as? AppUpdateState.Error)?.fallbackUrl
                                ?: AppUpdateManager.RELEASES_PAGE_URL
                            if (!AppUpdateManager.openExternalUrl(context, target)) {
                                onShowMessage("未能调起浏览器，请手动访问 GitHub Releases", BannerMessageType.WARNING)
                            }
                        },
                        onResetError = onResetUpdateError
                    )
                }
            }

            // 6. 极简开源链接与设备诊断矩阵
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        licenseTopPx = coords.positionInParent().y.roundToInt()
                    }
            ) {
                ScrollRevealBox(revealed = licenseRevealed) {
                    AntigravityLinksAndLicenseCard(
                        palette = palette,
                        versionName = versionName,
                        versionCode = versionCode,
                        osLabel = detectedOs.displayName,
                        showLicenseDetail = showLicenseDetail,
                        onToggleLicense = { showLicenseDetail = !showLicenseDetail },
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
                                append("OS Family: ${detectedOs.displayName}")
                            }
                            val clipboard =
                                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("ClassTrack Diagnostics", diagText))
                            onShowMessage("已复制版本与设备诊断信息", BannerMessageType.SUCCESS)
                        }
                    )
                }
            }

            // 7. 复刻宣传网页页末：口号 + 满宽 `Classᵀrack.` 巨幅字标 + 底部导航栏
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        footerTopPx = coords.positionInParent().y.roundToInt()
                    }
            ) {
                ScrollRevealBox(revealed = footerVisible) {
                    ClassTrackPromoFooter(
                        palette = palette,
                        isActive = footerVisible,
                        onOpenRepo = {
                            if (!AppUpdateManager.openExternalUrl(context, AppUpdateManager.REPO_URL)) {
                                onShowMessage("未能调起浏览器打开 GitHub", BannerMessageType.WARNING)
                            }
                        },
                        onOpenLicense = {
                            showLicenseDetail = true
                            if (licenseTopPx > 0) {
                                coroutineScope.launch {
                                    scrollState.animateScrollTo(
                                        value = (licenseTopPx - 120).coerceAtLeast(0),
                                        animationSpec = tween(420, easing = FastOutSlowInEasing)
                                    )
                                }
                            }
                        },
                        onScrollToTop = {
                            coroutineScope.launch {
                                scrollState.animateScrollTo(
                                    value = 0,
                                    animationSpec = tween(480, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                    )
                }
            }
        }

        // 1. 真正悬浮于滚动内容之上的极简顶栏（随滚动深度渐显磨砂底色与底线）
        AntigravityAboutTopBar(
            palette = palette,
            versionName = versionName,
            hasUpdate = hasHighlightUpdate,
            isElevated = topBarElevated,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun AntigravityAboutTopBar(
    palette: AgPalette,
    versionName: String,
    hasUpdate: Boolean,
    isElevated: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgAlpha by animateFloatAsState(
        targetValue = if (isElevated) 0.94f else 0f,
        animationSpec = tween(220),
        label = "AgTopBarBgAlpha"
    )
    val dividerAlphaState = animateFloatAsState(
        targetValue = if (isElevated) 1f else 0f,
        animationSpec = tween(220),
        label = "AgTopBarDividerAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .agTopBarEdgeShadow(
                isDark = palette.isDark,
                alphaProvider = { dividerAlphaState.value },
                fadeHeight = 6.dp
            )
            .background(palette.topBarBg.copy(alpha = bgAlpha))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pillShape = RoundedCornerShape(999.dp)
            Surface(
                modifier = Modifier.pressScaleClickable(
                    pressedScale = 0.93f,
                    clipShape = pillShape,
                    onClick = onBack
                ),
                shape = pillShape,
                color = palette.surfacePill,
                border = BorderStroke(0.7.dp, palette.outline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "‹",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentBlue
                    )
                    Text(
                        text = "设置",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.ink
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PulsingStatusDot(
                    color = if (hasUpdate) palette.particleB else palette.accentBlue,
                    active = hasUpdate,
                    dotSize = 6.5.dp
                )
                Text(
                    text = "ClassTrack · v$versionName",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.inkMuted
                )
            }
        }
        HorizontalDivider(
            thickness = 0.6.dp,
            color = palette.outline.copy(alpha = palette.outline.alpha * dividerAlphaState.value)
        )
    }
}

@Composable
private fun AntigravityParticleHeroSection(
    palette: AgPalette,
    appIconBitmap: ImageBitmap?,
    currentLyric: LyricQuote,
    isActive: Boolean,
    onTapLogo: () -> Unit,
    onPrimaryCheckUpdate: () -> Unit,
    onOpenWebsite: () -> Unit
) {
    var animTime by remember { mutableFloatStateOf(0f) }
    var pointerActive by remember { mutableStateOf(false) }
    var pointerNormX by remember { mutableFloatStateOf(0f) }
    var pointerNormY by remember { mutableFloatStateOf(0f) }
    var heroWidthPx by remember { mutableFloatStateOf(1f) }
    var heroHeightPx by remember { mutableFloatStateOf(1f) }

    val particleCount = 156
    val refX = remember { FloatArray(particleCount) }
    val refY = remember { FloatArray(particleCount) }
    val scaleState = remember { FloatArray(particleCount) { 0.35f } }

    remember {
        val cols = 13
        val rows = 12
        var idx = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val h1 = sin(r * 12.9898 + c * 78.233) * 43758.5453
                val h2 = sin(r * 39.346 + c * 11.135) * 24634.6345
                val jx = (h1 - floor(h1)).toFloat() - 0.5f
                val jy = (h2 - floor(h2)).toFloat() - 0.5f
                refX[idx] = (((c + 0.5f + jx * 0.88f) / cols) * 2f - 1f) * 1.15f
                refY[idx] = (((r + 0.5f + jy * 0.88f) / rows) * 2f - 1f) * 1.10f
                idx++
            }
        }
        true
    }

    var ringCenterX by remember { mutableFloatStateOf(0f) }
    var ringCenterY by remember { mutableFloatStateOf(0f) }

    // 仅在 Hero 可见且前台活跃时推进帧循环，滑出视口或退后台即自动暂停省电
    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.045f)
                lastNanos = frameNanos
                animTime += dt
                val idleX = sin(animTime * 0.55f) * 0.22f
                val idleY = cos(animTime * 0.42f) * 0.14f
                val tx = if (pointerActive) pointerNormX else idleX
                val ty = if (pointerActive) pointerNormY else idleY
                val lerpRate = if (pointerActive) 0.09f else 0.035f
                ringCenterX += (tx - ringCenterX) * lerpRate
                ringCenterY += (ty - ringCenterY) * lerpRate
            }
        }
    }

    var tapCount by remember { mutableIntStateOf(0) }
    val logoInteraction = remember { MutableInteractionSource() }
    val logoPressed by logoInteraction.collectIsPressedAsState()
    val logoScale by animateFloatAsState(
        targetValue = if (logoPressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 540f),
        label = "AgHeroLogoScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                heroWidthPx = coords.size.width.toFloat().coerceAtLeast(1f)
                heroHeightPx = coords.size.height.toFloat().coerceAtLeast(1f)
            }
            // 非消费手势观察：跟随指尖移动引力环，但绝不拦截父级 verticalScroll 或按钮点击
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    pointerNormX = ((down.position.x / heroWidthPx) * 2f - 1f) * 0.72f
                    pointerNormY = ((down.position.y / heroHeightPx) * 2f - 1f) * 0.72f
                    pointerActive = true
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val activeChange = event.changes.firstOrNull { it.pressed }
                        if (activeChange != null) {
                            pointerNormX = ((activeChange.position.x / heroWidthPx) * 2f - 1f) * 0.72f
                            pointerNormY = ((activeChange.position.y / heroHeightPx) * 2f - 1f) * 0.72f
                        } else {
                            pointerActive = false
                            break
                        }
                    }
                }
            }
            .padding(top = 14.dp, bottom = 8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 4.dp)
        ) {
            val w = size.width
            val h = size.height
            val ringRadius = 0.56f + sin(animTime * 0.95f) * 0.06f + cos(animTime * 2.2f) * 0.03f
            val ringW1 = 0.28f
            val ringW2 = 0.13f

            for (i in 0 until particleCount) {
                val rx = refX[i]
                val ry = refY[i]
                val dx = rx - ringCenterX
                val dy = ry - ringCenterY
                val dist = hypot(dx, dy).coerceAtLeast(0.001f)

                val waveX = sin(rx * 5.8f + animTime * 1.15f) * 0.022f
                val waveY = cos(ry * 5.8f + animTime * 0.92f) * 0.022f

                val bandOuter = agSmoothstep(ringRadius - ringW1 * 1.6f, ringRadius, dist) -
                    agSmoothstep(ringRadius, ringRadius + ringW1, dist)
                val bandSharp = agSmoothstep(ringRadius - ringW2 * 1.7f, ringRadius, dist) -
                    agSmoothstep(ringRadius, ringRadius + ringW2, dist)
                val innerSoft = agSmoothstep(ringRadius + ringW2, ringRadius, dist) * 0.18f

                val centerKeepOut = agSmoothstep(0.18f, 0.54f, hypot(rx, ry))
                val targetScale = (0.18f + bandOuter.pow(1.6f) * 0.85f + bandSharp.pow(2.0f) * 1.35f + innerSoft) *
                    (0.32f + 0.68f * centerKeepOut)

                val nextScale = scaleState[i] + (targetScale - scaleState[i]) * 0.20f
                scaleState[i] = nextScale

                val pull = max(0f, bandSharp).pow(0.75f) * 0.10f
                val pxNorm = rx + waveX + (dx / dist) * pull
                val pyNorm = ry + waveY + (dy / dist) * pull

                val cx = (pxNorm * 0.48f + 0.5f) * w
                val cy = (pyNorm * 0.48f + 0.5f) * h

                val colorWave = ((sin(rx * 1.8f + ry * 1.4f + animTime * 0.45f) + 1f) * 0.5f).coerceIn(0f, 1f)
                val particleColor = if (colorWave < 0.62f) {
                    lerp(palette.particleA, palette.particleB, colorWave / 0.62f)
                } else {
                    lerp(palette.particleB, palette.particleC, (colorWave - 0.62f) / 0.38f)
                }
                val baseAlpha = if (palette.isDark) {
                    (0.20f + nextScale * 0.46f).coerceIn(0.15f, 0.85f)
                } else {
                    (0.16f + nextScale * 0.42f).coerceIn(0.12f, 0.78f)
                }
                val alpha = baseAlpha * (0.28f + 0.72f * centerKeepOut)

                val pillLen = (5.dp.toPx() * (0.6f + nextScale * 0.9f)).coerceIn(3.dp.toPx(), 13.dp.toPx())
                val pillThick = (2.1.dp.toPx() * (0.65f + nextScale * 0.55f)).coerceIn(1.5.dp.toPx(), 4.2.dp.toPx())
                val angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() +
                    sin(rx * 4.5f + animTime * 0.8f) * 26f

                rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = particleColor.copy(alpha = alpha),
                        topLeft = Offset(cx - pillLen / 2f, cy - pillThick / 2f),
                        size = Size(pillLen, pillThick),
                        cornerRadius = CornerRadius(pillThick / 2f, pillThick / 2f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                    }
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = palette.accentBlue.copy(alpha = 0.28f),
                        spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.45f else 0.22f)
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = logoInteraction,
                        indication = null
                    ) {
                        tapCount++
                        onTapLogo()
                    }
            ) {
                if (appIconBitmap != null) {
                    Image(
                        bitmap = appIconBitmap,
                        contentDescription = "课轨图标",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Text(
                text = "课轨 ClassTrack",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.inkMuted
            )

            Text(
                text = "把每一周的课表\n装进一张黑胶唱片",
                fontSize = 27.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.7).sp,
                textAlign = TextAlign.Center,
                color = palette.ink
            )

            Text(
                text = "纯本地运行 · 无广告 · 120Hz 原生设计",
                fontSize = 12.5.sp,
                color = palette.inkSubtle,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPrimaryCheckUpdate,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primaryBtnBg,
                        contentColor = palette.primaryBtnInk
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text("立即检查更新", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                val webPillShape = RoundedCornerShape(999.dp)
                Surface(
                    modifier = Modifier.pressScaleClickable(
                        pressedScale = 0.94f,
                        clipShape = webPillShape,
                        onClick = onOpenWebsite
                    ),
                    shape = webPillShape,
                    color = palette.surfacePill
                ) {
                    Text(
                        text = "在线介绍页 ↗",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.ink,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = tapCount > 0,
                enter = scaleIn(spring(dampingRatio = 0.68f, stiffness = 520f)) +
                    fadeIn(tween(180)) +
                    expandVertically(spring(dampingRatio = 0.85f, stiffness = 480f)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(140))
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.badgeOverlayBg,
                    border = BorderStroke(0.6.dp, palette.outline)
                ) {
                    Text(
                        text = "♪ ${currentLyric.songTitle}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = palette.accentBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AntigravityBentoStatsSection(
    palette: AgPalette,
    courseCount: Int,
    totalWeeks: Int,
    themeTotalCount: Int,
    versionName: String,
    versionCode: Long
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AntigravityStatBentoCell(
                palette = palette,
                label = "已存课程",
                value = "$courseCount 门",
                hint = "共 $totalWeeks 周学期跨度",
                dotColor = palette.particleA,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            AntigravityStatBentoCell(
                palette = palette,
                label = "主题曲库",
                value = "$themeTotalCount 套",
                hint = "内置 7 套 + 自定义",
                dotColor = palette.particleB,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AntigravityStatBentoCell(
                palette = palette,
                label = "当前版本",
                value = "v$versionName",
                hint = "Build #$versionCode",
                dotColor = palette.particleC,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            AntigravityStatBentoCell(
                palette = palette,
                label = "数据架构",
                value = "纯本地",
                hint = "SQLite · 零账号上传",
                dotColor = palette.accentBlue,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun AntigravityStatBentoCell(
    palette: AgPalette,
    label: String,
    value: String,
    hint: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = palette.surfaceContainer,
        border = BorderStroke(0.5.dp, palette.outlineSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.inkSubtle
                )
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = hint,
                fontSize = 11.sp,
                color = palette.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InteractiveDotMorphChamber(
    palette: AgPalette,
    isActive: Boolean
) {
    var mode by remember { mutableStateOf(MorphShapeMode.VINYL) }
    val pointCount = 84

    val vinylTargets = remember { buildMorphTargets(MorphShapeMode.VINYL, pointCount) }
    val waveTargets = remember { buildMorphTargets(MorphShapeMode.WAVE, pointCount) }
    val gridTargets = remember { buildMorphTargets(MorphShapeMode.GRID, pointCount) }

    val posX = remember { FloatArray(pointCount) { vinylTargets[it * 2] } }
    val posY = remember { FloatArray(pointCount) { vinylTargets[it * 2 + 1] } }
    var animTime by remember { mutableFloatStateOf(0f) }
    val spinHintRotation = remember { Animatable(0f) }

    val activeTargets = when (mode) {
        MorphShapeMode.VINYL -> vinylTargets
        MorphShapeMode.WAVE -> waveTargets
        MorphShapeMode.GRID -> gridTargets
    }
    val latestTargets by rememberUpdatedState(activeTargets)

    // 切换形态时旋转提示图标 180°，而不重启主帧循环，避免切换瞬间微顿挫
    var lastModeOrdinal by remember { mutableIntStateOf(mode.ordinal) }
    LaunchedEffect(mode) {
        if (lastModeOrdinal != mode.ordinal) {
            lastModeOrdinal = mode.ordinal
            val start = spinHintRotation.value % 360f
            spinHintRotation.snapTo(start)
            spinHintRotation.animateTo(
                targetValue = start + 180f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
            )
        }
    }

    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.045f)
                lastNanos = frameNanos
                animTime += dt
                val lerpSpeed = (dt * 7.5f).coerceIn(0.06f, 0.25f)
                val targets = latestTargets
                for (i in 0 until pointCount) {
                    val tx = targets[i * 2]
                    val ty = targets[i * 2 + 1]
                    posX[i] += (tx - posX[i]) * lerpSpeed
                    posY[i] += (ty - posY[i]) * lerpSpeed
                }
            }
        }
    }

    val chamberShape = RoundedCornerShape(24.dp)
    val morphShadowColorState = rememberUpdatedState(
        Color.Black.copy(alpha = if (palette.isDark) 0.30f else 0.06f)
    )
    val morphTopGlowColor = palette.accentBlue.copy(alpha = if (palette.isDark) 0.11f else 0.055f)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .agSoftElevationShadow(
                cornerRadius = 24.dp,
                ambientRadius = if (palette.isDark) 9.dp else 7.dp,
                ambientOffsetY = if (palette.isDark) 4.dp else 3.dp,
                ambientColorProvider = { morphShadowColorState.value }
            )
            .pressScaleClickable(
                pressedScale = 0.985f,
                clipShape = chamberShape,
                onClick = {
                    val entries = MorphShapeMode.entries
                    mode = entries[(mode.ordinal + 1) % entries.size]
                }
            ),
        shape = chamberShape,
        color = palette.surfaceContainer,
        border = BorderStroke(0.7.dp, palette.outline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .drawWithCache {
                    val w = size.width
                    val topAuroraBrush = Brush.radialGradient(
                        colors = listOf(morphTopGlowColor, Color.Transparent),
                        center = Offset(w * 0.5f, 0f),
                        radius = (w * 0.72f).coerceAtLeast(24f)
                    )
                    onDrawBehind {
                        drawRect(brush = topAuroraBrush)
                    }
                }
                .padding(16.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 18.dp, bottom = 14.dp)
            ) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                val radiusScale = min(size.width, size.height) * 0.46f

                for (i in 0 until pointCount) {
                    val floatOffX = sin(animTime * 1.4f + i * 0.37f) * 1.8.dp.toPx()
                    val floatOffY = cos(animTime * 1.15f + i * 0.53f) * 1.8.dp.toPx()
                    val x = cx + posX[i] * radiusScale + floatOffX
                    val y = cy + posY[i] * radiusScale + floatOffY
                    val color = when (i % 4) {
                        0 -> palette.particleA
                        1 -> palette.accentBlue
                        2 -> palette.particleB
                        else -> palette.particleC
                    }
                    val dotR = if (i % 5 == 0) 3.4.dp.toPx() else 2.6.dp.toPx()
                    drawCircle(
                        color = color.copy(alpha = 0.88f),
                        radius = dotR,
                        center = Offset(x, y)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.badgeOverlayBg,
                border = BorderStroke(0.6.dp, palette.outline),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .animateContentSize(spring(dampingRatio = 0.84f, stiffness = 500f))
            ) {
                AnimatedContent(
                    targetState = mode.label,
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 3 }) togetherWith
                            (fadeOut(tween(110)) + slideOutVertically(tween(140)) { -it / 3 })
                    },
                    label = "MorphModeLabel"
                ) { label ->
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.ink,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.badgeOverlayBg,
                border = BorderStroke(0.6.dp, palette.outline),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "轻触切换粒子形态",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.inkMuted
                    )
                    Text(
                        text = "↻",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentBlue,
                        modifier = Modifier.graphicsLayer { rotationZ = spinHintRotation.value }
                    )
                }
            }
        }
    }
}

private fun buildMorphTargets(mode: MorphShapeMode, count: Int): FloatArray {
    val coords = FloatArray(count * 2)
    when (mode) {
        MorphShapeMode.VINYL -> {
            for (i in 0 until count) {
                val (r, theta) = when {
                    i < 42 -> 0.90f to (2.0 * PI * i / 42.0)
                    i < 68 -> 0.56f to (2.0 * PI * (i - 42) / 26.0)
                    else -> 0.24f to (2.0 * PI * (i - 68) / (count - 68).coerceAtLeast(1))
                }
                coords[i * 2] = (r * cos(theta)).toFloat()
                coords[i * 2 + 1] = (r * sin(theta)).toFloat()
            }
        }
        MorphShapeMode.WAVE -> {
            val cols = 12
            val perCol = count / cols
            val heights = floatArrayOf(0.32f, 0.55f, 0.85f, 0.48f, 0.96f, 0.72f, 0.42f, 0.90f, 0.64f, 0.78f, 0.45f, 0.30f)
            var idx = 0
            for (c in 0 until cols) {
                val x = -0.92f + (c.toFloat() / (cols - 1)) * 1.84f
                val maxH = heights[c]
                for (r in 0 until perCol) {
                    if (idx >= count) break
                    val norm = if (perCol == 1) 0f else (r.toFloat() / (perCol - 1)) * 2f - 1f
                    coords[idx * 2] = x
                    coords[idx * 2 + 1] = norm * maxH * 0.82f
                    idx++
                }
            }
            while (idx < count) {
                coords[idx * 2] = 0f
                coords[idx * 2 + 1] = 0f
                idx++
            }
        }
        MorphShapeMode.GRID -> {
            val rows = 12
            val cols = 7
            var idx = 0
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (idx >= count) break
                    val x = -0.82f + (c.toFloat() / (cols - 1)) * 1.64f
                    val y = -0.78f + (r.toFloat() / (rows - 1)) * 1.56f
                    coords[idx * 2] = x
                    coords[idx * 2 + 1] = y
                    idx++
                }
            }
        }
    }
    return coords
}

@Composable
private fun AntigravityDarkUpdateChamber(
    palette: AgPalette,
    versionName: String,
    updateState: AppUpdateState,
    installPermGranted: Boolean,
    isActive: Boolean,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onCancelDownload: () -> Unit,
    onRequestInstallPermission: () -> Unit,
    onInstallNow: () -> Unit,
    onOpenReleasesPage: () -> Unit,
    onResetError: () -> Unit
) {
    var darkAnimTime by remember { mutableFloatStateOf(0f) }
    val darkParticleCount = 68

    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (last == 0L) 0.016f else ((nanos - last) / 1_000_000_000f).coerceIn(0.001f, 0.045f)
                last = nanos
                darkAnimTime += dt
            }
        }
    }

    val chamberShape = RoundedCornerShape(28.dp)
    val otaAmbientColorState = rememberUpdatedState(
        if (palette.isDark) {
            Color.Black.copy(alpha = 0.42f)
        } else {
            palette.accentBlue.copy(alpha = 0.22f)
        }
    )
    val otaKeyColorState = rememberUpdatedState(
        if (palette.isDark) {
            palette.accentBlue.copy(alpha = 0.12f)
        } else {
            Color.Black.copy(alpha = 0.14f)
        }
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .agSoftElevationShadow(
                cornerRadius = 28.dp,
                ambientRadius = 14.dp,
                ambientOffsetY = 6.dp,
                ambientColorProvider = { otaAmbientColorState.value },
                keyRadius = 6.dp,
                keyOffsetY = 2.5.dp,
                keyColorProvider = { otaKeyColorState.value }
            )
            .clip(chamberShape)
            .background(palette.darkChamberBg)
            .then(
                if (palette.isDark) {
                    Modifier.border(0.8.dp, AgDarkChamberOutline, chamberShape)
                } else {
                    Modifier
                }
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x283279F9),
                        Color(0x147189FF),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.25f),
                    radius = (w * 0.85f).coerceAtLeast(40f)
                )
            )
            val cx = w * 0.5f
            val cy = h * 0.45f
            val baseRx = w * 0.42f
            val baseRy = h * 0.38f

            for (i in 0 until darkParticleCount) {
                val baseAngle = (2.0 * PI * i / darkParticleCount).toFloat() + darkAnimTime * 0.14f
                val radialJitter = 0.78f + ((i * 19) % 10) / 22f + sin(darkAnimTime * 1.1f + i) * 0.05f
                val x = cx + cos(baseAngle) * baseRx * radialJitter
                val y = cy + sin(baseAngle) * baseRy * radialJitter
                val color = when (i % 3) {
                    0 -> AgDarkParticleA
                    1 -> AgDarkParticleB
                    else -> AgDarkParticleC
                }
                val len = if (i % 4 == 0) 8.dp.toPx() else 5.dp.toPx()
                val thick = 2.dp.toPx()
                val deg = Math.toDegrees(baseAngle.toDouble()).toFloat() + 90f
                rotate(degrees = deg, pivot = Offset(x, y)) {
                    drawRoundRect(
                        color = color.copy(alpha = if (i % 3 == 0) 0.42f else 0.24f),
                        topLeft = Offset(x - len / 2f, y - thick / 2f),
                        size = Size(len, thick),
                        cornerRadius = CornerRadius(thick / 2f, thick / 2f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(spring(dampingRatio = 0.85f, stiffness = 460f))
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "RELEASE ENGINE · OTA",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AgDarkParticleC
                    )
                    Text(
                        text = "应用内检查与版本更新",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgDarkChamberInk
                    )
                }

                val releasePillShape = RoundedCornerShape(999.dp)
                Surface(
                    modifier = Modifier.pressScaleClickable(
                        pressedScale = 0.92f,
                        clipShape = releasePillShape,
                        onClick = onOpenReleasesPage
                    ),
                    shape = releasePillShape,
                    color = Color(0x1EFFFFFF),
                    border = BorderStroke(0.6.dp, AgDarkChamberOutline)
                ) {
                    Text(
                        text = "Releases ↗",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AgDarkChamberInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // 8 态平滑过渡：仅在状态类型变化时做淡入滑动过渡，下载进度数字更新保持原位流畅推进
            AnimatedContent(
                targetState = updateState,
                contentKey = { it::class },
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 6 }) togetherWith
                        (fadeOut(tween(140)) + slideOutVertically(tween(160)) { -it / 8 })
                },
                label = "OtaUpdateStateMachine"
            ) { state ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (state) {
                        AppUpdateState.Idle -> {
                            Text(
                                text = "当前运行 v$versionName，将连接 GitHub Releases 检测更新并支持应用内下载直装。",
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = AgDarkChamberMuted
                            )
                            Button(
                                onClick = onCheckUpdate,
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = palette.darkChamberBg
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("立即检查更新", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        AppUpdateState.Checking -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Text(
                                    text = "正在同步 GitHub Releases 最新清单…",
                                    fontSize = 13.sp,
                                    color = AgDarkChamberInk
                                )
                            }
                        }

                        is AppUpdateState.UpToDate -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.darkChamberInner,
                                border = BorderStroke(0.8.dp, Color(0x4534D399))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "已是最新版本",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF34D399)
                                        )
                                        Text(
                                            text = "本地 v$versionName 与线上 v${state.checkedVersion} 一致",
                                            fontSize = 11.5.sp,
                                            color = AgDarkChamberMuted
                                        )
                                    }
                                    TextButton(onClick = onCheckUpdate) {
                                        Text("再检查", fontSize = 12.sp, color = Color.White)
                                    }
                                }
                            }
                        }

                        is AppUpdateState.UpdateAvailable -> {
                            val release = state.release
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.darkChamberInner,
                                border = BorderStroke(0.8.dp, AgDarkChamberOutline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "发现新版本 v${release.normalizedVersion}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AgDarkParticleC
                                        )
                                        if (release.apkSizeBytes > 0L) {
                                            Text(
                                                text = AppUpdateManager.formatByteSize(release.apkSizeBytes),
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = AgDarkChamberMuted
                                            )
                                        }
                                    }
                                    if (release.releaseNotes.isNotBlank()) {
                                        Text(
                                            text = release.releaseNotes,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = AgDarkChamberInk.copy(alpha = 0.88f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = 124.dp)
                                                .verticalScroll(rememberScrollState())
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!release.apkDownloadUrl.isNullOrBlank()) {
                                    Button(
                                        onClick = onDownloadUpdate,
                                        shape = RoundedCornerShape(999.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = palette.darkChamberBg
                                        ),
                                        modifier = Modifier.weight(1.45f)
                                    ) {
                                        Text("下载并安装", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedButton(
                                    onClick = onOpenReleasesPage,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(0.9.dp, Color(0x4DFFFFFF)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("网页查看", fontSize = 12.5.sp)
                                }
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
                                label = "OtaDownloadFraction"
                            )
                            val percent = (targetFraction * 100f).toInt()

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "正在下载 v${state.release.normalizedVersion}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AgDarkChamberInk
                                    )
                                    Text(
                                        text = if (hasTotal) {
                                            "$percent% · ${AppUpdateManager.formatByteSize(downloaded)} / ${AppUpdateManager.formatByteSize(total)}"
                                        } else {
                                            AppUpdateManager.formatByteSize(downloaded)
                                        },
                                        fontSize = 11.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = AgDarkParticleC
                                    )
                                }
                                if (hasTotal) {
                                    LinearProgressIndicator(
                                        progress = { smoothFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = AgDarkParticleC,
                                        trackColor = Color(0x28FFFFFF)
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = AgDarkParticleC,
                                        trackColor = Color(0x28FFFFFF)
                                    )
                                }
                                OutlinedButton(
                                    onClick = onCancelDownload,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(0.9.dp, Color(0x4DFFFFFF)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("取消下载", fontSize = 12.5.sp)
                                }
                            }
                        }

                        is AppUpdateState.InstallPermissionRequired -> {
                            AnimatedContent(
                                targetState = installPermGranted,
                                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                                label = "OtaInstallPermissionSubState"
                            ) { granted ->
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = if (granted) {
                                            "安装权限已授权，安装包 v${state.release.normalizedVersion} 随时可装。"
                                        } else {
                                            "安装包已下载完成，需授权「允许来自此来源的应用」后调起系统安装器。"
                                        },
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = AgDarkChamberInk
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (!granted) {
                                            Button(
                                                onClick = onRequestInstallPermission,
                                                shape = RoundedCornerShape(999.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color.White,
                                                    contentColor = palette.darkChamberBg
                                                ),
                                                modifier = Modifier.weight(1.35f)
                                            ) {
                                                Text("前往授权", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = onInstallNow,
                                                shape = RoundedCornerShape(999.dp),
                                                border = BorderStroke(0.9.dp, Color(0x4DFFFFFF)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("尝试安装", fontSize = 12.5.sp)
                                            }
                                        } else {
                                            Button(
                                                onClick = onInstallNow,
                                                shape = RoundedCornerShape(999.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color.White,
                                                    contentColor = palette.darkChamberBg
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    "立即安装 v${state.release.normalizedVersion}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is AppUpdateState.ReadyToInstall -> {
                            Text(
                                text = "安装包 v${state.release.normalizedVersion} 已准备就绪，覆盖安装会保留你的本地课表与自定义主题。",
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = AgDarkChamberMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onInstallNow,
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = palette.darkChamberBg
                                    ),
                                    modifier = Modifier.weight(1.4f)
                                ) {
                                    Text("立即安装更新", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onCheckUpdate,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(0.9.dp, Color(0x4DFFFFFF)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.weight(0.9f)
                                ) {
                                    Text("重查", fontSize = 12.5.sp)
                                }
                            }
                        }

                        is AppUpdateState.Error -> {
                            Text(
                                text = state.message,
                                fontSize = 12.5.sp,
                                color = Color(0xFFFF8A9B)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onResetError()
                                        onCheckUpdate()
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = palette.darkChamberBg
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("重试检查", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onOpenReleasesPage,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(0.9.dp, Color(0x4DFFFFFF)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("前往 Releases", fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AntigravityLinksAndLicenseCard(
    palette: AgPalette,
    versionName: String,
    versionCode: Long,
    osLabel: String,
    showLicenseDetail: Boolean,
    onToggleLicense: () -> Unit,
    onOpenWebsite: () -> Unit,
    onOpenRepo: () -> Unit,
    onOpenIssues: () -> Unit,
    onCopyDiagnostics: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        color = palette.surfaceContainer,
        border = BorderStroke(0.7.dp, palette.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "OPEN SOURCE & DIAGNOSTICS",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = palette.accentBlue
            )

            AntigravityLinkRow(
                palette = palette,
                title = "在线介绍页",
                subtitle = "vataraxl.github.io/ClassTrack",
                trailing = "访问 ↗",
                onClick = onOpenWebsite
            )
            HorizontalDivider(thickness = 0.5.dp, color = palette.outline)
            AntigravityLinkRow(
                palette = palette,
                title = "GitHub 开源仓库",
                subtitle = "查看完整源代码与构建脚本",
                trailing = "GitHub ↗",
                onClick = onOpenRepo
            )
            HorizontalDivider(thickness = 0.5.dp, color = palette.outline)
            AntigravityLinkRow(
                palette = palette,
                title = "问题反馈 / Issues",
                subtitle = "反馈教务适配需求或异常日志",
                trailing = "反馈 ↗",
                onClick = onOpenIssues
            )
            HorizontalDivider(thickness = 0.5.dp, color = palette.outline)
            AntigravityLinkRow(
                palette = palette,
                title = "复制设备诊断信息",
                subtitle = "v$versionName ($versionCode) · Android ${Build.VERSION.RELEASE} · $osLabel",
                trailing = "复制",
                onClick = onCopyDiagnostics
            )
            HorizontalDivider(thickness = 0.5.dp, color = palette.outline)
            AntigravityLinkRow(
                palette = palette,
                title = "开源协议与隐私说明",
                subtitle = "MIT License · 仅主动检查更新或教务导课时联网",
                trailing = if (showLicenseDetail) "收起" else "展开",
                trailingChevronExpanded = showLicenseDetail,
                onClick = onToggleLicense
            )

            AnimatedVisibility(
                visible = showLicenseDetail,
                enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
            ) {
                // 使用无硬框 palette.surfacePill 微凹槽承载协议说明，修复浅色模式下纯白反凸
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfacePill
                ) {
                    Text(
                        text = "MIT License — 课轨 ClassTrack 完全开源且纯本地运行。除非你主动点击检查更新或使用内置教务浏览器登录本校教务，否则应用不会发起任何后台网络请求。",
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        color = palette.inkMuted,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AntigravityLinkRow(
    palette: AgPalette,
    title: String,
    subtitle: String,
    trailing: String,
    trailingChevronExpanded: Boolean? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScaleClickable(
                pressedScale = 0.985f,
                clipShape = RoundedCornerShape(10.dp),
                onClick = onClick
            )
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.ink
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = palette.inkSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = trailing,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.accentBlue
            )
            if (trailingChevronExpanded != null) {
                AnimatedChevronIcon(
                    expanded = trailingChevronExpanded,
                    tint = palette.accentBlue,
                    size = 13.dp,
                    strokeWidth = 1.8.dp
                )
            }
        }
    }
}

/**
 * 1:1 复刻课轨宣传网页 (`docs/index.html`) 页末结构：
 * 顶部分割线 + `Experience every class on vinyl.` 标语 +
 * 撑满屏幕全宽的错位悬浮 `Classᵀrack` 巨幅字标（含标志性蓝圆点 ●）+ 底部开源导航栏（含返回顶部 ↑）。
 */
@Composable
private fun ClassTrackPromoFooter(
    palette: AgPalette,
    isActive: Boolean,
    onOpenRepo: () -> Unit,
    onOpenLicense: () -> Unit,
    onScrollToTop: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
    ) {
        HorizontalDivider(thickness = 0.7.dp, color = palette.outlineSubtle)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. 网页同款英文大字副标 + 开源标识
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Experience every class\non vinyl.",
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.4).sp,
                    color = palette.ink
                )
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "OPEN SOURCE",
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = palette.inkSubtle
                    )
                    Text(
                        text = "Android · Local-First",
                        fontSize = 11.sp,
                        color = palette.inkMuted
                    )
                }
            }

            // 2. 宣传网页 Edge-to-Edge 全宽巨幅字标（T 略微失重上浮 + 右侧微呼吸蓝点 ●）
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                val density = LocalDensity.current
                val widthDp = maxWidth.value
                // 使用 Dp.toSp() 抵消系统字体缩放对通栏展示 Wordmark 物理宽度的影响
                val wordFontSize = with(density) { (maxWidth * 0.178f).toSp() }
                val dotSize = (widthDp * 0.026f).coerceIn(7.5f, 14f).dp

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = palette.ink,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = (-2.6).sp
                                )
                            ) {
                                append("Class")
                            }
                            withStyle(
                                SpanStyle(
                                    color = palette.ink,
                                    fontWeight = FontWeight.Medium,
                                    baselineShift = BaselineShift(0.14f),
                                    letterSpacing = (-2.4).sp
                                )
                            ) {
                                append("T")
                            }
                            withStyle(
                                SpanStyle(
                                    color = palette.ink,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = (-2.6).sp
                                )
                            ) {
                                append("rack")
                            }
                        },
                        fontSize = wordFontSize,
                        lineHeight = wordFontSize * 1.05f,
                        maxLines = 1,
                        softWrap = false
                    )

                    PulsingStatusDot(
                        color = palette.accentBlue,
                        active = isActive,
                        dotSize = dotSize,
                        modifier = Modifier.padding(bottom = (widthDp * 0.012f).coerceIn(3f, 8f).dp)
                    )
                }
            }

            // 3. 宣传网页同款底栏链接（课轨 · ClassTrack | GitHub · MIT License · 返回顶部 ↑）
            val footerLinkShape = RoundedCornerShape(6.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "课轨 · ClassTrack",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.inkSubtle
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GitHub",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.inkMuted,
                        modifier = Modifier
                            .pressScaleClickable(
                                pressedScale = 0.92f,
                                clipShape = footerLinkShape,
                                onClick = onOpenRepo
                            )
                            .padding(horizontal = 3.dp, vertical = 2.dp)
                    )
                    Text(
                        text = "MIT License",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.inkMuted,
                        modifier = Modifier
                            .pressScaleClickable(
                                pressedScale = 0.92f,
                                clipShape = footerLinkShape,
                                onClick = onOpenLicense
                            )
                            .padding(horizontal = 3.dp, vertical = 2.dp)
                    )
                    Text(
                        text = "返回顶部 ↑",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accentBlue,
                        modifier = Modifier
                            .pressScaleClickable(
                                pressedScale = 0.92f,
                                clipShape = footerLinkShape,
                                onClick = onScrollToTop
                            )
                            .padding(horizontal = 3.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * 关于页悬浮顶栏底部向下柔和渐变影（完全独立于应用主题与液态玻璃，仅跟随 AgPalette 明暗）：
 * 顶栏抬升时在底缘向下绘制 fadeHeight 的线性柔和阴影带，零模糊开销、零额外布局占位。
 */
private fun Modifier.agTopBarEdgeShadow(
    isDark: Boolean,
    alphaProvider: () -> Float,
    fadeHeight: Dp = 6.dp
): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val fadePx = fadeHeight.toPx().coerceAtLeast(1f)
    val peakAlpha = if (isDark) 0.30f else 0.06f
    val midAlpha = peakAlpha * 0.36f
    val shadowBrush = Brush.verticalGradient(
        0.0f to Color.Black.copy(alpha = peakAlpha),
        0.45f to Color.Black.copy(alpha = midAlpha),
        1.0f to Color.Transparent,
        startY = h,
        endY = h + fadePx
    )

    onDrawBehind {
        if (w <= 0f) return@onDrawBehind
        val alpha = alphaProvider().coerceIn(0f, 1f)
        if (alpha <= 0.005f) return@onDrawBehind
        drawRect(
            brush = shadowBrush,
            topLeft = Offset(0f, h),
            size = Size(w, fadePx),
            alpha = alpha
        )
    }
}

/**
 * 关于页交互窗与深空 OTA 舱的外沿挖空柔和投影（完全独立于应用液态玻璃模块）：
 * 采用 drawWithCache 缓存内轮廓 Path 与硬件加速 BlurMaskFilter Paint，绘制期调用 API 26 原生
 * nativeCanvas.clipOutPath 挖空内部，彻底避免动态容器上使用 Modifier.shadow / Modifier.dropShadow
 * 导致的软件 Bitmap 缓存泄漏与阴影透脏。
 */
private fun Modifier.agSoftElevationShadow(
    cornerRadius: Dp,
    ambientRadius: Dp,
    ambientOffsetY: Dp,
    ambientColorProvider: () -> Color,
    keyRadius: Dp = 0.dp,
    keyOffsetY: Dp = 0.dp,
    keyColorProvider: (() -> Color)? = null
): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val maxCornerPx = (min(w, h) * 0.5f).coerceAtLeast(0f)
    val cornerPx = cornerRadius.toPx().coerceIn(0f, maxCornerPx)
    val maxBlurCapPx = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.O_MR1) {
        16.dp.toPx()
    } else {
        Float.MAX_VALUE
    }

    val innerRect = RectF(0f, 0f, w, h)
    val innerPath = AndroidPath().apply {
        addRoundRect(innerRect, cornerPx, cornerPx, AndroidPath.Direction.CW)
    }

    val ambBlurPx = (ambientRadius.toPx() * 0.72f).coerceIn(1f, maxBlurCapPx)
    val ambOffsetYPx = ambientOffsetY.toPx()
    val ambPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        style = AndroidPaint.Style.FILL
        maskFilter = BlurMaskFilter(ambBlurPx, BlurMaskFilter.Blur.NORMAL)
    }

    val hasKey = keyColorProvider != null && keyRadius > 0.dp
    val keyOffsetYPx = if (hasKey) keyOffsetY.toPx() else 0f
    val keyPaint = if (hasKey) {
        val keyBlurPx = (keyRadius.toPx() * 0.70f).coerceIn(1f, maxBlurCapPx)
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            style = AndroidPaint.Style.FILL
            maskFilter = BlurMaskFilter(keyBlurPx, BlurMaskFilter.Blur.NORMAL)
        }
    } else {
        null
    }

    onDrawBehind {
        if (w <= 0f || h <= 0f) return@onDrawBehind
        val ambColor = ambientColorProvider()
        val keyColor = keyColorProvider?.invoke() ?: Color.Transparent
        if (ambColor.alpha <= 0.002f && keyColor.alpha <= 0.002f) return@onDrawBehind

        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            val outerSave = nc.save()
            // 精确挖空容器内部，仅在外沿渲染克制柔和投影与氛围晕影
            nc.clipOutPath(innerPath)

            if (ambColor.alpha > 0.002f) {
                ambPaint.color = ambColor.toArgb()
                val ambSave = nc.save()
                nc.translate(0f, ambOffsetYPx)
                nc.drawRoundRect(innerRect, cornerPx, cornerPx, ambPaint)
                nc.restoreToCount(ambSave)
            }

            if (keyPaint != null && keyColor.alpha > 0.002f) {
                keyPaint.color = keyColor.toArgb()
                val keySave = nc.save()
                nc.translate(0f, keyOffsetYPx)
                nc.drawRoundRect(innerRect, cornerPx, cornerPx, keyPaint)
                nc.restoreToCount(keySave)
            }

            nc.restoreToCount(outerSave)
        }
    }
}

private fun agSmoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val denom = (edge1 - edge0).takeIf { it != 0f } ?: 0.0001f
    val t = ((x - edge0) / denom).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

internal fun loadLauncherIconBitmap(context: Context, sizePx: Int): ImageBitmap? {
    return runCatching {
        val drawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher) ?: return null
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    }.getOrNull()
}
