package com.classtrack.app.data

import com.classtrack.app.data.model.CustomLyricItem
import com.classtrack.app.data.model.CustomThemeConfig
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/**
 * 智能主题色板推演与对比度保护引擎：
 * - 允许 AI 仅提供 4 个核心颜色与歌词，即可本地衍生成全套表面色、边框色与 6 组高对比度课程卡配色；
 * - 对全部文字颜色执行 WCAG 相对亮度对比度校验，彻底杜绝浅底浅字或深底深字。
 */
object ThemePaletteGenerator {

    private val hexColorRegex = Regex("^#[0-9A-Fa-f]{6}$")

    fun normalizeHexOrNull(raw: String?): String? {
        if (raw == null) return null
        val clean = raw.trim().uppercase()
        val withHash = if (clean.length == 6 && !clean.startsWith("#")) "#$clean" else clean
        return if (hexColorRegex.matches(withHash)) withHash else null
    }

    fun relativeLuminance(hex: String): Double {
        val (r, g, b) = hexToRgb(hex)
        fun linearize(channel: Int): Double {
            val s = channel / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linearize(r) + 0.7152 * linearize(g) + 0.0722 * linearize(b)
    }

    fun contrastRatio(hexA: String, hexB: String): Double {
        val lumA = relativeLuminance(hexA)
        val lumB = relativeLuminance(hexB)
        val lighter = max(lumA, lumB)
        val darker = min(lumA, lumB)
        return (lighter + 0.05) / (darker + 0.05)
    }

    fun ensureReadableTextHex(
        preferredHex: String?,
        bgHex: String,
        isDarkBg: Boolean,
        minContrast: Double
    ): String {
        val valid = normalizeHexOrNull(preferredHex)
        if (valid != null && contrastRatio(valid, bgHex) >= minContrast) {
            return valid
        }

        // 优先尝试保留原色相调明度；若原色无效则使用中性灰白/深灰
        val baseHsl = if (valid != null) hexToHsl(valid) else floatArrayOf(215f, 0.12f, 0.5f)
        val hue = baseHsl[0]
        val sat = min(baseHsl[1], 0.30f)

        val steps = 16
        for (i in 0..steps) {
            val ratio = i.toFloat() / steps
            val targetL = if (isDarkBg) {
                0.70f + (0.97f - 0.70f) * ratio
            } else {
                0.36f - (0.36f - 0.06f) * ratio
            }
            val candidate = hslToHex(hue, sat, targetL)
            if (contrastRatio(candidate, bgHex) >= minContrast) {
                return candidate
            }
        }
        return if (isDarkBg) "#F4F6FA" else "#0F172A"
    }

    /**
     * 从任意完整或精简版 JSON 对象推演并校验完整主题配置
     */
    fun deriveCompleteTheme(rawObj: JsonObject): CustomThemeConfig {
        val themeName = readString(rawObj, "themeName")?.take(16)?.ifBlank { null } ?: "自定义主题"
        val artistName = readString(rawObj, "artistName")?.take(24).orEmpty()
        val subtitle = readString(rawObj, "subtitle")?.take(40).orEmpty()

        val rawBgHex = normalizeHexOrNull(readString(rawObj, "backgroundHex"))
        val isDark = readBoolean(rawObj, "isDark")
            ?: rawBgHex?.let { relativeLuminance(it) < 0.35 }
            ?: true

        val backgroundHex = rawBgHex?.takeIf { matchesDarkPreference(it, isDark) }
            ?: if (isDark) "#0E1320" else "#F6F8FB"

        val rawSurfaceHex = normalizeHexOrNull(readString(rawObj, "surfaceHex"))
        val surfaceHex = if (rawSurfaceHex != null && matchesDarkPreference(rawSurfaceHex, isDark)) {
            rawSurfaceHex
        } else {
            if (isDark) shiftLightness(backgroundHex, +0.055f, maxL = 0.20f) else "#FFFFFF"
        }

        val rawPrimaryHex = normalizeHexOrNull(readString(rawObj, "primaryHex"))
            ?: if (isDark) "#38BDF8" else "#2563EB"
        val primaryHex = ensureAccentContrast(rawPrimaryHex, surfaceHex, isDark, minContrast = 3.0)

        val primaryHsl = hexToHsl(primaryHex)
        val rawSecondaryHex = normalizeHexOrNull(readString(rawObj, "secondaryHex"))
        val secondaryHex = if (rawSecondaryHex != null) {
            ensureAccentContrast(rawSecondaryHex, surfaceHex, isDark, minContrast = 2.6)
        } else {
            hslToHex((primaryHsl[0] + 45f) % 360f, primaryHsl[1].coerceIn(0.45f, 0.85f), primaryHsl[2])
        }

        val rawTertiaryHex = normalizeHexOrNull(readString(rawObj, "tertiaryHex"))
        val tertiaryHex = if (rawTertiaryHex != null) {
            ensureAccentContrast(rawTertiaryHex, surfaceHex, isDark, minContrast = 2.4)
        } else {
            hslToHex((primaryHsl[0] + 310f) % 360f, primaryHsl[1].coerceIn(0.42f, 0.80f), primaryHsl[2])
        }

        val rawSurfaceVarHex = normalizeHexOrNull(readString(rawObj, "surfaceVariantHex"))
        val surfaceVariantHex = if (rawSurfaceVarHex != null && matchesDarkPreference(rawSurfaceVarHex, isDark)) {
            rawSurfaceVarHex
        } else {
            if (isDark) {
                blendHex(shiftLightness(surfaceHex, +0.055f, maxL = 0.26f), primaryHex, 0.08f)
            } else {
                blendHex("#EFF3F8", primaryHex, 0.05f)
            }
        }

        val onBackgroundHex = ensureReadableTextHex(
            preferredHex = readString(rawObj, "onBackgroundHex"),
            bgHex = backgroundHex,
            isDarkBg = isDark,
            minContrast = 6.5
        )
        val onSurfaceHex = ensureReadableTextHex(
            preferredHex = readString(rawObj, "onSurfaceHex"),
            bgHex = surfaceHex,
            isDarkBg = isDark,
            minContrast = 6.5
        )
        val mutedTextHex = ensureReadableTextHex(
            preferredHex = readString(rawObj, "mutedTextHex")
                ?: if (isDark) "#94A3B8" else "#64748B",
            bgHex = surfaceHex,
            isDarkBg = isDark,
            minContrast = 4.2
        )

        val rawBorderHex = normalizeHexOrNull(readString(rawObj, "borderHex"))
        val borderHex = if (rawBorderHex != null && matchesBorderBrightness(rawBorderHex, isDark)) {
            rawBorderHex
        } else {
            blendHex(surfaceHex, onSurfaceHex, if (isDark) 0.16f else 0.14f)
        }

        val fontStyle = readString(rawObj, "fontStyle")?.uppercase()
            ?.takeIf { it in setOf("SANS", "SERIF", "GROTESK", "MONO") } ?: "SANS"
        val courseCardStyle = readString(rawObj, "courseCardStyle")?.uppercase()
            ?.takeIf { it in setOf("SOFT_TINT", "LEFT_RAIL", "EDITORIAL_OUTLINE", "SOLID_ALBUM") } ?: "SOFT_TINT"
        val gridStyle = readString(rawObj, "gridStyle")?.uppercase()
            ?.takeIf { it in setOf("HAIRLINE", "DOT_MATRIX", "DASHED_TRACK") } ?: "HAIRLINE"
        val cardCornerDp = (readInt(rawObj, "cardCornerDp") ?: 14).coerceIn(0, 28)

        val rawTrackBgs = readStringList(rawObj, "trackBackgroundHexList")
        val rawTrackAccents = readStringList(rawObj, "trackAccentHexList")
        val (trackBgs, trackAccents) = buildTrackPalettePairs(
            isDark = isDark,
            primaryHex = primaryHex,
            secondaryHex = secondaryHex,
            tertiaryHex = tertiaryHex,
            providedBgs = rawTrackBgs,
            providedAccents = rawTrackAccents
        )

        val lyrics = parseLyrics(rawObj, themeName, artistName, subtitle)

        return CustomThemeConfig(
            id = "",
            themeName = themeName,
            artistName = artistName,
            subtitle = subtitle,
            isDark = isDark,
            fontStyle = fontStyle,
            cardCornerDp = cardCornerDp,
            backgroundHex = backgroundHex,
            surfaceHex = surfaceHex,
            surfaceVariantHex = surfaceVariantHex,
            primaryHex = primaryHex,
            secondaryHex = secondaryHex,
            tertiaryHex = tertiaryHex,
            onBackgroundHex = onBackgroundHex,
            onSurfaceHex = onSurfaceHex,
            mutedTextHex = mutedTextHex,
            borderHex = borderHex,
            trackBackgroundHexList = trackBgs,
            trackAccentHexList = trackAccents,
            customLyrics = lyrics,
            courseCardStyle = courseCardStyle,
            gridStyle = gridStyle
        )
    }

    /**
     * 当用户在应用内微调深浅色或主强调色时，重新推演整套协调色板并保持已有文本/歌词
     */
    fun recomputeFromEditedCore(
        base: CustomThemeConfig,
        recomputeColors: Boolean,
        preserveSecondary: Boolean = false
    ): CustomThemeConfig {
        val coreJson = buildJsonObject {
            put("themeName", base.themeName)
            put("artistName", base.artistName)
            put("subtitle", base.subtitle)
            put("isDark", base.isDark)
            put("fontStyle", base.fontStyle)
            put("courseCardStyle", base.courseCardStyle)
            put("gridStyle", base.gridStyle)
            put("cardCornerDp", base.cardCornerDp)
            put("primaryHex", base.primaryHex)
            if (recomputeColors && preserveSecondary && base.secondaryHex.isNotBlank()) {
                put("secondaryHex", base.secondaryHex)
            }
            if (!recomputeColors) {
                put("backgroundHex", base.backgroundHex)
                put("surfaceHex", base.surfaceHex)
                put("surfaceVariantHex", base.surfaceVariantHex)
                put("secondaryHex", base.secondaryHex)
                put("tertiaryHex", base.tertiaryHex)
                put("onBackgroundHex", base.onBackgroundHex)
                put("onSurfaceHex", base.onSurfaceHex)
                put("mutedTextHex", base.mutedTextHex)
                put("borderHex", base.borderHex)
                put("trackBackgroundHexList", buildJsonArray { base.trackBackgroundHexList.forEach { add(JsonPrimitive(it)) } })
                put("trackAccentHexList", buildJsonArray { base.trackAccentHexList.forEach { add(JsonPrimitive(it)) } })
            }
        }
        return deriveCompleteTheme(coreJson).copy(
            id = base.id,
            customLyrics = base.customLyrics
        )
    }

    private fun buildTrackPalettePairs(
        isDark: Boolean,
        primaryHex: String,
        secondaryHex: String,
        tertiaryHex: String,
        providedBgs: List<String>,
        providedAccents: List<String>
    ): Pair<List<String>, List<String>> {
        val h1 = hexToHsl(primaryHex)[0]
        val h2 = hexToHsl(secondaryHex)[0]
        val h3 = hexToHsl(tertiaryHex)[0]
        val baseHues = mutableListOf(
            h1,
            ensureHueDistance(h2, listOf(h1), minGap = 30f, fallback = (h1 + 52f) % 360f),
            ensureHueDistance(h3, listOf(h1, h2), minGap = 30f, fallback = (h1 + 140f) % 360f)
        )
        while (baseHues.size < 6) {
            val next = ensureHueDistance(
                candidate = (h1 + baseHues.size * 58f) % 360f,
                existing = baseHues,
                minGap = 24f,
                fallback = (h1 + baseHues.size * 60f) % 360f
            )
            baseHues.add(next)
        }

        val resultBgs = ArrayList<String>(6)
        val resultAccents = ArrayList<String>(6)

        for (i in 0 until 6) {
            val candBg = normalizeHexOrNull(providedBgs.getOrNull(i))
            val candAccent = normalizeHexOrNull(providedAccents.getOrNull(i))
            val bgMatchesMode = candBg != null && if (isDark) relativeLuminance(candBg) < 0.24 else relativeLuminance(candBg) > 0.62

            if (bgMatchesMode) {
                val safeAccent = if (candAccent != null && contrastRatio(candAccent, candBg) >= 3.8) {
                    candAccent
                } else {
                    ensureReadableTextHex(candAccent, candBg, isDarkBg = isDark, minContrast = 4.6)
                }
                resultBgs.add(candBg)
                resultAccents.add(safeAccent)
            } else {
                val hue = baseHues[i]
                val generatedBg = if (isDark) {
                    hslToHex(hue, 0.36f, 0.17f)
                } else {
                    hslToHex(hue, 0.58f, 0.94f)
                }
                val generatedAccent = if (isDark) {
                    hslToHex(hue, 0.78f, 0.74f)
                } else {
                    hslToHex(hue, 0.72f, 0.34f)
                }
                resultBgs.add(generatedBg)
                resultAccents.add(generatedAccent)
            }
        }
        return resultBgs to resultAccents
    }

    private fun ensureHueDistance(
        candidate: Float,
        existing: List<Float>,
        minGap: Float,
        fallback: Float
    ): Float {
        fun minDist(h: Float): Float = existing.minOfOrNull { e ->
            val d = abs(h - e) % 360f
            min(d, 360f - d)
        } ?: 180f

        if (minDist(candidate) >= minGap) return candidate
        var best = fallback
        var bestDist = minDist(fallback)
        for (step in 0 until 12) {
            val probe = (candidate + step * 30f) % 360f
            val dist = minDist(probe)
            if (dist > bestDist) {
                best = probe
                bestDist = dist
            }
        }
        return best
    }

    private fun parseLyrics(
        rawObj: JsonObject,
        themeName: String,
        artistName: String,
        subtitle: String
    ): List<CustomLyricItem> {
        val arr = (rawObj["lyrics"] as? JsonArray) ?: (rawObj["customLyrics"] as? JsonArray)
        val parsed = arr?.mapNotNull { elem ->
            val obj = elem as? JsonObject ?: return@mapNotNull null
            val title = readString(obj, "songTitle")?.trim().orEmpty()
            val lyric = (readString(obj, "lyric") ?: readString(obj, "japaneseLyric"))?.trim().orEmpty()
            val trans = (readString(obj, "translation") ?: readString(obj, "chineseTranslation"))?.trim().orEmpty()
            if (title.isBlank() || lyric.isBlank()) {
                null
            } else {
                CustomLyricItem(
                    songTitle = title.take(32),
                    japaneseLyric = lyric.take(80),
                    chineseTranslation = trans.take(80)
                )
            }
        }.orEmpty()
            .take(8)

        if (parsed.isNotEmpty()) return parsed

        return listOf(
            CustomLyricItem(
                songTitle = themeName,
                japaneseLyric = subtitle.ifBlank { "$themeName · 每日课表" },
                chineseTranslation = artistName.ifBlank { "自定义主题" }
            )
        )
    }

    private fun matchesDarkPreference(hex: String, isDark: Boolean): Boolean {
        val lum = relativeLuminance(hex)
        return if (isDark) lum < 0.36 else lum > 0.56
    }

    private fun matchesBorderBrightness(hex: String, isDark: Boolean): Boolean {
        val lum = relativeLuminance(hex)
        return if (isDark) lum < 0.45 else lum > 0.40
    }

    private fun ensureAccentContrast(
        accentHex: String,
        surfaceHex: String,
        isDark: Boolean,
        minContrast: Double
    ): String {
        if (contrastRatio(accentHex, surfaceHex) >= minContrast) return accentHex
        val hsl = hexToHsl(accentHex)
        val targetL = if (isDark) max(hsl[2], 0.62f) else min(hsl[2], 0.44f)
        return hslToHex(hsl[0], hsl[1].coerceIn(0.42f, 0.90f), targetL)
    }

    private fun shiftLightness(hex: String, deltaL: Float, maxL: Float = 0.95f): String {
        val hsl = hexToHsl(hex)
        val nextL = (hsl[2] + deltaL).coerceIn(0.04f, maxL)
        return hslToHex(hsl[0], hsl[1], nextL)
    }

    private fun blendHex(hexA: String, hexB: String, ratioB: Float): String {
        val t = ratioB.coerceIn(0f, 1f)
        val (r1, g1, b1) = hexToRgb(hexA)
        val (r2, g2, b2) = hexToRgb(hexB)
        val r = (r1 + (r2 - r1) * t).roundToInt().coerceIn(0, 255)
        val g = (g1 + (g2 - g1) * t).roundToInt().coerceIn(0, 255)
        val b = (b1 + (b2 - b1) * t).roundToInt().coerceIn(0, 255)
        return "#%02X%02X%02X".format(r, g, b)
    }

    private fun hexToRgb(hex: String): Triple<Int, Int, Int> {
        val clean = hex.removePrefix("#")
        val r = clean.substring(0, 2).toInt(16)
        val g = clean.substring(2, 4).toInt(16)
        val b = clean.substring(4, 6).toInt(16)
        return Triple(r, g, b)
    }

    private fun hexToHsl(hex: String): FloatArray {
        val (ri, gi, bi) = hexToRgb(hex)
        val r = ri / 255f
        val g = gi / 255f
        val b = bi / 255f
        val maxC = maxOf(r, g, b)
        val minC = minOf(r, g, b)
        val l = (maxC + minC) / 2f
        if (maxC == minC) {
            return floatArrayOf(0f, 0f, l)
        }
        val d = maxC - minC
        val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
        val h = when (maxC) {
            r -> ((g - b) / d + (if (g < b) 6f else 0f)) * 60f
            g -> ((b - r) / d + 2f) * 60f
            else -> ((r - g) / d + 4f) * 60f
        }
        return floatArrayOf((h % 360f + 360f) % 360f, s, l)
    }

    private fun hslToHex(h: Float, s: Float, l: Float): String {
        val hue = ((h % 360f) + 360f) % 360f
        val sat = s.coerceIn(0f, 1f)
        val light = l.coerceIn(0f, 1f)
        val c = (1f - abs(2f * light - 1f)) * sat
        val x = c * (1f - abs((hue / 60f) % 2f - 1f))
        val m = light - c / 2f
        val (rp, gp, bp) = when {
            hue < 60f -> Triple(c, x, 0f)
            hue < 120f -> Triple(x, c, 0f)
            hue < 180f -> Triple(0f, c, x)
            hue < 240f -> Triple(0f, x, c)
            hue < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        val r = ((rp + m) * 255f).roundToInt().coerceIn(0, 255)
        val g = ((gp + m) * 255f).roundToInt().coerceIn(0, 255)
        val b = ((bp + m) * 255f).roundToInt().coerceIn(0, 255)
        return "#%02X%02X%02X".format(r, g, b)
    }

    private fun readString(obj: JsonObject, key: String): String? {
        val elem: JsonElement = obj[key] ?: return null
        val prim = elem as? JsonPrimitive ?: return null
        if (!prim.isString && prim.content == "null") return null
        return prim.content
    }

    private fun readBoolean(obj: JsonObject, key: String): Boolean? {
        val prim = obj[key] as? JsonPrimitive ?: return null
        prim.booleanOrNull?.let { return it }
        return when (prim.content.trim().lowercase()) {
            "true" -> true
            "false" -> false
            else -> null
        }
    }

    private fun readInt(obj: JsonObject, key: String): Int? {
        val prim = obj[key] as? JsonPrimitive ?: return null
        return prim.intOrNull ?: prim.content.trim().toIntOrNull()
    }

    private fun readStringList(obj: JsonObject, key: String): List<String> {
        val arr = obj[key] as? JsonArray ?: return emptyList()
        return arr.mapNotNull { (it as? JsonPrimitive)?.content }
    }
}
