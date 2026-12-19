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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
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
import com.classtrack.app.ui.theme.ClassTrackTextStyles
import com.classtrack.app.ui.theme.ClassTrackTheme
import com.classtrack.app.ui.theme.ClassTrackVisuals
import com.classtrack.app.ui.theme.GlassThemePalette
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
import com.classtrack.app.ui.theme.tabular
import com.classtrack.app.ui.theme.withDisplayFont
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
    val themeStyleOverride by viewModel.themeStyleOverride.collectAsStateWithLifecycle()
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
        uiStyle = uiStyle,
        styleOverride = themeStyleOverride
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
                                                styleOverride = themeStyleOverride,
                                                onSelectTheme = { viewModel.setArtistTheme(it) },
                                                onSelectUiStyle = { viewModel.setUiStyle(it) },
                                                onSelectCustomTheme = { viewModel.selectCustomTheme(it) },
                                                onDeleteCustomTheme = { viewModel.deleteCustomTheme(it) },
                                                onUpdateCustomTheme = { viewModel.updateCustomTheme(it) },
                                                onExportCustomThemeToken = { viewModel.exportCustomThemeShareToken(it) },
                                                onImportThemeJson = { viewModel.importThemeFromJson(it) },
                                                onBuildDeepSeekThemePrompt = { viewModel.buildDeepSeekThemePrompt(it) },
                                                onOpenThemeCabinet = { viewModel.openThemeCabinetSheet() },
                                                onSetFontOverride = { viewModel.setFontOverride(it) },
                                                onSetCourseCardStyleOverride = { viewModel.setCourseCardStyleOverride(it) },
                                                onSetGridStyleOverride = { viewModel.setGridStyleOverride(it) },
                                                onSetCornerStyleOverride = { viewModel.setCornerStyleOverride(it) },
                                                onResetStyleOverrides = { viewModel.resetThemeStyleOverrides() },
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
                        val weekdayCourseCounts = remember(courses) {
                            IntArray(7).also { counts ->
                                courses.forEach { course ->
                                    if (course.dayOfWeek in 1..7) {
                                        counts[course.dayOfWeek - 1]++
                                    }
                                }
                            }.toList()
                        }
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
                            onShowMessage = { msg, type -> viewModel.showMessage(msg, type) },
                            currentWeek = currentWeek,
                            weekdayCourseCounts = weekdayCourseCounts
                        )
                    }
                }

                // 底部居中浮出定制悬浮胶囊消息提醒（课表页抬高避让 28.dp 微歌词带，杜绝骑压遮挡）
                val toastBottomPadding = when {
                    showAboutPage -> 28.dp
                    activeTab == MainTab.WEEKLY_GRID -> 108.dp
                    else -> 80.dp
                }
                ClassTrackFloatingToastHost(
                    message = bannerMessage,
                    onDismiss = { viewModel.clearBannerMessage() },
                    bottomPadding = toastBottomPadding,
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
            visuals.glassPalette.specularHighlightTint.copy(alpha = if (visuals.isDark) 0.18f else 0.62f)
        } else {
            colorScheme.onSurface.copy(alpha = if (visuals.isDark) 0.08f else 0.06f)
        },
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "TopBarBottomLine"
    )
    val latestPaletteState = rememberUpdatedState(visuals.glassPalette)
    val latestIsDarkState = rememberUpdatedState(visuals.isDark)
    val latestClassicTopBgState = rememberUpdatedState(classicTopBg)

    // 单背景节点：Glass 态保持通透磨砂渐变以完整透出顶部丝绸弥散极光，Classic 态丝滑过渡至实色 surface
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassEdgeFade(
                isTopEdge = true,
                isDark = visuals.isDark,
                alphaProvider = { 0.82f + 0.18f * topGlassBlendState.value },
                fadeHeight = 6.dp
            )
            .drawWithCache {
                var cachedPalette: GlassThemePalette? = null
                var cachedIsDark = false
                var cachedBlend = -1f
                var cachedClassicBg = Color.Unspecified
                var cachedTopBrush: Brush? = null

                onDrawBehind {
                    val blend = topGlassBlendState.value.coerceIn(0f, 1f)
                    val classicBg = latestClassicTopBgState.value
                    if (blend <= 0.005f) {
                        drawRect(color = classicBg)
                    } else {
                        val palette = latestPaletteState.value
                        val isDark = latestIsDarkState.value
                        val topBrush = cachedTopBrush ?: Brush.verticalGradient(
                            listOf(
                                lerp(
                                    classicBg,
                                    palette.glassCoreTop.copy(alpha = if (isDark) 0.36f else 0.42f),
                                    blend
                                ),
                                lerp(
                                    classicBg,
                                    palette.glassCoreBottom.copy(alpha = if (isDark) 0.48f else 0.56f),
                                    blend
                                )
                            )
                        ).also {
                            cachedTopBrush = it
                            cachedPalette = palette
                            cachedIsDark = isDark
                            cachedBlend = blend
                            cachedClassicBg = classicBg
                        }
                        if (cachedPalette != palette ||
                            cachedIsDark != isDark ||
                            cachedBlend != blend ||
                            cachedClassicBg != classicBg
                        ) {
                            val topGlassColor = palette.glassCoreTop.copy(
                                alpha = if (isDark) 0.36f else 0.42f
                            )
                            val bottomGlassColor = palette.glassCoreBottom.copy(
                                alpha = if (isDark) 0.48f else 0.56f
                            )
                            val updatedBrush = Brush.verticalGradient(
                                listOf(
                                    lerp(classicBg, topGlassColor, blend),
                                    lerp(classicBg, bottomGlassColor, blend)
                                )
                            )
                            cachedTopBrush = updatedBrush
                            cachedPalette = palette
                            cachedIsDark = isDark
                            cachedBlend = blend
                            cachedClassicBg = classicBg
                            drawRect(brush = updatedBrush)
                        } else {
                            drawRect(brush = topBrush)
                        }
                    }
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧主标题随 Tab 平滑切换，统一采用 pageDisplay（24sp SemiBold tnum，无负字距挤字）
                // 固定左对齐裁切容器 + weight(1f) 隔离左右约束，彻底消除 SizeTransform 引起的横向漂移、冲边与冲入状态栏
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                        .clipToBounds(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    AnimatedContent(
                        targetState = activeTab,
                        contentAlignment = Alignment.CenterStart,
                        transitionSpec = {
                            (fadeIn(tween(150, delayMillis = 65)) + slideInVertically(
                                animationSpec = tween(170, delayMillis = 65, easing = FastOutSlowInEasing)
                            ) { it / 5 })
                                .togetherWith(
                                    fadeOut(tween(75)) + slideOutVertically(tween(75)) { -it / 6 }
                                )
                                .using(null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = "TopBarLeftTitle"
                    ) { tab ->
                        if (tab == MainTab.WEEKLY_GRID) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .pressScaleClickable(
                                        pressedScale = 0.96f,
                                        clipShape = RoundedCornerShape(10.dp),
                                        onClick = onToggleWeekStrip
                                    )
                                    .padding(vertical = 2.dp, horizontal = 2.dp)
                            ) {
                                AnimatedContent(
                                    targetState = viewingWeek,
                                    contentAlignment = Alignment.CenterStart,
                                    transitionSpec = {
                                        val dir = if (targetState >= initialState) 1 else -1
                                        ((slideInVertically(spring(dampingRatio = 0.85f, stiffness = 540f)) { dir * it / 2 } + fadeIn(tween(140))) togetherWith
                                            (slideOutVertically(tween(110)) { -dir * it / 2 } + fadeOut(tween(90))))
                                            .using(null)
                                    },
                                    modifier = Modifier.weight(1f, fill = false),
                                    label = "ViewingWeekRoll"
                                ) { week ->
                                    Text(
                                        text = "第 $week 周",
                                        style = ClassTrackTextStyles.pageDisplay.withDisplayFont(visuals.fontPreset),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        color = colorScheme.onBackground
                                    )
                                }
                                AnimatedChevronIcon(
                                    expanded = showWeekStrip,
                                    tint = visuals.mutedTextColor,
                                    size = 13.dp,
                                    strokeWidth = 1.7.dp
                                )
                            }
                        } else {
                            Text(
                                text = when (tab) {
                                    MainTab.WEEKLY_GRID -> "课表"
                                    MainTab.IMPORT_CENTER -> "导课与备份"
                                    MainTab.THEME_STUDIO -> "主题"
                                    MainTab.SETTINGS -> "设置"
                                },
                                style = ClassTrackTextStyles.pageDisplay.withDisplayFont(visuals.fontPreset),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                color = colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // 右侧操作区：整体原子切换（移除 SizeTransform，杜绝左右两区宽窄相互拉扯）
                Box(contentAlignment = Alignment.CenterEnd) {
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
                            ).using(null)
                        },
                        label = "TopBarRightActions"
                    ) { weeklyTab ->
                    if (weeklyTab) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // 周|日 分段滑块采用中性浮起表面推杆，克制不抢主色注意力
                            val neutralThumbBg = if (visuals.isDark) {
                                colorScheme.surfaceVariant.copy(alpha = if (visuals.isGlass) 0.90f else 1f)
                            } else {
                                colorScheme.surface.copy(alpha = if (visuals.isGlass) 0.96f else 1f)
                            }
                            SlidingSegmentedPillBar(
                                items = ScheduleViewMode.entries,
                                selectedIndex = scheduleViewMode.ordinal,
                                labelProvider = { it.label },
                                onSelect = { _, mode -> onSelectScheduleViewMode(mode) },
                                containerColor = visuals.recessedSurfaceColor(colorScheme),
                                indicatorColor = neutralThumbBg,
                                selectedTextColor = colorScheme.onSurface,
                                unselectedTextColor = visuals.mutedTextColor,
                                modifier = Modifier.width(64.dp),
                                height = 30.dp,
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
                                        classicBorderColor = colorScheme.onSurface.copy(
                                            alpha = if (visuals.isDark) 0.10f else 0.08f
                                        ),
                                        classicBorderWidth = 0.5.dp,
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

                            // 顶栏「+ 加课」克制柔色胶囊操作（无刺眼荧光实体块与多余高光描边）
                            val addInteraction = remember { MutableInteractionSource() }
                            val isAddPressed by addInteraction.collectIsPressedAsState()
                            val addScale by animateFloatAsState(
                                targetValue = if (isAddPressed) 0.93f else 1f,
                                animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
                                label = "AddBtnScale"
                            )
                            val addCtaShape = remember { RoundedCornerShape(999.dp) }
                            val addSoftBg = colorScheme.primary.copy(
                                alpha = if (visuals.isDark) 0.18f else 0.12f
                            )
                            val addBorderColor = colorScheme.primary.copy(
                                alpha = if (visuals.isDark) 0.24f else 0.18f
                            )
                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = addScale
                                        scaleY = addScale
                                    }
                                    .height(30.dp)
                                    .clip(addCtaShape)
                                    .drawWithCache {
                                        val strokePx = 0.5.dp.toPx()
                                        val halfStroke = strokePx * 0.5f
                                        val stroke = Stroke(width = strokePx)
                                        onDrawBehind {
                                            drawRect(color = addSoftBg)
                                            val r = (minOf(size.width, size.height) * 0.5f - halfStroke).coerceAtLeast(0f)
                                            drawRoundRect(
                                                color = addBorderColor,
                                                topLeft = Offset(halfStroke, halfStroke),
                                                size = Size(
                                                    (size.width - strokePx).coerceAtLeast(0f),
                                                    (size.height - strokePx).coerceAtLeast(0f)
                                                ),
                                                cornerRadius = CornerRadius(r, r),
                                                style = stroke
                                            )
                                        }
                                    }
                                    .clickable(
                                        interactionSource = addInteraction,
                                        indication = null,
                                        onClick = onAddCourse
                                    )
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+ 加课",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    softWrap = false,
                                    color = colorScheme.primary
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
                                    classicBorderColor = colorScheme.onSurface.copy(
                                        alpha = if (visuals.isDark) 0.10f else 0.08f
                                    ),
                                    classicBorderWidth = 0.5.dp,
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
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                VinylRecordDisc(
                                    primaryColor = colorScheme.primary,
                                    secondaryColor = colorScheme.secondary,
                                    size = 15.dp,
                                    spinning = false
                                )
                                Text(
                                    text = themeDisplayName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colorScheme.onSurface,
                                    modifier = Modifier.widthIn(max = 104.dp)
                                )
                                AnimatedChevronIcon(
                                    expanded = false,
                                    tint = visuals.mutedTextColor,
                                    size = 10.dp,
                                    strokeWidth = 1.5.dp
                                )
                            }
                        }
                    }
                    }
                }
            }

            // 可展开的周次选择滑条
            val safeTargetWeekIndex = (viewingWeek - 3).coerceIn(0, (totalWeeks - 1).coerceAtLeast(0))
            val weekListState = rememberLazyListState(
                initialFirstVisibleItemIndex = safeTargetWeekIndex
            )
            LaunchedEffect(showWeekStrip, viewingWeek, totalWeeks) {
                if (showWeekStrip && totalWeeks > 0) {
                    weekListState.animateScrollToItem(safeTargetWeekIndex)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LazyRow(
                            state = weekListState,
                            modifier = Modifier.weight(1f),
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
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "第${w}周",
                                            style = MaterialTheme.typography.labelMedium.tabular().copy(
                                                fontWeight = if (isViewing || isActualCurrent) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                            color = chipTextColor
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (isActualCurrent) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isViewing) {
                                                                colorScheme.onPrimary.copy(alpha = 0.90f)
                                                            } else {
                                                                colorScheme.primary
                                                            }
                                                        )
                                                )
                                            }
                                            Text(
                                                text = if (isActualCurrent) "本周" else "·",
                                                style = ClassTrackTextStyles.axisTime.copy(fontWeight = FontWeight.Medium),
                                                maxLines = 1,
                                                softWrap = false,
                                                color = if (isViewing) {
                                                    colorScheme.onPrimary.copy(alpha = 0.86f)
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

                        // 非本周时在周次选择条末尾常驻「回本周」快捷按钮，无需在列表中翻找本周圆点
                        AnimatedVisibility(
                            visible = !isCurrentWeek,
                            enter = fadeIn(tween(150)) + expandHorizontally(
                                animationSpec = spring(dampingRatio = 0.86f, stiffness = 520f),
                                expandFrom = Alignment.End
                            ),
                            exit = fadeOut(tween(110)) + shrinkHorizontally(
                                animationSpec = tween(130),
                                shrinkTowards = Alignment.End
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .width(0.5.dp)
                                        .height(26.dp)
                                        .background(
                                            colorScheme.onSurface.copy(alpha = if (visuals.isDark) 0.12f else 0.08f)
                                        )
                                )
                                val quickReturnShape = remember { RoundedCornerShape(10.dp) }
                                Surface(
                                    modifier = Modifier.pressScaleClickable(
                                        pressedScale = 0.94f,
                                        clipShape = quickReturnShape,
                                        onClick = onReturnToCurrentWeek
                                    ),
                                    shape = quickReturnShape,
                                    color = colorScheme.primary.copy(alpha = if (visuals.isDark) 0.18f else 0.12f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "回本周",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            softWrap = false,
                                            color = colorScheme.primary
                                        )
                                        Text(
                                            text = "第${currentWeek}周",
                                            style = ClassTrackTextStyles.axisTime.tabular().copy(fontWeight = FontWeight.Medium),
                                            maxLines = 1,
                                            softWrap = false,
                                            color = colorScheme.primary.copy(alpha = 0.82f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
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
        targetValue = if (visuals.isGlass) 6.dp else 10.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarInnerHPad"
    )
    val pillHorizontalInset by animateDpAsState(
        targetValue = if (visuals.isGlass) 8.dp else 10.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarPillHInset"
    )
    val pillVerticalInset by animateDpAsState(
        targetValue = if (visuals.isGlass) 6.dp else 9.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarPillVInset"
    )
    val barCorner by animateDpAsState(
        targetValue = if (visuals.isGlass) 28.dp else 0.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarCorner"
    )
    val pillCorner by animateDpAsState(
        targetValue = if (visuals.isGlass) 16.dp else 14.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "BottomBarPillCorner"
    )
    // 精致克制的低透明主色柔垫（彻底去除 0.8.dp 发光亮边与膨胀玻璃泡泡）
    val pillBgColorState = animateColorAsState(
        targetValue = when {
            visuals.isDark -> colorScheme.primary.copy(alpha = 0.13f)
            else -> colorScheme.primary.copy(alpha = 0.10f)
        },
        animationSpec = tween(200),
        label = "BottomBarPillBg"
    )

    val barShape = RoundedCornerShape(barCorner)
    val pillShape = RoundedCornerShape(pillCorner)
    val classicSurfaceColor = colorScheme.surface
    val classicTopDividerColor = colorScheme.onSurface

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
                        color = classicTopDividerColor.copy(
                            alpha = (if (visuals.isDark) 0.08f else 0.06f) * classicAlpha
                        ),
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
                .padding(horizontal = dockInnerHorizontalPadding)
        ) {
            val tabWidth = maxWidth / tabs.size

            // 精致内缩低透明主色柔垫（物理跟随滑动，零亮边、零膨胀泡泡）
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
                    .padding(horizontal = pillHorizontalInset, vertical = pillVerticalInset)
                    .clip(pillShape)
                    .drawBehind {
                        drawRect(color = pillBgColorState.value)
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
                modifier = Modifier.size(21.dp)
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = showUpdateBadge,
                enter = scaleIn(spring(dampingRatio = 0.65f, stiffness = 560f)) + fadeIn(tween(140)),
                exit = scaleOut(tween(110)) + fadeOut(tween(110)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 5.dp, y = (-3).dp)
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
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = contentColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 3.dp)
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
        targetValue = if (isSelected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 560f),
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
        val strokeWidth = (1.55f + 0.30f * selectProgress).dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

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
