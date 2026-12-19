package com.classtrack.app.ui.main

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.classtrack.app.data.model.NotificationCardStyle
import com.classtrack.app.data.model.TimeSlot
import com.classtrack.app.system.ColorOsFluidCloudHelper
import com.classtrack.app.system.CourseAlarmScheduler
import com.classtrack.app.system.LiveCapsuleOsFamily
import com.classtrack.app.ui.theme.AnimatedChevronIcon
import com.classtrack.app.ui.theme.ClassTrackChevronIcon
import com.classtrack.app.ui.theme.ClassTrackGroupFooter
import com.classtrack.app.ui.theme.ClassTrackGroupHeader
import com.classtrack.app.ui.theme.ClassTrackGroupedContainer
import com.classtrack.app.ui.theme.ClassTrackGroupedDivider
import com.classtrack.app.ui.theme.ClassTrackGroupedRow
import com.classtrack.app.ui.theme.ClassTrackModalDialog
import com.classtrack.app.ui.theme.ClassTrackTextStyles
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.LocalIsTabActive
import com.classtrack.app.ui.theme.PulsingStatusDot
import com.classtrack.app.ui.theme.SlidingSegmentedPillBar
import com.classtrack.app.ui.theme.pressScaleClickable
import com.classtrack.app.ui.theme.tabular
import java.util.Locale

@Suppress("UNUSED_PARAMETER")
@Composable
fun SettingsSection(
    currentWeek: Int,
    totalWeeks: Int,
    maxSections: Int,
    timeSlots: List<TimeSlot>,
    fluidCloudEnabled: Boolean,
    leadMinutes: Int,
    notificationCardStyle: NotificationCardStyle,
    alarmClockPriorityEnabled: Boolean,
    nextReminderInfo: String,
    onChangeCurrentWeek: (Int) -> Unit,
    onChangeTotalWeeks: (Int) -> Unit,
    onChangeMaxSections: (Int) -> Unit,
    onUpdateTimeSlot: (section: Int, startTime: String, endTime: String) -> Unit,
    onUpdateAllTimeSlots: (List<TimeSlot>) -> Unit = {},
    onResetTimeSlots: () -> Unit,
    onToggleFluidCloud: (Boolean) -> Unit,
    onChangeLeadMinutes: (Int) -> Unit,
    onSelectNotificationCardStyle: (NotificationCardStyle) -> Unit,
    onToggleAlarmClockPriority: (Boolean) -> Unit,
    onTriggerFluidCloudPreview: (LiveCapsuleOsFamily) -> Unit,
    onRefreshAutomaticAlarms: () -> Unit,
    hasAvailableUpdate: Boolean = false,
    onOpenAboutPage: () -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scrollState = rememberScrollState()

    val detectedOs = remember { ColorOsFluidCloudHelper.detectDeviceOsFamily() }
    val oemGuidance = remember(detectedOs) {
        resolveOemGuidance(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            detectedOs = detectedOs
        )
    }

    var showTimeSlotsEditor by remember { mutableStateOf(false) }
    var showLivePreview by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<TimeSlot?>(null) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    var promotedGranted by remember {
        mutableStateOf(ColorOsFluidCloudHelper.checkPromotedPermission(context))
    }
    var alarmReadiness by remember {
        mutableStateOf(CourseAlarmScheduler.inspectReadiness(context))
    }

    val livePreviewState by ColorOsFluidCloudHelper.islandPreviewState.collectAsStateWithLifecycle()
    val appVersionName = remember(context) { readAppVersionName(context) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                promotedGranted = ColorOsFluidCloudHelper.checkPromotedPermission(context)
                alarmReadiness = CourseAlarmScheduler.inspectReadiness(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationAndLiveOk = alarmReadiness.areNotificationsEnabled && promotedGranted
    // 柔和语义状态色（深浅色均满足高对比度，杜绝刺眼荧光）
    val readyStatusColor = if (visuals.isDark) Color(0xFF6BBF9B) else Color(0xFF2E7A5A)
    val attentionStatusColor = if (visuals.isDark) Color(0xFFE5A952) else Color(0xFFB45309)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 28.dp)
    ) {
        // ====================================================================
        // 1. 学期与作息（原生单层分组列表，零复述型副标题）
        // ====================================================================
        ClassTrackGroupHeader(title = "学期与作息", topPadding = 8.dp)
        ClassTrackGroupedContainer {
            SettingStepperRow(
                title = "当前学期周次",
                valueText = "第 $currentWeek 周",
                canDecrement = currentWeek > 1,
                canIncrement = currentWeek < totalWeeks,
                onDecrement = { onChangeCurrentWeek((currentWeek - 1).coerceAtLeast(1)) },
                onIncrement = { onChangeCurrentWeek((currentWeek + 1).coerceAtMost(totalWeeks)) }
            )

            ClassTrackGroupedDivider()

            SettingStepperRow(
                title = "学期总周数",
                valueText = "$totalWeeks 周",
                canDecrement = totalWeeks > 10,
                canIncrement = totalWeeks < 25,
                onDecrement = { onChangeTotalWeeks((totalWeeks - 1).coerceAtLeast(10)) },
                onIncrement = { onChangeTotalWeeks((totalWeeks + 1).coerceAtMost(25)) }
            )

            ClassTrackGroupedDivider()

            SettingStepperRow(
                title = "每日课程节数",
                valueText = "$maxSections 节",
                canDecrement = maxSections > 6,
                canIncrement = maxSections < 16,
                onDecrement = { onChangeMaxSections((maxSections - 1).coerceAtLeast(6)) },
                onIncrement = { onChangeMaxSections((maxSections + 1).coerceAtMost(16)) }
            )

            ClassTrackGroupedDivider()

            val firstSlotStart = timeSlots.firstOrNull()?.startTime ?: "08:00"
            val displayedSlots = timeSlots.take(maxSections)
            ClassTrackGroupedRow(
                title = "节次时间表",
                value = "$firstSlotStart 起 · $maxSections 节",
                onClick = { showTimeSlotsEditor = !showTimeSlotsEditor },
                trailingContent = {
                    AnimatedChevronIcon(
                        expanded = showTimeSlotsEditor,
                        tint = visuals.mutedTextColor.copy(alpha = 0.65f),
                        size = 14.dp,
                        strokeWidth = 1.5.dp
                    )
                },
                showChevron = false
            )

            AnimatedVisibility(
                visible = showTimeSlotsEditor,
                enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
            ) {
                val expandedStripBg = MaterialTheme.colorScheme.onSurface.copy(
                    alpha = if (visuals.isDark) 0.035f else 0.025f
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(expandedStripBg)
                ) {
                    ClassTrackGroupedDivider(startIndent = 0.dp)

                    displayedSlots.forEachIndexed { index, slot ->
                        val startMin = parseHhMmToMinutes(slot.startTime)
                        val endMin = parseHhMmToMinutes(slot.endTime)
                        val duration = if (startMin != null && endMin != null && endMin > startMin) {
                            "${endMin - startMin}分"
                        } else {
                            null
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Button) { editingSlot = slot }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "第 ${slot.section} 节",
                                style = ClassTrackTextStyles.bodySecondary.tabular().copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.width(64.dp)
                            )

                            Text(
                                text = "${slot.startTime} – ${slot.endTime}",
                                style = ClassTrackTextStyles.bodySecondary.tabular().copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )

                            if (duration != null) {
                                Text(
                                    text = duration,
                                    style = ClassTrackTextStyles.caption.tabular(),
                                    color = visuals.mutedTextColor,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            ClassTrackChevronIcon(
                                tint = visuals.mutedTextColor.copy(alpha = 0.50f)
                            )
                        }

                        if (index < displayedSlots.lastIndex) {
                            ClassTrackGroupedDivider()
                        }
                    }

                    ClassTrackGroupedDivider()

                    ClassTrackGroupedRow(
                        title = "恢复默认作息",
                        titleColor = MaterialTheme.colorScheme.error,
                        onClick = { showResetConfirmDialog = true },
                        showChevron = false
                    )
                }
            }
        }

        // ====================================================================
        // 2. 上课实况提醒（移除协议选择死控件，保留权限与可展开单层预览）
        // ====================================================================
        ClassTrackGroupHeader(title = "上课实况提醒", topPadding = 24.dp)
        ClassTrackGroupedContainer {
            ClassTrackGroupedRow(
                title = "开启实况提醒",
                onClick = { onToggleFluidCloud(!fluidCloudEnabled) },
                trailingContent = {
                    Switch(
                        checked = fluidCloudEnabled,
                        onCheckedChange = onToggleFluidCloud
                    )
                },
                showChevron = false
            )

            AnimatedVisibility(
                visible = fluidCloudEnabled,
                enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ClassTrackGroupedDivider()

                    // 系统实况胶囊权限（已就绪呈次级灰，未开启呈柔和强调色「去开启 ›」）
                    val promotedStatusColor by animateColorAsState(
                        targetValue = if (promotedGranted) visuals.mutedTextColor else attentionStatusColor,
                        animationSpec = tween(200),
                        label = "PromotedPermissionColor"
                    )
                    ClassTrackGroupedRow(
                        title = "系统实况胶囊权限",
                        value = if (promotedGranted) "已就绪" else "去开启",
                        valueColor = promotedStatusColor,
                        onClick = { ColorOsFluidCloudHelper.openSystemFluidCloudSettings(context) },
                        showChevron = !promotedGranted
                    )

                    ClassTrackGroupedDivider()

                    // 提前提醒时长（保留物理滑动分段器，去除套娃玻璃描边）
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "提前提醒时长",
                            style = ClassTrackTextStyles.rowTitle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val leadOptions = remember { listOf(10, 15, 20, 30) }
                        val selectedLeadIdx = leadOptions.indexOf(leadMinutes).takeIf { it >= 0 } ?: 1
                        val segmentedTrackColor = if (visuals.isDark) {
                            Color.Black.copy(alpha = 0.28f)
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                        }
                        val segmentedThumbColor = if (visuals.isDark) {
                            lerp(MaterialTheme.colorScheme.surface, Color.White, 0.16f)
                        } else {
                            Color.White
                        }
                        ProvideTextStyle(ClassTrackTextStyles.bodySecondary.tabular()) {
                            SlidingSegmentedPillBar(
                                items = leadOptions,
                                selectedIndex = selectedLeadIdx,
                                labelProvider = { "${it}分钟" },
                                onSelect = { _, mins -> onChangeLeadMinutes(mins) },
                                containerColor = segmentedTrackColor,
                                indicatorColor = segmentedThumbColor,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                unselectedTextColor = visuals.mutedTextColor,
                                modifier = Modifier.fillMaxWidth(),
                                height = 40.dp,
                                cornerRadius = 10.dp,
                                innerPadding = 3.dp,
                                fontSize = 13.sp,
                                useGlassStyle = false
                            )
                        }
                    }

                    ClassTrackGroupedDivider()

                    ClassTrackGroupedRow(
                        title = "高优先级准时唤醒",
                        onClick = { onToggleAlarmClockPriority(!alarmClockPriorityEnabled) },
                        trailingContent = {
                            Switch(
                                checked = alarmClockPriorityEnabled,
                                onCheckedChange = onToggleAlarmClockPriority
                            )
                        },
                        showChevron = false
                    )

                    ClassTrackGroupedDivider()

                    // 简洁单行发送测试提醒，直接走自动全协议适配
                    ClassTrackGroupedRow(
                        title = "发送测试提醒",
                        titleColor = MaterialTheme.colorScheme.primary,
                        value = if (livePreviewState.isActive) "运行中" else null,
                        valueColor = MaterialTheme.colorScheme.primary,
                        onClick = {
                            promotedGranted = ColorOsFluidCloudHelper.checkPromotedPermission(context)
                            onTriggerFluidCloudPreview(LiveCapsuleOsFamily.AUTO)
                        },
                        showChevron = false
                    )

                    AnimatedVisibility(
                        visible = livePreviewState.isActive,
                        enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(140)) + fadeOut(tween(100))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ClassTrackGroupedDivider()
                            ClassTrackGroupedRow(
                                title = "收起当前实况提醒",
                                titleColor = visuals.mutedTextColor,
                                onClick = {
                                    ColorOsFluidCloudHelper.cancelFluidCloudNotification(context)
                                    onShowMessage("已收起当前课程提醒")
                                },
                                showChevron = false
                            )
                        }
                    }

                    ClassTrackGroupedDivider()

                    // 默认收起的实况卡片样式预览入口
                    ClassTrackGroupedRow(
                        title = "预览实况卡片样式",
                        value = if (showLivePreview) "收起" else "展开",
                        onClick = { showLivePreview = !showLivePreview },
                        trailingContent = {
                            AnimatedChevronIcon(
                                expanded = showLivePreview,
                                tint = visuals.mutedTextColor.copy(alpha = 0.65f),
                                size = 14.dp,
                                strokeWidth = 1.5.dp
                            )
                        },
                        showChevron = false
                    )

                    AnimatedVisibility(
                        visible = showLivePreview,
                        enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ClassTrackGroupedDivider()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                LiveNotificationStylePreview(
                                    onConfirmArrivalClick = { isLive ->
                                        if (isLive) {
                                            ColorOsFluidCloudHelper.cancelFluidCloudNotification(context)
                                            onShowMessage("已确认到教室并收起通知")
                                        } else {
                                            onShowMessage("实际提醒时，点击「已到教室」可直接收起本节通知")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        ClassTrackGroupFooter(text = "实况胶囊将自动适配当前系统的实况通知与状态栏展示。")

        // ====================================================================
        // 3. 后台保活（4 项诚实权限自检，去彩色药丸徽章，清爽纯文本状态）
        // ====================================================================
        ClassTrackGroupHeader(title = "后台保活", topPadding = 20.dp)
        ClassTrackGroupedContainer {
            ReadinessGroupedRow(
                title = "精确闹钟权限",
                subtitle = if (alarmReadiness.canScheduleExactAlarms) null else "用于课前与上下课准点触发",
                value = if (alarmReadiness.canScheduleExactAlarms) "已授权" else "去开启",
                isVerifiedOk = alarmReadiness.canScheduleExactAlarms,
                readyColor = readyStatusColor,
                attentionColor = attentionStatusColor,
                onClick = { CourseAlarmScheduler.openExactAlarmPermissionSettings(context) }
            )

            ClassTrackGroupedDivider()

            ReadinessGroupedRow(
                title = "电池优化白名单",
                subtitle = if (alarmReadiness.isIgnoringBatteryOptimizations) null else oemGuidance.batteryTip,
                value = if (alarmReadiness.isIgnoringBatteryOptimizations) "已放行" else "去开启",
                isVerifiedOk = alarmReadiness.isIgnoringBatteryOptimizations,
                readyColor = readyStatusColor,
                attentionColor = attentionStatusColor,
                onClick = { CourseAlarmScheduler.requestIgnoreBatteryOptimizations(context) }
            )

            ClassTrackGroupedDivider()

            ReadinessGroupedRow(
                title = "系统通知与实况权限",
                subtitle = if (notificationAndLiveOk) null else "允许通知与状态栏实况胶囊展示",
                value = if (notificationAndLiveOk) "已开启" else "去开启",
                isVerifiedOk = notificationAndLiveOk,
                readyColor = readyStatusColor,
                attentionColor = attentionStatusColor,
                onClick = { ColorOsFluidCloudHelper.openSystemFluidCloudSettings(context) }
            )

            ClassTrackGroupedDivider()

            // 第 4 项诚实提示：Android 系统不向第三方应用暴露自启动开关状态
            ReadinessGroupedRow(
                title = "开机与跨天自启动",
                subtitle = oemGuidance.autoStartTip,
                value = "去确认",
                isVerifiedOk = null,
                readyColor = readyStatusColor,
                attentionColor = attentionStatusColor,
                onClick = { CourseAlarmScheduler.openOemAutoStartSettings(context) }
            )

            ClassTrackGroupedDivider()

            ClassTrackGroupedRow(
                title = "刷新后台排程",
                subtitle = nextReminderInfo.takeIf { it.isNotBlank() },
                value = "刷新",
                valueColor = MaterialTheme.colorScheme.primary,
                onClick = {
                    alarmReadiness = CourseAlarmScheduler.inspectReadiness(context)
                    promotedGranted = ColorOsFluidCloudHelper.checkPromotedPermission(context)
                    onRefreshAutomaticAlarms()
                },
                showChevron = false
            )
        }
        ClassTrackGroupFooter(
            text = "当前检测环境：${oemGuidance.osDisplayLabel} · 点击任意项可前往系统设置复查。"
        )

        // ====================================================================
        // 4. 关于（单行极简入口，去除冗余说明副标题）
        // ====================================================================
        ClassTrackGroupHeader(title = "关于", topPadding = 20.dp)
        ClassTrackGroupedContainer {
            ClassTrackGroupedRow(
                title = "关于课轨",
                value = if (hasAvailableUpdate) "有新版本 · v$appVersionName" else "v$appVersionName",
                valueColor = if (hasAvailableUpdate) attentionStatusColor else visuals.mutedTextColor,
                onClick = onOpenAboutPage,
                showChevron = true
            )
        }
    }

    // 恢复默认作息二次确认弹窗（L4 统一模态弹窗）
    if (showResetConfirmDialog) {
        ClassTrackModalDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = {
                Text(
                    text = "恢复默认作息时间？",
                    style = ClassTrackTextStyles.sectionTitle
                )
            },
            text = {
                Text(
                    text = "将把每日总节数还原为 12 节，并覆盖你手动修改过的所有上下课时间。已有课程不会受影响。",
                    style = ClassTrackTextStyles.bodySecondary,
                    color = visuals.mutedTextColor
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetTimeSlots()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(
                        text = "确认恢复",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text(
                        text = "取消",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }

    // 单节作息修改弹窗（支持微调、快捷课长、同步顺延后续节次）
    val currentEditing = editingSlot
    if (currentEditing != null) {
        TimeSlotEditDialog(
            slot = currentEditing,
            maxSections = maxSections,
            onDismiss = { editingSlot = null },
            onSave = { startStr, endStr, cascade ->
                if (cascade) {
                    val updated = applyTimeSlotUpdate(
                        slots = timeSlots,
                        section = currentEditing.section,
                        newStart = startStr,
                        newEnd = endStr,
                        cascadeSubsequent = true
                    )
                    onUpdateAllTimeSlots(updated)
                } else {
                    onUpdateTimeSlot(currentEditing.section, startStr, endStr)
                }
                editingSlot = null
            }
        )
    }
}

/**
 * 原生分组步进设置行（无嵌套子卡片、无复述副标题、数字严格启用 tnum 等宽对齐）。
 */
@Composable
private fun SettingStepperRow(
    title: String,
    valueText: String,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val decAlpha by animateFloatAsState(
        targetValue = if (canDecrement) 1f else 0.28f,
        animationSpec = tween(160),
        label = "StepperDecAlpha"
    )
    val incAlpha by animateFloatAsState(
        targetValue = if (canIncrement) 1f else 0.28f,
        animationSpec = tween(160),
        label = "StepperIncAlpha"
    )

    val stepBtnShape = RoundedCornerShape(8.dp)
    val stepBtnBg = MaterialTheme.colorScheme.onSurface.copy(
        alpha = if (visuals.isDark) 0.09f else 0.06f
    )
    val iconColor = MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = ClassTrackTextStyles.rowTitle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .graphicsLayer { alpha = decAlpha }
                    .pressScaleClickable(
                        enabled = canDecrement,
                        pressedScale = 0.88f,
                        clipShape = stepBtnShape,
                        onClick = onDecrement
                    )
                    .background(stepBtnBg, stepBtnShape),
                contentAlignment = Alignment.Center
            ) {
                StepperGlyphIcon(isPlus = false, tint = iconColor)
            }

            AnimatedContent(
                targetState = valueText,
                transitionSpec = {
                    (fadeIn(tween(150)) + slideInVertically(tween(170)) { it / 3 }) togetherWith
                        (fadeOut(tween(100)) + slideOutVertically(tween(130)) { -it / 3 })
                },
                contentAlignment = Alignment.Center,
                modifier = Modifier.width(64.dp),
                label = "StepperValueRoll"
            ) { displayed ->
                Text(
                    text = displayed,
                    style = MaterialTheme.typography.labelLarge.tabular().copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .graphicsLayer { alpha = incAlpha }
                    .pressScaleClickable(
                        enabled = canIncrement,
                        pressedScale = 0.88f,
                        clipShape = stepBtnShape,
                        onClick = onIncrement
                    )
                    .background(stepBtnBg, stepBtnShape),
                contentAlignment = Alignment.Center
            ) {
                StepperGlyphIcon(isPlus = true, tint = iconColor)
            }
        }
    }
}

@Composable
private fun StepperGlyphIcon(
    isPlus: Boolean,
    tint: Color
) {
    Canvas(modifier = Modifier.size(12.dp)) {
        val strokePx = 1.6.dp.toPx()
        val cy = size.height / 2f
        val cx = size.width / 2f
        val inset = 1.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(inset, cy),
            end = Offset(size.width - inset, cy),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        if (isPlus) {
            drawLine(
                color = tint,
                start = Offset(cx, inset),
                end = Offset(cx, size.height - inset),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * 权限自检标准分组行（无彩色药丸徽章，以克制的纯状态文本与按需箭头呈现，点击始终可复查）。
 */
@Composable
private fun ReadinessGroupedRow(
    title: String,
    subtitle: String?,
    value: String,
    isVerifiedOk: Boolean?,
    readyColor: Color,
    attentionColor: Color,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val statusColor by animateColorAsState(
        targetValue = when (isVerifiedOk) {
            true -> readyColor
            false -> attentionColor
            null -> visuals.mutedTextColor
        },
        animationSpec = tween(200),
        label = "ReadinessStatusTextColor"
    )

    ClassTrackGroupedRow(
        title = title,
        subtitle = subtitle,
        value = value,
        valueColor = statusColor,
        onClick = onClick,
        showChevron = isVerifiedOk != true
    )
}

/**
 * 单节作息时间调节弹窗：步进调时 + 快捷课长 + 后续节次顺延（全量 ClassTrackSans + tnum）。
 */
@Composable
private fun TimeSlotEditDialog(
    slot: TimeSlot,
    maxSections: Int,
    onDismiss: () -> Unit,
    onSave: (startTime: String, endTime: String, cascadeSubsequent: Boolean) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val initialStart = remember(slot) { parseHhMmToMinutes(slot.startTime) ?: (8 * 60) }
    val initialEnd = remember(slot) {
        (parseHhMmToMinutes(slot.endTime) ?: (initialStart + 45)).coerceAtLeast(initialStart + 5)
    }

    var startMinutes by remember(slot) { mutableIntStateOf(initialStart) }
    var endMinutes by remember(slot) { mutableIntStateOf(initialEnd) }
    var editingStart by remember(slot) { mutableStateOf(true) }
    var cascadeSubsequent by remember(slot) { mutableStateOf(false) }

    val startStr = formatMinutesToHhMm(startMinutes)
    val endStr = formatMinutesToHhMm(endMinutes)
    val isValid = endMinutes > startMinutes
    val duration = (endMinutes - startMinutes).coerceAtLeast(0)
    val durationColor by animateColorAsState(
        targetValue = if (isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        animationSpec = tween(180),
        label = "TimeSlotDurationColor"
    )
    val chipSurfaceBg = MaterialTheme.colorScheme.onSurface.copy(
        alpha = if (visuals.isDark) 0.08f else 0.055f
    )

    ClassTrackModalDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "第 ${slot.section} 节作息时间",
                    style = ClassTrackTextStyles.sectionTitle
                )
                AnimatedContent(
                    targetState = if (isValid) "${duration}分钟" else "时间无效",
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                    label = "TimeSlotDurationText"
                ) { text ->
                    Text(
                        text = text,
                        style = ClassTrackTextStyles.bodySecondary.tabular().copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = durationColor
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimeFieldSelectorBox(
                        label = "上课时刻",
                        value = startStr,
                        selected = editingStart,
                        modifier = Modifier.weight(1f),
                        onClick = { editingStart = true }
                    )
                    TimeFieldSelectorBox(
                        label = "下课时刻",
                        value = endStr,
                        selected = !editingStart,
                        modifier = Modifier.weight(1f),
                        onClick = { editingStart = false }
                    )
                }

                val targetMin = if (editingStart) startMinutes else endMinutes
                val adjustMinutes: (Int) -> Unit = { delta ->
                    val nextVal = (targetMin + delta).coerceIn(0, 23 * 60 + 59)
                    if (editingStart) {
                        val oldDur = (endMinutes - startMinutes).coerceAtLeast(15)
                        startMinutes = nextVal
                        if (endMinutes <= startMinutes) {
                            endMinutes = (startMinutes + oldDur).coerceAtMost(23 * 60 + 59)
                        }
                    } else {
                        endMinutes = nextVal
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimatedContent(
                        targetState = if (editingStart) "微调上课时刻" else "微调下课时刻",
                        transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                        label = "TimeFieldHint"
                    ) { hint ->
                        Text(
                            text = hint,
                            style = ClassTrackTextStyles.caption.copy(fontWeight = FontWeight.Medium),
                            color = visuals.mutedTextColor
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val stepChipShape = RoundedCornerShape(8.dp)
                        listOf(-60 to "-1时", -5 to "-5分", -1 to "-1分", 1 to "+1分", 5 to "+5分", 60 to "+1时")
                            .forEach { (delta, label) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(stepChipShape)
                                        .background(chipSurfaceBg)
                                        .pressScaleClickable(
                                            pressedScale = 0.92f,
                                            clipShape = stepChipShape,
                                            onClick = { adjustMinutes(delta) }
                                        )
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "快捷单节时长",
                        style = ClassTrackTextStyles.caption.copy(fontWeight = FontWeight.Medium),
                        color = visuals.mutedTextColor
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presetShape = RoundedCornerShape(8.dp)
                        listOf(40, 45, 50, 90).forEach { preset ->
                            val active = duration == preset
                            val chipBg by animateColorAsState(
                                targetValue = if (active) {
                                    MaterialTheme.colorScheme.primary.copy(
                                        alpha = if (visuals.isDark) 0.18f else 0.12f
                                    )
                                } else {
                                    chipSurfaceBg
                                },
                                animationSpec = tween(180),
                                label = "DurationPresetBg"
                            )
                            val chipTextColor by animateColorAsState(
                                targetValue = if (active) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                animationSpec = tween(180),
                                label = "DurationPresetText"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(presetShape)
                                    .background(chipBg)
                                    .pressScaleClickable(
                                        pressedScale = 0.93f,
                                        clipShape = presetShape,
                                        onClick = {
                                            endMinutes = (startMinutes + preset).coerceAtMost(23 * 60 + 59)
                                        }
                                    )
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${preset}分",
                                    style = ClassTrackTextStyles.caption.tabular().copy(
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = chipTextColor,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = !isValid,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                    exit = shrinkVertically(tween(130)) + fadeOut(tween(100))
                ) {
                    Text(
                        text = "下课时刻必须晚于上课时刻",
                        style = ClassTrackTextStyles.caption,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (slot.section < maxSections) {
                    val cascadeShape = RoundedCornerShape(12.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cascadeShape)
                            .background(chipSurfaceBg)
                            .clickable(role = Role.Switch) { cascadeSubsequent = !cascadeSubsequent }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "同步顺延第 ${slot.section + 1}–$maxSections 节",
                                style = ClassTrackTextStyles.bodySecondary.tabular().copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "保持后续节次与课间间隔不变",
                                style = ClassTrackTextStyles.caption,
                                color = visuals.mutedTextColor
                            )
                        }
                        Switch(
                            checked = cascadeSubsequent,
                            onCheckedChange = { cascadeSubsequent = it }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(startStr, endStr, cascadeSubsequent) },
                enabled = isValid,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "保存",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "取消",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}

@Composable
private fun TimeFieldSelectorBox(
    label: String,
    value: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val boxShape = RoundedCornerShape(12.dp)
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (visuals.isDark) 0.14f else 0.08f)
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = if (visuals.isDark) 0.08f else 0.05f)
        },
        animationSpec = tween(180),
        label = "TimeFieldBgColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (visuals.isDark) 0.55f else 0.45f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(180),
        label = "TimeFieldBorderColor"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else visuals.mutedTextColor,
        animationSpec = tween(180),
        label = "TimeFieldLabelColor"
    )

    Column(
        modifier = modifier
            .clip(boxShape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = boxShape)
            .pressScaleClickable(
                pressedScale = 0.97f,
                clipShape = boxShape,
                onClick = onClick
            )
            .padding(vertical = 12.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = ClassTrackTextStyles.caption.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = labelColor
        )
        AnimatedContent(
            targetState = value,
            transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
            contentAlignment = Alignment.Center,
            label = "TimeFieldValue"
        ) { text ->
            Text(
                text = text,
                style = ClassTrackTextStyles.sectionTitle.tabular(),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * 干净单层实况通知样式预览（去除多余 OLED 展台外框、多层描边与「示例」徽章）：
 * - 顶部轻量状态栏胶囊条 + 课程实况进度轨迹与「已到教室」交互演示，一体化呈现在单层深色通知面内。
 */
@Composable
private fun LiveNotificationStylePreview(
    onConfirmArrivalClick: (isLiveActive: Boolean) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val isTabActive = LocalIsTabActive.current
    val livePreviewState by ColorOsFluidCloudHelper.islandPreviewState.collectAsStateWithLifecycle()
    var demoArrived by remember { mutableStateOf(false) }

    val themePrimary = MaterialTheme.colorScheme.primary
    val previewAccent by animateColorAsState(
        targetValue = computePreviewAccentColor(themePrimary),
        animationSpec = tween(220),
        label = "PreviewAccentColor"
    )

    val isActiveLive = livePreviewState.isActive
    val displayCapsuleText = if (isActiveLive && livePreviewState.islandCapsuleText.isNotBlank()) {
        livePreviewState.islandCapsuleText
    } else {
        "12m B302"
    }

    val headline = if (isActiveLive) {
        val validRoom = livePreviewState.roomName.takeIf { it.isNotBlank() && it != "待定教室" }
        if (validRoom != null) "${livePreviewState.timeRange} · $validRoom" else livePreviewState.timeRange
    } else {
        "18:30–20:05 · 博学楼 B302"
    }

    val courseLine = if (isActiveLive && livePreviewState.fullCourseName.isNotBlank()) {
        livePreviewState.fullCourseName
    } else {
        "无机及分析化学 · 第10–11节"
    }

    val statusText = when {
        isActiveLive && livePreviewState.cardStatusText.isNotBlank() -> livePreviewState.cardStatusText
        isActiveLive && livePreviewState.progressPercent > 0 -> "正在上课"
        isActiveLive -> "即将上课"
        demoArrived -> "已到达教室 · 祝听课顺利"
        else -> "12 分钟后上课"
    }

    val targetProgressRatio = when {
        isActiveLive -> (livePreviewState.progressPercent / 100f).coerceIn(0f, 1f)
        else -> 0.24f
    }
    val progressRatio by animateFloatAsState(
        targetValue = targetProgressRatio,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 260f),
        label = "PreviewProgressRatio"
    )

    val cardShape = RoundedCornerShape(14.dp)
    val cardBg = if (visuals.isDark) Color(0xFF131720) else Color(0xFF1A1F2B)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 状态栏胶囊预览行（紧凑平铺，无外框描边）
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .height(26.dp)
                    .animateContentSize(spring(dampingRatio = 0.85f, stiffness = 500f))
                    .clip(CircleShape)
                    .background(Color(0xFF07090E))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PulsingStatusDot(
                    color = previewAccent,
                    active = isActiveLive && isTabActive,
                    dotSize = 6.dp
                )
                AnimatedContent(
                    targetState = displayCapsuleText,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) },
                    label = "CapsuleDisplayText"
                ) { capsuleText ->
                    Text(
                        text = capsuleText,
                        style = ClassTrackTextStyles.caption.tabular().copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color(0xFFE6ECF8),
                        maxLines = 1
                    )
                }
            }

            Text(
                text = if (isActiveLive) "实况中" else "状态栏胶囊",
                style = ClassTrackTextStyles.axisNumber,
                color = if (isActiveLive) previewAccent else Color(0xFF8D98AC),
                maxLines = 1
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = headline,
                style = ClassTrackTextStyles.rowTitle.tabular().copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFFF4F7FB),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = courseLine,
                style = ClassTrackTextStyles.caption.tabular(),
                color = Color(0xFF9BA6B8),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val dotCount = 28
        val litDots = if (progressRatio <= 0f) 0 else (progressRatio * dotCount).toInt().coerceIn(1, dotCount)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .height(8.dp)
        ) {
            val radius = 2.4.dp.toPx()
            val startX = radius + 1f
            val usableW = (size.width - startX * 2f).coerceAtLeast(1f)
            val stepX = usableW / (dotCount - 1)
            val cy = size.height / 2f
            for (i in 0 until dotCount) {
                val cx = startX + i * stepX
                if (i < litDots) {
                    if (i == litDots - 1) {
                        drawCircle(
                            color = previewAccent.copy(alpha = 0.30f),
                            radius = radius * 1.5f,
                            center = Offset(cx, cy)
                        )
                    }
                    drawCircle(
                        color = previewAccent,
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                } else {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.18f),
                        radius = radius * 0.88f,
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = statusText,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) },
                label = "PreviewStatusLine"
            ) { text ->
                Text(
                    text = text,
                    style = ClassTrackTextStyles.bodySecondary.tabular().copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = previewAccent,
                    maxLines = 1
                )
            }

            val isConfirmedDemo = demoArrived && !isActiveLive
            val confirmBtnBg by animateColorAsState(
                targetValue = if (isConfirmedDemo) {
                    previewAccent.copy(alpha = 0.22f)
                } else {
                    Color.White.copy(alpha = 0.10f)
                },
                animationSpec = tween(200),
                label = "PreviewArrivalBtnBg"
            )
            val confirmShape = RoundedCornerShape(8.dp)
            Box(
                modifier = Modifier
                    .animateContentSize(spring(dampingRatio = 0.85f, stiffness = 500f))
                    .clip(confirmShape)
                    .background(confirmBtnBg)
                    .pressScaleClickable(
                        pressedScale = 0.93f,
                        clipShape = confirmShape,
                        onClick = {
                            if (!isActiveLive) {
                                demoArrived = !demoArrived
                            }
                            onConfirmArrivalClick(isActiveLive)
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = if (isConfirmedDemo) "已确认" else "已到教室",
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                    label = "PreviewArrivalBtnText"
                ) { label ->
                    Text(
                        text = label,
                        style = ClassTrackTextStyles.caption.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }
    }
}

internal data class OemGuidance(
    val osDisplayLabel: String,
    val batteryTip: String,
    val autoStartTip: String
)

internal fun resolveOemGuidance(
    manufacturer: String,
    brand: String,
    detectedOs: LiveCapsuleOsFamily
): OemGuidance {
    val combined = "$manufacturer $brand".lowercase(Locale.ROOT)
    val isOplus = combined.contains("oppo") || combined.contains("oneplus") || combined.contains("realme")
    val isXiaomi = combined.contains("xiaomi") || combined.contains("redmi") || combined.contains("poco") ||
        detectedOs == LiveCapsuleOsFamily.HYPEROS
    val isVivo = combined.contains("vivo") || combined.contains("iqoo") ||
        detectedOs == LiveCapsuleOsFamily.ORIGINOS
    val isHonorOrHuawei = combined.contains("honor") || combined.contains("huawei") ||
        detectedOs == LiveCapsuleOsFamily.MAGICOS

    return when {
        isOplus -> OemGuidance(
            osDisplayLabel = "ColorOS · OPPO / 一加",
            batteryTip = "防止系统后台冻结休眠",
            autoStartTip = "在「手机管家」允许课轨自启动"
        )
        isXiaomi -> OemGuidance(
            osDisplayLabel = "HyperOS · 小米 / Redmi",
            batteryTip = "建议将省电策略设为无限制",
            autoStartTip = "在「手机管家」开启课轨自启动"
        )
        isVivo -> OemGuidance(
            osDisplayLabel = "OriginOS · vivo / iQOO",
            batteryTip = "允许后台高耗电防清理",
            autoStartTip = "在「i 管家」开启课轨自启动"
        )
        isHonorOrHuawei -> OemGuidance(
            osDisplayLabel = "MagicOS / 华为",
            batteryTip = "应用启动管理建议设为允许后台",
            autoStartTip = "在「手机管家」允许课轨自启动"
        )
        else -> OemGuidance(
            osDisplayLabel = "Android 设备",
            batteryTip = "防止省电模式休眠后台闹钟",
            autoStartTip = "请在系统应用设置中允许后台运行"
        )
    }
}

internal fun parseHhMmToMinutes(time: String): Int? {
    val parts = time.trim().split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

internal fun formatMinutesToHhMm(totalMinutes: Int): String {
    val clamped = totalMinutes.coerceIn(0, 23 * 60 + 59)
    val h = clamped / 60
    val m = clamped % 60
    return String.format(Locale.US, "%02d:%02d", h, m)
}

internal fun applyTimeSlotUpdate(
    slots: List<TimeSlot>,
    section: Int,
    newStart: String,
    newEnd: String,
    cascadeSubsequent: Boolean
): List<TimeSlot> {
    val targetSlot = slots.firstOrNull { it.section == section } ?: return slots
    val oldEndMin = parseHhMmToMinutes(targetSlot.endTime)
    val newEndMin = parseHhMmToMinutes(newEnd)
    val deltaMinutes = if (cascadeSubsequent && oldEndMin != null && newEndMin != null) {
        newEndMin - oldEndMin
    } else {
        0
    }

    return slots.map { slot ->
        when {
            slot.section == section -> slot.copy(startTime = newStart, endTime = newEnd)
            cascadeSubsequent && slot.section > section && deltaMinutes != 0 -> {
                val origStart = parseHhMmToMinutes(slot.startTime)
                val origEnd = parseHhMmToMinutes(slot.endTime)
                if (origStart != null && origEnd != null) {
                    val shiftedStart = (origStart + deltaMinutes).coerceIn(0, 23 * 60 + 58)
                    val dur = (origEnd - origStart).coerceAtLeast(1)
                    val shiftedEnd = (shiftedStart + dur).coerceAtMost(23 * 60 + 59)
                    slot.copy(
                        startTime = formatMinutesToHhMm(shiftedStart),
                        endTime = formatMinutesToHhMm(shiftedEnd)
                    )
                } else {
                    slot
                }
            }
            else -> slot
        }
    }
}

private fun computePreviewAccentColor(themePrimary: Color): Color {
    return if (themePrimary.luminance() < 0.28f) {
        lerp(themePrimary, Color.White, 0.28f)
    } else {
        themePrimary
    }
}

private fun readAppVersionName(context: Context): String = runCatching {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(0)
        )
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
    info.versionName.orEmpty().ifBlank { "1.0.0" }
}.getOrDefault("1.0.0")
