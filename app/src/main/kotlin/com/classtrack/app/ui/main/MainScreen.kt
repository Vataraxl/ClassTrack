package com.classtrack.app.ui.main

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.ScheduleViewMode
import com.classtrack.app.system.AppUpdateState
import com.classtrack.app.system.LiveCapsuleOsFamily
import com.classtrack.app.ui.theme.AnimatedChevronIcon
import com.classtrack.app.ui.theme.ClassTrackSubSurface
import com.classtrack.app.ui.theme.ClassTrackTheme
import com.classtrack.app.ui.theme.ClassTrackVisuals
import com.classtrack.app.ui.theme.CornerRadii
import com.classtrack.app.ui.theme.LiquidGlassBackdrop
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.LocalIsTabActive
import com.classtrack.app.ui.theme.PulsingStatusDot
import com.classtrack.app.ui.theme.SlidingSegmentedPillBar
import com.classtrack.app.ui.theme.SurfaceLevel
import com.classtrack.app.ui.theme.liquidGlassBlendSurface
import com.classtrack.app.ui.theme.liquidGlassEdgeFade
import com.classtrack.app.ui.theme.liquidGlassElevationShadow
import com.classtrack.app.ui.theme.pressScaleClickable
import kotlin.math.roundToInt

@Composable
fun MainScreen(
    viewModel: MainScreenViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val artistTheme by viewModel.artistTheme.collectAsStateWithLifecycle()
    val customThemeConfig by viewModel.customThemeConfig.collectAsStateWithLifecycle()
    val customThemes by viewModel.customThemes.collectAsStateWithLifecycle()
    val selectedPortalId by viewModel.selectedPortalId.collectAsStateWithLifecycle()
    val recentPortalIds by viewModel.recentPortalIds.collectAsStateWithLifecycle()
    val viewingWeek by viewModel.viewingWeek.collectAsStateWithLifecycle()
    val currentWeek by viewModel.currentWeek.collectAsStateWithLifecycle()
    val totalWeeks by viewModel.totalWeeks.collectAsStateWithLifecycle()
    val maxSections by viewModel.maxSections.collectAsStateWithLifecycle()
    val selectedDayOfWeek by viewModel.selectedDayOfWeek.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val timeSlots by viewModel.timeSlots.collectAsStateWithLifecycle()
    val currentLyric by viewModel.currentLyric.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val showCourseDialog by viewModel.showCourseDialog.collectAsStateWithLifecycle()
    val showThemeCabinetSheet by viewModel.showThemeCabinetSheet.collectAsStateWithLifecycle()
    val editingCourse by viewModel.editingCourse.collectAsStateWithLifecycle()
    val fluidCloudEnabled by viewModel.fluidCloudEnabled.collectAsStateWithLifecycle()
    val leadMinutes by viewModel.leadMinutes.collectAsStateWithLifecycle()
    val notificationCardStyle by viewModel.notificationCardStyle.collectAsStateWithLifecycle()
    val alarmClockPriorityEnabled by viewModel.alarmClockPriorityEnabled.collectAsStateWithLifecycle()
    val uiStyle by viewModel.uiStyle.collectAsStateWithLifecycle()
    val scheduleViewMode by viewModel.scheduleViewMode.collectAsStateWithLifecycle()
    val nextReminderInfo by viewModel.nextReminderInfo.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()

    // 使用 rememberSaveable 持久化二级页与周次条展开态，避免系统深浅色切换（uiMode 重建）导致页面闪退
    var showWeekStrip by rememberSaveable { mutableStateOf(false) }
    var showAboutPage by rememberSaveable { mutableStateOf(false) }
    val hasAvailableUpdate = updateState is AppUpdateState.UpdateAvailable ||
        updateState is AppUpdateState.ReadyToInstall

    // 记录首个挂载 Tab 与上一次切换方向，使首次访问与复访 Tab 均拥有对称方向感动画
    val initialTab = remember { activeTab }
    var previousTabIndex by remember { mutableIntStateOf(activeTab.ordinal) }
    var lastTransitionDir by remember { mutableStateOf(1f) }
    if (activeTab.ordinal != previousTabIndex) {
        lastTransitionDir = if (activeTab.ordinal > previousTabIndex) 1f else -1f
        previousTabIndex = activeTab.ordinal
    }

    // 真正意义上的常驻内存保活容器：
    // 访问过的 Tab 保留在 Composition 树中，隐藏时通过 layout 不放置节点（0 绘制、0 点击拦截），
    // 彻底解决 AnimatedVisibility 在 exit 后销毁视图树导致的切换卡顿！
    val renderedTabs = remember { mutableStateOf(setOf(activeTab)) }
    if (!renderedTabs.value.contains(activeTab)) {
        renderedTabs.value = renderedTabs.value + activeTab
    }

    LaunchedEffect(activeTab) {
        if (activeTab != MainTab.WEEKLY_GRID) {
            showWeekStrip = false
        }
        if (activeTab != MainTab.SETTINGS) {
            showAboutPage = false
        }
    }

    var pendingOsFamily by remember { mutableStateOf(LiveCapsuleOsFamily.AUTO) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.triggerFluidCloudLivePreview(context, preferredOsFamily = pendingOsFamily)
    }

    val handleTriggerFluidCloud: (LiveCapsuleOsFamily) -> Unit = { osFamily ->
        pendingOsFamily = osFamily
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.triggerFluidCloudLivePreview(context, preferredOsFamily = osFamily)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            viewModel.triggerFluidCloudLivePreview(context, preferredOsFamily = osFamily)
        }
    }

    val view = LocalView.current

    // 仅在用户主动切换「经典纯净 ↔ 液态玻璃」时触发一次轻柔原生触觉反馈（跳过首次进入）
    var previousUiStyle by remember { mutableStateOf(uiStyle) }
    LaunchedEffect(uiStyle) {
        if (previousUiStyle != uiStyle) {
            previousUiStyle = uiStyle
            if (!view.isInEditMode) {
                runCatching {
                    val hapticConstant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.KEYBOARD_TAP
                    }
                    view.performHapticFeedback(hapticConstant)
                }
            }
        }
    }

    ClassTrackTheme(
        artistTheme = artistTheme,
        customThemeConfig = customThemeConfig,
        uiStyle = uiStyle
    ) {
        val visuals = LocalClassTrackVisuals.current

        val isSystemDark = isSystemInDarkTheme()
        val effectiveDarkSystemBars = if (showAboutPage) isSystemDark else visuals.isDark
        // 仅在视图或明暗状态真实变化时同步系统栏图标深浅，避免主题过渡期每帧触发系统栏 IPC
        LaunchedEffect(view, effectiveDarkSystemBars) {
            if (view.isInEditMode) return@LaunchedEffect
            val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !effectiveDarkSystemBars
                isAppearanceLightNavigationBars = !effectiveDarkSystemBars
            }
        }

        // 保留 State<Float> 引用并将读取下沉至 graphicsLayer，避免切风格期间每帧重组 MainScreen 根 Box
        val glassBackdropAlphaState = animateFloatAsState(
            targetValue = if (visuals.isGlass) 1f else 0f,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            label = "GlassBackdropAlpha"
        )
        val shouldShowGlassBackdrop by remember {
            derivedStateOf { glassBackdropAlphaState.value > 0.005f }
        }
        // 由当前 Tab 索引平滑驱动极光焦位轻柔漂移（静止期 0Hz 零唤醒）
        val backdropFocusPhase by animateFloatAsState(
            targetValue = activeTab.ordinal / 3f,
            animationSpec = spring(dampingRatio = 0.88f, stiffness = 260f),
            label = "BackdropFocusPhase"
        )
        val scaffoldBgColor by animateColorAsState(
            targetValue = if (visuals.isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            label = "ScaffoldBgTransition"
        )
        // 二级页滑入时底层主界面做轻柔左移缩放与压暗遮罩，构建空间层级视差
        val aboutParallaxProgress by animateFloatAsState(
            targetValue = if (showAboutPage) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.88f, stiffness = 500f),
            label = "AboutUnderlyingParallax"
        )
        val aboutScrimMaxAlpha = if (visuals.isDark) 0.42f else 0.26f

        Box(modifier = modifier.fillMaxSize()) {
            if (shouldShowGlassBackdrop) {
                LiquidGlassBackdrop(
                    focusPhase = backdropFocusPhase,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = glassBackdropAlphaState.value }
                )
            }

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (aboutParallaxProgress > 0.002f) {
                                translationX = -aboutParallaxProgress * 26.dp.toPx()
                                val scale = 1f - 0.025f * aboutParallaxProgress
                                scaleX = scale
                                scaleY = scale
                            }
                        },
                    containerColor = scaffoldBgColor,
                    topBar = {
                        ClassTrackMinimalTopBar(
                            activeTab = activeTab,
                            scheduleViewMode = scheduleViewMode,
                            viewingWeek = viewingWeek,
                            currentWeek = currentWeek,
                            totalWeeks = totalWeeks,
                            showWeekStrip = showWeekStrip,
                            themeDisplayName = visuals.themeDisplayName,
                            onSelectScheduleViewMode = { mode ->
                                runCatching {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                }
                                viewModel.setScheduleViewMode(mode)
                            },
                            onToggleWeekStrip = { showWeekStrip = !showWeekStrip },
                            onSelectWeek = {
                                viewModel.selectViewingWeek(it)
                                showWeekStrip = false
                            },
                            onReturnToCurrentWeek = {
                                viewModel.returnToCurrentWeek()
                                showWeekStrip = false
                            },
                            onCycleTheme = { viewModel.openThemeCabinetSheet() },
                            onAddCourse = { viewModel.openAddCourseDialog() }
                        )
                    },
                    bottomBar = {
                        ClassTrackMinimalBottomBar(
                            activeTab = activeTab,
                            hasAvailableUpdate = hasAvailableUpdate,
                            onSelectTab = { targetTab ->
                                if (targetTab != activeTab) {
                                    runCatching {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    }
                                    viewModel.selectTab(targetTab)
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        MainTab.entries.forEach { tab ->
                            if (renderedTabs.value.contains(tab)) {
                                KeepAliveTabLayer(
                                    isActive = tab == activeTab,
                                    startAlreadyVisible = tab == initialTab,
                                    transitionDir = lastTransitionDir
                                ) {
                                    when (tab) {
                                        MainTab.WEEKLY_GRID -> {
                                            AnimatedContent(
                                                targetState = scheduleViewMode,
                                                transitionSpec = {
                                                    (fadeIn(tween(180)) + scaleIn(
                                                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 560f),
                                                        initialScale = 0.985f
                                                    )) togetherWith (fadeOut(tween(120)) + scaleOut(
                                                        animationSpec = tween(120),
                                                        targetScale = 0.985f
                                                    ))
                                                },
                                                label = "ScheduleViewModeSwitch"
                                            ) { mode ->
                                                when (mode) {
                                                    ScheduleViewMode.WEEK -> {
                                                        WeeklyGridSection(
                                                            viewingWeek = viewingWeek,
                                                            currentWeek = currentWeek,
                                                            totalWeeks = totalWeeks,
                                                            maxSections = maxSections,
                                                            selectedDayOfWeek = selectedDayOfWeek,
                                                            courses = courses,
                                                            timeSlots = timeSlots,
                                                            lyricQuote = currentLyric,
                                                            onNextLyric = { viewModel.nextLyricQuote() },
                                                            onOpenThemeCabinet = { viewModel.openThemeCabinetSheet() },
                                                            onChangeWeek = { viewModel.changeWeek(it) },
                                                            onSelectWeek = { viewModel.selectViewingWeek(it) },
                                                            onReturnToCurrentWeek = { viewModel.returnToCurrentWeek() },
                                                            onSetAsCurrentWeek = { viewModel.setActualCurrentWeek(it) },
                                                            onSelectDay = { viewModel.selectDayOfWeek(it) },
                                                            onOpenDayView = { day -> viewModel.openDayView(day) },
                                                            onEditCourse = { viewModel.openEditCourseDialog(it) },
                                                            onAddCourseAt = { day, sec ->
                                                                viewModel.openAddCourseDialog(
                                                                    defaultDay = day,
                                                                    defaultStartSection = sec
                                                                )
                                                            }
                                                        )
                                                    }

                                                    ScheduleViewMode.DAY -> {
                                                        DayScheduleSection(
                                                            viewingWeek = viewingWeek,
                                                            currentWeek = currentWeek,
                                                            selectedDayOfWeek = selectedDayOfWeek,
                                                            courses = courses,
                                                            timeSlots = timeSlots,
                                                            lyricQuote = currentLyric,
                                                            onNextLyric = { viewModel.nextLyricQuote() },
                                                            onOpenThemeCabinet = { viewModel.openThemeCabinetSheet() },
                                                            onSelectDay = { viewModel.selectDayOfWeek(it) },
                                                            onReturnToCurrentWeek = { viewModel.returnToCurrentWeek() },
                                                            onSetAsCurrentWeek = { viewModel.setActualCurrentWeek(it) },
                                                            onReturnToToday = { viewModel.returnToToday() },
                                                            onEditCourse = { viewModel.openEditCourseDialog(it) },
                                                            onAddCourseForDay = { day ->
                                                                viewModel.openAddCourseDialog(defaultDay = day)
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        MainTab.IMPORT_CENTER -> {
                                            ImportCenterSection(
                                                selectedPortalId = selectedPortalId,
                                                recentPortalIds = recentPortalIds,
                                                onSelectPortal = { viewModel.selectPortal(it) },
                                                onImportRawText = { viewModel.importScheduleFromText(it) },
                                                onApplyImportResult = { viewModel.applyImportResult(it) },
                                                onExportBackupJson = { viewModel.exportScheduleBackupJson() },
                                                onExportShareToken = { viewModel.exportScheduleShareToken() },
                                                onBuildDeepSeekSchedulePrompt = { viewModel.buildDeepSeekScheduleJsonPrompt() },
                                                onClearAllCourses = { viewModel.clearAllCourses() },
                                                onShowMessage = { viewModel.showMessage(it) }
                                            )
                                        }

                                        MainTab.THEME_STUDIO -> {
                                            ThemeStudioSection(
                                                currentTheme = artistTheme,
                                                uiStyle = uiStyle,
                                                customThemeConfig = customThemeConfig,
                                                customThemes = customThemes,
                                                onSelectTheme = { viewModel.setArtistTheme(it) },
                                                onSelectUiStyle = { viewModel.setUiStyle(it) },
                                                onSelectCustomTheme = { viewModel.selectCustomTheme(it) },
                                                onDeleteCustomTheme = { viewModel.deleteCustomTheme(it) },
                                                onUpdateCustomTheme = { viewModel.updateCustomTheme(it) },
                                                onExportCustomThemeToken = { viewModel.exportCustomThemeShareToken(it) },
                                                onImportThemeJson = { viewModel.importThemeFromJson(it) },
                                                onBuildDeepSeekThemePrompt = { viewModel.buildDeepSeekThemePrompt(it) },
                                                onOpenThemeCabinet = { viewModel.openThemeCabinetSheet() },
                                                onShowMessage = { viewModel.showMessage(it) }
                                            )
                                        }

                                        MainTab.SETTINGS -> {
                                            SettingsSection(
                                                currentWeek = currentWeek,
                                                totalWeeks = totalWeeks,
                                                maxSections = maxSections,
                                                timeSlots = timeSlots,
                                                fluidCloudEnabled = fluidCloudEnabled,
                                                leadMinutes = leadMinutes,
                                                notificationCardStyle = notificationCardStyle,
                                                alarmClockPriorityEnabled = alarmClockPriorityEnabled,
                                                nextReminderInfo = nextReminderInfo,
                                                onChangeCurrentWeek = { viewModel.setActualCurrentWeek(it) },
                                                onChangeTotalWeeks = { viewModel.setTotalWeeks(it) },
                                                onChangeMaxSections = { viewModel.setMaxSections(it) },
                                                onUpdateTimeSlot = { sec, start, end ->
                                                    viewModel.updateSingleTimeSlot(sec, start, end)
                                                },
                                                onUpdateAllTimeSlots = { viewModel.updateTimeSlots(it) },
                                                onResetTimeSlots = { viewModel.resetTimeSlotsToDefault() },
                                                onToggleFluidCloud = { viewModel.setFluidCloudEnabled(it) },
                                                onChangeLeadMinutes = { viewModel.setLeadMinutes(it) },
                                                onSelectNotificationCardStyle = { viewModel.setNotificationCardStyle(it) },
                                                onToggleAlarmClockPriority = { viewModel.setAlarmClockPriorityEnabled(it) },
                                                onTriggerFluidCloudPreview = handleTriggerFluidCloud,
                                                onRefreshAutomaticAlarms = { viewModel.refreshAutomaticAlarms(context) },
                                                hasAvailableUpdate = updateState is AppUpdateState.UpdateAvailable ||
                                                    updateState is AppUpdateState.ReadyToInstall,
                                                onOpenAboutPage = { showAboutPage = true },
                                                onShowMessage = { viewModel.showMessage(it) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showCourseDialog && editingCourse != null) {
                    CourseEditDialog(
                        initialCourse = editingCourse!!,
                        maxSections = maxSections,
                        onDismiss = { viewModel.dismissCourseDialog() },
                        onSave = { viewModel.saveCourse(it) },
                        onDelete = { viewModel.deleteCourse(it) }
                    )
                }

                if (showThemeCabinetSheet) {
                    VinylThemeCabinetBottomSheet(
                        currentTheme = artistTheme,
                        customThemeConfig = customThemeConfig,
                        customThemes = customThemes,
                        onSelectTheme = { viewModel.setArtistTheme(it) },
                        onSelectCustomTheme = { viewModel.selectCustomTheme(it) },
                        onDeleteCustomTheme = { viewModel.deleteCustomTheme(it) },
                        onNavigateToThemeStudio = { viewModel.selectTab(MainTab.THEME_STUDIO) },
                        onDismiss = { viewModel.dismissThemeCabinetSheet() }
                    )
                }

                // 二级页底层景深压暗遮罩（浅色 0.26f / 深色 0.42f，强化 L4 叠层分离感）
                if (aboutParallaxProgress > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(9f)
                            .background(Color.Black.copy(alpha = aboutScrimMaxAlpha * aboutParallaxProgress))
                    )
                }

                // 设置页独立科技感二级页面：「关于课轨」（左外缘补 18.dp 横向柔和投射阴影）
                AnimatedVisibility(
                    visible = showAboutPage,
                    enter = slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 500f),
                        initialOffsetX = { it }
                    ) + fadeIn(tween(180)),
                    exit = slideOutHorizontally(
                        animationSpec = spring(dampingRatio = 0.92f, stiffness = 520f),
                        targetOffsetX = { it }
                    ) + fadeOut(tween(160)),
                    modifier = Modifier.zIndex(10f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithCache {
                                val shadowWidthPx = 18.dp.toPx()
                                val peakAlpha = if (visuals.isDark) 0.34f else 0.24f
                                val leftCastShadowBrush = Brush.horizontalGradient(
                                    0.0f to Color.Transparent,
                                    0.58f to Color.Black.copy(alpha = peakAlpha * 0.36f),
                                    1.0f to Color.Black.copy(alpha = peakAlpha),
                                    startX = -shadowWidthPx,
                                    endX = 0f
                                )
                                onDrawBehind {
                                    drawRect(
                                        brush = leftCastShadowBrush,
                                        topLeft = Offset(-shadowWidthPx, 0f),
                                        size = Size(shadowWidthPx, size.height)
                                    )
                                }
                            }
                    ) {
                        AboutClassTrackPage(
                            courseCount = courses.size,
                            totalWeeks = totalWeeks,
                            builtInThemeCount = ArtistTheme.builtInThemes.size,
                            customThemeCount = customThemes.size,
                            currentLyric = currentLyric,
                            updateState = updateState,
                            onBack = { showAboutPage = false },
                            onCheckUpdate = { viewModel.checkForAppUpdate() },
                            onDownloadUpdate = { viewModel.startDownloadUpdate() },
                            onCancelDownload = { viewModel.cancelDownloadUpdate() },
                            onInstallDownloadedApk = { viewModel.installDownloadedUpdate() },
                            onResetUpdateError = { viewModel.resetUpdateState() },
                            onShowMessage = { msg, type -> viewModel.showMessage(msg, type) }
                        )
                    }
                }

                // 底部居中浮出定制悬浮胶囊消息提醒（替代原生 Snackbar）
                ClassTrackFloatingToastHost(
                    message = bannerMessage,
                    onDismiss = { viewModel.clearBannerMessage() },
                    bottomPadding = if (showAboutPage) 28.dp else 78.dp,
                    forceDarkModeOverride = if (showAboutPage) isSystemDark else null,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .zIndex(20f)
                )
        }
    }
}

/**
 * 后台保活 Tab 的主题快照容器：
 * 使用普通引用对象而非 SnapshotState，确保隐藏态下发稳定旧引用且切回第 1 帧立即可同步最新主题。
 */
private class TabThemeSnapshot(
    var colorScheme: ColorScheme,
    var typography: Typography,
    var visuals: ClassTrackVisuals
)

/**
 * 120Hz 零延迟保活图层容器：
 * - 保持已访问 Tab 的 Composition 节点常驻内存与滚动状态；
 * - 完全隐藏态（!isActive && progress <= 0.004f）同时冻结主题快照并跳过 measure/place，
 *   彻底阻断 3 个不可见后台 Tab 在切主题期间陪跑重组与重测；
 * - 切回前台第 1 帧立即同步最新主题快照（零旧色闪烁），并将进度读取下沉到图层阶段。
 */
@Composable
private fun KeepAliveTabLayer(
    isActive: Boolean,
    startAlreadyVisible: Boolean,
    transitionDir: Float,
    content: @Composable () -> Unit
) {
    val progressAnim = remember { Animatable(if (startAlreadyVisible) 1f else 0f) }
    var slideSign by remember { mutableStateOf(if (isActive) transitionDir else -transitionDir) }

    LaunchedEffect(isActive) {
        slideSign = if (isActive) transitionDir else -transitionDir
        progressAnim.animateTo(
            targetValue = if (isActive) 1f else 0f,
            animationSpec = spring(
                dampingRatio = 0.88f,
                stiffness = 620f
            )
        )
    }

    // 仅在跨越可见阈值边界时翻转一次，避免切页动画期间触发 KeepAliveTabLayer 自身逐帧重组
    val isVisibleForTransition by remember {
        derivedStateOf { progressAnim.value > 0.004f }
    }
    val shouldTrackTheme = isActive || isVisibleForTransition

    val currentColorScheme = MaterialTheme.colorScheme
    val currentTypography = MaterialTheme.typography
    val currentVisuals = LocalClassTrackVisuals.current

    val snapshotHolder = remember {
        TabThemeSnapshot(
            colorScheme = currentColorScheme,
            typography = currentTypography,
            visuals = currentVisuals
        )
    }
    if (shouldTrackTheme) {
        snapshotHolder.colorScheme = currentColorScheme
        snapshotHolder.typography = currentTypography
        snapshotHolder.visuals = currentVisuals
    }

    val frozenColorScheme = snapshotHolder.colorScheme
    val frozenTypography = snapshotHolder.typography
    val frozenVisuals = snapshotHolder.visuals

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(if (isActive) 1f else 0f)
            .layout { measurable, constraints ->
                if (!isActive && !isVisibleForTransition) {
                    // 完全隐藏态：跳过子树测量与放置，保留 Composition 槽位与内部滚动状态
                    layout(0, 0) {}
                } else {
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, placeable.height) {
                        placeable.placeWithLayer(0, 0) {
                            val progress = progressAnim.value
                            val maxSlidePx = 18.dp.toPx()
                            alpha = progress.coerceIn(0f, 1f)
                            translationX = (1f - progress) * maxSlidePx * slideSign
                            val s = 0.986f + 0.014f * progress
                            scaleX = s
                            scaleY = s
                        }
                    }
                }
            }
    ) {
        // 向下提供冻结/实时主题快照与前台激活态，既防止后台 Tab 陪跑重组又停转后台常驻动效
        MaterialTheme(
            colorScheme = frozenColorScheme,
            typography = frozenTypography
        ) {
            CompositionLocalProvider(
                LocalClassTrackVisuals provides frozenVisuals,
                LocalIsTabActive provides isActive
            ) {
                content()
            }
        }
    }
}

/**
 * 瑞士现代网格排版顶栏：
 * 去除繁琐的双重边框与廉价胶囊堆砌，以呼吸感留白、大字重标题与高响应微缩按钮构建旗舰视觉。
 */
@Composable
private fun ClassTrackMinimalTopBar(
    activeTab: MainTab,
    scheduleViewMode: ScheduleViewMode,
    viewingWeek: Int,
    currentWeek: Int,
    totalWeeks: Int,
    showWeekStrip: Boolean,
    themeDisplayName: String,
    onSelectScheduleViewMode: (ScheduleViewMode) -> Unit,
    onToggleWeekStrip: () -> Unit,
    onSelectWeek: (Int) -> Unit,
    onReturnToCurrentWeek: () -> Unit,
    onCycleTheme: () -> Unit,
    onAddCourse: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val isCurrentWeek = viewingWeek == currentWeek
    val isWeeklyGridTab = activeTab == MainTab.WEEKLY_GRID

    // 仅在 Draw 阶段 Lambda 读取 glassBlend，避免 220ms 过渡期触发顶栏子树重组
    val topGlassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "TopBarGlassBlend"
    )
    val classicTopBg = colorScheme.surface.copy(alpha = 0.96f)
    val bottomLineColor by animateColorAsState(
        targetValue = if (visuals.isGlass) {
            visuals.glassPalette.specularHighlightTint.copy(alpha = if (visuals.isDark) 0.22f else 0.78f)
        } else {
            visuals.cardBorderColor.copy(alpha = 0.50f)
        },
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "TopBarBottomLine"
    )

    // 单背景节点：L3_FLOATING 光学表面 + 底部 6.dp 向下柔影渐变带（零模糊开销）
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassEdgeFade(
                isTopEdge = true,
                isDark = visuals.isDark,
                alphaProvider = { 0.82f + 0.18f * topGlassBlendState.value },
                fadeHeight = 6.dp
            )
            .liquidGlassBlendSurface(
                palette = visuals.glassPalette,
                level = SurfaceLevel.L3_FLOATING,
                cornerRadii = CornerRadii.Zero,
                accentColor = colorScheme.primary,
                classicBackgroundColor = classicTopBg,
                classicBorderColor = Color.Transparent,
                classicBorderWidth = 0.dp,
                glassBlendProvider = { topGlassBlendState.value }
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧主标题随 Tab 平滑切换，课表页含周次滚动数字与旋转折叠箭头
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        (fadeIn(tween(160, delayMillis = 60)) + slideInVertically(tween(180, delayMillis = 60)) { it / 4 })
                            .togetherWith(
                                fadeOut(tween(90)) + slideOutVertically(tween(90)) { -it / 4 }
                            )
                            .using(SizeTransform(clip = false))
                    },
                    modifier = Modifier.weight(1f, fill = false),
                    label = "TopBarLeftTitle"
                ) { tab ->
                    if (tab == MainTab.WEEKLY_GRID) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .pressScaleClickable(
                                        pressedScale = 0.95f,
                                        clipShape = RoundedCornerShape(10.dp),
                                        onClick = onToggleWeekStrip
                                    )
                                    .padding(vertical = 2.dp, horizontal = 4.dp)
                            ) {
                                AnimatedContent(
                                    targetState = viewingWeek,
                                    transitionSpec = {
                                        val dir = if (targetState >= initialState) 1 else -1
                                        (slideInVertically(spring(dampingRatio = 0.85f, stiffness = 540f)) { dir * it / 2 } + fadeIn(tween(140))) togetherWith
                                            (slideOutVertically(tween(110)) { -dir * it / 2 } + fadeOut(tween(90)))
                                    },
                                    label = "ViewingWeekRoll"
                                ) { week ->
                                    Text(
                                        text = "第 $week 周",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.5).sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                AnimatedChevronIcon(
                                    expanded = showWeekStrip,
                                    tint = visuals.mutedTextColor,
                                    size = 13.dp,
                                    strokeWidth = 1.8.dp
                                )
                            }

                            val pillBg by animateColorAsState(
                                targetValue = if (isCurrentWeek) {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (visuals.isGlass) 0.50f else 0.80f)
                                } else {
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)
                                },
                                animationSpec = tween(180),
                                label = "WeekStatusPillBg"
                            )
                            val pillTextColor by animateColorAsState(
                                targetValue = if (isCurrentWeek) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                },
                                animationSpec = tween(180),
                                label = "WeekStatusPillText"
                            )

                            Surface(
                                modifier = Modifier
                                    .animateContentSize(spring(dampingRatio = 0.85f, stiffness = 520f))
                                    .pressScaleClickable(
                                        pressedScale = 0.92f,
                                        clipShape = RoundedCornerShape(999.dp)
                                    ) {
                                        if (!isCurrentWeek) onReturnToCurrentWeek() else onToggleWeekStrip()
                                    },
                                shape = RoundedCornerShape(999.dp),
                                color = pillBg
                            ) {
                                AnimatedContent(
                                    targetState = isCurrentWeek,
                                    transitionSpec = { fadeIn(tween(130)) togetherWith fadeOut(tween(90)) },
                                    label = "WeekStatusPillLabel"
                                ) { current ->
                                    Text(
                                        text = if (current) "本周" else "回本周",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        color = pillTextColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp, end = 8.dp)
                        ) {
                            Text(
                                text = when (tab) {
                                    MainTab.WEEKLY_GRID -> "课表"
                                    MainTab.IMPORT_CENTER -> "导课与备份"
                                    MainTab.THEME_STUDIO -> "主题"
                                    MainTab.SETTINGS -> "设置"
                                },
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.4).sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "课轨",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // 右侧操作区：整体原子切换（先淡出旧组再淡入新组，杜绝横向裁切与按钮重叠）
                AnimatedContent(
                    targetState = isWeeklyGridTab,
                    contentAlignment = Alignment.CenterEnd,
                    transitionSpec = {
                        (fadeIn(tween(160, delayMillis = 75)) + scaleIn(
                            initialScale = 0.94f,
                            animationSpec = tween(180, delayMillis = 75, easing = FastOutSlowInEasing)
                        )).togetherWith(
                            fadeOut(tween(90)) + scaleOut(
                                targetScale = 0.94f,
                                animationSpec = tween(90)
                            )
                        ).using(SizeTransform(clip = false))
                    },
                    label = "TopBarRightActions"
                ) { weeklyTab ->
                    if (weeklyTab) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            SlidingSegmentedPillBar(
                                items = ScheduleViewMode.entries,
                                selectedIndex = scheduleViewMode.ordinal,
                                labelProvider = { it.label },
                                onSelect = { _, mode -> onSelectScheduleViewMode(mode) },
                                containerColor = visuals.recessedSurfaceColor(colorScheme),
                                indicatorColor = colorScheme.primary,
                                selectedTextColor = colorScheme.onPrimary,
                                unselectedTextColor = visuals.mutedTextColor,
                                modifier = Modifier.width(74.dp),
                                height = 29.dp,
                                innerPadding = 2.5.dp,
                                fontSize = 11.sp,
                                useGlassStyle = visuals.isGlass
                            )

                            val themeInteraction = remember { MutableInteractionSource() }
                            val isThemePressed by themeInteraction.collectIsPressedAsState()
                            val themeScale by animateFloatAsState(
                                targetValue = if (isThemePressed) 0.92f else 1f,
                                animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
                                label = "WeeklyThemeBtnScale"
                            )
                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = themeScale
                                        scaleY = themeScale
                                    }
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .liquidGlassBlendSurface(
                                        palette = visuals.glassPalette,
                                        level = SurfaceLevel.L3_SUBTLE_FLOAT,
                                        shape = CircleShape,
                                        accentColor = colorScheme.primary,
                                        classicBackgroundColor = visuals.recessedSurfaceColor(colorScheme),
                                        classicBorderColor = visuals.cardBorderColor.copy(
                                            alpha = if (visuals.isDark) 0.50f else 0.45f
                                        ),
                                        classicBorderWidth = 0.6.dp,
                                        glassBlendProvider = { topGlassBlendState.value }
                                    )
                                    .clickable(
                                        interactionSource = themeInteraction,
                                        indication = null,
                                        onClick = onCycleTheme
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                VinylRecordDisc(
                                    primaryColor = colorScheme.primary,
                                    secondaryColor = colorScheme.secondary,
                                    size = 18.dp,
                                    spinning = false
                                )
                            }

                            val addInteraction = remember { MutableInteractionSource() }
                            val isAddPressed by addInteraction.collectIsPressedAsState()
                            val addScale by animateFloatAsState(
                                targetValue = if (isAddPressed) 0.92f else 1f,
                                animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
                                label = "AddBtnScale"
                            )
                            val addCtaShape = remember { RoundedCornerShape(999.dp) }
                            val addCtaPrimary = colorScheme.primary
                            val addCtaSpecular = visuals.glassPalette.specularHighlightTint
                            val addCtaIsDark = visuals.isDark
                            // 顶栏唯一主操作（L3 Primary CTA）：外沿挖空微影 + 顶部光学柔高光与细折射边
                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = addScale
                                        scaleY = addScale
                                    }
                                    .liquidGlassElevationShadow(
                                        shape = addCtaShape,
                                        palette = visuals.glassPalette,
                                        level = SurfaceLevel.L3_SUBTLE_FLOAT,
                                        glassBlendProvider = { topGlassBlendState.value },
                                        classicShadowAlpha = if (addCtaIsDark) 0.22f else 0.08f,
                                        shadowTintColor = addCtaPrimary
                                    )
                                    .clip(addCtaShape)
                                    .drawWithCache {
                                        val w = size.width
                                        val h = size.height
                                        val r = (minOf(w, h) * 0.5f).coerceAtLeast(0f)
                                        val sheenBrush = Brush.verticalGradient(
                                            colors = listOf(
                                                addCtaSpecular.copy(alpha = if (addCtaIsDark) 0.24f else 0.34f),
                                                Color.Transparent
                                            ),
                                            startY = 0f,
                                            endY = (h * 0.52f).coerceAtLeast(1f)
                                        )
                                        val rimWidthPx = 0.65.dp.toPx()
                                        val halfRim = rimWidthPx * 0.5f
                                        val rimRadius = (r - halfRim).coerceAtLeast(0f)
                                        val rimPath = Path().apply {
                                            addRoundRect(
                                                RoundRect(
                                                    left = halfRim,
                                                    top = halfRim,
                                                    right = (w - halfRim).coerceAtLeast(halfRim),
                                                    bottom = (h - halfRim).coerceAtLeast(halfRim),
                                                    topLeftCornerRadius = CornerRadius(rimRadius, rimRadius),
                                                    topRightCornerRadius = CornerRadius(rimRadius, rimRadius),
                                                    bottomRightCornerRadius = CornerRadius(rimRadius, rimRadius),
                                                    bottomLeftCornerRadius = CornerRadius(rimRadius, rimRadius)
                                                )
                                            )
                                        }
                                        val rimBrush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.36f),
                                                Color.White.copy(alpha = 0.06f)
                                            ),
                                            startY = 0f,
                                            endY = h.coerceAtLeast(1f)
                                        )
                                        val rimStroke = Stroke(width = rimWidthPx)

                                        onDrawBehind {
                                            val blend = topGlassBlendState.value.coerceIn(0f, 1f)
                                            drawRect(color = addCtaPrimary)
                                            drawRect(
                                                brush = sheenBrush,
                                                size = Size(w, h * 0.52f),
                                                alpha = 0.45f + 0.55f * blend
                                            )
                                            drawPath(
                                                path = rimPath,
                                                brush = rimBrush,
                                                alpha = 0.65f + 0.35f * blend,
                                                style = rimStroke
                                            )
                                        }
                                    }
                                    .clickable(
                                        interactionSource = addInteraction,
                                        indication = null,
                                        onClick = onAddCourse
                                    )
                            ) {
                                Text(
                                    text = "+ 加课",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.5.dp)
                                )
                            }
                        }
                    } else {
                        val themeInteraction = remember { MutableInteractionSource() }
                        val isThemePressed by themeInteraction.collectIsPressedAsState()
                        val themeScale by animateFloatAsState(
                            targetValue = if (isThemePressed) 0.93f else 1f,
                            animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
                            label = "OtherThemeBtnScale"
                        )
                        val capsuleShape = remember { RoundedCornerShape(999.dp) }
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = themeScale
                                    scaleY = themeScale
                                }
                                .clip(capsuleShape)
                                .liquidGlassBlendSurface(
                                    palette = visuals.glassPalette,
                                    level = SurfaceLevel.L3_SUBTLE_FLOAT,
                                    shape = capsuleShape,
                                    accentColor = colorScheme.primary,
                                    classicBackgroundColor = visuals.recessedSurfaceColor(colorScheme),
                                    classicBorderColor = visuals.cardBorderColor.copy(
                                        alpha = if (visuals.isDark) 0.50f else 0.45f
                                    ),
                                    classicBorderWidth = 0.6.dp,
                                    glassBlendProvider = { topGlassBlendState.value }
                                )
                                .clickable(
                                    interactionSource = themeInteraction,
                                    indication = null,
                                    onClick = onCycleTheme
                                )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                VinylRecordDisc(
                                    primaryColor = colorScheme.primary,
                                    secondaryColor = colorScheme.secondary,
                                    size = 15.dp,
                                    spinning = false
                                )
                                Text(
                                    text = themeDisplayName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colorScheme.onSurface,
                                    modifier = Modifier.widthIn(max = 96.dp)
                                )
                                AnimatedChevronIcon(
                                    expanded = false,
                                    tint = visuals.mutedTextColor,
                                    size = 10.dp,
                                    strokeWidth = 1.6.dp
                                )
                            }
                        }
                    }
                }
            }

            // 可展开的周次选择滑条
            val weekListState = rememberLazyListState(
                initialFirstVisibleItemIndex = (viewingWeek - 3).coerceAtLeast(0)
            )
            LaunchedEffect(showWeekStrip, viewingWeek) {
                if (showWeekStrip) {
                    weekListState.animateScrollToItem((viewingWeek - 3).coerceAtLeast(0))
                }
            }

            AnimatedVisibility(
                visible = isWeeklyGridTab && showWeekStrip,
                enter = expandVertically(animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f)) +
                    fadeIn(tween(150)),
                exit = shrinkVertically(tween(150)) + fadeOut(tween(120))
            ) {
                // 周次展开滑条升级为 L1 微凹底抽屉槽（默认 0.dp 无硬外框）
                ClassTrackSubSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    recessed = true
                ) {
                    LazyRow(
                        state = weekListState,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(totalWeeks, key = { it + 1 }) { index ->
                            val w = index + 1
                            val isActualCurrent = w == currentWeek
                            val isViewing = w == viewingWeek
                            val chipBg by animateColorAsState(
                                targetValue = when {
                                    isViewing -> colorScheme.primary
                                    isActualCurrent -> colorScheme.primary.copy(alpha = if (visuals.isDark) 0.16f else 0.12f)
                                    else -> colorScheme.surface.copy(alpha = if (visuals.isDark) 0.30f else 0.56f)
                                },
                                animationSpec = tween(160),
                                label = "WeekChipBg_$w"
                            )
                            val chipTextColor by animateColorAsState(
                                targetValue = when {
                                    isViewing -> colorScheme.onPrimary
                                    isActualCurrent -> colorScheme.primary
                                    else -> colorScheme.onSurface
                                },
                                animationSpec = tween(160),
                                label = "WeekChipText_$w"
                            )
                            val chipShape = remember { RoundedCornerShape(10.dp) }
                            val chipInteraction = remember { MutableInteractionSource() }
                            val isChipPressed by chipInteraction.collectIsPressedAsState()
                            val chipScale by animateFloatAsState(
                                targetValue = if (isChipPressed) 0.93f else 1f,
                                animationSpec = spring(dampingRatio = 0.76f, stiffness = 620f),
                                label = "WeekChipScale_$w"
                            )

                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = chipScale
                                        scaleY = chipScale
                                    }
                                    .then(
                                        if (isViewing) {
                                            Modifier.liquidGlassElevationShadow(
                                                shape = chipShape,
                                                palette = visuals.glassPalette,
                                                level = SurfaceLevel.L3_SUBTLE_FLOAT,
                                                glassBlendProvider = { topGlassBlendState.value },
                                                classicShadowAlpha = if (visuals.isDark) 0.18f else 0.06f,
                                                shadowTintColor = colorScheme.primary
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clip(chipShape)
                                    .background(chipBg)
                                    .clickable(
                                        interactionSource = chipInteraction,
                                        indication = androidx.compose.foundation.LocalIndication.current,
                                        onClick = { onSelectWeek(w) }
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "第${w}周",
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isViewing || isActualCurrent) FontWeight.Bold else FontWeight.Medium,
                                        color = chipTextColor
                                    )
                                    Text(
                                        text = if (isActualCurrent) "本周" else "·",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isViewing) {
                                            colorScheme.onPrimary.copy(alpha = 0.85f)
                                        } else if (isActualCurrent) {
                                            colorScheme.primary
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.6.dp,
                color = bottomLineColor
            )
        }
    }
}

/**
 * 旗舰级物理滑动胶囊底部导航栏（经典/液态玻璃统一 68.dp 占位高度，零子树分支、零高度跳变）：
 * - Classic：满宽贴底 + 顶细边 + 向上 6.dp 柔和过渡渐变带（liquidGlassEdgeFade）；
 * - Glass：28.dp 悬浮光学厚玻璃 Dock + 外沿挖空双层漂浮投影（L3_FLOATING）+ 浅色主色折射选中胶囊；
 * - 固定修饰符链 liquidGlassElevationShadow → clip → liquidGlassBlendSurface，杜绝 .then(if) 节点抖动。
 */
@Composable
private fun ClassTrackMinimalBottomBar(
    activeTab: MainTab,
    hasAvailableUpdate: Boolean,
    onSelectTab: (MainTab) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val tabs = MainTab.entries
    val selectedIndex = activeTab.ordinal

    // 保留 State<Float> 引用仅在 Layout/Draw 阶段 Lambda 读取，避免滑块与玻璃过渡触发父容器逐帧重组
    val animatedTabIndexState = animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = 540f
        ),
        label = "SlidingPillIndex"
    )
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarGlassBlend"
    )
    val outerHorizontalPadding by animateDpAsState(
        targetValue = if (visuals.isGlass) 18.dp else 0.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarOuterHPad"
    )
    val outerVerticalPadding by animateDpAsState(
        targetValue = if (visuals.isGlass) 6.dp else 0.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarOuterVPad"
    )
    val dockInnerHorizontalPadding by animateDpAsState(
        targetValue = if (visuals.isGlass) 4.dp else 12.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarInnerHPad"
    )
    val dockInnerVerticalPadding by animateDpAsState(
        targetValue = if (visuals.isGlass) 4.dp else 8.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarInnerVPad"
    )
    val pillHorizontalInset by animateDpAsState(
        targetValue = if (visuals.isGlass) 0.dp else 4.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarPillHInset"
    )
    val barCorner by animateDpAsState(
        targetValue = if (visuals.isGlass) 28.dp else 0.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarCorner"
    )
    val pillCorner by animateDpAsState(
        targetValue = if (visuals.isGlass) 24.dp else 16.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarPillCorner"
    )
    // 修复浅色 Glass 选中胶囊“白压白”问题：浅色采用 primary 0.14f + 0.8.dp primary 0.32f 折射边，深色 primary 0.22f
    val pillBgColorState = animateColorAsState(
        targetValue = when {
            visuals.isGlass && visuals.isDark -> colorScheme.primary.copy(alpha = 0.22f)
            visuals.isGlass -> colorScheme.primary.copy(alpha = 0.14f)
            else -> colorScheme.primary.copy(alpha = 0.13f)
        },
        animationSpec = tween(200),
        label = "BottomBarPillBg"
    )
    val pillBorderColorState = animateColorAsState(
        targetValue = when {
            visuals.isGlass && visuals.isDark -> colorScheme.primary.copy(alpha = 0.36f)
            visuals.isGlass -> colorScheme.primary.copy(alpha = 0.32f)
            else -> Color.Transparent
        },
        animationSpec = tween(200),
        label = "BottomBarPillBorder"
    )

    val barShape = RoundedCornerShape(barCorner)
    val pillShape = RoundedCornerShape(pillCorner)
    val classicSurfaceColor = colorScheme.surface
    val classicTopDividerColor = visuals.cardBorderColor
    val pillSpecularTint = visuals.glassPalette.specularHighlightTint
    val pillIsDark = visuals.isDark

    // 严格保持 .navigationBarsPadding().height(68.dp) 零高度跳变；Classic 顶缘补向上 6.dp 柔和过渡影
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassEdgeFade(
                isTopEdge = false,
                isDark = visuals.isDark,
                alphaProvider = { (1f - glassBlendState.value).coerceIn(0f, 1f) },
                fadeHeight = 6.dp
            )
            .drawBehind {
                val classicAlpha = (1f - glassBlendState.value).coerceIn(0f, 1f)
                if (classicAlpha > 0.005f) {
                    drawRect(color = classicSurfaceColor.copy(alpha = classicAlpha))
                    val dividerPx = 0.5.dp.toPx()
                    drawLine(
                        color = classicTopDividerColor.copy(alpha = 0.65f * classicAlpha),
                        start = Offset(0f, dividerPx * 0.5f),
                        end = Offset(size.width, dividerPx * 0.5f),
                        strokeWidth = dividerPx
                    )
                }
            }
            .navigationBarsPadding()
            .height(68.dp),
        contentAlignment = Alignment.Center
    ) {
        // 固定修饰符链：外沿挖空双层投影 → clip → L3_FLOATING 光学表面，彻底消除 .then(if) 节点分支与 0.5f 边框硬跳
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = outerHorizontalPadding, vertical = outerVerticalPadding)
                .liquidGlassElevationShadow(
                    shape = barShape,
                    palette = visuals.glassPalette,
                    level = SurfaceLevel.L3_FLOATING,
                    glassBlendProvider = { glassBlendState.value },
                    classicShadowAlpha = 0f
                )
                .clip(barShape)
                .liquidGlassBlendSurface(
                    palette = visuals.glassPalette,
                    level = SurfaceLevel.L3_FLOATING,
                    shape = barShape,
                    accentColor = colorScheme.primary,
                    classicBackgroundColor = Color.Transparent,
                    classicBorderColor = Color.Transparent,
                    classicBorderWidth = 0.dp,
                    glassBlendProvider = { glassBlendState.value }
                )
                .padding(horizontal = dockInnerHorizontalPadding, vertical = dockInnerVerticalPadding)
        ) {
            val tabWidth = maxWidth / tabs.size

            // 物理跟随滑动的高亮胶囊底块（带顶高光与主色折射边）
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (tabWidth.toPx() * animatedTabIndexState.value).roundToInt(),
                            y = 0
                        )
                    }
                    .width(tabWidth)
                    .fillMaxHeight()
                    .padding(horizontal = pillHorizontalInset)
                    .clip(pillShape)
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val r = pillCorner.toPx().coerceAtMost(minOf(w, h) * 0.5f)
                        val rimWidthPx = 0.8.dp.toPx()
                        val halfRim = rimWidthPx * 0.5f
                        val rimRadius = (r - halfRim).coerceAtLeast(0f)
                        val rimPath = Path().apply {
                            addRoundRect(
                                RoundRect(
                                    left = halfRim,
                                    top = halfRim,
                                    right = (w - halfRim).coerceAtLeast(halfRim),
                                    bottom = (h - halfRim).coerceAtLeast(halfRim),
                                    topLeftCornerRadius = CornerRadius(rimRadius, rimRadius),
                                    topRightCornerRadius = CornerRadius(rimRadius, rimRadius),
                                    bottomRightCornerRadius = CornerRadius(rimRadius, rimRadius),
                                    bottomLeftCornerRadius = CornerRadius(rimRadius, rimRadius)
                                )
                            )
                        }
                        val rimStroke = Stroke(width = rimWidthPx)
                        val topSheenBrush = Brush.verticalGradient(
                            colors = listOf(
                                pillSpecularTint.copy(alpha = if (pillIsDark) 0.16f else 0.34f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = (h * 0.48f).coerceAtLeast(1f)
                        )
                        val topRimHighlightBrush = Brush.verticalGradient(
                            colors = listOf(
                                pillSpecularTint.copy(alpha = if (pillIsDark) 0.24f else 0.55f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = (h * 0.55f).coerceAtLeast(1f)
                        )

                        onDrawBehind {
                            val blend = glassBlendState.value.coerceIn(0f, 1f)
                            drawRect(color = pillBgColorState.value)
                            drawRect(
                                brush = topSheenBrush,
                                size = Size(w, h * 0.48f),
                                alpha = 0.28f + 0.72f * blend
                            )
                            val borderColor = pillBorderColorState.value
                            if (borderColor.alpha > 0.005f) {
                                drawPath(
                                    path = rimPath,
                                    color = borderColor,
                                    style = rimStroke
                                )
                                if (blend > 0.01f) {
                                    drawPath(
                                        path = rimPath,
                                        brush = topRimHighlightBrush,
                                        alpha = blend,
                                        style = rimStroke
                                    )
                                }
                            }
                        }
                    }
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { tab ->
                    BottomBarTabItem(
                        tab = tab,
                        isSelected = tab == activeTab,
                        showUpdateBadge = tab == MainTab.SETTINGS && hasAvailableUpdate,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBarTabItem(
    tab: MainTab,
    isSelected: Boolean,
    showUpdateBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val itemScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 650f),
        label = "BottomNavItemScale"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            visuals.mutedTextColor
        },
        animationSpec = tween(160),
        label = "BottomNavItemColor"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = itemScale
                scaleY = itemScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            TabVectorIcon(
                tab = tab,
                color = contentColor,
                isSelected = isSelected,
                modifier = Modifier.size(18.dp)
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = showUpdateBadge,
                enter = scaleIn(spring(dampingRatio = 0.65f, stiffness = 560f)) + fadeIn(tween(140)),
                exit = scaleOut(tween(110)) + fadeOut(tween(110)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-4).dp)
            ) {
                PulsingStatusDot(
                    color = MaterialTheme.colorScheme.secondary,
                    active = true,
                    dotSize = 5.dp
                )
            }
        }
        Text(
            text = tab.title,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

/**
 * 极简瑞士几何矢量图标（Canvas 原生绘制，选中态支持线宽、微缩回弹与几何形变插值）
 */
@Composable
private fun TabVectorIcon(
    tab: MainTab,
    color: Color,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val selectProgress by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 540f),
        label = "TabIconMorph"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 560f),
        label = "TabIconPop"
    )

    Canvas(
        modifier = modifier.graphicsLayer {
            scaleX = iconScale
            scaleY = iconScale
        }
    ) {
        val w = size.width
        val h = size.height
        val strokeWidth = (1.6f + 0.4f * selectProgress).dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

        when (tab) {
            MainTab.WEEKLY_GRID -> {
                val gap = w * 0.12f
                val cell = (w - gap) * 0.44f
                val offset = (w - (cell * 2 + gap)) / 2f
                val r = CornerRadius(cell * 0.28f, cell * 0.28f)
                val fillAlpha = selectProgress.coerceIn(0f, 1f)

                if (fillAlpha > 0.02f) {
                    drawRoundRect(
                        color = color.copy(alpha = color.alpha * fillAlpha),
                        topLeft = Offset(offset, offset),
                        size = Size(cell, cell),
                        cornerRadius = r,
                        style = Fill
                    )
                    drawRoundRect(
                        color = color.copy(alpha = color.alpha * fillAlpha),
                        topLeft = Offset(offset + cell + gap, offset + cell + gap),
                        size = Size(cell, cell),
                        cornerRadius = r,
                        style = Fill
                    )
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(offset, offset),
                    size = Size(cell, cell),
                    cornerRadius = r,
                    style = stroke
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(offset + cell + gap, offset),
                    size = Size(cell, cell),
                    cornerRadius = r,
                    style = stroke
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(offset, offset + cell + gap),
                    size = Size(cell, cell),
                    cornerRadius = r,
                    style = stroke
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(offset + cell + gap, offset + cell + gap),
                    size = Size(cell, cell),
                    cornerRadius = r,
                    style = stroke
                )
            }

            MainTab.IMPORT_CENTER -> {
                val cx = w * 0.5f
                val dropOffset = selectProgress * h * 0.04f
                drawLine(
                    color = color,
                    start = Offset(cx, h * 0.14f + dropOffset),
                    end = Offset(cx, h * 0.64f + dropOffset),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(cx - w * 0.22f, h * 0.44f + dropOffset),
                    end = Offset(cx, h * 0.66f + dropOffset),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(cx + w * 0.22f, h * 0.44f + dropOffset),
                    end = Offset(cx, h * 0.66f + dropOffset),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.18f, h * 0.84f),
                    end = Offset(w * 0.82f, h * 0.84f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }

            MainTab.THEME_STUDIO -> {
                drawCircle(
                    color = color,
                    radius = w * 0.40f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = stroke
                )
                drawCircle(
                    color = color,
                    radius = w * (0.12f + 0.05f * selectProgress),
                    center = Offset(w * 0.5f, h * 0.5f)
                )
            }

            MainTab.SETTINGS -> {
                val y1 = h * 0.32f
                val y2 = h * 0.68f
                val knobShift = w * 0.06f * selectProgress
                drawLine(
                    color = color,
                    start = Offset(w * 0.15f, y1),
                    end = Offset(w * 0.85f, y1),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = color,
                    radius = w * 0.13f,
                    center = Offset(w * 0.61f + knobShift, y1)
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.15f, y2),
                    end = Offset(w * 0.85f, y2),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = color,
                    radius = w * 0.13f,
                    center = Offset(w * 0.39f - knobShift, y2)
                )
            }
        }
    }
}
