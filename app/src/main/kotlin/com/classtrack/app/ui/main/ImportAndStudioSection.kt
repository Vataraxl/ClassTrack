package com.classtrack.app.ui.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.classtrack.app.data.CourseImporter
import com.classtrack.app.data.DataRepository
import com.classtrack.app.data.ThemePaletteGenerator
import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.CornerStyle
import com.classtrack.app.data.model.CourseCardStyle
import com.classtrack.app.data.model.CustomLyricItem
import com.classtrack.app.data.model.CustomThemeConfig
import com.classtrack.app.data.model.DefaultPresets
import com.classtrack.app.data.model.GridStyle
import com.classtrack.app.data.model.MusicGenre
import com.classtrack.app.data.model.ThemeFontPreset
import com.classtrack.app.data.model.ThemeStyleOverride
import com.classtrack.app.data.model.ThemeStyleSpec
import com.classtrack.app.data.model.UiStyle
import com.classtrack.app.ui.theme.AnimatedChevronIcon
import com.classtrack.app.ui.theme.ClassTrackChevronIcon
import com.classtrack.app.ui.theme.ClassTrackGroupFooter
import com.classtrack.app.ui.theme.ClassTrackGroupHeader
import com.classtrack.app.ui.theme.ClassTrackGroupedContainer
import com.classtrack.app.ui.theme.ClassTrackGroupedDivider
import com.classtrack.app.ui.theme.ClassTrackGroupedRow
import com.classtrack.app.ui.theme.ClassTrackModalDialog
import com.classtrack.app.ui.theme.ClassTrackModalSheetSurface
import com.classtrack.app.ui.theme.ClassTrackPrimaryButton
import com.classtrack.app.ui.theme.ClassTrackTextStyles
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.LocalIsTabActive
import com.classtrack.app.ui.theme.ZtmyPrimary
import com.classtrack.app.ui.theme.ZtmySecondary
import com.classtrack.app.ui.theme.ZtmyTertiary
import com.classtrack.app.ui.theme.displayFontFamilyFor
import com.classtrack.app.ui.theme.numericFontFamilyFor
import com.classtrack.app.ui.theme.parseHexColor
import com.classtrack.app.ui.theme.pressScaleClickable
import com.classtrack.app.ui.theme.tabular
import com.classtrack.app.ui.theme.themePreviewSwatches
import com.classtrack.app.ui.theme.withDisplayFont
import com.classtrack.app.ui.theme.withNumericFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 导课与备份页面（原生分组列表结构：教务系统导课 / 导入与备份 / 数据管理）
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ImportCenterSection(
    selectedPortalId: String,
    recentPortalIds: List<String>,
    onSelectPortal: (String) -> Unit,
    onImportRawText: (String) -> Unit,
    onApplyImportResult: (CourseImporter.ImportResult) -> Unit,
    onExportBackupJson: () -> String,
    onExportShareToken: () -> String,
    onBuildDeepSeekSchedulePrompt: () -> String,
    onClearAllCourses: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val fieldColors = studioTextFieldColors()

    val portals = DefaultPresets.universityPortals
    val primaryPortal = remember(selectedPortalId, portals) {
        portals.firstOrNull { it.id == selectedPortalId } ?: portals.first()
    }

    var eduUrl by remember(primaryPortal.id) { mutableStateOf("") }
    var showCustomUrlInput by remember { mutableStateOf(false) }
    var showUniversitySubPage by remember { mutableStateOf(false) }
    var showWebViewDialog by remember { mutableStateOf(false) }
    var webViewTargetUrl by remember { mutableStateOf("") }
    var showAiScheduleSheet by remember { mutableStateOf(false) }
    var showQuickImportSheet by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var copiedActionKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedActionKey) {
        if (copiedActionKey != null) {
            delay(1400L)
            copiedActionKey = null
        }
    }

    val scrollState = rememberScrollState()

    val openInAppWebView: (String) -> Unit = { targetUrl ->
        val trimmed = targetUrl.trim().replace("newjwxt.bjfu.cn", "newjwxt.bjfu.edu.cn")
        val normalized = when {
            trimmed.isEmpty() -> ""
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains("newjwxt.bjfu.edu.cn") -> "http://$trimmed"
            else -> "https://$trimmed"
        }
        webViewTargetUrl = normalized
        showWebViewDialog = true
    }

    if (showUniversitySubPage) {
        UniversityPickerSubPageDialog(
            universityPortals = portals,
            selectedPortalId = primaryPortal.id,
            onDismiss = { showUniversitySubPage = false },
            onSelectPortal = { preset ->
                onSelectPortal(preset.id)
                eduUrl = ""
                onShowMessage("已选择「${preset.schoolName}」")
            },
            onOpenPortalNow = { preset ->
                onSelectPortal(preset.id)
                eduUrl = ""
                openInAppWebView(preset.url)
            }
        )
    }

    if (showWebViewDialog) {
        CampusWebViewImportDialog(
            initialUrl = webViewTargetUrl,
            universityPortals = portals,
            onDismiss = { showWebViewDialog = false },
            onExtractSuccess = { extractedTextOrJson ->
                showWebViewDialog = false
                onImportRawText(extractedTextOrJson)
            },
            onShowMessage = onShowMessage
        )
    }

    if (showAiScheduleSheet) {
        AiScheduleImportBottomSheet(
            onBuildDeepSeekSchedulePrompt = onBuildDeepSeekSchedulePrompt,
            onImportRawText = onImportRawText,
            onShowMessage = onShowMessage,
            onDismiss = { showAiScheduleSheet = false }
        )
    }

    if (showQuickImportSheet) {
        QuickImportBottomSheet(
            onImportRawText = onImportRawText,
            onShowMessage = onShowMessage,
            onDismiss = { showQuickImportSheet = false }
        )
    }

    if (showClearConfirmDialog) {
        ClassTrackModalDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = {
                Text(
                    text = "清空当前课表",
                    style = ClassTrackTextStyles.sectionTitle,
                    color = colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "确定要清空本地所有已添加的课程吗？清空后课表将恢复为空白状态。",
                    style = ClassTrackTextStyles.bodySecondary,
                    color = visuals.mutedTextColor
                )
            },
            confirmButton = {
                Button(
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    ),
                    onClick = {
                        showClearConfirmDialog = false
                        onClearAllCourses()
                        onShowMessage("已清空当前课表")
                    }
                ) {
                    Text(
                        text = "确认清空",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text(text = "取消", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {
        // ====================================================================
        // 分组 1：教务系统导课
        // ====================================================================
        ClassTrackGroupHeader(title = "教务系统导课", topPadding = 12.dp)

        ClassTrackGroupedContainer {
            ClassTrackGroupedRow(
                title = primaryPortal.schoolName,
                subtitle = "${primaryPortal.portalLabel} · ${primaryPortal.systemType}",
                onClick = { showUniversitySubPage = true }
            )

            ClassTrackGroupedDivider()

            ClassTrackGroupedRow(
                title = "手动输入教务网址",
                value = if (eduUrl.isNotBlank()) "已填写" else null,
                valueColor = if (eduUrl.isNotBlank()) colorScheme.primary else Color.Unspecified,
                onClick = { showCustomUrlInput = !showCustomUrlInput },
                trailingContent = {
                    AnimatedChevronIcon(
                        expanded = showCustomUrlInput,
                        tint = visuals.mutedTextColor.copy(alpha = 0.60f),
                        size = 14.dp,
                        strokeWidth = 1.5.dp
                    )
                },
                showChevron = false
            )

            AnimatedVisibility(
                visible = showCustomUrlInput,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = eduUrl,
                        onValueChange = { eduUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        textStyle = MaterialTheme.typography.bodyLarge.tabular(),
                        placeholder = {
                            Text(
                                text = "输入教务系统网址（留空使用当前高校）",
                                style = ClassTrackTextStyles.bodySecondary,
                                color = visuals.mutedTextColor
                            )
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ClassTrackPrimaryButton(
            text = "打开教务系统导课",
            onClick = {
                val target = eduUrl.ifBlank { primaryPortal.url }
                openInAppWebView(target)
            },
            modifier = Modifier.fillMaxWidth()
        )

        // ====================================================================
        // 分组 2：快捷导课（精简为 2 个高区分度主入口，次级动作收拢进底部抽屉）
        // ====================================================================
        ClassTrackGroupHeader(title = "快捷导课", topPadding = 22.dp)

        ClassTrackGroupedContainer {
            ClassTrackGroupedRow(
                title = "AI 识别导课",
                subtitle = "发给 AI 转换截图或文本，一步导入",
                value = "截图 / 文本",
                leadingContent = {
                    ImportRowVectorBadge(kind = ImportBadgeKind.AI_SCAN)
                },
                onClick = { showAiScheduleSheet = true }
            )

            ClassTrackGroupedDivider(startIndent = 60.dp)

            ClassTrackGroupedRow(
                title = "文件与文本导入",
                subtitle = "读取剪贴板、JSON/CSV 文件或口令",
                value = "文件 · 口令",
                leadingContent = {
                    ImportRowVectorBadge(kind = ImportBadgeKind.FILE_TEXT)
                },
                onClick = { showQuickImportSheet = true }
            )
        }

        // ====================================================================
        // 分组 3：备份与分享（双列并排快捷卡，消除冗长单列视觉疲劳）
        // ====================================================================
        ClassTrackGroupHeader(title = "备份与分享", topPadding = 22.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ImportBackupQuickCard(
                kind = ImportBadgeKind.EXPORT_JSON,
                title = "导出 JSON 备份",
                subtitle = if (copiedActionKey == "json_backup") "已复制到剪贴板" else "完整课表防丢备份",
                highlighted = copiedActionKey == "json_backup",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val jsonBackup = onExportBackupJson()
                    clipboard.setPrimaryClip(ClipData.newPlainText("ClassTrackJson", jsonBackup))
                    copiedActionKey = "json_backup"
                    onShowMessage("已复制完整课表 JSON 备份")
                }
            )

            ImportBackupQuickCard(
                kind = ImportBadgeKind.SHARE_TOKEN,
                title = "复制分享口令",
                subtitle = if (copiedActionKey == "share_token") "已复制分享口令" else "发给好友一键导入",
                highlighted = copiedActionKey == "share_token",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val token = onExportShareToken()
                    clipboard.setPrimaryClip(ClipData.newPlainText("ClassTrackToken", token))
                    copiedActionKey = "share_token"
                    onShowMessage("已复制课表分享口令")
                }
            )
        }

        // ====================================================================
        // 分组 4：数据管理
        // ====================================================================
        ClassTrackGroupHeader(title = "数据管理", topPadding = 22.dp)

        ClassTrackGroupedContainer {
            ClassTrackGroupedRow(
                title = "清空当前课表",
                titleColor = colorScheme.error,
                showChevron = false,
                onClick = { showClearConfirmDialog = true }
            )
        }

        ClassTrackGroupFooter(text = "仅清空本地已添加的课程，操作前建议先导出 JSON 备份。")

        Spacer(modifier = Modifier.height(28.dp))
    }
}

private enum class ImportBadgeKind {
    AI_SCAN,
    FILE_TEXT,
    EXPORT_JSON,
    SHARE_TOKEN
}

/**
 * 克制的单色矢量微图标徽章（Canvas 绘制，零 Emoji、零多余光晕，自动随主题主色适配）
 */
@Composable
private fun ImportRowVectorBadge(
    kind: ImportBadgeKind,
    highlighted: Boolean = false,
    size: Dp = 32.dp
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val tint = colorScheme.primary
    val bgAlpha = when {
        highlighted && visuals.isDark -> 0.24f
        highlighted -> 0.16f
        visuals.isDark -> 0.15f
        else -> 0.09f
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = bgAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = Stroke(width = 1.55.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            when (kind) {
                ImportBadgeKind.AI_SCAN -> {
                    val cx = w * 0.46f
                    val cy = h * 0.50f
                    val outer = w * 0.36f
                    val star = Path().apply {
                        moveTo(cx, cy - outer)
                        quadraticTo(cx, cy, cx + outer, cy)
                        quadraticTo(cx, cy, cx, cy + outer)
                        quadraticTo(cx, cy, cx - outer, cy)
                        quadraticTo(cx, cy, cx, cy - outer)
                        close()
                    }
                    drawPath(path = star, color = tint, style = stroke)
                    drawCircle(
                        color = tint,
                        radius = 1.25.dp.toPx(),
                        center = Offset(w * 0.84f, h * 0.22f)
                    )
                }

                ImportBadgeKind.FILE_TEXT -> {
                    val doc = Path().apply {
                        moveTo(w * 0.20f, h * 0.12f)
                        lineTo(w * 0.58f, h * 0.12f)
                        lineTo(w * 0.82f, h * 0.36f)
                        lineTo(w * 0.82f, h * 0.88f)
                        lineTo(w * 0.20f, h * 0.88f)
                        close()
                    }
                    drawPath(path = doc, color = tint, style = stroke)
                    drawLine(tint, Offset(w * 0.34f, h * 0.54f), Offset(w * 0.68f, h * 0.54f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.34f, h * 0.72f), Offset(w * 0.58f, h * 0.72f), stroke.width, StrokeCap.Round)
                }

                ImportBadgeKind.EXPORT_JSON -> {
                    val tray = Path().apply {
                        moveTo(w * 0.16f, h * 0.60f)
                        lineTo(w * 0.16f, h * 0.84f)
                        lineTo(w * 0.84f, h * 0.84f)
                        lineTo(w * 0.84f, h * 0.60f)
                    }
                    drawPath(path = tray, color = tint, style = stroke)
                    drawLine(tint, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.50f, h * 0.16f), stroke.width, StrokeCap.Round)
                    val head = Path().apply {
                        moveTo(w * 0.30f, h * 0.34f)
                        lineTo(w * 0.50f, h * 0.16f)
                        lineTo(w * 0.70f, h * 0.34f)
                    }
                    drawPath(path = head, color = tint, style = stroke)
                }

                ImportBadgeKind.SHARE_TOKEN -> {
                    val left = Offset(w * 0.22f, h * 0.50f)
                    val topRight = Offset(w * 0.76f, h * 0.22f)
                    val botRight = Offset(w * 0.76f, h * 0.78f)
                    val nodeR = 2.0.dp.toPx()
                    drawLine(tint, left, topRight, stroke.width * 0.9f, StrokeCap.Round)
                    drawLine(tint, left, botRight, stroke.width * 0.9f, StrokeCap.Round)
                    drawCircle(color = tint, radius = nodeR, center = left)
                    drawCircle(color = tint, radius = nodeR, center = topRight)
                    drawCircle(color = tint, radius = nodeR, center = botRight)
                }
            }
        }
    }
}

/**
 * 导课页底部双列并排「备份与分享」快捷卡：
 * 单层磨砂/实色表面，与 AppearanceMaterialTile 同源，具备轻按压缩放与复制成功反馈。
 */
@Composable
private fun ImportBackupQuickCard(
    kind: ImportBadgeKind,
    title: String,
    subtitle: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 580f),
        label = "ImportBackupCardScale"
    )
    val subColor by animateColorAsState(
        targetValue = if (highlighted) colorScheme.primary else visuals.mutedTextColor,
        animationSpec = tween(180),
        label = "ImportBackupSubColor"
    )

    ClassTrackGroupedContainer(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ImportRowVectorBadge(
                kind = kind,
                highlighted = highlighted,
                size = 32.dp
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = ClassTrackTextStyles.rowTitle.copy(fontWeight = FontWeight.Medium),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = ClassTrackTextStyles.caption,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * AI 识别导课底部抽屉：
 * 整合「复制 AI 导课提示词」「一键读取剪贴板导入」与「手动粘贴 AI 返回内容」，
 * 形成清晰闭环，不再在主页面平铺多个同质行。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiScheduleImportBottomSheet(
    onBuildDeepSeekSchedulePrompt: () -> String,
    onImportRawText: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val fieldColors = studioTextFieldColors()

    var hasCopiedPrompt by remember { mutableStateOf(false) }
    var pasteInput by remember { mutableStateOf("") }

    val dismissSheet: () -> Unit = {
        coroutineScope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color.Transparent,
        contentColor = colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = visuals.scrimColor,
        contentWindowInsets = { WindowInsets(0) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        ClassTrackModalSheetSurface(showDragHandle = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI 识别导课",
                        style = ClassTrackTextStyles.sectionTitle,
                        color = colorScheme.onSurface
                    )
                    TextButton(
                        onClick = dismissSheet,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(text = "关闭", style = MaterialTheme.typography.labelLarge)
                    }
                }

                ClassTrackGroupHeader(title = "两步导入", topPadding = 8.dp)

                ClassTrackGroupedContainer {
                    ClassTrackGroupedRow(
                        title = "1. 复制 AI 导课提示词",
                        subtitle = "连同课表截图或文字发给 DeepSeek / 豆包等",
                        value = if (hasCopiedPrompt) "已复制" else "复制模板",
                        valueColor = colorScheme.primary,
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val prompt = onBuildDeepSeekSchedulePrompt()
                            clipboard.setPrimaryClip(ClipData.newPlainText("DeepSeekSchedulePrompt", prompt))
                            hasCopiedPrompt = true
                            onShowMessage("已复制 AI 导课提示词，请发给 AI 助手并附课表截图")
                        }
                    )

                    ClassTrackGroupedDivider()

                    ClassTrackGroupedRow(
                        title = "2. 从剪贴板导入 AI 结果",
                        subtitle = "复制 AI 输出的 JSON 课表后点此识别",
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clipText = clipboard.primaryClip
                                ?.takeIf { it.itemCount > 0 }
                                ?.getItemAt(0)
                                ?.coerceToText(context)
                                ?.toString()
                                ?: ""
                            if (clipText.isNotBlank()) {
                                dismissSheet()
                                onImportRawText(clipText)
                            } else {
                                onShowMessage("剪贴板为空，请先复制 AI 输出的课表内容")
                            }
                        }
                    )
                }

                ClassTrackGroupHeader(title = "或直接粘贴 AI 返回结果", topPadding = 18.dp)

                OutlinedTextField(
                    value = pasteInput,
                    onValueChange = { pasteInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(124.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    placeholder = {
                        Text(
                            text = "粘贴 AI 返回的 JSON 代码块或课表文本",
                            style = ClassTrackTextStyles.bodySecondary,
                            color = visuals.mutedTextColor
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                ClassTrackPrimaryButton(
                    text = "识别并导入课表",
                    onClick = {
                        if (pasteInput.isBlank()) {
                            onShowMessage("请先粘贴 AI 返回的课表内容")
                        } else {
                            val payload = pasteInput
                            dismissSheet()
                            onImportRawText(payload)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * 文件与文本导入底部抽屉：
 * 将原主页面平铺的「剪贴板」「本地文件」「手动粘贴」收拢为统一工作区，减少页面信息密度。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickImportBottomSheet(
    onImportRawText: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val fieldColors = studioTextFieldColors()

    var rawTextInput by remember { mutableStateOf("") }

    val dismissSheet: () -> Unit = {
        coroutineScope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val content = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    ?: ""
                if (content.isNotBlank()) {
                    dismissSheet()
                    onImportRawText(content)
                } else {
                    onShowMessage("所选文件内容为空")
                }
            }.onFailure {
                onShowMessage("读取文件失败，请重试")
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color.Transparent,
        contentColor = colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = visuals.scrimColor,
        contentWindowInsets = { WindowInsets(0) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        ClassTrackModalSheetSurface(showDragHandle = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "文件与文本导入",
                        style = ClassTrackTextStyles.sectionTitle,
                        color = colorScheme.onSurface
                    )
                    TextButton(
                        onClick = dismissSheet,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(text = "关闭", style = MaterialTheme.typography.labelLarge)
                    }
                }

                ClassTrackGroupHeader(title = "快捷来源", topPadding = 8.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudioTonalButton(
                        text = "读取剪贴板",
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clipText = clipboard.primaryClip
                                ?.takeIf { it.itemCount > 0 }
                                ?.getItemAt(0)
                                ?.coerceToText(context)
                                ?.toString()
                                ?: ""
                            if (clipText.isNotBlank()) {
                                dismissSheet()
                                onImportRawText(clipText)
                            } else {
                                onShowMessage("剪贴板为空，请先复制课表内容或口令")
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    StudioTonalButton(
                        text = "选择本地文件",
                        onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.weight(1f)
                    )
                }

                ClassTrackGroupHeader(title = "手动粘贴 JSON / CSV / 分享口令", topPadding = 18.dp)

                OutlinedTextField(
                    value = rawTextInput,
                    onValueChange = { rawTextInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    placeholder = {
                        Text(
                            text = "粘贴课表 JSON 备份、分享口令或 CSV 内容",
                            style = ClassTrackTextStyles.bodySecondary,
                            color = visuals.mutedTextColor
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                ClassTrackPrimaryButton(
                    text = "确认导入",
                    onClick = {
                        if (rawTextInput.isBlank()) {
                            onShowMessage("请先粘贴课表内容")
                        } else {
                            val payload = rawTextInput
                            dismissSheet()
                            onImportRawText(payload)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * 将包含用户所填主题灵感的纯文本提示词写入剪贴板，并调起系统分享面板发送给任意 AI 助手
 */
private fun shareThemePromptAsPlainText(
    context: Context,
    promptText: String,
    onShowMessage: (String) -> Unit
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("ClassTrackThemePrompt", promptText))

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, promptText)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    runCatching {
        val chooser = Intent.createChooser(
            sendIntent,
            "选择 AI 助手发送提示词（已同步复制到剪贴板）"
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        onShowMessage("已复制提示词，请选择 AI 助手发送")
    }.onFailure {
        onShowMessage("已复制提示词，请打开任意 AI 助手粘贴发送")
    }
}

private val VinylDiscBaseColors = listOf(
    Color(0xFF232733),
    Color(0xFF0E1017),
    Color(0xFF191D28)
)
private val VinylGrooveRatios = floatArrayOf(0.86f, 0.74f, 0.62f, 0.50f)
private val VinylWhiteGrooveColor = Color.White.copy(alpha = 0.09f)
private val VinylHighlightDotColor = Color.White.copy(alpha = 0.22f)
private val VinylSpindleHoleColor = Color(0xFF0B0D13)

/**
 * 拟物黑胶唱片圆盘绘制组件（支持静态、平滑旋转与惯性减速停转动画）：
 * 包含黑胶外圈、同心声槽纹理、斜向高光折射、主题色中心盘芯与轴孔。
 * 采用 drawWithCache 静态缓存几何、盘体基底与声槽画笔，通过 rememberUpdatedState 延迟读取彩标色，
 * 彻底消除列表唱片冗余动画协程与切主题期每帧画刷/列表分配。
 */
@Composable
fun VinylRecordDisc(
    primaryColor: Color,
    secondaryColor: Color,
    size: Dp = 48.dp,
    spinning: Boolean = false,
    modifier: Modifier = Modifier
) {
    val rotation = remember { Animatable(0f) }
    var wasSpinning by remember { mutableStateOf(false) }

    // 列表唱片颜色静态无需独立动画，Hero 唱片已由 ClassTrackTheme 统一平滑变色；延迟到绘制阶段读取
    val currentPrimaryColorState = rememberUpdatedState(primaryColor)
    val currentSecondaryColorState = rememberUpdatedState(secondaryColor)

    LaunchedEffect(spinning) {
        if (spinning) {
            wasSpinning = true
            while (true) {
                val base = rotation.value % 360f
                rotation.snapTo(base)
                rotation.animateTo(
                    targetValue = base + 360f,
                    animationSpec = tween(durationMillis = 9000, easing = LinearEasing)
                )
            }
        } else if (wasSpinning) {
            wasSpinning = false
            // 停转时带自然物理惯性滑行减速，不瞬间回弹归零
            val currentAngle = rotation.value % 360f
            rotation.snapTo(currentAngle)
            rotation.animateTo(
                targetValue = currentAngle + 28f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
            rotation.snapTo(rotation.value % 360f)
        }
    }

    Spacer(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = rotation.value }
            .drawWithCache {
                val r = this.size.minDimension / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val discBaseBrush = Brush.radialGradient(
                    colors = VinylDiscBaseColors,
                    center = center,
                    radius = r.coerceAtLeast(1f)
                )
                val grooveRadiiPx = FloatArray(VinylGrooveRatios.size) { idx ->
                    r * VinylGrooveRatios[idx]
                }
                val grooveStroke = Stroke(width = (r * 0.025f).coerceAtLeast(1f))
                val highlightRadius = r * 0.07f
                val highlightCenter = Offset(center.x + r * 0.46f, center.y - r * 0.42f)
                val labelRadius = r * 0.35f
                val labelStart = Offset(center.x - labelRadius, center.y - labelRadius)
                val labelEnd = Offset(center.x + labelRadius, center.y + labelRadius)
                val spindleRadius = r * 0.095f

                // 轻量复用中心彩标渐变，颜色未变化时零 Brush/List 分配
                var cachedPrimary = Color.Unspecified
                var cachedSecondary = Color.Unspecified
                var cachedLabelBrush: Brush? = null

                onDrawBehind {
                    val activePrimary = currentPrimaryColorState.value
                    val activeSecondary = currentSecondaryColorState.value

                    // 1. 黑胶盘体基底
                    drawCircle(
                        brush = discBaseBrush,
                        radius = r,
                        center = center
                    )

                    // 2. 同心音轨声槽
                    val accentGrooveColor = activePrimary.copy(alpha = 0.14f)
                    for (idx in grooveRadiiPx.indices) {
                        drawCircle(
                            color = if (idx % 2 == 0) VinylWhiteGrooveColor else accentGrooveColor,
                            radius = grooveRadiiPx[idx],
                            center = center,
                            style = grooveStroke
                        )
                    }

                    // 3. 斜向高光点缀（让旋转肉眼可见）
                    drawCircle(
                        color = VinylHighlightDotColor,
                        radius = highlightRadius,
                        center = highlightCenter
                    )

                    // 4. 专辑中心彩标 (Center Label)
                    val labelBrush = if (
                        cachedLabelBrush != null &&
                        cachedPrimary == activePrimary &&
                        cachedSecondary == activeSecondary
                    ) {
                        cachedLabelBrush!!
                    } else {
                        cachedPrimary = activePrimary
                        cachedSecondary = activeSecondary
                        Brush.linearGradient(
                            colors = listOf(activePrimary, activeSecondary),
                            start = labelStart,
                            end = labelEnd
                        ).also { cachedLabelBrush = it }
                    }
                    drawCircle(
                        brush = labelBrush,
                        radius = labelRadius,
                        center = center
                    )

                    // 5. 中心唱针孔
                    drawCircle(
                        color = VinylSpindleHoleColor,
                        radius = spindleRadius,
                        center = center
                    )
                }
            }
    )
}

/**
 * 极简矢量对勾图标（Canvas 缓存绘制，消除 Unicode 字符基线偏移）
 */
@Composable
private fun ClassTrackCheckmarkIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 15.dp,
    strokeWidth: Dp = 1.8.dp
) {
    val tintState = rememberUpdatedState(tint)
    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val checkPath = Path().apply {
                    moveTo(w * 0.18f, h * 0.52f)
                    lineTo(w * 0.41f, h * 0.74f)
                    lineTo(w * 0.82f, h * 0.28f)
                }
                val stroke = Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                onDrawBehind {
                    drawPath(
                        path = checkPath,
                        color = tintState.value,
                        style = stroke
                    )
                }
            }
    )
}

/**
 * 统一的无硬框填充式输入框配色（未聚焦透明边框 + 柔和微凹底色）
 */
@Composable
private fun studioTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = LocalClassTrackVisuals.current
        .recessedSurfaceColor(MaterialTheme.colorScheme)
        .copy(alpha = if (LocalClassTrackVisuals.current.isGlass) 0.56f else 0.78f),
    unfocusedContainerColor = LocalClassTrackVisuals.current
        .recessedSurfaceColor(MaterialTheme.colorScheme)
        .copy(alpha = if (LocalClassTrackVisuals.current.isGlass) 0.40f else 0.60f),
    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
    unfocusedBorderColor = Color.Transparent,
    errorBorderColor = MaterialTheme.colorScheme.error,
    cursorColor = MaterialTheme.colorScheme.primary
)

/**
 * 与 ClassTrackPrimaryButton 等高对齐的克制次级填充按钮
 */
@Composable
private fun StudioTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val shape = remember { RoundedCornerShape(12.dp) }
    val bg = visuals.recessedSurfaceColor(colorScheme)

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(bg)
            .pressScaleClickable(
                pressedScale = 0.97f,
                clipShape = shape,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun customThemeSubtitle(item: CustomThemeConfig): String {
    val artist = item.artistName.trim()
    val sub = item.subtitle.trim()
    return when {
        artist.isNotBlank() && sub.isNotBlank() && !sub.startsWith(artist) -> "$artist · $sub"
        sub.isNotBlank() -> sub
        artist.isNotBlank() -> artist
        else -> if (item.isDark) "深色自定义主题" else "浅色自定义主题"
    }
}

/**
 * 紧凑流派筛选条（全部 / 华语 / 欧美 / K-Pop / 日音 / 自定义）：
 * 去除冗余数字与重胶囊，6 项在 360dp 屏幕单行完整排布不截断「自定义」
 */
@Composable
private fun GenreFilterBar(
    selectedGenre: MusicGenre,
    onSelectGenre: (MusicGenre) -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val horizontalState = rememberScrollState()
    val tabShape = RoundedCornerShape(10.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(horizontalState),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MusicGenre.entries.forEach { genre ->
            val isSelected = selectedGenre == genre
            val selectedBg = colorScheme.primary.copy(alpha = if (visuals.isDark) 0.18f else 0.12f)
            val bg by animateColorAsState(
                targetValue = if (isSelected) selectedBg else Color.Transparent,
                animationSpec = tween(180),
                label = "GenreTabBg"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) colorScheme.primary else visuals.mutedTextColor,
                animationSpec = tween(180),
                label = "GenreTabText"
            )

            Box(
                modifier = Modifier
                    .pressScaleClickable(
                        pressedScale = 0.95f,
                        clipShape = tabShape,
                        onClick = { onSelectGenre(genre) }
                    )
                    .background(bg)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = genre.displayName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * 内置唱片主题平铺列表行（无独立边框卡、无重复流派彩标，仅微底色与微勾表达选中态）
 */
@Composable
private fun BuiltInAlbumThemeRow(
    theme: ArtistTheme,
    isSelected: Boolean,
    allowSpin: Boolean,
    onSelect: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val swatches = remember(theme) { themePreviewSwatches(theme) }
    val previewDots = remember(swatches) { swatches.drop(1) }
    val primarySwatch = swatches.getOrElse(1) { colorScheme.primary }
    val secondarySwatch = swatches.getOrElse(2) { colorScheme.secondary }

    val rowBg by animateColorAsState(
        targetValue = if (isSelected) {
            colorScheme.primary.copy(alpha = if (visuals.isDark) 0.10f else 0.06f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(180),
        label = "BuiltInThemeRowBg"
    )
    val dotRingColor = colorScheme.onSurface.copy(alpha = if (visuals.isDark) 0.22f else 0.12f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VinylRecordDisc(
            primaryColor = primarySwatch,
            secondaryColor = secondarySwatch,
            size = 38.dp,
            spinning = isSelected && allowSpin
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = theme.displayName,
                style = ClassTrackTextStyles.rowTitle.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = theme.subtitle,
                style = ClassTrackTextStyles.caption,
                color = visuals.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            previewDots.forEach { dotColor ->
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .border(0.5.dp, dotRingColor, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier.size(16.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = isSelected,
                enter = scaleIn(spring(dampingRatio = 0.7f, stiffness = 560f)) + fadeIn(tween(140)),
                exit = scaleOut(tween(100)) + fadeOut(tween(100))
            ) {
                ClassTrackCheckmarkIcon(
                    tint = colorScheme.primary,
                    size = 15.dp
                )
            }
        }
    }
}

/**
 * 自定义唱片主题平铺列表行（与内置行共享对齐基线与 3 色点列，操作链接轻量化呈现）
 */
@Composable
private fun CustomAlbumThemeRow(
    item: CustomThemeConfig,
    isSelected: Boolean,
    allowSpin: Boolean,
    canDelete: Boolean,
    showManageActions: Boolean = true,
    onSelect: () -> Unit,
    onEdit: () -> Unit = {},
    onShare: () -> Unit = {},
    onDelete: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val primaryColor = remember(item.primaryHex) { parseHexColor(item.primaryHex, ZtmyPrimary) }
    val secondaryColor = remember(item.secondaryHex) { parseHexColor(item.secondaryHex, ZtmySecondary) }
    val tertiaryColor = remember(item.tertiaryHex) { parseHexColor(item.tertiaryHex, ZtmyTertiary) }
    val swatches = remember(primaryColor, secondaryColor, tertiaryColor) {
        listOf(primaryColor, secondaryColor, tertiaryColor)
    }

    val rowBg by animateColorAsState(
        targetValue = if (isSelected) {
            colorScheme.primary.copy(alpha = if (visuals.isDark) 0.10f else 0.06f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(180),
        label = "CustomThemeRowBg"
    )
    val dotRingColor = colorScheme.onSurface.copy(alpha = if (visuals.isDark) 0.22f else 0.12f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onSelect)
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VinylRecordDisc(
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                size = 38.dp,
                spinning = isSelected && allowSpin
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.themeName,
                    style = ClassTrackTextStyles.rowTitle.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = customThemeSubtitle(item),
                    style = ClassTrackTextStyles.caption,
                    color = visuals.mutedTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                swatches.forEach { dotColor ->
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .border(0.5.dp, dotRingColor, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier.size(16.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = isSelected,
                    enter = scaleIn(spring(dampingRatio = 0.7f, stiffness = 560f)) + fadeIn(tween(140)),
                    exit = scaleOut(tween(100)) + fadeOut(tween(100))
                ) {
                    ClassTrackCheckmarkIcon(
                        tint = colorScheme.primary,
                        size = 15.dp
                    )
                }
            }
        }

        if (showManageActions || canDelete) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 66.dp, end = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showManageActions) {
                    Text(
                        text = "微调",
                        style = MaterialTheme.typography.labelMedium,
                        color = visuals.mutedTextColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onEdit)
                            .padding(vertical = 2.dp)
                    )
                    Text(
                        text = "分享口令",
                        style = MaterialTheme.typography.labelMedium,
                        color = visuals.mutedTextColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onShare)
                            .padding(vertical = 2.dp)
                    )
                }
                if (canDelete) {
                    Text(
                        text = "删除",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.error.copy(alpha = 0.85f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onDelete)
                            .padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * 全局交互式「黑胶唱片柜」主题选择抽屉组件（ModalBottomSheet）：
 * 可从顶栏黑胶钮、课表歌词条或主题工作室随时呼出，
 * 固定列表视口高度（切流派 0px 跳变）+ 无缝 L4 玻璃收边。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VinylThemeCabinetBottomSheet(
    currentTheme: ArtistTheme,
    customThemeConfig: CustomThemeConfig,
    customThemes: List<CustomThemeConfig>,
    onSelectTheme: (ArtistTheme) -> Unit,
    onSelectCustomTheme: (String) -> Unit,
    onDeleteCustomTheme: (String) -> Unit,
    onNavigateToThemeStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    var selectedGenre by remember { mutableStateOf(MusicGenre.ALL) }
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    // 固定抽屉列表视口高度，切换流派时抽屉总高保持恒定，杜绝底部悬空缝隙与流派栏跳动
    val listViewportHeight = (screenHeightDp * 0.42f).dp.coerceIn(270.dp, 370.dp)

    val dismissWithAnimation: (() -> Unit) -> Unit = { afterDismiss ->
        coroutineScope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
            afterDismiss()
        }
    }

    val activeTitle = if (currentTheme == ArtistTheme.CUSTOM_JSON) {
        customThemeConfig.themeName
    } else {
        currentTheme.displayName
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color.Transparent,
        contentColor = colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = visuals.scrimColor,
        contentWindowInsets = { WindowInsets(0) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        // 统一 L4 厚玻璃无缝底抽壳体：(28.dp, 28.dp, 0.dp, 0.dp) 非对称圆角 + 内置拖动手柄与导航栏安全区
        ClassTrackModalSheetSurface(showDragHandle = true) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // 1. 极简顶栏标题 + 当前激活主题静默副标
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "黑胶唱片柜",
                        style = ClassTrackTextStyles.sectionTitle,
                        color = colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = activeTitle,
                        style = ClassTrackTextStyles.bodySecondary,
                        color = visuals.mutedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 2. 流派筛选条（6 项单行完整排布，不截断「自定义」）
                GenreFilterBar(
                    selectedGenre = selectedGenre,
                    onSelectGenre = { selectedGenre = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                ClassTrackGroupedDivider(startIndent = 0.dp)

                // 3. 唱片平铺列表区（严守固定 listViewportHeight，切流派 0px 高度跳变）
                AnimatedContent(
                    targetState = selectedGenre,
                    transitionSpec = {
                        val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                        (fadeIn(tween(180)) + slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { dir * it / 8 })
                            .togetherWith(
                                fadeOut(tween(110)) + slideOutHorizontally(tween(160)) { -dir * it / 8 }
                            )
                            .using(SizeTransform(clip = true))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(listViewportHeight),
                    label = "CabinetGenreList"
                ) { genre ->
                    val genreScrollState = rememberScrollState()
                    val genreBuiltIn = remember(genre) {
                        when (genre) {
                            MusicGenre.ALL -> ArtistTheme.builtInThemes
                            MusicGenre.CUSTOM -> emptyList()
                            else -> ArtistTheme.builtInThemes.filter { it.genre == genre }
                        }
                    }
                    val showCustom = genre == MusicGenre.ALL || genre == MusicGenre.CUSTOM
                    val visibleCustom = if (showCustom) customThemes else emptyList()
                    val isEmptyList = genreBuiltIn.isEmpty() && visibleCustom.isEmpty()

                    if (isEmptyList) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "暂无自定义主题",
                                style = ClassTrackTextStyles.bodySecondary,
                                color = visuals.mutedTextColor
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(genreScrollState)
                                .padding(vertical = 4.dp)
                        ) {
                            genreBuiltIn.forEachIndexed { idx, theme ->
                                BuiltInAlbumThemeRow(
                                    theme = theme,
                                    isSelected = currentTheme == theme,
                                    allowSpin = true,
                                    onSelect = { onSelectTheme(theme) }
                                )
                                if (idx < genreBuiltIn.lastIndex || visibleCustom.isNotEmpty()) {
                                    ClassTrackGroupedDivider(startIndent = 66.dp)
                                }
                            }

                            visibleCustom.forEachIndexed { idx, item ->
                                val isSelected = currentTheme == ArtistTheme.CUSTOM_JSON && customThemeConfig.id == item.id
                                val canDelete = customThemes.size > 1 || item.id != DataRepository.SAMPLE_CUSTOM_THEME_ID
                                CustomAlbumThemeRow(
                                    item = item,
                                    isSelected = isSelected,
                                    allowSpin = true,
                                    canDelete = canDelete,
                                    showManageActions = false,
                                    onSelect = { onSelectCustomTheme(item.id) },
                                    onDelete = { onDeleteCustomTheme(item.id) }
                                )
                                if (idx < visibleCustom.lastIndex) {
                                    ClassTrackGroupedDivider(startIndent = 66.dp)
                                }
                            }
                        }
                    }
                }

                ClassTrackGroupedDivider(startIndent = 0.dp)

                // 4. 底部操作栏：次级定制入口 + 主操作完成
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudioTonalButton(
                        text = "AI 定制 / 导入",
                        onClick = { dismissWithAnimation(onNavigateToThemeStudio) },
                        modifier = Modifier.weight(1.25f)
                    )
                    ClassTrackPrimaryButton(
                        text = "完成",
                        onClick = { dismissWithAnimation {} },
                        modifier = Modifier.weight(0.9f)
                    )
                }
            }
        }
    }
}

private val QuickStyleSuggestions = listOf(
    "坂本龙一 · 极简黑白",
    "夏日海盐 · 清爽浅蓝",
    "抹茶奶油 · 护眼浅绿",
    "王家卫 · 复古霓虹",
    "落日胶片 · 温暖赤陶",
    "星夜薰衣草 · 柔和深紫"
)

/**
 * 主题工作室主页面：
 * 区块 1 当前唱片陈列卡 · 区块 2 外观材质 · 区块 3 唱片主题画廊 · 区块 4 定制主题入口
 */
@Composable
fun ThemeStudioSection(
    currentTheme: ArtistTheme,
    uiStyle: UiStyle = UiStyle.CLASSIC,
    customThemeConfig: CustomThemeConfig,
    customThemes: List<CustomThemeConfig>,
    styleOverride: ThemeStyleOverride = ThemeStyleOverride(),
    onSelectTheme: (ArtistTheme) -> Unit,
    onSelectUiStyle: (UiStyle) -> Unit = {},
    onSelectCustomTheme: (String) -> Unit,
    onDeleteCustomTheme: (String) -> Unit,
    onUpdateCustomTheme: (CustomThemeConfig) -> Unit = {},
    onExportCustomThemeToken: (CustomThemeConfig) -> String = { CourseImporter.exportThemeShareToken(it) },
    onImportThemeJson: (String) -> Boolean,
    onBuildDeepSeekThemePrompt: (String) -> String,
    onOpenThemeCabinet: () -> Unit = {},
    onSetFontOverride: (ThemeFontPreset?) -> Unit = {},
    onSetCourseCardStyleOverride: (CourseCardStyle?) -> Unit = {},
    onSetGridStyleOverride: (GridStyle?) -> Unit = {},
    onSetCornerStyleOverride: (CornerStyle?) -> Unit = {},
    onResetStyleOverrides: () -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val isTabActive = LocalIsTabActive.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var selectedGenre by remember { mutableStateOf(MusicGenre.ALL) }
    var editingCustomTheme by remember { mutableStateOf<CustomThemeConfig?>(null) }
    var showAiCustomSheet by remember { mutableStateOf(false) }
    var showThemeTokenSheet by remember { mutableStateOf(false) }
    var showStyleLibrarySheet by remember { mutableStateOf(false) }

    val themeDefaultSpec = remember(currentTheme, customThemeConfig) {
        if (currentTheme == ArtistTheme.CUSTOM_JSON) {
            ThemeStyleSpec(
                fontPreset = ThemeFontPreset.fromCode(customThemeConfig.fontStyle),
                courseCardStyle = CourseCardStyle.fromCode(customThemeConfig.courseCardStyle),
                gridStyle = GridStyle.fromCode(customThemeConfig.gridStyle),
                cornerStyle = CornerStyle.fromDp(customThemeConfig.cardCornerDp)
            )
        } else {
            currentTheme.defaultStyleSpec
        }
    }

    val studioThemeKey = if (currentTheme == ArtistTheme.CUSTOM_JSON) {
        "custom_${customThemeConfig.id}"
    } else {
        currentTheme.name
    }
    val studioDiscPulse = remember { Animatable(1f) }
    var lastStudioThemeKey by remember { mutableStateOf(studioThemeKey) }
    LaunchedEffect(studioThemeKey) {
        if (lastStudioThemeKey != studioThemeKey) {
            lastStudioThemeKey = studioThemeKey
            studioDiscPulse.snapTo(0.92f)
            studioDiscPulse.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = 460f)
            )
        }
    }

    val activeTitle = if (currentTheme == ArtistTheme.CUSTOM_JSON) {
        customThemeConfig.themeName.ifBlank { "自定义主题" }
    } else {
        currentTheme.displayName
    }
    val activeSubtitle = if (currentTheme == ArtistTheme.CUSTOM_JSON) {
        customThemeSubtitle(customThemeConfig)
    } else {
        currentTheme.subtitle
    }

    val currentEditing = editingCustomTheme
    if (currentEditing != null) {
        CustomThemeEditDialog(
            initialConfig = currentEditing,
            onDismiss = { editingCustomTheme = null },
            onSave = { updated ->
                onUpdateCustomTheme(updated)
                editingCustomTheme = null
            }
        )
    }

    if (showAiCustomSheet) {
        AiCustomThemeBottomSheet(
            onImportThemeJson = onImportThemeJson,
            onBuildDeepSeekThemePrompt = onBuildDeepSeekThemePrompt,
            onShowMessage = onShowMessage,
            onDismiss = { showAiCustomSheet = false }
        )
    }

    if (showThemeTokenSheet) {
        ThemeTokenTransferBottomSheet(
            customThemes = customThemes,
            onExportCustomThemeToken = onExportCustomThemeToken,
            onImportThemeJson = onImportThemeJson,
            onShowMessage = onShowMessage,
            onDismiss = { showThemeTokenSheet = false }
        )
    }

    if (showStyleLibrarySheet) {
        ThemeStyleLibraryBottomSheet(
            themeTitle = activeTitle,
            themeDefaultSpec = themeDefaultSpec,
            styleOverride = styleOverride,
            onSetFontOverride = onSetFontOverride,
            onSetCourseCardStyleOverride = onSetCourseCardStyleOverride,
            onSetGridStyleOverride = onSetGridStyleOverride,
            onSetCornerStyleOverride = onSetCornerStyleOverride,
            onResetStyleOverrides = onResetStyleOverrides,
            onDismiss = { showStyleLibrarySheet = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // ====================================================================
        // 区块 1 · 当前唱片陈列卡（单层干净表面，无霓虹框、无满宽荧光按钮）
        // ====================================================================
        ClassTrackGroupedContainer(cornerRadius = 18.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VinylRecordDisc(
                    primaryColor = colorScheme.primary,
                    secondaryColor = colorScheme.secondary,
                    size = 56.dp,
                    spinning = isTabActive,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = studioDiscPulse.value
                            scaleY = studioDiscPulse.value
                        }
                        .pressScaleClickable(
                            pressedScale = 0.93f,
                            clipShape = CircleShape,
                            onClick = onOpenThemeCabinet
                        )
                )

                AnimatedContent(
                    targetState = activeTitle to activeSubtitle,
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 4 }) togetherWith
                            (fadeOut(tween(110)) + slideOutVertically(tween(140)) { -it / 4 })
                    },
                    modifier = Modifier.weight(1f),
                    label = "StudioHeroMeta"
                ) { (titleLine, subtitleLine) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = titleLine,
                            style = ClassTrackTextStyles.sectionTitle,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitleLine,
                            style = ClassTrackTextStyles.bodySecondary,
                            color = visuals.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 右侧克制轻入口：随时呼出黑胶唱片柜底抽
                val cabinetLinkShape = RoundedCornerShape(10.dp)
                Row(
                    modifier = Modifier
                        .pressScaleClickable(
                            pressedScale = 0.94f,
                            clipShape = cabinetLinkShape,
                            onClick = onOpenThemeCabinet
                        )
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "唱片柜",
                        style = ClassTrackTextStyles.bodySecondary.copy(fontWeight = FontWeight.Medium),
                        color = colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                    ClassTrackChevronIcon(
                        tint = colorScheme.primary.copy(alpha = 0.80f),
                        size = 13.dp
                    )
                }
            }
        }

        // ====================================================================
        // 区块 2 · 外观材质（单层二选一对比卡，无外框套娃、无冗余角标）
        // ====================================================================
        ClassTrackGroupHeader(title = "外观材质", topPadding = 22.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppearanceMaterialTile(
                style = UiStyle.CLASSIC,
                isSelected = uiStyle == UiStyle.CLASSIC,
                title = "经典纯净",
                descriptor = "实色清晰",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = { onSelectUiStyle(UiStyle.CLASSIC) }
            )

            AppearanceMaterialTile(
                style = UiStyle.GLASS,
                isSelected = uiStyle == UiStyle.GLASS,
                title = "液态玻璃",
                descriptor = "通透磨砂",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = { onSelectUiStyle(UiStyle.GLASS) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        ClassTrackGroupedContainer {
            ClassTrackGroupedRow(
                title = "字体与样式库",
                subtitle = "${visuals.fontPreset.displayName} · ${visuals.courseCardStyle.displayName} · ${visuals.gridStyle.displayName}",
                value = if (styleOverride.isAuto) "随主题自动" else "已自定义",
                valueColor = if (styleOverride.isAuto) Color.Unspecified else colorScheme.primary,
                leadingContent = {
                    StudioStyleLibraryBadge(fontPreset = visuals.fontPreset)
                },
                onClick = { showStyleLibrarySheet = true }
            )
        }

        // ====================================================================
        // 区块 3 · 唱片主题画廊（单层 Grouped Container + 发丝分割线）
        // ====================================================================
        ClassTrackGroupHeader(title = "唱片主题", topPadding = 22.dp)

        GenreFilterBar(
            selectedGenre = selectedGenre,
            onSelectGenre = { selectedGenre = it }
        )

        Spacer(modifier = Modifier.height(10.dp))

        ClassTrackGroupedContainer {
            AnimatedContent(
                targetState = selectedGenre,
                transitionSpec = {
                    val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                    (fadeIn(tween(180)) + slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { dir * it / 10 })
                        .togetherWith(
                            fadeOut(tween(110)) + slideOutHorizontally(tween(150)) { -dir * it / 10 }
                        )
                        .using(
                            SizeTransform(
                                clip = true,
                                sizeAnimationSpec = { _, _ -> spring(dampingRatio = 0.88f, stiffness = 460f) }
                            )
                        )
                },
                modifier = Modifier.fillMaxWidth(),
                label = "StudioGenreThemeList"
            ) { genre ->
                val genreBuiltIn = remember(genre) {
                    when (genre) {
                        MusicGenre.ALL -> ArtistTheme.builtInThemes
                        MusicGenre.CUSTOM -> emptyList()
                        else -> ArtistTheme.builtInThemes.filter { it.genre == genre }
                    }
                }
                val showCustom = genre == MusicGenre.ALL || genre == MusicGenre.CUSTOM
                val visibleCustom = if (showCustom) customThemes else emptyList()

                if (genreBuiltIn.isEmpty() && visibleCustom.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "暂无自定义主题",
                            style = ClassTrackTextStyles.bodySecondary,
                            color = visuals.mutedTextColor
                        )
                        Text(
                            text = "AI 定制 ›",
                            style = ClassTrackTextStyles.bodySecondary.copy(fontWeight = FontWeight.Medium),
                            color = colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showAiCustomSheet = true }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        genreBuiltIn.forEachIndexed { idx, theme ->
                            BuiltInAlbumThemeRow(
                                theme = theme,
                                isSelected = currentTheme == theme,
                                allowSpin = isTabActive,
                                onSelect = { onSelectTheme(theme) }
                            )
                            if (idx < genreBuiltIn.lastIndex || visibleCustom.isNotEmpty()) {
                                ClassTrackGroupedDivider(startIndent = 66.dp)
                            }
                        }

                        visibleCustom.forEachIndexed { idx, item ->
                            val isSelected = currentTheme == ArtistTheme.CUSTOM_JSON && customThemeConfig.id == item.id
                            val canDelete = customThemes.size > 1 || item.id != DataRepository.SAMPLE_CUSTOM_THEME_ID
                            CustomAlbumThemeRow(
                                item = item,
                                isSelected = isSelected,
                                allowSpin = isTabActive,
                                canDelete = canDelete,
                                showManageActions = true,
                                onSelect = { onSelectCustomTheme(item.id) },
                                onEdit = { editingCustomTheme = item },
                                onShare = {
                                    val token = onExportCustomThemeToken(item)
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("ClassTrackThemeToken", token))
                                    onShowMessage("已复制「${item.themeName}」主题口令，发给好友即可导入")
                                },
                                onDelete = { onDeleteCustomTheme(item.id) }
                            )
                            if (idx < visibleCustom.lastIndex) {
                                ClassTrackGroupedDivider(startIndent = 66.dp)
                            }
                        }
                    }
                }
            }
        }

        // ====================================================================
        // 区块 4 · 定制主题（收拢 AI 定制、口令导入/分享与微调入口）
        // ====================================================================
        ClassTrackGroupHeader(title = "定制主题", topPadding = 22.dp)

        ClassTrackGroupedContainer {
            ClassTrackGroupedRow(
                title = "AI 定制专属主题",
                value = "提示词 / 导入",
                onClick = { showAiCustomSheet = true }
            )

            ClassTrackGroupedDivider()

            ClassTrackGroupedRow(
                title = "导入或分享主题口令",
                value = "口令 / 文件",
                onClick = { showThemeTokenSheet = true }
            )

            if (customThemes.isNotEmpty()) {
                val editableTarget = if (currentTheme == ArtistTheme.CUSTOM_JSON) {
                    customThemeConfig
                } else {
                    customThemes.first()
                }
                ClassTrackGroupedDivider()
                ClassTrackGroupedRow(
                    title = "微调自定义主题",
                    value = editableTarget.themeName,
                    onClick = { editingCustomTheme = editableTarget }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

/**
 * AI 定制专属主题底部抽屉：
 * 保留全部灵感提示词生成、系统分享给 AI、一键剪贴板导入、JSON 文件与手动粘贴能力，
 * 彻底移除套娃框、教程绿牌与冗长说明文案。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiCustomThemeBottomSheet(
    onImportThemeJson: (String) -> Boolean,
    onBuildDeepSeekThemePrompt: (String) -> String,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val fieldColors = studioTextFieldColors()

    var aiStyleInput by remember { mutableStateOf("") }
    var showStyleRequiredHint by remember { mutableStateOf(false) }
    var hasCopiedPrompt by remember { mutableStateOf(false) }
    var themeJsonInput by remember { mutableStateOf("") }
    var showManualJson by remember { mutableStateOf(false) }
    val styleShakeX = remember { Animatable(0f) }

    val dismissSheet: () -> Unit = {
        coroutineScope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
        }
    }

    val themeFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val content = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    ?: ""
                if (content.isNotBlank()) {
                    themeJsonInput = content
                    if (onImportThemeJson(content)) {
                        dismissSheet()
                    }
                } else {
                    onShowMessage("所选文件为空")
                }
            }.onFailure {
                onShowMessage("读取文件失败")
            }
        }
    }

    val generatePromptOrWarn: () -> String? = {
        val style = aiStyleInput.trim()
        if (style.isBlank()) {
            showStyleRequiredHint = true
            coroutineScope.launch {
                val offsets = listOf(-12f, 12f, -8f, 8f, -4f, 0f)
                offsets.forEach { target ->
                    styleShakeX.animateTo(target, tween(40))
                }
            }
            onShowMessage("请先输入主题灵感，或点选预设风格")
            null
        } else {
            onBuildDeepSeekThemePrompt(style)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color.Transparent,
        contentColor = colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = visuals.scrimColor,
        contentWindowInsets = { WindowInsets(0) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        ClassTrackModalSheetSurface(showDragHandle = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
            ) {
                // 顶栏
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI 定制专属主题",
                        style = ClassTrackTextStyles.sectionTitle,
                        color = colorScheme.onSurface
                    )
                    TextButton(
                        onClick = dismissSheet,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(text = "关闭", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // 步骤 1：生成提示词
                ClassTrackGroupHeader(title = "1 · 描述风格灵感", topPadding = 10.dp)

                val styleErrorActive = showStyleRequiredHint && aiStyleInput.isBlank()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationX = styleShakeX.value },
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = aiStyleInput,
                        onValueChange = {
                            aiStyleInput = it
                            if (it.isNotBlank()) showStyleRequiredHint = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        isError = styleErrorActive,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        placeholder = {
                            Text(
                                text = "歌手、专辑或氛围（如：坂本龙一极简黑白）",
                                style = ClassTrackTextStyles.bodySecondary,
                                color = visuals.mutedTextColor
                            )
                        }
                    )

                    val suggestionShape = RoundedCornerShape(10.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickStyleSuggestions.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { preset ->
                                    val isPicked = aiStyleInput.trim() == preset
                                    val chipBg by animateColorAsState(
                                        targetValue = if (isPicked) {
                                            colorScheme.primary.copy(alpha = if (visuals.isDark) 0.18f else 0.12f)
                                        } else {
                                            visuals.recessedSurfaceColor(colorScheme)
                                        },
                                        animationSpec = tween(180),
                                        label = "AiSheetStyleChipBg"
                                    )
                                    val chipTextColor by animateColorAsState(
                                        targetValue = if (isPicked) colorScheme.primary else colorScheme.onSurface,
                                        animationSpec = tween(180),
                                        label = "AiSheetStyleChipText"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .pressScaleClickable(
                                                pressedScale = 0.95f,
                                                clipShape = suggestionShape,
                                                onClick = {
                                                    aiStyleInput = preset
                                                    showStyleRequiredHint = false
                                                }
                                            )
                                            .background(chipBg)
                                            .then(
                                                if (isPicked) {
                                                    Modifier.border(
                                                        width = 1.dp,
                                                        color = colorScheme.primary.copy(alpha = 0.60f),
                                                        shape = suggestionShape
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = preset.substringBefore(" · "),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isPicked) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            color = chipTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClassTrackPrimaryButton(
                            text = if (hasCopiedPrompt) "已复制提示词" else "复制提示词",
                            onClick = {
                                val promptText = generatePromptOrWarn() ?: return@ClassTrackPrimaryButton
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("ClassTrackThemePrompt", promptText))
                                hasCopiedPrompt = true
                                onShowMessage("已复制提示词，请发给任意 AI 助手生成配色")
                            },
                            modifier = Modifier.weight(1.1f)
                        )

                        StudioTonalButton(
                            text = "发送给 AI",
                            onClick = {
                                val promptText = generatePromptOrWarn() ?: return@StudioTonalButton
                                hasCopiedPrompt = true
                                shareThemePromptAsPlainText(
                                    context = context,
                                    promptText = promptText,
                                    onShowMessage = onShowMessage
                                )
                            },
                            modifier = Modifier.weight(0.95f)
                        )
                    }
                }

                // 步骤 2：导入 AI 回复
                ClassTrackGroupHeader(title = "2 · 导入 AI 回复", topPadding = 22.dp)

                ClassTrackGroupedContainer {
                    ClassTrackGroupedRow(
                        title = "从剪贴板一键导入",
                        value = if (hasCopiedPrompt) "已就绪" else null,
                        valueColor = colorScheme.primary,
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clipText = clipboard.primaryClip
                                ?.takeIf { it.itemCount > 0 }
                                ?.getItemAt(0)
                                ?.coerceToText(context)
                                ?.toString()
                                ?: ""
                            if (clipText.isNotBlank()) {
                                themeJsonInput = clipText
                                if (onImportThemeJson(clipText)) {
                                    hasCopiedPrompt = false
                                    dismissSheet()
                                }
                            } else {
                                onShowMessage("剪贴板为空，请先复制 AI 回复或主题口令")
                            }
                        }
                    )

                    ClassTrackGroupedDivider()

                    ClassTrackGroupedRow(
                        title = "从 JSON 文件导入",
                        onClick = { themeFilePickerLauncher.launch(arrayOf("*/*")) }
                    )

                    ClassTrackGroupedDivider()

                    ClassTrackGroupedRow(
                        title = "手动粘贴 JSON 或口令",
                        onClick = {
                            if (!showManualJson && themeJsonInput.isBlank()) {
                                themeJsonInput = CourseImporter.buildEmptyThemeTemplateJson()
                            }
                            showManualJson = !showManualJson
                        },
                        trailingContent = {
                            AnimatedChevronIcon(
                                expanded = showManualJson,
                                tint = visuals.mutedTextColor.copy(alpha = 0.60f),
                                size = 14.dp,
                                strokeWidth = 1.5.dp
                            )
                        },
                        showChevron = false
                    )

                    AnimatedVisibility(
                        visible = showManualJson,
                        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = themeJsonInput,
                                onValueChange = { themeJsonInput = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(132.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                placeholder = {
                                    Text(
                                        text = "粘贴主题 JSON 或主题口令",
                                        style = ClassTrackTextStyles.bodySecondary,
                                        color = visuals.mutedTextColor
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                            ClassTrackPrimaryButton(
                                text = "应用主题",
                                onClick = {
                                    if (themeJsonInput.isBlank()) {
                                        onShowMessage("请先输入主题 JSON 或口令")
                                    } else if (onImportThemeJson(themeJsonInput)) {
                                        dismissSheet()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 主题口令导入与分享底部抽屉
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeTokenTransferBottomSheet(
    customThemes: List<CustomThemeConfig>,
    onExportCustomThemeToken: (CustomThemeConfig) -> String,
    onImportThemeJson: (String) -> Boolean,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val fieldColors = studioTextFieldColors()

    var pasteInput by remember { mutableStateOf("") }
    var showManualPaste by remember { mutableStateOf(false) }

    val dismissSheet: () -> Unit = {
        coroutineScope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
        }
    }

    val themeFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val content = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    ?: ""
                if (content.isNotBlank()) {
                    if (onImportThemeJson(content)) {
                        dismissSheet()
                    }
                } else {
                    onShowMessage("所选文件为空")
                }
            }.onFailure {
                onShowMessage("读取文件失败")
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color.Transparent,
        contentColor = colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = visuals.scrimColor,
        contentWindowInsets = { WindowInsets(0) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        ClassTrackModalSheetSurface(showDragHandle = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "导入或分享主题口令",
                        style = ClassTrackTextStyles.sectionTitle,
                        color = colorScheme.onSurface
                    )
                    TextButton(
                        onClick = dismissSheet,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(text = "关闭", style = MaterialTheme.typography.labelLarge)
                    }
                }

                ClassTrackGroupHeader(title = "导入主题", topPadding = 10.dp)

                ClassTrackGroupedContainer {
                    ClassTrackGroupedRow(
                        title = "从剪贴板导入",
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clipText = clipboard.primaryClip
                                ?.takeIf { it.itemCount > 0 }
                                ?.getItemAt(0)
                                ?.coerceToText(context)
                                ?.toString()
                                ?: ""
                            if (clipText.isNotBlank()) {
                                if (onImportThemeJson(clipText)) {
                                    dismissSheet()
                                }
                            } else {
                                onShowMessage("剪贴板为空，请先复制主题口令或 JSON")
                            }
                        }
                    )

                    ClassTrackGroupedDivider()

                    ClassTrackGroupedRow(
                        title = "从文件导入 JSON",
                        onClick = { themeFilePickerLauncher.launch(arrayOf("*/*")) }
                    )

                    ClassTrackGroupedDivider()

                    ClassTrackGroupedRow(
                        title = "手动粘贴口令或 JSON",
                        onClick = { showManualPaste = !showManualPaste },
                        trailingContent = {
                            AnimatedChevronIcon(
                                expanded = showManualPaste,
                                tint = visuals.mutedTextColor.copy(alpha = 0.60f),
                                size = 14.dp,
                                strokeWidth = 1.5.dp
                            )
                        },
                        showChevron = false
                    )

                    AnimatedVisibility(
                        visible = showManualPaste,
                        enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = pasteInput,
                                onValueChange = { pasteInput = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                placeholder = {
                                    Text(
                                        text = "粘贴好友分享的主题口令或 JSON",
                                        style = ClassTrackTextStyles.bodySecondary,
                                        color = visuals.mutedTextColor
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                            ClassTrackPrimaryButton(
                                text = "应用主题",
                                onClick = {
                                    if (pasteInput.isBlank()) {
                                        onShowMessage("请先输入主题口令或 JSON")
                                    } else if (onImportThemeJson(pasteInput)) {
                                        dismissSheet()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (customThemes.isNotEmpty()) {
                    ClassTrackGroupHeader(title = "分享自定义主题", topPadding = 22.dp)

                    ClassTrackGroupedContainer {
                        customThemes.forEachIndexed { idx, item ->
                            ClassTrackGroupedRow(
                                title = item.themeName,
                                subtitle = item.artistName.ifBlank { null },
                                value = "复制口令",
                                onClick = {
                                    val token = onExportCustomThemeToken(item)
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("ClassTrackThemeToken", token))
                                    onShowMessage("已复制「${item.themeName}」主题口令")
                                }
                            )
                            if (idx < customThemes.lastIndex) {
                                ClassTrackGroupedDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}

private val QuickAccentHexPalette = listOf(
    "#38BDF8",
    "#2563EB",
    "#10E898",
    "#F43F5E",
    "#F59E0B",
    "#A855F7",
    "#0D9488",
    "#1F2937"
)

private val QuickSecondaryHexPalette = listOf(
    "#F59E0B",
    "#FB7185",
    "#34D399",
    "#818CF8",
    "#38BDF8",
    "#EC4899",
    "#14B8A6",
    "#94A3B8"
)

/**
 * 字体与样式库标识徽章：实时展示当前所选字体的 "Aa" 字形特征
 */
@Composable
private fun StudioStyleLibraryBadge(fontPreset: ThemeFontPreset) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val tint = colorScheme.primary
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = if (visuals.isDark) 0.16f else 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Aa",
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = displayFontFamilyFor(fontPreset),
                fontWeight = FontWeight.SemiBold
            ),
            color = tint,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * 字体与样式库底部抽屉：
 * 允许在任意内置或自定义唱片主题之上自由混搭 4 套字体、4 种课块造型、3 种网格与 3 档圆角，
 * 并通过顶部实时微缩课表直观预览搭配效果。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeStyleLibraryBottomSheet(
    themeTitle: String,
    themeDefaultSpec: ThemeStyleSpec,
    styleOverride: ThemeStyleOverride,
    onSetFontOverride: (ThemeFontPreset?) -> Unit,
    onSetCourseCardStyleOverride: (CourseCardStyle?) -> Unit,
    onSetGridStyleOverride: (GridStyle?) -> Unit,
    onSetCornerStyleOverride: (CornerStyle?) -> Unit,
    onResetStyleOverrides: () -> Unit,
    onDismiss: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()

    val dismissSheet: () -> Unit = {
        coroutineScope.launch {
            runCatching { sheetState.hide() }
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color.Transparent,
        contentColor = colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = visuals.scrimColor,
        contentWindowInsets = { WindowInsets(0) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        ClassTrackModalSheetSurface(showDragHandle = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "字体与样式库",
                            style = ClassTrackTextStyles.sectionTitle,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = if (styleOverride.isAuto) {
                                "当前「$themeTitle」随唱片风格自动搭配"
                            } else {
                                "已自定义搭配，可随时恢复随主题自动"
                            },
                            style = ClassTrackTextStyles.caption,
                            color = visuals.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (!styleOverride.isAuto) {
                            TextButton(
                                onClick = onResetStyleOverrides,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = "恢复自动",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                        TextButton(
                            onClick = dismissSheet,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(text = "关闭", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                StyleLibraryMiniSchedulePreview(
                    fontPreset = visuals.fontPreset,
                    cardStyle = visuals.courseCardStyle,
                    gridStyle = visuals.gridStyle,
                    cellCornerDp = visuals.cellCornerRadius
                )

                // ============================================================
                // 1. 字体搭配（2x2，各卡片以自身真实字体展示样本）
                // ============================================================
                ClassTrackGroupHeader(title = "字体搭配", topPadding = 18.dp)

                val fontRows = remember { ThemeFontPreset.entries.chunked(2) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    fontRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { preset ->
                                val isActive = visuals.fontPreset == preset
                                val isThemeDefault = themeDefaultSpec.fontPreset == preset
                                FontPresetLibraryCard(
                                    preset = preset,
                                    isSelected = isActive,
                                    isThemeDefault = isThemeDefault,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        val next = when {
                                            styleOverride.fontPreset == preset -> null
                                            isThemeDefault && styleOverride.fontPreset != null -> null
                                            isThemeDefault && styleOverride.fontPreset == null -> null
                                            else -> preset
                                        }
                                        onSetFontOverride(next)
                                    }
                                )
                            }
                        }
                    }
                }

                // ============================================================
                // 2. 课块造型（2x2）
                // ============================================================
                ClassTrackGroupHeader(title = "课块造型", topPadding = 18.dp)

                val cardRows = remember { CourseCardStyle.entries.chunked(2) }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    cardRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { style ->
                                val isActive = visuals.courseCardStyle == style
                                val isThemeDefault = themeDefaultSpec.courseCardStyle == style
                                CourseCardStyleLibraryCard(
                                    style = style,
                                    isSelected = isActive,
                                    isThemeDefault = isThemeDefault,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        val next = when {
                                            styleOverride.courseCardStyle == style -> null
                                            isThemeDefault && styleOverride.courseCardStyle != null -> null
                                            isThemeDefault && styleOverride.courseCardStyle == null -> null
                                            else -> style
                                        }
                                        onSetCourseCardStyleOverride(next)
                                    }
                                )
                            }
                        }
                    }
                }

                // ============================================================
                // 3. 课表网格（3 等宽）
                // ============================================================
                ClassTrackGroupHeader(title = "课表网格", topPadding = 18.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GridStyle.entries.forEach { style ->
                        val isActive = visuals.gridStyle == style
                        val isThemeDefault = themeDefaultSpec.gridStyle == style
                        GridStyleLibraryCard(
                            style = style,
                            isSelected = isActive,
                            isThemeDefault = isThemeDefault,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                val next = when {
                                    styleOverride.gridStyle == style -> null
                                    isThemeDefault && styleOverride.gridStyle != null -> null
                                    isThemeDefault && styleOverride.gridStyle == null -> null
                                    else -> style
                                }
                                onSetGridStyleOverride(next)
                            }
                        )
                    }
                }

                // ============================================================
                // 4. 圆角气质（3 档分段）
                // ============================================================
                ClassTrackGroupHeader(title = "圆角气质", topPadding = 18.dp)

                val activeCorner = styleOverride.cornerStyle ?: themeDefaultSpec.cornerStyle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CornerStyle.entries.forEach { corner ->
                        val isActive = activeCorner == corner
                        val isThemeDefault = themeDefaultSpec.cornerStyle == corner
                        StudioDialogSegmentOption(
                            label = if (isThemeDefault) "${corner.displayName} ${corner.cellDp}dp·默认" else "${corner.displayName} ${corner.cellDp}dp",
                            selected = isActive,
                            onClick = {
                                val next = when {
                                    styleOverride.cornerStyle == corner -> null
                                    isThemeDefault && styleOverride.cornerStyle != null -> null
                                    isThemeDefault && styleOverride.cornerStyle == null -> null
                                    else -> corner
                                }
                                onSetCornerStyleOverride(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 字体与样式库顶部实时微缩课表画布：
 * 联动展示当前字体、课块造型、网格纹路与圆角档位，零逐帧分配。
 */
@Composable
private fun StyleLibraryMiniSchedulePreview(
    fontPreset: ThemeFontPreset,
    cardStyle: CourseCardStyle,
    gridStyle: GridStyle,
    cellCornerDp: Dp
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val animatedCorner by animateDpAsState(
        targetValue = cellCornerDp,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 520f),
        label = "MiniPreviewCellCorner"
    )
    val canvasBg = lerp(
        colorScheme.background,
        colorScheme.surfaceVariant,
        if (visuals.isDark) 0.42f else 0.34f
    )
    val gridColor = visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.45f else 0.52f)
    val pair0 = visuals.trackBackground(0) to visuals.trackAccent(0)
    val pair1 = visuals.trackBackground(1) to visuals.trackAccent(1)
    val pair2 = visuals.trackBackground(2) to visuals.trackAccent(2)

    val previewShape = RoundedCornerShape(16.dp)
    val previewBorder = visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.35f else 0.42f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(previewShape)
            .border(0.75.dp, previewBorder, previewShape)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val axisW = 42.dp.toPx()
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)
                val dotR = 1.1.dp.toPx()
                val strokeW = 0.75.dp.toPx()
                val aurora = if (visuals.isGlass) {
                    Brush.radialGradient(
                        colors = listOf(
                            colorScheme.primary.copy(alpha = if (visuals.isDark) 0.30f else 0.22f),
                            colorScheme.secondary.copy(alpha = if (visuals.isDark) 0.16f else 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.78f, h * 0.32f),
                        radius = w * 0.72f
                    )
                } else {
                    null
                }
                val cols = 3
                val rows = 3
                val colW = (w - axisW) / cols
                val rowH = h / rows

                onDrawBehind {
                    drawRect(color = canvasBg)
                    if (aurora != null) {
                        drawRect(brush = aurora)
                    }
                    when (gridStyle) {
                        GridStyle.HAIRLINE -> {
                            for (r in 1 until rows) {
                                val y = rowH * r
                                drawLine(gridColor, Offset(axisW, y), Offset(w, y), strokeW)
                            }
                            for (c in 0 until cols) {
                                val x = axisW + colW * c
                                drawLine(gridColor.copy(alpha = gridColor.alpha * 0.55f), Offset(x, 0f), Offset(x, h), strokeW)
                            }
                        }

                        GridStyle.DOT_MATRIX -> {
                            val dotColor = gridColor.copy(alpha = (gridColor.alpha * 1.35f).coerceAtMost(0.9f))
                            for (r in 0..rows) {
                                val y = rowH * r
                                for (c in 0..cols) {
                                    val x = axisW + colW * c
                                    drawCircle(color = dotColor, radius = dotR, center = Offset(x, y))
                                    if (c < cols) {
                                        drawCircle(color = dotColor.copy(alpha = dotColor.alpha * 0.55f), radius = dotR * 0.8f, center = Offset(x + colW * 0.5f, y))
                                    }
                                }
                            }
                        }

                        GridStyle.DASHED_TRACK -> {
                            for (r in 1 until rows) {
                                val y = rowH * r
                                drawLine(gridColor, Offset(axisW, y), Offset(w, y), strokeW, pathEffect = dashEffect)
                            }
                            for (c in 0 until cols) {
                                val x = axisW + colW * c
                                drawLine(gridColor.copy(alpha = gridColor.alpha * 0.55f), Offset(x, 0f), Offset(x, h), strokeW, pathEffect = dashEffect)
                            }
                        }
                    }
                }
            }
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(34.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "08:00",
                    style = ClassTrackTextStyles.axisTime.withNumericFont(fontPreset),
                    color = visuals.mutedTextColor,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "10:00",
                    style = ClassTrackTextStyles.axisTime.withNumericFont(fontPreset),
                    color = visuals.mutedTextColor,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "14:00",
                    style = ClassTrackTextStyles.axisTime.withNumericFont(fontPreset),
                    color = visuals.mutedTextColor,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniPreviewCourseBlock(
                    title = "高等数学",
                    room = "A203",
                    trackBg = pair0.first,
                    trackAccent = pair0.second,
                    cardStyle = cardStyle,
                    fontPreset = fontPreset,
                    cornerDp = animatedCorner,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(0.86f)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniPreviewCourseBlock(
                        title = "Acoustic Lab",
                        room = "B108",
                        trackBg = pair1.first,
                        trackAccent = pair1.second,
                        cardStyle = cardStyle,
                        fontPreset = fontPreset,
                        cornerDp = animatedCorner,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                    MiniPreviewCourseBlock(
                        title = "现代设计史",
                        room = "C402",
                        trackBg = pair2.first,
                        trackAccent = pair2.second,
                        cardStyle = cardStyle,
                        fontPreset = fontPreset,
                        cornerDp = animatedCorner,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniPreviewCourseBlock(
    title: String,
    room: String,
    trackBg: Color,
    trackAccent: Color,
    cardStyle: CourseCardStyle,
    fontPreset: ThemeFontPreset,
    cornerDp: Dp,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(cornerDp)
    val bgColor = when (cardStyle) {
        CourseCardStyle.SOFT_TINT -> if (visuals.isGlass) {
            trackBg.copy(alpha = if (visuals.isDark) 0.72f else 0.78f)
        } else {
            trackBg
        }
        CourseCardStyle.LEFT_RAIL -> colorScheme.surface.copy(alpha = if (visuals.isGlass) 0.82f else 0.96f)
        CourseCardStyle.EDITORIAL_OUTLINE -> colorScheme.background.copy(alpha = if (visuals.isGlass) 0.56f else 0.88f)
        CourseCardStyle.SOLID_ALBUM -> trackAccent.copy(alpha = if (visuals.isGlass) 0.88f else 0.96f)
    }
    val strokeBorder = when (cardStyle) {
        CourseCardStyle.SOFT_TINT -> BorderStroke(0.6.dp, trackAccent.copy(alpha = 0.34f))
        CourseCardStyle.LEFT_RAIL -> BorderStroke(0.6.dp, visuals.cardBorderColor.copy(alpha = 0.40f))
        CourseCardStyle.EDITORIAL_OUTLINE -> BorderStroke(1.15.dp, trackAccent.copy(alpha = 0.85f))
        CourseCardStyle.SOLID_ALBUM -> BorderStroke(0.6.dp, Color.White.copy(alpha = if (visuals.isDark) 0.22f else 0.36f))
    }
    val titleColor = when (cardStyle) {
        CourseCardStyle.SOLID_ALBUM -> if (trackAccent.luminance() > 0.44f) Color(0xFF14161B) else Color(0xFFFAFBFD)
        CourseCardStyle.LEFT_RAIL, CourseCardStyle.EDITORIAL_OUTLINE -> colorScheme.onSurface
        CourseCardStyle.SOFT_TINT -> trackAccent
    }
    val subColor = when (cardStyle) {
        CourseCardStyle.SOLID_ALBUM -> titleColor.copy(alpha = 0.82f)
        else -> titleColor.copy(alpha = 0.76f)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(strokeBorder, shape)
            .then(
                if (cardStyle == CourseCardStyle.LEFT_RAIL) {
                    Modifier.drawWithCache {
                        val railW = 3.2.dp.toPx()
                        onDrawBehind {
                            drawRect(color = trackAccent, size = Size(railW, size.height))
                        }
                    }
                } else {
                    Modifier
                }
            )
            .padding(
                start = if (cardStyle == CourseCardStyle.LEFT_RAIL) 8.dp else 7.dp,
                end = 6.dp,
                top = 5.dp,
                bottom = 5.dp
            )
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = ClassTrackTextStyles.courseTitle.withDisplayFont(fontPreset),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = room,
                style = ClassTrackTextStyles.courseMeta.withNumericFont(fontPreset),
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FontPresetLibraryCard(
    preset: ThemeFontPreset,
    isSelected: Boolean,
    isThemeDefault: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) {
            colorScheme.primary.copy(alpha = if (visuals.isDark) 0.18f else 0.11f)
        } else {
            visuals.recessedSurfaceColor(colorScheme)
        },
        animationSpec = tween(180),
        label = "FontCardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary.copy(alpha = 0.72f) else visuals.cardBorderColor.copy(alpha = 0.35f),
        animationSpec = tween(180),
        label = "FontCardBorder"
    )

    Box(
        modifier = modifier
            .pressScaleClickable(
                pressedScale = 0.96f,
                clipShape = shape,
                onClick = onClick
            )
            .background(bgColor)
            .border(if (isSelected) 1.2.dp else 0.6.dp, borderColor, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aa 08:00",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = displayFontFamilyFor(preset),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
                if (isThemeDefault) {
                    Text(
                        text = "默认",
                        style = ClassTrackTextStyles.caption,
                        color = if (isSelected) colorScheme.primary else visuals.mutedTextColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            Text(
                text = "${preset.displayName} · ${preset.moodTag}",
                style = ClassTrackTextStyles.caption,
                color = visuals.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CourseCardStyleLibraryCard(
    style: CourseCardStyle,
    isSelected: Boolean,
    isThemeDefault: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    val accent = visuals.trackAccent(0)
    val softBg = visuals.trackBackground(0)
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) {
            colorScheme.primary.copy(alpha = if (visuals.isDark) 0.18f else 0.11f)
        } else {
            visuals.recessedSurfaceColor(colorScheme)
        },
        animationSpec = tween(180),
        label = "CardStyleBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary.copy(alpha = 0.72f) else visuals.cardBorderColor.copy(alpha = 0.35f),
        animationSpec = tween(180),
        label = "CardStyleBorder"
    )

    Box(
        modifier = modifier
            .pressScaleClickable(
                pressedScale = 0.96f,
                clipShape = shape,
                onClick = onClick
            )
            .background(bgColor)
            .border(if (isSelected) 1.2.dp else 0.6.dp, borderColor, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val thumbCorner = visuals.cellCornerRadius.coerceIn(4.dp, 10.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .drawWithCache {
                        val cr = CornerRadius(thumbCorner.toPx(), thumbCorner.toPx())
                        val outlineStroke = Stroke(width = 1.2.dp.toPx())
                        val thinStroke = Stroke(width = 0.7.dp.toPx())
                        val railW = 3.5.dp.toPx()
                        onDrawBehind {
                            when (style) {
                                CourseCardStyle.SOFT_TINT -> {
                                    drawRoundRect(color = softBg, cornerRadius = cr)
                                    drawRoundRect(color = accent.copy(alpha = 0.36f), cornerRadius = cr, style = thinStroke)
                                }
                                CourseCardStyle.LEFT_RAIL -> {
                                    drawRoundRect(color = colorScheme.surface, cornerRadius = cr)
                                    drawRoundRect(color = accent, size = Size(railW, size.height), cornerRadius = CornerRadius(cr.x / 2f, cr.y / 2f))
                                    drawRoundRect(color = visuals.cardBorderColor.copy(alpha = 0.45f), cornerRadius = cr, style = thinStroke)
                                }
                                CourseCardStyle.EDITORIAL_OUTLINE -> {
                                    drawRoundRect(color = colorScheme.background.copy(alpha = 0.65f), cornerRadius = cr)
                                    drawRoundRect(color = accent.copy(alpha = 0.9f), cornerRadius = cr, style = outlineStroke)
                                }
                                CourseCardStyle.SOLID_ALBUM -> {
                                    drawRoundRect(color = accent, cornerRadius = cr)
                                }
                            }
                        }
                    }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = style.displayName,
                    style = ClassTrackTextStyles.bodySecondary.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isThemeDefault) {
                    Text(
                        text = "默认",
                        style = ClassTrackTextStyles.caption,
                        color = if (isSelected) colorScheme.primary else visuals.mutedTextColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun GridStyleLibraryCard(
    style: GridStyle,
    isSelected: Boolean,
    isThemeDefault: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    val lineColor = if (isSelected) colorScheme.primary.copy(alpha = 0.72f) else visuals.mutedTextColor.copy(alpha = 0.55f)
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) {
            colorScheme.primary.copy(alpha = if (visuals.isDark) 0.18f else 0.11f)
        } else {
            visuals.recessedSurfaceColor(colorScheme)
        },
        animationSpec = tween(180),
        label = "GridStyleBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary.copy(alpha = 0.72f) else visuals.cardBorderColor.copy(alpha = 0.35f),
        animationSpec = tween(180),
        label = "GridStyleBorder"
    )

    Box(
        modifier = modifier
            .pressScaleClickable(
                pressedScale = 0.96f,
                clipShape = shape,
                onClick = onClick
            )
            .background(bgColor)
            .border(if (isSelected) 1.2.dp else 0.6.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .drawWithCache {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
                        val strokeW = 0.85.dp.toPx()
                        val dotR = 1.1.dp.toPx()
                        onDrawBehind {
                            val w = size.width
                            val h = size.height
                            when (style) {
                                GridStyle.HAIRLINE -> {
                                    drawLine(lineColor, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeW)
                                    drawLine(lineColor, Offset(0f, h * 0.72f), Offset(w, h * 0.72f), strokeW)
                                    drawLine(lineColor.copy(alpha = lineColor.alpha * 0.6f), Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeW)
                                }
                                GridStyle.DOT_MATRIX -> {
                                    for (r in 1..2) {
                                        val y = h * (r / 3f)
                                        for (c in 1..4) {
                                            drawCircle(color = lineColor, radius = dotR, center = Offset(w * (c / 5f), y))
                                        }
                                    }
                                }
                                GridStyle.DASHED_TRACK -> {
                                    drawLine(lineColor, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeW, pathEffect = dash)
                                    drawLine(lineColor, Offset(0f, h * 0.72f), Offset(w, h * 0.72f), strokeW, pathEffect = dash)
                                    drawLine(lineColor.copy(alpha = lineColor.alpha * 0.6f), Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeW, pathEffect = dash)
                                }
                            }
                        }
                    }
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = style.displayName,
                    style = ClassTrackTextStyles.caption.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isThemeDefault) {
                    Text(
                        text = "默认",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) colorScheme.primary else visuals.mutedTextColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * 自定义主题轻量化微调弹窗：
 * 支持改名、署名、切换深浅色（自动重算配色与对比度）、切换字体与圆角、微调主强调色与首页短句。
 */
@Composable
private fun CustomThemeEditDialog(
    initialConfig: CustomThemeConfig,
    onDismiss: () -> Unit,
    onSave: (CustomThemeConfig) -> Unit
) {
    var themeName by remember(initialConfig) { mutableStateOf(initialConfig.themeName) }
    var artistName by remember(initialConfig) { mutableStateOf(initialConfig.artistName) }
    var isDark by remember(initialConfig) { mutableStateOf(initialConfig.isDark) }
    var fontStyle by remember(initialConfig) { mutableStateOf(ThemeFontPreset.fromCode(initialConfig.fontStyle).code) }
    var courseCardStyle by remember(initialConfig) { mutableStateOf(CourseCardStyle.fromCode(initialConfig.courseCardStyle).code) }
    var gridStyle by remember(initialConfig) { mutableStateOf(GridStyle.fromCode(initialConfig.gridStyle).code) }
    var cardCornerDp by remember(initialConfig) { mutableStateOf(initialConfig.cardCornerDp) }
    var primaryHexInput by remember(initialConfig) { mutableStateOf(initialConfig.primaryHex) }
    var secondaryHexInput by remember(initialConfig) { mutableStateOf(initialConfig.secondaryHex) }

    val firstLyric = initialConfig.customLyrics.firstOrNull()
    var lyricLine by remember(initialConfig) { mutableStateOf(firstLyric?.japaneseLyric.orEmpty()) }
    var lyricSub by remember(initialConfig) { mutableStateOf(firstLyric?.chineseTranslation.orEmpty()) }

    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val dialogFieldColors = studioTextFieldColors()

    val previewPrimary by animateColorAsState(
        targetValue = parseHexColor(primaryHexInput, ZtmyPrimary),
        animationSpec = tween(220),
        label = "CustomPreviewPrimary"
    )
    val previewSecondary by animateColorAsState(
        targetValue = parseHexColor(secondaryHexInput, ZtmySecondary),
        animationSpec = tween(220),
        label = "CustomPreviewSecondary"
    )
    val previewSurface by animateColorAsState(
        targetValue = if (isDark) Color(0xFF141824) else Color(0xFFF6F8FC),
        animationSpec = tween(220),
        label = "CustomPreviewBg"
    )
    val previewText by animateColorAsState(
        targetValue = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
        animationSpec = tween(220),
        label = "CustomPreviewText"
    )
    val previewCorner by animateDpAsState(
        targetValue = cardCornerDp.dp,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 520f),
        label = "CustomPreviewCorner"
    )

    val selectedFontPreset = ThemeFontPreset.fromCode(fontStyle)
    val selectedCardStyle = CourseCardStyle.fromCode(courseCardStyle)

    ClassTrackModalDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "微调自定义主题",
                style = ClassTrackTextStyles.sectionTitle,
                color = colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 实时动态预览条（明暗、主色/辅色、圆角、字体与课块风格联动）
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(previewCorner),
                    color = previewSurface,
                    border = BorderStroke(0.9.dp, previewPrimary.copy(alpha = 0.40f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(previewPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(previewSecondary)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = themeName.trim().ifBlank { initialConfig.themeName },
                                style = ClassTrackTextStyles.bodySecondary
                                    .withDisplayFont(selectedFontPreset)
                                    .copy(fontWeight = FontWeight.SemiBold),
                                color = previewText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = lyricLine.trim().ifBlank {
                                    "${if (isDark) "深色" else "浅色"} · ${selectedFontPreset.displayName} · ${selectedCardStyle.displayName} · ${cardCornerDp}dp"
                                },
                                style = ClassTrackTextStyles.caption.tabular(),
                                color = previewPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = themeName,
                    onValueChange = { themeName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    label = { Text("主题名称", style = ClassTrackTextStyles.caption) }
                )

                OutlinedTextField(
                    value = artistName,
                    onValueChange = { artistName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    label = { Text("署名 / 来源（选填）", style = ClassTrackTextStyles.caption) }
                )

                Text(
                    text = "背景明暗",
                    style = ClassTrackTextStyles.groupHeader,
                    color = visuals.mutedTextColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioDialogSegmentOption(
                        label = "深色夜景",
                        selected = isDark,
                        onClick = { isDark = true },
                        modifier = Modifier.weight(1f)
                    )
                    StudioDialogSegmentOption(
                        label = "浅色明亮",
                        selected = !isDark,
                        onClick = { isDark = false },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "字体与圆角",
                    style = ClassTrackTextStyles.groupHeader,
                    color = visuals.mutedTextColor
                )
                ThemeFontPreset.entries.chunked(2).forEach { fontRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        fontRow.forEach { preset ->
                            StudioDialogSegmentOption(
                                label = preset.displayName,
                                selected = fontStyle.equals(preset.code, ignoreCase = true),
                                onClick = { fontStyle = preset.code },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(6, 10, 14, 20).forEach { corner ->
                        StudioDialogSegmentOption(
                            label = "${corner}dp",
                            selected = cardCornerDp == corner,
                            onClick = { cardCornerDp = corner },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "课块造型",
                    style = ClassTrackTextStyles.groupHeader,
                    color = visuals.mutedTextColor
                )
                CourseCardStyle.entries.chunked(2).forEach { styleRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        styleRow.forEach { style ->
                            StudioDialogSegmentOption(
                                label = style.displayName,
                                selected = courseCardStyle.equals(style.code, ignoreCase = true),
                                onClick = { courseCardStyle = style.code },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Text(
                    text = "课表网格",
                    style = ClassTrackTextStyles.groupHeader,
                    color = visuals.mutedTextColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GridStyle.entries.forEach { style ->
                        StudioDialogSegmentOption(
                            label = style.displayName,
                            selected = gridStyle.equals(style.code, ignoreCase = true),
                            onClick = { gridStyle = style.code },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "主强调色",
                    style = ClassTrackTextStyles.groupHeader,
                    color = visuals.mutedTextColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickAccentHexPalette.forEach { hex ->
                        val picked = primaryHexInput.trim().equals(hex, ignoreCase = true)
                        val swatchColor = parseHexColor(hex, ZtmyPrimary)
                        val dotScale by animateFloatAsState(
                            targetValue = if (picked) 1.18f else 0.92f,
                            animationSpec = spring(dampingRatio = 0.68f, stiffness = 540f),
                            label = "CustomAccentDotScale"
                        )
                        val dotBorder by animateColorAsState(
                            targetValue = if (picked) colorScheme.onSurface else Color.White.copy(alpha = 0.55f),
                            animationSpec = tween(160),
                            label = "CustomAccentDotBorder"
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { primaryHexInput = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        scaleX = dotScale
                                        scaleY = dotScale
                                    }
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (picked) 2.dp else 0.7.dp,
                                        color = dotBorder,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = primaryHexInput,
                    onValueChange = { primaryHexInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors,
                    textStyle = MaterialTheme.typography.bodyLarge.tabular(),
                    label = { Text("主色 Hex 值（如 #38BDF8）", style = ClassTrackTextStyles.caption) }
                )

                Text(
                    text = "辅助强调色",
                    style = ClassTrackTextStyles.groupHeader,
                    color = visuals.mutedTextColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickSecondaryHexPalette.forEach { hex ->
                        val picked = secondaryHexInput.trim().equals(hex, ignoreCase = true)
                        val swatchColor = parseHexColor(hex, ZtmySecondary)
                        val dotScale by animateFloatAsState(
                            targetValue = if (picked) 1.18f else 0.92f,
                            animationSpec = spring(dampingRatio = 0.68f, stiffness = 540f),
                            label = "CustomSecondaryDotScale"
                        )
                        val dotBorder by animateColorAsState(
                            targetValue = if (picked) colorScheme.onSurface else Color.White.copy(alpha = 0.55f),
                            animationSpec = tween(160),
                            label = "CustomSecondaryDotBorder"
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { secondaryHexInput = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        scaleX = dotScale
                                        scaleY = dotScale
                                    }
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (picked) 2.dp else 0.7.dp,
                                        color = dotBorder,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = secondaryHexInput,
                    onValueChange = { secondaryHexInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors,
                    textStyle = MaterialTheme.typography.bodyLarge.tabular(),
                    label = { Text("辅助色 Hex 值（选填，如 #F59E0B）", style = ClassTrackTextStyles.caption) }
                )

                OutlinedTextField(
                    value = lyricLine,
                    onValueChange = { lyricLine = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    label = { Text("首页展示短句", style = ClassTrackTextStyles.caption) }
                )

                OutlinedTextField(
                    value = lyricSub,
                    onValueChange = { lyricSub = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    label = { Text("短句副文案 / 出处（选填）", style = ClassTrackTextStyles.caption) }
                )
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(12.dp),
                onClick = {
                    val normalizedPrimary = ThemePaletteGenerator.normalizeHexOrNull(primaryHexInput)
                        ?: initialConfig.primaryHex
                    val normalizedSecondary = ThemePaletteGenerator.normalizeHexOrNull(secondaryHexInput)
                        ?: initialConfig.secondaryHex
                    val primaryOrModeChanged = isDark != initialConfig.isDark ||
                        !normalizedPrimary.equals(initialConfig.primaryHex, ignoreCase = true)
                    val secondaryChanged = !normalizedSecondary.equals(initialConfig.secondaryHex, ignoreCase = true)
                    val colorsChanged = primaryOrModeChanged || secondaryChanged

                    val nextLyrics = if (lyricLine.isNotBlank()) {
                        val updatedFirst = (firstLyric ?: CustomLyricItem(
                            songTitle = themeName.trim().ifBlank { initialConfig.themeName },
                            japaneseLyric = lyricLine.trim(),
                            chineseTranslation = lyricSub.trim()
                        )).copy(
                            japaneseLyric = lyricLine.trim(),
                            chineseTranslation = lyricSub.trim()
                        )
                        listOf(updatedFirst) + initialConfig.customLyrics.drop(1)
                    } else {
                        initialConfig.customLyrics
                    }

                    val draft = initialConfig.copy(
                        themeName = themeName.trim().ifBlank { initialConfig.themeName }.take(16),
                        artistName = artistName.trim().take(24),
                        isDark = isDark,
                        fontStyle = fontStyle,
                        courseCardStyle = courseCardStyle,
                        gridStyle = gridStyle,
                        cardCornerDp = cardCornerDp,
                        primaryHex = normalizedPrimary,
                        secondaryHex = normalizedSecondary,
                        customLyrics = nextLyrics
                    )
                    val finalConfig = ThemePaletteGenerator.recomputeFromEditedCore(
                        base = draft,
                        recomputeColors = colorsChanged,
                        preserveSecondary = secondaryChanged
                    )
                    onSave(finalConfig)
                }
            ) {
                Text(
                    text = "保存修改",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

/**
 * 弹窗内克制分段选项（柔和圆角，零硬框噪音，数字启用 tabular()）
 */
@Composable
private fun StudioDialogSegmentOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val optionShape = RoundedCornerShape(10.dp)
    val selectedBg = colorScheme.primary.copy(alpha = if (visuals.isDark) 0.22f else 0.14f)
    val unselectedBg = visuals.recessedSurfaceColor(colorScheme)
    val bgColor by animateColorAsState(
        targetValue = if (selected) selectedBg else unselectedBg,
        animationSpec = tween(180),
        label = "StudioDialogOptionBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else colorScheme.onSurface,
        animationSpec = tween(180),
        label = "StudioDialogOptionText"
    )

    Box(
        modifier = modifier
            .pressScaleClickable(
                pressedScale = 0.95f,
                clipShape = optionShape,
                onClick = onClick
            )
            .background(bgColor)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 1.dp,
                        color = colorScheme.primary.copy(alpha = 0.55f),
                        shape = optionShape
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 8.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.tabular().copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 单层外观材质对比卡（经典纯净 / 液态玻璃）：
 * 无外层套娃卡、无多余顶角标，用 Canvas 绘制的克制材质预览块与右上微勾细环呈现选中态
 */
@Composable
private fun AppearanceMaterialTile(
    style: UiStyle,
    isSelected: Boolean,
    title: String,
    descriptor: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 580f),
        label = "MaterialTileScale"
    )
    val selectionRingAlpha by animateFloatAsState(
        targetValue = if (isSelected) 0.78f else 0f,
        animationSpec = tween(180),
        label = "MaterialTileRingAlpha"
    )
    val indicatorFillColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else Color.Transparent,
        animationSpec = tween(180),
        label = "MaterialTileCheckBg"
    )
    val indicatorBorderColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else visuals.mutedTextColor.copy(alpha = 0.42f),
        animationSpec = tween(180),
        label = "MaterialTileCheckBorder"
    )

    val tileCorner = 16.dp
    val accentColor = colorScheme.primary
    val secondaryColor = colorScheme.secondary
    val canvasBgColor = lerp(
        colorScheme.background,
        colorScheme.surfaceVariant,
        if (visuals.isDark) 0.45f else 0.35f
    )
    val solidBlockColor = colorScheme.surface
    val solidHairlineColor = visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.45f else 0.50f)

    // 经由 State 传递给 drawWithCache，确保切主题/深浅色切换时画笔实时刷新且静止帧零分配
    val isDarkState = rememberUpdatedState(visuals.isDark)
    val accentColorState = rememberUpdatedState(accentColor)
    val secondaryColorState = rememberUpdatedState(secondaryColor)
    val canvasBgColorState = rememberUpdatedState(canvasBgColor)
    val solidBlockColorState = rememberUpdatedState(solidBlockColor)
    val solidHairlineColorState = rememberUpdatedState(solidHairlineColor)

    ClassTrackGroupedContainer(
        cornerRadius = tileCorner,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawWithContent {
                drawContent()
                if (selectionRingAlpha > 0.01f) {
                    val strokePx = 1.5.dp.toPx()
                    val halfStroke = strokePx / 2f
                    val radiusPx = (tileCorner.toPx() - halfStroke).coerceAtLeast(0f)
                    drawRoundRect(
                        color = accentColorState.value.copy(alpha = selectionRingAlpha),
                        topLeft = Offset(halfStroke, halfStroke),
                        size = Size(size.width - strokePx, size.height - strokePx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = strokePx)
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 顶部单层 Canvas 材质微缩预览块（告别嵌套 Box/Card 套娃）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val pad = 6.dp.toPx()
                        val gap = 5.dp.toPx()
                        val blockCorner = 5.dp.toPx()
                        val innerH = (h - pad * 2f).coerceAtLeast(4f)
                        val dark = isDarkState.value
                        val activeAccent = accentColorState.value
                        val activeSecondary = secondaryColorState.value
                        val activeCanvasBg = canvasBgColorState.value
                        val activeSolidBlock = solidBlockColorState.value
                        val activeHairline = solidHairlineColorState.value

                        if (style == UiStyle.CLASSIC) {
                            val leftW = (w - pad * 2f - gap) * 0.64f
                            val rightW = (w - pad * 2f - gap) - leftW
                            val hairlineStroke = Stroke(width = 0.6.dp.toPx())
                            onDrawBehind {
                                drawRect(color = activeCanvasBg)
                                drawRoundRect(
                                    color = activeSolidBlock,
                                    topLeft = Offset(pad, pad),
                                    size = Size(leftW, innerH),
                                    cornerRadius = CornerRadius(blockCorner, blockCorner)
                                )
                                drawRoundRect(
                                    color = activeHairline,
                                    topLeft = Offset(pad, pad),
                                    size = Size(leftW, innerH),
                                    cornerRadius = CornerRadius(blockCorner, blockCorner),
                                    style = hairlineStroke
                                )
                                drawRoundRect(
                                    color = activeAccent.copy(alpha = if (dark) 0.72f else 0.80f),
                                    topLeft = Offset(pad + leftW + gap, pad),
                                    size = Size(rightW, innerH),
                                    cornerRadius = CornerRadius(blockCorner, blockCorner)
                                )
                            }
                        } else {
                            val auroraBrush = Brush.radialGradient(
                                colors = listOf(
                                    activeAccent.copy(alpha = if (dark) 0.42f else 0.32f),
                                    activeSecondary.copy(alpha = if (dark) 0.24f else 0.20f),
                                    Color.Transparent
                                ),
                                center = Offset(w * 0.76f, h * 0.44f),
                                radius = w * 0.65f
                            )
                            val paneW = (w - pad * 2f) * 0.78f
                            val paneH = innerH * 0.88f
                            val paneTop = (h - paneH) / 2f
                            val glassPaneBrush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (dark) 0.20f else 0.82f),
                                    activeAccent.copy(alpha = if (dark) 0.14f else 0.12f)
                                ),
                                start = Offset(pad, paneTop),
                                end = Offset(pad + paneW, paneTop + paneH)
                            )
                            val rimStroke = Stroke(width = 0.75.dp.toPx())
                            val rimColor = Color.White.copy(alpha = if (dark) 0.34f else 0.88f)
                            onDrawBehind {
                                drawRect(color = activeCanvasBg)
                                drawRect(brush = auroraBrush)
                                drawRoundRect(
                                    brush = glassPaneBrush,
                                    topLeft = Offset(pad, paneTop),
                                    size = Size(paneW, paneH),
                                    cornerRadius = CornerRadius(blockCorner, blockCorner)
                                )
                                drawRoundRect(
                                    color = rimColor,
                                    topLeft = Offset(pad, paneTop),
                                    size = Size(paneW, paneH),
                                    cornerRadius = CornerRadius(blockCorner, blockCorner),
                                    style = rimStroke
                                )
                            }
                        }
                    }
            )

            // 材质名 + 右侧微勾/细环选中态
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = ClassTrackTextStyles.rowTitle.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = descriptor,
                        style = ClassTrackTextStyles.caption,
                        color = visuals.mutedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(indicatorFillColor)
                        .border(1.2.dp, indicatorBorderColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isSelected,
                        enter = scaleIn(spring(dampingRatio = 0.7f, stiffness = 580f)) + fadeIn(tween(120)),
                        exit = scaleOut(tween(100)) + fadeOut(tween(100))
                    ) {
                        ClassTrackCheckmarkIcon(
                            tint = colorScheme.onPrimary,
                            size = 11.dp,
                            strokeWidth = 1.8.dp
                        )
                    }
                }
            }
        }
    }
}
