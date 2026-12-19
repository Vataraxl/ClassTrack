package com.classtrack.app.ui.main

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Message
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.classtrack.app.data.CourseImporter
import com.classtrack.app.data.model.DefaultPresets
import com.classtrack.app.data.model.UniversityPortalPreset
import com.classtrack.app.ui.theme.ClassTrackFloatingSurface
import com.classtrack.app.ui.theme.ClassTrackGroupedContainer
import com.classtrack.app.ui.theme.ClassTrackGroupedDivider
import com.classtrack.app.ui.theme.ClassTrackGroupedRow
import com.classtrack.app.ui.theme.ClassTrackTextStyles
import com.classtrack.app.ui.theme.CornerRadii
import com.classtrack.app.ui.theme.LiquidGlassBackdrop
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.SurfaceLevel
import com.classtrack.app.ui.theme.liquidGlassBlendSurface
import com.classtrack.app.ui.theme.liquidGlassEdgeFade
import com.classtrack.app.ui.theme.pressScaleClickable
import com.classtrack.app.ui.theme.tabular
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONTokener

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

/**
 * 内置高校教务智能导课浏览器（支持 Cookie 持久化、穿透多层 iframe 自动抓取课表、桌面/移动 UA 切换及高校快捷导航）
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CampusWebViewImportDialog(
    initialUrl: String,
    universityPortals: List<UniversityPortalPreset> = DefaultPresets.universityPortals,
    onDismiss: () -> Unit,
    onExtractSuccess: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "WebViewChromeGlassBlend"
    )
    var addressInput by remember { mutableStateOf(initialUrl) }
    var activeLoadedUrl by remember { mutableStateOf(initialUrl) }
    var pageTitle by remember { mutableStateOf("教务系统导课") }
    var loadProgress by remember { mutableIntStateOf(0) }
    fun isDesktopPreferred(url: String): Boolean {
        val lower = url.lowercase()
        // bkjw.uibe.edu.cn 属于新版移动端/响应式课表页面，默认走手机视口以完整展示当前学期课表卡片
        if (lower.contains("bkjw.uibe.edu.cn")) return false
        return lower.contains("uibe.edu.cn") ||
            lower.contains("jsxsd") ||
            lower.contains("zhjw") ||
            lower.contains("newjwxt") ||
            lower.contains("bjfu.edu.cn") ||
            lower.contains("jwxt")
    }

    var useDesktopUa by remember { mutableStateOf(if (initialUrl.isNotBlank()) isDesktopPreferred(initialUrl) else true) }
    var showSchoolSelector by remember { mutableStateOf(initialUrl.isBlank()) }
    var detectedCourseCount by remember { mutableIntStateOf(0) }
    var capturedRawJson by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var isExtracting by remember { mutableStateOf(false) }
    var inDialogBannerMessage by remember { mutableStateOf<String?>(null) }
    var retainedBannerMessage by remember { mutableStateOf<String?>(null) }
    if (inDialogBannerMessage != null) {
        retainedBannerMessage = inDialogBannerMessage
    }

    val dialogEnterProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        dialogEnterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.88f, stiffness = 500f)
        )
    }
    LaunchedEffect(inDialogBannerMessage) {
        if (inDialogBannerMessage != null) {
            delay(3200L)
            inDialogBannerMessage = null
        }
    }

    val primaryActionColor = if (visuals.isDark) {
        lerp(colorScheme.primary, colorScheme.surface, 0.08f)
    } else {
        colorScheme.primary
    }

    val isLoading = loadProgress in 1..99
    // 均保留 State<Float> 引用仅在 Draw/GraphicsLayer 阶段读取，杜绝加载与导航期高频重组整棵全屏 Dialog 与 WebView
    val animatedLoadProgressState = animateFloatAsState(
        targetValue = (loadProgress / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "WebViewProgressSmooth"
    )
    val backButtonAlphaState = animateFloatAsState(
        targetValue = if (canGoBack) 1f else 0.42f,
        animationSpec = tween(160),
        label = "WebViewBackAlpha"
    )
    val refreshSpinAngleState: State<Float>? = if (isLoading) {
        val infinite = rememberInfiniteTransition(label = "WebViewRefreshSpin")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "WebViewRefreshDeg"
        )
    } else {
        null
    }

    val navigateToUrl: (String) -> Unit = { rawUrl ->
        val trimmed = rawUrl.trim().replace("newjwxt.bjfu.cn", "newjwxt.bjfu.edu.cn")
        if (trimmed.isNotEmpty()) {
            val normalized = when {
                trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
                trimmed.contains("newjwxt.bjfu.edu.cn") -> "http://$trimmed"
                else -> "https://$trimmed"
            }
            val preferDesktop = isDesktopPreferred(normalized)
            useDesktopUa = preferDesktop
            webViewRef?.settings?.userAgentString = if (preferDesktop) DESKTOP_USER_AGENT else null
            addressInput = normalized
            activeLoadedUrl = normalized
            showSchoolSelector = false
            capturedRawJson = null
            detectedCourseCount = 0
            webViewRef?.loadUrl(normalized)
        }
    }

    // 解码 evaluateJavascript 返回的转义 JSON 字符串
    fun unwrapEvaluateJsString(rawJsResult: String?): String {
        if (rawJsResult.isNullOrBlank() || rawJsResult == "null") return ""
        return runCatching {
            val parsed = JSONTokener(rawJsResult).nextValue()
            parsed?.toString() ?: ""
        }.getOrDefault(rawJsResult.removeSurrounding("\""))
    }

    // 自动探测当前页面（含嵌套 iframe）是否存在课表项
    val probePageTimetable: (WebView?) -> Unit = { wv ->
        wv?.evaluateJavascript(CourseImporter.eduSystemExtractJs) { rawResult ->
            val jsonStr = unwrapEvaluateJsString(rawResult)
            val count = runCatching {
                when {
                    com.classtrack.app.data.TimetableCellParser.looksLikeCellPayload(jsonStr) ->
                        com.classtrack.app.data.TimetableCellParser.parse(jsonStr).size
                    jsonStr.startsWith("[") -> JSONArray(jsonStr).length()
                    else -> 0
                }
            }.getOrDefault(0)
            detectedCourseCount = count
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = dialogEnterProgress.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 28.dp.toPx()
                }
                .background(colorScheme.background)
        ) {
            if (glassBlendState.value > 0.01f) {
                LiquidGlassBackdrop(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = glassBlendState.value }
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // 1. 顶部操作栏（简洁利落的 L3_FLOATING 顶栏 + 0.5dp 发丝底线 + 等高地址输入槽）
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(2f)
                        .liquidGlassEdgeFade(
                            isTopEdge = true,
                            isDark = visuals.isDark,
                            fadeHeight = 5.dp
                        )
                        .liquidGlassBlendSurface(
                            palette = visuals.glassPalette,
                            level = SurfaceLevel.L3_FLOATING,
                            cornerRadii = CornerRadii.Zero,
                            accentColor = colorScheme.primary,
                            classicBackgroundColor = colorScheme.surface.copy(alpha = 0.98f),
                            classicBorderColor = Color.Transparent,
                            classicBorderWidth = 0.dp,
                            glassBlendProvider = { glassBlendState.value }
                        )
                        .drawBehind {
                            val blend = glassBlendState.value.coerceIn(0f, 1f)
                            val classicBottom = visuals.cardBorderColor.copy(alpha = 0.28f)
                            val glassBottom = visuals.glassPalette.specularHighlightTint.copy(
                                alpha = if (visuals.isDark) 0.16f else 0.55f
                            )
                            drawLine(
                                color = lerp(classicBottom, glassBottom, blend),
                                start = Offset(0f, size.height - 0.5.dp.toPx()),
                                end = Offset(size.width, size.height - 0.5.dp.toPx()),
                                strokeWidth = 0.5.dp.toPx()
                            )
                        }
                ) {
                    CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = onDismiss,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "关闭",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                        color = colorScheme.primary
                                    )
                                }

                                AnimatedContent(
                                    targetState = pageTitle,
                                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp),
                                    label = "WebViewTitleSwap"
                                ) { title ->
                                    Text(
                                        text = title,
                                        style = ClassTrackTextStyles.rowTitle,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ToolbarActionButton(
                                        highlighted = showSchoolSelector,
                                        height = 32.dp,
                                        horizontalPadding = 10.dp,
                                        onClick = { showSchoolSelector = !showSchoolSelector }
                                    ) {
                                        Text(
                                            text = "高校列表",
                                            style = ClassTrackTextStyles.caption.copy(fontWeight = FontWeight.Medium),
                                            color = if (showSchoolSelector) colorScheme.primary else colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }

                                    ToolbarActionButton(
                                        height = 32.dp,
                                        horizontalPadding = 10.dp,
                                        onClick = {
                                            useDesktopUa = !useDesktopUa
                                            webViewRef?.settings?.userAgentString = if (useDesktopUa) {
                                                DESKTOP_USER_AGENT
                                            } else {
                                                null
                                            }
                                            webViewRef?.reload()
                                        }
                                    ) {
                                        AnimatedContent(
                                            targetState = useDesktopUa,
                                            transitionSpec = { fadeIn(tween(130)) togetherWith fadeOut(tween(90)) },
                                            label = "WebViewUaLabel"
                                        ) { desktop ->
                                            Text(
                                                text = if (desktop) "桌面版" else "手机版",
                                                style = ClassTrackTextStyles.caption.copy(fontWeight = FontWeight.Medium),
                                                color = colorScheme.onSurface,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            // 等高地址栏行（38dp）：后退 + 刷新 + 柔和无硬框地址槽 + 沉稳「前往」按钮
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ToolbarActionButton(
                                    enabled = canGoBack,
                                    height = 38.dp,
                                    horizontalPadding = 11.dp,
                                    modifier = Modifier.graphicsLayer { alpha = backButtonAlphaState.value },
                                    onClick = {
                                        if (webViewRef?.canGoBack() == true) {
                                            webViewRef?.goBack()
                                        }
                                    }
                                ) {
                                    Text(
                                        text = "←",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = colorScheme.onSurface
                                    )
                                }

                                ToolbarActionButton(
                                    height = 38.dp,
                                    horizontalPadding = 11.dp,
                                    onClick = { webViewRef?.reload() }
                                ) {
                                    Text(
                                        text = "⟳",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.graphicsLayer {
                                            rotationZ = refreshSpinAngleState?.value ?: 0f
                                        }
                                    )
                                }

                                WebViewSoftInputField(
                                    value = addressInput,
                                    onValueChange = { addressInput = it },
                                    placeholder = "输入教务网址或从高校列表选择",
                                    height = 38.dp,
                                    imeAction = ImeAction.Go,
                                    onImeAction = { navigateToUrl(addressInput) },
                                    modifier = Modifier.weight(1f)
                                )

                                Button(
                                    onClick = { navigateToUrl(addressInput) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = primaryActionColor,
                                        contentColor = colorScheme.onPrimary
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 0.dp,
                                        pressedElevation = 0.dp,
                                        focusedElevation = 0.dp,
                                        hoveredElevation = 0.dp,
                                        disabledElevation = 0.dp
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Text(
                                        text = "前往",
                                        style = ClassTrackTextStyles.caption.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                if (showSchoolSelector) {
                    UniversityPickerSubPageDialog(
                        universityPortals = universityPortals,
                        selectedPortalId = universityPortals.firstOrNull {
                            addressInput.contains(
                                it.url.removePrefix("https://").removePrefix("http://").take(12)
                            )
                        }?.id ?: "",
                        onDismiss = { showSchoolSelector = false },
                        onSelectPortal = { preset ->
                            navigateToUrl(preset.url)
                        },
                        onOpenPortalNow = { preset ->
                            navigateToUrl(preset.url)
                        }
                    )
                }

                // 2. WebView 主体 + 顶部叠层进度条（不占布局高度，彻底消除 8dp 抖动）+ L4 Toast 质感浮条
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Crossfade(
                        targetState = activeLoadedUrl.isBlank(),
                        animationSpec = tween(220),
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds(),
                        label = "WebViewOrGuideCrossfade"
                    ) { showGuide ->
                        if (showGuide) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "选择高校教务系统",
                                        style = ClassTrackTextStyles.sectionTitle,
                                        color = colorScheme.onBackground
                                    )
                                    Text(
                                        text = "登录后进入个人课表页，点击底部即可一键导入",
                                        style = ClassTrackTextStyles.bodySecondary,
                                        color = visuals.mutedTextColor
                                    )
                                }

                                ClassTrackGroupedContainer(cornerRadius = 16.dp) {
                                    universityPortals.forEachIndexed { index, preset ->
                                        ClassTrackGroupedRow(
                                            title = "${preset.schoolName} · ${preset.portalLabel}",
                                            subtitle = "${preset.systemType} · ${preset.url}",
                                            showChevron = true,
                                            onClick = { navigateToUrl(preset.url) }
                                        )
                                        if (index < universityPortals.lastIndex) {
                                            ClassTrackGroupedDivider(startIndent = 16.dp)
                                        }
                                    }
                                }
                            }
                        } else {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds(),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    // 开启 Cookie 持久化，登录一次后无需重复登录
                                    val cookieManager = CookieManager.getInstance()
                                    cookieManager.setAcceptCookie(true)
                                    cookieManager.setAcceptThirdPartyCookies(this, true)

                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        databaseEnabled = true
                                        setSupportMultipleWindows(true)
                                        javaScriptCanOpenWindowsAutomatically = true
                                        useWideViewPort = true
                                        loadWithOverviewMode = true
                                        setSupportZoom(true)
                                        builtInZoomControls = true
                                        displayZoomControls = false
                                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                        userAgentString = if (useDesktopUa) DESKTOP_USER_AGENT else null
                                    }

                                    // 注册 JS 桥接，用于捕获异步课表 JSON
                                    addJavascriptInterface(
                                        object {
                                            @JavascriptInterface
                                            fun onCaptureTimetableJson(jsonStr: String) {
                                                if (jsonStr.isNotBlank()) {
                                                    val courses = CourseImporter.parseGenericUniversityApiJson(jsonStr)
                                                    if (courses.isNotEmpty()) {
                                                        post {
                                                            detectedCourseCount = courses.size
                                                            capturedRawJson = jsonStr
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        "ClassTrackBridge"
                                    )

                                    webChromeClient = object : WebChromeClient() {
                                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                            loadProgress = newProgress
                                            if (newProgress == 100) {
                                                probePageTimetable(view)
                                            }
                                        }

                                        override fun onReceivedTitle(view: WebView?, title: String?) {
                                            if (!title.isNullOrBlank()) {
                                                pageTitle = title
                                            }
                                        }

                                        // 彻底修复强智/UIBE 进入课表时 window.open('/jsxsd/xskb/xskb_list.do') 导致的白屏：
                                        // 拦截子窗口创建请求，并将目标 URL 强制重定向至当前宿主 WebView 中加载
                                        override fun onCreateWindow(
                                            view: WebView?,
                                            isDialog: Boolean,
                                            isUserGesture: Boolean,
                                            resultMsg: Message?
                                        ): Boolean {
                                            if (resultMsg == null || view == null) return false
                                            val transport = resultMsg.obj as? WebView.WebViewTransport ?: return false
                                            val tempWebView = WebView(view.context).apply {
                                                webViewClient = object : WebViewClient() {
                                                    override fun shouldOverrideUrlLoading(v: WebView?, request: WebResourceRequest?): Boolean {
                                                        val target = request?.url?.toString() ?: return false
                                                        view.loadUrl(target)
                                                        return true
                                                    }

                                                    @Deprecated("Deprecated in Java")
                                                    override fun shouldOverrideUrlLoading(v: WebView?, url: String?): Boolean {
                                                        if (!url.isNullOrBlank()) {
                                                            view.loadUrl(url)
                                                        }
                                                        return true
                                                    }
                                                }
                                            }
                                            transport.webView = tempWebView
                                            resultMsg.sendToTarget()
                                            return true
                                        }
                                    }

                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            val target = request?.url?.toString() ?: return false
                                            if (target.startsWith("http://") || target.startsWith("https://")) {
                                                addressInput = target
                                                return false
                                            }
                                            return true
                                        }

                                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                            if (!url.isNullOrBlank()) {
                                                addressInput = url
                                                activeLoadedUrl = url
                                            }
                                            canGoBack = view?.canGoBack() == true
                                            // 页面启动即注入 AJAX/Fetch 拦截 Hook
                                            view?.evaluateJavascript(CourseImporter.eduSystemAjaxHookJs, null)
                                            detectedCourseCount = 0
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            canGoBack = view?.canGoBack() == true
                                            CookieManager.getInstance().flush()
                                            view?.evaluateJavascript(CourseImporter.eduSystemAjaxHookJs, null)
                                            probePageTimetable(view)
                                            // 兼容 SPA/Vue 异步渲染的现代教务课表（如 bkjw.uibe.edu.cn），延迟复探一次
                                            view?.postDelayed({ probePageTimetable(view) }, 1500L)
                                        }

                                        @SuppressLint("WebViewClientOnReceivedSslError")
                                        override fun onReceivedSslError(
                                            view: WebView?,
                                            handler: SslErrorHandler?,
                                            error: SslError?
                                        ) {
                                            // 兼容部分高校内网/教务系统自签名证书
                                            handler?.proceed()
                                        }
                                    }

                                    webViewRef = this
                                    loadUrl(activeLoadedUrl)
                                }
                            }
                        )
                    }
                    }

                    // 顶部悬浮平滑加载进度条（叠层绘制，不撑开布局零抖动）
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isLoading,
                        enter = fadeIn(tween(120)),
                        exit = fadeOut(tween(240)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                    ) {
                        LinearProgressIndicator(
                            progress = { animatedLoadProgressState.value },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                        )
                    }

                    // 弹窗内置报错/提醒浮条（对齐全应用 L4 Toast 胶囊质感与无裁切外沿双层影）
                    val bannerAccent = if (visuals.isDark) Color(0xFFFB7185) else Color(0xFFE11D48)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = inDialogBannerMessage != null,
                        enter = slideInVertically(
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 560f),
                            initialOffsetY = { it / 2 }
                        ) + fadeIn(tween(150, easing = FastOutSlowInEasing)) + scaleIn(
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 560f),
                            initialScale = 0.93f
                        ),
                        exit = slideOutVertically(
                            animationSpec = tween(160, easing = FastOutSlowInEasing),
                            targetOffsetY = { it / 2 }
                        ) + fadeOut(tween(140, easing = FastOutSlowInEasing)) + scaleOut(
                            animationSpec = tween(140),
                            targetScale = 0.94f
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .zIndex(5f)
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        val activeMsg = retainedBannerMessage
                        if (activeMsg != null) {
                            ClassTrackFloatingSurface(
                                level = SurfaceLevel.L4_MODAL,
                                shape = RoundedCornerShape(999.dp),
                                tintColor = bannerAccent,
                                accentRimOverride = true,
                                shadowEnabled = true,
                                onClick = { inDialogBannerMessage = null }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .widthIn(min = 168.dp, max = 336.dp)
                                        .padding(start = 11.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    DialogToastAlertBadge(accentColor = bannerAccent)
                                    Text(
                                        text = activeMsg,
                                        style = ClassTrackTextStyles.caption.copy(fontWeight = FontWeight.Medium),
                                        color = colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(
                                        text = "✕",
                                        style = ClassTrackTextStyles.caption,
                                        color = visuals.mutedTextColor
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. 底部一键抓取脚本栏（L3_FLOATING + 0.5dp 发丝顶线 + 沉稳主色导入操作钮）
                val captureStatusColor by animateColorAsState(
                    targetValue = if (detectedCourseCount > 0) {
                        colorScheme.primary
                    } else {
                        colorScheme.onSurface
                    },
                    animationSpec = tween(200),
                    label = "CaptureStatusColor"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(2f)
                        .liquidGlassEdgeFade(
                            isTopEdge = false,
                            isDark = visuals.isDark,
                            fadeHeight = 5.dp
                        )
                        .liquidGlassBlendSurface(
                            palette = visuals.glassPalette,
                            level = SurfaceLevel.L3_FLOATING,
                            cornerRadii = CornerRadii.Zero,
                            accentColor = colorScheme.primary,
                            classicBackgroundColor = colorScheme.surface.copy(alpha = 0.98f),
                            classicBorderColor = Color.Transparent,
                            classicBorderWidth = 0.dp,
                            glassBlendProvider = { glassBlendState.value }
                        )
                        .drawBehind {
                            val blend = glassBlendState.value.coerceIn(0f, 1f)
                            val classicTop = if (visuals.isDark) {
                                Color.White.copy(alpha = 0.10f)
                            } else {
                                visuals.cardBorderColor.copy(alpha = 0.32f)
                            }
                            val glassTop = visuals.glassPalette.specularHighlightTint.copy(
                                alpha = if (visuals.isDark) 0.18f else 0.62f
                            )
                            drawLine(
                                color = lerp(classicTop, glassTop, blend),
                                start = Offset(0f, 0.5.dp.toPx()),
                                end = Offset(size.width, 0.5.dp.toPx()),
                                strokeWidth = 0.5.dp.toPx()
                            )
                        }
                ) {
                    CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedContent(
                                targetState = detectedCourseCount,
                                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(110)) },
                                modifier = Modifier.weight(1f),
                                label = "DetectedCourseBanner"
                            ) { count ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (count > 0) {
                                            "已识别 $count 门课程"
                                        } else {
                                            "打开个人课表页后导入"
                                        },
                                        style = ClassTrackTextStyles.bodySecondary
                                            .tabular()
                                            .copy(fontWeight = FontWeight.SemiBold),
                                        color = captureStatusColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (count > 0) {
                                            "点击右侧按钮即可保存当前课表"
                                        } else {
                                            "未显示时可切换桌面/手机版或刷新"
                                        },
                                        style = ClassTrackTextStyles.caption,
                                        color = visuals.mutedTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            val captureBtnShape = RoundedCornerShape(12.dp)
                            Button(
                                enabled = !isExtracting,
                                shape = captureBtnShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = primaryActionColor,
                                    contentColor = colorScheme.onPrimary
                                ),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = 0.dp,
                                    pressedElevation = 0.dp,
                                    focusedElevation = 0.dp,
                                    hoveredElevation = 0.dp,
                                    disabledElevation = 0.dp
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(42.dp)
                                    .animateContentSize(spring(dampingRatio = 0.84f, stiffness = 520f)),
                                onClick = {
                                    val captured = capturedRawJson
                                    if (!captured.isNullOrBlank()) {
                                        onExtractSuccess(captured)
                                        return@Button
                                    }
                                    val wv = webViewRef
                                    if (wv == null) {
                                        inDialogBannerMessage = "浏览器尚未就绪，请先选择或输入学校教务网址"
                                        onShowMessage("浏览器尚未就绪")
                                        return@Button
                                    }
                                    isExtracting = true
                                    // 第 1 步：执行结构化多 frame 表格提取脚本
                                    wv.evaluateJavascript(CourseImporter.eduSystemExtractJs) { rawJson ->
                                        val unwrappedJson = unwrapEvaluateJsString(rawJson)
                                        val hasStructuredCourses = runCatching {
                                            when {
                                                com.classtrack.app.data.TimetableCellParser.looksLikeCellPayload(unwrappedJson) ->
                                                    com.classtrack.app.data.TimetableCellParser.parse(unwrappedJson).isNotEmpty()
                                                unwrappedJson.startsWith("[") -> JSONArray(unwrappedJson).length() > 0
                                                else -> false
                                            }
                                        }.getOrDefault(false)

                                        if (hasStructuredCourses) {
                                            isExtracting = false
                                            onExtractSuccess(unwrappedJson)
                                        } else {
                                            // 第 2 步：若页面结构特殊，抓取所有 frame 的完整文本与 HTML 交由 Kotlin 解析器处理
                                            val fallbackJs = """
                                                (function() {
                                                    var texts = [];
                                                    function dumpDoc(d) {
                                                        if (!d) return;
                                                        try {
                                                            texts.push(d.body ? (d.body.innerText || '') : '');
                                                            var fs = d.querySelectorAll('iframe, frame');
                                                            for (var i = 0; i < fs.length; i++) {
                                                                try {
                                                                    var sub = fs[i].contentDocument || (fs[i].contentWindow && fs[i].contentWindow.document);
                                                                    if (sub) dumpDoc(sub);
                                                                } catch (e1) {}
                                                            }
                                                        } catch (e) {}
                                                    }
                                                    dumpDoc(document);
                                                    return texts.join('\n');
                                                })();
                                            """.trimIndent()
                                            wv.evaluateJavascript(fallbackJs) { rawFallback ->
                                                isExtracting = false
                                                val fallbackText = unwrapEvaluateJsString(rawFallback)
                                                if (fallbackText.isNotBlank()) {
                                                    onExtractSuccess(fallbackText)
                                                } else {
                                                    inDialogBannerMessage = "当前页面未检测到课表数据，请确认已打开个人课表查询页"
                                                    onShowMessage("当前页面未检测到课表数据，请确认已打开课表查询页")
                                                }
                                            }
                                        }
                                    }
                                }
                            ) {
                                AnimatedContent(
                                    targetState = isExtracting to detectedCourseCount,
                                    transitionSpec = { fadeIn(tween(130)) togetherWith fadeOut(tween(90)) },
                                    label = "CaptureButtonContent"
                                ) { (extracting, count) ->
                                    if (extracting) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 2.dp,
                                                color = colorScheme.onPrimary
                                            )
                                            Text(
                                                text = "抓取中…",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = if (count > 0) {
                                                "导入 ($count 门)"
                                            } else {
                                                "导入课表"
                                            },
                                            style = MaterialTheme.typography.labelLarge
                                                .tabular()
                                                .copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            CookieManager.getInstance().flush()
        }
    }
}

/**
 * 教务浏览器顶栏专用轻量操作按钮（10dp 圆角柔和填充，告别冗余胶囊与霓虹发光描边）
 */
@Composable
private fun ToolbarActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    highlighted: Boolean = false,
    height: Dp = 32.dp,
    horizontalPadding: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val buttonShape = remember { RoundedCornerShape(10.dp) }
    val baseFill = if (visuals.isDark) {
        colorScheme.onSurface.copy(alpha = 0.08f)
    } else {
        colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val activeFill = colorScheme.primary.copy(alpha = if (visuals.isDark) 0.18f else 0.12f)
    val bgColor by animateColorAsState(
        targetValue = if (highlighted) activeFill else baseFill,
        animationSpec = tween(160),
        label = "ToolbarActionBg"
    )

    Box(
        modifier = modifier
            .height(height)
            .pressScaleClickable(
                enabled = enabled,
                pressedScale = 0.94f,
                clipShape = buttonShape,
                onClick = onClick
            )
            .background(bgColor)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * 柔和无硬框输入槽（供教务地址栏与高校目录搜索栏共用，仅聚焦时显现单色细边）
 */
@Composable
private fun WebViewSoftInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
    cornerRadius: Dp = 10.dp,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {}
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val fieldShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val targetFill = if (visuals.isDark) {
        lerp(colorScheme.surface, Color.Black, if (isFocused) 0.16f else 0.28f)
    } else {
        lerp(colorScheme.surface, colorScheme.surfaceVariant, if (isFocused) 0.45f else 0.72f)
    }
    val containerColor by animateColorAsState(
        targetValue = targetFill,
        animationSpec = tween(150),
        label = "WebViewFieldFill"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) {
            colorScheme.primary.copy(alpha = if (visuals.isDark) 0.80f else 0.85f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(150),
        label = "WebViewFieldBorder"
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = true,
        textStyle = ClassTrackTextStyles.bodySecondary.copy(color = colorScheme.onSurface),
        cursorBrush = SolidColor(colorScheme.primary),
        interactionSource = interactionSource,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onGo = { onImeAction() },
            onSearch = { onImeAction() },
            onDone = { onImeAction() }
        ),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .clip(fieldShape)
                    .background(containerColor)
                    .then(
                        if (borderColor.alpha > 0.01f) {
                            Modifier.border(1.1.dp, borderColor, fieldShape)
                        } else {
                            Modifier
                        }
                    )
                    .padding(start = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = ClassTrackTextStyles.bodySecondary,
                            color = visuals.mutedTextColor.copy(alpha = 0.60f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
                AnimatedVisibility(
                    visible = value.isNotEmpty(),
                    enter = scaleIn(spring(dampingRatio = 0.72f, stiffness = 560f)) + fadeIn(tween(120)),
                    exit = scaleOut(tween(100)) + fadeOut(tween(100))
                ) {
                    Text(
                        text = "✕",
                        style = ClassTrackTextStyles.caption,
                        color = visuals.mutedTextColor,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onValueChange("") }
                            .padding(6.dp)
                    )
                }
            }
        }
    )
}

/**
 * 与全应用 ClassTrackFloatingToastHost 视觉一致的左侧语义警示圆徽（零帧分配 drawWithCache）
 */
@Composable
private fun DialogToastAlertBadge(accentColor: Color) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .drawWithCache {
                val cx = size.width / 2f
                val radius = size.minDimension / 2f
                val lineStart = Offset(cx, size.height * 0.28f)
                val lineEnd = Offset(cx, size.height * 0.56f)
                val dotCenter = Offset(cx, size.height * 0.71f)
                val strokePx = 1.9.dp.toPx()
                val dotRadius = 1.15.dp.toPx()
                val haloColor = accentColor.copy(alpha = 0.16f)

                onDrawBehind {
                    drawCircle(color = haloColor, radius = radius)
                    drawLine(
                        color = accentColor,
                        start = lineStart,
                        end = lineEnd,
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = accentColor, radius = dotRadius, center = dotCenter)
                }
            }
    )
}

/**
 * 独立高校目录选择子页面（全面屏 Edge-to-Edge、柔和搜索槽与单层原生分组列表，告别多层套娃边框与重复徽章）
 */
@Composable
fun UniversityPickerSubPageDialog(
    universityPortals: List<UniversityPortalPreset> = DefaultPresets.universityPortals,
    selectedPortalId: String,
    onDismiss: () -> Unit,
    onSelectPortal: (UniversityPortalPreset) -> Unit,
    onOpenPortalNow: (UniversityPortalPreset) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "UniversityPickerGlassBlend"
    )
    var searchQuery by remember { mutableStateOf("") }
    val enterProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.88f, stiffness = 500f)
        )
    }

    val filteredList = remember(searchQuery, universityPortals) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            universityPortals
        } else {
            universityPortals.filter {
                it.schoolName.lowercase().contains(q) ||
                    it.portalLabel.lowercase().contains(q) ||
                    it.url.lowercase().contains(q) ||
                    it.systemType.lowercase().contains(q)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = enterProgress.value
                    alpha = p.coerceIn(0f, 1f)
                    translationX = (1f - p) * 32.dp.toPx()
                }
                .background(colorScheme.background)
        ) {
            if (glassBlendState.value > 0.01f) {
                LiquidGlassBackdrop(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = glassBlendState.value }
                )
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // 顶部子页面导航栏（L3_FLOATING + 0.5dp 发丝底线）
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(2f)
                        .liquidGlassEdgeFade(
                            isTopEdge = true,
                            isDark = visuals.isDark,
                            fadeHeight = 5.dp
                        )
                        .liquidGlassBlendSurface(
                            palette = visuals.glassPalette,
                            level = SurfaceLevel.L3_FLOATING,
                            cornerRadii = CornerRadii.Zero,
                            accentColor = colorScheme.primary,
                            classicBackgroundColor = colorScheme.surface.copy(alpha = 0.98f),
                            classicBorderColor = Color.Transparent,
                            classicBorderWidth = 0.dp,
                            glassBlendProvider = { glassBlendState.value }
                        )
                        .drawBehind {
                            val blend = glassBlendState.value.coerceIn(0f, 1f)
                            val classicBottom = visuals.cardBorderColor.copy(alpha = 0.28f)
                            val glassBottom = visuals.glassPalette.specularHighlightTint.copy(
                                alpha = if (visuals.isDark) 0.16f else 0.55f
                            )
                            drawLine(
                                color = lerp(classicBottom, glassBottom, blend),
                                start = Offset(0f, size.height - 0.5.dp.toPx()),
                                end = Offset(size.width, size.height - 0.5.dp.toPx()),
                                strokeWidth = 0.5.dp.toPx()
                            )
                        }
                ) {
                    CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onDismiss,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "‹ 返回",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                    color = colorScheme.primary
                                )
                            }
                            Text(
                                text = "选择高校",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "${filteredList.size}/${universityPortals.size}",
                                style = ClassTrackTextStyles.caption.tabular(),
                                color = visuals.mutedTextColor,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    WebViewSoftInputField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "搜索高校名称、简称或教务网址",
                        height = 44.dp,
                        cornerRadius = 12.dp,
                        imeAction = ImeAction.Search,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Crossfade(
                    targetState = filteredList.isEmpty(),
                    animationSpec = tween(200),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    label = "UniversitySearchEmptyCrossfade"
                ) { isEmpty ->
                    if (isEmpty) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "未找到匹配的预置高校",
                                    style = ClassTrackTextStyles.rowTitle,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "可返回教务浏览器并在地址栏直接输入网址登录",
                                    style = ClassTrackTextStyles.bodySecondary,
                                    color = visuals.mutedTextColor
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .navigationBarsPadding()
                                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp)
                        ) {
                            val openBtnShape = remember { RoundedCornerShape(10.dp) }
                            ClassTrackGroupedContainer(cornerRadius = 16.dp) {
                                filteredList.forEachIndexed { index, preset ->
                                    val isCurrent = preset.id == selectedPortalId
                                    val rowBg = if (isCurrent) {
                                        colorScheme.primary.copy(alpha = if (visuals.isDark) 0.10f else 0.06f)
                                    } else {
                                        Color.Transparent
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(rowBg)
                                            .clickable {
                                                onSelectPortal(preset)
                                                onDismiss()
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = preset.schoolName,
                                                    style = ClassTrackTextStyles.rowTitle,
                                                    color = colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (isCurrent) {
                                                    Text(
                                                        text = "✓",
                                                        style = ClassTrackTextStyles.bodySecondary.copy(
                                                            fontWeight = FontWeight.SemiBold
                                                        ),
                                                        color = colorScheme.primary
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${preset.portalLabel} · ${preset.systemType}",
                                                style = ClassTrackTextStyles.caption,
                                                color = visuals.mutedTextColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = preset.url,
                                                style = ClassTrackTextStyles.caption,
                                                color = visuals.mutedTextColor.copy(alpha = 0.72f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .height(32.dp)
                                                .pressScaleClickable(
                                                    pressedScale = 0.94f,
                                                    clipShape = openBtnShape,
                                                    onClick = {
                                                        onSelectPortal(preset)
                                                        onDismiss()
                                                        onOpenPortalNow(preset)
                                                    }
                                                )
                                                .background(
                                                    colorScheme.primary.copy(
                                                        alpha = if (visuals.isDark) 0.16f else 0.10f
                                                    )
                                                )
                                                .padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "打开",
                                                style = ClassTrackTextStyles.caption.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = colorScheme.primary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    if (index < filteredList.lastIndex) {
                                        ClassTrackGroupedDivider(startIndent = 16.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
