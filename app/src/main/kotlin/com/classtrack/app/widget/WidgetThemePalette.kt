package com.classtrack.app.widget

import com.classtrack.app.data.model.ArtistTheme
import com.classtrack.app.data.model.CustomThemeConfig

/**
 * 桌面小组件统一配色面板（纯 Kotlin ARGB 整型，不依赖 Compose/View，便于单元测试）
 */
data class WidgetPalette(
    val isDark: Boolean,
    val themeTitle: String,
    val artistName: String,
    val surfaceArgb: Int,
    val surfaceElevatedArgb: Int,
    val borderArgb: Int,
    val dividerArgb: Int,
    val primaryArgb: Int,
    val secondaryArgb: Int,
    val onSurfaceArgb: Int,
    val mutedTextArgb: Int,
    val completedTextArgb: Int,
    val activeRowBgArgb: Int,
    val pillBgArgb: Int,
    val pillTextArgb: Int,
    val trackAccentArgbs: List<Int>
) {
    fun trackAccent(index: Int): Int {
        if (trackAccentArgbs.isEmpty()) return primaryArgb
        return trackAccentArgbs[index.mod(trackAccentArgbs.size)]
    }
}

/**
 * 将 App 内的 16 套音乐人主题与自定义 JSON 主题映射为适合桌面小组件展示的高对比调色板
 */
object WidgetThemePalette {

    fun resolve(
        theme: ArtistTheme,
        customConfig: CustomThemeConfig = CustomThemeConfig()
    ): WidgetPalette {
        return when (theme) {
            ArtistTheme.ZTMY -> WidgetPalette(
                isDark = true,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFF111521.toInt(),
                surfaceElevatedArgb = 0xFF1A2031.toInt(),
                borderArgb = 0xFF283149.toInt(),
                dividerArgb = 0xFF232A3E.toInt(),
                primaryArgb = 0xFF10E898.toInt(),
                secondaryArgb = 0xFFFF477E.toInt(),
                onSurfaceArgb = 0xFFF3F5FA.toInt(),
                mutedTextArgb = 0xFF94A0BA.toInt(),
                completedTextArgb = 0xFF646F87.toInt(),
                activeRowBgArgb = 0xFF15292A.toInt(),
                pillBgArgb = 0xFF16352E.toInt(),
                pillTextArgb = 0xFF34F5AC.toInt(),
                trackAccentArgbs = listOf(
                    0xFFA78BFA.toInt(),
                    0xFF34D399.toInt(),
                    0xFFFB7185.toInt(),
                    0xFF38BDF8.toInt(),
                    0xFFFBBF24.toInt(),
                    0xFF818CF8.toInt()
                )
            )

            ArtistTheme.YORUSHIKA -> WidgetPalette(
                isDark = false,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFFFCFDFF.toInt(),
                surfaceElevatedArgb = 0xFFF1F5FB.toInt(),
                borderArgb = 0xFFDCE5F1.toInt(),
                dividerArgb = 0xFFE6ECF5.toInt(),
                primaryArgb = 0xFF2563EB.toInt(),
                secondaryArgb = 0xFF0D9488.toInt(),
                onSurfaceArgb = 0xFF0F172A.toInt(),
                mutedTextArgb = 0xFF64748B.toInt(),
                completedTextArgb = 0xFF94A3B8.toInt(),
                activeRowBgArgb = 0xFFEAF1FE.toInt(),
                pillBgArgb = 0xFFE1ECFE.toInt(),
                pillTextArgb = 0xFF1D4ED8.toInt(),
                trackAccentArgbs = listOf(
                    0xFF1D4ED8.toInt(),
                    0xFF0F766E.toInt(),
                    0xFFC2410C.toInt(),
                    0xFF4338CA.toInt(),
                    0xFFB45309.toInt(),
                    0xFF0369A1.toInt()
                )
            )

            ArtistTheme.FUJII_KAZE -> WidgetPalette(
                isDark = false,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFFFDFBF7.toInt(),
                surfaceElevatedArgb = 0xFFF4EFE5.toInt(),
                borderArgb = 0xFFE6DEC8.toInt(),
                dividerArgb = 0xFFECE5D8.toInt(),
                primaryArgb = 0xFFD95338.toInt(),
                secondaryArgb = 0xFF2B6E4E.toInt(),
                onSurfaceArgb = 0xFF1F1A16.toInt(),
                mutedTextArgb = 0xFF786E65.toInt(),
                completedTextArgb = 0xFFA3988D.toInt(),
                activeRowBgArgb = 0xFFFBECE6.toInt(),
                pillBgArgb = 0xFFF9E5DD.toInt(),
                pillTextArgb = 0xFFC24127.toInt(),
                trackAccentArgbs = listOf(
                    0xFFC84328.toInt(),
                    0xFF1E5E3F.toInt(),
                    0xFF9E6B14.toInt(),
                    0xFF5E3F7A.toInt(),
                    0xFF1F6378.toInt(),
                    0xFF7D4829.toInt()
                )
            )

            ArtistTheme.JAY_CHOU -> WidgetPalette(
                isDark = false,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFFFEFBF4.toInt(),
                surfaceElevatedArgb = 0xFFF4EDE0.toInt(),
                borderArgb = 0xFFE6DCC5.toInt(),
                dividerArgb = 0xFFECE3CF.toInt(),
                primaryArgb = 0xFFB45309.toInt(),
                secondaryArgb = 0xFF235347.toInt(),
                onSurfaceArgb = 0xFF211A14.toInt(),
                mutedTextArgb = 0xFF786B5E.toInt(),
                completedTextArgb = 0xFFA6998C.toInt(),
                activeRowBgArgb = 0xFFFCF1DF.toInt(),
                pillBgArgb = 0xFFFBE9CE.toInt(),
                pillTextArgb = 0xFF9A4407.toInt(),
                trackAccentArgbs = listOf(
                    0xFFB45309.toInt(),
                    0xFF1E5643.toInt(),
                    0xFFB91C1C.toInt(),
                    0xFF2A4E82.toInt(),
                    0xFF6B3FA0.toInt(),
                    0xFF7C4D25.toInt()
                )
            )

            ArtistTheme.DAVID_TAO -> WidgetPalette(
                isDark = true,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFF12141D.toInt(),
                surfaceElevatedArgb = 0xFF1C1F2D.toInt(),
                borderArgb = 0xFF2B3146.toInt(),
                dividerArgb = 0xFF24293B.toInt(),
                primaryArgb = 0xFFFF6B1A.toInt(),
                secondaryArgb = 0xFFF59E0B.toInt(),
                onSurfaceArgb = 0xFFF6F7FB.toInt(),
                mutedTextArgb = 0xFF989EB4.toInt(),
                completedTextArgb = 0xFF666D84.toInt(),
                activeRowBgArgb = 0xFF2B1D16.toInt(),
                pillBgArgb = 0xFF362115.toInt(),
                pillTextArgb = 0xFFFF8847.toInt(),
                trackAccentArgbs = listOf(
                    0xFFFF7A2E.toInt(),
                    0xFFFBBF24.toInt(),
                    0xFF38BDF8.toInt(),
                    0xFFA78BFA.toInt(),
                    0xFF34D399.toInt(),
                    0xFFFB7185.toInt()
                )
            )

            ArtistTheme.TAYLOR_SWIFT -> WidgetPalette(
                isDark = true,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFF131933.toInt(),
                surfaceElevatedArgb = 0xFF1D264A.toInt(),
                borderArgb = 0xFF2D396B.toInt(),
                dividerArgb = 0xFF26315C.toInt(),
                primaryArgb = 0xFFF472B6.toInt(),
                secondaryArgb = 0xFFA78BFA.toInt(),
                onSurfaceArgb = 0xFFF5F3FF.toInt(),
                mutedTextArgb = 0xFFA2AAD0.toInt(),
                completedTextArgb = 0xFF6E769E.toInt(),
                activeRowBgArgb = 0xFF2B1C3D.toInt(),
                pillBgArgb = 0xFF381E46.toInt(),
                pillTextArgb = 0xFFF9A8D4.toInt(),
                trackAccentArgbs = listOf(
                    0xFFF472B6.toInt(),
                    0xFFC084FC.toInt(),
                    0xFF60A5FA.toInt(),
                    0xFF2DD4BF.toInt(),
                    0xFFFBBF24.toInt(),
                    0xFFFB7185.toInt()
                )
            )

            ArtistTheme.AESPA -> WidgetPalette(
                isDark = true,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFF10131F.toInt(),
                surfaceElevatedArgb = 0xFF191E30.toInt(),
                borderArgb = 0xFF2A324D.toInt(),
                dividerArgb = 0xFF22283F.toInt(),
                primaryArgb = 0xFFC084FC.toInt(),
                secondaryArgb = 0xFF22D3EE.toInt(),
                onSurfaceArgb = 0xFFF2F5FA.toInt(),
                mutedTextArgb = 0xFF939DB8.toInt(),
                completedTextArgb = 0xFF616B86.toInt(),
                activeRowBgArgb = 0xFF241A3B.toInt(),
                pillBgArgb = 0xFF2B1D46.toInt(),
                pillTextArgb = 0xFFD8B4FE.toInt(),
                trackAccentArgbs = listOf(
                    0xFFC084FC.toInt(),
                    0xFF22D3EE.toInt(),
                    0xFFFB7185.toInt(),
                    0xFF818CF8.toInt(),
                    0xFF34D399.toInt(),
                    0xFFE879F9.toInt()
                )
            )

            ArtistTheme.FAYE_WONG -> WidgetPalette(
                isDark = true,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFF10191C.toInt(),
                surfaceElevatedArgb = 0xFF19272B.toInt(),
                borderArgb = 0xFF22363B.toInt(),
                dividerArgb = 0xFF1E2F34.toInt(),
                primaryArgb = 0xFF2DD4BF.toInt(),
                secondaryArgb = 0xFFFB7185.toInt(),
                onSurfaceArgb = 0xFFECF4F4.toInt(),
                mutedTextArgb = 0xFF9EB4B8.toInt(),
                completedTextArgb = 0xFF667C80.toInt(),
                activeRowBgArgb = 0xFF11292A.toInt(),
                pillBgArgb = 0xFF143536.toInt(),
                pillTextArgb = 0xFF5EEAD4.toInt(),
                trackAccentArgbs = listOf(
                    0xFF2DD4BF.toInt(),
                    0xFFFB7185.toInt(),
                    0xFFFBBF24.toInt(),
                    0xFF38BDF8.toInt(),
                    0xFFA78BFA.toInt(),
                    0xFF34D399.toInt()
                )
            )

            ArtistTheme.EASON_CHAN -> WidgetPalette(
                isDark = false,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFFFFFFFF.toInt(),
                surfaceElevatedArgb = 0xFFEFEAE4.toInt(),
                borderArgb = 0xFFE5DDD6.toInt(),
                dividerArgb = 0xFFECE5DE.toInt(),
                primaryArgb = 0xFF9F1239.toInt(),
                secondaryArgb = 0xFF1E4E68.toInt(),
                onSurfaceArgb = 0xFF241C1F.toInt(),
                mutedTextArgb = 0xFF6A5E62.toInt(),
                completedTextArgb = 0xFFA1969A.toInt(),
                activeRowBgArgb = 0xFFFCECEF.toInt(),
                pillBgArgb = 0xFFF9DDE4.toInt(),
                pillTextArgb = 0xFF881337.toInt(),
                trackAccentArgbs = listOf(
                    0xFF9F1239.toInt(),
                    0xFF1E4E68.toInt(),
                    0xFFB45309.toInt(),
                    0xFF1E5F47.toInt(),
                    0xFF6D28D9.toInt(),
                    0xFF78432A.toInt()
                )
            )

            ArtistTheme.THE_WEEKND -> WidgetPalette(
                isDark = true,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFF150F14.toInt(),
                surfaceElevatedArgb = 0xFF231820.toInt(),
                borderArgb = 0xFF35232E.toInt(),
                dividerArgb = 0xFF2C1D26.toInt(),
                primaryArgb = 0xFFF43F5E.toInt(),
                secondaryArgb = 0xFFFB923C.toInt(),
                onSurfaceArgb = 0xFFF4ECEF.toInt(),
                mutedTextArgb = 0xFFB29CA6.toInt(),
                completedTextArgb = 0xFF78626C.toInt(),
                activeRowBgArgb = 0xFF331420.toInt(),
                pillBgArgb = 0xFF401626.toInt(),
                pillTextArgb = 0xFFFB7185.toInt(),
                trackAccentArgbs = listOf(
                    0xFFFB7185.toInt(),
                    0xFFFB923C.toInt(),
                    0xFFC084FC.toInt(),
                    0xFF38BDF8.toInt(),
                    0xFF34D399.toInt(),
                    0xFFFBBF24.toInt()
                )
            )

            ArtistTheme.FRANK_OCEAN -> WidgetPalette(
                isDark = false,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFFFFFFFF.toInt(),
                surfaceElevatedArgb = 0xFFECEBE4.toInt(),
                borderArgb = 0xFFDFDDD4.toInt(),
                dividerArgb = 0xFFE8E6DF.toInt(),
                primaryArgb = 0xFF15803D.toInt(),
                secondaryArgb = 0xFFD9480F.toInt(),
                onSurfaceArgb = 0xFF1D221E.toInt(),
                mutedTextArgb = 0xFF5D675F.toInt(),
                completedTextArgb = 0xFF97A199.toInt(),
                activeRowBgArgb = 0xFFE7F4EC.toInt(),
                pillBgArgb = 0xFFD8EEDF.toInt(),
                pillTextArgb = 0xFF166534.toInt(),
                trackAccentArgbs = listOf(
                    0xFF15803D.toInt(),
                    0xFFC2410C.toInt(),
                    0xFF0369A1.toInt(),
                    0xFFA16207.toInt(),
                    0xFF6D28D9.toInt(),
                    0xFF2E5A44.toInt()
                )
            )

            ArtistTheme.LANA_DEL_REY -> WidgetPalette(
                isDark = false,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFFFFFFFF.toInt(),
                surfaceElevatedArgb = 0xFFEAEFF5.toInt(),
                borderArgb = 0xFFDCE4EC.toInt(),
                dividerArgb = 0xFFE5ECF3.toInt(),
                primaryArgb = 0xFF0E7490.toInt(),
                secondaryArgb = 0xFFBE123C.toInt(),
                onSurfaceArgb = 0xFF19242E.toInt(),
                mutedTextArgb = 0xFF586776.toInt(),
                completedTextArgb = 0xFF93A1AF.toInt(),
                activeRowBgArgb = 0xFFE6F4F7.toInt(),
                pillBgArgb = 0xFFD7ECF1.toInt(),
                pillTextArgb = 0xFF155E75.toInt(),
                trackAccentArgbs = listOf(
                    0xFF0E7490.toInt(),
                    0xFFBE123C.toInt(),
                    0xFFB45309.toInt(),
                    0xFF1D4ED8.toInt(),
                    0xFF0F766E.toInt(),
                    0xFF6B21A8.toInt()
                )
            )

            ArtistTheme.NEWJEANS -> WidgetPalette(
                isDark = false,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFFFFFFFF.toInt(),
                surfaceElevatedArgb = 0xFFE8F0FC.toInt(),
                borderArgb = 0xFFD9E4F5.toInt(),
                dividerArgb = 0xFFE3ECFA.toInt(),
                primaryArgb = 0xFF2563EB.toInt(),
                secondaryArgb = 0xFFDB2777.toInt(),
                onSurfaceArgb = 0xFF172136.toInt(),
                mutedTextArgb = 0xFF5A6883.toInt(),
                completedTextArgb = 0xFF94A1BA.toInt(),
                activeRowBgArgb = 0xFFEAF1FE.toInt(),
                pillBgArgb = 0xFFDBE7FD.toInt(),
                pillTextArgb = 0xFF1D4ED8.toInt(),
                trackAccentArgbs = listOf(
                    0xFF1D4ED8.toInt(),
                    0xFFBE185D.toInt(),
                    0xFF0F766E.toInt(),
                    0xFFB45309.toInt(),
                    0xFF4F46E5.toInt(),
                    0xFF0284C7.toInt()
                )
            )

            ArtistTheme.IU -> WidgetPalette(
                isDark = false,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFFFFFFFF.toInt(),
                surfaceElevatedArgb = 0xFFF1EBF7.toInt(),
                borderArgb = 0xFFE5DCF0.toInt(),
                dividerArgb = 0xFFEDE6F5.toInt(),
                primaryArgb = 0xFF7E22CE.toInt(),
                secondaryArgb = 0xFFBE185D.toInt(),
                onSurfaceArgb = 0xFF231A2D.toInt(),
                mutedTextArgb = 0xFF675A75.toInt(),
                completedTextArgb = 0xFF9D91AA.toInt(),
                activeRowBgArgb = 0xFFF3ECFC.toInt(),
                pillBgArgb = 0xFFE9DDF9.toInt(),
                pillTextArgb = 0xFF6B21A8.toInt(),
                trackAccentArgbs = listOf(
                    0xFF7E22CE.toInt(),
                    0xFFBE185D.toInt(),
                    0xFF1D4ED8.toInt(),
                    0xFF0F766E.toInt(),
                    0xFFB45309.toInt(),
                    0xFF4338CA.toInt()
                )
            )

            ArtistTheme.BLACKPINK -> WidgetPalette(
                isDark = true,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFF141018.toInt(),
                surfaceElevatedArgb = 0xFF211A27.toInt(),
                borderArgb = 0xFF33273A.toInt(),
                dividerArgb = 0xFF2A2031.toInt(),
                primaryArgb = 0xFFFF4794.toInt(),
                secondaryArgb = 0xFFF9A8D4.toInt(),
                onSurfaceArgb = 0xFFF3ECF1.toInt(),
                mutedTextArgb = 0xFFAE9CA9.toInt(),
                completedTextArgb = 0xFF766471.toInt(),
                activeRowBgArgb = 0xFF301525.toInt(),
                pillBgArgb = 0xFF3D182F.toInt(),
                pillTextArgb = 0xFFFF80B5.toInt(),
                trackAccentArgbs = listOf(
                    0xFFFF66A8.toInt(),
                    0xFFC084FC.toInt(),
                    0xFF38BDF8.toInt(),
                    0xFFFBBF24.toInt(),
                    0xFF34D399.toInt(),
                    0xFFF472B6.toInt()
                )
            )

            ArtistTheme.YOASOBI -> WidgetPalette(
                isDark = true,
                themeTitle = theme.displayName,
                artistName = theme.artistName,
                surfaceArgb = 0xFF111930.toInt(),
                surfaceElevatedArgb = 0xFF1B2648.toInt(),
                borderArgb = 0xFF283763.toInt(),
                dividerArgb = 0xFF222F56.toInt(),
                primaryArgb = 0xFF38BDF8.toInt(),
                secondaryArgb = 0xFFF43F5E.toInt(),
                onSurfaceArgb = 0xFFECF2FB.toInt(),
                mutedTextArgb = 0xFF9BAAC6.toInt(),
                completedTextArgb = 0xFF637390.toInt(),
                activeRowBgArgb = 0xFF142748.toInt(),
                pillBgArgb = 0xFF163259.toInt(),
                pillTextArgb = 0xFF7DD3FC.toInt(),
                trackAccentArgbs = listOf(
                    0xFF38BDF8.toInt(),
                    0xFFFB7185.toInt(),
                    0xFFFACC15.toInt(),
                    0xFFA78BFA.toInt(),
                    0xFF34D399.toInt(),
                    0xFF60A5FA.toInt()
                )
            )

            ArtistTheme.CUSTOM_JSON -> resolveCustomPalette(customConfig)
        }
    }

    private fun resolveCustomPalette(cfg: CustomThemeConfig): WidgetPalette {
        val isDark = cfg.isDark
        val fallbackSurface = if (isDark) 0xFF151C36.toInt() else 0xFFFFFFFF.toInt()
        val fallbackElevated = if (isDark) 0xFF1F294D.toInt() else 0xFFF1F5F9.toInt()
        val fallbackBorder = if (isDark) 0xFF2E3B66.toInt() else 0xFFE2E8F0.toInt()
        val fallbackPrimary = if (isDark) 0xFF38BDF8.toInt() else 0xFF2563EB.toInt()
        val fallbackSecondary = 0xFFF43F5E.toInt()
        val fallbackOnSurface = if (isDark) 0xFFF1F5F9.toInt() else 0xFF0F172A.toInt()
        val fallbackMuted = if (isDark) 0xFF94A3B8.toInt() else 0xFF64748B.toInt()

        val surface = parseArgb(cfg.surfaceHex, fallbackSurface)
        val elevated = parseArgb(cfg.surfaceVariantHex, fallbackElevated)
        val border = parseArgb(cfg.borderHex, fallbackBorder)
        val primary = parseArgb(cfg.primaryHex, fallbackPrimary)
        val secondary = parseArgb(cfg.secondaryHex, fallbackSecondary)
        val onSurface = parseArgb(cfg.onSurfaceHex, fallbackOnSurface)
        val muted = parseArgb(cfg.mutedTextHex, fallbackMuted)
        val trackAccents = cfg.trackAccentHexList
            .mapNotNull { hex -> parseArgbOrNull(hex) }
            .ifEmpty {
                listOf(primary, secondary, 0xFF34D399.toInt(), 0xFF818CF8.toInt(), 0xFFFBBF24.toInt(), 0xFF38BDF8.toInt())
            }

        return WidgetPalette(
            isDark = isDark,
            themeTitle = cfg.themeName.ifBlank { "自定义主题" },
            artistName = cfg.artistName.ifBlank { "Custom Theme" },
            surfaceArgb = surface,
            surfaceElevatedArgb = elevated,
            borderArgb = border,
            dividerArgb = border,
            primaryArgb = primary,
            secondaryArgb = secondary,
            onSurfaceArgb = onSurface,
            mutedTextArgb = muted,
            completedTextArgb = blendArgb(muted, surface, if (isDark) 0.42f else 0.38f),
            activeRowBgArgb = blendArgb(primary, surface, if (isDark) 0.80f else 0.88f),
            pillBgArgb = blendArgb(primary, surface, if (isDark) 0.76f else 0.86f),
            pillTextArgb = primary,
            trackAccentArgbs = trackAccents
        )
    }

    internal fun parseArgb(hex: String, fallback: Int): Int =
        parseArgbOrNull(hex) ?: fallback

    private fun parseArgbOrNull(hex: String): Int? {
        val clean = hex.trim().removePrefix("#").removePrefix("0x").removePrefix("0X")
        return when (clean.length) {
            6 -> clean.toLongOrNull(16)?.let { (0xFF000000L or it).toInt() }
            8 -> clean.toLongOrNull(16)?.toInt()
            else -> null
        }
    }

    internal fun blendArgb(colorA: Int, colorB: Int, ratioB: Float): Int {
        val t = ratioB.coerceIn(0f, 1f)
        val aA = (colorA ushr 24) and 0xFF
        val rA = (colorA ushr 16) and 0xFF
        val gA = (colorA ushr 8) and 0xFF
        val bA = colorA and 0xFF

        val aB = (colorB ushr 24) and 0xFF
        val rB = (colorB ushr 16) and 0xFF
        val gB = (colorB ushr 8) and 0xFF
        val bB = colorB and 0xFF

        val a = (aA + (aB - aA) * t).toInt().coerceIn(0, 255)
        val r = (rA + (rB - rA) * t).toInt().coerceIn(0, 255)
        val g = (gA + (gB - gA) * t).toInt().coerceIn(0, 255)
        val b = (bA + (bB - bA) * t).toInt().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
}
