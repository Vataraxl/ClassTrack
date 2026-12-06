package com.classtrack.app.ui.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.classtrack.app.data.CourseImporter
import com.classtrack.app.data.DataRepository
import com.classtrack.app.data.ThemePaletteGenerator
import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.CustomLyricItem
import com.classtrack.app.data.model.CustomThemeConfig
import com.classtrack.app.data.model.DefaultPresets
import com.classtrack.app.data.model.MusicGenre
import com.classtrack.app.data.model.UiStyle
import com.classtrack.app.ui.theme.AnimatedChevronIcon
import com.classtrack.app.ui.theme.ClassTrackCard
import com.classtrack.app.ui.theme.ClassTrackModalDialog
import com.classtrack.app.ui.theme.ClassTrackModalSheetSurface
import com.classtrack.app.ui.theme.ClassTrackSubSurface
import com.classtrack.app.ui.theme.LocalClassTrackVisuals
import com.classtrack.app.ui.theme.LocalIsTabActive
import com.classtrack.app.ui.theme.SurfaceLevel
import com.classtrack.app.ui.theme.ZtmyPrimary
import com.classtrack.app.ui.theme.ZtmySecondary
import com.classtrack.app.ui.theme.ZtmyTertiary
import com.classtrack.app.ui.theme.liquidGlassElevationShadow
import com.classtrack.app.ui.theme.parseHexColor
import com.classtrack.app.ui.theme.pressScaleClickable
import com.classtrack.app.ui.theme.themePreviewSwatches
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "ImportCenterGlassBlend"
    )
    val recessedFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = visuals.recessedSurfaceColor(colorScheme).copy(alpha = if (visuals.isGlass) 0.50f else 0.62f),
        unfocusedContainerColor = visuals.recessedSurfaceColor(colorScheme).copy(alpha = if (visuals.isGlass) 0.36f else 0.48f),
        unfocusedBorderColor = visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.36f else 0.42f),
        focusedBorderColor = colorScheme.primary
    )

    val portals = DefaultPresets.universityPortals
    val primaryPortal = remember(selectedPortalId, portals) {
        portals.firstOrNull { it.id == selectedPortalId } ?: portals.first()
    }

    var eduUrl by remember(primaryPortal.url) { mutableStateOf("") }
    var showUniversitySubPage by remember { mutableStateOf(false) }
    var showWebViewDialog by remember { mutableStateOf(false) }
    var webViewTargetUrl by remember { mutableStateOf("") }
    var showManualPasteBox by remember { mutableStateOf(false) }
    var rawTextInput by remember { mutableStateOf("") }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var copiedActionKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedActionKey) {
        if (copiedActionKey != null) {
            delay(1400L)
            copiedActionKey = null
        }
    }

    // 保留 2 个固定快捷高校按钮（优先展示最近使用或代表高校，不依赖横向滚动）
    val quickPortals = remember(recentPortalIds, primaryPortal.id, portals) {
        val recentList = recentPortalIds.mapNotNull { id -> portals.firstOrNull { it.id == id } }
        (recentList + portals).distinctBy { it.id }.take(2)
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
                eduUrl = preset.url
                onShowMessage("已选择「${preset.schoolName}」")
            },
            onOpenPortalNow = { preset ->
                onSelectPortal(preset.id)
                eduUrl = preset.url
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
                    onImportRawText(content)
                } else {
                    onShowMessage("所选文件内容为空")
                }
            }.onFailure {
                onShowMessage("读取文件失败，请重试")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. 教务系统在线导课
        ClassTrackCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "教务系统直连导入",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = { showUniversitySubPage = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("切换高校 ›", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Text(
                    text = "登录教务系统进入个人课表页后，点击底部「导入当前课表」即可自动解析并合并连堂课。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = visuals.mutedTextColor
                )

                // 主展示当前选中的高校卡片：无硬框 L1 聚焦凹槽（左侧 3.dp 主色条 + 右侧轻胶囊「进入 ›」）
                val primaryPortalShape = RoundedCornerShape(14.dp)
                val focusedSlotBg = lerp(
                    visuals.recessedSurfaceColor(colorScheme),
                    colorScheme.primary,
                    if (visuals.isDark) 0.09f else 0.07f
                )
                ClassTrackSubSurface(
                    shape = primaryPortalShape,
                    classicColor = focusedSlotBg,
                    glassTintColor = colorScheme.primary,
                    isHighlighted = false,
                    recessed = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScaleClickable(
                            pressedScale = 0.98f,
                            clipShape = primaryPortalShape,
                            onClick = {
                                onSelectPortal(primaryPortal.id)
                                eduUrl = primaryPortal.url
                                openInAppWebView(primaryPortal.url)
                            }
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 左侧 3.dp 主题主色引导竖条，替代硬边框表达当前聚焦态
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colorScheme.primary)
                        )

                        AnimatedContent(
                            targetState = primaryPortal,
                            transitionSpec = {
                                (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 4 }) togetherWith
                                    (fadeOut(tween(120)) + slideOutVertically(tween(150)) { -it / 4 })
                            },
                            modifier = Modifier.weight(1f),
                            label = "PrimaryPortalContent"
                        ) { portal ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = colorScheme.primary.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "当前高校",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = portal.schoolName,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${portal.portalLabel} · ${portal.systemType}",
                                    fontSize = 11.5.sp,
                                    color = visuals.mutedTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // 降级为轻胶囊入口，把全卡唯一高权重 L3 主 CTA 留给底部「打开教务导课浏览器」
                        val enterPillShape = RoundedCornerShape(999.dp)
                        Surface(
                            shape = enterPillShape,
                            color = colorScheme.primary.copy(alpha = if (visuals.isDark) 0.18f else 0.11f),
                            modifier = Modifier.pressScaleClickable(
                                pressedScale = 0.94f,
                                clipShape = enterPillShape,
                                onClick = {
                                    onSelectPortal(primaryPortal.id)
                                    eduUrl = primaryPortal.url
                                    openInAppWebView(primaryPortal.url)
                                }
                            )
                        ) {
                            Text(
                                text = "进入 ›",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // 常用高校快捷切换条：无外框 L1 轻胶囊（仅当前选中项亮主色折射边）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val quickChipShape = RoundedCornerShape(999.dp)
                    quickPortals.forEach { preset ->
                        val isSelected = preset.id == primaryPortal.id
                        val chipTextColor by animateColorAsState(
                            targetValue = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                            animationSpec = tween(180),
                            label = "QuickPortalTextColor"
                        )
                        ClassTrackSubSurface(
                            modifier = Modifier
                                .weight(1f)
                                .pressScaleClickable(
                                    pressedScale = 0.96f,
                                    clipShape = quickChipShape,
                                    onClick = {
                                        onSelectPortal(preset.id)
                                        eduUrl = preset.url
                                        openInAppWebView(preset.url)
                                    }
                                ),
                            shape = quickChipShape,
                            recessed = true,
                            isHighlighted = isSelected
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset.schoolName,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = chipTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    ClassTrackSubSurface(
                        shape = quickChipShape,
                        recessed = true,
                        modifier = Modifier.pressScaleClickable(
                            pressedScale = 0.96f,
                            clipShape = quickChipShape,
                            onClick = { showUniversitySubPage = true }
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "全部高校",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.primary
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = eduUrl,
                    onValueChange = { eduUrl = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = recessedFieldColors,
                    placeholder = { Text("输入自定义教务网址...", fontSize = 11.5.sp) },
                    label = { Text("自定义教务网址 (留空则使用当前高校)") }
                )

                // 全卡唯一高权重 L3 主 CTA（采用外沿挖空式轻主色微影，禁用 Modifier.shadow）
                val primaryCtaShape = RoundedCornerShape(12.dp)
                Button(
                    onClick = {
                        val target = eduUrl.ifBlank { primaryPortal.url }
                        openInAppWebView(target)
                    },
                    shape = primaryCtaShape,
                    contentPadding = PaddingValues(vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassElevationShadow(
                            shape = primaryCtaShape,
                            palette = visuals.glassPalette,
                            level = SurfaceLevel.L3_SUBTLE_FLOAT,
                            glassBlendProvider = { glassBlendState.value },
                            classicShadowAlpha = if (visuals.isDark) 0.22f else 0.10f,
                            shadowTintColor = colorScheme.primary
                        )
                ) {
                    Text("打开教务导课浏览器", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2. 课表文件与备份（统一 16.dp 内边距，去 OutlinedButton 线框噪音）
        ClassTrackCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "课表文件与备份",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                Text(
                    text = "支持导入课表备份文件、分享口令，或复制模板发给 AI 助手（DeepSeek、豆包、Kimi 等）整理后导入。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = visuals.mutedTextColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    ) {
                        Text("选择课表文件", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // L1 微凹填充次按钮（无硬边框，替代原 OutlinedButton）
                    val clipBtnShape = RoundedCornerShape(12.dp)
                    ClassTrackSubSurface(
                        shape = clipBtnShape,
                        recessed = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .pressScaleClickable(
                                pressedScale = 0.96f,
                                clipShape = clipBtnShape,
                                onClick = {
                                    val clipboard =
                                        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clipText = clipboard.primaryClip
                                        ?.takeIf { it.itemCount > 0 }
                                        ?.getItemAt(0)
                                        ?.coerceToText(context)
                                        ?.toString()
                                        ?: ""
                                    if (clipText.isNotBlank()) {
                                        onImportRawText(clipText)
                                    } else {
                                        onShowMessage("剪贴板为空，请先复制课表内容")
                                    }
                                }
                            )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "从剪贴板导入",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }

                // 统一 3 格 L1 内凹工具槽（替代 3 个硬框 OutlinedButton，点击复制后平滑亮主色微光态）
                ClassTrackSubSurface(
                    shape = RoundedCornerShape(14.dp),
                    recessed = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val toolItems = listOf(
                        Triple("ai_prompt", "复制 AI 导课模板", "✓ 已复制模板"),
                        Triple("json_backup", "导出 JSON 备份", "✓ 已复制备份"),
                        Triple("share_token", "分享口令", "✓ 已复制口令")
                    )
                    val toolSlotShape = RoundedCornerShape(10.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        toolItems.forEach { (key, defaultLabel, copiedLabel) ->
                            val isCopied = copiedActionKey == key
                            val slotBg by animateColorAsState(
                                targetValue = if (isCopied) {
                                    colorScheme.primary.copy(alpha = if (visuals.isDark) 0.22f else 0.14f)
                                } else if (visuals.isDark) {
                                    colorScheme.surface.copy(alpha = if (visuals.isGlass) 0.62f else 0.78f)
                                } else {
                                    Color.White.copy(alpha = if (visuals.isGlass) 0.74f else 0.88f)
                                },
                                animationSpec = tween(180),
                                label = "ImportToolSlotBg_$key"
                            )
                            val slotTextColor by animateColorAsState(
                                targetValue = if (isCopied) colorScheme.primary else colorScheme.onSurface,
                                animationSpec = tween(180),
                                label = "ImportToolSlotText_$key"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .pressScaleClickable(
                                        pressedScale = 0.95f,
                                        clipShape = toolSlotShape,
                                        onClick = {
                                            val clipboard =
                                                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            when (key) {
                                                "ai_prompt" -> {
                                                    val prompt = onBuildDeepSeekSchedulePrompt()
                                                    clipboard.setPrimaryClip(
                                                        ClipData.newPlainText("DeepSeekSchedulePrompt", prompt)
                                                    )
                                                    copiedActionKey = key
                                                    onShowMessage("已复制 AI 导课模板，可发给任意 AI 助手整理课表")
                                                }
                                                "json_backup" -> {
                                                    val jsonBackup = onExportBackupJson()
                                                    clipboard.setPrimaryClip(
                                                        ClipData.newPlainText("ClassTrackJson", jsonBackup)
                                                    )
                                                    copiedActionKey = key
                                                    onShowMessage("已复制完整课表 JSON 备份")
                                                }
                                                else -> {
                                                    val token = onExportShareToken()
                                                    clipboard.setPrimaryClip(
                                                        ClipData.newPlainText("ClassTrackToken", token)
                                                    )
                                                    copiedActionKey = key
                                                    onShowMessage("已复制分享口令")
                                                }
                                            }
                                        }
                                    )
                                    .background(slotBg)
                                    .padding(horizontal = 4.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = isCopied,
                                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                                    label = "ImportToolSlotLabel_$key"
                                ) { copied ->
                                    Text(
                                        text = if (copied) copiedLabel else defaultLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (copied) FontWeight.Bold else FontWeight.Medium,
                                        color = slotTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { showManualPasteBox = !showManualPasteBox },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (showManualPasteBox) "收起文本粘贴框" else "手动粘贴课表文本 / 口令",
                                fontSize = 11.sp
                            )
                            AnimatedChevronIcon(
                                expanded = showManualPasteBox,
                                tint = colorScheme.primary,
                                size = 12.dp,
                                strokeWidth = 1.6.dp
                            )
                        }
                    }

                    TextButton(
                        onClick = { showClearConfirmDialog = true },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("清空当前课表", fontSize = 11.sp, color = colorScheme.secondary)
                    }
                }

                if (showClearConfirmDialog) {
                    ClassTrackModalDialog(
                        onDismissRequest = { showClearConfirmDialog = false },
                        title = {
                            Text(
                                text = "清空课表确认",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = "确定要清空本地所有已添加的课程吗？清空后课表将恢复为空白状态。",
                                color = visuals.mutedTextColor
                            )
                        },
                        confirmButton = {
                            Button(
                                shape = RoundedCornerShape(12.dp),
                                onClick = {
                                    showClearConfirmDialog = false
                                    onClearAllCourses()
                                    onShowMessage("已清空当前课表")
                                }
                            ) {
                                Text("确认清空", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showClearConfirmDialog = false }) {
                                Text("取消")
                            }
                        }
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showManualPasteBox,
                    enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(200)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = rawTextInput,
                            onValueChange = { rawTextInput = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = recessedFieldColors,
                            label = { Text("粘贴课表 JSON、分享口令或 CSV 文本") },
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { onImportRawText(rawTextInput) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("确认导入", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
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
private val SmallAlbumBadgeShape = RoundedCornerShape(6.dp)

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

@Composable
private fun GenreFilterBar(
    selectedGenre: MusicGenre,
    customCount: Int,
    onSelectGenre: (MusicGenre) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val horizontalState = rememberScrollState()
    val chipShape = RoundedCornerShape(999.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(horizontalState),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MusicGenre.entries.forEach { genre ->
            val isSelected = selectedGenre == genre
            val count = when (genre) {
                MusicGenre.ALL -> ArtistTheme.builtInThemes.size + customCount
                MusicGenre.CUSTOM -> customCount
                else -> ArtistTheme.builtInThemes.count { it.genre == genre }
            }
            val unselectedBg = if (visuals.isGlass) {
                visuals.glassPalette.recessedCore.copy(alpha = if (visuals.isDark) 0.56f else 0.68f)
            } else {
                visuals.recessedSurfaceColor(colorScheme)
            }
            val bg by animateColorAsState(
                targetValue = if (isSelected) colorScheme.primary else unselectedBg,
                animationSpec = tween(180),
                label = "GenreChipBg"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface,
                animationSpec = tween(180),
                label = "GenreChipContent"
            )

            Surface(
                modifier = Modifier.pressScaleClickable(
                    pressedScale = 0.94f,
                    clipShape = chipShape,
                    onClick = { onSelectGenre(genre) }
                ),
                shape = chipShape,
                color = bg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = genre.displayName,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor
                    )
                    Text(
                        text = "$count",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BuiltInAlbumThemeCard(
    theme: ArtistTheme,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val isTabActive = LocalIsTabActive.current
    val swatches = remember(theme) { themePreviewSwatches(theme) }
    val previewDots = remember(swatches) { swatches.drop(1) }
    val primarySwatch = swatches.getOrElse(1) { colorScheme.primary }
    val secondarySwatch = swatches.getOrElse(2) { colorScheme.secondary }

    val cardCorner by animateDpAsState(
        targetValue = if (visuals.isGlass) 16.dp else 12.dp,
        animationSpec = tween(200),
        label = "BuiltInThemeCardCorner"
    )
    val cardShape = remember(cardCorner) { RoundedCornerShape(cardCorner) }
    // 未选态采用真内凹 L1 基底且强制 0.dp 无硬框，仅选中项升阶浮起并亮主色折射边
    val classicSelectedBg = lerp(
        visuals.recessedSurfaceColor(colorScheme),
        colorScheme.surface,
        if (visuals.isDark) 0.55f else 0.78f
    )

    ClassTrackSubSurface(
        modifier = Modifier
            .fillMaxWidth()
            .pressScaleClickable(
                pressedScale = 0.98f,
                clipShape = cardShape,
                onClick = onSelect
            ),
        shape = cardShape,
        classicColor = if (isSelected) classicSelectedBg else Color.Unspecified,
        glassTintColor = if (isSelected) primarySwatch else Color.Unspecified,
        isHighlighted = isSelected,
        recessed = true
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                VinylRecordDisc(
                    primaryColor = primarySwatch,
                    secondaryColor = secondarySwatch,
                    size = 40.dp,
                    spinning = isSelected && isTabActive
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = SmallAlbumBadgeShape,
                            color = primarySwatch.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = theme.genre.displayName,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = primarySwatch,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                        Text(
                            text = "${theme.displayName} · ${theme.artistName}",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = theme.subtitle,
                        fontSize = 11.sp,
                        color = visuals.mutedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = isSelected,
                    enter = scaleIn(spring(dampingRatio = 0.65f, stiffness = 560f)) + fadeIn(tween(140)),
                    exit = scaleOut(tween(110)) + fadeOut(tween(100))
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.primary.copy(alpha = 0.16f),
                        modifier = Modifier.padding(end = 2.dp)
                    ) {
                        Text(
                            text = "✓",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                previewDots.forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomAlbumThemeCard(
    item: CustomThemeConfig,
    isSelected: Boolean,
    canDelete: Boolean,
    showManageActions: Boolean = true,
    onSelect: () -> Unit,
    onEdit: () -> Unit = {},
    onShare: () -> Unit = {},
    onDelete: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val isTabActive = LocalIsTabActive.current
    val primaryColor = remember(item.primaryHex) { parseHexColor(item.primaryHex, ZtmyPrimary) }
    val secondaryColor = remember(item.secondaryHex) { parseHexColor(item.secondaryHex, ZtmySecondary) }
    val tertiaryColor = remember(item.tertiaryHex) { parseHexColor(item.tertiaryHex, ZtmyTertiary) }
    val swatches = remember(primaryColor, secondaryColor, tertiaryColor) {
        listOf(primaryColor, secondaryColor, tertiaryColor)
    }

    val cardCorner by animateDpAsState(
        targetValue = if (visuals.isGlass) 16.dp else 12.dp,
        animationSpec = tween(200),
        label = "CustomThemeCardCorner"
    )
    val cardShape = remember(cardCorner) { RoundedCornerShape(cardCorner) }
    // 未选态强制 0.dp 无硬框，仅选中项升阶亮主色折射边
    val classicSelectedBg = lerp(
        visuals.recessedSurfaceColor(colorScheme),
        colorScheme.surface,
        if (visuals.isDark) 0.55f else 0.78f
    )

    ClassTrackSubSurface(
        modifier = Modifier
            .fillMaxWidth()
            .pressScaleClickable(
                pressedScale = 0.98f,
                clipShape = cardShape,
                onClick = onSelect
            ),
        shape = cardShape,
        classicColor = if (isSelected) classicSelectedBg else Color.Unspecified,
        glassTintColor = if (isSelected) primaryColor else Color.Unspecified,
        isHighlighted = isSelected,
        recessed = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    VinylRecordDisc(
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        size = 40.dp,
                        spinning = isSelected && isTabActive
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = SmallAlbumBadgeShape,
                                color = primaryColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "自定义",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                )
                            }
                            Text(
                                text = if (item.artistName.isNotBlank()) {
                                    "${item.themeName} · ${item.artistName}"
                                } else {
                                    item.themeName
                                },
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = item.subtitle.ifBlank {
                                "${if (item.isDark) "深色" else "浅色"} · 圆角 ${item.cardCornerDp}dp · ${item.fontStyle}"
                            },
                            fontSize = 11.sp,
                            color = visuals.mutedTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isSelected,
                        enter = scaleIn(spring(dampingRatio = 0.65f, stiffness = 560f)) + fadeIn(tween(140)),
                        exit = scaleOut(tween(110)) + fadeOut(tween(100))
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            modifier = Modifier.padding(end = 2.dp)
                        ) {
                            Text(
                                text = "✓",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    swatches.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        )
                    }
                }
            }

            if (showManageActions || canDelete) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showManageActions) {
                        TextButton(
                            onClick = onShare,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text("分享", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        TextButton(
                            onClick = onEdit,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text("编辑", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    if (canDelete) {
                        TextButton(
                            onClick = onDelete,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Text("删除", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 全局交互式「黑胶唱片柜」主题选择抽屉组件（ModalBottomSheet）：
 * 可从顶栏主题胶囊、课表底部歌词条、或主题工作台唱机卡片随时呼出，
 * 支持按「全部 / 华语 / 欧美 / K-Pop / 日音 / 自定义」流派筛选并一键换碟。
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
    val activeArtist = if (currentTheme == ArtistTheme.CUSTOM_JSON) {
        customThemeConfig.artistName.ifBlank { "Custom Studio" }
    } else {
        currentTheme.artistName
    }
    val activeSubtitle = if (currentTheme == ArtistTheme.CUSTOM_JSON) {
        customThemeConfig.subtitle.ifBlank { "自定义配色方案" }
    } else {
        currentTheme.subtitle
    }
    val activeThemeKey = if (currentTheme == ArtistTheme.CUSTOM_JSON) {
        "custom_${customThemeConfig.id}"
    } else {
        currentTheme.name
    }
    val discPulse = remember { Animatable(1f) }
    var lastPulsedKey by remember { mutableStateOf(activeThemeKey) }
    LaunchedEffect(activeThemeKey) {
        if (lastPulsedKey != activeThemeKey) {
            lastPulsedKey = activeThemeKey
            discPulse.snapTo(0.92f)
            discPulse.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 460f)
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = visuals.scrimColor,
        contentWindowInsets = { WindowInsets(0) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        // 统一 L4 厚玻璃无缝底抽壳体：(28.dp, 28.dp, 0.dp, 0.dp) 非对称圆角 + 内置拖动手柄与导航栏安全区
        ClassTrackModalSheetSurface(showDragHandle = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. 顶部正在播放的黑胶唱盘状态横幅（升阶为 L2_HERO 且关闭外投影避免抽屉内双层影）
                ClassTrackCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    level = SurfaceLevel.L2_HERO,
                    tintColor = MaterialTheme.colorScheme.primary,
                    shadowEnabled = false
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        VinylRecordDisc(
                            primaryColor = MaterialTheme.colorScheme.primary,
                            secondaryColor = MaterialTheme.colorScheme.secondary,
                            size = 54.dp,
                            spinning = true,
                            modifier = Modifier.graphicsLayer {
                                scaleX = discPulse.value
                                scaleY = discPulse.value
                            }
                        )

                        AnimatedContent(
                            targetState = Triple(
                                "当前使用 · ${currentTheme.genre.displayName}",
                                "$activeTitle · $activeArtist",
                                activeSubtitle
                            ),
                            transitionSpec = {
                                (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 4 }) togetherWith
                                    (fadeOut(tween(110)) + slideOutVertically(tween(140)) { -it / 4 })
                            },
                            modifier = Modifier.weight(1f),
                            label = "CabinetHeaderMeta"
                        ) { (genreTag, titleLine, subtitleLine) ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = genreTag,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = titleLine,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subtitleLine,
                                    fontSize = 11.sp,
                                    color = visuals.mutedTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 2. 流派分类导航胶囊栏（全部 / 华语 / 欧美 / K-Pop / 日音 / 自定义）
                GenreFilterBar(
                    selectedGenre = selectedGenre,
                    customCount = customThemes.size,
                    onSelectGenre = { selectedGenre = it }
                )

                // 3. 唱片列表滚动区（严守固定视口高度 + 独立滚动状态 + 随流派方向水平滑切）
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
                    val isEmptyList = genreBuiltIn.isEmpty() && (!showCustom || customThemes.isEmpty())

                    if (isEmptyList) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "暂无自定义主题，点击下方「AI 定制 / 导入主题」即可创建",
                                fontSize = 12.sp,
                                color = visuals.mutedTextColor
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(genreScrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            genreBuiltIn.forEach { theme ->
                                BuiltInAlbumThemeCard(
                                    theme = theme,
                                    isSelected = currentTheme == theme,
                                    onSelect = { onSelectTheme(theme) }
                                )
                            }

                            if (showCustom && customThemes.isNotEmpty()) {
                                if (genreBuiltIn.isNotEmpty()) {
                                    Text(
                                        text = "我的自定义主题",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = visuals.mutedTextColor,
                                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                                    )
                                }
                                customThemes.forEach { item ->
                                    val isSelected = currentTheme == ArtistTheme.CUSTOM_JSON && customThemeConfig.id == item.id
                                    val canDelete = customThemes.size > 1 || item.id != DataRepository.SAMPLE_CUSTOM_THEME_ID
                                    BuiltInOrCustomQuickRow(
                                        item = item,
                                        isSelected = isSelected,
                                        canDelete = canDelete,
                                        onSelect = { onSelectCustomTheme(item.id) },
                                        onDelete = { onDeleteCustomTheme(item.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. 底部操作栏：次级 L1 微凹胶囊 + 主色完成按钮（带完整下滑收起动画）
                val actionBtnShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClassTrackSubSurface(
                        shape = actionBtnShape,
                        recessed = true,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(40.dp)
                            .pressScaleClickable(
                                pressedScale = 0.96f,
                                clipShape = actionBtnShape,
                                onClick = { dismissWithAnimation(onNavigateToThemeStudio) }
                            )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "AI 定制 / 导入主题",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Button(
                        onClick = { dismissWithAnimation {} },
                        shape = actionBtnShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(40.dp)
                    ) {
                        Text("完成", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BuiltInOrCustomQuickRow(
    item: CustomThemeConfig,
    isSelected: Boolean,
    canDelete: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    CustomAlbumThemeCard(
        item = item,
        isSelected = isSelected,
        canDelete = canDelete,
        showManageActions = false,
        onSelect = onSelect,
        onDelete = onDelete
    )
}

private val QuickStyleSuggestions = listOf(
    "坂本龙一 · 极简黑白",
    "夏日海盐 · 清爽浅蓝",
    "抹茶奶油 · 护眼浅绿",
    "王家卫 · 复古霓虹",
    "落日胶片 · 温暖赤陶",
    "星夜薰衣草 · 柔和深紫"
)

@Composable
fun ThemeStudioSection(
    currentTheme: ArtistTheme,
    uiStyle: UiStyle = UiStyle.CLASSIC,
    customThemeConfig: CustomThemeConfig,
    customThemes: List<CustomThemeConfig>,
    onSelectTheme: (ArtistTheme) -> Unit,
    onSelectUiStyle: (UiStyle) -> Unit = {},
    onSelectCustomTheme: (String) -> Unit,
    onDeleteCustomTheme: (String) -> Unit,
    onUpdateCustomTheme: (CustomThemeConfig) -> Unit = {},
    onExportCustomThemeToken: (CustomThemeConfig) -> String = { CourseImporter.exportThemeShareToken(it) },
    onImportThemeJson: (String) -> Boolean,
    onBuildDeepSeekThemePrompt: (String) -> String,
    onOpenThemeCabinet: () -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val isTabActive = LocalIsTabActive.current
    val context = LocalContext.current
    val glassBlendState = animateFloatAsState(
        targetValue = if (visuals.isGlass) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "ThemeStudioGlassBlend"
    )
    val recessedFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = visuals.recessedSurfaceColor(colorScheme).copy(alpha = if (visuals.isGlass) 0.50f else 0.62f),
        unfocusedContainerColor = visuals.recessedSurfaceColor(colorScheme).copy(alpha = if (visuals.isGlass) 0.36f else 0.48f),
        unfocusedBorderColor = visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.36f else 0.42f),
        focusedBorderColor = colorScheme.primary
    )
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    var selectedGenre by remember { mutableStateOf(MusicGenre.ALL) }
    var aiStyleInput by remember { mutableStateOf("") }
    var showStyleRequiredHint by remember { mutableStateOf(false) }
    var hasCopiedPrompt by remember { mutableStateOf(false) }
    var themeJsonInput by remember { mutableStateOf("") }
    var showAdvancedImport by remember { mutableStateOf(false) }
    var editingCustomTheme by remember { mutableStateOf<CustomThemeConfig?>(null) }

    val styleShakeX = remember { Animatable(0f) }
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
                    onImportThemeJson(content)
                } else {
                    onShowMessage("所选文件为空")
                }
            }.onFailure {
                onShowMessage("读取文件失败")
            }
        }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ====================================================================
        // 1. 当前使用主题概览卡（升阶为 L2_HERO，黑胶唱盘消费 LocalIsTabActive 杜绝后台空转）
        // ====================================================================
        ClassTrackCard(
            modifier = Modifier.fillMaxWidth(),
            level = SurfaceLevel.L2_HERO,
            tintColor = colorScheme.primary
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        VinylRecordDisc(
                            primaryColor = colorScheme.primary,
                            secondaryColor = colorScheme.secondary,
                            size = 52.dp,
                            spinning = isTabActive,
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = studioDiscPulse.value
                                    scaleY = studioDiscPulse.value
                                }
                                .pressScaleClickable(
                                    pressedScale = 0.92f,
                                    clipShape = CircleShape,
                                    onClick = onOpenThemeCabinet
                                )
                        )

                        AnimatedContent(
                            targetState = Triple(
                                "当前使用主题 · ${currentTheme.genre.displayName}",
                                "${visuals.themeDisplayName} · ${visuals.artistDisplayName}",
                                "共收录 ${ArtistTheme.builtInThemes.size} 套内置主题与 ${customThemes.size} 套自定义主题"
                            ),
                            transitionSpec = {
                                (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 4 }) togetherWith
                                    (fadeOut(tween(110)) + slideOutVertically(tween(140)) { -it / 4 })
                            },
                            label = "StudioOverviewMeta"
                        ) { (genreLine, nameLine, countLine) ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = genreLine,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.primary
                                )
                                Text(
                                    text = nameLine,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = countLine,
                                    fontSize = 11.sp,
                                    color = visuals.mutedTextColor
                                )
                            }
                        }
                    }
                }

                val browseBtnShape = RoundedCornerShape(12.dp)
                Button(
                    onClick = onOpenThemeCabinet,
                    shape = browseBtnShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassElevationShadow(
                            shape = browseBtnShape,
                            palette = visuals.glassPalette,
                            level = SurfaceLevel.L3_SUBTLE_FLOAT,
                            glassBlendProvider = { glassBlendState.value },
                            classicShadowAlpha = if (visuals.isDark) 0.22f else 0.10f,
                            shadowTintColor = colorScheme.primary
                        )
                ) {
                    Text(
                        text = "浏览全部主题 · 按风格筛选 ▾",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ====================================================================
        // 2. 界面风格（经典纯净 / 液态玻璃）
        // ====================================================================
        ClassTrackCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "界面风格",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "选择纯净实色卡片或半透磨砂材质",
                        fontSize = 11.5.sp,
                        color = visuals.mutedTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UiStyleOptionCard(
                        style = UiStyle.CLASSIC,
                        isSelected = uiStyle == UiStyle.CLASSIC,
                        badgeText = "纯色卡片",
                        title = "经典纯净",
                        description = "清晰网格 · 高对比度",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { onSelectUiStyle(UiStyle.CLASSIC) }
                    )

                    UiStyleOptionCard(
                        style = UiStyle.GLASS,
                        isSelected = uiStyle == UiStyle.GLASS,
                        badgeText = "磨砂半透",
                        title = "液态玻璃",
                        description = "弥散极光 · 通透磨砂",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = { onSelectUiStyle(UiStyle.GLASS) }
                    )
                }
            }
        }

        // ====================================================================
        // 3. AI 定制专属主题（两步无硬框 L1 内凹槽 + 必填灵感校验 + 无框灵感标签）
        // ====================================================================
        ClassTrackCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "AI 定制专属主题",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "两步生成配色与歌词，支持 DeepSeek、豆包、Kimi 等任意 AI 助手",
                        fontSize = 11.5.sp,
                        color = visuals.mutedTextColor
                    )
                }

                // 第一步：无外框 L1 内凹槽，仅校验报错时通过 isError 亮起语义折射边
                val styleErrorActive = showStyleRequiredHint && aiStyleInput.isBlank()
                ClassTrackSubSurface(
                    shape = RoundedCornerShape(14.dp),
                    recessed = true,
                    isError = styleErrorActive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationX = styleShakeX.value }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colorScheme.primary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "第一步 · 必填",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "写下你想要的主题灵感",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                        }

                        OutlinedTextField(
                            value = aiStyleInput,
                            onValueChange = {
                                aiStyleInput = it
                                if (it.isNotBlank()) {
                                    showStyleRequiredHint = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = recessedFieldColors,
                            isError = styleErrorActive,
                            label = { Text("输入歌手、作品或想要的色调（必填）", fontSize = 12.sp) },
                            placeholder = { Text("例如：坂本龙一极简黑白 / 夏日海盐浅蓝", fontSize = 11.5.sp) }
                        )

                        // 点选即填的灵感标签（未选态强制去硬框，依靠槽内提亮微芯片区分）
                        val suggestionShape = RoundedCornerShape(8.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            QuickStyleSuggestions.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowItems.forEach { preset ->
                                        val isPicked = aiStyleInput.trim() == preset
                                        val unselectedChipBg = if (visuals.isDark) {
                                            colorScheme.surface.copy(alpha = if (visuals.isGlass) 0.68f else 0.88f)
                                        } else {
                                            Color.White.copy(alpha = if (visuals.isGlass) 0.76f else 0.92f)
                                        }
                                        val chipBg by animateColorAsState(
                                            targetValue = if (isPicked) {
                                                colorScheme.primary.copy(alpha = if (visuals.isDark) 0.22f else 0.14f)
                                            } else {
                                                unselectedChipBg
                                            },
                                            animationSpec = tween(180),
                                            label = "StyleChipBg"
                                        )
                                        val chipTextColor by animateColorAsState(
                                            targetValue = if (isPicked) colorScheme.primary else colorScheme.onSurface,
                                            animationSpec = tween(180),
                                            label = "StyleChipText"
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .pressScaleClickable(
                                                    pressedScale = 0.94f,
                                                    clipShape = suggestionShape,
                                                    onClick = {
                                                        aiStyleInput = preset
                                                        showStyleRequiredHint = false
                                                    }
                                                ),
                                            shape = suggestionShape,
                                            color = chipBg,
                                            border = if (isPicked) {
                                                BorderStroke(1.1.dp, colorScheme.primary)
                                            } else {
                                                null
                                            }
                                        ) {
                                            Text(
                                                text = preset.substringBefore(" · "),
                                                fontSize = 10.5.sp,
                                                fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                                                color = chipTextColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val trimmedStyle = aiStyleInput.trim()
                        val helperTextColor by animateColorAsState(
                            targetValue = when {
                                trimmedStyle.isNotBlank() -> colorScheme.primary
                                showStyleRequiredHint -> colorScheme.error
                                else -> visuals.mutedTextColor
                            },
                            animationSpec = tween(200),
                            label = "AiHelperTextColor"
                        )
                        val helperMessage = when {
                            trimmedStyle.isNotBlank() ->
                                "已写入「$trimmedStyle」，复制后直接发给 AI 即可，不用翻找改字。"
                            showStyleRequiredHint ->
                                "请先输入一句话风格要求，或直接点击上方灵感标签后再复制。"
                            else ->
                                "填好或点选上方灵感后，系统会自动写进提示词里，发给 AI 时无需手动修改。"
                        }
                        AnimatedContent(
                            targetState = helperMessage,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(110)) },
                            label = "AiHelperText"
                        ) { msg ->
                            Text(
                                text = msg,
                                fontSize = 11.sp,
                                color = helperTextColor
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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
                                    onShowMessage("请先输入主题灵感，或点选上方风格标签")
                                    null
                                } else {
                                    onBuildDeepSeekThemePrompt(style)
                                }
                            }

                            val stepBtnShape = RoundedCornerShape(12.dp)
                            Button(
                                onClick = {
                                    val promptText = generatePromptOrWarn() ?: return@Button
                                    val clipboard =
                                        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(
                                        ClipData.newPlainText("ClassTrackThemePrompt", promptText)
                                    )
                                    hasCopiedPrompt = true
                                    onShowMessage("已复制提示词，请打开 AI 助手直接粘贴发送")
                                },
                                shape = stepBtnShape,
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(40.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                AnimatedContent(
                                    targetState = hasCopiedPrompt,
                                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                                    label = "CopyPromptBtnLabel"
                                ) { copied ->
                                    Text(
                                        text = if (copied) "✓ 再次复制提示词" else "复制完整提示词",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // 第一步次按钮：无硬框微抬升填充按钮，与槽内凹底形成清晰对比
                            val secondaryBtnBg = if (visuals.isDark) {
                                colorScheme.surface.copy(alpha = if (visuals.isGlass) 0.72f else 0.90f)
                            } else {
                                Color.White.copy(alpha = if (visuals.isGlass) 0.80f else 0.94f)
                            }
                            Surface(
                                shape = stepBtnShape,
                                color = secondaryBtnBg,
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(40.dp)
                                    .pressScaleClickable(
                                        pressedScale = 0.96f,
                                        clipShape = stepBtnShape,
                                        onClick = {
                                            val promptText = generatePromptOrWarn() ?: return@pressScaleClickable
                                            hasCopiedPrompt = true
                                            shareThemePromptAsPlainText(
                                                context = context,
                                                promptText = promptText,
                                                onShowMessage = onShowMessage
                                            )
                                        }
                                    )
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "复制并打开 AI",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // 第二步：无硬框 L1 内凹槽，仅复制提示词就绪后通过 isHighlighted 亮起主色折射边
                ClassTrackSubSurface(
                    shape = RoundedCornerShape(14.dp),
                    recessed = true,
                    isHighlighted = hasCopiedPrompt,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colorScheme.primary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "第二步",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "复制 AI 回复后一键导入",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "收到 AI 生成的配色代码后，整段复制即可（也支持直接粘贴好友分享的主题口令）：",
                            fontSize = 11.sp,
                            color = visuals.mutedTextColor
                        )

                        val importClipboardTheme: () -> Unit = {
                            val clipboard =
                                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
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
                                }
                            } else {
                                onShowMessage("剪贴板为空，请先复制 AI 回复或主题口令")
                            }
                        }

                        val idleImportBg = if (visuals.isDark) {
                            colorScheme.surface.copy(alpha = if (visuals.isGlass) 0.72f else 0.90f)
                        } else {
                            Color.White.copy(alpha = if (visuals.isGlass) 0.80f else 0.94f)
                        }
                        val importBtnBg by animateColorAsState(
                            targetValue = if (hasCopiedPrompt) colorScheme.primary else idleImportBg,
                            animationSpec = tween(240),
                            label = "Step2ImportBtnBg"
                        )
                        val importBtnContent by animateColorAsState(
                            targetValue = if (hasCopiedPrompt) colorScheme.onPrimary else colorScheme.primary,
                            animationSpec = tween(240),
                            label = "Step2ImportBtnContent"
                        )

                        Button(
                            onClick = importClipboardTheme,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = importBtnBg,
                                contentColor = importBtnContent
                            )
                        ) {
                            Text(
                                text = "从剪贴板导入主题",
                                fontSize = 12.5.sp,
                                fontWeight = if (hasCopiedPrompt) FontWeight.Bold else FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    if (!showAdvancedImport && themeJsonInput.isBlank()) {
                                        themeJsonInput = CourseImporter.buildEmptyThemeTemplateJson()
                                    }
                                    showAdvancedImport = !showAdvancedImport
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (showAdvancedImport) "收起更多导入方式" else "更多导入方式（手动粘贴 / 选文件）",
                                        fontSize = 11.sp
                                    )
                                    AnimatedChevronIcon(
                                        expanded = showAdvancedImport,
                                        tint = colorScheme.primary,
                                        size = 12.dp,
                                        strokeWidth = 1.6.dp
                                    )
                                }
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = showAdvancedImport,
                            enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(200)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = themeJsonInput,
                                    onValueChange = { themeJsonInput = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(130.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = recessedFieldColors,
                                    label = { Text("粘贴主题 JSON 或主题口令") },
                                    textStyle = MaterialTheme.typography.bodyMedium
                                )
                                val advBtnShape = RoundedCornerShape(12.dp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = advBtnShape,
                                        color = idleImportBg,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .pressScaleClickable(
                                                pressedScale = 0.96f,
                                                clipShape = advBtnShape,
                                                onClick = { themeFilePickerLauncher.launch(arrayOf("*/*")) }
                                            )
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "选择 JSON 文件",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            if (themeJsonInput.isBlank()) {
                                                onShowMessage("请先输入主题 JSON 或口令")
                                            } else {
                                                onImportThemeJson(themeJsonInput)
                                            }
                                        },
                                        shape = advBtnShape,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                    ) {
                                        Text("应用主题", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ====================================================================
        // 4. 全部主题库（支持按流派筛选 + 管理自定义主题，卡片未选态 0.dp 无硬框）
        // ====================================================================
        ClassTrackCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "全部主题",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "共 ${ArtistTheme.builtInThemes.size + customThemes.size} 套",
                        fontSize = 11.sp,
                        color = visuals.mutedTextColor
                    )
                }

                GenreFilterBar(
                    selectedGenre = selectedGenre,
                    customCount = customThemes.size,
                    onSelectGenre = { selectedGenre = it }
                )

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

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        genreBuiltIn.forEach { theme ->
                            BuiltInAlbumThemeCard(
                                theme = theme,
                                isSelected = currentTheme == theme,
                                onSelect = { onSelectTheme(theme) }
                            )
                        }

                        if (showCustom && customThemes.isNotEmpty()) {
                            Text(
                                text = "我的自定义主题",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            customThemes.forEach { item ->
                                val isSelected = currentTheme == ArtistTheme.CUSTOM_JSON && customThemeConfig.id == item.id
                                val canDelete = customThemes.size > 1 || item.id != DataRepository.SAMPLE_CUSTOM_THEME_ID
                                CustomAlbumThemeCard(
                                    item = item,
                                    isSelected = isSelected,
                                    canDelete = canDelete,
                                    showManageActions = true,
                                    onSelect = { onSelectCustomTheme(item.id) },
                                    onEdit = { editingCustomTheme = item },
                                    onShare = {
                                        val token = onExportCustomThemeToken(item)
                                        val clipboard =
                                            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("ClassTrackThemeToken", token))
                                        onShowMessage("已复制「${item.themeName}」主题口令，发给好友即可导入")
                                    },
                                    onDelete = { onDeleteCustomTheme(item.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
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
    var fontStyle by remember(initialConfig) { mutableStateOf(initialConfig.fontStyle.ifBlank { "SANS" }) }
    var cardCornerDp by remember(initialConfig) { mutableStateOf(initialConfig.cardCornerDp) }
    var primaryHexInput by remember(initialConfig) { mutableStateOf(initialConfig.primaryHex) }

    val firstLyric = initialConfig.customLyrics.firstOrNull()
    var lyricLine by remember(initialConfig) { mutableStateOf(firstLyric?.japaneseLyric.orEmpty()) }
    var lyricSub by remember(initialConfig) { mutableStateOf(firstLyric?.chineseTranslation.orEmpty()) }

    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val dialogFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = visuals.recessedSurfaceColor(colorScheme).copy(alpha = if (visuals.isGlass) 0.50f else 0.62f),
        unfocusedContainerColor = visuals.recessedSurfaceColor(colorScheme).copy(alpha = if (visuals.isGlass) 0.36f else 0.48f),
        unfocusedBorderColor = visuals.cardBorderColor.copy(alpha = if (visuals.isDark) 0.36f else 0.42f),
        focusedBorderColor = colorScheme.primary
    )

    val previewPrimary by animateColorAsState(
        targetValue = parseHexColor(primaryHexInput, ZtmyPrimary),
        animationSpec = tween(220),
        label = "CustomPreviewPrimary"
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

    ClassTrackModalDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "微调自定义主题",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 实时动态预览卡片（明暗、主色、圆角与短句联动）
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(previewCorner),
                    color = previewSurface,
                    border = BorderStroke(1.dp, previewPrimary.copy(alpha = 0.45f))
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
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(previewSurface)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = themeName.trim().ifBlank { initialConfig.themeName },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = previewText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = lyricLine.trim().ifBlank { "${if (isDark) "深色夜景" else "浅色明亮"} · 圆角 ${cardCornerDp}dp · $fontStyle" },
                                fontSize = 10.5.sp,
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
                    label = { Text("主题名称") }
                )

                OutlinedTextField(
                    value = artistName,
                    onValueChange = { artistName = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors,
                    label = { Text("署名 / 来源（选填）") }
                )

                Text(
                    text = "背景明暗（切换后自动适配文字对比度）",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = visuals.mutedTextColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioDialogCapsuleChip(
                        label = "深色夜景",
                        selected = isDark,
                        onClick = { isDark = true },
                        modifier = Modifier.weight(1f)
                    )
                    StudioDialogCapsuleChip(
                        label = "浅色明亮",
                        selected = !isDark,
                        onClick = { isDark = false },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "字体与卡片圆角",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = visuals.mutedTextColor
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("SANS" to "无衬线", "SERIF" to "衬线", "MONO" to "等宽").forEach { (code, label) ->
                        StudioDialogCapsuleChip(
                            label = label,
                            selected = fontStyle.uppercase() == code,
                            onClick = { fontStyle = code },
                            fontSize = 11.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(8, 12, 16, 20).forEach { corner ->
                        StudioDialogCapsuleChip(
                            label = "${corner}dp",
                            selected = cardCornerDp == corner,
                            onClick = { cardCornerDp = corner },
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "主强调色",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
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
                            targetValue = if (picked) colorScheme.onSurface else Color.White.copy(alpha = 0.6f),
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
                                    .size(21.dp)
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
                    label = { Text("主色 Hex 值（如 #38BDF8）") }
                )

                OutlinedTextField(
                    value = lyricLine,
                    onValueChange = { lyricLine = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors,
                    label = { Text("首页展示短句") }
                )

                OutlinedTextField(
                    value = lyricSub,
                    onValueChange = { lyricSub = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = dialogFieldColors,
                    label = { Text("短句副文案 / 出处（选填）") }
                )
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(12.dp),
                onClick = {
                    val normalizedPrimary = ThemePaletteGenerator.normalizeHexOrNull(primaryHexInput)
                        ?: initialConfig.primaryHex
                    val colorsChanged = isDark != initialConfig.isDark ||
                        !normalizedPrimary.equals(initialConfig.primaryHex, ignoreCase = true)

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
                        cardCornerDp = cardCornerDp,
                        primaryHex = normalizedPrimary,
                        customLyrics = nextLyrics
                    )
                    val finalConfig = ThemePaletteGenerator.recomputeFromEditedCore(
                        base = draft,
                        recomputeColors = colorsChanged
                    )
                    onSave(finalConfig)
                }
            ) {
                Text("保存修改", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/**
 * 弹窗内 L1 无硬框轻胶囊选项（替代原生带灰框的 FilterChip，全面适配经典/液态玻璃双模式）
 */
@Composable
private fun StudioDialogCapsuleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 12.sp
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val pillShape = RoundedCornerShape(999.dp)
    val unselectedBg = if (visuals.isGlass) {
        visuals.glassPalette.recessedCore.copy(alpha = if (visuals.isDark) 0.56f else 0.66f)
    } else {
        visuals.recessedSurfaceColor(colorScheme)
    }
    val bgColor by animateColorAsState(
        targetValue = if (selected) colorScheme.primary else unselectedBg,
        animationSpec = tween(180),
        label = "StudioDialogPillBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
        animationSpec = tween(180),
        label = "StudioDialogPillText"
    )

    Box(
        modifier = modifier
            .pressScaleClickable(
                pressedScale = 0.94f,
                clipShape = pillShape,
                onClick = onClick
            )
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun UiStyleOptionCard(
    style: UiStyle,
    isSelected: Boolean,
    badgeText: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val visuals = LocalClassTrackVisuals.current
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 600f),
        label = "UiStyleCardScale"
    )

    val accentColor = colorScheme.primary
    val cardShape = RoundedCornerShape(14.dp)
    val badgeColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else visuals.mutedTextColor,
        animationSpec = tween(180),
        label = "UiStyleBadgeColor"
    )
    val radioBorderColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else visuals.mutedTextColor.copy(alpha = 0.5f),
        animationSpec = tween(180),
        label = "UiStyleRadioBorder"
    )
    // 统一基于 ClassTrackSubSurface 渲染：未选态 0.dp 无硬框，选中态平滑浮起并点亮主色折射边
    val classicSelectedBg = lerp(
        visuals.recessedSurfaceColor(colorScheme),
        colorScheme.surface,
        if (visuals.isDark) 0.55f else 0.78f
    )

    ClassTrackSubSurface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = cardShape,
        classicColor = if (isSelected) classicSelectedBg else Color.Unspecified,
        glassTintColor = if (isSelected) accentColor else Color.Unspecified,
        isHighlighted = isSelected,
        recessed = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = badgeText,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    color = badgeColor
                )

                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .border(
                            width = 1.2.dp,
                            color = radioBorderColor,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isSelected,
                        enter = scaleIn(spring(dampingRatio = 0.65f, stiffness = 580f)) + fadeIn(tween(120)),
                        exit = scaleOut(tween(110)) + fadeOut(tween(100))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                    }
                }
            }

            // 双层小卡叠放微缩示意图（经典呈清晰方格排布，玻璃呈半透叠层 + 镜面白边）
            if (style == UiStyle.CLASSIC) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(colorScheme.surface)
                            .border(
                                width = 0.6.dp,
                                color = visuals.cardBorderColor.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(accentColor.copy(alpha = 0.78f))
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                ) {
                    // 底层柔焦极光斑块
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(34.dp)
                            .height(13.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = 0.55f),
                                        colorScheme.secondary.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                    // 顶层半透磨砂叠卡 + 菲涅尔高光细边
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.76f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (visuals.isDark) 0.22f else 0.85f),
                                        accentColor.copy(alpha = if (visuals.isDark) 0.16f else 0.14f)
                                    )
                                )
                            )
                            .border(
                                width = 0.7.dp,
                                color = Color.White.copy(alpha = if (visuals.isDark) 0.36f else 0.90f),
                                shape = RoundedCornerShape(6.dp)
                            )
                    )
                }
            }

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1
            )

            Text(
                text = description,
                fontSize = 10.5.sp,
                color = visuals.mutedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
