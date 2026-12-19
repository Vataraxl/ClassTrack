package com.classtrack.app.ui.main

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.classtrack.app.data.CourseImporter
import com.classtrack.app.data.DataRepository
import com.classtrack.app.data.model.AppBannerMessage
import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.BannerMessageType
import com.classtrack.app.data.model.CornerStyle
import com.classtrack.app.data.model.CourseCardStyle
import com.classtrack.app.data.model.CourseItem
import com.classtrack.app.data.model.CustomThemeConfig
import com.classtrack.app.data.model.GridStyle
import com.classtrack.app.data.model.LyricQuote
import com.classtrack.app.data.model.NotificationCardStyle
import com.classtrack.app.data.model.ScheduleViewMode
import com.classtrack.app.data.model.ThemeFontPreset
import com.classtrack.app.data.model.ThemeStyleOverride
import com.classtrack.app.data.model.TimeSlot
import com.classtrack.app.data.model.TodayTrackUiModel
import com.classtrack.app.data.model.TrackPlayState
import com.classtrack.app.data.model.UiStyle
import com.classtrack.app.system.AppReleaseInfo
import com.classtrack.app.system.AppUpdateManager
import com.classtrack.app.system.AppUpdateState
import com.classtrack.app.system.ColorOsFluidCloudHelper
import com.classtrack.app.system.CourseAlarmScheduler
import com.classtrack.app.system.CourseAlarmWatchdogJobService
import com.classtrack.app.system.LiveCapsuleOsFamily
import com.classtrack.app.widget.WidgetRefreshDispatcher
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MainTab(val title: String) {
    WEEKLY_GRID("课表"),
    IMPORT_CENTER("导课"),
    THEME_STUDIO("主题"),
    SETTINGS("设置")
}

class MainScreenViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DataRepository.getInstance(application)

    val artistTheme: StateFlow<ArtistTheme> = repository.artistTheme
    val customThemeConfig: StateFlow<CustomThemeConfig> = repository.customThemeConfig
    val customThemes: StateFlow<List<CustomThemeConfig>> = repository.customThemes
    val selectedPortalId: StateFlow<String> = repository.selectedPortalId
    val recentPortalIds: StateFlow<List<String>> = repository.recentPortalIds
    val scheduleName: StateFlow<String> = repository.scheduleName
    val currentWeek: StateFlow<Int> = repository.currentWeek
    val totalWeeks: StateFlow<Int> = repository.totalWeeks

    // 当前正在课表页浏览的周次（可自由翻页查看非本周，不影响实际当前周 currentWeek）
    private val _viewingWeek = MutableStateFlow(repository.currentWeek.value)
    val viewingWeek: StateFlow<Int> = _viewingWeek.asStateFlow()

    val maxSections: StateFlow<Int> = repository.maxSections
    val selectedDayOfWeek: StateFlow<Int> = repository.selectedDayOfWeek
    val courses: StateFlow<List<CourseItem>> = repository.courses
    val timeSlots: StateFlow<List<TimeSlot>> = repository.timeSlots
    val currentLyric: StateFlow<LyricQuote> = repository.currentLyric
    val fluidCloudEnabled: StateFlow<Boolean> = repository.fluidCloudEnabled
    val leadMinutes: StateFlow<Int> = repository.leadMinutes
    val notificationCardStyle: StateFlow<NotificationCardStyle> = repository.notificationCardStyle
    val alarmClockPriorityEnabled: StateFlow<Boolean> = repository.alarmClockPriorityEnabled
    val uiStyle: StateFlow<UiStyle> = repository.uiStyle
    val themeStyleOverride: StateFlow<ThemeStyleOverride> = repository.themeStyleOverride
    val scheduleViewMode: StateFlow<ScheduleViewMode> = repository.scheduleViewMode
    val nextReminderInfo: StateFlow<String> = CourseAlarmScheduler.nextReminderInfo

    fun setScheduleViewMode(mode: ScheduleViewMode) {
        if (scheduleViewMode.value == mode) return
        repository.setScheduleViewMode(mode)
    }

    fun openDayView(dayOfWeek: Int) {
        repository.setSelectedDayOfWeek(dayOfWeek)
        repository.setScheduleViewMode(ScheduleViewMode.DAY)
    }

    fun returnToToday() {
        _viewingWeek.value = currentWeek.value
        repository.setSelectedDayOfWeek(LocalDate.now().dayOfWeek.value)
    }

    fun setUiStyle(newStyle: UiStyle) {
        if (uiStyle.value == newStyle) return
        repository.setUiStyle(newStyle)
        showMessage("已切换为${newStyle.displayName}风格", BannerMessageType.SUCCESS)
    }

    private val _activeTab = MutableStateFlow(MainTab.WEEKLY_GRID)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _editingCourse = MutableStateFlow<CourseItem?>(null)
    val editingCourse: StateFlow<CourseItem?> = _editingCourse.asStateFlow()

    private val _showCourseDialog = MutableStateFlow(false)
    val showCourseDialog: StateFlow<Boolean> = _showCourseDialog.asStateFlow()

    private val _showThemeCabinetSheet = MutableStateFlow(false)
    val showThemeCabinetSheet: StateFlow<Boolean> = _showThemeCabinetSheet.asStateFlow()

    private val messageIdSeq = AtomicLong(0L)
    private val _bannerMessage = MutableStateFlow<AppBannerMessage?>(null)
    val bannerMessage: StateFlow<AppBannerMessage?> = _bannerMessage.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _updateState = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
    val updateState: StateFlow<AppUpdateState> = _updateState.asStateFlow()

    private var lastFetchedRelease: AppReleaseInfo? = null
    private var downloadJob: Job? = null

    fun openThemeCabinetSheet() {
        _showThemeCabinetSheet.value = true
    }

    fun dismissThemeCabinetSheet() {
        _showThemeCabinetSheet.value = false
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun clearBannerMessage() {
        _bannerMessage.value = null
        _toastMessage.value = null
    }

    fun clearToastMessage() {
        clearBannerMessage()
    }

    fun showMessage(msg: String, type: BannerMessageType? = null) {
        val trimmed = msg.trim()
        if (trimmed.isEmpty()) return
        val resolvedType = type ?: inferBannerMessageType(trimmed)
        _bannerMessage.value = AppBannerMessage(
            id = messageIdSeq.incrementAndGet(),
            text = trimmed,
            type = resolvedType
        )
        _toastMessage.value = trimmed
    }

    fun checkForAppUpdate() {
        val cur = _updateState.value
        if (cur is AppUpdateState.Checking || cur is AppUpdateState.Downloading) return

        val app = getApplication<Application>()
        val (localVersion, _) = AppUpdateManager.readInstalledVersionInfo(app)
        _updateState.value = AppUpdateState.Checking

        viewModelScope.launch {
            val result = AppUpdateManager.fetchLatestRelease(localVersion)
            result.fold(
                onSuccess = { release ->
                    lastFetchedRelease = release
                    val cmp = AppUpdateManager.compareSemanticVersions(release.normalizedVersion, localVersion)
                    if (cmp > 0) {
                        _updateState.value = AppUpdateState.UpdateAvailable(release)
                        showMessage("发现新版本 v${release.normalizedVersion}", BannerMessageType.INFO)
                    } else {
                        _updateState.value = AppUpdateState.UpToDate(
                            checkedVersion = release.normalizedVersion,
                            checkedAtMillis = System.currentTimeMillis()
                        )
                        showMessage("当前已是最新版本 v$localVersion", BannerMessageType.SUCCESS)
                    }
                },
                onFailure = { err ->
                    val reason = err.message ?: "检查更新失败，请检查网络连接"
                    _updateState.value = AppUpdateState.Error(reason)
                    showMessage(reason, BannerMessageType.ERROR)
                }
            )
        }
    }

    fun startDownloadUpdate() {
        val release = when (val cur = _updateState.value) {
            is AppUpdateState.UpdateAvailable -> cur.release
            is AppUpdateState.ReadyToInstall -> {
                installDownloadedUpdate()
                return
            }
            is AppUpdateState.InstallPermissionRequired -> {
                installDownloadedUpdate()
                return
            }
            else -> lastFetchedRelease
        } ?: return

        if (_updateState.value is AppUpdateState.Downloading) return
        val app = getApplication<Application>()
        val (localVersion, _) = AppUpdateManager.readInstalledVersionInfo(app)

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _updateState.value = AppUpdateState.Downloading(
                release = release,
                downloadedBytes = 0L,
                totalBytes = release.apkSizeBytes
            )
            try {
                val downloadResult = AppUpdateManager.downloadApk(
                    context = app,
                    release = release,
                    currentVersionName = localVersion
                ) { downloaded, total ->
                    _updateState.value = AppUpdateState.Downloading(
                        release = release,
                        downloadedBytes = downloaded,
                        totalBytes = total
                    )
                }
                downloadResult.fold(
                    onSuccess = { apkFile ->
                        if (AppUpdateManager.canRequestPackageInstalls(app)) {
                            _updateState.value = AppUpdateState.ReadyToInstall(release, apkFile)
                            val launched = AppUpdateManager.launchApkInstaller(app, apkFile)
                            if (!launched) {
                                showMessage("安装包已下载，请点击立即安装", BannerMessageType.INFO)
                            }
                        } else {
                            _updateState.value = AppUpdateState.InstallPermissionRequired(release, apkFile)
                            showMessage("下载完成，请允许安装未知应用", BannerMessageType.WARNING)
                        }
                    },
                    onFailure = { err ->
                        val msg = err.message ?: "安装包下载失败"
                        _updateState.value = AppUpdateState.Error(msg, release.htmlUrl)
                        showMessage(msg, BannerMessageType.ERROR)
                    }
                )
            } catch (_: CancellationException) {
                _updateState.value = AppUpdateState.UpdateAvailable(release)
                showMessage("已取消下载", BannerMessageType.INFO)
            }
        }
    }

    fun cancelDownloadUpdate() {
        downloadJob?.cancel()
        downloadJob = null
    }

    fun installDownloadedUpdate() {
        val app = getApplication<Application>()
        val (release, apkFile) = when (val cur = _updateState.value) {
            is AppUpdateState.ReadyToInstall -> cur.release to cur.apkFile
            is AppUpdateState.InstallPermissionRequired -> cur.release to cur.apkFile
            else -> return
        }
        if (!apkFile.exists()) {
            _updateState.value = AppUpdateState.UpdateAvailable(release)
            showMessage("安装包缓存已失效，请重新下载", BannerMessageType.WARNING)
            return
        }
        if (!AppUpdateManager.canRequestPackageInstalls(app)) {
            val opened = AppUpdateManager.openUnknownAppSourcesSettings(app)
            if (!opened) {
                showMessage("请先在系统设置中允许课轨安装应用", BannerMessageType.WARNING)
            }
            return
        }
        _updateState.value = AppUpdateState.ReadyToInstall(release, apkFile)
        val launched = AppUpdateManager.launchApkInstaller(app, apkFile)
        if (!launched) {
            showMessage("未能调起系统安装器，请前往 Releases 手动安装", BannerMessageType.ERROR)
        }
    }

    fun resetUpdateState() {
        _updateState.value = AppUpdateState.Idle
    }

    fun setArtistTheme(theme: ArtistTheme) {
        if (artistTheme.value == theme) return
        repository.setArtistTheme(theme)
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        val name = if (theme == ArtistTheme.CUSTOM_JSON) {
            customThemeConfig.value.themeName
        } else {
            theme.displayName
        }
        showMessage("已切换主题：$name")
    }

    fun cycleArtistTheme() {
        val builtIn = ArtistTheme.builtInThemes
        val customs = customThemes.value
        if (artistTheme.value != ArtistTheme.CUSTOM_JSON) {
            val idx = builtIn.indexOf(artistTheme.value)
            if (idx in 0 until builtIn.lastIndex) {
                setArtistTheme(builtIn[idx + 1])
            } else if (customs.isNotEmpty()) {
                selectCustomTheme(customs.first().id)
            } else {
                setArtistTheme(builtIn.first())
            }
        } else {
            val curId = customThemeConfig.value.id
            val idx = customs.indexOfFirst { it.id == curId }
            if (idx in 0 until customs.lastIndex) {
                selectCustomTheme(customs[idx + 1].id)
            } else {
                setArtistTheme(builtIn.first())
            }
        }
    }

    fun selectCustomTheme(id: String) {
        if (artistTheme.value == ArtistTheme.CUSTOM_JSON && customThemeConfig.value.id == id) return
        repository.selectCustomTheme(id)
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已切换主题：${customThemeConfig.value.themeName}")
    }

    fun deleteCustomTheme(id: String) {
        val targetName = customThemes.value.firstOrNull { it.id == id }?.themeName ?: "自定义主题"
        repository.deleteCustomTheme(id)
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已删除主题：$targetName")
    }

    fun updateCustomTheme(updated: CustomThemeConfig) {
        repository.updateCustomTheme(updated)
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已保存主题修改：${updated.themeName}")
    }

    fun setFontOverride(preset: ThemeFontPreset?) {
        val next = themeStyleOverride.value.copy(fontPreset = preset)
        if (next == themeStyleOverride.value) return
        repository.setThemeStyleOverride(next)
    }

    fun setCourseCardStyleOverride(style: CourseCardStyle?) {
        val next = themeStyleOverride.value.copy(courseCardStyle = style)
        if (next == themeStyleOverride.value) return
        repository.setThemeStyleOverride(next)
    }

    fun setGridStyleOverride(style: GridStyle?) {
        val next = themeStyleOverride.value.copy(gridStyle = style)
        if (next == themeStyleOverride.value) return
        repository.setThemeStyleOverride(next)
    }

    fun setCornerStyleOverride(style: CornerStyle?) {
        val next = themeStyleOverride.value.copy(cornerStyle = style)
        if (next == themeStyleOverride.value) return
        repository.setThemeStyleOverride(next)
    }

    fun resetThemeStyleOverrides() {
        if (themeStyleOverride.value.isAuto) return
        repository.resetThemeStyleOverride()
        showMessage("已恢复随主题自动匹配样式")
    }

    fun exportCustomThemeShareToken(config: CustomThemeConfig): String {
        return CourseImporter.exportThemeShareToken(config)
    }

    fun selectPortal(portalId: String) {
        repository.selectPortal(portalId)
    }

    fun importThemeFromJson(rawJson: String): Boolean {
        val parsed = CourseImporter.parseThemeJson(rawJson)
        return parsed.fold(
            onSuccess = { cfg ->
                val created = repository.addCustomTheme(cfg)
                WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
                showMessage("已启用主题：${created.themeName}")
                true
            },
            onFailure = {
                showMessage("未识别到有效的主题内容，请确认已完整复制 AI 回复的代码或主题口令", BannerMessageType.WARNING)
                false
            }
        )
    }

    fun exportCurrentThemeJson(): String {
        return repository.exportCustomThemeJson()
    }

    fun buildDeepSeekThemePrompt(styleDescription: String = ""): String {
        return CourseImporter.buildDeepSeekThemePrompt(styleDescription)
    }

    fun buildDeepSeekScheduleJsonPrompt(): String {
        return CourseImporter.buildDeepSeekScheduleJsonPrompt()
    }

    fun nextLyricQuote() {
        repository.nextLyricQuote()
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
    }

    fun selectDayOfWeek(day: Int) {
        repository.setSelectedDayOfWeek(day)
    }

    /**
     * 翻阅查看周次（仅改变正在浏览的周次 viewingWeek，保持实际本周 currentWeek 不变）
     */
    fun changeWeek(delta: Int) {
        val target = (_viewingWeek.value + delta).coerceIn(1, totalWeeks.value)
        _viewingWeek.value = target
    }

    fun selectViewingWeek(week: Int) {
        _viewingWeek.value = week.coerceIn(1, totalWeeks.value)
    }

    fun returnToCurrentWeek() {
        _viewingWeek.value = currentWeek.value
    }

    /**
     * 修改当前实际所在周次（设为「本周」）
     */
    fun setActualCurrentWeek(week: Int) {
        val coerced = week.coerceIn(1, totalWeeks.value)
        repository.setCurrentWeek(coerced)
        _viewingWeek.value = coerced
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已将第 $coerced 周设为当前周")
    }

    fun setTotalWeeks(weeks: Int) {
        repository.setTotalWeeks(weeks)
        if (_viewingWeek.value > repository.totalWeeks.value) {
            _viewingWeek.value = repository.totalWeeks.value
        }
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
    }

    fun setMaxSections(count: Int) {
        repository.setMaxSections(count)
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("每日课程总节数已设为 ${repository.maxSections.value} 节")
    }

    fun updateSingleTimeSlot(section: Int, startTime: String, endTime: String) {
        repository.updateSingleTimeSlot(section, startTime, endTime)
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已更新第 $section 节时间：$startTime - $endTime")
    }

    fun updateTimeSlots(slots: List<TimeSlot>) {
        repository.updateAllTimeSlots(slots, maxSections.value)
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已更新作息时间表")
    }

    fun resetTimeSlotsToDefault() {
        repository.resetTimeSlotsToDefault()
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已恢复默认 12 节作息时间")
    }

    fun setScheduleName(name: String) {
        repository.setScheduleName(name)
    }

    fun openAddCourseDialog(defaultDay: Int = selectedDayOfWeek.value, defaultStartSection: Int = 1) {
        val maxSec = maxSections.value
        _editingCourse.value = CourseItem(
            id = 0L,
            name = "",
            room = "",
            teacher = "",
            dayOfWeek = defaultDay,
            startSection = defaultStartSection.coerceIn(1, maxSec),
            endSection = (defaultStartSection + 1).coerceIn(1, maxSec),
            startWeek = 1,
            endWeek = totalWeeks.value,
            trackColorIndex = (courses.value.size) % 6
        )
        _showCourseDialog.value = true
    }

    fun openEditCourseDialog(course: CourseItem) {
        _editingCourse.value = course
        _showCourseDialog.value = true
    }

    fun dismissCourseDialog() {
        _showCourseDialog.value = false
        _editingCourse.value = null
    }

    fun saveCourse(course: CourseItem) {
        if (course.name.isBlank()) {
            showMessage("请输入课程名称", BannerMessageType.WARNING)
            return
        }
        repository.saveCourse(
            course.copy(
                room = course.room.ifBlank { "待定教室" }
            )
        )
        dismissCourseDialog()
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已保存《${course.name}》")
    }

    fun deleteCourse(courseId: Long) {
        repository.deleteCourse(courseId)
        dismissCourseDialog()
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已删除该课程")
    }

    fun buildTracksForSelectedDay(): List<TodayTrackUiModel> {
        return repository.buildTracksForDay(
            dayOfWeek = selectedDayOfWeek.value,
            week = currentWeek.value
        )
    }

    fun importScheduleFromText(rawText: String): CourseImporter.ImportResult {
        // 如果检测到用户粘贴的是主题口令或主题 JSON，自动识别并应用为主题
        val isThemeToken = rawText.contains(CourseImporter.THEME_SHARE_PREFIX)
        val isThemeJson = (rawText.contains("\"backgroundHex\"") || rawText.contains("\"primaryHex\"")) &&
            !rawText.contains("\"courses\"")
        if (isThemeToken || isThemeJson) {
            val ok = importThemeFromJson(rawText)
            return CourseImporter.ImportResult(
                success = ok,
                sourceType = "自定义主题",
                emptyList(),
                if (ok) "已识别并应用主题" else "主题解析失败，请检查内容是否完整"
            )
        }
        val result = CourseImporter.parseAuto(rawText)
        if (result.success && result.courses.isNotEmpty()) {
            val sanitized = CourseImporter.mergeAndSanitizeCourses(result.courses)
            repository.replaceCoursesFromImport(sanitized, result.backupMetadata)
            _viewingWeek.value = repository.currentWeek.value
            WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        }
        showMessage(
            result.message,
            if (result.success) BannerMessageType.SUCCESS else BannerMessageType.WARNING
        )
        return result
    }

    fun exportScheduleBackupJson(): String {
        return CourseImporter.exportToJson(repository.createBackup())
    }

    fun exportScheduleShareToken(): String {
        return CourseImporter.exportToShareToken(repository.createBackup())
    }

    fun applyImportResult(result: CourseImporter.ImportResult) {
        if (result.success && result.courses.isNotEmpty()) {
            val sanitized = CourseImporter.mergeAndSanitizeCourses(result.courses)
            repository.replaceCoursesFromImport(sanitized, result.backupMetadata)
            _viewingWeek.value = repository.currentWeek.value
            WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        }
        showMessage(
            result.message,
            if (result.success) BannerMessageType.SUCCESS else BannerMessageType.WARNING
        )
    }

    fun clearAllCourses() {
        repository.clearAllCourses()
        WidgetRefreshDispatcher.refreshAllWidgetsAsync(getApplication())
        showMessage("已清空当前课表")
    }

    fun resetToSampleCourses() {
        clearAllCourses()
    }

    fun setFluidCloudEnabled(enabled: Boolean) {
        repository.setFluidCloudEnabled(enabled)
        if (!enabled) {
            ColorOsFluidCloudHelper.cancelFluidCloudNotification(getApplication())
            CourseAlarmScheduler.cancelLiveTick(getApplication())
            if (!WidgetRefreshDispatcher.hasAnyActiveWidgets(getApplication())) {
                CourseAlarmWatchdogJobService.cancel(getApplication())
            }
        } else {
            CourseAlarmWatchdogJobService.ensureScheduled(getApplication())
        }
        CourseAlarmScheduler.rescheduleAll(getApplication())
        if (enabled) {
            ColorOsFluidCloudHelper.postOrUpdateActiveLiveReminder(
                context = getApplication(),
                isSilentUpdate = true
            )
        }
    }

    fun setLeadMinutes(minutes: Int) {
        repository.setLeadMinutes(minutes)
        CourseAlarmScheduler.rescheduleAll(getApplication())
        ColorOsFluidCloudHelper.postOrUpdateActiveLiveReminder(
            context = getApplication(),
            isSilentUpdate = true
        )
    }

    fun setNotificationCardStyle(style: NotificationCardStyle) {
        repository.setNotificationCardStyle(style)
        showMessage("已切换通知样式：${style.displayName}")
        if (ColorOsFluidCloudHelper.islandPreviewState.value.isActive) {
            triggerFluidCloudLivePreview(getApplication())
        }
    }

    fun setAlarmClockPriorityEnabled(enabled: Boolean) {
        repository.setAlarmClockPriorityEnabled(enabled)
        showMessage(
            if (enabled) "已开启高优先级准时唤醒" else "已切换为标准定时提醒模式"
        )
    }

    fun refreshAutomaticAlarms(context: Context) {
        CourseAlarmScheduler.rescheduleAll(context)
        showMessage("已刷新后续课程提醒计划")
    }

    fun triggerFluidCloudLivePreview(
        context: Context,
        preferredOsFamily: LiveCapsuleOsFamily = LiveCapsuleOsFamily.AUTO
    ) {
        repository.clearDismissedSession()
        val now = LocalDateTime.now()
        val realActive = repository.resolveActiveOrUpcomingTrack(
            now = now,
            leadMinutes = repository.leadMinutes.value,
            allowAnyUpcomingToday = false,
            respectDismissed = false
        )

        if (realActive != null && realActive.playState != TrackPlayState.COMPLETED) {
            val diag = ColorOsFluidCloudHelper.postOrUpdateActiveLiveReminder(
                context = context,
                isSilentUpdate = false,
                respectDismissed = false,
                referenceNow = now
            )
            when {
                diag == null -> showMessage("请先开启流体云提醒总开关", BannerMessageType.WARNING)
                !diag.canPostPromoted -> showMessage("已推送实况通知；如需顶栏胶囊收缩请开启实况权限", BannerMessageType.INFO)
                else -> showMessage(diag.statusSummary, BannerMessageType.SUCCESS)
            }
            return
        }

        // 当前时段无正在/即将上课课程时，取今日待上课程或示范课程发送静态预览效果（不挂接后台心跳免被误收起）
        val upcomingToday = repository.resolveActiveOrUpcomingTrack(
            now = now,
            allowAnyUpcomingToday = true,
            respectDismissed = false
        )
        val previewTrack = upcomingToday ?: TodayTrackUiModel(
            trackNumber = 1,
            course = CourseItem(
                name = "无机及分析化学",
                room = "二教208",
                teacher = "任课教师",
                dayOfWeek = now.dayOfWeek.value,
                startSection = 10,
                endSection = 11
            ),
            startTime = "18:30",
            endTime = "20:05",
            playState = TrackPlayState.NOW_PLAYING,
            progressFraction = 0.24f,
            minutesUntilStartOrEnd = 72
        )

        try {
            val diag = ColorOsFluidCloudHelper.postFluidCloudTrackNotification(
                context = context,
                track = previewTrack.copy(
                    minutesUntilStartOrEnd = previewTrack.minutesUntilStartOrEnd.takeIf { it > 0 } ?: 12
                ),
                artistTheme = artistTheme.value,
                preferredOsFamily = preferredOsFamily,
                cardStyle = notificationCardStyle.value,
                isSilentUpdate = false,
                startLiveUpdates = false
            )
            if (!diag.canPostPromoted) {
                showMessage("已发送提醒预览（如需顶栏胶囊，请开启实况通知权限）", BannerMessageType.INFO)
            } else {
                showMessage("已发送提醒预览：${previewTrack.course.name}", BannerMessageType.SUCCESS)
            }
        } catch (_: Exception) {
            showMessage("已发送提醒预览：${previewTrack.course.name}", BannerMessageType.SUCCESS)
        }
    }
}
