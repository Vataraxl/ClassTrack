package com.classtrack.app.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/**
 * GitHub Release 远端版本信息模型
 */
data class AppReleaseInfo(
    val tagName: String,
    val normalizedVersion: String,
    val title: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long,
    val publishedAt: String
)

/**
 * 应用内检查更新与方案 2B 下载安装全流程状态机
 */
sealed interface AppUpdateState {
    data object Idle : AppUpdateState
    data object Checking : AppUpdateState
    data class UpToDate(
        val checkedVersion: String,
        val checkedAtMillis: Long
    ) : AppUpdateState

    data class UpdateAvailable(
        val release: AppReleaseInfo
    ) : AppUpdateState

    data class Downloading(
        val release: AppReleaseInfo,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : AppUpdateState

    data class InstallPermissionRequired(
        val release: AppReleaseInfo,
        val apkFile: File
    ) : AppUpdateState

    data class ReadyToInstall(
        val release: AppReleaseInfo,
        val apkFile: File
    ) : AppUpdateState

    data class Error(
        val message: String,
        val fallbackUrl: String = AppUpdateManager.RELEASES_PAGE_URL
    ) : AppUpdateState
}

/**
 * 课轨应用内检查更新与下载安装引擎（方案 2B）：
 * - 对接 GitHub Releases API 拉取最新正式版本；
 * - 支持多跳重定向安全下载至私有缓存 `updates/`；
 * - 下载完成后校验未知来源安装权限并通过 FileProvider 拉起系统包安装器。
 */
object AppUpdateManager {

    const val GITHUB_OWNER = "Vataraxl"
    const val GITHUB_REPO = "ClassTrack"
    const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
    const val RELEASES_PAGE_URL =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases"
    const val WEBSITE_URL =
        "https://$GITHUB_OWNER.github.io/$GITHUB_REPO/"
    const val REPO_URL =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO"
    const val ISSUES_URL =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/issues"

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * 读取当前已安装应用的 (versionName, versionCode)
     */
    fun readInstalledVersionInfo(context: Context): Pair<String, Long> = runCatching {
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        val name = info.versionName.orEmpty().ifBlank { "1.0.0" }
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
        name to code
    }.getOrDefault("1.0.0" to 1L)

    /**
     * 规范化版本号（去除前导 `v` / `V` 与空白）
     */
    internal fun normalizeVersionString(raw: String): String {
        return raw.trim().removePrefix("v").removePrefix("V").trim()
    }

    /**
     * 标准语义化版本号大小比较：
     * - 返回 > 0 表示 remote > local
     * - 返回 0 表示版本一致
     * - 返回 < 0 表示 remote < local
     */
    internal fun compareSemanticVersions(remote: String, local: String): Int {
        val cleanRemote = normalizeVersionString(remote)
        val cleanLocal = normalizeVersionString(local)

        val remoteParts = cleanRemote.split("-", limit = 2)
        val localParts = cleanLocal.split("-", limit = 2)

        val remoteNums = parseNumericSegments(remoteParts[0])
        val localNums = parseNumericSegments(localParts[0])
        val maxLen = maxOf(remoteNums.size, localNums.size)

        for (i in 0 until maxLen) {
            val r = remoteNums.getOrElse(i) { 0 }
            val l = localNums.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }

        // 数字段相同时，无预发布后缀的正式版高于带预发布后缀的测试版
        val rPre = remoteParts.getOrNull(1)
        val lPre = localParts.getOrNull(1)
        return when {
            rPre == null && lPre != null -> 1
            rPre != null && lPre == null -> -1
            rPre != null && lPre != null -> rPre.compareTo(lPre)
            else -> 0
        }
    }

    private fun parseNumericSegments(coreVersion: String): List<Int> {
        if (coreVersion.isBlank()) return listOf(0)
        return coreVersion.split(".").map { seg ->
            val digits = seg.takeWhile { it.isDigit() }
            digits.toIntOrNull() ?: 0
        }
    }

    /**
     * 解析 GitHub `/releases/latest` 返回 JSON
     */
    internal fun parseLatestReleaseJson(rawJson: String): AppReleaseInfo? {
        val root = runCatching {
            jsonParser.parseToJsonElement(rawJson).jsonObject
        }.getOrNull() ?: return null

        val tagName = root["tag_name"]?.jsonPrimitive?.content.orEmpty().trim()
        if (tagName.isBlank()) return null

        val normalizedVersion = normalizeVersionString(tagName)
        val title = root["name"]?.jsonPrimitive?.content.orEmpty().trim().ifBlank { "v$normalizedVersion" }
        val releaseNotes = root["body"]?.jsonPrimitive?.content.orEmpty().trim()
        val htmlUrl = root["html_url"]?.jsonPrimitive?.content.orEmpty().trim().ifBlank { RELEASES_PAGE_URL }
        val publishedAt = root["published_at"]?.jsonPrimitive?.content.orEmpty().trim()

        val assets = runCatching { root["assets"]?.jsonArray }.getOrNull()
        val apkAsset = assets
            ?.mapNotNull { elem -> runCatching { elem.jsonObject }.getOrNull() }
            ?.firstOrNull { obj ->
                val name = obj["name"]?.jsonPrimitive?.content.orEmpty()
                name.endsWith(".apk", ignoreCase = true)
            }

        val downloadUrl = apkAsset?.get("browser_download_url")?.jsonPrimitive?.content?.trim()
            ?.takeIf { it.isNotBlank() }
        val apkName = apkAsset?.get("name")?.jsonPrimitive?.content?.trim()
            ?.takeIf { it.isNotBlank() }
        val apkSize = apkAsset?.get("size")?.jsonPrimitive?.longOrNull ?: -1L

        return AppReleaseInfo(
            tagName = tagName,
            normalizedVersion = normalizedVersion,
            title = title,
            releaseNotes = releaseNotes,
            htmlUrl = htmlUrl,
            apkDownloadUrl = downloadUrl,
            apkFileName = apkName,
            apkSizeBytes = apkSize,
            publishedAt = publishedAt
        )
    }

    /**
     * 将字节数格式化为易读体积文本
     */
    internal fun formatByteSize(bytes: Long): String {
        if (bytes <= 0L) return "未知大小"
        val kb = bytes / 1024.0
        if (kb < 1024.0) {
            return String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
        }
        val mb = kb / 1024.0
        return String.format(Locale.US, "%.1f MB", mb)
    }

    /**
     * 拉取 GitHub 最新正式版本信息
     */
    suspend fun fetchLatestRelease(currentVersionName: String): Result<AppReleaseInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = openConnectionFollowingRedirects(
                targetUrl = LATEST_RELEASE_API_URL,
                userAgent = "ClassTrack-Android/$currentVersionName",
                accept = "application/vnd.github+json"
            )
            try {
                val code = conn.responseCode
                if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 429) {
                    throw IllegalStateException("GitHub 请求频率受限，请稍后再试或前往 Releases 页面查看")
                }
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    throw IllegalStateException("暂未发现可检测的线上 Release 版本")
                }
                if (code !in 200..299) {
                    throw IllegalStateException("更新服务响应异常（HTTP $code）")
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                parseLatestReleaseJson(body)
                    ?: throw IllegalStateException("版本信息解析失败，请点击前往 Releases 查看")
            } finally {
                conn.disconnect()
            }
        }
    }

    /**
     * 将远端 APK 流式下载到 `cacheDir/updates/` 并周期性回调进度；支持协程取消清理
     */
    suspend fun downloadApk(
        context: Context,
        release: AppReleaseInfo,
        currentVersionName: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val downloadUrl = release.apkDownloadUrl
            ?: return@withContext Result.failure(IllegalStateException("该版本未附带 APK 安装包资产"))

        val updatesDir = File(context.cacheDir, "updates").apply {
            if (!exists()) mkdirs()
        }
        cleanupOldUpdates(updatesDir)

        val safeFileName = (release.apkFileName ?: "ClassTrack-v${release.normalizedVersion}.apk")
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
        val partFile = File(updatesDir, "$safeFileName.part")
        val targetFile = File(updatesDir, safeFileName)
        if (partFile.exists()) partFile.delete()
        if (targetFile.exists()) targetFile.delete()

        try {
            val conn = openConnectionFollowingRedirects(
                targetUrl = downloadUrl,
                userAgent = "ClassTrack-Android/$currentVersionName",
                accept = "application/octet-stream"
            )
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("下载安装包失败（HTTP $code）")
                }
                val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
                var downloaded = 0L
                var lastReportTime = 0L

                onProgress(0L, totalBytes)

                conn.inputStream.use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportTime >= 100L || (totalBytes > 0L && downloaded >= totalBytes)) {
                                lastReportTime = now
                                onProgress(downloaded, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }

                if (downloaded <= 0L || !partFile.exists() || partFile.length() <= 0L) {
                    throw IllegalStateException("下载的安装包内容为空")
                }
                if (!partFile.renameTo(targetFile)) {
                    partFile.copyTo(targetFile, overwrite = true)
                    partFile.delete()
                }
                onProgress(targetFile.length(), totalBytes.coerceAtLeast(targetFile.length()))
                Result.success(targetFile)
            } finally {
                conn.disconnect()
            }
        } catch (ce: CancellationException) {
            runCatching { if (partFile.exists()) partFile.delete() }
            throw ce
        } catch (t: Throwable) {
            runCatching { if (partFile.exists()) partFile.delete() }
            Result.failure(t)
        }
    }

    private fun cleanupOldUpdates(updatesDir: File) {
        runCatching {
            updatesDir.listFiles()?.forEach { file ->
                if (file.isFile) file.delete()
            }
        }
    }

    private fun openConnectionFollowingRedirects(
        targetUrl: String,
        userAgent: String,
        accept: String,
        maxRedirects: Int = 5
    ): HttpURLConnection {
        var currentUrl = targetUrl
        repeat(maxRedirects + 1) {
            val urlObj = URL(currentUrl)
            val conn = (urlObj.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 8_000
                readTimeout = 15_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", userAgent)
                setRequestProperty("Accept", accept)
            }
            val code = conn.responseCode
            if (code in listOf(
                    HttpURLConnection.HTTP_MOVED_PERM,
                    HttpURLConnection.HTTP_MOVED_TEMP,
                    HttpURLConnection.HTTP_SEE_OTHER,
                    307,
                    308
                )
            ) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("更新下载重定向地址为空")
                }
                currentUrl = URL(urlObj, location).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("更新下载地址跳转次数过多")
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
        } else {
            true
        }
    }

    fun openUnknownAppSourcesSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) return false
        return runCatching {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
