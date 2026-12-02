package com.classtrack.app.system

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun compareSemanticVersions_handlesMultiDigitAndPrefixAndPrerelease() {
        assertTrue(AppUpdateManager.compareSemanticVersions("v1.0.1", "1.0.0") > 0)
        assertTrue(AppUpdateManager.compareSemanticVersions("v1.10.0", "1.2.9") > 0)
        assertTrue(AppUpdateManager.compareSemanticVersions("2.0", "1.9.9") > 0)
        assertEquals(0, AppUpdateManager.compareSemanticVersions("v1.0.0", "1.0.0"))
        assertTrue(AppUpdateManager.compareSemanticVersions("1.0.0", "1.0.1") < 0)
        assertTrue(AppUpdateManager.compareSemanticVersions("1.0.0", "1.0.0-beta.1") > 0)
        assertTrue(AppUpdateManager.compareSemanticVersions("1.1.0-rc1", "1.0.9") > 0)
    }

    @Test
    fun parseLatestReleaseJson_extractsApkAssetAndReleaseNotes() {
        val sampleJson = """
            {
              "tag_name": "v1.1.0",
              "name": "课轨 ClassTrack v1.1.0",
              "body": "- 新增日视图\n- 支持应用内检查更新",
              "html_url": "https://github.com/Vataraxl/ClassTrack/releases/tag/v1.1.0",
              "published_at": "2026-11-30T04:00:00Z",
              "assets": [
                {
                  "name": "checksums.txt",
                  "size": 128,
                  "browser_download_url": "https://example.com/checksums.txt"
                },
                {
                  "name": "ClassTrack-v1.1.0-release.apk",
                  "size": 8703832,
                  "browser_download_url": "https://github.com/Vataraxl/ClassTrack/releases/download/v1.1.0/ClassTrack-v1.1.0-release.apk"
                }
              ]
            }
        """.trimIndent()

        val parsed = AppUpdateManager.parseLatestReleaseJson(sampleJson)
        assertNotNull(parsed)
        assertEquals("v1.1.0", parsed?.tagName)
        assertEquals("1.1.0", parsed?.normalizedVersion)
        assertEquals("ClassTrack-v1.1.0-release.apk", parsed?.apkFileName)
        assertEquals(8703832L, parsed?.apkSizeBytes)
        assertTrue(parsed?.apkDownloadUrl?.endsWith(".apk") == true)
        assertTrue(parsed?.releaseNotes?.contains("新增日视图") == true)
    }

    @Test
    fun parseLatestReleaseJson_handlesMissingApkAssetAndMalformedInput() {
        val noApkJson = """
            {
              "tag_name": "v1.0.5",
              "assets": []
            }
        """.trimIndent()

        val noApk = AppUpdateManager.parseLatestReleaseJson(noApkJson)
        assertNotNull(noApk)
        assertEquals("1.0.5", noApk?.normalizedVersion)
        assertNull(noApk?.apkDownloadUrl)

        assertNull(AppUpdateManager.parseLatestReleaseJson("not-json"))
        assertNull(AppUpdateManager.parseLatestReleaseJson("{}"))
    }

    @Test
    fun formatByteSize_formatsKbAndMbCleanly() {
        assertEquals("未知大小", AppUpdateManager.formatByteSize(0L))
        assertEquals("512 KB", AppUpdateManager.formatByteSize(512L * 1024L))
        assertEquals("8.3 MB", AppUpdateManager.formatByteSize(8_703_832L))
    }
}
