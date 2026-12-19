package com.classtrack.app.data.model

/**
 * 预置高校标准作息时间表、四大流派 16 位音乐人双语歌词签、高校教务入口目录及默认配置
 */
object DefaultPresets {

    /**
     * 全国代表性高校教务系统预置目录（支持强智、正方/新正方、青果、树维/URP、金智等主流厂商）
     */
    val universityPortals: List<UniversityPortalPreset> = listOf(
        UniversityPortalPreset(
            id = "bjfu_jwxt",
            schoolName = "北京林业大学",
            portalLabel = "北林教务系统",
            systemType = "强智教务",
            url = "http://newjwxt.bjfu.edu.cn"
        ),
        UniversityPortalPreset(
            id = "uibe_jwxt",
            schoolName = "对外经济贸易大学",
            portalLabel = "UIBE综合教务管理系统",
            systemType = "强智教务",
            url = "http://zhjw.uibe.edu.cn"
        ),
        UniversityPortalPreset(
            id = "uibe_bkjw",
            schoolName = "对外经济贸易大学",
            portalLabel = "UIBE本科教务课表 (bkjw新端)",
            systemType = "UIBE本科教务",
            url = "https://bkjw.uibe.edu.cn"
        ),
        UniversityPortalPreset(
            id = "cau_jwxt",
            schoolName = "中国农业大学",
            portalLabel = "中农大本科生教务系统",
            systemType = "强智/综合教务",
            url = "http://jwxt.cau.edu.cn"
        ),
        UniversityPortalPreset(
            id = "bupt_jwxt",
            schoolName = "北京邮电大学",
            portalLabel = "北邮教学管理信息系统",
            systemType = "正方/综合教务",
            url = "https://jwxt.bupt.edu.cn"
        ),
        UniversityPortalPreset(
            id = "buaa_jwxt",
            schoolName = "北京航空航天大学",
            portalLabel = "北航本科教务系统",
            systemType = "综合教务",
            url = "https://jwxt.buaa.edu.cn"
        ),
        UniversityPortalPreset(
            id = "bit_jwxt",
            schoolName = "北京理工大学",
            portalLabel = "北理工本硕博一体化教务",
            systemType = "金智/综合教务",
            url = "https://jxzxehallapp.bit.edu.cn"
        ),
        UniversityPortalPreset(
            id = "ruc_jwxt",
            schoolName = "中国人民大学",
            portalLabel = "人大微师生教务系统",
            systemType = "金智/综合教务",
            url = "https://jw.ruc.edu.cn"
        ),
        UniversityPortalPreset(
            id = "bnu_jwxt",
            schoolName = "北京师范大学",
            portalLabel = "北师大教务网络管理系统",
            systemType = "青果教务",
            url = "http://zyfw.bnu.edu.cn"
        ),
        UniversityPortalPreset(
            id = "ustb_jwxt",
            schoolName = "北京科技大学",
            portalLabel = "北科大本科教学网",
            systemType = "强智教务",
            url = "https://jwgl.ustb.edu.cn"
        ),
        UniversityPortalPreset(
            id = "bjtu_jwxt",
            schoolName = "北京交通大学",
            portalLabel = "北交大本研一体化教务",
            systemType = "树维/URP",
            url = "https://aa.bjtu.edu.cn"
        ),
        UniversityPortalPreset(
            id = "zju_jwxt",
            schoolName = "浙江大学",
            portalLabel = "浙大现代教务管理系统",
            systemType = "新正方教务",
            url = "http://jwbinfosys.zju.edu.cn"
        ),
        UniversityPortalPreset(
            id = "whu_jwxt",
            schoolName = "武汉大学",
            portalLabel = "武大本科生教务管理系统",
            systemType = "新正方/综合教务",
            url = "https://cas.whu.edu.cn/authserver/login?service=https%3A%2F%2Fjwgl.whu.edu.cn"
        ),
        UniversityPortalPreset(
            id = "hust_jwxt",
            schoolName = "华中科技大学",
            portalLabel = "华科大本科教务系统",
            systemType = "综合教务",
            url = "http://hub.m.hust.edu.cn"
        ),
        UniversityPortalPreset(
            id = "fudan_jwxt",
            schoolName = "复旦大学",
            portalLabel = "复旦教务管理系统",
            systemType = "复旦教务",
            url = "https://jwfw.fudan.edu.cn"
        ),
        UniversityPortalPreset(
            id = "sjtu_jwxt",
            schoolName = "上海交通大学",
            portalLabel = "上交大教学信息服务网",
            systemType = "上交综合教务",
            url = "https://i.sjtu.edu.cn"
        ),
        UniversityPortalPreset(
            id = "nju_jwxt",
            schoolName = "南京大学",
            portalLabel = "南大教务信息管理系统",
            systemType = "南京大学教务",
            url = "https://jw.nju.edu.cn"
        )
    )

    val defaultTimeSlots: List<TimeSlot> = listOf(
        TimeSlot(1, "08:00", "08:45"),
        TimeSlot(2, "08:50", "09:35"),
        TimeSlot(3, "09:50", "10:35"),
        TimeSlot(4, "10:40", "11:25"),
        TimeSlot(5, "11:30", "12:15"),
        TimeSlot(6, "13:30", "14:15"),
        TimeSlot(7, "14:20", "15:05"),
        TimeSlot(8, "15:20", "16:05"),
        TimeSlot(9, "16:10", "16:55"),
        TimeSlot(10, "18:30", "19:15"),
        TimeSlot(11, "19:20", "20:05"),
        TimeSlot(12, "20:10", "20:55")
    )

    val defaultLyrics: List<LyricQuote> = listOf(
        // ZTMY ずっと真夜中でいいのに。
        LyricQuote(
            id = 1,
            artistTheme = ArtistTheme.ZTMY,
            songTitle = "秒針を噛む",
            japaneseLyric = "このまま奪って隠して忘れたい、分かり合う○と×もなくて。",
            chineseTranslation = "真想就这样夺走、藏起然后忘却，连彼此理解的对错都不复存在。",
            moodTag = "深夜电台 · Track 01"
        ),
        LyricQuote(
            id = 2,
            artistTheme = ArtistTheme.ZTMY,
            songTitle = "お勉強しといてよ",
            japaneseLyric = "理性的な感情論が綺麗で、また迷ってしまうけど。",
            chineseTranslation = "理性的感情论太过漂亮，让人不知不觉又陷入迷惘（记得好好学习哦）。",
            moodTag = "早八觉醒 · Study Mode"
        ),
        LyricQuote(
            id = 3,
            artistTheme = ArtistTheme.ZTMY,
            songTitle = "あいつら全員同窓会",
            japaneseLyric = "どうでもいいから置いてった、どうでもいいから進んでった。",
            chineseTranslation = "因为怎样都无所谓所以抛在脑后，因为怎样都无所谓所以大步向前。",
            moodTag = "课间律动 · Slap Bass"
        ),
        LyricQuote(
            id = 4,
            artistTheme = ArtistTheme.ZTMY,
            songTitle = "綺羅キラー (feat. Mori Calliope)",
            japaneseLyric = "焦るなよ焦るな、自分だけのテンポで踊ろう。",
            chineseTranslation = "别焦躁啊别焦躁，按属于自己的节拍起舞吧。",
            moodTag = "考前冲刺 · Neon Night"
        ),

        // Yorushika ヨルシカ
        LyricQuote(
            id = 5,
            artistTheme = ArtistTheme.YORUSHIKA,
            songTitle = "晴る",
            japaneseLyric = "晴れに晴れ、花よ咲け、咲いて春のせい。",
            chineseTranslation = "晴空万里，繁花盛放吧，一切都怪这明媚的春天。",
            moodTag = "晴空放课 · Sunny Breeze"
        ),
        LyricQuote(
            id = 6,
            artistTheme = ArtistTheme.YORUSHIKA,
            songTitle = "藍二乗",
            japaneseLyric = "エルマ、君なんだよ、僕だけの芸術は。",
            chineseTranslation = "艾尔玛，唯独你，才是我仅有的艺术啊。",
            moodTag = "文学间奏 · Indigo²"
        ),
        LyricQuote(
            id = 7,
            artistTheme = ArtistTheme.YORUSHIKA,
            songTitle = "春泥棒",
            japaneseLyric = "花見をしよう、散る花びらを拾うように時間を数えよう。",
            chineseTranslation = "去赏花吧，像拾起飘落的花瓣一样，细数流逝的时间。",
            moodTag = "午后小憩 · Spring Thief"
        ),
        LyricQuote(
            id = 8,
            artistTheme = ArtistTheme.YORUSHIKA,
            songTitle = "ただ君に晴れ",
            japaneseLyric = "追いつけないまま大人になって、君のポケットに夜が咲く。",
            chineseTranslation = "在尚未追赶上之时便已长大成人，你的口袋里绽放出夜色。",
            moodTag = "夏日余晖 · Summer Memo"
        ),

        // Fujii Kaze 藤井 風
        LyricQuote(
            id = 9,
            artistTheme = ArtistTheme.FUJII_KAZE,
            songTitle = "満ちてゆく",
            japaneseLyric = "手を放す、軽くなる、満ちてゆく。",
            chineseTranslation = "放开双手，变得轻盈，内心便渐渐充盈满溢。",
            moodTag = "松弛时刻 · Overflowing"
        ),
        LyricQuote(
            id = 10,
            artistTheme = ArtistTheme.FUJII_KAZE,
            songTitle = "きらり",
            japaneseLyric = "新しい日々も拙い過去も、全部がきらり。",
            chineseTranslation = "无论是崭新的日常还是笨拙的过去，全都闪闪发光。",
            moodTag = "赶课路上 · Kirari Groove"
        ),
        LyricQuote(
            id = 11,
            artistTheme = ArtistTheme.FUJII_KAZE,
            songTitle = "旅路",
            japaneseLyric = "僕らはまだ先の長い旅の中で、何かを爱したり忘れたり。",
            chineseTranslation = "我们仍在漫长的旅途之中，去爱上些什么，又遗忘些什么。",
            moodTag = "傍晚散步 · Sunset Vinyl"
        ),
        LyricQuote(
            id = 12,
            artistTheme = ArtistTheme.FUJII_KAZE,
            songTitle = "花",
            japaneseLyric = "枯れていく今この瞬間も、咲いている。",
            chineseTranslation = "即便在看似凋零的此时此刻，生命也依然在绽放。",
            moodTag = "周末呼吸 · Inner Flower"
        ),

        // Jay Chou 周杰伦
        LyricQuote(
            id = 13,
            artistTheme = ArtistTheme.JAY_CHOU,
            songTitle = "晴天",
            japaneseLyric = "故事的小黄花，从出生那年就飘着，童年的荡秋千，随记忆一直晃到现在。",
            chineseTranslation = "收录于专辑《叶惠美》· 2003",
            moodTag = "叶惠美"
        ),
        LyricQuote(
            id = 14,
            artistTheme = ArtistTheme.JAY_CHOU,
            songTitle = "以父之名",
            japaneseLyric = "仁慈的父我已坠入，看不见罪的国度，请原谅我的自负。",
            chineseTranslation = "收录于专辑《叶惠美》· 2003",
            moodTag = "叶惠美"
        ),
        LyricQuote(
            id = 15,
            artistTheme = ArtistTheme.JAY_CHOU,
            songTitle = "七里香",
            japaneseLyric = "窗外的麻雀在电线杆上多嘴，你说这一句很有夏天的感觉。",
            chineseTranslation = "收录于专辑《七里香》· 2004",
            moodTag = "七里香"
        ),
        LyricQuote(
            id = 16,
            artistTheme = ArtistTheme.JAY_CHOU,
            songTitle = "夜曲",
            japaneseLyric = "为你弹奏萧邦的夜曲，纪念我死去的爱情，而我为你隐姓埋名，在月光下弹琴。",
            chineseTranslation = "收录于专辑《十一月的萧邦》· 2005",
            moodTag = "十一月的萧邦"
        ),

        // David Tao 陶喆
        LyricQuote(
            id = 17,
            artistTheme = ArtistTheme.DAVID_TAO,
            songTitle = "黑色柳丁",
            japaneseLyric = "今天我心情有一点怪怪的，可是说不出到底为什么，好像有一些悲伤的征兆。",
            chineseTranslation = "收录于专辑《黑色柳丁》· 2002",
            moodTag = "黑色柳丁"
        ),
        LyricQuote(
            id = 18,
            artistTheme = ArtistTheme.DAVID_TAO,
            songTitle = "普通朋友",
            japaneseLyric = "等待，我随时随地在等待，做你感情上的依赖，我没有任何的疑问，这是爱。",
            chineseTranslation = "收录于专辑《I'm OK》· 1999",
            moodTag = "I'm OK"
        ),
        LyricQuote(
            id = 19,
            artistTheme = ArtistTheme.DAVID_TAO,
            songTitle = "流沙",
            japaneseLyric = "爱情好像流沙，我不挣扎，随它去吧，我不害怕。",
            chineseTranslation = "收录于《陶喆同名专辑》· 1997",
            moodTag = "David Tao"
        ),
        LyricQuote(
            id = 20,
            artistTheme = ArtistTheme.DAVID_TAO,
            songTitle = "找自己",
            japaneseLyric = "哗啦啦啦啦啦天在下雨，哗啦啦啦啦啦云在哭泣，哗啦啦啦啦啦滴入我的心。",
            chineseTranslation = "收录于专辑《I'm OK》· 1999",
            moodTag = "I'm OK"
        ),

        // Taylor Swift
        LyricQuote(
            id = 21,
            artistTheme = ArtistTheme.TAYLOR_SWIFT,
            songTitle = "Lavender Haze",
            japaneseLyric = "Meet me at midnight, staring at the ceiling with you, oh you don't ever say too much.",
            chineseTranslation = "午夜时分相见，与你一起凝望天花板，彼此无需言语过多。",
            moodTag = "Midnights"
        ),
        LyricQuote(
            id = 22,
            artistTheme = ArtistTheme.TAYLOR_SWIFT,
            songTitle = "Anti-Hero",
            japaneseLyric = "It's me, hi, I'm the problem, it's me. At tea time, everybody agrees.",
            chineseTranslation = "是我呀，嗨，症结所在就是我自己；喝下午茶时大家都这么赞同。",
            moodTag = "Midnights"
        ),
        LyricQuote(
            id = 23,
            artistTheme = ArtistTheme.TAYLOR_SWIFT,
            songTitle = "Lover",
            japaneseLyric = "Can I go where you go? Can we always be this close forever and ever?",
            chineseTranslation = "你去哪里我都能同行吗？我们能一直这样亲密无间吗？",
            moodTag = "Lover"
        ),
        LyricQuote(
            id = 24,
            artistTheme = ArtistTheme.TAYLOR_SWIFT,
            songTitle = "Cruel Summer",
            japaneseLyric = "Fever dream high in the quiet of the night, you know that I caught it.",
            chineseTranslation = "在寂静夜晚里高烧般的梦境，你知道我早已身陷其中。",
            moodTag = "Lover"
        ),

        // aespa
        LyricQuote(
            id = 25,
            artistTheme = ArtistTheme.AESPA,
            songTitle = "Supernova",
            japaneseLyric = "Event horizon, 사건의 지평선 너머로, Supernova! Nova, can't stop hyperstellar.",
            chineseTranslation = "越过事件视界的彼端，如超新星般耀眼。",
            moodTag = "Armageddon"
        ),
        LyricQuote(
            id = 26,
            artistTheme = ArtistTheme.AESPA,
            songTitle = "Whiplash",
            japaneseLyric = "One look give 'em Whiplash! Beat drop with a big flash, 집중해 좀 더 Think fast.",
            chineseTranslation = "一个眼神便足够凌厉，伴随节奏更专注、更敏锐。",
            moodTag = "Whiplash"
        ),
        LyricQuote(
            id = 27,
            artistTheme = ArtistTheme.AESPA,
            songTitle = "Armageddon",
            japaneseLyric = "I'ma get it done! (Aw, wayo wayo) 널 향해 겨눠 Get it, gone!",
            chineseTranslation = "我会把一切做到位，向着目标直截了当地出发。",
            moodTag = "Armageddon"
        ),
        LyricQuote(
            id = 28,
            artistTheme = ArtistTheme.AESPA,
            songTitle = "Next Level",
            japaneseLyric = "I'm on the Next Level Yeah, 절대적 룰을 지켜, 내 손을 놓지 말아.",
            chineseTranslation = "我已迈向下一阶段，守住既定准则，别松开我的手。",
            moodTag = "Next Level"
        ),

        // Faye Wong 王菲
        LyricQuote(
            id = 29,
            artistTheme = ArtistTheme.FAYE_WONG,
            songTitle = "红豆",
            japaneseLyric = "有时候有时候，我会相信一切有尽头，相聚离开，都有时候。",
            chineseTranslation = "收录于专辑《唱游》· 1998",
            moodTag = "唱游"
        ),
        LyricQuote(
            id = 30,
            artistTheme = ArtistTheme.FAYE_WONG,
            songTitle = "浮躁",
            japaneseLyric = "九月天高人浮躁，一切都还好，只是心情有一点浮躁。",
            chineseTranslation = "收录于专辑《浮躁》· 1996",
            moodTag = "浮躁"
        ),
        LyricQuote(
            id = 31,
            artistTheme = ArtistTheme.FAYE_WONG,
            songTitle = "流年",
            japaneseLyric = "手心忽然长出纠缠的曲线，懂事之前情动以后，长不过一天。",
            chineseTranslation = "收录于《王菲 2001》· 2001",
            moodTag = "寓言 / 流年"
        ),
        LyricQuote(
            id = 32,
            artistTheme = ArtistTheme.FAYE_WONG,
            songTitle = "匆匆那年",
            japaneseLyric = "如果再见不能红着眼，是否还能红着脸。",
            chineseTranslation = "胶片暗房里的青绿记忆 · 电影主题曲",
            moodTag = "Film Noir"
        ),

        // Eason Chan 陈奕迅
        LyricQuote(
            id = 33,
            artistTheme = ArtistTheme.EASON_CHAN,
            songTitle = "浮夸",
            japaneseLyric = "你当我是浮夸吧，夸张只因我很怕，似木头似石头的话，得到注意吗。",
            chineseTranslation = "收录于专辑《U87》· 2005",
            moodTag = "U87"
        ),
        LyricQuote(
            id = 34,
            artistTheme = ArtistTheme.EASON_CHAN,
            songTitle = "富士山下",
            japaneseLyric = "谁都只得那双手，靠拥抱亦难为你拥有，要拥有必先懂失去怎接受。",
            chineseTranslation = "收录于专辑《What's Going On...?》· 2006",
            moodTag = "留声手记"
        ),
        LyricQuote(
            id = 35,
            artistTheme = ArtistTheme.EASON_CHAN,
            songTitle = "好久不见",
            japaneseLyric = "你会不会忽然的出现，在街角的咖啡店，我会带着笑脸挥手寒暄。",
            chineseTranslation = "收录于专辑《认了吧》· 2007",
            moodTag = "认了吧"
        ),
        LyricQuote(
            id = 36,
            artistTheme = ArtistTheme.EASON_CHAN,
            songTitle = "陀飞轮",
            japaneseLyric = "曾付出几多心跳，来换取一堆堆的发票，人值得命中减少几秒，多买一只表。",
            chineseTranslation = "收录于专辑《Time Flies》· 2010",
            moodTag = "Time Flies"
        ),

        // The Weeknd
        LyricQuote(
            id = 37,
            artistTheme = ArtistTheme.THE_WEEKND,
            songTitle = "Blinding Lights",
            japaneseLyric = "I said, ooh, I'm blinded by the lights, no, I can't sleep until I feel your touch.",
            chineseTranslation = "穿过夜色霓虹的合成波节拍，保持清醒继续前行。",
            moodTag = "After Hours"
        ),
        LyricQuote(
            id = 38,
            artistTheme = ArtistTheme.THE_WEEKND,
            songTitle = "Save Your Tears",
            japaneseLyric = "Take me back 'cause I wanna stay, save your tears for another day.",
            chineseTranslation = "收录于专辑《After Hours》· 2020",
            moodTag = "After Hours"
        ),
        LyricQuote(
            id = 39,
            artistTheme = ArtistTheme.THE_WEEKND,
            songTitle = "Starboy",
            japaneseLyric = "Look what you've done, I'm a starboy running through the neon city night.",
            chineseTranslation = "收录于专辑《Starboy》· 2016",
            moodTag = "Starboy"
        ),
        LyricQuote(
            id = 40,
            artistTheme = ArtistTheme.THE_WEEKND,
            songTitle = "Out of Time",
            japaneseLyric = "And I remember when I held you, you begged me with your drowning eyes to stay.",
            chineseTranslation = "收录于专辑《Dawn FM》· 2022",
            moodTag = "Dawn FM"
        ),

        // Frank Ocean
        LyricQuote(
            id = 41,
            artistTheme = ArtistTheme.FRANK_OCEAN,
            songTitle = "Ivy",
            japaneseLyric = "I thought that I was dreaming when you said you loved me.",
            chineseTranslation = "收录于专辑《Blonde》· 2016",
            moodTag = "Blonde"
        ),
        LyricQuote(
            id = 42,
            artistTheme = ArtistTheme.FRANK_OCEAN,
            songTitle = "Pink + White",
            japaneseLyric = "That's the way everyday goes, every time we have no control.",
            chineseTranslation = "夏日午后的粉白天空与松林斜阳 · 《Blonde》",
            moodTag = "Blonde"
        ),
        LyricQuote(
            id = 43,
            artistTheme = ArtistTheme.FRANK_OCEAN,
            songTitle = "Nights",
            japaneseLyric = "Every night fucks every day up, every day patches the night up.",
            chineseTranslation = "白昼与夜幕无缝切换的鼓点分割线 · 《Blonde》",
            moodTag = "Blonde"
        ),
        LyricQuote(
            id = 44,
            artistTheme = ArtistTheme.FRANK_OCEAN,
            songTitle = "Thinkin Bout You",
            japaneseLyric = "A tornado flew around my room before you came, excuse the mess it made.",
            chineseTranslation = "收录于专辑《channel ORANGE》· 2012",
            moodTag = "channel ORANGE"
        ),

        // Lana Del Rey
        LyricQuote(
            id = 45,
            artistTheme = ArtistTheme.LANA_DEL_REY,
            songTitle = "Mariners Apartment Complex",
            japaneseLyric = "You lose your way, just take my hand, you're lost at sea, then I'll command your boat to me again.",
            chineseTranslation = "收录于专辑《Norman Fucking Rockwell!》· 2019",
            moodTag = "NFR!"
        ),
        LyricQuote(
            id = 46,
            artistTheme = ArtistTheme.LANA_DEL_REY,
            songTitle = "Young and Beautiful",
            japaneseLyric = "Will you still love me when I'm no longer young and beautiful?",
            chineseTranslation = "复古胶片弦乐与加州金色晚风 · 2013",
            moodTag = "West Coast"
        ),
        LyricQuote(
            id = 47,
            artistTheme = ArtistTheme.LANA_DEL_REY,
            songTitle = "Venice Bitch",
            japaneseLyric = "Oh God, miss you on my lips, it's me, your little Venice bitch.",
            chineseTranslation = "威尼斯海滩的九分钟迷幻吉他尾奏 · 《NFR!》",
            moodTag = "Venice Beach"
        ),
        LyricQuote(
            id = 48,
            artistTheme = ArtistTheme.LANA_DEL_REY,
            songTitle = "Say Yes to Heaven",
            japaneseLyric = "If you dance, I'll dance, and if you don't, I'll dance anyway.",
            chineseTranslation = "温柔松弛的海湾暮色民谣 · 2023",
            moodTag = "Honeymoon"
        ),

        // NewJeans
        LyricQuote(
            id = 49,
            artistTheme = ArtistTheme.NEWJEANS,
            songTitle = "Ditto",
            japaneseLyric = "Stay in the middle, like you a little, don't want no riddle, 말해줘 say it back.",
            chineseTranslation = "像冬日清晨便携摄像机拍下的校园回忆 · 《OMG》",
            moodTag = "Ditto"
        ),
        LyricQuote(
            id = 50,
            artistTheme = ArtistTheme.NEWJEANS,
            songTitle = "Hype Boy",
            japaneseLyric = "'Cause I know what you like boy, you're my chemical hype boy.",
            chineseTranslation = "Y2K 晴蓝牛仔与轻快 Synth 贝斯律动 · 《New Jeans》",
            moodTag = "Get Up"
        ),
        LyricQuote(
            id = 51,
            artistTheme = ArtistTheme.NEWJEANS,
            songTitle = "Super Shy",
            japaneseLyric = "I'm super shy, super shy, but wait a minute while I make you mine.",
            chineseTranslation = "收录于迷你二辑《Get Up》· 2023",
            moodTag = "Get Up"
        ),
        LyricQuote(
            id = 52,
            artistTheme = ArtistTheme.NEWJEANS,
            songTitle = "Attention",
            japaneseLyric = "You and me, 내 맘이 보이지, 한참을 쳐다봐, 가까워질 때까지.",
            chineseTranslation = "夏日光影里毫不掩饰的轻盈节奏 · 《New Jeans》",
            moodTag = "Debut EP"
        ),

        // IU 아이유
        LyricQuote(
            id = 53,
            artistTheme = ArtistTheme.IU,
            songTitle = "LILAC (라일락)",
            japaneseLyric = "오 라일락 꽃이 지는 날 goodbye, 이런 결말이 어울려 안녕 꽃잎 같은 안녕.",
            chineseTranslation = "在丁香花飘落的春日，用最轻柔的花瓣告别与启程 · 《LILAC》",
            moodTag = "LILAC"
        ),
        LyricQuote(
            id = 54,
            artistTheme = ArtistTheme.IU,
            songTitle = "Palette (팔레트)",
            japaneseLyric = "I like it, I'm twenty five, 날 좋아하는 거 알아.",
            chineseTranslation = "比起紫罗兰更喜欢淡淡的紫红，此刻刚好认识自己 · 《Palette》",
            moodTag = "Palette"
        ),
        LyricQuote(
            id = 55,
            artistTheme = ArtistTheme.IU,
            songTitle = "Blueming",
            japaneseLyric = "우리의 네모 칸은 bloom, 엄지손가락으로 장미꽃을 피워.",
            chineseTranslation = "方寸屏幕间盛开的蓝色玫瑰 · 《Love poem》",
            moodTag = "Love poem"
        ),
        LyricQuote(
            id = 56,
            artistTheme = ArtistTheme.IU,
            songTitle = "밤편지 (Through the Night)",
            japaneseLyric = "이 밤 그날의 반딧불을 당신의 창 가까이 보낼게요.",
            chineseTranslation = "今夜会把那一天的萤火虫，悄悄送到你的窗边。",
            moodTag = "夜信"
        ),

        // BLACKPINK
        LyricQuote(
            id = 57,
            artistTheme = ArtistTheme.BLACKPINK,
            songTitle = "Pink Venom",
            japaneseLyric = "Kick in the door, waving the coco, 팝콘이나 챙겨 껴들 생각 말고.",
            chineseTranslation = "黑胶底色上锋利绽放的玫粉电光 · 《BORN PINK》",
            moodTag = "BORN PINK"
        ),
        LyricQuote(
            id = 58,
            artistTheme = ArtistTheme.BLACKPINK,
            songTitle = "Shut Down",
            japaneseLyric = "Keep watching me shut it down,BLACKPINK in your area.",
            chineseTranslation = "古典帕格尼尼小提琴与硬核重低音的丝绒碰撞 · 《BORN PINK》",
            moodTag = "BORN PINK"
        ),
        LyricQuote(
            id = 59,
            artistTheme = ArtistTheme.BLACKPINK,
            songTitle = "Lovesick Girls",
            japaneseLyric = "We are the lovesick girls, 네 멋대로 내 사랑을 끝낼 순 없어.",
            chineseTranslation = "收录于正规一辑《THE ALBUM》· 2020",
            moodTag = "THE ALBUM"
        ),
        LyricQuote(
            id = 60,
            artistTheme = ArtistTheme.BLACKPINK,
            songTitle = "How You Like That",
            japaneseLyric = "Look up in the sky, it's a bird, it's a plane, bring out your boss.",
            chineseTranslation = "在暗夜舞台光束中迎风而立 · 《THE ALBUM》",
            moodTag = "THE ALBUM"
        ),

        // YOASOBI
        LyricQuote(
            id = 61,
            artistTheme = ArtistTheme.YOASOBI,
            songTitle = "群青",
            japaneseLyric = "知らず知らず隠してた、本当の声を響かせてよ、ほら。",
            chineseTranslation = "将不知不觉间隐藏起来的、真正的声音响彻出来吧 · 《THE BOOK》",
            moodTag = "THE BOOK"
        ),
        LyricQuote(
            id = 62,
            artistTheme = ArtistTheme.YOASOBI,
            songTitle = "夜に駆ける",
            japaneseLyric = "騒がしい日々に笑えない君に、思いつく限り眩しい明日を。",
            chineseTranslation = "致在喧嚣日常中难以展露笑颜的你，献上最耀眼的明天。",
            moodTag = "夜驱"
        ),
        LyricQuote(
            id = 63,
            artistTheme = ArtistTheme.YOASOBI,
            songTitle = "アイドル",
            japaneseLyric = "誰も彼も虜にしていく、その瞳が完璧な嘘だとしても。",
            chineseTranslation = "收录于 EP《THE BOOK 3》· 2023",
            moodTag = "THE BOOK 3"
        ),
        LyricQuote(
            id = 64,
            artistTheme = ArtistTheme.YOASOBI,
            songTitle = "ハルジオン",
            japaneseLyric = "過ぎてゆく時間の中、あなたを思い出すたび強くなれる。",
            chineseTranslation = "在流逝的时光之中，每次想起便多一份笃定 · 《THE BOOK》",
            moodTag = "Spring Fleabane"
        )
    )

    /**
     * 初始默认课程列表为空。
     * 用户需通过教务系统导入、课表文件导入或手动添加来创建自己的课程。
     */
    val sampleCourses: List<CourseItem> = emptyList()
}
