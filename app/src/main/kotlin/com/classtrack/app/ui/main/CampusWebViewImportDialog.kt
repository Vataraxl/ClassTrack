package com.classtrack.app.ui.main

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Message
import android.view.ViewGroup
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
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.classtrack.app.data.CourseImporter
import com.classtrack.app.data.model.DefaultPresets
import com.classtrack.app.data.model.UniversityPortalPreset
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.pressScaleClickable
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

    val isLoading = loadProgress in 1..99
    val animatedLoadProgress by animateFloatAsState(
        targetValue = (loadProgress / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "WebViewProgressSmooth"
    )
    val backButtonAlpha by animateFloatAsState(
        targetValue = if (canGoBack) 1f else 0.42f,
        animationSpec = tween(160),
        label = "WebViewBackAlpha"
    )
    val refreshSpinAngle = if (isLoading) {
        val infinite = rememberInfiniteTransition(label = "WebViewRefreshSpin")
        val deg by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "WebViewRefreshDeg"
        )
        deg
    } else {
        0f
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
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = dialogEnterProgress.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 28.dp.toPx()
                },
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. 顶部操作栏
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, visuals.cardBorderColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onDismiss,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("✕ 关闭", fontWeight = FontWeight.Bold)
                            }

                            AnimatedContent(
                                targetState = pageTitle,
                                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 6.dp),
                                label = "WebViewTitleSwap"
                            ) { title ->
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = { showSchoolSelector = !showSchoolSelector },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("高校列表", fontSize = 11.sp)
                                }

                                OutlinedButton(
                                    onClick = {
                                        useDesktopUa = !useDesktopUa
                                        webViewRef?.settings?.userAgentString = if (useDesktopUa) {
                                            DESKTOP_USER_AGENT
                                        } else {
                                            null
                                        }
                                        webViewRef?.reload()
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    AnimatedContent(
                                        targetState = useDesktopUa,
                                        transitionSpec = { fadeIn(tween(130)) togetherWith fadeOut(tween(90)) },
                                        label = "WebViewUaLabel"
                                    ) { desktop ->
                                        Text(
                                            text = if (desktop) "桌面版" else "手机版",
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        // 地址栏 + 刷新（加载旋转）+ 后退（可用态透明渐变）+ 一键清空
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (webViewRef?.canGoBack() == true) {
                                        webViewRef?.goBack()
                                    }
                                },
                                enabled = canGoBack,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(38.dp)
                                    .graphicsLayer { alpha = backButtonAlpha }
                            ) {
                                Text("←", fontSize = 13.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    webViewRef?.reload()
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text(
                                    text = "⟳",
                                    fontSize = 13.sp,
                                    modifier = Modifier.graphicsLayer { rotationZ = refreshSpinAngle }
                                )
                            }

                            OutlinedTextField(
                                value = addressInput,
                                onValueChange = { addressInput = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text("输入学校教务网址或从高校列表中选择...", fontSize = 11.sp) },
                                textStyle = MaterialTheme.typography.bodyMedium,
                                trailingIcon = {
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = addressInput.isNotEmpty(),
                                        enter = scaleIn(spring(dampingRatio = 0.72f, stiffness = 560f)) + fadeIn(tween(120)),
                                        exit = scaleOut(tween(100)) + fadeOut(tween(100))
                                    ) {
                                        Text(
                                            text = "✕",
                                            fontSize = 12.sp,
                                            color = visuals.mutedTextColor,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { addressInput = "" }
                                                .padding(6.dp)
                                        )
                                    }
                                }
                            )

                            Button(
                                onClick = { navigateToUrl(addressInput) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text("前往", fontSize = 12.sp)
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

                // 2. WebView 主体 + 顶部叠层进度条（不占布局高度，彻底消除 8dp 抖动）+ 弹窗内提示横幅
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                ) {
                    Crossfade(
                        targetState = activeLoadedUrl.isBlank(),
                        animationSpec = tween(220),
                        label = "WebViewOrGuideCrossfade"
                    ) { showGuide ->
                        if (showGuide) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "请选择学校教务系统或输入网址",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "点击下方入口打开对应教务系统，登录后进入个人课表页，点击底部「导入当前课表」即可读取：",
                                style = MaterialTheme.typography.bodyMedium,
                                color = visuals.mutedTextColor
                            )
                            universityPortals.forEach { preset ->
                                Surface(
                                    onClick = { navigateToUrl(preset.url) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, visuals.cardBorderColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${preset.schoolName} · ${preset.portalLabel}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${preset.systemType} | ${preset.url}",
                                                fontSize = 11.sp,
                                                color = visuals.mutedTextColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "前往",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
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
                            progress = { animatedLoadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                        )
                    }

                    // 弹窗内置状态/报错浮条（避免被全屏 Dialog 窗口遮挡主界面 Toast）
                    androidx.compose.animation.AnimatedVisibility(
                        visible = inDialogBannerMessage != null,
                        enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(140)) + fadeOut(tween(120)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { inDialogBannerMessage = null }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = inDialogBannerMessage.orEmpty(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "✕",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }

                // 3. 底部一键抓取脚本栏（补齐状态切换动画、抓取中 Loading 与宽度平滑过渡）
                val captureStatusColor by animateColorAsState(
                    targetValue = if (detectedCourseCount > 0) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    animationSpec = tween(200),
                    label = "CaptureStatusColor"
                )
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, visuals.cardBorderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedContent(
                            targetState = detectedCourseCount,
                            transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(110)) },
                            modifier = Modifier.weight(1f),
                            label = "DetectedCourseBanner"
                        ) { count ->
                            Column {
                                Text(
                                    text = if (count > 0) {
                                        "已识别到 $count 门课程"
                                    } else {
                                        "请登录教务系统并打开「个人课表」页"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = captureStatusColor
                                )
                                Text(
                                    text = if (count > 0) {
                                        "点击右侧按钮即可保存当前课表"
                                    } else {
                                        "若未显示课表，请先进入个人课表页或点击上方刷新"
                                    },
                                    fontSize = 10.sp,
                                    color = visuals.mutedTextColor
                                )
                            }
                        }

                        Button(
                            enabled = !isExtracting,
                            modifier = Modifier.animateContentSize(spring(dampingRatio = 0.84f, stiffness = 520f)),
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
                                            modifier = Modifier.size(13.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Text("抓取中…", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Text(
                                        text = if (count > 0) {
                                            "导入当前课表 ($count 门)"
                                        } else {
                                            "导入当前课表"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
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
 * 独立高校目录选择子页面（平滑入场、LazyColumn animateItem 过滤补间、搜索清空钮与卡片状态渐变）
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
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = enterProgress.value
                    alpha = p.coerceIn(0f, 1f)
                    translationX = (1f - p) * 32.dp.toPx()
                },
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 顶部子页面导航栏
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, visuals.cardBorderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("← 返回", fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "选择高校教务系统",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "共 ${filteredList.size}/${universityPortals.size} 所",
                            fontSize = 11.sp,
                            color = visuals.mutedTextColor
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("搜索学校名称、简称或教务网址") },
                        placeholder = { Text("例如：北京林业大学 / newjwxt / 强智...", fontSize = 12.sp) },
                        trailingIcon = {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = searchQuery.isNotEmpty(),
                                enter = scaleIn(spring(dampingRatio = 0.72f, stiffness = 560f)) + fadeIn(tween(120)),
                                exit = scaleOut(tween(100)) + fadeOut(tween(100))
                            ) {
                                Text(
                                    text = "✕",
                                    fontSize = 12.sp,
                                    color = visuals.mutedTextColor,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { searchQuery = "" }
                                        .padding(6.dp)
                                )
                            }
                        }
                    )

                    Text(
                        text = "点击学校可设为常用入口，点击右侧按钮直接进入教务系统：",
                        fontSize = 11.sp,
                        color = visuals.mutedTextColor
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
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "未找到匹配的预置高校",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "可返回教务浏览器并在地址栏直接输入学校教务网址登录抓取。",
                                    fontSize = 12.sp,
                                    color = visuals.mutedTextColor
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                items = filteredList,
                                key = { it.id }
                            ) { preset ->
                                val isCurrent = preset.id == selectedPortalId
                                val cardBg by animateColorAsState(
                                    targetValue = if (isCurrent) {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    animationSpec = tween(180),
                                    label = "PortalCardBg"
                                )
                                val borderWidth by animateDpAsState(
                                    targetValue = if (isCurrent) 1.8.dp else 1.dp,
                                    animationSpec = tween(180),
                                    label = "PortalCardBorderWidth"
                                )
                                val borderColor by animateColorAsState(
                                    targetValue = if (isCurrent) MaterialTheme.colorScheme.primary else visuals.cardBorderColor,
                                    animationSpec = tween(180),
                                    label = "PortalCardBorderColor"
                                )
                                val cardShape = RoundedCornerShape(12.dp)

                                Surface(
                                    shape = cardShape,
                                    color = cardBg,
                                    border = BorderStroke(width = borderWidth, color = borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateItem(
                                            fadeInSpec = tween(160),
                                            placementSpec = spring(dampingRatio = 0.85f, stiffness = 480f),
                                            fadeOutSpec = tween(120)
                                        )
                                        .pressScaleClickable(
                                            pressedScale = 0.975f,
                                            clipShape = cardShape
                                        ) {
                                            onSelectPortal(preset)
                                            onDismiss()
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = preset.schoolName,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    androidx.compose.animation.AnimatedVisibility(
                                                        visible = isCurrent,
                                                        enter = scaleIn(spring(dampingRatio = 0.72f, stiffness = 560f)) + fadeIn(tween(130)),
                                                        exit = scaleOut(tween(100)) + fadeOut(tween(100))
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                                        ) {
                                                            Text(
                                                                text = "当前已选",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = "${preset.portalLabel} · ${preset.systemType}",
                                                    fontSize = 12.sp,
                                                    color = visuals.mutedTextColor
                                                )
                                                Text(
                                                    text = preset.url,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    onSelectPortal(preset)
                                                    onDismiss()
                                                },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) {
                                                Text(
                                                    text = if (isCurrent) "✓ 已选为主展示" else "选定此高校",
                                                    fontSize = 11.sp
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Button(
                                                onClick = {
                                                    onSelectPortal(preset)
                                                    onDismiss()
                                                    onOpenPortalNow(preset)
                                                },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) {
                                                Text("立即导课 →", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
    }
}
