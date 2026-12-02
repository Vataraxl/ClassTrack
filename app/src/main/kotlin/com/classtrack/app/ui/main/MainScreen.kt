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
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
import com.classtrack.app.ui.theme.ClassTrackTheme
import com.classtrack.app.ui.theme.LiquidGlassBackdrop
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.PulsingStatusDot
import com.classtrack.app.ui.theme.SlidingSegmentedPillBar
import com.classtrack.app.ui.theme.UiStyleOpticalTransitionContainer
import com.classtrack.app.ui.theme.liquidGlassSurface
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
    val uiStyleTransition by viewModel.uiStyleTransitionTrigger.collectAsStateWithLifecycle()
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

    UiStyleOpticalTransitionContainer(
        targetUiStyle = uiStyle,
        event = uiStyleTransition,
        onTransitionFinished = { viewModel.clearUiStyleTransition() },
        modifier = modifier.fillMaxSize()
    ) { displayedUiStyle ->
        ClassTrackTheme(
            artistTheme = artistTheme,
            customThemeConfig = customThemeConfig,
            uiStyle = displayedUiStyle
        ) {
            val visuals = LocalClassTrackVisuals.current

            val view = LocalView.current
            val isSystemDark = isSystemInDarkTheme()
            val effectiveDarkSystemBars = if (showAboutPage) isSystemDark else visuals.isDark
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as? Activity)?.window ?: return@SideEffect
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !effectiveDarkSystemBars
                        isAppearanceLightNavigationBars = !effectiveDarkSystemBars
                    }
                }
            }

            val glassBackdropAlpha by animateFloatAsState(
                targetValue = if (visuals.isGlass) 1f else 0f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "GlassBackdropAlpha"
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

            Box(modifier = Modifier.fillMaxSize()) {
                if (glassBackdropAlpha > 0.005f) {
                    LiquidGlassBackdrop(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = glassBackdropAlpha }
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

                // 二级页底层景深压暗遮罩
                if (aboutParallaxProgress > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(9f)
                            .background(Color.Black.copy(alpha = 0.24f * aboutParallaxProgress))
                    )
                }

                // 设置页独立科技感二级页面：「关于课轨」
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
}

/**
 * 120Hz 零延迟保活图层容器：
 * - 保持已访问 Tab 的 Composition 节点常驻内存，隐藏时不执行 place（0 绘制、0 点击拦截）；
 * - 首次访问非默认 Tab 时从 progress=0f 启动入场动画，消除首访瞬间硬切；
 * - 入场页与退场页采用对称横向微位移（18.dp）与轻缩放，方向感清晰一致。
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

    val progress = progressAnim.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(if (isActive) 1f else 0f)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) {
                    if (isActive || progress > 0.004f) {
                        val maxSlidePx = 18.dp.toPx()
                        val offsetX = (1f - progress) * maxSlidePx * slideSign
                        placeable.placeWithLayer(0, 0) {
                            alpha = progress.coerceIn(0f, 1f)
                            translationX = offsetX
                            val s = 0.986f + 0.014f * progress
                            scaleX = s
                            scaleY = s
                        }
                    }
                }
            }
    ) {
        content()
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
    val isCurrentWeek = viewingWeek == currentWeek
    val isWeeklyGridTab = activeTab == MainTab.WEEKLY_GRID

    val topGlassBlend by animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "TopBarGlassBlend"
    )
    val classicTopBg = MaterialTheme.colorScheme.background

    Box(modifier = Modifier.fillMaxWidth()) {
        if (topGlassBlend > 0.01f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = topGlassBlend }
                    .liquidGlassSurface(
                        isDark = visuals.isDark,
                        accentColor = MaterialTheme.colorScheme.primary,
                        elevated = false
                    )
            )
        }
        if (topGlassBlend < 0.99f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(classicTopBg.copy(alpha = 1f - topGlassBlend))
            )
        }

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
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = if (visuals.isGlass) 0.55f else 0.90f
                                ),
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                                unselectedTextColor = visuals.mutedTextColor,
                                modifier = Modifier.width(74.dp),
                                height = 29.dp,
                                innerPadding = 2.5.dp,
                                fontSize = 11.sp
                            )

                            val themeInteraction = remember { MutableInteractionSource() }
                            val isThemePressed by themeInteraction.collectIsPressedAsState()
                            val themeScale by animateFloatAsState(
                                targetValue = if (isThemePressed) 0.92f else 1f,
                                animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
                                label = "WeeklyThemeBtnScale"
                            )
                            Surface(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = themeScale
                                        scaleY = themeScale
                                    }
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(
                                        interactionSource = themeInteraction,
                                        indication = null,
                                        onClick = onCycleTheme
                                    ),
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (visuals.isGlass) 0.55f else 0.9f)
                            ) {
                                Box(
                                    modifier = Modifier.size(30.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    VinylRecordDisc(
                                        primaryColor = MaterialTheme.colorScheme.primary,
                                        secondaryColor = MaterialTheme.colorScheme.secondary,
                                        size = 18.dp,
                                        spinning = false
                                    )
                                }
                            }

                            val addInteraction = remember { MutableInteractionSource() }
                            val isAddPressed by addInteraction.collectIsPressedAsState()
                            val addScale by animateFloatAsState(
                                targetValue = if (isAddPressed) 0.92f else 1f,
                                animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
                                label = "AddBtnScale"
                            )
                            Surface(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = addScale
                                        scaleY = addScale
                                    }
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(
                                        interactionSource = addInteraction,
                                        indication = null,
                                        onClick = onAddCourse
                                    ),
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "+ 加课",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = MaterialTheme.colorScheme.onPrimary,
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
                        Surface(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = themeScale
                                    scaleY = themeScale
                                }
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(
                                    interactionSource = themeInteraction,
                                    indication = null,
                                    onClick = onCycleTheme
                                ),
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (visuals.isGlass) 0.55f else 0.9f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                VinylRecordDisc(
                                    primaryColor = MaterialTheme.colorScheme.primary,
                                    secondaryColor = MaterialTheme.colorScheme.secondary,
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
                                    color = MaterialTheme.colorScheme.onSurface,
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
                LazyRow(
                    state = weekListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(totalWeeks, key = { it + 1 }) { index ->
                        val w = index + 1
                        val isActualCurrent = w == currentWeek
                        val isViewing = w == viewingWeek
                        val chipBg by animateColorAsState(
                            targetValue = when {
                                isViewing -> MaterialTheme.colorScheme.primary
                                isActualCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            animationSpec = tween(160),
                            label = "WeekChipBg_$w"
                        )
                        val chipTextColor by animateColorAsState(
                            targetValue = when {
                                isViewing -> MaterialTheme.colorScheme.onPrimary
                                isActualCurrent -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            animationSpec = tween(160),
                            label = "WeekChipText_$w"
                        )

                        Surface(
                            modifier = Modifier.pressScaleClickable(
                                pressedScale = 0.93f,
                                clipShape = RoundedCornerShape(12.dp)
                            ) { onSelectWeek(w) },
                            shape = RoundedCornerShape(12.dp),
                            color = chipBg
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
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    } else if (isActualCurrent) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color.Transparent
                                    }
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = visuals.cardBorderColor.copy(alpha = if (visuals.isGlass) 0.35f else 0.6f)
            )
        }
    }
}

/**
 * 旗舰级物理滑动胶囊底部导航栏（经典/液态玻璃统一 68.dp 占位高度，彻底消除 9.5dp 跳动与子树销毁）：
 */
@Composable
private fun ClassTrackMinimalBottomBar(
    activeTab: MainTab,
    hasAvailableUpdate: Boolean,
    onSelectTab: (MainTab) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val tabs = MainTab.entries
    val selectedIndex = activeTab.ordinal

    val animatedTabIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = 540f
        ),
        label = "SlidingPillIndex"
    )
    val glassBlend by animateFloatAsState(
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
    val pillBgColor by animateColorAsState(
        targetValue = when {
            visuals.isGlass && visuals.isDark -> MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            visuals.isGlass -> Color.White.copy(alpha = 0.92f)
            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        },
        animationSpec = tween(200),
        label = "BottomBarPillBg"
    )
    val pillBorderColor by animateColorAsState(
        targetValue = if (visuals.isGlass) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(200),
        label = "BottomBarPillBorder"
    )

    val barShape = RoundedCornerShape(barCorner)
    val classicSurfaceColor = MaterialTheme.colorScheme.surface

    // 固定总高 68.dp + navigationBarsPadding，保证切换经典/液态玻璃时 Scaffold 内容区 0dp 跳变
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(classicSurfaceColor.copy(alpha = (1f - glassBlend).coerceIn(0f, 1f)))
            .navigationBarsPadding()
            .height(68.dp),
        contentAlignment = Alignment.Center
    ) {
        if (glassBlend < 0.98f) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = visuals.cardBorderColor.copy(alpha = 0.7f * (1f - glassBlend)),
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = outerHorizontalPadding, vertical = outerVerticalPadding)
                .clip(barShape)
                .then(
                    if (glassBlend > 0.01f) {
                        Modifier.liquidGlassSurface(
                            isDark = visuals.isDark,
                            accentColor = MaterialTheme.colorScheme.primary,
                            elevated = true
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (glassBlend > 0.5f) {
                        Modifier.border(visuals.glassCardBorder, barShape)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = if (visuals.isGlass) 4.dp else 12.dp, vertical = if (visuals.isGlass) 4.dp else 8.dp)
        ) {
            val tabWidth = maxWidth / tabs.size

            // 物理跟随滑动的高亮胶囊底块
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (tabWidth.toPx() * animatedTabIndex).roundToInt(),
                            y = 0
                        )
                    }
                    .width(tabWidth)
                    .fillMaxHeight()
                    .padding(horizontal = if (visuals.isGlass) 0.dp else 4.dp)
                    .clip(RoundedCornerShape(pillCorner))
                    .background(pillBgColor)
                    .border(
                        width = if (visuals.isGlass) 0.8.dp else 0.dp,
                        color = pillBorderColor,
                        shape = RoundedCornerShape(pillCorner)
                    )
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
