package com.classtrack.app.ui.main

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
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
import com.classtrack.app.ui.theme.ClassTrackCard
import com.classtrack.app.ui.theme.ClassTrackModalDialog
import com.classtrack.app.ui.theme.ClassTrackSubSurface
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.LocalIsTabActive
import com.classtrack.app.ui.theme.PulsingStatusDot
import com.classtrack.app.ui.theme.SlidingSegmentedPillBar
import com.classtrack.app.ui.theme.pressScaleClickable
import java.util.Locale
import kotlinx.coroutines.launch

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
    val isTabActive = LocalIsTabActive.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val refreshSpin = remember { Animatable(0f) }

    val detectedOs = remember { ColorOsFluidCloudHelper.detectDeviceOsFamily() }
    val oemGuidance = remember(detectedOs) {
        resolveOemGuidance(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            detectedOs = detectedOs
        )
    }
    var selectedOsFamily by remember { mutableStateOf(LiveCapsuleOsFamily.AUTO) }

    var showTimeSlotsEditor by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<TimeSlot?>(null) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showDiagnosticsDetail by remember { mutableStateOf(false) }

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
    val verifiedCheckCount = listOf(
        alarmReadiness.canScheduleExactAlarms,
        alarmReadiness.isIgnoringBatteryOptimizations,
        notificationAndLiveOk
    ).count { it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ====================================================================
        // 1. 学期与作息（高危重置收入编辑区并加弹窗确认，支持点选顺延改时）
        // ====================================================================
        ClassTrackCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "学期与作息",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "校准教学周进度与每节上下课时刻",
                        fontSize = 11.5.sp,
                        color = visuals.mutedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                SettingStepperRow(
                    title = "当前学期周次",
                    subtitle = "课表定位与提醒基准周",
                    valueText = "第 $currentWeek 周",
                    canDecrement = currentWeek > 1,
                    canIncrement = currentWeek < totalWeeks,
                    onDecrement = { onChangeCurrentWeek((currentWeek - 1).coerceAtLeast(1)) },
                    onIncrement = { onChangeCurrentWeek((currentWeek + 1).coerceAtMost(totalWeeks)) }
                )

                SectionHairlineDivider(visuals.cardBorderColor)

                SettingStepperRow(
                    title = "学期总周数",
                    subtitle = "最大周次范围（10–25 周）",
                    valueText = "$totalWeeks 周",
                    canDecrement = totalWeeks > 10,
                    canIncrement = totalWeeks < 25,
                    onDecrement = { onChangeTotalWeeks((totalWeeks - 1).coerceAtLeast(10)) },
                    onIncrement = { onChangeTotalWeeks((totalWeeks + 1).coerceAtMost(25)) }
                )

                SectionHairlineDivider(visuals.cardBorderColor)

                SettingStepperRow(
                    title = "每日课程节数",
                    subtitle = "纵向时间轴节数（6–16 节）",
                    valueText = "$maxSections 节",
                    canDecrement = maxSections > 6,
                    canIncrement = maxSections < 16,
                    onDecrement = { onChangeMaxSections((maxSections - 1).coerceAtLeast(6)) },
                    onIncrement = { onChangeMaxSections((maxSections + 1).coerceAtMost(16)) }
                )

                SectionHairlineDivider(visuals.cardBorderColor)

                val firstSlotStart = timeSlots.firstOrNull()?.startTime ?: "08:00"
                val displayedSlots = timeSlots.take(maxSections)
                val timeSlotsHeaderBg by animateColorAsState(
                    targetValue = if (showTimeSlotsEditor) {
                        MaterialTheme.colorScheme.primary.copy(alpha = if (visuals.isDark) 0.12f else 0.08f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(200),
                    label = "TimeSlotsHeaderBg"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(timeSlotsHeaderBg, RoundedCornerShape(10.dp))
                        .pressScaleClickable(
                            pressedScale = 0.98f,
                            clipShape = RoundedCornerShape(10.dp),
                            onClick = { showTimeSlotsEditor = !showTimeSlotsEditor }
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "每节课上下课时间",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${firstSlotStart} 起 · 共 $maxSections 节，点击${if (showTimeSlotsEditor) "收起" else "查看与调整"}",
                            fontSize = 11.sp,
                            color = visuals.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (showTimeSlotsEditor) "收起" else "展开",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        AnimatedChevronIcon(
                            expanded = showTimeSlotsEditor,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 13.dp,
                            strokeWidth = 1.8.dp
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showTimeSlotsEditor,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                    exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
                ) {
                    Column(
                        modifier = Modifier.animateContentSize(
                            spring(dampingRatio = 0.85f, stiffness = 480f)
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // L1 无硬框凹槽面板承载全部节次作息列表，与上方常规设置行拉开清晰空间层次
                        ClassTrackSubSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            recessed = true
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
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
                                            .pressScaleClickable(
                                                pressedScale = 0.985f,
                                                clipShape = RoundedCornerShape(10.dp),
                                                onClick = { editingSlot = slot }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "第 ${slot.section} 节",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.width(64.dp)
                                        )

                                        Text(
                                            text = "${slot.startTime} — ${slot.endTime}",
                                            fontSize = 13.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (duration != null) {
                                                Text(
                                                    text = duration,
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = visuals.mutedTextColor
                                                )
                                            }
                                            Text(
                                                text = "修改 ›",
                                                fontSize = 11.5.sp,
                                                color = visuals.mutedTextColor
                                            )
                                        }
                                    }

                                    if (index < displayedSlots.lastIndex) {
                                        HorizontalDivider(
                                            thickness = 0.4.dp,
                                            color = visuals.cardBorderColor.copy(alpha = 0.28f),
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, end = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "点击任意节次即可调整时刻",
                                fontSize = 11.sp,
                                color = visuals.mutedTextColor
                            )
                            TextButton(
                                onClick = { showResetConfirmDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(28.dp),
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("恢复默认作息", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // ====================================================================
        // 3. 上课实况提醒（开关与选项优先，效果预览随开关联动并匹配主题）
        // ====================================================================
        ClassTrackCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "上课实况提醒",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "顶部状态栏静态胶囊与通知栏进度卡片同步常驻",
                            fontSize = 11.5.sp,
                            color = visuals.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = fluidCloudEnabled,
                        onCheckedChange = onToggleFluidCloud
                    )
                }

                AnimatedVisibility(
                    visible = fluidCloudEnabled,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                    exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionHairlineDivider(visuals.cardBorderColor)

                        // 课前提醒提前量（物理滑动高亮胶囊分段器）
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "课前提醒提前量",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val leadOptions = remember { listOf(10, 15, 20, 30) }
                            val selectedLeadIdx = leadOptions.indexOf(leadMinutes).takeIf { it >= 0 } ?: 1
                            SlidingSegmentedPillBar(
                                items = leadOptions,
                                selectedIndex = selectedLeadIdx,
                                labelProvider = { "${it}分钟" },
                                onSelect = { _, mins -> onChangeLeadMinutes(mins) },
                                containerColor = visuals.recessedSurfaceColor(MaterialTheme.colorScheme),
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth(),
                                height = 42.dp,
                                cornerRadius = 12.dp,
                                innerPadding = 4.dp,
                                fontSize = 12.sp,
                                useGlassStyle = visuals.isGlass
                            )
                        }

                        // 始终展示机型兼容协议与系统实况胶囊权限入口（顶部胶囊与下方卡片一体共存）
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "实况胶囊协议适配",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "识别为 ${oemGuidance.osDisplayLabel}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val protocolPillShape = RoundedCornerShape(999.dp)
                                LiveCapsuleOsFamily.entries.forEach { family ->
                                    val isSelected = selectedOsFamily == family
                                    val chipTextColor by animateColorAsState(
                                        targetValue = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
                                        },
                                        animationSpec = tween(180),
                                        label = "ProtocolChipText"
                                    )
                                    // L1 无硬框轻胶囊（未选态无粗描边，选中态自动主色轻填 + 细折射边）
                                    ClassTrackSubSurface(
                                        modifier = Modifier.pressScaleClickable(
                                            pressedScale = 0.94f,
                                            clipShape = protocolPillShape,
                                            onClick = { selectedOsFamily = family }
                                        ),
                                        shape = protocolPillShape,
                                        isHighlighted = isSelected,
                                        recessed = true
                                    ) {
                                        Text(
                                            text = if (family == LiveCapsuleOsFamily.AUTO) {
                                                "自动识别"
                                            } else {
                                                "${family.displayName} · ${family.featureName.substringBefore(" ")}"
                                            },
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = chipTextColor,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (promotedGranted) "系统实况胶囊权限已就绪" else "需开启系统实况通知权限",
                                    fontSize = 11.5.sp,
                                    color = if (promotedGranted) visuals.mutedTextColor else MaterialTheme.colorScheme.secondary
                                )
                                TextButton(
                                    onClick = { ColorOsFluidCloudHelper.openSystemFluidCloudSettings(context) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(
                                        text = if (promotedGranted) "查看权限" else "去开启 ›",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // 高优先级准时唤醒
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "高优先级准时唤醒",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "息屏省电时优先触发，避免系统延迟",
                                    fontSize = 11.sp,
                                    color = visuals.mutedTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = alarmClockPriorityEnabled,
                                onCheckedChange = onToggleAlarmClockPriority
                            )
                        }

                        SectionHairlineDivider(visuals.cardBorderColor)

                        // 实时效果预览（紧贴配置项之后，测试按钮弱化为次级工具按钮）
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    PulsingStatusDot(
                                        color = if (livePreviewState.isActive) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            visuals.mutedTextColor.copy(alpha = 0.65f)
                                        },
                                        active = livePreviewState.isActive && isTabActive,
                                        dotSize = 6.dp
                                    )
                                    AnimatedContent(
                                        targetState = if (livePreviewState.isActive) "当前实况运行中" else "胶囊与卡片共存预览",
                                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(110)) },
                                        label = "LivePreviewStatusTitle"
                                    ) { titleText ->
                                        Text(
                                            text = titleText,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = livePreviewState.isActive,
                                        enter = scaleIn(spring(dampingRatio = 0.72f, stiffness = 520f)) + fadeIn(tween(150)),
                                        exit = scaleOut(tween(110)) + fadeOut(tween(100))
                                    ) {
                                        TextButton(
                                            onClick = {
                                                ColorOsFluidCloudHelper.cancelFluidCloudNotification(context)
                                                onShowMessage("已收起当前课程提醒")
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text("收起", fontSize = 11.5.sp)
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            promotedGranted = ColorOsFluidCloudHelper.checkPromotedPermission(context)
                                            onTriggerFluidCloudPreview(selectedOsFamily)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            width = 0.75.dp,
                                            color = MaterialTheme.colorScheme.primary.copy(
                                                alpha = if (visuals.isDark) 0.50f else 0.42f
                                            )
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("发送测试", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            NotificationIslandCarouselPreviewCard(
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

        // ====================================================================
        // 4. 后台运行检查（默认折叠明细 + 诚实校验 + 全品牌自适应）
        // ====================================================================
        ClassTrackCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val diagnosticsHeaderBg by animateColorAsState(
                    targetValue = if (showDiagnosticsDetail) {
                        MaterialTheme.colorScheme.primary.copy(alpha = if (visuals.isDark) 0.10f else 0.06f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(200),
                    label = "DiagnosticsHeaderBg"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(diagnosticsHeaderBg, RoundedCornerShape(10.dp))
                        .pressScaleClickable(
                            pressedScale = 0.985f,
                            clipShape = RoundedCornerShape(10.dp),
                            onClick = { showDiagnosticsDetail = !showDiagnosticsDetail }
                        )
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "后台运行自检",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val allReady = verifiedCheckCount == 3
                            val warningTone = if (visuals.isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
                            val summaryBg by animateColorAsState(
                                targetValue = if (allReady) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                } else {
                                    warningTone.copy(alpha = if (visuals.isDark) 0.18f else 0.13f)
                                },
                                animationSpec = tween(220),
                                label = "ReadinessSummaryBg"
                            )
                            val summaryTextColor by animateColorAsState(
                                targetValue = if (allReady) MaterialTheme.colorScheme.primary else warningTone,
                                animationSpec = tween(220),
                                label = "ReadinessSummaryColor"
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = summaryBg,
                                modifier = Modifier.animateContentSize(spring(dampingRatio = 0.85f, stiffness = 500f))
                            ) {
                                AnimatedContent(
                                    targetState = if (allReady) "3/3 已就绪" else "$verifiedCheckCount/3 项就绪",
                                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(110)) },
                                    label = "ReadinessSummaryLabel"
                                ) { label ->
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = summaryTextColor,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        val reminderInfoColor by animateColorAsState(
                            targetValue = if (fluidCloudEnabled) MaterialTheme.colorScheme.primary else visuals.mutedTextColor,
                            animationSpec = tween(200),
                            label = "NextReminderInfoColor"
                        )
                        Text(
                            text = nextReminderInfo,
                            fontSize = 11.5.sp,
                            color = reminderInfoColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (showDiagnosticsDetail) "收起" else "明细",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        AnimatedChevronIcon(
                            expanded = showDiagnosticsDetail,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 13.dp,
                            strokeWidth = 1.8.dp
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showDiagnosticsDetail,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 500f)) + fadeIn(tween(150)),
                    exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHairlineDivider(visuals.cardBorderColor)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "检测环境：${oemGuidance.osDisplayLabel}（点击任意项可复查）",
                                fontSize = 11.sp,
                                color = visuals.mutedTextColor,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    alarmReadiness = CourseAlarmScheduler.inspectReadiness(context)
                                    promotedGranted = ColorOsFluidCloudHelper.checkPromotedPermission(context)
                                    onRefreshAutomaticAlarms()
                                    coroutineScope.launch {
                                        refreshSpin.snapTo(0f)
                                        refreshSpin.animateTo(
                                            targetValue = 360f,
                                            animationSpec = tween(420, easing = FastOutSlowInEasing)
                                        )
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "↻",
                                        fontSize = 12.sp,
                                        modifier = Modifier.graphicsLayer { rotationZ = refreshSpin.value }
                                    )
                                    Text("刷新排程", fontSize = 11.sp)
                                }
                            }
                        }

                        // L1 无硬框凹槽面板承载 4 项后台运行自检明细，以极细分割线梳理层次
                        ClassTrackSubSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            recessed = true
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                BackgroundReadinessRow(
                                    title = "1. 精确闹钟权限",
                                    subtitle = "用于课前、上课与下课准点切换",
                                    badgeText = if (alarmReadiness.canScheduleExactAlarms) "已授权" else "未开启",
                                    isVerifiedOk = alarmReadiness.canScheduleExactAlarms,
                                    onClick = { CourseAlarmScheduler.openExactAlarmPermissionSettings(context) }
                                )

                                HorizontalDivider(
                                    thickness = 0.4.dp,
                                    color = visuals.cardBorderColor.copy(alpha = 0.26f),
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                BackgroundReadinessRow(
                                    title = "2. 电池优化白名单",
                                    subtitle = oemGuidance.batteryTip,
                                    badgeText = if (alarmReadiness.isIgnoringBatteryOptimizations) "已放行" else "去放行",
                                    isVerifiedOk = alarmReadiness.isIgnoringBatteryOptimizations,
                                    onClick = { CourseAlarmScheduler.requestIgnoreBatteryOptimizations(context) }
                                )

                                HorizontalDivider(
                                    thickness = 0.4.dp,
                                    color = visuals.cardBorderColor.copy(alpha = 0.26f),
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                BackgroundReadinessRow(
                                    title = "3. 系统通知与实况胶囊权限",
                                    subtitle = "控制顶部流体云胶囊与通知栏进度卡同步展示",
                                    badgeText = if (notificationAndLiveOk) "已开启" else "去开启",
                                    isVerifiedOk = notificationAndLiveOk,
                                    onClick = { ColorOsFluidCloudHelper.openSystemFluidCloudSettings(context) }
                                )

                                HorizontalDivider(
                                    thickness = 0.4.dp,
                                    color = visuals.cardBorderColor.copy(alpha = 0.26f),
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                // 第 4 项诚实提示：系统不向第三方 App 暴露自启动开关结果
                                BackgroundReadinessRow(
                                    title = "4. 开机与跨天自启动",
                                    subtitle = "${oemGuidance.autoStartTip}（系统无法自动检测）",
                                    badgeText = "前往确认",
                                    isVerifiedOk = null,
                                    onClick = { CourseAlarmScheduler.openOemAutoStartSettings(context) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 底部「关于课轨」二级页面入口卡片（clipShape = null 避免在 ClassTrackCard 内部外沿投影前裁切阴影）
        val settingsIconBitmap = remember(context) { loadLauncherIconBitmap(context, 108) }
        ClassTrackCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .pressScaleClickable(
                    pressedScale = 0.98f,
                    clipShape = null,
                    showRipple = false,
                    onClick = onOpenAboutPage
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (settingsIconBitmap != null) {
                        Image(
                            bitmap = settingsIconBitmap,
                            contentDescription = "课轨图标",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "课",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "关于课轨 ClassTrack",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "v$appVersionName · 检查更新、设备信息与开源说明",
                            fontSize = 11.sp,
                            color = visuals.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = hasAvailableUpdate,
                        enter = scaleIn(spring(dampingRatio = 0.65f, stiffness = 520f)) + fadeIn(tween(180)),
                        exit = scaleOut(tween(120)) + fadeOut(tween(120))
                    ) {
                        val updateTone = if (visuals.isDark) Color(0xFFFB923C) else Color(0xFFC2410C)
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = updateTone.copy(alpha = if (visuals.isDark) 0.18f else 0.13f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                PulsingStatusDot(
                                    color = updateTone,
                                    active = isTabActive,
                                    dotSize = 4.5.dp
                                )
                                Text(
                                    text = "有新版",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = updateTone
                                )
                            }
                        }
                    }
                    Text(
                        text = "›",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = visuals.mutedTextColor
                    )
                }
            }
        }
    }

    // 恢复默认作息二次确认弹窗（升级为统一 L4 模态弹窗，24.dp 圆角 + 液态厚玻璃适配）
    if (showResetConfirmDialog) {
        ClassTrackModalDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = {
                Text(
                    text = "恢复默认作息时间？",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "将把每日总节数还原为 12 节，并覆盖你手动修改过的所有上下课时间。已有课程不会受影响。",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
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
                    Text("确认恢复", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 单节作息修改弹窗（支持点击选时、快捷课长、同步顺延后续节次）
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

@Composable
private fun SectionHairlineDivider(borderColor: Color) {
    HorizontalDivider(
        thickness = 0.5.dp,
        color = borderColor.copy(alpha = 0.42f)
    )
}

@Composable
private fun SettingStepperRow(
    title: String,
    subtitle: String,
    valueText: String,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val decAlpha by animateFloatAsState(
        targetValue = if (canDecrement) 1f else 0.30f,
        animationSpec = tween(160),
        label = "StepperDecAlpha"
    )
    val incAlpha by animateFloatAsState(
        targetValue = if (canIncrement) 1f else 0.30f,
        animationSpec = tween(160),
        label = "StepperIncAlpha"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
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
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = visuals.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // L1 凹槽步进胶囊，左右圆钮采用微抬升触控托底与高刚度按压反馈
        val stepBtnBg = MaterialTheme.colorScheme.surface.copy(
            alpha = if (visuals.isDark) 0.62f else 0.86f
        )
        ClassTrackSubSurface(
            shape = RoundedCornerShape(999.dp),
            recessed = true
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer { alpha = decAlpha }
                        .pressScaleClickable(
                            enabled = canDecrement,
                            pressedScale = 0.84f,
                            clipShape = CircleShape,
                            onClick = onDecrement
                        )
                        .background(stepBtnBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "−",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                AnimatedContent(
                    targetState = valueText,
                    transitionSpec = {
                        (fadeIn(tween(150)) + slideInVertically(tween(170)) { it / 3 }) togetherWith
                            (fadeOut(tween(100)) + slideOutVertically(tween(130)) { -it / 3 })
                    },
                    modifier = Modifier.width(58.dp),
                    label = "StepperValueRoll"
                ) { displayed ->
                    Text(
                        text = displayed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer { alpha = incAlpha }
                        .pressScaleClickable(
                            enabled = canIncrement,
                            pressedScale = 0.84f,
                            clipShape = CircleShape,
                            onClick = onIncrement
                        )
                        .background(stepBtnBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/**
 * 权限自检行：所有条目始终可点击前往系统设置复查；第 4 项诚实标识为「前往确认」
 */
@Composable
private fun BackgroundReadinessRow(
    title: String,
    subtitle: String,
    badgeText: String,
    isVerifiedOk: Boolean?,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val warningTone = if (visuals.isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
    val badgeBg by animateColorAsState(
        targetValue = when (isVerifiedOk) {
            true -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            false -> warningTone.copy(alpha = if (visuals.isDark) 0.18f else 0.13f)
            null -> MaterialTheme.colorScheme.surface.copy(alpha = if (visuals.isDark) 0.68f else 0.88f)
        },
        animationSpec = tween(220),
        label = "ReadinessRowBadgeBg"
    )
    val badgeColor by animateColorAsState(
        targetValue = when (isVerifiedOk) {
            true -> MaterialTheme.colorScheme.primary
            false -> warningTone
            null -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f)
        },
        animationSpec = tween(220),
        label = "ReadinessRowBadgeColor"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScaleClickable(
                pressedScale = 0.98f,
                clipShape = RoundedCornerShape(10.dp),
                onClick = onClick
            )
            .padding(vertical = 7.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                color = visuals.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = badgeBg,
            modifier = Modifier.animateContentSize(spring(dampingRatio = 0.85f, stiffness = 500f))
        ) {
            AnimatedContent(
                targetState = if (isVerifiedOk == true) "✓ $badgeText ›" else "$badgeText ›",
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(110)) },
                label = "ReadinessRowBadgeText"
            ) { text ->
                Text(
                    text = text,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * 单节作息时间调节弹窗：步进调时 + 快捷课长 + 后续节次顺延
 */
@Composable
private fun TimeSlotEditDialog(
    slot: TimeSlot,
    maxSections: Int,
    onDismiss: () -> Unit,
    onSave: (startTime: String, endTime: String, cascadeSubsequent: Boolean) -> Unit
) {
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
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                AnimatedContent(
                    targetState = if (isValid) "${duration}分钟" else "时间无效",
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                    label = "TimeSlotDurationText"
                ) { text ->
                    Text(
                        text = text,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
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

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnimatedContent(
                        targetState = if (editingStart) "微调上课时刻" else "微调下课时刻",
                        transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                        label = "TimeFieldHint"
                    ) { hint ->
                        Text(
                            text = hint,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val stepChipShape = RoundedCornerShape(10.dp)
                        listOf(-60 to "-1时", -5 to "-5分", -1 to "-1分", 1 to "+1分", 5 to "+5分", 60 to "+1时")
                            .forEach { (delta, label) ->
                                ClassTrackSubSurface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .pressScaleClickable(
                                            pressedScale = 0.90f,
                                            clipShape = stepChipShape,
                                            onClick = { adjustMinutes(delta) }
                                        ),
                                    shape = stepChipShape,
                                    recessed = true
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                    )
                                }
                            }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "按单节时长设置下课",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val presetShape = RoundedCornerShape(10.dp)
                        listOf(40, 45, 50, 90).forEach { preset ->
                            val active = duration == preset
                            val chipTextColor by animateColorAsState(
                                targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                animationSpec = tween(180),
                                label = "DurationPresetText"
                            )
                            // 无硬框 L1 凹槽时长胶囊，仅选中项亮起主色微光与折射细边
                            ClassTrackSubSurface(
                                modifier = Modifier
                                    .weight(1f)
                                    .pressScaleClickable(
                                        pressedScale = 0.93f,
                                        clipShape = presetShape,
                                        onClick = {
                                            endMinutes = (startMinutes + preset).coerceAtMost(23 * 60 + 59)
                                        }
                                    ),
                                shape = presetShape,
                                isHighlighted = active,
                                recessed = true
                            ) {
                                Text(
                                    text = "${preset}分",
                                    fontSize = 11.5.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = chipTextColor,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 7.dp)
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
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (slot.section < maxSections) {
                    val cascadeShape = RoundedCornerShape(12.dp)
                    ClassTrackSubSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressScaleClickable(
                                pressedScale = 0.985f,
                                clipShape = cascadeShape,
                                onClick = { cascadeSubsequent = !cascadeSubsequent }
                            ),
                        shape = cascadeShape,
                        recessed = true
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                Text(
                                    text = "同步顺延第 ${slot.section + 1}–$maxSections 节",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "保持后续节次与课间间隔不变",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = cascadeSubsequent,
                                onCheckedChange = { cascadeSubsequent = it }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(startStr, endStr, cascadeSubsequent) },
                enabled = isValid
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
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
    val boxShape = RoundedCornerShape(12.dp)
    val labelColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "TimeFieldLabelColor"
    )

    // L1 无硬框凹槽时段选择框，选中时平滑升阶并亮起主色折射边
    ClassTrackSubSurface(
        modifier = modifier.pressScaleClickable(
            pressedScale = 0.96f,
            clipShape = boxShape,
            onClick = onClick
        ),
        shape = boxShape,
        isHighlighted = selected,
        recessed = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = labelColor
            )
            AnimatedContent(
                targetState = value,
                transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                label = "TimeFieldValue"
            ) { text ->
                Text(
                    text = text,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * 统一共存通知预览组件（顶部状态栏静态胶囊 + 下拉通知栏进度卡片同框并存）：
 * - 上方：纯黑圆角药丸胶囊（柔光圆点 + 严格限宽静态短文本，绝不滚动轮播）；
 * - 下方：完整课程实况进度卡片（时间教室、课名、28点实时进度轨迹、状态文字与「已到教室」交互按钮）。
 */
@Composable
private fun NotificationIslandCarouselPreviewCard(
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
        "18:30-20:05 · 博学楼 B302"
    }

    val courseLine = if (isActiveLive && livePreviewState.fullCourseName.isNotBlank()) {
        livePreviewState.fullCourseName
    } else {
        "无机及分析化学 · 第10-11节"
    }

    val statusText = when {
        isActiveLive && livePreviewState.cardStatusText.isNotBlank() -> livePreviewState.cardStatusText
        isActiveLive && livePreviewState.progressPercent > 0 -> "正在上课"
        isActiveLive -> "即将上课"
        demoArrived -> "已到达教室 · 祝听课顺利"
        else -> "12分钟后上课"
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

    val capsuleGlowColor by animateColorAsState(
        targetValue = if (isActiveLive) previewAccent else Color(0xFF7189FF),
        animationSpec = tween(220),
        label = "CapsuleGlowColor"
    )
    val capsuleBadgeColor by animateColorAsState(
        targetValue = if (isActiveLive) previewAccent else Color(0xFFCBD5E1),
        animationSpec = tween(200),
        label = "CapsuleBadgeColor"
    )

    // 精雕 OLED 深空展台凹槽（无冗余杂框，顶缘微光描边 + 嵌入式顶部状态栏环境光晕 + 内卡纯净分层）
    val stageShape = RoundedCornerShape(18.dp)
    val isDarkTheme = visuals.isDark
    val stageBgTop = if (isDarkTheme) Color(0xFF0E121C) else Color(0xFF151823)
    val stageBgBottom = if (isDarkTheme) Color(0xFF151B2A) else Color(0xFF1D202F)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(stageShape)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val radiusPx = 18.dp.toPx()
                val strokePx = 0.85.dp.toPx()
                val halfStroke = strokePx * 0.5f

                val bgBrush = Brush.verticalGradient(
                    colors = listOf(stageBgTop, stageBgBottom),
                    startY = 0f,
                    endY = h.coerceAtLeast(1f)
                )
                // 顶部状态栏环境微光：模拟 OLED 展台顶部柔光漫射
                val topGlowBrush = Brush.radialGradient(
                    colors = listOf(
                        previewAccent.copy(alpha = if (isActiveLive) 0.16f else 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.06f),
                    radius = (w * 0.68f).coerceAtLeast(32f)
                )
                // 顶部极细凹槽内沿阴翳，增强嵌入 L2 卡片的视窗纵深
                val topRecessShadowBrush = Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent),
                    startY = 0f,
                    endY = 7.dp.toPx().coerceAtLeast(1f)
                )
                val rimPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = halfStroke,
                            top = halfStroke,
                            right = (w - halfStroke).coerceAtLeast(halfStroke),
                            bottom = (h - halfStroke).coerceAtLeast(halfStroke),
                            cornerRadius = CornerRadius((radiusPx - halfStroke).coerceAtLeast(0f))
                        )
                    )
                }
                val rimBrush = Brush.verticalGradient(
                    0.0f to lerp(Color.White, previewAccent, 0.35f).copy(alpha = if (isActiveLive) 0.30f else 0.18f),
                    0.35f to previewAccent.copy(alpha = 0.10f),
                    1.0f to Color.White.copy(alpha = 0.05f),
                    startY = 0f,
                    endY = h.coerceAtLeast(1f)
                )
                val rimStroke = Stroke(width = strokePx)

                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawRect(brush = topGlowBrush)
                    drawRect(brush = topRecessShadowBrush, size = Size(w, 7.dp.toPx()))
                    drawPath(path = rimPath, brush = rimBrush, style = rimStroke)
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 上方区域：顶部状态栏静态实况胶囊（常驻居中展示，不轮播不滚屏）
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "顶部状态栏 · 静态实况胶囊",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF94A3B8)
                    )
                    Text(
                        text = if (isActiveLive) "实况运行中" else "静态常驻示例",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = capsuleBadgeColor
                    )
                }

                Box(
                    modifier = Modifier
                        .wrapContentWidth()
                        .height(36.dp)
                        .animateContentSize(spring(dampingRatio = 0.85f, stiffness = 500f))
                        .clip(CircleShape)
                        .drawWithCache {
                            val w = size.width
                            val h = size.height
                            val strokePx = 0.85.dp.toPx()
                            val halfStroke = strokePx * 0.5f
                            val pillRadius = (h * 0.5f - halfStroke).coerceAtLeast(0f)
                            val pillPath = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        left = halfStroke,
                                        top = halfStroke,
                                        right = (w - halfStroke).coerceAtLeast(halfStroke),
                                        bottom = (h - halfStroke).coerceAtLeast(halfStroke),
                                        cornerRadius = CornerRadius(pillRadius, pillRadius)
                                    )
                                )
                            }
                            val pillRimBrush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    Color.White.copy(alpha = 0.06f)
                                ),
                                startY = 0f,
                                endY = h.coerceAtLeast(1f)
                            )
                            val pillStroke = Stroke(width = strokePx)
                            onDrawBehind {
                                drawRect(color = Color(0xFF05070B))
                                drawPath(path = pillPath, brush = pillRimBrush, style = pillStroke)
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        PulsingStatusDot(
                            color = capsuleGlowColor,
                            active = isActiveLive && isTabActive,
                            dotSize = 7.dp
                        )

                        AnimatedContent(
                            targetState = displayCapsuleText,
                            transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) },
                            label = "CapsuleDisplayText"
                        ) { capsuleText ->
                            Text(
                                text = capsuleText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDCE4FF),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 下方区域：下拉通知栏 / 锁屏同步展开的课程实况进度卡片（深空微梯度分层 + 顶部柔和反光描边 + 底部柔和接触影）
            val innerCardShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val shadowBandPx = 6.dp.toPx()
                        val contactShadowBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.34f),
                                Color.Transparent
                            ),
                            startY = h - 2.dp.toPx(),
                            endY = h + shadowBandPx
                        )
                        onDrawBehind {
                            drawRoundRect(
                                brush = contactShadowBrush,
                                topLeft = Offset(6.dp.toPx(), h - 2.dp.toPx()),
                                size = Size((w - 12.dp.toPx()).coerceAtLeast(0f), shadowBandPx + 2.dp.toPx()),
                                cornerRadius = CornerRadius(12.dp.toPx())
                            )
                        }
                    }
                    .clip(innerCardShape)
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val cornerPx = 14.dp.toPx()
                        val strokePx = 0.75.dp.toPx()
                        val halfStroke = strokePx * 0.5f

                        val cardBgBrush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF151E32), Color(0xFF0E1526)),
                            startY = 0f,
                            endY = h.coerceAtLeast(1f)
                        )
                        val cardRimPath = Path().apply {
                            addRoundRect(
                                RoundRect(
                                    left = halfStroke,
                                    top = halfStroke,
                                    right = (w - halfStroke).coerceAtLeast(halfStroke),
                                    bottom = (h - halfStroke).coerceAtLeast(halfStroke),
                                    cornerRadius = CornerRadius((cornerPx - halfStroke).coerceAtLeast(0f))
                                )
                            )
                        }
                        val cardRimBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.03f)
                            ),
                            startY = 0f,
                            endY = h.coerceAtLeast(1f)
                        )
                        val cardStroke = Stroke(width = strokePx)

                        onDrawBehind {
                            drawRect(brush = cardBgBrush)
                            drawPath(path = cardRimPath, brush = cardRimBrush, style = cardStroke)
                        }
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = headline,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF8FAFC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            androidx.compose.animation.AnimatedVisibility(
                                visible = !isActiveLive,
                                enter = scaleIn(spring(dampingRatio = 0.78f, stiffness = 520f)) + fadeIn(tween(140)),
                                exit = scaleOut(tween(100)) + fadeOut(tween(100))
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.White.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = "示例",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFCBD5E1),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1E2638))
                                .border(0.6.dp, previewAccent.copy(alpha = 0.42f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0E1526)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(previewAccent)
                                )
                            }
                        }
                    }

                    Text(
                        text = courseLine,
                        fontSize = 12.sp,
                        color = Color(0xFFA6B0C0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val dotCount = 28
                    val litDots = if (progressRatio <= 0f) 0 else (progressRatio * dotCount).toInt().coerceIn(1, dotCount)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .height(10.dp)
                    ) {
                        val radius = 2.6.dp.toPx()
                        val startX = radius + 1f
                        val usableW = (size.width - startX * 2f).coerceAtLeast(1f)
                        val stepX = usableW / (dotCount - 1)
                        val cy = size.height / 2f
                        for (i in 0 until dotCount) {
                            val cx = startX + i * stepX
                            if (i < litDots) {
                                if (i == litDots - 1) {
                                    drawCircle(
                                        color = previewAccent.copy(alpha = 0.35f),
                                        radius = radius * 1.55f,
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
                                    color = Color.White.copy(alpha = 0.20f),
                                    radius = radius * 0.9f,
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
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = previewAccent,
                                maxLines = 1
                            )
                        }

                        val isConfirmedDemo = demoArrived && !isActiveLive
                        val confirmBtnBg by animateColorAsState(
                            targetValue = if (isConfirmedDemo) previewAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.13f),
                            animationSpec = tween(200),
                            label = "PreviewArrivalBtnBg"
                        )
                        val confirmBtnBorder by animateColorAsState(
                            targetValue = if (isConfirmedDemo) previewAccent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f),
                            animationSpec = tween(200),
                            label = "PreviewArrivalBtnBorder"
                        )
                        val confirmShape = RoundedCornerShape(16.dp)
                        Surface(
                            shape = confirmShape,
                            color = confirmBtnBg,
                            border = BorderStroke(0.6.dp, confirmBtnBorder),
                            modifier = Modifier
                                .animateContentSize(spring(dampingRatio = 0.85f, stiffness = 500f))
                                .pressScaleClickable(
                                    pressedScale = 0.92f,
                                    clipShape = confirmShape,
                                    onClick = {
                                        if (!isActiveLive) {
                                            demoArrived = !demoArrived
                                        }
                                        onConfirmArrivalClick(isActiveLive)
                                    }
                                )
                        ) {
                            AnimatedContent(
                                targetState = if (isConfirmedDemo) "✓ 已确认" else "已到教室",
                                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                                label = "PreviewArrivalBtnText"
                            ) { label ->
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE2E8F0),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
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
