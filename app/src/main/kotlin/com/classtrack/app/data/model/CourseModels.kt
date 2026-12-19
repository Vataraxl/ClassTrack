package com.classtrack.app.data.model

import kotlinx.serialization.Serializable

/**
 * 音乐主题流派分类枚举
 */
@Serializable
enum class MusicGenre(val label: String, val shortLabel: String) {
    ALL("全部专辑", "全部"),
    MANDOPOP("华语流行", "华语"),
    ENGLISH("欧美流行", "欧美"),
    KPOP("K-Pop", "K-Pop"),
    JPOP("日音精选", "日音"),
    CUSTOM("自定义", "自定义");

    val displayName: String get() = shortLabel
}

/**
 * 内置多元流派音乐人专属主题枚举（涵盖华语、欧美、K-Pop、日音，同时支持 JSON 自定义主题）
 */
@Serializable
enum class ArtistTheme(
    val displayName: String,
    val artistName: String,
    val albumConcept: String,
    val subtitle: String,
    val badgeText: String,
    val genre: MusicGenre = MusicGenre.JPOP,
    val isDarkPreset: Boolean = true
) {
    ZTMY(
        displayName = "真夜霓虹",
        artistName = "ずっと真夜中でいいのに。",
        albumConcept = "ACAね · 深夜电台",
        subtitle = "ずっと真夜中でいいのに。· 深夜霓虹",
        badgeText = "ZTMY · MIDNIGHT",
        genre = MusicGenre.JPOP,
        isDarkPreset = true
    ),
    YORUSHIKA(
        displayName = "盗作之夏",
        artistName = "ヨルシカ (Yorushika)",
        albumConcept = "n-buna & suis · 夏日晴空",
        subtitle = "ヨルシカ · 晨雾晴岚手记",
        badgeText = "YORUSHIKA · SUMMER",
        genre = MusicGenre.JPOP,
        isDarkPreset = false
    ),
    FUJII_KAZE(
        displayName = "落日微风",
        artistName = "藤井 風 (Fujii Kaze)",
        albumConcept = "HEHN RECORDS · 暖调胶片",
        subtitle = "藤井风 · 暖风海盐松弛",
        badgeText = "KAZE · GROOVE",
        genre = MusicGenre.JPOP,
        isDarkPreset = false
    ),
    JAY_CHOU(
        displayName = "叶惠美·范特西",
        artistName = "周杰伦 (Jay Chou)",
        albumConcept = "JVR Music · 复古摩卡金",
        subtitle = "周杰伦 · 暖金复古胶片",
        badgeText = "JAY · FANTASY",
        genre = MusicGenre.MANDOPOP,
        isDarkPreset = false
    ),
    DAVID_TAO(
        displayName = "黑色柳丁",
        artistName = "陶喆 (David Tao)",
        albumConcept = "Shock Records · 黑色柳丁",
        subtitle = "陶喆 · 暗夜琥珀摇滚",
        badgeText = "TAO · SOUL R&B",
        genre = MusicGenre.MANDOPOP,
        isDarkPreset = true
    ),
    FAYE_WONG(
        displayName = "菲林夜色",
        artistName = "王菲 (Faye Wong)",
        albumConcept = "浮躁 & 寓言 · 胶片翡翠",
        subtitle = "王菲 · 胶片青绿暗房",
        badgeText = "FAYE · FILM NOIR",
        genre = MusicGenre.MANDOPOP,
        isDarkPreset = true
    ),
    EASON_CHAN(
        displayName = "唱片留声",
        artistName = "陈奕迅 (Eason Chan)",
        albumConcept = "U87 & 认了吧 · 复古酒红",
        subtitle = "陈奕迅 · 留声勃艮第红",
        badgeText = "EASON · U87",
        genre = MusicGenre.MANDOPOP,
        isDarkPreset = false
    ),
    TAYLOR_SWIFT(
        displayName = "午夜星辰",
        artistName = "Taylor Swift",
        albumConcept = "Midnights & Lover · 星夜靛蓝",
        subtitle = "Taylor Swift · 午夜深蓝星尘",
        badgeText = "SWIFT · MIDNIGHTS",
        genre = MusicGenre.ENGLISH,
        isDarkPreset = true
    ),
    THE_WEEKND(
        displayName = "余晖幻夜",
        artistName = "The Weeknd",
        albumConcept = "After Hours · 霓虹绯红",
        subtitle = "The Weeknd · 合成波霓虹红",
        badgeText = "XO · AFTER HOURS",
        genre = MusicGenre.ENGLISH,
        isDarkPreset = true
    ),
    FRANK_OCEAN(
        displayName = "白昼画册",
        artistName = "Frank Ocean",
        albumConcept = "Blonde & Channel · 极简松绿",
        subtitle = "Frank Ocean · 极简画册松绿",
        badgeText = "BLONDE · EDITORIAL",
        genre = MusicGenre.ENGLISH,
        isDarkPreset = false
    ),
    LANA_DEL_REY(
        displayName = "海滨胶片",
        artistName = "Lana Del Rey",
        albumConcept = "NFR! & Honeymoon · 加州海湾",
        subtitle = "Lana Del Rey · 加州暮海胶片",
        badgeText = "LANA · WEST COAST",
        genre = MusicGenre.ENGLISH,
        isDarkPreset = false
    ),
    AESPA(
        displayName = "超新星金属",
        artistName = "aespa (에스파)",
        albumConcept = "Armageddon & Whiplash · 银铬紫",
        subtitle = "aespa · 金属未来极光",
        badgeText = "AESPA · SUPERNOVA",
        genre = MusicGenre.KPOP,
        isDarkPreset = true
    ),
    NEWJEANS(
        displayName = "夏日牛仔",
        artistName = "NewJeans (뉴진스)",
        albumConcept = "Get Up & Ditto · Y2K 晴蓝",
        subtitle = "NewJeans · 清透牛仔蓝白",
        badgeText = "NJZ · BUNNIES",
        genre = MusicGenre.KPOP,
        isDarkPreset = false
    ),
    IU(
        displayName = "丁香花语",
        artistName = "IU (아이유)",
        albumConcept = "LILAC & Palette · 晨雾丁香",
        subtitle = "IU · 温柔丁香书信",
        badgeText = "IU · LILAC",
        genre = MusicGenre.KPOP,
        isDarkPreset = false
    ),
    BLACKPINK(
        displayName = "粉墨黑胶",
        artistName = "BLACKPINK (블랙핑크)",
        albumConcept = "BORN PINK · 丝绒玫粉",
        subtitle = "BLACKPINK · 曜黑电光玫粉",
        badgeText = "BP · IN YOUR AREA",
        genre = MusicGenre.KPOP,
        isDarkPreset = true
    ),
    YOASOBI(
        displayName = "群青夜游",
        artistName = "YOASOBI",
        albumConcept = "THE BOOK · 群青星海",
        subtitle = "YOASOBI · 深夜群青电音",
        badgeText = "YOASOBI · ULTRAMARINE",
        genre = MusicGenre.JPOP,
        isDarkPreset = true
    ),
    CUSTOM_JSON(
        displayName = "自定义主题",
        artistName = "Custom Theme",
        albumConcept = "自定义配色主题",
        subtitle = "由 AI 协助或手动创建的个性化主题",
        badgeText = "CUSTOM · THEME",
        genre = MusicGenre.CUSTOM,
        isDarkPreset = true
    );

    val defaultStyleSpec: ThemeStyleSpec
        get() = when (this) {
            JAY_CHOU -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SERIF,
                courseCardStyle = CourseCardStyle.SOFT_TINT,
                gridStyle = GridStyle.DOT_MATRIX,
                cornerStyle = CornerStyle.STANDARD
            )
            DAVID_TAO -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.GROTESK,
                courseCardStyle = CourseCardStyle.LEFT_RAIL,
                gridStyle = GridStyle.DASHED_TRACK,
                cornerStyle = CornerStyle.STANDARD
            )
            FAYE_WONG -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SERIF,
                courseCardStyle = CourseCardStyle.EDITORIAL_OUTLINE,
                gridStyle = GridStyle.HAIRLINE,
                cornerStyle = CornerStyle.STANDARD
            )
            EASON_CHAN -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SERIF,
                courseCardStyle = CourseCardStyle.LEFT_RAIL,
                gridStyle = GridStyle.HAIRLINE,
                cornerStyle = CornerStyle.STANDARD
            )
            TAYLOR_SWIFT -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SERIF,
                courseCardStyle = CourseCardStyle.SOLID_ALBUM,
                gridStyle = GridStyle.HAIRLINE,
                cornerStyle = CornerStyle.SOFT
            )
            THE_WEEKND -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.GROTESK,
                courseCardStyle = CourseCardStyle.SOLID_ALBUM,
                gridStyle = GridStyle.DASHED_TRACK,
                cornerStyle = CornerStyle.SHARP
            )
            FRANK_OCEAN -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.GROTESK,
                courseCardStyle = CourseCardStyle.EDITORIAL_OUTLINE,
                gridStyle = GridStyle.DOT_MATRIX,
                cornerStyle = CornerStyle.SHARP
            )
            LANA_DEL_REY -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SERIF,
                courseCardStyle = CourseCardStyle.SOFT_TINT,
                gridStyle = GridStyle.DOT_MATRIX,
                cornerStyle = CornerStyle.SOFT
            )
            AESPA -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.MONO,
                courseCardStyle = CourseCardStyle.SOLID_ALBUM,
                gridStyle = GridStyle.DASHED_TRACK,
                cornerStyle = CornerStyle.SHARP
            )
            NEWJEANS -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SANS,
                courseCardStyle = CourseCardStyle.SOFT_TINT,
                gridStyle = GridStyle.DOT_MATRIX,
                cornerStyle = CornerStyle.SOFT
            )
            IU -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SERIF,
                courseCardStyle = CourseCardStyle.EDITORIAL_OUTLINE,
                gridStyle = GridStyle.HAIRLINE,
                cornerStyle = CornerStyle.SOFT
            )
            BLACKPINK -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.GROTESK,
                courseCardStyle = CourseCardStyle.LEFT_RAIL,
                gridStyle = GridStyle.HAIRLINE,
                cornerStyle = CornerStyle.SHARP
            )
            ZTMY -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.GROTESK,
                courseCardStyle = CourseCardStyle.LEFT_RAIL,
                gridStyle = GridStyle.DASHED_TRACK,
                cornerStyle = CornerStyle.SHARP
            )
            YORUSHIKA -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SERIF,
                courseCardStyle = CourseCardStyle.EDITORIAL_OUTLINE,
                gridStyle = GridStyle.DOT_MATRIX,
                cornerStyle = CornerStyle.STANDARD
            )
            FUJII_KAZE -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SANS,
                courseCardStyle = CourseCardStyle.SOFT_TINT,
                gridStyle = GridStyle.HAIRLINE,
                cornerStyle = CornerStyle.SOFT
            )
            YOASOBI -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.MONO,
                courseCardStyle = CourseCardStyle.SOLID_ALBUM,
                gridStyle = GridStyle.DOT_MATRIX,
                cornerStyle = CornerStyle.STANDARD
            )
            CUSTOM_JSON -> ThemeStyleSpec(
                fontPreset = ThemeFontPreset.SANS,
                courseCardStyle = CourseCardStyle.SOFT_TINT,
                gridStyle = GridStyle.HAIRLINE,
                cornerStyle = CornerStyle.STANDARD
            )
        }

    companion object {
        val builtInThemes: List<ArtistTheme> = listOf(
            JAY_CHOU,
            DAVID_TAO,
            FAYE_WONG,
            EASON_CHAN,
            TAYLOR_SWIFT,
            THE_WEEKND,
            FRANK_OCEAN,
            LANA_DEL_REY,
            AESPA,
            NEWJEANS,
            IU,
            BLACKPINK,
            ZTMY,
            YORUSHIKA,
            FUJII_KAZE,
            YOASOBI
        )
    }
}

/**
 * 界面质感风格枚举：
 * CLASSIC: 经典质感（专辑拟物、实体边框、原生极简）
 * GLASS: 液态玻璃（类 iOS 18 拟态磨砂玻璃、晶莹通透、高光倒角折射、悬浮毛玻璃 Dock 栏与环境光晕）
 */
@Serializable
enum class UiStyle(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val badge: String
) {
    CLASSIC(
        id = "classic",
        displayName = "经典质感",
        subtitle = "专辑拟物 · 原生极简",
        badge = "CLASSIC"
    ),
    GLASS(
        id = "glass",
        displayName = "液态玻璃",
        subtitle = "类 iOS 18 · 晶莹通透 · 高光折射",
        badge = "LIQUID GLASS"
    )
}

/**
 * 自定义主题中的歌词条目（方便用户让 DeepSeek 等 AI 一并生成代表作歌词）
 */
@Serializable
data class CustomLyricItem(
    val songTitle: String,
    val japaneseLyric: String,
    val chineseTranslation: String = ""
)

/**
 * 可通过 JSON 文件导入/导出的自定义主题完整配置模型
 * 用户可直接复制模板发给 DeepSeek 等免费 AI 修改配色与歌词后导入《课轨》
 */
@Serializable
data class CustomThemeConfig(
    // 主题唯一标识（由 App 在新建时自动分配，AI 无需填写）
    val id: String = "",
    val themeName: String = "群青夜游",
    val artistName: String = "YOASOBI",
    val subtitle: String = "深海群青与霓虹星蓝配色",
    val isDark: Boolean = true,
    val fontStyle: String = "SANS", // "SANS" | "SERIF" | "GROTESK" | "MONO"
    val cardCornerDp: Int = 10,
    val backgroundHex: String = "#0B1021",
    val surfaceHex: String = "#151C36",
    val surfaceVariantHex: String = "#1F294D",
    val primaryHex: String = "#38BDF8",
    val secondaryHex: String = "#F43F5E",
    val tertiaryHex: String = "#A855F7",
    val onBackgroundHex: String = "#F1F5F9",
    val onSurfaceHex: String = "#E2E8F0",
    val mutedTextHex: String = "#94A3B8",
    val borderHex: String = "#2E3B66",
    val trackBackgroundHexList: List<String> = listOf(
        "#172554",
        "#3B0764",
        "#4C0519",
        "#064E3B",
        "#312E81",
        "#451A03"
    ),
    val trackAccentHexList: List<String> = listOf(
        "#38BDF8",
        "#C084FC",
        "#FB7185",
        "#34D399",
        "#818CF8",
        "#FBBF24"
    ),
    val customLyrics: List<CustomLyricItem> = listOf(
        CustomLyricItem(
            songTitle = "群青",
            japaneseLyric = "知らず知らず隠してた、本当の声を響かせてよ、ほら。",
            chineseTranslation = "将不知不觉间隐藏起来的、真正的声音响彻出来吧。"
        ),
        CustomLyricItem(
            songTitle = "夜に駆ける",
            japaneseLyric = "騒がしい日々に笑えない君に、思いつく限り眩しい明日を。",
            chineseTranslation = "致在喧嚣日常中难以展露笑颜的你，献上我所能想到最耀眼的明天。"
        )
    ),
    val courseCardStyle: String = "SOFT_TINT",
    val gridStyle: String = "HAIRLINE"
)

/**
 * 主题字体样式库（含 4 套独立可变拉丁+数字字体族，中文无损回退对应系统黑/宋体）
 */
@Serializable
enum class ThemeFontPreset(
    val code: String,
    val displayName: String,
    val moodTag: String
) {
    SANS("SANS", "现代黑体", "简洁现代"),
    SERIF("SERIF", "杂志衬线", "文艺黑胶"),
    GROTESK("GROTESK", "复古潮黑", "律动几何"),
    MONO("MONO", "精密等宽", "音轨仪器");

    companion object {
        fun fromCode(raw: String?): ThemeFontPreset = when (raw?.trim()?.uppercase()) {
            "SERIF" -> SERIF
            "GROTESK" -> GROTESK
            "MONO" -> MONO
            else -> SANS
        }
    }
}

/**
 * 周课表课程块视觉样式库
 */
@Serializable
enum class CourseCardStyle(
    val code: String,
    val displayName: String
) {
    SOFT_TINT("SOFT_TINT", "柔和色面"),
    LEFT_RAIL("LEFT_RAIL", "侧边色轨"),
    EDITORIAL_OUTLINE("EDITORIAL_OUTLINE", "杂志线框"),
    SOLID_ALBUM("SOLID_ALBUM", "浓彩实色");

    companion object {
        fun fromCode(raw: String?): CourseCardStyle = when (raw?.trim()?.uppercase()) {
            "LEFT_RAIL" -> LEFT_RAIL
            "EDITORIAL_OUTLINE" -> EDITORIAL_OUTLINE
            "SOLID_ALBUM" -> SOLID_ALBUM
            else -> SOFT_TINT
        }
    }
}

/**
 * 周课表网格背景样式库
 */
@Serializable
enum class GridStyle(
    val code: String,
    val displayName: String
) {
    HAIRLINE("HAIRLINE", "极简横线"),
    DOT_MATRIX("DOT_MATRIX", "手帐点阵"),
    DASHED_TRACK("DASHED_TRACK", "音轨虚线");

    companion object {
        fun fromCode(raw: String?): GridStyle = when (raw?.trim()?.uppercase()) {
            "DOT_MATRIX" -> DOT_MATRIX
            "DASHED_TRACK" -> DASHED_TRACK
            else -> HAIRLINE
        }
    }
}

/**
 * 全局卡片与课块圆角形态档位
 */
@Serializable
enum class CornerStyle(
    val code: String,
    val displayName: String,
    val cellDp: Int,
    val containerDp: Int
) {
    SHARP("SHARP", "利落", cellDp = 6, containerDp = 12),
    STANDARD("STANDARD", "标准", cellDp = 9, containerDp = 16),
    SOFT("SOFT", "温润", cellDp = 13, containerDp = 22);

    companion object {
        fun fromCode(raw: String?): CornerStyle = when (raw?.trim()?.uppercase()) {
            "SHARP" -> SHARP
            "SOFT" -> SOFT
            else -> STANDARD
        }

        fun fromNullableCode(raw: String?): CornerStyle? = when (raw?.trim()?.uppercase()) {
            "SHARP" -> SHARP
            "STANDARD" -> STANDARD
            "SOFT" -> SOFT
            else -> null
        }

        fun fromDp(dp: Int): CornerStyle = when {
            dp <= 10 -> SHARP
            dp >= 19 -> SOFT
            else -> STANDARD
        }
    }
}

/**
 * 主题完整样式规格（字体 + 课块样式 + 网格样式 + 圆角档位）
 */
@Serializable
data class ThemeStyleSpec(
    val fontPreset: ThemeFontPreset = ThemeFontPreset.SANS,
    val courseCardStyle: CourseCardStyle = CourseCardStyle.SOFT_TINT,
    val gridStyle: GridStyle = GridStyle.HAIRLINE,
    val cornerStyle: CornerStyle = CornerStyle.STANDARD
)

/**
 * 用户全局样式自由覆写（null 字段代表「随主题自动匹配」）
 */
@Serializable
data class ThemeStyleOverride(
    val fontPreset: ThemeFontPreset? = null,
    val courseCardStyle: CourseCardStyle? = null,
    val gridStyle: GridStyle? = null,
    val cornerStyle: CornerStyle? = null
) {
    val isAuto: Boolean
        get() = fontPreset == null &&
            courseCardStyle == null &&
            gridStyle == null &&
            cornerStyle == null
}

/**
 * 单双周枚举
 */
@Serializable
enum class WeekParity(val label: String) {
    ALL("每周"),
    ODD("单周"),
    EVEN("双周");

    fun matchesWeek(week: Int): Boolean = when (this) {
        ALL -> true
        ODD -> week % 2 == 1
        EVEN -> week % 2 == 0
    }
}

/**
 * 课程实体模型
 */
@Serializable
data class CourseItem(
    val id: Long = 0L,
    val name: String,
    val room: String = "",
    val teacher: String = "",
    val dayOfWeek: Int = 1, // 1 = 周一 ... 7 = 周日
    val startSection: Int = 1, // 1..maxSections
    val endSection: Int = 2,   // 1..maxSections
    val startWeek: Int = 1,
    val endWeek: Int = 18,
    val weekParity: WeekParity = WeekParity.ALL,
    val weeksSpec: String = "", // 支持离散周次，如 "2,6,8-9,12-18"
    val trackColorIndex: Int = 0,
    val note: String = ""
) {
    fun isActiveInWeek(week: Int): Boolean {
        val inWeek = if (weeksSpec.isNotBlank()) {
            parseWeeksSpec(weeksSpec).contains(week)
        } else {
            week in startWeek..endWeek
        }
        return inWeek && weekParity.matchesWeek(week)
    }

    fun sectionRangeText(): String {
        return if (startSection == endSection) {
            "%02d 节".format(startSection)
        } else {
            "%02d-%02d 节".format(startSection, endSection)
        }
    }

    fun weekRangeText(): String {
        val paritySuffix = if (weekParity == WeekParity.ALL) "" else "(${weekParity.label})"
        if (weeksSpec.isNotBlank()) {
            return if (weeksSpec.contains("单") || weeksSpec.contains("双")) {
                "${weeksSpec}周"
            } else {
                "${weeksSpec}周$paritySuffix"
            }
        }
        return "${startWeek}-${endWeek}周$paritySuffix"
    }

    companion object {
        fun parseWeeksSpec(spec: String): Set<Int> {
            val result = mutableSetOf<Int>()
            val cleaned = spec
                .replace("周", "")
                .replace("(", "")
                .replace(")", "")
                .replace("（", "")
                .replace("）", "")
                .replace("~", "-")
                .replace("～", "-")
                .replace("—", "-")
                .trim()
            cleaned.split(",", "，").forEach { part ->
                val p = part.trim()
                if (p.contains("-")) {
                    val bounds = p.split("-")
                    val s = bounds.getOrNull(0)?.trim()?.toIntOrNull()
                    val e = bounds.getOrNull(1)?.trim()?.toIntOrNull()
                    if (s != null && e != null && s <= e) {
                        for (w in s..e) result.add(w)
                    }
                } else {
                    p.toIntOrNull()?.let { result.add(it) }
                }
            }
            return result
        }
    }
}

/**
 * 作息时间节次配置
 */
@Serializable
data class TimeSlot(
    val section: Int,
    val startTime: String, // "HH:mm"
    val endTime: String    // "HH:mm"
)

/**
 * 日音歌词日签模型
 */
@Serializable
data class LyricQuote(
    val id: Int,
    val artistTheme: ArtistTheme,
    val songTitle: String,
    val japaneseLyric: String,
    val chineseTranslation: String,
    val moodTag: String
)

/**
 * 课程实时播放状态
 */
enum class TrackPlayState {
    UPCOMING,
    NOW_PLAYING,
    COMPLETED
}

/**
 * 今日课轨包装模型
 */
data class TodayTrackUiModel(
    val trackNumber: Int,
    val course: CourseItem,
    val startTime: String,
    val endTime: String,
    val playState: TrackPlayState,
    val progressFraction: Float,
    val minutesUntilStartOrEnd: Int
)

/**
 * 高校教务系统导航预设模型（支持扩展全国各大高校）
 */
@Serializable
data class UniversityPortalPreset(
    val id: String,
    val schoolName: String,
    val portalLabel: String,
    val systemType: String,
    val url: String
)

/**
 * 通知栏流体云 / 实况卡片呈现样式
 */
enum class NotificationCardStyle(
    val displayName: String,
    val description: String
) {
    DOT_CARD(
        displayName = "极简点阵流体卡",
        description = "28点进度 · 首行焦点"
    ),
    LIVE_CAPSULE(
        displayName = "状态栏实况胶囊",
        description = "顶部状态栏药丸胶囊"
    )
}

/**
 * 完整课表备份与导出 JSON 模型（包含每日总节数、作息时间表、课程列表与可选自定义主题）
 */
@Serializable
data class ScheduleBackup(
    val version: Int = 2,
    val scheduleName: String = "我的课表",
    val currentWeek: Int = 8,
    val totalWeeks: Int = 18,
    val maxSections: Int = 12,
    val artistTheme: ArtistTheme = ArtistTheme.JAY_CHOU,
    val courses: List<CourseItem> = emptyList(),
    val timeSlots: List<TimeSlot> = DefaultPresets.defaultTimeSlots,
    val customTheme: CustomThemeConfig? = null
)

/**
 * 课表展示视图模式（周课表网格 / 单日时间轴视图）
 */
enum class ScheduleViewMode(val label: String) {
    WEEK("周"),
    DAY("日")
}

/**
 * 应用内悬浮胶囊消息语义等级
 */
enum class BannerMessageType {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

/**
 * 应用内悬浮胶囊消息模型（唯一 id 确保同文连续触发也可重置计时并立即展示）
 */
data class AppBannerMessage(
    val id: Long,
    val text: String,
    val type: BannerMessageType = BannerMessageType.INFO
)
