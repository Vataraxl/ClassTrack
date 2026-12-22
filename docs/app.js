// ============================================================
// 1. 精确取自 ClassTrack v2.0.0 源码的 16 套音乐人专辑主题（4 流派 × 各 4 套）与预置高校数据
// ============================================================
const FONT_PRESET_LABELS = {
  sans: '无衬线',
  grotesk: '几何黑体',
  serif: '杂志衬线',
  mono: '科技等宽'
};

const CARD_STYLE_LABELS = {
  soft_tint: '柔色极简',
  left_rail: '左侧彩条',
  solid_album: '柔光实底',
  editorial_outline: '细描线框'
};

const ARTIST_THEMES = [
  {
    id: 'ZTMY',
    displayName: '真夜霓虹',
    artistName: 'ずっと真夜中でいいのに。',
    badgeText: 'ZTMY · MIDNIGHT',
    genre: 'JPOP',
    genreLabel: '日音',
    fontPreset: 'grotesk',
    cardStyle: 'left_rail',
    isDark: true,
    bg: '#0B0D14',
    surface: '#131722',
    surfaceVariant: '#1C2232',
    primary: '#10E898',
    secondary: '#FF477E',
    tertiary: '#8B5CF6',
    text: '#F3F5FA',
    border: '#232A3E',
    glassBg: 'rgba(19, 23, 34, 0.24)',
    glassBorder: 'rgba(255, 255, 255, 0.22)',
    tracks: ['#1E1B3A', '#0F2E28', '#33182C', '#132842', '#332417', '#1B2436'],
    accents: ['#A78BFA', '#34D399', '#FB7185', '#38BDF8', '#FBBF24', '#818CF8'],
    spectrum: ['#10E898', '#FF477E', '#8B5CF6'],
    lyrics: [
      { song: '秒針を噛む · Track 01', line: 'このまま奪って隠して忘れたい、分かり合う○と×もなくて。' },
      { song: 'お勉強しといてよ · Study Mode', line: '理性的な感情論が綺麗で、また迷ってしまうけど。' }
    ]
  },
  {
    id: 'JAY_CHOU',
    displayName: '叶惠美·范特西',
    artistName: '周杰伦 (Jay Chou)',
    badgeText: 'JAY · FANTASY',
    genre: 'MANDOPOP',
    genreLabel: '华语',
    fontPreset: 'serif',
    cardStyle: 'soft_tint',
    isDark: false,
    bg: '#FAF6EE',
    surface: '#FFFFFF',
    surfaceVariant: '#F2EBDC',
    primary: '#B45309',
    secondary: '#235347',
    tertiary: '#991B1B',
    text: '#211A14',
    border: '#E6DEC8',
    glassBg: 'rgba(255, 252, 246, 0.38)',
    glassBorder: 'rgba(255, 255, 255, 0.92)',
    tracks: ['#FEF3E2', '#E8F3EE', '#FCECEB', '#EDF1F8', '#F5EEF9', '#F4EFE6'],
    accents: ['#B45309', '#1E5643', '#B91C1C', '#2A4E82', '#6B3FA0', '#7C4D25'],
    spectrum: ['#B45309', '#235347', '#991B1B'],
    lyrics: [
      { song: '晴天 · 叶惠美', line: '故事的小黄花，从出生那年就飘着，童年的荡秋千，随记忆一直晃到现在。' },
      { song: '七里香 · 2004', line: '窗外的麻雀在电线杆上多嘴，你说这一句很有夏天的感觉。' }
    ]
  },
  {
    id: 'DAVID_TAO',
    displayName: '黑色柳丁',
    artistName: '陶喆 (David Tao)',
    badgeText: 'TAO · SOUL R&B',
    genre: 'MANDOPOP',
    genreLabel: '华语',
    fontPreset: 'grotesk',
    cardStyle: 'left_rail',
    isDark: true,
    bg: '#0C0D12',
    surface: '#151720',
    surfaceVariant: '#1E2230',
    primary: '#FF6B1A',
    secondary: '#F59E0B',
    tertiary: '#38BDF8',
    text: '#F8F9FC',
    border: '#272C3F',
    glassBg: 'rgba(21, 23, 32, 0.24)',
    glassBorder: 'rgba(255, 255, 255, 0.20)',
    tracks: ['#331C12', '#2E2412', '#122738', '#231834', '#122C24', '#2E1622'],
    accents: ['#FF7A2E', '#FBBF24', '#38BDF8', '#A78BFA', '#34D399', '#FB7185'],
    spectrum: ['#FF6B1A', '#F59E0B', '#38BDF8'],
    lyrics: [
      { song: '黑色柳丁 · 2002', line: '今天我心情有一点怪怪的，可是说不出到底为什么，好像有一些悲伤的征兆。' },
      { song: '普通朋友 · I\'m OK', line: '等待，我随时随地在等待，做你感情上的依赖，我没有任何的疑问，这是爱。' }
    ]
  },
  {
    id: 'FAYE_WONG',
    displayName: '菲林夜色',
    artistName: '王菲 (Faye Wong)',
    badgeText: 'FAYE · FILM NOIR',
    genre: 'MANDOPOP',
    genreLabel: '华语',
    fontPreset: 'serif',
    cardStyle: 'editorial_outline',
    isDark: true,
    bg: '#091113',
    surface: '#111B1E',
    surfaceVariant: '#19272B',
    primary: '#2DD4BF',
    secondary: '#FB7185',
    tertiary: '#FBBF24',
    text: '#F2F8F8',
    border: '#22363B',
    glassBg: 'rgba(17, 27, 30, 0.26)',
    glassBorder: 'rgba(255, 255, 255, 0.22)',
    tracks: ['#0F2D2E', '#331823', '#2E2614', '#132638', '#241C36', '#1A2A28'],
    accents: ['#2DD4BF', '#FB7185', '#FBBF24', '#38BDF8', '#A78BFA', '#34D399'],
    spectrum: ['#2DD4BF', '#FB7185', '#FBBF24'],
    lyrics: [
      { song: '红豆 · 唱游', line: '有时候有时候，我会相信一切有尽头，相聚离开，都有时候。' },
      { song: '浮躁 · 1996', line: '九月天高人浮躁，一切都还好，只是心情有一点浮躁。' }
    ]
  },
  {
    id: 'EASON_CHAN',
    displayName: '唱片留声',
    artistName: '陈奕迅 (Eason Chan)',
    badgeText: 'EASON · U87',
    genre: 'MANDOPOP',
    genreLabel: '华语',
    fontPreset: 'serif',
    cardStyle: 'left_rail',
    isDark: false,
    bg: '#F8F5F2',
    surface: '#FFFFFF',
    surfaceVariant: '#EFEAE4',
    primary: '#9F1239',
    secondary: '#1E4E68',
    tertiary: '#B45309',
    text: '#1D1719',
    border: '#E5DDD6',
    glassBg: 'rgba(255, 253, 250, 0.40)',
    glassBorder: 'rgba(255, 255, 255, 0.92)',
    tracks: ['#FCECEF', '#EAF1F5', '#FBF2E3', '#EBF4EE', '#F2EEF7', '#F4EFEA'],
    accents: ['#9F1239', '#1E4E68', '#B45309', '#1E5F47', '#6D28D9', '#78432A'],
    spectrum: ['#9F1239', '#1E4E68', '#B45309'],
    lyrics: [
      { song: '浮夸 · U87', line: '你当我是浮夸吧，夸张只因我很怕，似木头似石头的话，得到注意吗。' },
      { song: '好久不见 · 认了吧', line: '你会不会忽然的出现，在街角的咖啡店，我会带着笑脸挥手寒暄。' }
    ]
  },
  {
    id: 'TAYLOR_SWIFT',
    displayName: '午夜星辰',
    artistName: 'Taylor Swift',
    badgeText: 'SWIFT · MIDNIGHTS',
    genre: 'ENGLISH',
    genreLabel: '欧美',
    fontPreset: 'serif',
    cardStyle: 'solid_album',
    isDark: true,
    bg: '#0D1226',
    surface: '#151C38',
    surfaceVariant: '#1E284D',
    primary: '#F472B6',
    secondary: '#A78BFA',
    tertiary: '#38BDF8',
    text: '#F8F7FF',
    border: '#283463',
    glassBg: 'rgba(21, 28, 56, 0.24)',
    glassBorder: 'rgba(255, 255, 255, 0.22)',
    tracks: ['#321A36', '#221C42', '#142847', '#143036', '#33261A', '#341827'],
    accents: ['#F472B6', '#C084FC', '#60A5FA', '#2DD4BF', '#FBBF24', '#FB7185'],
    spectrum: ['#F472B6', '#A78BFA', '#38BDF8'],
    lyrics: [
      { song: 'Lavender Haze · Midnights', line: 'Meet me at midnight, staring at the ceiling with you, oh you don\'t ever say too much.' },
      { song: 'Lover · Pastel Sky', line: 'Can I go where you go? Can we always be this close forever and ever?' }
    ]
  },
  {
    id: 'THE_WEEKND',
    displayName: '余晖幻夜',
    artistName: 'The Weeknd',
    badgeText: 'XO · AFTER HOURS',
    genre: 'ENGLISH',
    genreLabel: '欧美',
    fontPreset: 'grotesk',
    cardStyle: 'solid_album',
    isDark: true,
    bg: '#0D090C',
    surface: '#171015',
    surfaceVariant: '#231820',
    primary: '#F43F5E',
    secondary: '#FB923C',
    tertiary: '#A855F7',
    text: '#FAF4F6',
    border: '#35232E',
    glassBg: 'rgba(23, 16, 21, 0.26)',
    glassBorder: 'rgba(255, 255, 255, 0.20)',
    tracks: ['#381321', '#341E12', '#27173A', '#132638', '#112C24', '#2E1A22'],
    accents: ['#FB7185', '#FB923C', '#C084FC', '#38BDF8', '#34D399', '#FBBF24'],
    spectrum: ['#F43F5E', '#FB923C', '#A855F7'],
    lyrics: [
      { song: 'Blinding Lights · After Hours', line: 'I said, ooh, I\'m blinded by the lights, no, I can\'t sleep until I feel your touch.' },
      { song: 'Save Your Tears · 2020', line: 'Take me back \'cause I wanna stay, save your tears for another day.' }
    ]
  },
  {
    id: 'FRANK_OCEAN',
    displayName: '白昼画册',
    artistName: 'Frank Ocean',
    badgeText: 'BLONDE · EDITORIAL',
    genre: 'ENGLISH',
    genreLabel: '欧美',
    fontPreset: 'grotesk',
    cardStyle: 'editorial_outline',
    isDark: false,
    bg: '#F7F6F2',
    surface: '#FFFFFF',
    surfaceVariant: '#ECEBE4',
    primary: '#15803D',
    secondary: '#D9480F',
    tertiary: '#0369A1',
    text: '#161816',
    border: '#DFDDD4',
    glassBg: 'rgba(255, 255, 250, 0.42)',
    glassBorder: 'rgba(255, 255, 255, 0.94)',
    tracks: ['#E7F4EC', '#FCEEE8', '#E9F3FA', '#FAF4E4', '#F1EEF7', '#EDF1EC'],
    accents: ['#15803D', '#C2410C', '#0369A1', '#A16207', '#6D28D9', '#2E5A44'],
    spectrum: ['#15803D', '#D9480F', '#0369A1'],
    lyrics: [
      { song: 'Pink + White · Blonde', line: 'That\'s the way everyday goes, every time we have no control.' },
      { song: 'Ivy · Blonde', line: 'I thought that I was dreaming when you said you loved me.' }
    ]
  },
  {
    id: 'LANA_DEL_REY',
    displayName: '海滨胶片',
    artistName: 'Lana Del Rey',
    badgeText: 'LANA · WEST COAST',
    genre: 'ENGLISH',
    genreLabel: '欧美',
    fontPreset: 'serif',
    cardStyle: 'soft_tint',
    isDark: false,
    bg: '#F5F7FA',
    surface: '#FFFFFF',
    surfaceVariant: '#EAEFF5',
    primary: '#0E7490',
    secondary: '#BE123C',
    tertiary: '#B45309',
    text: '#131C24',
    border: '#DCE4EC',
    glassBg: 'rgba(255, 255, 255, 0.40)',
    glassBorder: 'rgba(255, 255, 255, 0.94)',
    tracks: ['#E6F4F7', '#FCECEF', '#FAF3E4', '#EEF1F9', '#E8F4EF', '#F3EFF6'],
    accents: ['#0E7490', '#BE123C', '#B45309', '#1D4ED8', '#0F766E', '#6B21A8'],
    spectrum: ['#0E7490', '#BE123C', '#B45309'],
    lyrics: [
      { song: 'Young and Beautiful · 2013', line: 'Will you still love me when I\'m no longer young and beautiful?' },
      { song: 'Say Yes to Heaven · Honeymoon', line: 'If you dance, I\'ll dance, and if you don\'t, I\'ll dance anyway.' }
    ]
  },
  {
    id: 'AESPA',
    displayName: '超新星金属',
    artistName: 'aespa (에스파)',
    badgeText: 'AESPA · SUPERNOVA',
    genre: 'KPOP',
    genreLabel: 'K-Pop',
    fontPreset: 'mono',
    cardStyle: 'solid_album',
    isDark: true,
    bg: '#090B10',
    surface: '#121521',
    surfaceVariant: '#1B2032',
    primary: '#C084FC',
    secondary: '#22D3EE',
    tertiary: '#F43F5E',
    text: '#F4F6FB',
    border: '#262D45',
    glassBg: 'rgba(18, 21, 33, 0.24)',
    glassBorder: 'rgba(255, 255, 255, 0.22)',
    tracks: ['#26173E', '#102A36', '#331528', '#17223B', '#122E28', '#2A2136'],
    accents: ['#C084FC', '#22D3EE', '#FB7185', '#818CF8', '#34D399', '#E879F9'],
    spectrum: ['#C084FC', '#22D3EE', '#F43F5E'],
    lyrics: [
      { song: 'Supernova · Hyperstellar', line: 'Event horizon, 사건의 지평선 너머로, Supernova! Nova, can\'t stop hyperstellar.' },
      { song: 'Whiplash · Think Fast', line: 'One look give \'em Whiplash! Beat drop with a big flash, 집중해 좀 더 Think fast.' }
    ]
  },
  {
    id: 'NEWJEANS',
    displayName: '夏日牛仔',
    artistName: 'NewJeans (뉴진스)',
    badgeText: 'NJZ · BUNNIES',
    genre: 'KPOP',
    genreLabel: 'K-Pop',
    fontPreset: 'sans',
    cardStyle: 'soft_tint',
    isDark: false,
    bg: '#F4F8FE',
    surface: '#FFFFFF',
    surfaceVariant: '#E8F0FC',
    primary: '#2563EB',
    secondary: '#DB2777',
    tertiary: '#0D9488',
    text: '#10192B',
    border: '#D9E4F5',
    glassBg: 'rgba(255, 255, 255, 0.42)',
    glassBorder: 'rgba(255, 255, 255, 0.94)',
    tracks: ['#EAF1FE', '#FDECF5', '#E6F7F4', '#FEF6E4', '#EFEFFD', '#E9F6FA'],
    accents: ['#1D4ED8', '#BE185D', '#0F766E', '#B45309', '#4F46E5', '#0284C7'],
    spectrum: ['#2563EB', '#DB2777', '#0D9488'],
    lyrics: [
      { song: 'Ditto · OMG', line: 'Stay in the middle, like you a little, don\'t want no riddle, 말해줘 say it back.' },
      { song: 'Hype Boy · Get Up', line: '\'Cause I know what you like boy, you\'re my chemical hype boy.' }
    ]
  },
  {
    id: 'IU',
    displayName: '丁香花语',
    artistName: 'IU (아이유)',
    badgeText: 'IU · LILAC',
    genre: 'KPOP',
    genreLabel: 'K-Pop',
    fontPreset: 'serif',
    cardStyle: 'editorial_outline',
    isDark: false,
    bg: '#FAF7FC',
    surface: '#FFFFFF',
    surfaceVariant: '#F1EBF7',
    primary: '#7E22CE',
    secondary: '#BE185D',
    tertiary: '#2563EB',
    text: '#1C1524',
    border: '#E5DCF0',
    glassBg: 'rgba(255, 252, 255, 0.42)',
    glassBorder: 'rgba(255, 255, 255, 0.94)',
    tracks: ['#F3ECFC', '#FDECF3', '#ECF2FE', '#E7F5EF', '#FCF3E6', '#F2EFF6'],
    accents: ['#7E22CE', '#BE185D', '#1D4ED8', '#0F766E', '#B45309', '#4338CA'],
    spectrum: ['#7E22CE', '#BE185D', '#2563EB'],
    lyrics: [
      { song: 'LILAC (라일락)', line: '오 라일락 꽃이 지는 날 goodbye, 이런 결말이 어울려 안녕 꽃잎 같은 안녕.' },
      { song: '밤편지 · Through the Night', line: '이 밤 그날의 반딧불을 당신의 창 가까이 보낼게요.' }
    ]
  },
  {
    id: 'BLACKPINK',
    displayName: '粉墨黑胶',
    artistName: 'BLACKPINK (블랙핑크)',
    badgeText: 'BP · IN YOUR AREA',
    genre: 'KPOP',
    genreLabel: 'K-Pop',
    fontPreset: 'grotesk',
    cardStyle: 'left_rail',
    isDark: true,
    bg: '#0B090D',
    surface: '#151119',
    surfaceVariant: '#211A27',
    primary: '#FF4794',
    secondary: '#F9A8D4',
    tertiary: '#38BDF8',
    text: '#FAF5F8',
    border: '#33273A',
    glassBg: 'rgba(21, 17, 25, 0.26)',
    glassBorder: 'rgba(255, 255, 255, 0.22)',
    tracks: ['#361428', '#251836', '#12273B', '#2E2216', '#112C26', '#2B1C28'],
    accents: ['#FF66A8', '#C084FC', '#38BDF8', '#FBBF24', '#34D399', '#F472B6'],
    spectrum: ['#FF4794', '#F9A8D4', '#38BDF8'],
    lyrics: [
      { song: 'Pink Venom · BORN PINK', line: 'Kick in the door, waving the coco, 팝콘이나 챙겨 껴들 생각 말고.' },
      { song: 'Shut Down · BORN PINK', line: 'Keep watching me shut it down, BLACKPINK in your area.' }
    ]
  },
  {
    id: 'YORUSHIKA',
    displayName: '盗作之夏',
    artistName: 'ヨルシカ (Yorushika)',
    badgeText: 'YORUSHIKA · SUMMER',
    genre: 'JPOP',
    genreLabel: '日音',
    fontPreset: 'serif',
    cardStyle: 'editorial_outline',
    isDark: false,
    bg: '#F5F7FA',
    surface: '#FFFFFF',
    surfaceVariant: '#EEF2F7',
    primary: '#2563EB',
    secondary: '#0D9488',
    tertiary: '#E15B45',
    text: '#0F172A',
    border: '#E2E8F0',
    glassBg: 'rgba(255, 255, 255, 0.38)',
    glassBorder: 'rgba(255, 255, 255, 0.94)',
    tracks: ['#EBF3FE', '#E6F7F4', '#FEF0ED', '#EEF0FF', '#FEF7E6', '#EAF6FA'],
    accents: ['#1D4ED8', '#0F766E', '#C2410C', '#4338CA', '#B45309', '#0369A1'],
    spectrum: ['#2563EB', '#0D9488', '#E15B45'],
    lyrics: [
      { song: '晴る · Sunny Breeze', line: '晴れに晴れ、花よ咲け、咲いて春のせい。' },
      { song: '春泥棒 · Spring Thief', line: '花見をしよう、散る花びらを拾うように時間を数えよう。' }
    ]
  },
  {
    id: 'FUJII_KAZE',
    displayName: '落日微风',
    artistName: '藤井 風 (Fujii Kaze)',
    badgeText: 'KAZE · GROOVE',
    genre: 'JPOP',
    genreLabel: '日音',
    fontPreset: 'sans',
    cardStyle: 'soft_tint',
    isDark: false,
    bg: '#F9F6F0',
    surface: '#FFFFFF',
    surfaceVariant: '#F1ECE1',
    primary: '#C54025',
    secondary: '#2B6E4E',
    tertiary: '#C88A4B',
    text: '#1F1A16',
    border: '#E6DFD3',
    glassBg: 'rgba(255, 252, 246, 0.38)',
    glassBorder: 'rgba(255, 255, 255, 0.94)',
    tracks: ['#FCEEE9', '#E7F3EC', '#FBF3E0', '#F2ECF8', '#E8F2F5', '#F5ECE4'],
    accents: ['#C84328', '#1E5E3F', '#9E6B14', '#5E3F7A', '#1F6378', '#7D4829'],
    spectrum: ['#C54025', '#2B6E4E', '#C88A4B'],
    lyrics: [
      { song: '満ちてゆく · Overflowing', line: '手を放す、軽くなる、満ちてゆく。' },
      { song: 'きらり · Kirari Groove', line: '新しい日々も拙い過去も、全部がきらり。' }
    ]
  },
  {
    id: 'YOASOBI',
    displayName: '群青夜游',
    artistName: 'YOASOBI',
    badgeText: 'YOASOBI · ULTRAMARINE',
    genre: 'JPOP',
    genreLabel: '日音',
    fontPreset: 'mono',
    cardStyle: 'solid_album',
    isDark: true,
    bg: '#090F21',
    surface: '#121A33',
    surfaceVariant: '#1B2648',
    primary: '#38BDF8',
    secondary: '#F43F5E',
    tertiary: '#FACC15',
    text: '#F2F6FC',
    border: '#283763',
    glassBg: 'rgba(18, 26, 51, 0.26)',
    glassBorder: 'rgba(255, 255, 255, 0.22)',
    tracks: ['#13284A', '#341529', '#2B2714', '#211A42', '#102E29', '#1A2540'],
    accents: ['#38BDF8', '#FB7185', '#FACC15', '#A78BFA', '#34D399', '#60A5FA'],
    spectrum: ['#38BDF8', '#F43F5E', '#FACC15'],
    lyrics: [
      { song: '群青 · THE BOOK', line: '知らず知らず隠してた、本当の声を響かせてよ、ほら。' },
      { song: '夜に駆ける · 夜驱', line: '騒がしい日々に笑えない君に、思いつく限り眩しい明日を。' }
    ]
  }
];

const ANTIGRAVITY_LIGHT_COLORS = ['#2c64ed', '#f84242', '#ffcf03'];
const ANTIGRAVITY_PAGE_DARK_COLORS = ['#5c8dff', '#ff5b6e', '#ffd43b'];
const ANTIGRAVITY_DARK_COLORS = ['#7189ff', '#3074f9', '#05070e'];

const UNIVERSITY_PORTALS = [
  ['北京林业大学', '强智教务'],
  ['对外经济贸易大学', '强智教务'],
  ['对外经贸 bkjw 新端', 'UIBE 本科教务'],
  ['中国农业大学', '强智/综合'],
  ['北京邮电大学', '正方/综合'],
  ['北京航空航天大学', '综合教务'],
  ['北京理工大学', '金智/综合'],
  ['中国人民大学', '金智/综合'],
  ['北京师范大学', '青果教务'],
  ['北京科技大学', '强智教务'],
  ['北京交通大学', '树维/URP'],
  ['浙江大学', '新正方教务'],
  ['武汉大学', '新正方/综合'],
  ['华中科技大学', '综合教务'],
  ['复旦大学', '复旦教务'],
  ['上海交通大学', '上交综合'],
  ['南京大学', '南大教务']
];

// ============================================================
// 2. 原生 WebGL GLSL 粒子星环引擎 (1:1 复刻 MainParticlesComponent)
// ============================================================
const NOISE_GLSL = `
vec3 mod289(vec3 x) { return x - floor(x * (1.0 / 289.0)) * 289.0; }
vec4 mod289(vec4 x) { return x - floor(x * (1.0 / 289.0)) * 289.0; }
vec4 permute(vec4 x) { return mod289(((x * 34.0) + 1.0) * x); }
vec4 taylorInvSqrt(vec4 r) { return 1.79284291400159 - 0.85373472095314 * r; }
float snoise(vec3 v) {
  const vec2 C = vec2(1.0 / 6.0, 1.0 / 3.0);
  const vec4 D = vec4(0.0, 0.5, 1.0, 2.0);
  vec3 i = floor(v + dot(v, C.yyy));
  vec3 x0 = v - i + dot(i, C.xxx);
  vec3 g = step(x0.yzx, x0.xyz);
  vec3 l = 1.0 - g;
  vec3 i1 = min(g.xyz, l.zxy);
  vec3 i2 = max(g.xyz, l.zxy);
  vec3 x1 = x0 - i1 + C.xxx;
  vec3 x2 = x0 - i2 + C.yyy;
  vec3 x3 = x0 - D.yyy;
  i = mod289(i);
  vec4 p = permute(permute(permute(
    i.z + vec4(0.0, i1.z, i2.z, 1.0))
    + i.y + vec4(0.0, i1.y, i2.y, 1.0))
    + i.x + vec4(0.0, i1.x, i2.x, 1.0));
  float n_ = 0.142857142857;
  vec3 ns = n_ * D.wyz - D.xzx;
  vec4 j = p - 49.0 * floor(p * ns.z * ns.z);
  vec4 x_ = floor(j * ns.z);
  vec4 y_ = floor(j - 7.0 * x_);
  vec4 x = x_ * ns.x + ns.yyyy;
  vec4 y = y_ * ns.x + ns.yyyy;
  vec4 h = 1.0 - abs(x) - abs(y);
  vec4 b0 = vec4(x.xy, y.xy);
  vec4 b1 = vec4(x.zw, y.zw);
  vec4 s0 = floor(b0) * 2.0 + 1.0;
  vec4 s1 = floor(b1) * 2.0 + 1.0;
  vec4 sh = -step(h, vec4(0.0));
  vec4 a0 = b0.xzyw + s0.xzyw * sh.xxyy;
  vec4 a1 = b1.xzyw + s1.xzyw * sh.zzww;
  vec3 p0 = vec3(a0.xy, h.x);
  vec3 p1 = vec3(a0.zw, h.y);
  vec3 p2 = vec3(a1.xy, h.z);
  vec3 p3 = vec3(a1.zw, h.w);
  vec4 norm = taylorInvSqrt(vec4(dot(p0, p0), dot(p1, p1), dot(p2, p2), dot(p3, p3)));
  p0 *= norm.x; p1 *= norm.y; p2 *= norm.z; p3 *= norm.w;
  vec4 m = max(0.6 - vec4(dot(x0, x0), dot(x1, x1), dot(x2, x2), dot(x3, x3)), 0.0);
  m = m * m;
  return 42.0 * dot(m * m, vec4(dot(p0, x0), dot(p1, x1), dot(p2, x2), dot(p3, x3)));
}`;

const VERT_SRC = `
precision highp float;
attribute vec4 aParticle;
uniform float uAspect;
uniform float uPixelRatio;
uniform float uParticleScale;
varying vec2 vLocalPos;
varying float vScale;
varying float vVelocity;

void main() {
  vLocalPos = aParticle.xy;
  vScale = aParticle.z;
  vVelocity = aParticle.w;
  gl_Position = vec4(aParticle.x / uAspect, aParticle.y, 0.0, 1.0);
  gl_PointSize = clamp((vScale * 8.2) * (uPixelRatio * 0.65) * uParticleScale, 1.8, 28.0);
}`;

const FRAG_SRC = `
precision highp float;
varying vec2 vLocalPos;
varying float vScale;
varying float vVelocity;
uniform vec3 uColor1;
uniform vec3 uColor2;
uniform vec3 uColor3;
uniform vec2 uRingPos;
uniform float uTime;
uniform float uAlpha;
uniform float uIsLight;
${NOISE_GLSL}

float sdRoundBox(in vec2 p, in vec2 b, in vec4 r) {
  r.xy = (p.x > 0.0) ? r.xy : r.zw;
  r.x = (p.y > 0.0) ? r.x : r.y;
  vec2 q = abs(p) - b + r.x;
  return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

vec2 rotate2d(vec2 v, float a) {
  float s = sin(a);
  float c = cos(a);
  return mat2(c, s, -s, c) * v;
}

void main() {
  float noiseAngle = snoise(vec3(vLocalPos * 5.2 + vec2(18.4924, 72.9744), uTime * 0.65));
  float noiseColor = snoise(vec3(vLocalPos * 1.15 + vec2(74.664, 91.556), uTime * 0.35));
  noiseColor = (noiseColor + 1.0) * 0.5;

  float angle = atan(vLocalPos.y - uRingPos.y, vLocalPos.x - uRingPos.x);
  vec2 uv = gl_PointCoord.xy - vec2(0.5);
  uv.y *= -1.0;
  uv = rotate2d(uv, -angle + (noiseAngle * 0.45));

  float h = 0.72;
  float progress = smoothstep(0.05, 0.92, pow(noiseColor, 1.35));
  vec3 col = mix(
    mix(uColor1, uColor2, clamp(progress / h, 0.0, 1.0)),
    mix(uColor2, uColor3, clamp((progress - h) / (1.0 - h), 0.0, 1.0)),
    step(h, progress)
  );

  float rounded = sdRoundBox(uv, vec2(0.46, 0.19), vec4(0.22));
  rounded = smoothstep(0.11, 0.0, rounded);

  float a = uAlpha * rounded * smoothstep(0.08, 0.25, vScale);
  if (a < 0.015) discard;

  vec3 finalCol = clamp(col, 0.0, 1.0);
  if (uIsLight > 0.5) {
    finalCol = mix(finalCol * 1.1, finalCol * clamp(0.86 + vVelocity * 0.35, 0.86, 1.05), 0.25);
  }
  gl_FragColor = vec4(finalCol * a, a);
}`;

function hexToRgbNorm(hex) {
  const clean = hex.replace('#', '');
  const n = parseInt(clean.length === 3 ? clean.split('').map((c) => c + c).join('') : clean, 16);
  return [((n >> 16) & 255) / 255, ((n >> 8) & 255) / 255, (n & 255) / 255];
}

function smoothstep(edge0, edge1, x) {
  const t = Math.max(0, Math.min(1, (x - edge0) / (edge1 - edge0)));
  return t * t * (3 - 2 * t);
}

class WebGLParticleField {
  constructor(canvas, options = {}) {
    this.canvas = canvas;
    this.theme = options.theme || 'light'; // 'light' | 'dark'
    this.ringMode = options.ringMode || 'hero'; // 'hero' | 'halo' | 'split' | 'dark'
    this.colors = (options.colors || ANTIGRAVITY_LIGHT_COLORS).map(hexToRgbNorm);
    this.particleScale = options.particleScale || 1.0;

    this.dpr = Math.min(window.devicePixelRatio || 1, 2);
    this.width = 0;
    this.height = 0;
    this.aspect = 1;
    this.count = 0;
    this.refs = null;
    this.simData = null;

    this.pointer = { x: 0, y: 0, active: false };
    this.ringPos = { x: 0, y: 0 };
    this.time = 0;
    this.isVisible = true;
    this.enabled = false;
    this.running = false;
    this.contextLost = false;
    this.rafId = 0;
    this.canRun = typeof options.canRun === 'function' ? options.canRun : () => true;

    this.gl = canvas.getContext('webgl', {
      alpha: true,
      antialias: false,
      powerPreference: 'default'
    });

    if (this.gl) {
      this.initGL();
    } else {
      this.ctx2d = canvas.getContext('2d');
    }

    // 处理 GPU 上下文丢失与自动恢复，避免页面切后台或设备休眠后黑屏
    this.canvas.addEventListener('webglcontextlost', (e) => {
      e.preventDefault();
      this.contextLost = true;
      this._stopLoop();
    });
    this.canvas.addEventListener('webglcontextrestored', () => {
      this.contextLost = false;
      this.gl = this.canvas.getContext('webgl', {
        alpha: true,
        antialias: false,
        powerPreference: 'default'
      });
      if (this.gl) {
        this.initGL();
        this.resize();
        this.seedPoints();
        this.stepSimulation(this.time);
        this.draw();
      }
      this.syncRunning();
    });

    this.resize();
    this.seedPoints();
    this.stepSimulation(0);
    this.draw();
  }

  initGL() {
    const gl = this.gl;
    const compile = (type, src) => {
      const s = gl.createShader(type);
      gl.shaderSource(s, src);
      gl.compileShader(s);
      if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) {
        throw new Error(gl.getShaderInfoLog(s));
      }
      return s;
    };
    const prog = gl.createProgram();
    gl.attachShader(prog, compile(gl.VERTEX_SHADER, VERT_SRC));
    gl.attachShader(prog, compile(gl.FRAGMENT_SHADER, FRAG_SRC));
    gl.linkProgram(prog);
    gl.useProgram(prog);

    this.program = prog;
    this.buffer = gl.createBuffer();
    this.locAttr = gl.getAttribLocation(prog, 'aParticle');
    this.uAspect = gl.getUniformLocation(prog, 'uAspect');
    this.uPixelRatio = gl.getUniformLocation(prog, 'uPixelRatio');
    this.uParticleScale = gl.getUniformLocation(prog, 'uParticleScale');
    this.uColor1 = gl.getUniformLocation(prog, 'uColor1');
    this.uColor2 = gl.getUniformLocation(prog, 'uColor2');
    this.uColor3 = gl.getUniformLocation(prog, 'uColor3');
    this.uRingPos = gl.getUniformLocation(prog, 'uRingPos');
    this.uTime = gl.getUniformLocation(prog, 'uTime');
    this.uAlpha = gl.getUniformLocation(prog, 'uAlpha');
    this.uIsLight = gl.getUniformLocation(prog, 'uIsLight');

    gl.enable(gl.BLEND);
    gl.blendFunc(gl.ONE, gl.ONE_MINUS_SRC_ALPHA);
  }

  setColors(hexList) {
    this.colors = hexList.slice(0, 3).map(hexToRgbNorm);
    if (!this.running) this.draw();
  }

  resize() {
    const parent = this.canvas.parentElement;
    if (!parent) return;
    const rect = parent.getBoundingClientRect();
    this.dpr = Math.min(window.devicePixelRatio || 1, 2);
    this.width = Math.max(280, Math.round(rect.width));
    this.height = Math.max(280, Math.round(rect.height));
    this.aspect = this.width / this.height;
    this.canvas.width = Math.round(this.width * this.dpr);
    this.canvas.height = Math.round(this.height * this.dpr);
    if (this.gl) {
      this.gl.viewport(0, 0, this.canvas.width, this.canvas.height);
    } else if (this.ctx2d) {
      this.ctx2d.setTransform(this.dpr, 0, 0, this.dpr, 0, 0);
    }
  }

  seedPoints() {
    const isNarrow = this.width < 700;
    const cols = this.ringMode === 'hero' || this.ringMode === 'dark'
      ? (isNarrow ? 34 : 76)
      : (isNarrow ? 28 : 48);
    const rows = this.ringMode === 'hero' || this.ringMode === 'dark'
      ? (isNarrow ? 38 : 48)
      : (isNarrow ? 28 : 42);

    this.count = cols * rows;
    this.refs = new Float32Array(this.count * 2);
    this.simData = new Float32Array(this.count * 4);

    const spanX = this.aspect * 1.12;
    const spanY = 1.12;
    let idx = 0;

    for (let r = 0; r < rows; r++) {
      for (let c = 0; c < cols; c++) {
        const s1 = Math.sin(r * 12.9898 + c * 78.233) * 43758.5453;
        const s2 = Math.sin(r * 39.346 + c * 11.135) * 24634.6345;
        const jx = s1 - Math.floor(s1) - 0.5;
        const jy = s2 - Math.floor(s2) - 0.5;

        const rx = (((c + 0.5 + jx * 0.9) / cols) * 2 - 1) * spanX;
        const ry = (((r + 0.5 + jy * 0.9) / rows) * 2 - 1) * spanY;

        this.refs[idx * 2] = rx;
        this.refs[idx * 2 + 1] = ry;
        this.simData[idx * 4] = rx;
        this.simData[idx * 4 + 1] = ry;
        this.simData[idx * 4 + 2] = 0.25;
        this.simData[idx * 4 + 3] = 0.5;
        idx++;
      }
    }

    if (this.gl) {
      const gl = this.gl;
      gl.bindBuffer(gl.ARRAY_BUFFER, this.buffer);
      gl.bufferData(gl.ARRAY_BUFFER, this.simData, gl.DYNAMIC_DRAW);
    }
  }

  updatePointer(clientX, clientY) {
    const rect = this.canvas.getBoundingClientRect();
    if (!rect.width || !rect.height) return;
    const nx = ((clientX - rect.left) / rect.width) * 2 - 1;
    const ny = -(((clientY - rect.top) / rect.height) * 2 - 1);
    this.pointer.x = nx * this.aspect * 0.55;
    this.pointer.y = ny * 0.55;
    this.pointer.active = true;
  }

  clearPointer() {
    this.pointer.active = false;
  }

  stepSimulation(t) {
    const idleX = Math.sin(t * 0.42) * 0.18;
    const idleY = Math.cos(t * 0.34) * 0.11;
    const tx = this.pointer.active ? this.pointer.x : idleX;
    const ty = this.pointer.active ? this.pointer.y : idleY;
    const lerp = this.pointer.active ? 0.032 : 0.015;

    this.ringPos.x += (tx - this.ringPos.x) * lerp;
    this.ringPos.y += (ty - this.ringPos.y) * lerp;

    const baseR = this.ringMode === 'halo' ? 0.48 : (this.ringMode === 'split' ? 0.48 : 0.56);
    const ringRadius = baseR + Math.sin(t * 0.95) * 0.06 + Math.cos(t * 2.6) * 0.035;
    const ringWidth = this.ringMode === 'halo' ? 0.24 : 0.27;
    const ringWidth2 = this.ringMode === 'halo' ? 0.12 : 0.11;
    const dispAmp = this.ringMode === 'halo' ? 0.18 : 0.11;

    for (let i = 0; i < this.count; i++) {
      const rx = this.refs[i * 2];
      const ry = this.refs[i * 2 + 1];

      const dx = rx - this.ringPos.x;
      const dy = ry - this.ringPos.y;
      const dist = Math.hypot(dx, dy) || 0.0001;

      const waveDispX = Math.sin(rx * 6.5 + t * 1.1) * 0.018 + Math.cos(ry * 12.0 - t * 0.7) * 0.007;
      const waveDispY = Math.cos(ry * 6.5 + t * 0.9) * 0.018 + Math.sin(rx * 12.0 + t * 0.7) * 0.007;

      const bandOuter = smoothstep(ringRadius - ringWidth * 1.7, ringRadius, dist) -
        smoothstep(ringRadius, ringRadius + ringWidth, dist);
      const bandSharp = smoothstep(ringRadius - ringWidth2 * 1.8, ringRadius, dist) -
        smoothstep(ringRadius, ringRadius + ringWidth2, dist);
      const innerSoft = this.ringMode === 'halo'
        ? 0.0
        : smoothstep(ringRadius + ringWidth2, ringRadius, dist) * 0.18;

      let targetScale = Math.pow(bandOuter, 1.8) * 0.85 + Math.pow(bandSharp, 2.2) * 1.45 + innerSoft;
      if (this.ringMode !== 'halo') {
        targetScale += 0.24; // 背景细微星尘基底
      } else if (dist < ringRadius * 0.56) {
        targetScale *= smoothstep(ringRadius * 0.42, ringRadius * 0.65, dist); // OAuth 弹窗中心留白
      }

      const prevScale = this.simData[i * 4 + 2];
      const nextScale = prevScale + (targetScale - prevScale) * 0.22;

      const pull = Math.pow(Math.max(0, bandSharp), 0.75) * dispAmp;
      const fx = rx + waveDispX + (dx / dist) * pull;
      const fy = ry + waveDispY + (dy / dist) * pull;

      this.simData[i * 4] = fx;
      this.simData[i * 4 + 1] = fy;
      this.simData[i * 4 + 2] = nextScale;
      this.simData[i * 4 + 3] = Math.min(1, nextScale * 0.65);
    }
  }

  draw() {
    if (this.contextLost || (this.gl && this.gl.isContextLost())) return;
    if (this.gl) {
      const gl = this.gl;
      gl.useProgram(this.program);
      gl.clearColor(0, 0, 0, 0);
      gl.clear(gl.COLOR_BUFFER_BIT);

      gl.bindBuffer(gl.ARRAY_BUFFER, this.buffer);
      gl.bufferSubData(gl.ARRAY_BUFFER, 0, this.simData);
      gl.enableVertexAttribArray(this.locAttr);
      gl.vertexAttribPointer(this.locAttr, 4, gl.FLOAT, false, 0, 0);

      gl.uniform1f(this.uAspect, this.aspect);
      gl.uniform1f(this.uPixelRatio, this.dpr);
      gl.uniform1f(this.uParticleScale, this.particleScale);
      gl.uniform3fv(this.uColor1, this.colors[0]);
      gl.uniform3fv(this.uColor2, this.colors[1]);
      gl.uniform3fv(this.uColor3, this.colors[2]);
      gl.uniform2f(this.uRingPos, this.ringPos.x, this.ringPos.y);
      gl.uniform1f(this.uTime, this.time);
      gl.uniform1f(this.uAlpha, 1.0);
      gl.uniform1f(this.uIsLight, this.theme === 'light' ? 1.0 : 0.0);

      gl.drawArrays(gl.POINTS, 0, this.count);
      return;
    }

    // 极简 Canvas2D 降级
    const ctx = this.ctx2d;
    if (!ctx) return;
    ctx.clearRect(0, 0, this.width, this.height);
    for (let i = 0; i < this.count; i += 2) {
      const x = (this.simData[i * 4] / this.aspect * 0.5 + 0.5) * this.width;
      const y = (-this.simData[i * 4 + 1] * 0.5 + 0.5) * this.height;
      const s = this.simData[i * 4 + 2];
      const [r, g, b] = this.colors[i % 3];
      ctx.fillStyle = `rgba(${Math.round(r * 255)},${Math.round(g * 255)},${Math.round(b * 255)},${Math.min(0.85, s * 0.55)})`;
      ctx.beginPath();
      ctx.arc(x, y, Math.max(1, s * 1.8), 0, Math.PI * 2);
      ctx.fill();
    }
  }

  shouldRun() {
    return this.enabled && this.isVisible && !document.hidden && !this.contextLost && this.canRun();
  }

  setVisible(visible) {
    const next = Boolean(visible);
    if (this.isVisible === next) return;
    this.isVisible = next;
    this.syncRunning();
  }

  syncRunning() {
    if (this.shouldRun()) {
      this._startLoop();
    } else {
      this._stopLoop();
    }
  }

  _startLoop() {
    if (this.rafId || !this.shouldRun()) return;
    this.running = true;
    let last = performance.now();
    const tick = (now) => {
      if (!this.shouldRun()) {
        this._stopLoop();
        return;
      }
      const dt = Math.min(0.05, (now - last) / 1000);
      last = now;
      this.time += dt;
      this.stepSimulation(this.time);
      this.draw();
      this.rafId = requestAnimationFrame(tick);
    };
    this.rafId = requestAnimationFrame(tick);
  }

  _stopLoop() {
    this.running = false;
    if (this.rafId) {
      cancelAnimationFrame(this.rafId);
      this.rafId = 0;
    }
  }

  start() {
    this.enabled = true;
    this.syncRunning();
  }

  stop() {
    this.enabled = false;
    this._stopLoop();
  }
}

// ============================================================
// 2b. 50/50 悬停聚拢变形粒子场 (1:1 复刻 MorphingParticlesComponent)
// ============================================================
const MORPH_VERT_SRC = `
precision highp float;
attribute vec4 aData; // x, y, scale, morph
uniform float uAspect;
uniform float uPixelRatio;
varying float vScale;
varying float vMorph;
varying vec2 vPos;

void main() {
  vScale = aData.z;
  vMorph = aData.w;
  vPos = aData.xy;
  gl_Position = vec4(aData.x / uAspect, aData.y, 0.0, 1.0);
  float basePt = mix(2.0, 2.7, vMorph);
  gl_PointSize = clamp((vScale * basePt + 0.8) * uPixelRatio, 1.5, 8.0);
}`;

const MORPH_FRAG_SRC = `
precision highp float;
varying float vScale;
varying float vMorph;
varying vec2 vPos;
uniform float uIsDark;

void main() {
  vec2 uv = gl_PointCoord.xy - vec2(0.5);
  float d = length(uv);
  float circle = smoothstep(0.5, 0.34, d);
  if (circle < 0.02) discard;

  vec3 idleCol   = mix(vec3(0.26, 0.28, 0.32), vec3(0.58, 0.65, 0.80), uIsDark);
  vec3 flyCol    = vec3(1.0, 0.275, 0.255);   // #FF4641 珊瑚红跃迁
  vec3 lockBlue  = mix(vec3(0.204, 0.420, 0.945), vec3(0.36, 0.60, 1.0), uIsDark);
  vec3 tintCyan  = vec3(0.220, 0.741, 0.973); // #38BDF8 局部冰晶青高光
  vec3 tintIndig = vec3(0.357, 0.353, 0.969); // #5B5AF7 局部霓虹靛微光

  float wave = clamp(0.5 + 0.35 * vPos.x + 0.35 * vPos.y, 0.0, 1.0);
  vec3 tintCol = mix(tintIndig, tintCyan, wave);
  vec3 lockCol = mix(lockBlue, tintCol, 0.16);

  float mid = smoothstep(0.08, 0.45, vMorph);
  float end = smoothstep(0.40, 0.78, vMorph);
  vec3 col = mix(mix(idleCol, flyCol, mid), lockCol, end);

  float a = circle * clamp(mix(0.68, 0.95, vMorph) * smoothstep(0.04, 0.32, vScale), 0.0, 1.0);
  if (a < 0.015) discard;
  gl_FragColor = vec4(col * a, a);
}`;

function drawRoundedRectPath(ctx, x, y, w, h, r) {
  const rad = Math.min(r, w * 0.5, h * 0.5);
  ctx.beginPath();
  ctx.moveTo(x + rad, y);
  ctx.lineTo(x + w - rad, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + rad);
  ctx.lineTo(x + w, y + h - rad);
  ctx.quadraticCurveTo(x + w, y + h, x + w - rad, y + h);
  ctx.lineTo(x + rad, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - rad);
  ctx.lineTo(x, y + rad);
  ctx.quadraticCurveTo(x, y, x + rad, y);
  ctx.closePath();
}

function sampleMorphTargets(shapeType, aspect) {
  const size = 500;
  const off = document.createElement('canvas');
  off.width = size;
  off.height = size;
  const ctx = off.getContext('2d');
  ctx.clearRect(0, 0, size, size);
  ctx.strokeStyle = '#000000';
  ctx.fillStyle = '#000000';
  ctx.lineCap = 'round';
  ctx.lineJoin = 'round';
  const isCompact = aspect < 0.95;

  if (shapeType === 'vinyl') {
    // ClassTrack 黑胶唱盘 + 双重声槽弧线 + 右侧唱臂唱头 + 左上跃动八分音符 ♪
    // 中心安全留白区避开文案与按钮；窄屏启用紧凑外扩几何避免擦碰标题
    const cx = 232;
    const cy = 250;

    // 1. 黑胶外盘环
    ctx.lineWidth = 17;
    ctx.beginPath();
    ctx.arc(cx, cy, isCompact ? 196 : 194, 0, Math.PI * 2);
    ctx.stroke();

    // 2. 上下双重声槽弧线
    if (isCompact) {
      ctx.lineWidth = 9;
      ctx.beginPath();
      ctx.arc(cx, cy, 166, -Math.PI * 0.70, -Math.PI * 0.30);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(cx, cy, 166, Math.PI * 0.30, Math.PI * 0.70);
      ctx.stroke();

      ctx.lineWidth = 7;
      ctx.beginPath();
      ctx.arc(cx, cy, 144, -Math.PI * 0.62, -Math.PI * 0.38);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(cx, cy, 144, Math.PI * 0.38, Math.PI * 0.62);
      ctx.stroke();
    } else {
      ctx.lineWidth = 9;
      ctx.beginPath();
      ctx.arc(cx, cy, 156, -Math.PI * 0.76, -Math.PI * 0.24);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(cx, cy, 156, Math.PI * 0.24, Math.PI * 0.76);
      ctx.stroke();

      ctx.lineWidth = 7;
      ctx.beginPath();
      ctx.arc(cx, cy, 126, -Math.PI * 0.69, -Math.PI * 0.31);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(cx, cy, 126, Math.PI * 0.31, Math.PI * 0.69);
      ctx.stroke();
    }

    // 3. 右侧唱机枢轴底座 + 折线唱臂 + 倾斜唱头
    ctx.lineWidth = 10;
    ctx.beginPath();
    ctx.arc(456, 78, 20, 0, Math.PI * 2);
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(456, 78, 6, 0, Math.PI * 2);
    ctx.fill();

    ctx.lineWidth = 13;
    ctx.beginPath();
    ctx.moveTo(456, 102);
    ctx.lineTo(452, 296);
    ctx.lineTo(414, 372);
    ctx.stroke();

    // 唱头外壳块
    ctx.lineWidth = 22;
    ctx.beginPath();
    ctx.moveTo(421, 358);
    ctx.lineTo(408, 384);
    ctx.stroke();

    // 4. 左上角八分音符 ♪（位于盘环左上方外侧）
    ctx.save();
    ctx.translate(54, 102);
    ctx.rotate(-0.42);
    ctx.beginPath();
    ctx.ellipse(0, 0, 17, 12, 0, 0, Math.PI * 2);
    ctx.fill();
    ctx.restore();

    ctx.lineWidth = 11;
    ctx.beginPath();
    ctx.moveTo(67, 98);
    ctx.lineTo(67, 42);
    ctx.quadraticCurveTo(96, 50, 99, 75);
    ctx.stroke();
  } else {
    // ClassTrack 监听头戴式耳机 + 顶部课节状态胶囊 + 底部七柱课程节律频谱
    const cx = 250;
    const cy = isCompact ? 232 : 240;

    // 1. 头梁弧线
    ctx.lineWidth = 18;
    ctx.beginPath();
    ctx.arc(cx, cy, isCompact ? 196 : 192, -Math.PI * 0.93, -Math.PI * 0.07);
    ctx.stroke();

    // 头梁内衬减压垫细弧
    ctx.lineWidth = 8;
    ctx.beginPath();
    ctx.arc(cx, cy, isCompact ? 172 : 168, -Math.PI * 0.72, -Math.PI * 0.28);
    ctx.stroke();

    // 2. 顶部实时课节状态胶囊
    const capY = isCompact ? 82 : 106;
    const capCy = capY + 13;
    ctx.lineWidth = 9;
    drawRoundedRectPath(ctx, 182, capY, 136, isCompact ? 26 : 28, 13);
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(202, capCy, 6.5, 0, Math.PI * 2);
    ctx.fill();
    ctx.lineWidth = 6.5;
    ctx.beginPath();
    ctx.moveTo(220, capCy);
    ctx.lineTo(298, capCy);
    ctx.stroke();

    // 3. 左右全包耳式耳罩 + 衔接臂 + 外侧声波弧
    if (isCompact) {
      ctx.lineWidth = 14;
      ctx.beginPath();
      ctx.moveTo(58, 192);
      ctx.lineTo(62, 206);
      ctx.moveTo(442, 192);
      ctx.lineTo(438, 206);
      ctx.stroke();

      drawRoundedRectPath(ctx, 40, 202, 34, 124, 17);
      ctx.fill();
      drawRoundedRectPath(ctx, 426, 202, 34, 124, 17);
      ctx.fill();

      ctx.lineWidth = 9;
      ctx.beginPath();
      ctx.arc(64, 264, 46, Math.PI * 0.79, Math.PI * 1.21);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(436, 264, 46, -Math.PI * 0.21, Math.PI * 0.21);
      ctx.stroke();
    } else {
      ctx.lineWidth = 14;
      ctx.beginPath();
      ctx.moveTo(62, 198);
      ctx.lineTo(66, 212);
      ctx.moveTo(438, 198);
      ctx.lineTo(434, 212);
      ctx.stroke();

      drawRoundedRectPath(ctx, 48, 206, 36, 128, 18);
      ctx.fill();
      drawRoundedRectPath(ctx, 416, 206, 36, 128, 18);
      ctx.fill();

      ctx.lineWidth = 9;
      ctx.beginPath();
      ctx.arc(70, 270, 50, Math.PI * 0.79, Math.PI * 1.21);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(430, 270, 50, -Math.PI * 0.21, Math.PI * 0.21);
      ctx.stroke();
    }

    // 4. 底部 7 柱课程频谱柱
    const eqBars = isCompact
      ? [
          [148, 424, 456],
          [182, 402, 460],
          [216, 390, 464],
          [250, 410, 454],
          [284, 388, 464],
          [318, 402, 460],
          [352, 424, 456]
        ]
      : [
          [148, 412, 448],
          [182, 388, 452],
          [216, 372, 456],
          [250, 396, 446],
          [284, 370, 456],
          [318, 388, 452],
          [352, 412, 448]
        ];
    ctx.lineWidth = 13;
    for (const [bx, byTop, byBottom] of eqBars) {
      ctx.beginPath();
      ctx.moveTo(bx, byTop);
      ctx.lineTo(bx, byBottom);
      ctx.stroke();
    }
  }

  const img = ctx.getImageData(0, 0, size, size).data;
  const targets = [];
  const span = isCompact ? Math.min(aspect * 0.96, 0.86) : Math.min(aspect * 0.92, 0.90);
  const halfSpanX = span;
  const halfSpanY = span;
  const step = 2;

  for (let y = 0; y < size; y += step) {
    for (let x = 0; x < size; x += step) {
      if (img[(y * size + x) * 4 + 3] > 90) {
        const jx = (Math.sin(x * 12.9 + y * 78.2) * 43758.5) % 1;
        const jy = (Math.sin(x * 39.3 + y * 11.1) * 24634.6) % 1;
        const nx = (((x + (jx - 0.5) * 1.6) / size) * 2 - 1) * halfSpanX;
        const ny = -((((y + (jy - 0.5) * 1.6) / size) * 2 - 1) * halfSpanY);
        targets.push([nx, ny]);
      }
    }
  }
  return targets;
}

class MorphingParticleField {
  constructor(canvas, shapeType, options = {}) {
    this.canvas = canvas;
    this.shapeType = shapeType;
    this.isDarkPage = Boolean(options.isDarkPage);
    this.dpr = Math.min(window.devicePixelRatio || 1, 2);
    this.width = 0;
    this.height = 0;
    this.aspect = 1;
    this.count = 0;
    this.isHovering = false;
    this.hoverT = 0;
    this.isVisible = true;
    this.enabled = false;
    this.running = false;
    this.contextLost = false;
    this.rafId = 0;
    this.time = 0;
    this.canRun = typeof options.canRun === 'function' ? options.canRun : () => true;

    this.gl = canvas.getContext('webgl', {
      alpha: true,
      antialias: false,
      powerPreference: 'default'
    });

    if (this.gl) {
      this.initGL();
    } else {
      this.ctx2d = canvas.getContext('2d');
    }

    this.canvas.addEventListener('webglcontextlost', (e) => {
      e.preventDefault();
      this.contextLost = true;
      this._stopLoop();
    });
    this.canvas.addEventListener('webglcontextrestored', () => {
      this.contextLost = false;
      this.gl = this.canvas.getContext('webgl', {
        alpha: true,
        antialias: false,
        powerPreference: 'default'
      });
      if (this.gl) {
        this.initGL();
        this.resize();
        this.seedPoints();
        this.step(0.016);
        this.draw();
      }
      this.syncRunning();
    });

    this.resize();
    this.seedPoints();
    this.step(0.016);
    this.draw();
  }

  initGL() {
    const gl = this.gl;
    const compile = (type, src) => {
      const s = gl.createShader(type);
      gl.shaderSource(s, src);
      gl.compileShader(s);
      if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) {
        throw new Error(gl.getShaderInfoLog(s));
      }
      return s;
    };
    const prog = gl.createProgram();
    gl.attachShader(prog, compile(gl.VERTEX_SHADER, MORPH_VERT_SRC));
    gl.attachShader(prog, compile(gl.FRAGMENT_SHADER, MORPH_FRAG_SRC));
    gl.linkProgram(prog);
    gl.useProgram(prog);

    this.program = prog;
    this.buffer = gl.createBuffer();
    this.locAttr = gl.getAttribLocation(prog, 'aData');
    this.uAspect = gl.getUniformLocation(prog, 'uAspect');
    this.uPixelRatio = gl.getUniformLocation(prog, 'uPixelRatio');
    this.uIsDark = gl.getUniformLocation(prog, 'uIsDark');

    gl.enable(gl.BLEND);
    gl.blendFunc(gl.ONE, gl.ONE_MINUS_SRC_ALPHA);
  }

  setDarkMode(isDark) {
    this.isDarkPage = Boolean(isDark);
    if (!this.running) this.draw();
  }

  resize() {
    const parent = this.canvas.parentElement;
    if (!parent) return;
    const rect = parent.getBoundingClientRect();
    this.dpr = Math.min(window.devicePixelRatio || 1, 2);
    this.width = Math.max(280, Math.round(rect.width));
    this.height = Math.max(320, Math.round(rect.height));
    this.aspect = this.width / this.height;
    this.canvas.width = Math.round(this.width * this.dpr);
    this.canvas.height = Math.round(this.height * this.dpr);
    if (this.gl) {
      this.gl.viewport(0, 0, this.canvas.width, this.canvas.height);
    } else if (this.ctx2d) {
      this.ctx2d.setTransform(this.dpr, 0, 0, this.dpr, 0, 0);
    }
  }

  seedPoints() {
    const isNarrow = this.width < 520;
    const cols = isNarrow ? 40 : 50;
    const rows = isNarrow ? 42 : 48;
    this.count = cols * rows;

    const targets = sampleMorphTargets(this.shapeType, this.aspect);
    for (let i = targets.length - 1; i > 0; i--) {
      const r = Math.abs(Math.sin(i * 19.31 + 7.13)) * 10000;
      const j = Math.floor((r - Math.floor(r)) * (i + 1));
      const tmp = targets[i];
      targets[i] = targets[j];
      targets[j] = tmp;
    }

    this.refs = new Float32Array(this.count * 2);
    this.targets = new Float32Array(this.count * 2);
    this.seeds = new Float32Array(this.count * 2);
    this.isMorpher = new Uint8Array(this.count);
    this.simData = new Float32Array(this.count * 4);

    const spanX = this.aspect * 0.98;
    const spanY = 0.96;
    let idx = 0;

    for (let r = 0; r < rows; r++) {
      for (let c = 0; c < cols; c++) {
        const s1 = Math.sin(r * 17.13 + c * 91.7) * 43758.5453;
        const s2 = Math.sin(r * 41.89 + c * 23.4) * 24634.6345;
        const f1 = s1 - Math.floor(s1);
        const f2 = s2 - Math.floor(s2);

        const rx = (((c + 0.5 + (f1 - 0.5) * 0.9) / cols) * 2 - 1) * spanX;
        const ry = (((r + 0.5 + (f2 - 0.5) * 0.9) / rows) * 2 - 1) * spanY;

        this.refs[idx * 2] = rx;
        this.refs[idx * 2 + 1] = ry;
        this.seeds[idx * 2] = f1;
        this.seeds[idx * 2 + 1] = f2;

        // 窄屏按 65%（13/20）、桌面按 55%（11/20）粒子锁入目标轮廓，兼顾清晰度与干净背景
        const morphShare = isNarrow ? ((idx * 7) % 20 < 13) : ((idx * 7) % 20 < 11);
        const active = targets.length > 0 && morphShare;
        this.isMorpher[idx] = active ? 1 : 0;
        const tgt = targets[idx % Math.max(1, targets.length)] || [rx, ry];
        this.targets[idx * 2] = tgt[0];
        this.targets[idx * 2 + 1] = tgt[1];

        this.simData[idx * 4] = rx;
        this.simData[idx * 4 + 1] = ry;
        this.simData[idx * 4 + 2] = 0.65;
        this.simData[idx * 4 + 3] = 0;
        idx++;
      }
    }

    if (this.gl) {
      const gl = this.gl;
      gl.bindBuffer(gl.ARRAY_BUFFER, this.buffer);
      gl.bufferData(gl.ARRAY_BUFFER, this.simData, gl.DYNAMIC_DRAW);
    }
  }

  setHover(hover) {
    this.isHovering = hover;
    if (!this.running) {
      this.hoverT = hover ? 1 : 0;
      this.step(0.016);
      this.draw();
    }
  }

  step(dt, morphDt = dt) {
    const t = this.time;
    const goal = this.isHovering ? 1 : 0;
    const speed = 1.9; // ~0.52s 完成聚拢或散开
    if (this.hoverT < goal) {
      this.hoverT = Math.min(1, this.hoverT + morphDt * speed);
    } else if (this.hoverT > goal) {
      this.hoverT = Math.max(0, this.hoverT - morphDt * speed);
    }

    for (let i = 0; i < this.count; i++) {
      const s1 = this.seeds[i * 2];
      const s2 = this.seeds[i * 2 + 1];
      const rx = this.refs[i * 2];
      const ry = this.refs[i * 2 + 1];

      // 错落起步时间（0..0.28）后极速 cubic-out 锁定
      const localM = Math.max(0, Math.min(1, (this.hoverT - s1 * 0.25) / 0.75));
      const inv = 1 - localM;
      const eased = 1 - inv * inv * inv;

      const morphable = this.isMorpher[i] === 1;
      const tx = morphable ? this.targets[i * 2] : rx;
      const ty = morphable ? this.targets[i * 2 + 1] : ry;

      const driftX = Math.sin(t * 0.7 + s1 * 20) * (0.012 * (1 - eased) + 0.002 * eased);
      const driftY = Math.cos(t * 0.65 + s2 * 20) * (0.012 * (1 - eased) + 0.002 * eased);

      const px = rx + (tx - rx) * (morphable ? eased : 0) + driftX;
      const py = ry + (ty - ry) * (morphable ? eased : 0) + driftY;

      const lifeEnd = 2.8 + s2 * 1.4;
      const life = ((s1 * 10 + t * 0.5) % lifeEnd) / lifeEnd;
      const idleBreath = smoothstep(0.02, 0.35, life) - smoothstep(0.55, 1.0, life);
      const scale = morphable
        ? idleBreath * 0.6 * (1 - eased) + 1.05 * eased + 0.22
        : (idleBreath * 0.58 + 0.16) * (1 - this.hoverT * 0.94);

      this.simData[i * 4] = px;
      this.simData[i * 4 + 1] = py;
      this.simData[i * 4 + 2] = scale;
      this.simData[i * 4 + 3] = morphable ? localM : 0;
    }
  }

  draw() {
    if (this.contextLost || (this.gl && this.gl.isContextLost())) return;
    if (this.gl) {
      const gl = this.gl;
      gl.useProgram(this.program);
      gl.clearColor(0, 0, 0, 0);
      gl.clear(gl.COLOR_BUFFER_BIT);

      gl.bindBuffer(gl.ARRAY_BUFFER, this.buffer);
      gl.bufferSubData(gl.ARRAY_BUFFER, 0, this.simData);
      gl.enableVertexAttribArray(this.locAttr);
      gl.vertexAttribPointer(this.locAttr, 4, gl.FLOAT, false, 0, 0);

      gl.uniform1f(this.uAspect, this.aspect);
      gl.uniform1f(this.uPixelRatio, this.dpr);
      gl.uniform1f(this.uIsDark, this.isDarkPage ? 1.0 : 0.0);
      gl.drawArrays(gl.POINTS, 0, this.count);
      return;
    }

    const ctx = this.ctx2d;
    if (!ctx) return;
    ctx.clearRect(0, 0, this.width, this.height);
    for (let i = 0; i < this.count; i++) {
      const x = (this.simData[i * 4] / this.aspect * 0.5 + 0.5) * this.width;
      const y = (-this.simData[i * 4 + 1] * 0.5 + 0.5) * this.height;
      const m = this.simData[i * 4 + 3];
      ctx.fillStyle = m > 0.55
        ? (this.isDarkPage ? 'rgba(92,153,255,0.92)' : 'rgba(52,107,241,0.9)')
        : (this.isDarkPage ? 'rgba(148,166,204,0.68)' : 'rgba(66,70,80,0.65)');
      ctx.beginPath();
      ctx.arc(x, y, m > 0.55 ? 2.2 : 1.3, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  shouldRun() {
    return this.enabled && this.isVisible && !document.hidden && !this.contextLost && this.canRun();
  }

  setVisible(visible) {
    const next = Boolean(visible);
    if (this.isVisible === next) return;
    this.isVisible = next;
    this.syncRunning();
  }

  syncRunning() {
    if (this.shouldRun()) {
      this._startLoop();
    } else {
      this._stopLoop();
    }
  }

  _startLoop() {
    if (this.rafId || !this.shouldRun()) return;
    this.running = true;
    let last = performance.now();
    const tick = (now) => {
      if (!this.shouldRun()) {
        this._stopLoop();
        return;
      }
      const elapsed = (now - last) / 1000;
      const dt = Math.min(0.05, elapsed);
      const morphDt = Math.min(0.25, elapsed);
      last = now;
      this.time += dt;
      this.step(dt, morphDt);
      this.draw();
      this.rafId = requestAnimationFrame(tick);
    };
    this.rafId = requestAnimationFrame(tick);
  }

  _stopLoop() {
    this.running = false;
    if (this.rafId) {
      cancelAnimationFrame(this.rafId);
      this.rafId = 0;
    }
  }

  start() {
    this.enabled = true;
    this.syncRunning();
  }

  stop() {
    this.enabled = false;
    this._stopLoop();
  }
}

// ============================================================
// 3. 初始化全部 WebGL 粒子场、全局动效总线、明暗光波与滚动/缩放调度
// ============================================================
const reducedMotionQuery = window.matchMedia('(prefers-reduced-motion: reduce)');
const colorSchemeQuery = window.matchMedia('(prefers-color-scheme: dark)');
const finePointerQuery = window.matchMedia('(pointer: fine)');
const supportsScrollTimeline = CSS.supports('animation-timeline: scroll()');
const supportsViewTimeline = CSS.supports('(animation-timeline: view()) and (animation-range: entry)');
const supportsViewExitTimeline = CSS.supports('(animation-timeline: view()) and (animation-range: exit)');

let userPausedMotion = false;
let hasCustomThemeSynced = false;
let lastAppliedMotionPaused = null;

const getSystemReducedMotion = () => {
  try {
    return window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  } catch {
    return reducedMotionQuery.matches;
  }
};

const isMotionPaused = () => userPausedMotion || getSystemReducedMotion();

let ensureMotionStateSynced = () => isMotionPaused();

const isElementNearViewport = (el, margin = 80) => {
  if (!el) return false;
  const r = el.getBoundingClientRect();
  const vh = window.innerHeight || 900;
  return r.bottom >= -margin && r.top <= vh + margin;
};

const getSystemDark = () => {
  try {
    return window.matchMedia('(prefers-color-scheme: dark)').matches;
  } catch {
    return colorSchemeQuery.matches;
  }
};

let currentThemePref = (() => {
  const attr = document.documentElement.getAttribute('data-theme-pref');
  if (attr === 'auto' || attr === 'light' || attr === 'dark') return attr;
  try {
    const saved = localStorage.getItem('classtrack-theme-pref');
    if (saved === 'auto' || saved === 'light' || saved === 'dark') return saved;
  } catch {}
  return 'auto';
})();

const resolveDarkState = (pref) => (pref === 'auto' ? getSystemDark() : pref === 'dark');
const initialDarkState = resolveDarkState(currentThemePref);
const canRunMotion = () => !ensureMotionStateSynced();

const heroField = new WebGLParticleField(document.getElementById('hero-canvas'), {
  theme: initialDarkState ? 'dark' : 'light',
  ringMode: 'hero',
  colors: initialDarkState ? ANTIGRAVITY_PAGE_DARK_COLORS : ANTIGRAVITY_LIGHT_COLORS,
  particleScale: 0.92,
  canRun: canRunMotion
});

const morphLeftField = new MorphingParticleField(document.getElementById('morph-left-canvas'), 'vinyl', {
  isDarkPage: initialDarkState,
  canRun: canRunMotion
});
const morphRightField = new MorphingParticleField(document.getElementById('morph-right-canvas'), 'headphones', {
  isDarkPage: initialDarkState,
  canRun: canRunMotion
});

const darkField = new WebGLParticleField(document.getElementById('dark-canvas'), {
  theme: 'dark',
  ringMode: 'dark',
  colors: ANTIGRAVITY_DARK_COLORS,
  particleScale: 0.96,
  canRun: canRunMotion
});

// ============================================================
// 2C. WebGL GLSL 1:1 复刻 AboutOrbit3DHero.kt 光学玻璃轨道雕塑
// ============================================================
const ABOUT_ORBIT_VERT = `
attribute vec2 aPos;
void main() {
  gl_Position = vec4(aPos, 0.0, 1.0);
}
`;

const ABOUT_ORBIT_FRAG = `
precision highp float;
uniform vec2 uResolution;
uniform vec4 uViewParams;
uniform vec4 uParallaxRipple;
uniform vec2 uRippleOrigin;

const vec3 U_SPACE_TOP = vec3(0.0863, 0.0706, 0.2196);
const vec3 U_SPACE_MID = vec3(0.1608, 0.1216, 0.3882);
const vec3 U_SPACE_DEEP = vec3(0.0471, 0.0431, 0.1333);
const vec3 U_WARM_CORE = vec3(1.0000, 0.4196, 0.1686);
const vec3 U_WARM_GLOW = vec3(1.0000, 0.6078, 0.2392);
const vec3 U_VIOLET_CORE = vec3(0.6588, 0.3333, 0.9686);
const vec3 U_LAVENDER_RIM = vec3(0.7686, 0.7098, 0.9922);

float safePow(float x, float p) { return x > 1e-4 ? pow(x, p) : 0.0; }
float ignNoise(vec2 p) { return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715)))); }
vec2 rot2(vec2 p, float c, float s) { return vec2(p.x * c - p.y * s, p.x * s + p.y * c); }
vec3 safeNorm3(vec3 v) { return v / max(length(v), 1e-4); }

vec3 safeRefract(vec3 inc, vec3 n, float eta) {
  float cosi = clamp(-dot(n, inc), 0.0, 1.0);
  float k = 1.0 - eta * eta * (1.0 - cosi * cosi);
  return k > 0.0 ? safeNorm3(eta * inc + (eta * cosi - sqrt(k)) * n) : safeNorm3(reflect(inc, n));
}

vec3 sampleBackdrop(vec3 dir, float timeSec) {
  vec2 skyUv = clamp(vec2(dir.x * 0.88 + 0.5, -dir.y * 0.88 + 0.5), vec2(0.0), vec2(1.0));
  vec2 warp = vec2(sin(skyUv.y * 3.1 + timeSec * 0.19) * 0.042, cos(skyUv.x * 2.6 - timeSec * 0.16) * 0.036);
  vec2 wuv = skyUv + warp;
  vec3 baseCol = wuv.y < 0.48
    ? mix(U_SPACE_TOP, U_SPACE_MID, smoothstep(0.0, 0.48, wuv.y))
    : mix(U_SPACE_MID, U_SPACE_DEEP, smoothstep(0.48, 1.0, wuv.y));
  float dTopGlow = length((wuv - vec2(0.56, 0.22)) * vec2(0.84, 1.28));
  float topGlow = clamp(1.0 - dTopGlow, 0.0, 1.0);
  baseCol = mix(baseCol, mix(U_SPACE_MID, U_LAVENDER_RIM, 0.24), topGlow * topGlow * 0.36);
  float dBokehV = length((wuv - vec2(0.86, 0.20)) * vec2(1.08, 0.90));
  float bV = clamp(1.0 - dBokehV / 0.88, 0.0, 1.0);
  baseCol += U_VIOLET_CORE * (bV * bV * 0.18);
  float dBokehW = length((wuv - vec2(0.20, 0.86)) * vec2(0.90, 1.12));
  float bW = clamp(1.0 - dBokehW / 0.72, 0.0, 1.0);
  baseCol += U_WARM_CORE * (bW * bW * 0.26);
  float diagLine = wuv.y - (0.43 + wuv.x * 0.36);
  float darkSweep = smoothstep(-0.015, 0.055, diagLine) * (1.0 - smoothstep(0.32, 0.88, wuv.x));
  baseCol = mix(baseCol, U_SPACE_DEEP * 0.62, darkSweep * 0.86);
  return clamp(baseCol, vec3(0.0), vec3(1.0));
}

vec4 intersectEllipsoid(vec3 ro, vec3 rd, vec3 center, vec3 invScale, float cRoll, float sRoll, float cTilt, float sTilt, float dofWidth) {
  vec3 roL = ro - center;
  vec3 rdL = rd;
  vec2 roXY = rot2(roL.xy, cRoll, -sRoll); roL = vec3(roXY, roL.z);
  vec2 rdXY = rot2(rdL.xy, cRoll, -sRoll); rdL = vec3(rdXY, rdL.z);
  vec2 roYZ = rot2(roL.yz, cTilt, -sTilt); roL = vec3(roL.x, roYZ);
  vec2 rdYZ = rot2(rdL.yz, cTilt, -sTilt); rdL = vec3(rdL.x, rdYZ);
  vec3 oc = roL * invScale;
  vec3 rds = rdL * invScale;
  float a = max(dot(rds, rds), 1e-4);
  float b = dot(oc, rds);
  float disc = b * b - a * (dot(oc, oc) - 1.0);
  float hitFlag = disc > 0.0 ? 1.0 : 0.0;
  float safeRoot = sqrt(max(disc, 0.0));
  return vec4((-b - safeRoot) / a, (-b + safeRoot) / a, smoothstep(0.0, max(dofWidth, 1e-3), disc), hitFlag);
}

vec3 ellipsoidNormal(vec3 ro, vec3 rd, float tHit, vec3 center, vec3 invScale, float cRoll, float sRoll, float cTilt, float sTilt) {
  vec3 pL = ro + rd * tHit - center;
  vec2 pXY = rot2(pL.xy, cRoll, -sRoll); pL = vec3(pXY, pL.z);
  vec2 pYZ = rot2(pL.yz, cTilt, -sTilt); pL = vec3(pL.x, pYZ);
  vec3 nL = safeNorm3(pL * invScale * invScale);
  vec2 nYZ = rot2(nL.yz, cTilt, sTilt); nL = vec3(nL.x, nYZ);
  vec2 nXY = rot2(nL.xy, cRoll, sRoll); nL = vec3(nXY, nL.z);
  vec3 nW = safeNorm3(nL);
  return dot(rd, nW) > 0.0 ? -nW : nW;
}

vec4 evalOrbitRing(vec3 ro, vec3 rd, vec3 center, vec3 uAxis, vec3 vAxis, vec3 normal, float radius, float coreWidth, float haloDecay) {
  float denom = dot(rd, normal);
  float validPlane = abs(denom) > 1e-4 ? 1.0 : 0.0;
  float tPlane = dot(center - ro, normal) / (abs(denom) > 1e-4 ? denom : 1.0);
  float frontValid = validPlane * (tPlane > 0.12 ? 1.0 : 0.0);
  vec3 rel = ro + rd * max(tPlane, 0.0) - center;
  float u = dot(rel, uAxis);
  float v = dot(rel, vAxis);
  float dr = abs(length(vec2(u, v)) - radius);
  float coreLin = clamp(1.0 - dr / max(coreWidth, 1e-4), 0.0, 1.0);
  float ang = (abs(u) + abs(v)) > 1e-4 ? atan(v, u) : 0.0;
  return vec4(tPlane, (coreLin * coreLin * coreLin + exp(-dr * haloDecay) * 0.42) * frontValid, ang, frontValid);
}

float schlickFresnel(float ndv) {
  float f1 = clamp(1.0 - ndv, 0.0, 1.0);
  float f2 = f1 * f1;
  return 0.04 + 0.96 * (f2 * f2 * f1);
}

float spec16(vec3 n, vec3 lDir, vec3 viewDir) {
  float ndh = clamp(dot(n, safeNorm3(lDir + viewDir)), 0.0, 1.0);
  float s2 = ndh * ndh; float s4 = s2 * s2; float s8 = s4 * s4;
  return s8 * s8;
}

void main() {
  vec2 res = max(uResolution, vec2(1.0));
  vec2 fragCoord = vec2(gl_FragCoord.x, res.y - gl_FragCoord.y);
  float minDim = max(min(res.x, res.y), 1.0);
  float aspect = res.x / res.y;
  vec2 uv = fragCoord / res;
  vec2 p = (fragCoord - res * 0.5) / minDim;
  p.y = -p.y;

  float timeSec = uViewParams.x;
  float dragYaw = uViewParams.y;
  float dragPitch = uViewParams.z;
  float breath01 = clamp(uViewParams.w, 0.0, 1.0);
  float px = clamp(uParallaxRipple.x, -1.0, 1.0);
  float py = clamp(uParallaxRipple.y, -1.0, 1.0);
  float rippleP = clamp(uParallaxRipple.z, 0.0, 1.0);
  float rippleS = clamp(uParallaxRipple.w, 0.0, 1.0);

  vec2 ripDelta = (uv - uRippleOrigin) * vec2(aspect, 1.0);
  float ripDist = length(ripDelta);
  float ripArg = (ripDist - rippleP * 1.18) * 13.5;
  float ripFade = 1.0 - rippleP;
  float rippleWave = exp(-min(ripArg * ripArg, 40.0)) * (ripFade * ripFade) * rippleS;
  vec2 ripDir = ripDelta / max(ripDist, 1e-4);

  float yaw = dragYaw + px * 0.28 + sin(timeSec * 0.42) * 0.09;
  float pitch = dragPitch + py * 0.20 + cos(timeSec * 0.34) * 0.05;
  float cy = cos(yaw), sy = sin(yaw), cp = cos(pitch), sp = sin(pitch);

  vec3 pivot = vec3(0.0, 0.0, -0.14);
  vec3 ro = vec3(0.0, 0.0, 3.20) - pivot;
  vec3 rd = safeNorm3(vec3(p * 1.15 + ripDir * (rippleWave * 0.032), -1.0));
  vec2 roXZ = rot2(ro.xz, cy, sy); ro = vec3(roXZ.x, ro.y, roXZ.y);
  vec2 rdXZ = rot2(rd.xz, cy, sy); rd = vec3(rdXZ.x, rd.y, rdXZ.y);
  vec2 roYZ = rot2(ro.yz, cp, sp); ro = vec3(ro.x, roYZ.x, roYZ.y);
  vec2 rdYZ = rot2(rd.yz, cp, sp); rd = vec3(rd.x, rdYZ.x, rdYZ.y);
  ro += pivot;

  vec3 viewDir = -rd;
  vec3 keyLight = safeNorm3(vec3(-0.56, 0.68, 0.48));
  vec3 warmLight = safeNorm3(vec3(0.62, -0.58, 0.52));
  vec2 glyphDelta = (uv - vec2(0.5, 0.45)) / vec2(0.36, 0.14);
  float glyphClear = smoothstep(0.58, 1.38, length(glyphDelta));

  vec3 col = sampleBackdrop(rd, timeSec);

  vec3 cA = vec3(-0.34 + sin(timeSec * 0.36) * 0.032, -1.78 + breath01 * 0.038, -0.44);
  vec3 invA = vec3(1.0 / 2.05, 1.0 / 1.32, 1.0 / 0.92);
  float cRA = cos(0.22), sRA = sin(0.22), cTA = cos(-0.08), sTA = sin(-0.08);
  vec4 hitA = intersectEllipsoid(ro, rd, cA, invA, cRA, sRA, cTA, sTA, 0.052);
  vec3 transA = vec3(1.0);
  if (hitA.z > 0.001) {
    float tHitA = max(hitA.x, 0.0);
    float thickA = max(hitA.y - tHitA, 0.0);
    vec3 nA = ellipsoidNormal(ro, rd, tHitA, cA, invA, cRA, sRA, cTA, sTA);
    float ndvA = clamp(dot(viewDir, nA), 0.0, 1.0);
    float fresA = schlickFresnel(ndvA);
    float f1A = clamp(1.0 - ndvA, 0.0, 1.0);
    vec3 refrA = vec3(
      sampleBackdrop(safeRefract(rd, nA, 1.0 / 1.46), timeSec).r,
      sampleBackdrop(safeRefract(rd, nA, 1.0 / 1.485), timeSec).g,
      sampleBackdrop(safeRefract(rd, nA, 1.0 / 1.515), timeSec).b
    );
    float attenA = exp(-thickA * 0.92);
    transA = vec3(mix(0.96, 0.78, 1.0 - attenA), mix(0.72, 0.30, 1.0 - attenA), mix(0.56, 0.16, 1.0 - attenA));
    float crestA = clamp(nA.y * 0.68 + 0.32, 0.0, 1.0);
    vec3 deepTang = mix(U_WARM_CORE, vec3(0.95, 0.28, 0.08), 0.32);
    vec3 amberBody = mix(deepTang, U_WARM_GLOW, clamp(crestA * crestA * 0.78 + f1A * 0.38, 0.0, 1.0));
    vec3 glassA = mix(refrA * transA, amberBody, 0.88);
    glassA += mix(U_WARM_GLOW, vec3(1.0, 0.90, 0.76), 0.52) * clamp(safePow(f1A, 1.85) * crestA * 0.64, 0.0, 0.48);
    glassA += mix(U_WARM_GLOW, vec3(1.0, 0.95, 0.90), 0.42) * (fresA * 0.34 + spec16(nA, keyLight, viewDir) * 0.26);
    glassA += U_WARM_GLOW * (rippleWave * 0.22);
    col = mix(col, glassA, hitA.z * 0.98);
  }

  vec3 cB = vec3(0.52 + cos(timeSec * 0.30) * 0.028, 0.06 + breath01 * 0.032, -0.14);
  vec3 invB = vec3(1.0 / 2.14, 1.0 / 1.18, 1.0 / 0.86);
  float cRB = cos(0.38), sRB = sin(0.38), cTB = cos(0.10), sTB = sin(0.10);
  vec4 hitB = intersectEllipsoid(ro, rd, cB, invB, cRB, sRB, cTB, sTB, 0.032);
  vec3 transB = vec3(1.0);
  if (hitB.z > 0.001) {
    float tHitB = max(hitB.x, 0.0);
    float thickB = max(hitB.y - tHitB, 0.0);
    vec3 nB = ellipsoidNormal(ro, rd, tHitB, cB, invB, cRB, sRB, cTB, sTB);
    vec3 hpB = ro + rd * tHitB;
    float ndvB = clamp(dot(viewDir, nB), 0.0, 1.0);
    float fresB = schlickFresnel(ndvB);
    float f1B = clamp(1.0 - ndvB, 0.0, 1.0);
    vec3 refrEnvB = vec3(
      sampleBackdrop(safeRefract(rd, nB, 1.0 / 1.46), timeSec).r,
      sampleBackdrop(safeRefract(rd, nB, 1.0 / 1.485), timeSec).g,
      sampleBackdrop(safeRefract(rd, nB, 1.0 / 1.515), timeSec).b
    );
    vec3 behindMix = mix(refrEnvB, col, hitA.z > 0.01 ? 0.82 : 0.44);
    float warmZone = clamp(-nB.y * 0.90 + 0.28 + hpB.x * 0.14, 0.0, 1.0);
    float warmEdge = safePow(clamp(f1B * 1.08, 0.0, 1.0), 1.35) * warmZone;
    float upperArc = clamp(nB.y * 0.78 + 0.22, 0.0, 1.0);
    float attenB = exp(-thickB * 0.68);
    transB = vec3(mix(0.92, 0.62, 1.0 - attenB), mix(0.72, 0.36, 1.0 - attenB), mix(0.94, 0.76, 1.0 - attenB));
    vec3 violetTint = mix(mix(U_SPACE_MID, U_VIOLET_CORE, 0.46 + upperArc * 0.14), U_LAVENDER_RIM, upperArc * f1B * 0.46);
    vec3 internalGlow = mix(violetTint, mix(U_VIOLET_CORE, U_WARM_CORE, 0.58), clamp(warmZone * (0.34 + f1B * 0.56), 0.0, 0.82));
    internalGlow = mix(internalGlow, U_WARM_CORE, clamp(warmEdge * 1.05, 0.0, 0.94));
    vec3 glassB = mix(behindMix * transB, internalGlow, clamp(0.30 + (1.0 - attenB) * 0.32 + f1B * 0.24, 0.0, 0.86) * 0.78);
    glassB += mix(U_WARM_CORE, U_WARM_GLOW, clamp(warmEdge * 0.85, 0.0, 1.0)) * clamp(warmEdge * warmEdge * 0.66, 0.0, 0.52);
    glassB += mix(U_LAVENDER_RIM, vec3(0.96, 0.95, 1.0), upperArc * 0.52) * clamp(safePow(f1B, 2.35) * (0.28 + upperArc * 0.42), 0.0, 0.42);
    glassB += mix(U_LAVENDER_RIM, vec3(1.0), 0.45) * (fresB * 0.28);
    glassB += vec3(0.94, 0.92, 1.0) * (spec16(nB, keyLight, viewDir) * 0.22);
    glassB += U_WARM_GLOW * (spec16(nB, warmLight, viewDir) * 0.22);
    glassB += mix(U_LAVENDER_RIM, U_WARM_GLOW, 0.42) * (rippleWave * 0.24);
    float overlap = hitA.z * hitB.z * (1.0 - abs(f1B - 0.50) * 1.45);
    glassB += mix(U_VIOLET_CORE, U_WARM_CORE, 0.44) * (clamp(overlap, 0.0, 1.0) * 0.22);
    col = mix(col, glassB, hitB.z * 0.95);
  }

  float bScale = 1.0 + 0.020 * breath01;
  vec3 cC = vec3(-0.06, 0.02, 0.30);
  vec3 invC = vec3(1.0 / (1.42 * bScale), 1.0 / (1.10 * bScale), 1.0 / 0.72);
  vec4 hitC = intersectEllipsoid(ro, rd, cC, invC, cos(-0.16), sin(-0.16), 1.0, 0.0, 0.068);
  vec3 transC = vec3(0.95, 0.94, 0.98);
  if (hitC.z > 0.001) {
    float tHitC = max(hitC.x, 0.0);
    float thickC = max(hitC.y - tHitC, 0.0);
    vec3 nC = ellipsoidNormal(ro, rd, tHitC, cC, invC, cos(-0.16), sin(-0.16), 1.0, 0.0);
    float ndvC = clamp(dot(viewDir, nC), 0.0, 1.0);
    float fresC = schlickFresnel(ndvC);
    float f1C = clamp(1.0 - ndvC, 0.0, 1.0);
    vec3 refrC = vec3(
      sampleBackdrop(safeRefract(rd, nC, 1.0 / 1.46), timeSec).r,
      sampleBackdrop(safeRefract(rd, nC, 1.0 / 1.485), timeSec).g,
      sampleBackdrop(safeRefract(rd, nC, 1.0 / 1.515), timeSec).b
    );
    float rimFadeC = 0.24 + 0.76 * glyphClear;
    float dispBand = safePow(f1C, 2.8) * rimFadeC;
    vec3 glassC = mix(col * transC, refrC, 0.08 + dispBand * 0.20);
    glassC += vec3(U_WARM_GLOW.r * f1C * 0.72, U_LAVENDER_RIM.g * f1C * 0.68, U_VIOLET_CORE.b * f1C * 0.98) * (dispBand * 0.30);
    glassC += mix(U_LAVENDER_RIM, vec3(0.98, 0.97, 1.0), 0.58) * ((fresC * 0.30 + safePow(f1C, 3.8) * 0.18) * rimFadeC);
    glassC += vec3(0.96, 0.95, 1.0) * (spec16(nC, keyLight, viewDir) * 0.18 * rimFadeC);
    glassC += U_WARM_GLOW * (spec16(nC, warmLight, viewDir) * 0.12 * rimFadeC);
    glassC += U_LAVENDER_RIM * (rippleWave * 0.22 + exp(-thickC * 1.8) * 0.015);
    col = mix(col, glassC, hitC.z * (0.14 + f1C * 0.36 * rimFadeC));
  }

  float ringGlyphMask = 0.08 + 0.92 * glyphClear;
  vec4 ring1 = evalOrbitRing(ro, rd, vec3(0.0, 0.04, -0.06), vec3(0.9135, -0.4067, 0.0), vec3(0.1474, 0.3310, 0.9320), safeNorm3(vec3(-0.3791, -0.8514, 0.3624)), 1.68, 0.018, 11.5);
  if (ring1.y > 0.002) {
    float w1 = 0.5 + 0.5 * sin(ring1.z - timeSec * 1.10);
    float w1_2 = w1 * w1;
    float comet1 = w1_2 * w1_2 * w1_2 * w1_2;
    vec3 r1Col = mix(mix(U_LAVENDER_RIM, U_WARM_GLOW, (0.5 + 0.5 * sin(ring1.z + 0.65)) * 0.72), vec3(1.0, 0.97, 0.92), comet1 * 0.68);
    vec3 occl1 = vec3(1.0);
    if (hitA.w > 0.5 && ring1.x > max(hitA.x, 0.0)) occl1 *= mix(vec3(1.0), transA * 0.45, hitA.z);
    if (hitB.w > 0.5 && ring1.x > max(hitB.x, 0.0)) occl1 *= mix(vec3(1.0), transB * 0.56, hitB.z);
    if (hitC.w > 0.5 && ring1.x > max(hitC.x, 0.0)) occl1 *= mix(vec3(1.0), transC * 0.88, hitC.z);
    col += r1Col * occl1 * clamp(ring1.y * (0.28 + comet1 * 0.52) * (1.0 + rippleWave * 1.25) * ringGlyphMask, 0.0, 0.64);
  }

  vec4 ring2 = evalOrbitRing(ro, rd, vec3(-0.02, 0.06, -0.06), vec3(0.8678, 0.4969, 0.0), vec3(-0.2342, 0.4090, 0.8820), safeNorm3(vec3(0.4383, -0.7654, 0.4713)), 1.44, 0.013, 14.5);
  if (ring2.y > 0.002) {
    float w2 = 0.5 + 0.5 * sin(-ring2.z - timeSec * 0.85 + 2.1);
    float w2_2 = w2 * w2;
    float comet2 = w2_2 * w2_2 * w2_2 * w2_2;
    vec3 r2Col = mix(mix(U_LAVENDER_RIM, vec3(0.96, 0.95, 1.0), 0.46 + comet2 * 0.42), U_WARM_GLOW, comet2 * 0.22);
    vec3 occl2 = vec3(1.0);
    if (hitA.w > 0.5 && ring2.x > max(hitA.x, 0.0)) occl2 *= mix(vec3(1.0), transA * 0.42, hitA.z);
    if (hitB.w > 0.5 && ring2.x > max(hitB.x, 0.0)) occl2 *= mix(vec3(1.0), transB * 0.54, hitB.z);
    if (hitC.w > 0.5 && ring2.x > max(hitC.x, 0.0)) occl2 *= mix(vec3(1.0), transC * 0.90, hitC.z);
    col += r2Col * occl2 * clamp(ring2.y * (0.20 + comet2 * 0.40) * (1.0 + rippleWave * 1.15) * ringGlyphMask, 0.0, 0.48);
  }

  float dText = length((uv - vec2(0.5, 0.45)) * vec2(1.10, 1.95));
  float textShield = clamp(1.0 - dText / 0.56, 0.0, 1.0);
  col = mix(col, col * 0.88 + U_SPACE_TOP * 0.10, textShield * textShield * 0.28);
  col += mix(U_LAVENDER_RIM, U_WARM_GLOW, 0.45) * (rippleWave * 0.18);
  vec3 overCol = max(col - vec3(0.76), vec3(0.0));
  col = min(col, vec3(0.76)) + overCol / (overCol + vec3(0.24)) * vec3(0.24);
  vec2 edgeDist = abs(uv - vec2(0.5)) * 2.0;
  col *= 1.0 - clamp(edgeDist.x * edgeDist.x * 0.08 + edgeDist.y * edgeDist.y * 0.10, 0.0, 0.16);
  col += U_LAVENDER_RIM * (exp(-max(fragCoord.y, 0.0) / 3.0) * 0.11);
  col += vec3((ignNoise(fragCoord) - 0.5) * (1.8 / 255.0));
  gl_FragColor = vec4(clamp(col, vec3(0.0), vec3(1.0)), 1.0);
}
`;

class AboutOrbit3DField {
  constructor(canvas) {
    this.canvas = canvas;
    this.gl = null;
    this.ctx2d = null;
    this.program = null;
    this.rafId = 0;
    this.running = false;
    this.isVisible = false;
    this.timeSec = 1.6;
    this.lastTs = 0;
    this.dragYaw = 0;
    this.dragPitch = 0;
    this.targetYaw = 0;
    this.targetPitch = 0;
    this.dragging = false;
    this.parallaxX = 0;
    this.parallaxY = 0;
    this.targetPx = 0;
    this.targetPy = 0;
    this.rippleProgress = 1;
    this.rippleStrength = 0;
    this.rippleOriginX = 0.5;
    this.rippleOriginY = 0.5;
    this.init();
    this.resize();
    this.draw();
    window.addEventListener('resize', () => { this.resize(); this.draw(); }, { passive: true });
  }

  init() {
    if (!this.canvas) return;
    const gl = this.canvas.getContext('webgl', { alpha: false, antialias: false, depth: false, preserveDrawingBuffer: false });
    if (gl) {
      const compile = (type, src) => {
        const s = gl.createShader(type);
        gl.shaderSource(s, src);
        gl.compileShader(s);
        if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) {
          gl.deleteShader(s);
          return null;
        }
        return s;
      };
      const vs = compile(gl.VERTEX_SHADER, ABOUT_ORBIT_VERT);
      const fs = compile(gl.FRAGMENT_SHADER, ABOUT_ORBIT_FRAG);
      if (vs && fs) {
        const prog = gl.createProgram();
        gl.attachShader(prog, vs);
        gl.attachShader(prog, fs);
        gl.linkProgram(prog);
        if (gl.getProgramParameter(prog, gl.LINK_STATUS)) {
          this.gl = gl;
          this.program = prog;
          gl.useProgram(prog);
          const buf = gl.createBuffer();
          gl.bindBuffer(gl.ARRAY_BUFFER, buf);
          gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 1, -1, -1, 1, 1, 1]), gl.STATIC_DRAW);
          const loc = gl.getAttribLocation(prog, 'aPos');
          gl.enableVertexAttribArray(loc);
          gl.vertexAttribPointer(loc, 2, gl.FLOAT, false, 0, 0);
          this.uRes = gl.getUniformLocation(prog, 'uResolution');
          this.uView = gl.getUniformLocation(prog, 'uViewParams');
          this.uPR = gl.getUniformLocation(prog, 'uParallaxRipple');
          this.uOrig = gl.getUniformLocation(prog, 'uRippleOrigin');
          return;
        }
      }
    }
    this.ctx2d = this.canvas.getContext('2d');
  }

  resize() {
    if (!this.canvas) return;
    const rect = this.canvas.getBoundingClientRect();
    const dpr = Math.min(window.devicePixelRatio || 1, 1.5);
    const w = Math.max(1, Math.round((rect.width || 320) * dpr));
    const h = Math.max(1, Math.round((rect.height || 308) * dpr));
    if (this.canvas.width !== w || this.canvas.height !== h) {
      this.canvas.width = w;
      this.canvas.height = h;
    }
    if (this.gl) {
      this.gl.viewport(0, 0, w, h);
    }
  }

  triggerRipple(normX = 0.5, normY = 0.5) {
    this.rippleOriginX = Math.max(0, Math.min(1, normX));
    this.rippleOriginY = Math.max(0, Math.min(1, normY));
    this.rippleProgress = 0;
    this.rippleStrength = 1;
    this.draw();
    this.syncRunning();
  }

  setVisible(isVisible) {
    this.isVisible = !!isVisible;
    this.syncRunning();
  }

  start() {
    this.syncRunning();
  }

  stop() {
    if (this.rafId) {
      cancelAnimationFrame(this.rafId);
      this.rafId = 0;
    }
    this.running = false;
    this.lastTs = 0;
    this.draw();
  }

  syncRunning() {
    const shouldRun = this.isVisible && !document.hidden && !isMotionPaused();
    if (shouldRun && !this.running) {
      this.running = true;
      this.lastTs = 0;
      this.rafId = requestAnimationFrame((ts) => this.tick(ts));
    } else if (!shouldRun && this.running) {
      this.stop();
    }
  }

  tick(ts) {
    if (!this.running) return;
    const dt = this.lastTs ? Math.min(0.05, Math.max(0, (ts - this.lastTs) / 1000)) : 0.016;
    this.lastTs = ts;
    this.timeSec += dt;
    const k = 1 - Math.exp(-dt * 8.5);
    this.parallaxX += (this.targetPx - this.parallaxX) * k;
    this.parallaxY += (this.targetPy - this.parallaxY) * k;
    if (!this.dragging) {
      const springK = 1 - Math.exp(-dt * 6.5);
      this.dragYaw += (0 - this.dragYaw) * springK;
      this.dragPitch += (0 - this.dragPitch) * springK;
    } else {
      this.dragYaw += (this.targetYaw - this.dragYaw) * k;
      this.dragPitch += (this.targetPitch - this.dragPitch) * k;
    }
    if (this.rippleStrength > 0.005) {
      this.rippleProgress += dt / 0.95;
      if (this.rippleProgress >= 1) {
        this.rippleProgress = 1;
        this.rippleStrength = 0;
      }
    }
    this.draw();
    this.rafId = requestAnimationFrame((nextTs) => this.tick(nextTs));
  }

  draw() {
    if (this.gl && this.program) {
      const gl = this.gl;
      gl.useProgram(this.program);
      gl.uniform2f(this.uRes, this.canvas.width, this.canvas.height);
      const breath01 = 0.5 + 0.5 * Math.sin(this.timeSec * 0.9);
      gl.uniform4f(this.uView, this.timeSec, this.dragYaw, this.dragPitch, breath01);
      gl.uniform4f(this.uPR, this.parallaxX, this.parallaxY, this.rippleProgress, this.rippleStrength);
      gl.uniform2f(this.uOrig, this.rippleOriginX, this.rippleOriginY);
      gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4);
      return;
    }
    if (this.ctx2d) {
      const ctx = this.ctx2d;
      const w = this.canvas.width;
      const h = this.canvas.height;
      const bg = ctx.createLinearGradient(0, 0, w, h);
      bg.addColorStop(0, '#161238');
      bg.addColorStop(0.55, '#291f63');
      bg.addColorStop(1, '#0c0b22');
      ctx.fillStyle = bg;
      ctx.fillRect(0, 0, w, h);
      const orb1 = ctx.createRadialGradient(w * 0.3, h * 0.88, w * 0.05, w * 0.3, h * 0.88, w * 0.55);
      orb1.addColorStop(0, 'rgba(255, 155, 61, 0.92)');
      orb1.addColorStop(0.65, 'rgba(255, 107, 43, 0.72)');
      orb1.addColorStop(1, 'rgba(255, 107, 43, 0)');
      ctx.fillStyle = orb1;
      ctx.fillRect(0, 0, w, h);
      const orb2 = ctx.createRadialGradient(w * 0.62, h * 0.48, w * 0.08, w * 0.62, h * 0.48, w * 0.52);
      orb2.addColorStop(0, 'rgba(196, 181, 253, 0.55)');
      orb2.addColorStop(0.6, 'rgba(168, 85, 247, 0.46)');
      orb2.addColorStop(1, 'rgba(41, 31, 99, 0)');
      ctx.fillStyle = orb2;
      ctx.fillRect(0, 0, w, h);
    }
  }
}

const aboutOrbitField = new AboutOrbit3DField(document.getElementById('about3d-canvas'));
const about3dCardEl = document.getElementById('about3d-hero-card');
if (about3dCardEl) {
  let startX = 0;
  let startY = 0;
  let moved = false;
  about3dCardEl.addEventListener('pointermove', (e) => {
    const rect = about3dCardEl.getBoundingClientRect();
    const nx = ((e.clientX - rect.left) / Math.max(rect.width, 1)) * 2 - 1;
    const ny = ((e.clientY - rect.top) / Math.max(rect.height, 1)) * 2 - 1;
    aboutOrbitField.targetPx = Math.max(-1, Math.min(1, nx * 0.65));
    aboutOrbitField.targetPy = Math.max(-1, Math.min(1, -ny * 0.65));
    if (aboutOrbitField.dragging) {
      const dx = e.clientX - startX;
      const dy = e.clientY - startY;
      if (Math.hypot(dx, dy) > 6) moved = true;
      aboutOrbitField.targetYaw = Math.max(-0.85, Math.min(0.85, dx * 0.006));
      aboutOrbitField.targetPitch = Math.max(-0.35, Math.min(0.35, dy * 0.0025));
    }
  }, { passive: true });
  about3dCardEl.addEventListener('pointerdown', (e) => {
    if (e.target instanceof Element && e.target.closest('#about3d-ota-pill')) return;
    aboutOrbitField.dragging = true;
    startX = e.clientX;
    startY = e.clientY;
    moved = false;
  }, { passive: true });
  const endDrag = (e) => {
    if (!aboutOrbitField.dragging) return;
    aboutOrbitField.dragging = false;
    aboutOrbitField.targetYaw = 0;
    aboutOrbitField.targetPitch = 0;
    if (!moved && e && e.type === 'pointerup') {
      const rect = about3dCardEl.getBoundingClientRect();
      aboutOrbitField.triggerRipple(
        (e.clientX - rect.left) / Math.max(rect.width, 1),
        (e.clientY - rect.top) / Math.max(rect.height, 1)
      );
    }
  };
  window.addEventListener('pointerup', endDrag, { passive: true });
  window.addEventListener('pointercancel', endDrag, { passive: true });
  about3dCardEl.addEventListener('pointerleave', () => {
    aboutOrbitField.targetPx = 0;
    aboutOrbitField.targetPy = 0;
  }, { passive: true });
}

const aboutOtaPillBtn = document.getElementById('about3d-ota-pill');
let aboutOtaTimer = 0;
aboutOtaPillBtn?.addEventListener('click', () => {
  clearTimeout(aboutOtaTimer);
  aboutOtaPillBtn.textContent = '正在检查…';
  aboutOrbitField.triggerRipple(0.5, 0.84);
  aboutOtaTimer = setTimeout(() => {
    aboutOtaPillBtn.textContent = '已是最新版本 v2.0.0';
    aboutOtaTimer = setTimeout(() => {
      aboutOtaPillBtn.textContent = '已是最新版本';
    }, 1800);
  }, 650);
});

const allFields = [heroField, morphLeftField, morphRightField, darkField, aboutOrbitField];
const lightFields = [heroField];

// 初始根据首屏实际位置设定可见态，避免离屏 WebGL 在首个 IO 回调前无谓调度 rAF
allFields.forEach((f) => {
  f.isVisible = isElementNearViewport(f.canvas, 80);
});

function forceDrawVisibleWebGL() {
  allFields.forEach((f) => {
    if (f.isVisible && !f.contextLost) {
      f.draw();
    }
  });
}

function syncPageColorScheme(isDark) {
  morphLeftField.setDarkMode(isDark);
  morphRightField.setDarkMode(isDark);
  lightFields.forEach((f) => {
    f.theme = isDark ? 'dark' : 'light';
    if (!hasCustomThemeSynced) {
      f.setColors(isDark ? ANTIGRAVITY_PAGE_DARK_COLORS : ANTIGRAVITY_LIGHT_COLORS);
    } else if (!f.running) {
      f.draw();
    }
  });
}

// ============================================================
// 3B. 分段控件物理滑轨胶囊控制器（translate3d + width，支持 ResizeObserver 与 <dialog> 重测）
// ============================================================
function createSegmentedThumb(container, activeSelector) {
  if (!container) return null;
  const thumb = document.createElement('span');
  thumb.className = 'seg-thumb is-no-transition';
  thumb.setAttribute('aria-hidden', 'true');
  container.prepend(thumb);
  container.classList.add('has-seg-thumb');

  let hasPositioned = false;
  let roRaf = 0;

  const update = (immediate = false) => {
    const activeEl = container.querySelector(activeSelector);
    if (!activeEl || container.offsetWidth === 0 || activeEl.offsetWidth === 0) {
      thumb.style.opacity = '0';
      return;
    }
    const skipAnim = immediate || !hasPositioned || isMotionPaused();
    if (skipAnim) {
      thumb.classList.add('is-no-transition');
    }
    thumb.style.width = `${activeEl.offsetWidth}px`;
    thumb.style.height = `${activeEl.offsetHeight}px`;
    thumb.style.transform = `translate3d(${activeEl.offsetLeft}px, ${activeEl.offsetTop}px, 0)`;
    thumb.style.opacity = '1';
    if (skipAnim) {
      void thumb.offsetWidth;
      thumb.classList.remove('is-no-transition');
    }
    hasPositioned = true;
  };

  if (typeof ResizeObserver === 'function') {
    const ro = new ResizeObserver(() => {
      if (roRaf) cancelAnimationFrame(roRaf);
      roRaf = requestAnimationFrame(() => {
        roRaf = 0;
        update(true);
      });
    });
    ro.observe(container);
  }

  return { update };
}

const drawerThemeThumb = createSegmentedThumb(
  document.querySelector('.drawer-theme-seg'),
  '.drawer-theme-btn.is-active'
);

const THEME_PREF_LABELS = {
  auto: '跟随系统',
  light: '浅色',
  dark: '深色'
};

function applyThemePreference(pref, persist = false) {
  const validPref = pref === 'light' || pref === 'dark' ? pref : 'auto';
  currentThemePref = validPref;
  const isDark = resolveDarkState(validPref);
  const resolved = isDark ? 'dark' : 'light';
  const root = document.documentElement;

  root.setAttribute('data-theme-pref', validPref);
  root.setAttribute('data-color-scheme', resolved);

  const themeColorMeta = document.getElementById('theme-color-meta');
  if (themeColorMeta) themeColorMeta.setAttribute('content', isDark ? '#0b0d13' : '#ffffff');
  const colorSchemeMeta = document.getElementById('color-scheme-meta');
  if (colorSchemeMeta) colorSchemeMeta.setAttribute('content', resolved);

  const toggleBtn = document.getElementById('theme-toggle');
  if (toggleBtn) {
    const label = `主题模式：${THEME_PREF_LABELS[validPref]}（点击切换）`;
    toggleBtn.setAttribute('title', label);
    toggleBtn.setAttribute('aria-label', label);
  }

  document.querySelectorAll('.drawer-theme-btn').forEach((btn) => {
    const active = btn.getAttribute('data-theme-option') === validPref;
    btn.classList.toggle('is-active', active);
    btn.setAttribute('aria-pressed', active ? 'true' : 'false');
  });
  drawerThemeThumb?.update();

  if (persist) {
    try {
      localStorage.setItem('classtrack-theme-pref', validPref);
    } catch {}
  }

  syncPageColorScheme(isDark);
}

applyThemePreference(currentThemePref, false);

// 桌面端 pointer: fine 明暗切换圆形光波（View Transitions API，防快速连点同帧重入死锁 + 竞态版本号守卫 + WebGL 同步重绘）
let activeThemeTransition = null;
let themeTransitionTimeout = 0;
let lastThemeVtStartAt = 0;
let themeApplyVersion = 0;
const themeToggleBtn = document.getElementById('theme-toggle');
if (themeToggleBtn) {
  themeToggleBtn.addEventListener('click', (e) => {
    const myVersion = ++themeApplyVersion;
    const sys = getSystemDark() ? 'dark' : 'light';
    const opposite = sys === 'dark' ? 'light' : 'dark';
    let nextPref = 'auto';
    if (currentThemePref === 'auto') {
      nextPref = opposite;
    } else if (currentThemePref === opposite) {
      nextPref = sys;
    } else {
      nextPref = 'auto';
    }

    const prevResolved = resolveDarkState(currentThemePref) ? 'dark' : 'light';
    const nextResolved = resolveDarkState(nextPref) ? 'dark' : 'light';
    const root = document.documentElement;
    const now = performance.now();

    // 若前一次全屏 :root VT 仍在途或冷却中，先跳过旧过渡并立即同步切色，避免同调用栈重入 startViewTransition 卡死渲染线程
    if (activeThemeTransition || (now - lastThemeVtStartAt) < 420) {
      if (activeThemeTransition) {
        const pending = activeThemeTransition;
        activeThemeTransition = null;
        clearTimeout(themeTransitionTimeout);
        themeTransitionTimeout = 0;
        root.classList.remove('vt-theme-wipe');
        try {
          pending.skipTransition?.();
        } catch {}
      }
      applyThemePreference(nextPref, true);
      forceDrawVisibleWebGL();
      return;
    }

    const canWipe =
      prevResolved !== nextResolved &&
      !isMotionPaused() &&
      finePointerQuery.matches &&
      typeof document.startViewTransition === 'function';

    if (!canWipe) {
      applyThemePreference(nextPref, true);
      forceDrawVisibleWebGL();
      return;
    }

    const rect = themeToggleBtn.getBoundingClientRect();
    const x = e.clientX || (rect.left + rect.width / 2);
    const y = e.clientY || (rect.top + rect.height / 2);
    const endRadius = Math.hypot(
      Math.max(x, window.innerWidth - x),
      Math.max(y, window.innerHeight - y)
    );

    lastThemeVtStartAt = now;
    root.classList.add('vt-theme-wipe');
    let transition = null;
    try {
      transition = document.startViewTransition(() => {
        if (myVersion !== themeApplyVersion) return;
        applyThemePreference(nextPref, true);
        forceDrawVisibleWebGL();
      });
    } catch {
      root.classList.remove('vt-theme-wipe');
      applyThemePreference(nextPref, true);
      forceDrawVisibleWebGL();
      return;
    }

    activeThemeTransition = transition;
    const cleanupTransition = () => {
      if (activeThemeTransition === transition) {
        activeThemeTransition = null;
        clearTimeout(themeTransitionTimeout);
        themeTransitionTimeout = 0;
        root.classList.remove('vt-theme-wipe');
      }
    };
    themeTransitionTimeout = setTimeout(cleanupTransition, 650);

    transition.ready
      .then(() => {
        if (activeThemeTransition !== transition) return;
        document.documentElement.animate(
          {
            clipPath: [
              `circle(0px at ${x}px ${y}px)`,
              `circle(${endRadius}px at ${x}px ${y}px)`
            ]
          },
          {
            duration: 360,
            easing: 'cubic-bezier(0.22, 1, 0.36, 1)',
            pseudoElement: '::view-transition-new(root)'
          }
        );
      })
      .catch(() => {});

    transition.finished
      .catch(() => {})
      .finally(cleanupTransition);
  });
}

document.querySelectorAll('.drawer-theme-btn').forEach((btn) => {
  btn.addEventListener('click', () => {
    applyThemePreference(btn.getAttribute('data-theme-option'), true);
  });
});

const refreshAutoThemeIfNeeded = () => {
  if (currentThemePref === 'auto') {
    applyThemePreference('auto', false);
  }
};

if (typeof colorSchemeQuery.addEventListener === 'function') {
  colorSchemeQuery.addEventListener('change', refreshAutoThemeIfNeeded);
} else if (typeof colorSchemeQuery.addListener === 'function') {
  colorSchemeQuery.addListener(refreshAutoThemeIfNeeded);
}

let syncBouncerWave = () => {};
let stopBouncerWave = () => {};
let finishStatementTypingImmediately = () => {};
let stopCursorPill = () => {};
let resetBouncerScrubOnPause = () => {};
let scheduleScrollWork = () => {};

const heroSectionEl = document.querySelector('.hero-section');
const heroCanvasEl = document.getElementById('hero-canvas');
const headerEl = document.getElementById('site-header');
const scrollProgressBarEl = document.getElementById('scroll-progress-bar');

function syncMotionLoop() {
  const paused = isMotionPaused();
  lastAppliedMotionPaused = paused;
  const root = document.documentElement;
  root.setAttribute('data-motion', paused ? 'paused' : 'running');

  const toggleBtn = document.getElementById('motion-toggle');
  if (toggleBtn) {
    toggleBtn.textContent = paused ? '播放动效' : '暂停动效';
    toggleBtn.setAttribute('aria-pressed', paused ? 'true' : 'false');
  }

  if (paused) {
    allFields.forEach((f) => f.stop());
    stopBouncerWave();
    finishStatementTypingImmediately();
    stopCursorPill();
    if (heroCanvasEl) heroCanvasEl.style.opacity = '1';
    resetBouncerScrubOnPause();
  } else {
    allFields.forEach((f) => f.start());
    syncBouncerWave();
    scheduleScrollWork();
  }
}

ensureMotionStateSynced = () => {
  const paused = isMotionPaused();
  if (paused !== lastAppliedMotionPaused) {
    syncMotionLoop();
  }
  return paused;
};

document.addEventListener('visibilitychange', () => {
  if (!document.hidden) {
    refreshAutoThemeIfNeeded();
  }
  ensureMotionStateSynced();
  allFields.forEach((f) => f.syncRunning());
  syncBouncerWave();
});
window.addEventListener('pageshow', () => {
  refreshAutoThemeIfNeeded();
  ensureMotionStateSynced();
});
window.addEventListener('focus', () => {
  refreshAutoThemeIfNeeded();
  ensureMotionStateSynced();
});

document.getElementById('motion-toggle').addEventListener('click', () => {
  userPausedMotion = !userPausedMotion;
  syncMotionLoop();
});

const onReducedMotionChange = () => {
  ensureMotionStateSynced();
};
if (typeof reducedMotionQuery.addEventListener === 'function') {
  reducedMotionQuery.addEventListener('change', onReducedMotionChange);
} else if (typeof reducedMotionQuery.addListener === 'function') {
  reducedMotionQuery.addListener(onReducedMotionChange);
}

const canvasObserver = new IntersectionObserver((entries) => {
  for (const entry of entries) {
    const field = allFields.find((f) => f.canvas === entry.target);
    if (field) {
      field.setVisible(entry.isIntersecting);
    }
  }
}, { rootMargin: '80px 0px', threshold: 0 });

allFields.forEach((f) => canvasObserver.observe(f.canvas));

// 鼠标引力交互 & 50/50 悬停聚拢变形绑定
const bindPointer = (el, field) => {
  el.addEventListener('pointermove', (e) => field.updatePointer(e.clientX, e.clientY), { passive: true });
  el.addEventListener('pointerleave', () => field.clearPointer());
};
bindPointer(document.querySelector('.hero-section'), heroField);
bindPointer(document.querySelector('.dark-cta-card'), darkField);

const bindMorphCol = (selector, morphField) => {
  const col = document.querySelector(selector);
  const coarseQuery = window.matchMedia('(pointer: coarse)');
  let manualToggled = false;

  col.addEventListener('pointerenter', (e) => {
    if (e.pointerType !== 'touch' && !coarseQuery.matches) {
      morphField.setHover(true);
    }
  });
  col.addEventListener('pointerleave', (e) => {
    if (e.pointerType !== 'touch' && !coarseQuery.matches) {
      morphField.setHover(false);
    }
  });
  col.addEventListener('click', (e) => {
    if (coarseQuery.matches && !e.target.closest('a, button')) {
      manualToggled = true;
      morphField.setHover(!morphField.isHovering);
    }
  });

  const colObserver = new IntersectionObserver((entries) => {
    if (!coarseQuery.matches) return;
    for (const entry of entries) {
      if (entry.intersectionRatio >= 0.52 && !manualToggled) {
        morphField.setHover(true);
      } else if (entry.intersectionRatio < 0.12) {
        manualToggled = false;
        morphField.setHover(false);
      }
    }
  }, { threshold: [0.12, 0.52] });
  colObserver.observe(col);
};
bindMorphCol('[data-morph-shape="vinyl"]', morphLeftField);
bindMorphCol('[data-morph-shape="headphones"]', morphRightField);

// 顶栏主导航 Scrollspy（单一 IntersectionObserver 驱动 .is-current）
const navLinks = Array.from(document.querySelectorAll('.main-nav a[href^="#"]'));
const spySections = navLinks
  .map((link) => {
    const id = link.getAttribute('href')?.slice(1);
    const section = id ? document.getElementById(id) : null;
    return section ? { id, link, section } : null;
  })
  .filter(Boolean);

const spyVisibleRatios = new Map();
const setActiveNavSection = (activeId) => {
  navLinks.forEach((link) => {
    const isCurrent = activeId && link.getAttribute('href') === `#${activeId}`;
    link.classList.toggle('is-current', Boolean(isCurrent));
    if (isCurrent) link.setAttribute('aria-current', 'location');
    else link.removeAttribute('aria-current');
  });
};

if (spySections.length) {
  const spyObserver = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      spyVisibleRatios.set(entry.target.id, entry.isIntersecting ? entry.intersectionRatio : 0);
    }
    if (window.scrollY < 160) {
      setActiveNavSection(null);
      return;
    }
    let bestId = null;
    let bestRatio = 0;
    for (const { id } of spySections) {
      const ratio = spyVisibleRatios.get(id) || 0;
      if (ratio > bestRatio) {
        bestRatio = ratio;
        bestId = id;
      }
    }
    if (bestId) setActiveNavSection(bestId);
  }, { rootMargin: '-18% 0px -52% 0px', threshold: [0, 0.15, 0.35, 0.6] });

  spySections.forEach(({ section }) => spyObserver.observe(section));
}

if (!supportsViewTimeline && !isMotionPaused()) {
  const revealEls = document.querySelectorAll('.reveal-on-scroll');
  revealEls.forEach((el) => el.classList.add('js-reveal-pending'));
  const revealObserver = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      if (entry.isIntersecting) {
        entry.target.classList.add('is-visible');
        revealObserver.unobserve(entry.target);
      }
    }
  }, { threshold: 0.1 });
  revealEls.forEach((el) => revealObserver.observe(el));
}

// ============================================================
// 4. 26 枚圆盘行进正弦波（真休眠）+ rAF 节流滚动视差 + 防闪屏 rAF 打字机
// ============================================================
const BOUNCER_PATHS = [
  '<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="2.5"/>',
  '<path d="M3 12h3l3-6 4 12 3-6h5"/>',
  '<rect x="4" y="5" width="16" height="14" rx="4"/><path d="M8 10h8M8 14h5"/>',
  '<rect x="3" y="8" width="18" height="8" rx="4"/><circle cx="8" cy="12" r="1.5" fill="currentColor"/>',
  '<path d="M9 18V5l11-2v13"/><circle cx="6" cy="18" r="2.5"/><circle cx="17" cy="16" r="2.5"/>',
  '<rect x="5" y="11" width="14" height="9" rx="2"/><path d="M8 11V7a4 4 0 0 1 8 0v4"/>',
  '<circle cx="12" cy="13" r="7"/><path d="M12 10v3l2 2M9 3h6"/>',
  '<path d="M4 6h16v12H4z"/><path d="M4 10h16M10 6v12"/>',
  '<rect x="7" y="6" width="10" height="12" rx="2"/><path d="M9 6V3h6v3M9 18v3h6v-3"/>',
  '<path d="M12 3l2.4 5.6L20 11l-5.6 2.4L12 19l-2.4-5.6L4 11l5.6-2.4z"/>',
  '<polyline points="4 17 10 11 4 5"/><line x1="12" y1="19" x2="20" y2="19"/>'
];

const bouncerSection = document.querySelector('.bouncer-section');
const bouncerStrip = document.getElementById('bouncer-strip');
const bouncerDiscs = [];

for (let i = 0; i < 26; i++) {
  const li = document.createElement('li');
  li.className = 'bouncer-item';
  const disc = document.createElement('div');
  disc.className = 'bouncer-disc';
  disc.innerHTML = `<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">${BOUNCER_PATHS[i % BOUNCER_PATHS.length]}</svg>`;
  li.appendChild(disc);
  bouncerStrip.appendChild(li);
  bouncerDiscs.push(disc);
}

let bouncerOffsets = [];
function measureBouncerOffsets() {
  const listLeft = bouncerStrip.getBoundingClientRect().left;
  bouncerOffsets = bouncerDiscs.map((d) => {
    const r = d.getBoundingClientRect();
    return r.left - listLeft + r.width / 2;
  });
}
measureBouncerOffsets();

let bouncerWaveVisible = isElementNearViewport(bouncerSection, 100);
let bouncerWavePhase = 0;
let bouncerRaf = 0;
let bouncerLastTime = performance.now();

function applyBouncerWave(phasePx) {
  const wavelength = Math.max(960, window.innerWidth);
  const amp = window.innerWidth < 640 ? 22 : 35;
  for (let i = 0; i < bouncerDiscs.length; i++) {
    const cx = bouncerOffsets[i] ?? i * 106;
    const angle = ((cx + phasePx) / wavelength) * Math.PI * 2;
    const y = Math.sin(angle) * amp;
    bouncerDiscs[i].style.transform = `translate3d(0, ${y.toFixed(2)}px, 0)`;
  }
}

applyBouncerWave(0);

stopBouncerWave = () => {
  if (bouncerRaf) {
    cancelAnimationFrame(bouncerRaf);
    bouncerRaf = 0;
  }
  bouncerSection?.classList.remove('is-wave-active');
};

syncBouncerWave = () => {
  const shouldRun = bouncerWaveVisible && !document.hidden && !ensureMotionStateSynced();
  if (!shouldRun) {
    stopBouncerWave();
    return;
  }
  if (bouncerRaf) return;
  bouncerSection?.classList.add('is-wave-active');
  bouncerLastTime = performance.now();
  const loop = (now) => {
    if (!bouncerWaveVisible || document.hidden || ensureMotionStateSynced()) {
      stopBouncerWave();
      return;
    }
    const dt = Math.min(0.05, (now - bouncerLastTime) / 1000);
    bouncerLastTime = now;
    const wavelength = Math.max(960, window.innerWidth);
    bouncerWavePhase = (bouncerWavePhase + (dt / 7.0) * wavelength) % wavelength;
    applyBouncerWave(bouncerWavePhase);
    bouncerRaf = requestAnimationFrame(loop);
  };
  bouncerRaf = requestAnimationFrame(loop);
};

const bouncerObserver = new IntersectionObserver((entries) => {
  for (const e of entries) {
    bouncerWaveVisible = e.isIntersecting;
    syncBouncerWave();
  }
}, { rootMargin: '100px 0px', threshold: 0 });
bouncerObserver.observe(bouncerSection);

// 滚动水平视差（受可见性与暂停总控约束）
const updateBouncerScrub = () => {
  if (!bouncerSection || !bouncerStrip) return;
  if (isMotionPaused()) {
    bouncerStrip.style.transform = 'translate3d(-50%, 0, 0)';
    return;
  }
  if (!bouncerWaveVisible) return;
  const rect = bouncerSection.getBoundingClientRect();
  const vh = window.innerHeight || 900;
  const progress = Math.max(0, Math.min(1, (vh - rect.top) / (vh + rect.height)));
  const maxShift = window.innerWidth < 640 ? 75 : 125;
  const shiftX = maxShift - progress * (maxShift * 2);
  bouncerStrip.style.transform = `translate3d(calc(-50% + ${shiftX.toFixed(1)}px), 0, 0)`;
};

resetBouncerScrubOnPause = () => {
  if (bouncerStrip) {
    bouncerStrip.style.transform = 'translate3d(-50%, 0, 0)';
  }
};

// 合并后的 rAF 节流全局滚动调度器（顶栏状态 + 进度条降级 + Hero 淡出降级 + 波浪视差）
let scrollTicking = false;
const runScrollWork = () => {
  scrollTicking = false;
  const scrollY = window.scrollY || 0;
  if (headerEl) {
    headerEl.classList.toggle('header--scrolled', scrollY > 40);
  }
  if (scrollY < 160) {
    setActiveNavSection(null);
  }
  if (scrollProgressBarEl && (!supportsScrollTimeline || isMotionPaused())) {
    const maxScroll = Math.max(1, document.documentElement.scrollHeight - window.innerHeight);
    const ratio = Math.max(0, Math.min(1, scrollY / maxScroll));
    scrollProgressBarEl.style.setProperty('--scroll-progress', ratio.toFixed(4));
  }
  if (heroCanvasEl && heroSectionEl) {
    if (isMotionPaused()) {
      heroCanvasEl.style.opacity = '1';
    } else if (!supportsViewExitTimeline) {
      const rect = heroSectionEl.getBoundingClientRect();
      const progress = Math.max(0, Math.min(1, -rect.top / Math.max(1, rect.height * 0.78)));
      heroCanvasEl.style.opacity = String(1 - progress);
    } else if (heroCanvasEl.style.opacity) {
      heroCanvasEl.style.opacity = '';
    }
  }
  updateBouncerScrub();
};

scheduleScrollWork = () => {
  if (scrollTicking) return;
  scrollTicking = true;
  requestAnimationFrame(runScrollWork);
};

runScrollWork();
window.addEventListener('scroll', scheduleScrollWork, { passive: true });

// 全局 resize 150ms 防抖（忽略移动端地址栏纯高度微变，避免粒子场反复重建闪屏）
let globalResizeTimer = 0;
let lastResizeWidth = window.innerWidth;
let lastResizeHeight = window.innerHeight;
window.addEventListener('resize', () => {
  clearTimeout(globalResizeTimer);
  globalResizeTimer = setTimeout(() => {
    const nextW = window.innerWidth;
    const nextH = window.innerHeight;
    const dw = Math.abs(nextW - lastResizeWidth);
    const dh = Math.abs(nextH - lastResizeHeight);
    if (dw < 2 && dh < 120) return;
    lastResizeWidth = nextW;
    lastResizeHeight = nextH;

    allFields.forEach((f) => {
      f.resize();
      if (typeof f.seedPoints === 'function') f.seedPoints();
      if (typeof f.stepSimulation === 'function') f.stepSimulation(f.time);
      else if (typeof f.step === 'function') f.step(0.016);
      f.draw();
    });
    measureBouncerOffsets();
    applyBouncerWave(bouncerWavePhase);
    scheduleScrollWork();
  }, 150);
}, { passive: true });

// 宣言流光竖线打字机入场（rAF 步进 + 入屏前防闪屏 + 暂停立即直出全文）
const statementEl = document.querySelector('.editorial-statement');
const statementTextEl = document.getElementById('statement-text');
const statementCaretEl = document.getElementById('statement-caret');
const fullStatement = statementTextEl.getAttribute('data-full-text') || statementTextEl.textContent;
let statementTyped = false;
let statementTypeRaf = 0;
let statementCaretTimer = 0;

if (statementEl) {
  statementEl.setAttribute('aria-label', fullStatement);
}

// 尚未入屏且动效开启时预清空，防止滚动入屏瞬间先闪全文再重写
if (!isMotionPaused() && statementEl && statementEl.getBoundingClientRect().top > window.innerHeight * 0.9) {
  statementTextEl.textContent = '';
}

const statementObserver = new IntersectionObserver((entries) => {
  for (const entry of entries) {
    if (!entry.isIntersecting || statementTyped) continue;
    statementTyped = true;
    statementObserver.disconnect();
    if (isMotionPaused()) {
      statementTextEl.textContent = fullStatement;
      statementCaretEl.classList.add('is-done');
      return;
    }
    statementTextEl.textContent = '';
    statementCaretEl.classList.remove('is-done');
    const startTs = performance.now();
    const msPerChar = 24;
    let lastCount = 0;

    const stepType = (now) => {
      if (isMotionPaused()) {
        finishStatementTypingImmediately();
        return;
      }
      const nextCount = Math.min(fullStatement.length, Math.floor((now - startTs) / msPerChar) + 1);
      if (nextCount !== lastCount) {
        lastCount = nextCount;
        statementTextEl.textContent = fullStatement.slice(0, nextCount);
      }
      if (nextCount >= fullStatement.length) {
        statementTypeRaf = 0;
        statementCaretTimer = setTimeout(() => {
          statementCaretEl.classList.add('is-done');
        }, 500);
        return;
      }
      statementTypeRaf = requestAnimationFrame(stepType);
    };
    statementTypeRaf = requestAnimationFrame(stepType);
  }
}, { rootMargin: '0px 0px -16% 0px', threshold: 0.1 });

finishStatementTypingImmediately = () => {
  if (statementTypeRaf) {
    cancelAnimationFrame(statementTypeRaf);
    statementTypeRaf = 0;
  }
  if (statementCaretTimer) {
    clearTimeout(statementCaretTimer);
    statementCaretTimer = 0;
  }
  statementTyped = true;
  statementObserver.disconnect();
  statementTextEl.textContent = fullStatement;
  statementCaretEl.classList.add('is-done');
};

statementObserver.observe(statementEl);

// 启动全局动效状态同步，挂载强引用媒体监听防动态仿真漏触发，并暴露只读诊断钩子便于验收 5 路 rAF 真休眠
syncMotionLoop();

// 首帧稳定后再额外挂载挂在 window 上的强引用 MediaQueryList，兼容 Chromium/CDP 动态媒体仿真
const bindLiveMediaWatchers = () => {
  const liveReducedMql = window.matchMedia('(prefers-reduced-motion: reduce)');
  const liveSchemeMql = window.matchMedia('(prefers-color-scheme: dark)');
  liveReducedMql.onchange = () => ensureMotionStateSynced();
  liveSchemeMql.onchange = () => refreshAutoThemeIfNeeded();
  window.__classtrackMql = {
    reducedMotionQuery,
    colorSchemeQuery,
    liveReducedMql,
    liveSchemeMql
  };
  ensureMotionStateSynced();
};
if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', bindLiveMediaWatchers, { once: true });
} else {
  requestAnimationFrame(bindLiveMediaWatchers);
}

window.__classtrackMotion = {
  getState: () => {
    const paused = ensureMotionStateSynced();
    return {
      paused,
      heroRaf: heroField.rafId,
      morphLeftRaf: morphLeftField.rafId,
      morphRightRaf: morphRightField.rafId,
      darkRaf: darkField.rafId,
      bouncerRaf
    };
  }
};

// ============================================================
// 5. 预览台色点切换、周/日视图切换、材质切换、歌词切换与 28 点阵交互
// ============================================================
let currentTheme = ARTIST_THEMES[0];
let currentLyricIndex = 0;
let currentScheduleView = 'week';
let selectedDayOfWeek = 3; // 默认周三（今天）

const TODAY_DAY_OF_WEEK = 3;
const DAY_SCHEDULE_DATA = [
  {
    day: 1,
    shortLabel: '一',
    fullLabel: '周一',
    dateNum: '30',
    dateText: '11月30日',
    courses: [
      { name: '微积分 A', start: '08:00', end: '09:35', sections: '1-2节', room: '求是 204', teacher: '林教授', weekSpan: '1-16周', slot: 0, state: 'completed' },
      { name: '大学英语', start: '14:00', end: '15:35', sections: '5-6节', room: '科研 108', teacher: '陈老师', weekSpan: '1-16周', slot: 5, state: 'completed', gapBefore: '空闲 4 小时 25 分钟' }
    ]
  },
  {
    day: 2,
    shortLabel: '二',
    fullLabel: '周二',
    dateNum: '01',
    dateText: '12月1日',
    courses: [
      { name: '计量经济学', start: '09:50', end: '11:25', sections: '3-4节', room: '博学 B302', teacher: '周教授', weekSpan: '1-16周', slot: 3, state: 'completed' }
    ]
  },
  {
    day: 3,
    shortLabel: '三',
    fullLabel: '周三',
    dateNum: '02',
    dateText: '12月2日',
    focus: {
      statusLabel: '正在上课',
      remainText: '距下课 28 分钟',
      title: '物理实验长课',
      meta: '09:50–12:15 · 实验楼 401',
      progress: 80
    },
    courses: [
      { name: '线性代数', start: '08:00', end: '09:35', sections: '1-2节', room: '求是 204', teacher: '王教授', weekSpan: '1-16周', slot: 0, state: 'completed' },
      { name: '物理实验长课', start: '09:50', end: '12:15', sections: '3-5节', room: '实验楼 401', teacher: '3 节连堂', weekSpan: '2,6,8-18周', slot: 1, state: 'live' },
      { name: '算法设计', start: '14:00', end: '15:35', sections: '6-7节', room: '知行 205', teacher: '赵教授', weekSpan: '1-16周', slot: 2, state: 'upcoming', gapBefore: '空闲 1 小时 45 分钟' }
    ]
  },
  {
    day: 4,
    shortLabel: '四',
    fullLabel: '周四',
    dateNum: '03',
    dateText: '12月3日',
    courses: [
      { name: '数据结构', start: '08:00', end: '09:35', sections: '1-2节', room: '宁远 312', teacher: '刘教授', weekSpan: '1-16周·单周', slot: 2, state: 'upcoming' },
      { name: '人工智能导论', start: '14:00', end: '15:35', sections: '5-6节', room: '信息楼 A302', teacher: '孙教授', weekSpan: '1-16周', slot: 4, state: 'upcoming', gapBefore: '空闲 4 小时 25 分钟' }
    ]
  },
  {
    day: 5,
    shortLabel: '五',
    fullLabel: '周五',
    dateNum: '04',
    dateText: '12月4日',
    courses: [
      { name: '设计心理学', start: '09:50', end: '11:25', sections: '3-4节', room: '诚信 410', teacher: '吴老师', weekSpan: '1-16周', slot: 4, state: 'upcoming' }
    ]
  },
  {
    day: 6,
    shortLabel: '六',
    fullLabel: '周六',
    dateNum: '05',
    dateText: '12月5日',
    courses: []
  },
  {
    day: 7,
    shortLabel: '日',
    fullLabel: '周日',
    dateNum: '06',
    dateText: '12月6日',
    courses: []
  }
];

const theaterFrame = document.getElementById('theater-frame');
const phoneShell = document.getElementById('phone-shell');
const previewThemeBar = document.getElementById('preview-theme-bar');
const weekScheduleView = document.getElementById('week-schedule-view');
const dayScheduleView = document.getElementById('day-schedule-view');
const dayStripEl = document.getElementById('day-strip');
const dayStripSummaryEl = document.getElementById('day-strip-summary');
const dayTodayBtn = document.getElementById('day-today-btn');
const dayTimelineListEl = document.getElementById('day-timeline-list');
const heroVinylTurntableEl = document.getElementById('hero-vinyl-turntable');

// 预览台与小组件 5 处物理滑轨胶囊实例化（加上前面已创建的 drawerThemeThumb 共 6 个实例）
const toolbarSegControls = document.querySelectorAll('.theater-toolbar .segmented-control');
const scheduleSegThumb = createSegmentedThumb(toolbarSegControls[0], '.seg-btn.is-active');
const uiModeSegThumb = createSegmentedThumb(toolbarSegControls[1], '.seg-btn.is-active');
const phoneViewSegThumb = createSegmentedThumb(document.querySelector('.phone-view-switch'), '.phone-view-btn.is-active');
const widgetTabsThumb = createSegmentedThumb(document.querySelector('.widget-tabs'), '.widget-tab.is-active');
const widgetPhaseThumb = createSegmentedThumb(document.querySelector('.widget-phase-group'), '.widget-phase-btn.is-active');

function syncPreviewThumbs(immediate = false) {
  scheduleSegThumb?.update(immediate);
  uiModeSegThumb?.update(immediate);
  phoneViewSegThumb?.update(immediate);
}

function animatePanelSlide(el, direction = 1, distance = 12, duration = 220) {
  if (!el || isMotionPaused() || typeof el.animate !== 'function') return;
  el.animate(
    [
      { opacity: 0, transform: `translate3d(${direction * distance}px, 0, 0)` },
      { opacity: 1, transform: 'translate3d(0, 0, 0)' }
    ],
    {
      duration,
      easing: 'cubic-bezier(0.22, 1, 0.36, 1)'
    }
  );
}

function renderDayStrip() {
  if (!dayStripEl) return;
  dayStripEl.innerHTML = '';
  DAY_SCHEDULE_DATA.forEach((item) => {
    const isToday = item.day === TODAY_DAY_OF_WEEK;
    const isSelected = item.day === selectedDayOfWeek;
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = `day-chip${isToday ? ' is-today' : ''}${isSelected ? ' is-selected' : ''}`;
    btn.setAttribute('role', 'tab');
    btn.setAttribute('aria-selected', isSelected ? 'true' : 'false');
    btn.setAttribute('aria-label', `${item.dateText} ${item.fullLabel}，共 ${item.courses.length} 门课`);
    btn.innerHTML = `
      <span class="day-chip-wk">${item.shortLabel}</span>
      <span class="day-chip-date">${item.dateNum}</span>
      <span class="day-chip-dot${item.courses.length ? '' : ' is-empty'}" aria-hidden="true"></span>
    `;
    btn.addEventListener('click', () => {
      if (selectedDayOfWeek === item.day) return;
      const dir = item.day > selectedDayOfWeek ? 1 : -1;
      selectedDayOfWeek = item.day;
      renderDaySchedule(dir);
    });
    dayStripEl.appendChild(btn);
  });
}

function renderDayTimeline(animateDir = 0) {
  if (!dayTimelineListEl || !dayStripSummaryEl) return;
  const dayData = DAY_SCHEDULE_DATA.find((d) => d.day === selectedDayOfWeek) || DAY_SCHEDULE_DATA[2];
  const isToday = dayData.day === TODAY_DAY_OF_WEEK;

  dayStripSummaryEl.textContent = `${dayData.dateText} ${dayData.fullLabel} · 共 ${dayData.courses.length} 门课`;
  if (dayTodayBtn) {
    dayTodayBtn.hidden = isToday;
  }

  dayTimelineListEl.innerHTML = '';
  dayTimelineListEl.scrollTop = 0;

  if (!dayData.courses.length) {
    const empty = document.createElement('div');
    empty.className = 'day-empty-card';
    empty.innerHTML = `
      <strong>${dayData.dateText}无排课</strong>
      <p>第 14 周${dayData.fullLabel}为自由时间，适合自习或切换音乐人主题小憩。</p>
    `;
    dayTimelineListEl.appendChild(empty);
    if (animateDir !== 0) animatePanelSlide(dayTimelineListEl, animateDir, 12, 220);
    return;
  }

  let focusFillEl = null;
  let focusProgressRatio = 0.8;
  if (isToday && dayData.focus) {
    focusProgressRatio = Math.max(0, Math.min(1, dayData.focus.progress / 100));
    const focusCard = document.createElement('div');
    focusCard.className = 'day-focus-card';
    focusCard.innerHTML = `
      <div class="day-focus-top">
        <span class="day-focus-live"><span class="day-focus-dot" aria-hidden="true"></span>${dayData.focus.statusLabel}</span>
        <span class="day-focus-remain">${dayData.focus.remainText}</span>
      </div>
      <div class="day-focus-main">
        <span class="day-focus-title">${dayData.focus.title}</span>
        <span class="day-focus-meta">${dayData.focus.meta}</span>
      </div>
      <div class="day-focus-track" aria-hidden="true">
        <span class="day-focus-fill" style="--progress: ${focusProgressRatio};"></span>
      </div>
    `;
    dayTimelineListEl.appendChild(focusCard);
    focusFillEl = focusCard.querySelector('.day-focus-fill');
  }

  dayData.courses.forEach((course, idx) => {
    if (course.gapBefore) {
      const gap = document.createElement('div');
      gap.className = 'day-gap-row';
      gap.textContent = course.gapBefore;
      dayTimelineListEl.appendChild(gap);
    }

    const rowBg = currentTheme.tracks[course.slot % currentTheme.tracks.length];
    const rowAccent = currentTheme.accents[course.slot % currentTheme.accents.length];
    const isLive = isToday && course.state === 'live';
    const isDone = isToday && course.state === 'completed';

    let badgeHtml = '';
    if (isToday) {
      const badgeLabel = isLive ? '进行中' : isDone ? '已结束' : '待上';
      const badgeColor = isLive ? currentTheme.primary : isDone ? '#8b95ad' : rowAccent;
      badgeHtml = `<span class="day-course-badge" style="--badge-color: ${badgeColor};">${badgeLabel}</span>`;
    }

    const row = document.createElement('div');
    row.className = `day-timeline-row${isLive ? ' is-live' : ''}${isDone ? ' is-done' : ''}${idx === 0 ? ' is-first' : ''}${idx === dayData.courses.length - 1 ? ' is-last' : ''}`;
    row.style.setProperty('--row-bg', rowBg);
    row.style.setProperty('--row-accent', rowAccent);
    row.innerHTML = `
      <div class="day-time-col">
        <span class="day-time-start">${course.start}</span>
        <span class="day-time-end">${course.end}</span>
        <span class="day-time-sec">${course.sections}</span>
      </div>
      <div class="day-track-axis" aria-hidden="true">
        <span class="day-track-node"></span>
      </div>
      <div class="day-course-card">
        <span class="day-course-bar" aria-hidden="true"></span>
        <div class="day-course-body">
          <div class="day-course-head">
            <span class="day-course-name">${course.name}</span>
            ${badgeHtml}
          </div>
          <div class="day-course-meta">${course.room} · ${course.teacher} · ${course.weekSpan}</div>
        </div>
      </div>
    `;
    dayTimelineListEl.appendChild(row);
  });

  if (animateDir !== 0) {
    animatePanelSlide(dayTimelineListEl, animateDir, 12, 220);
  }
  if (focusFillEl && !isMotionPaused() && typeof focusFillEl.animate === 'function') {
    focusFillEl.animate(
      [
        { transform: 'scaleX(0.18)' },
        { transform: `scaleX(${focusProgressRatio})` }
      ],
      {
        duration: 420,
        easing: 'cubic-bezier(0.22, 1, 0.36, 1)'
      }
    );
  }
}

function renderDaySchedule(animateDir = 0) {
  renderDayStrip();
  renderDayTimeline(animateDir);
}

function setScheduleView(viewMode) {
  const next = viewMode === 'day' ? 'day' : 'week';
  const changed = next !== currentScheduleView;
  const dir = next === 'day' ? 1 : -1;
  currentScheduleView = next;
  phoneShell.setAttribute('data-schedule-view', next);
  if (weekScheduleView) weekScheduleView.hidden = next !== 'week';
  if (dayScheduleView) dayScheduleView.hidden = next !== 'day';

  document.querySelectorAll('[data-schedule-view]').forEach((btn) => {
    const active = btn.getAttribute('data-schedule-view') === next;
    btn.classList.toggle('is-active', active);
    if (btn.getAttribute('role') === 'tab') {
      btn.setAttribute('aria-selected', active ? 'true' : 'false');
    } else {
      btn.setAttribute('aria-pressed', active ? 'true' : 'false');
    }
  });

  scheduleSegThumb?.update();
  phoneViewSegThumb?.update();

  if (next === 'day') {
    renderDaySchedule(0);
    if (changed) animatePanelSlide(dayScheduleView, dir, 12, 220);
  } else if (changed) {
    animatePanelSlide(weekScheduleView, dir, 12, 220);
  }
}

document.querySelectorAll('[data-schedule-view]').forEach((btn) => {
  btn.addEventListener('click', () => {
    setScheduleView(btn.getAttribute('data-schedule-view'));
  });
});

dayTodayBtn?.addEventListener('click', () => {
  if (selectedDayOfWeek === TODAY_DAY_OF_WEEK) return;
  const dir = TODAY_DAY_OF_WEEK > selectedDayOfWeek ? 1 : -1;
  selectedDayOfWeek = TODAY_DAY_OF_WEEK;
  renderDaySchedule(dir);
});

let currentCardStyle = 'left_rail';
let currentFontPreset = 'grotesk';

function syncCardStyleUi() {
  phoneShell?.setAttribute('data-card-style', currentCardStyle);
  phoneShell?.setAttribute('data-font-preset', currentFontPreset);
  document.querySelectorAll('.style-chip-btn').forEach((btn) => {
    const active = btn.getAttribute('data-card-style') === currentCardStyle;
    btn.classList.toggle('is-active', active);
    btn.setAttribute('aria-pressed', active ? 'true' : 'false');
  });
  const chip = document.getElementById('preview-theme-chip');
  if (chip) {
    chip.textContent = `${currentTheme.displayName} · ${currentTheme.genreLabel} · ${FONT_PRESET_LABELS[currentFontPreset] || '无衬线'}`;
  }
}

document.querySelectorAll('.style-chip-btn').forEach((btn) => {
  btn.addEventListener('click', () => {
    const style = btn.getAttribute('data-card-style');
    if (!style) return;
    currentCardStyle = style;
    syncCardStyleUi();
  });
});

let previewThemeDotsBuilt = false;
function syncPreviewThemeDots() {
  if (!previewThemeBar) return;
  if (!previewThemeDotsBuilt) {
    previewThemeBar.innerHTML = '';
    ARTIST_THEMES.forEach((theme) => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'theme-dot-btn';
      btn.setAttribute('data-theme-id', theme.id);
      btn.setAttribute('title', `${theme.displayName}（${theme.genreLabel}）`);
      btn.setAttribute('aria-label', `切换到 ${theme.displayName}`);
      btn.innerHTML = `
        <span class="theme-dot-swatch" style="background: ${theme.primary};"></span>
        <span class="theme-dot-name">${theme.displayName}</span>
      `;
      btn.addEventListener('click', () => applyTheme(theme.id, true));
      previewThemeBar.appendChild(btn);
    });
    previewThemeDotsBuilt = true;
  }
  previewThemeBar.querySelectorAll('.theme-dot-btn').forEach((btn) => {
    const active = btn.getAttribute('data-theme-id') === currentTheme.id;
    btn.classList.toggle('is-active', active);
    btn.setAttribute('aria-pressed', active ? 'true' : 'false');
  });
}

// 28 点阵 DOM 一次性构建与原地复用（配合 CSS --i 实现 10ms 级联点亮波浪）
let dotMatrixCells = [];
function renderDotMatrix(litCount = 18) {
  const matrix = document.getElementById('dot-matrix');
  if (!matrix) return;
  if (dotMatrixCells.length !== 28) {
    matrix.innerHTML = '';
    dotMatrixCells = [];
    for (let i = 0; i < 28; i++) {
      const dot = document.createElement('span');
      dot.className = 'dot-cell';
      dot.style.setProperty('--i', String(i));
      matrix.appendChild(dot);
      dotMatrixCells.push(dot);
    }
  }
  for (let i = 0; i < dotMatrixCells.length; i++) {
    const dot = dotMatrixCells[i];
    dot.classList.toggle('is-lit', i < litCount);
    dot.classList.toggle('is-head', i === litCount - 1);
  }
}

let hasInitialThemeApplied = false;
function applyTheme(themeId, syncParticles = false) {
  const found = ARTIST_THEMES.find((t) => t.id === themeId);
  if (!found) return;
  const themeChanged = hasInitialThemeApplied && currentTheme.id !== found.id;
  hasInitialThemeApplied = true;
  currentTheme = found;
  currentCardStyle = found.cardStyle || 'left_rail';
  currentFontPreset = found.fontPreset || 'sans';
  currentLyricIndex = 0;
  widgetLyricIndex = 0;
  syncCardStyleUi();

  theaterFrame.setAttribute('data-preview-tone', found.isDark ? 'dark' : 'light');
  theaterFrame.style.setProperty('--preview-primary', found.primary);
  theaterFrame.style.setProperty('--preview-secondary', found.secondary);
  theaterFrame.style.setProperty('--preview-tertiary', found.tertiary);

  phoneShell.setAttribute('data-tone', found.isDark ? 'dark' : 'light');
  phoneShell.style.setProperty('--phone-bg', found.bg);
  phoneShell.style.setProperty('--phone-surface', found.surface);
  phoneShell.style.setProperty('--phone-text', found.text);
  phoneShell.style.setProperty('--phone-border', found.border);
  phoneShell.style.setProperty('--phone-glass-bg', found.glassBg);
  phoneShell.style.setProperty('--phone-glass-border', found.glassBorder);

  document.querySelectorAll('.course-block').forEach((block) => {
    const slot = Number(block.getAttribute('data-slot')) || 0;
    block.style.setProperty('--course-bg', found.tracks[slot % found.tracks.length]);
    block.style.setProperty('--course-accent', found.accents[slot % found.accents.length]);
  });

  // 黑胶换碟微弹（仅作用静止外壳，绝不打断内盘 18s 连续旋转）
  if (themeChanged && heroVinylTurntableEl && !isMotionPaused() && typeof heroVinylTurntableEl.animate === 'function') {
    heroVinylTurntableEl.animate(
      [
        { transform: 'scale(1)' },
        { transform: 'scale(0.94)', offset: 0.42 },
        { transform: 'scale(1)' }
      ],
      {
        duration: 260,
        easing: 'cubic-bezier(0.22, 1, 0.36, 1)'
      }
    );
  }

  updateLyricBar(themeChanged);
  renderDaySchedule(0);
  if (typeof updateWidgetThemeInPlace === 'function') {
    updateWidgetThemeInPlace(themeChanged);
  }
  syncPreviewThemeDots();
  if (typeof syncActiveAlbumCard === 'function') {
    syncActiveAlbumCard(found.id);
  }

  if (syncParticles) {
    hasCustomThemeSynced = true;
    lightFields.forEach((f) => f.setColors(found.spectrum));
  }
}

function updateLyricBar(animate = false) {
  const lyric = currentTheme.lyrics[currentLyricIndex % currentTheme.lyrics.length];
  const songEl = document.getElementById('lyric-song');
  const lineEl = document.getElementById('lyric-line');
  const lyricBarEl = document.getElementById('lyric-bar');
  if (songEl) songEl.textContent = `♪ ${lyric.song}`;
  if (lineEl) lineEl.textContent = lyric.line;

  if (animate && !isMotionPaused() && lyricBarEl) {
    const textWrap = lyricBarEl.firstElementChild;
    const hintEl = lyricBarEl.querySelector('.lyric-hint');
    if (textWrap && typeof textWrap.animate === 'function') {
      textWrap.animate(
        [
          { opacity: 0, transform: 'translate3d(0, 8px, 0)' },
          { opacity: 1, transform: 'translate3d(0, 0, 0)' }
        ],
        {
          duration: 180,
          easing: 'cubic-bezier(0.22, 1, 0.36, 1)'
        }
      );
    }
    if (hintEl && typeof hintEl.animate === 'function') {
      hintEl.animate(
        [
          { transform: 'rotate(0deg)' },
          { transform: 'rotate(360deg)' }
        ],
        {
          duration: 380,
          easing: 'cubic-bezier(0.22, 1, 0.36, 1)'
        }
      );
    }
  }
}

document.getElementById('lyric-bar').addEventListener('click', () => {
  currentLyricIndex = (currentLyricIndex + 1) % currentTheme.lyrics.length;
  updateLyricBar(true);
});

document.querySelectorAll('[data-ui-mode]').forEach((btn) => {
  btn.addEventListener('click', () => {
    const mode = btn.getAttribute('data-ui-mode');
    phoneShell.setAttribute('data-ui-style', mode);
    theaterFrame.setAttribute('data-ui-style', mode);
    document.querySelectorAll('[data-ui-mode]').forEach((b) => {
      const active = b === btn;
      b.classList.toggle('is-active', active);
      b.setAttribute('aria-pressed', active ? 'true' : 'false');
    });
    uiModeSegThumb?.update();
  });
});

let notifDismissed = false;
const arrivedBtn = document.getElementById('arrived-btn');
const dotNotifCard = document.getElementById('dot-notif-card');
arrivedBtn.addEventListener('click', () => {
  notifDismissed = !notifDismissed;
  if (notifDismissed) {
    dotNotifCard.classList.add('is-dismissed');
    document.getElementById('notif-title').textContent = '已收起提醒';
    document.getElementById('notif-sub').textContent = '下节课前 15 分钟自动唤醒';
    arrivedBtn.textContent = '恢复';
    renderDotMatrix(28);
  } else {
    dotNotifCard.classList.remove('is-dismissed');
    document.getElementById('notif-title').textContent = '物理实验长课';
    document.getElementById('notif-sub').textContent = '09:50–12:15 · 实验楼 401';
    arrivedBtn.textContent = '已到教室';
    renderDotMatrix(18);
  }
});

// 光标跟随胶囊：惯性平滑 + 语境文案切换 + 静置停 rAF + 暂停总控联动
const cursorPill = document.getElementById('cursor-pill');
let cursorCurX = -120;
let cursorCurY = -120;
let cursorTargetX = -120;
let cursorTargetY = -120;
let cursorActive = false;
let cursorRaf = 0;
let cursorLastLabel = cursorPill?.textContent || '';

const resolveCursorPillLabel = (target) => {
  if (!(target instanceof Element)) return '♪ 点击歌词或色点互动';
  if (target.closest('.theme-dot-btn, .theme-dots-bar')) return '◉ 切换音乐人专辑色板';
  if (target.closest('.lyric-bar')) return '♪ 点击切换下一句歌词';
  if (target.closest('.arrived-btn, .dot-notif-card')) return '● 点击体验实况点阵进度';
  if (target.closest('.hero-vinyl-turntable')) return '◎ 正在旋转当前专辑黑胶';
  if (target.closest('.segmented-control, .phone-view-switch')) return '⇄ 切换周/日视图与双材质';
  if (target.closest('.course-block, .day-course-card, .day-chip')) return '◷ 120Hz 课表实时预览';
  return '♪ 点击歌词或色点互动';
};

stopCursorPill = () => {
  cursorActive = false;
  if (cursorRaf) {
    cancelAnimationFrame(cursorRaf);
    cursorRaf = 0;
  }
  if (cursorPill) {
    cursorPill.style.opacity = '0';
  }
};

const stepCursorPill = () => {
  if (!cursorActive || isMotionPaused() || !cursorPill) {
    cursorRaf = 0;
    return;
  }
  cursorCurX += (cursorTargetX - cursorCurX) * 0.2;
  cursorCurY += (cursorTargetY - cursorCurY) * 0.2;
  cursorPill.style.transform = `translate3d(${cursorCurX.toFixed(1)}px, ${cursorCurY.toFixed(1)}px, 0)`;

  if (Math.hypot(cursorTargetX - cursorCurX, cursorTargetY - cursorCurY) < 0.35) {
    cursorCurX = cursorTargetX;
    cursorCurY = cursorTargetY;
    cursorPill.style.transform = `translate3d(${cursorCurX.toFixed(1)}px, ${cursorCurY.toFixed(1)}px, 0)`;
    cursorRaf = 0;
    return;
  }
  cursorRaf = requestAnimationFrame(stepCursorPill);
};

theaterFrame.addEventListener('pointermove', (e) => {
  if (e.pointerType === 'touch' || isMotionPaused() || !cursorPill) return;
  const rect = theaterFrame.getBoundingClientRect();
  cursorTargetX = e.clientX - rect.left + 16;
  cursorTargetY = e.clientY - rect.top + 16;

  const nextLabel = resolveCursorPillLabel(e.target);
  if (nextLabel !== cursorLastLabel) {
    cursorLastLabel = nextLabel;
    cursorPill.textContent = nextLabel;
  }

  if (!cursorActive) {
    cursorActive = true;
    cursorCurX = cursorTargetX;
    cursorCurY = cursorTargetY;
    cursorPill.style.transform = `translate3d(${cursorCurX.toFixed(1)}px, ${cursorCurY.toFixed(1)}px, 0)`;
  }
  cursorPill.style.opacity = '1';
  if (!cursorRaf) {
    cursorRaf = requestAnimationFrame(stepCursorPill);
  }
}, { passive: true });

theaterFrame.addEventListener('pointerleave', () => {
  stopCursorPill();
});

// ============================================================
// 5B. 4 款桌面小组件实时展示（1:1 复刻 WidgetThemePalette & 4 套 XML）
// ============================================================
const WIDGET_PALETTES = {
  ZTMY: {
    surface: '#111521', elevated: '#1A2031', border: '#283149', divider: '#232A3E',
    primary: '#10E898', secondary: '#FF477E', onSurface: '#F3F5FA', muted: '#94A0BA',
    completed: '#646F87', activeRowBg: '#15292A', pillBg: '#16352E', pillText: '#34F5AC'
  },
  JAY_CHOU: {
    surface: '#FEFBF4', elevated: '#F4EDE0', border: '#E6DCC5', divider: '#ECE3CF',
    primary: '#B45309', secondary: '#235347', onSurface: '#211A14', muted: '#786B5E',
    completed: '#A6998C', activeRowBg: '#FCF1DF', pillBg: '#FBE9CE', pillText: '#9A4407'
  },
  DAVID_TAO: {
    surface: '#12141D', elevated: '#1C1F2D', border: '#2B3146', divider: '#24293B',
    primary: '#FF6B1A', secondary: '#F59E0B', onSurface: '#F6F7FB', muted: '#989EB4',
    completed: '#666D84', activeRowBg: '#2B1D16', pillBg: '#362115', pillText: '#FF8847'
  },
  FAYE_WONG: {
    surface: '#10191C', elevated: '#19272B', border: '#22363B', divider: '#1E2F34',
    primary: '#2DD4BF', secondary: '#FB7185', onSurface: '#ECF4F4', muted: '#9EB4B8',
    completed: '#667C80', activeRowBg: '#11292A', pillBg: '#143536', pillText: '#5EEAD4'
  },
  EASON_CHAN: {
    surface: '#FFFFFF', elevated: '#EFEAE4', border: '#E5DDD6', divider: '#ECE5DE',
    primary: '#9F1239', secondary: '#1E4E68', onSurface: '#241C1F', muted: '#6A5E62',
    completed: '#A1969A', activeRowBg: '#FCECEF', pillBg: '#F9DDE4', pillText: '#881337'
  },
  TAYLOR_SWIFT: {
    surface: '#131933', elevated: '#1D264A', border: '#2D396B', divider: '#26315C',
    primary: '#F472B6', secondary: '#A78BFA', onSurface: '#F5F3FF', muted: '#A2AAD0',
    completed: '#6E769E', activeRowBg: '#2B1C3D', pillBg: '#381E46', pillText: '#F9A8D4'
  },
  THE_WEEKND: {
    surface: '#150F14', elevated: '#231820', border: '#35232E', divider: '#2C1D26',
    primary: '#F43F5E', secondary: '#FB923C', onSurface: '#F4ECEF', muted: '#B29CA6',
    completed: '#78626C', activeRowBg: '#331420', pillBg: '#401626', pillText: '#FB7185'
  },
  FRANK_OCEAN: {
    surface: '#FFFFFF', elevated: '#ECEBE4', border: '#DFDDD4', divider: '#E8E6DF',
    primary: '#15803D', secondary: '#D9480F', onSurface: '#1D221E', muted: '#5D675F',
    completed: '#97A199', activeRowBg: '#E7F4EC', pillBg: '#D8EEDF', pillText: '#166534'
  },
  LANA_DEL_REY: {
    surface: '#FFFFFF', elevated: '#EAEFF5', border: '#DCE4EC', divider: '#E5ECF3',
    primary: '#0E7490', secondary: '#BE123C', onSurface: '#19242E', muted: '#586776',
    completed: '#93A1AF', activeRowBg: '#E6F4F7', pillBg: '#D7ECF1', pillText: '#155E75'
  },
  AESPA: {
    surface: '#10131F', elevated: '#191E30', border: '#2A324D', divider: '#22283F',
    primary: '#C084FC', secondary: '#22D3EE', onSurface: '#F2F5FA', muted: '#939DB8',
    completed: '#616B86', activeRowBg: '#241A3B', pillBg: '#2B1D46', pillText: '#D8B4FE'
  },
  NEWJEANS: {
    surface: '#FFFFFF', elevated: '#E8F0FC', border: '#D9E4F5', divider: '#E3ECFA',
    primary: '#2563EB', secondary: '#DB2777', onSurface: '#172136', muted: '#5A6883',
    completed: '#94A1BA', activeRowBg: '#EAF1FE', pillBg: '#DBE7FD', pillText: '#1D4ED8'
  },
  IU: {
    surface: '#FFFFFF', elevated: '#F1EBF7', border: '#E5DCF0', divider: '#EDE6F5',
    primary: '#7E22CE', secondary: '#BE185D', onSurface: '#231A2D', muted: '#675A75',
    completed: '#9D91AA', activeRowBg: '#F3ECFC', pillBg: '#E9DDF9', pillText: '#6B21A8'
  },
  BLACKPINK: {
    surface: '#141018', elevated: '#211A27', border: '#33273A', divider: '#2A2031',
    primary: '#FF4794', secondary: '#F9A8D4', onSurface: '#F3ECF1', muted: '#AE9CA9',
    completed: '#766471', activeRowBg: '#301525', pillBg: '#3D182F', pillText: '#FF80B5'
  },
  YORUSHIKA: {
    surface: '#FCFDFF', elevated: '#F1F5FB', border: '#DCE5F1', divider: '#E6ECF5',
    primary: '#2563EB', secondary: '#0D9488', onSurface: '#0F172A', muted: '#64748B',
    completed: '#94A3B8', activeRowBg: '#EAF1FE', pillBg: '#E1ECFE', pillText: '#1D4ED8'
  },
  FUJII_KAZE: {
    surface: '#FDFBF7', elevated: '#F4EFE5', border: '#E6DEC8', divider: '#ECE5D8',
    primary: '#D95338', secondary: '#2B6E4E', onSurface: '#1F1A16', muted: '#786E65',
    completed: '#A3988D', activeRowBg: '#FBECE6', pillBg: '#F9E5DD', pillText: '#C24127'
  },
  YOASOBI: {
    surface: '#111930', elevated: '#1B2648', border: '#283763', divider: '#222F56',
    primary: '#38BDF8', secondary: '#F43F5E', onSurface: '#ECF2FB', muted: '#9BAAC6',
    completed: '#637390', activeRowBg: '#142748', pillBg: '#163259', pillText: '#7DD3FC'
  }
};

const WIDGET_BILINGUAL_LYRICS = {
  ZTMY: [
    { orig: '「このまま奪って隠して忘れたい」— 秒針を噛む', cn: '真想就这样夺走、藏起然后忘却。' },
    { orig: '「理性的な感情論が綺麗で」— お勉強しといてよ', cn: '理性的感性论那么美，却又让人犹豫不决。' }
  ],
  JAY_CHOU: [
    { orig: '「故事的小黄花，从出生那年就飘着」— 晴天', cn: '童年的荡秋千，随记忆一直晃到现在。' },
    { orig: '「窗外的麻雀在电线杆上多嘴」— 七里香', cn: '你说这一句，很有夏天的感觉。' }
  ],
  DAVID_TAO: [
    { orig: '「今天我心情有一点怪怪的」— 黑色柳丁', cn: '在暗夜与鼓点里，保持清醒与锋芒。' },
    { orig: '「等待，我随时随地在等待」— 普通朋友', cn: '做你节奏里的陪伴，每节课都准时赴约。' }
  ],
  FAYE_WONG: [
    { orig: '「有时候有时候，我会相信一切有尽头」— 红豆', cn: '相聚离开，都有时候。' },
    { orig: '「九月天高人浮躁」— 浮躁', cn: '一切都还好，只是心情有一点浮躁。' }
  ],
  EASON_CHAN: [
    { orig: '「你当我是浮夸吧，夸张只因我很怕」— 浮夸', cn: '收录于专辑《U87》· 2005。' },
    { orig: '「你会不会忽然的出现」— 好久不见', cn: '在街角的咖啡店，挥手寒暄。' }
  ],
  TAYLOR_SWIFT: [
    { orig: '“Meet me at midnight, staring at the ceiling.” — Midnights', cn: '午夜相见，在薰衣草薄雾里数着星光。' },
    { orig: '“Can I go where you go?” — Lover', cn: '能否与你同行，把这一季时光永远珍藏。' }
  ],
  THE_WEEKND: [
    { orig: '“I\'m blinded by the lights.” — Blinding Lights', cn: '穿过夜色霓虹的合成波节拍。' },
    { orig: '“Save your tears for another day.” — After Hours', cn: '在余晖幻夜里保持前行。' }
  ],
  FRANK_OCEAN: [
    { orig: '“That\'s the way everyday goes.” — Pink + White', cn: '夏日午后的粉白天空与松林斜阳。' },
    { orig: '“I thought that I was dreaming.” — Ivy', cn: '收录于专辑《Blonde》· 2016。' }
  ],
  LANA_DEL_REY: [
    { orig: '“Will you still love me?” — Young and Beautiful', cn: '复古胶片弦乐与加州金色晚风。' },
    { orig: '“If you dance, I\'ll dance.” — Say Yes to Heaven', cn: '温柔松弛的海湾暮色民谣。' }
  ],
  AESPA: [
    { orig: '“Event horizon, 사건의 지평선 너머로.” — Supernova', cn: '跨越事件视界，像超新星一样点亮节奏。' },
    { orig: '“Beat drop with a big flash, 집중해.” — Whiplash', cn: '鼓点落下瞬间，保持专注全力加速。' }
  ],
  NEWJEANS: [
    { orig: '“Stay in the middle, like you a little.” — Ditto', cn: '像冬日清晨便携摄像机拍下的校园回忆。' },
    { orig: '“You\'re my chemical hype boy.” — Hype Boy', cn: 'Y2K 晴蓝牛仔与轻快 Synth 贝斯律动。' }
  ],
  IU: [
    { orig: '「오 라일락 꽃이 지는 날 goodbye」— LILAC', cn: '在丁香花飘落的春日轻柔启程。' },
    { orig: '「이 밤 그날의 반딧불을 보낼게요」— 밤편지', cn: '今夜会把那一天的萤火虫送到窗边。' }
  ],
  BLACKPINK: [
    { orig: '“Kick in the door, waving the coco.” — Pink Venom', cn: '黑胶底色上锋利绽放的玫粉电光。' },
    { orig: '“Keep watching me shut it down.” — Shut Down', cn: '小提琴与硬核重低音的丝绒碰撞。' }
  ],
  YORUSHIKA: [
    { orig: '「晴れに晴れ、花よ咲け」— 晴る', cn: '放晴吧放晴吧，花朵绽放皆因春风。' },
    { orig: '「散る花びらを拾うように時間を数えよう」— 春泥棒', cn: '像拾起飘落的花瓣一样，细数每一刻时光。' }
  ],
  FUJII_KAZE: [
    { orig: '「手を放す、軽くなる、満ちてゆく」— 満ちてゆく', cn: '松开双手、变得轻盈、内心渐渐丰盈。' },
    { orig: '「新しい日々も拙い過去も、全部がきらり」— きらり', cn: '全新的每一天与笨拙的过去，全都闪闪发光。' }
  ],
  YOASOBI: [
    { orig: '「本当の声を響かせてよ、ほら」— 群青', cn: '深夜群青星海里的真挚回响。' },
    { orig: '「思いつく限り眩しい明日を」— 夜に駆ける', cn: '致在喧嚣日常里启程的你。' }
  ]
};

const WIDGET_PHASE_SNAPSHOTS = {
  in_progress: {
    capsuleText: '物理实验 · 距下课 28 分钟',
    summaryPill: '共3节 · 剩2节',
    compactBadge: '剩2节',
    focusTitle: '物理实验长课',
    focusTimeRoom: '09:50-12:15 · 实验楼 401',
    focusVinylMeta: '09:50-12:15 · 03-05 节 · 实验楼 401',
    focusStatus: '上课中 · 剩28m',
    compactNext: '随后 14:00 算法设计 · 知行 205',
    footerText: '明日周四共 2 节 · 首节 08:00 数据结构 · 宁远 312',
    rows: [
      { start: '08:00', end: '09:35', name: '线性代数', room: '求是 204', meta: '求是 204 · 01-02 节', status: '已下课', state: 'done', slot: 0 },
      { start: '09:50', end: '12:15', name: '物理实验长课', room: '实验401', meta: '实验楼 401 · 03-05 节', status: '上课中 · 28m', state: 'active', slot: 1 },
      { start: '14:00', end: '15:35', name: '算法设计', room: '知行205', meta: '知行 205 · 06-07 节', status: '待上课', state: 'upcoming', slot: 2 }
    ]
  },
  upcoming: {
    capsuleText: '12 分钟后 · 实验楼 401',
    summaryPill: '共3节 · 剩2节',
    compactBadge: '剩2节',
    focusTitle: '物理实验长课',
    focusTimeRoom: '09:50-12:15 · 实验楼 401',
    focusVinylMeta: '09:50-12:15 · 03-05 节 · 实验楼 401',
    focusStatus: '12m 后上课',
    compactNext: '随后 14:00 算法设计 · 知行 205',
    footerText: '明日周四共 2 节 · 首节 08:00 数据结构 · 宁远 312',
    rows: [
      { start: '08:00', end: '09:35', name: '线性代数', room: '求是 204', meta: '求是 204 · 01-02 节', status: '已下课', state: 'done', slot: 0 },
      { start: '09:50', end: '12:15', name: '物理实验长课', room: '实验401', meta: '实验楼 401 · 03-05 节', status: '12m后', state: 'active', slot: 1 },
      { start: '14:00', end: '15:35', name: '算法设计', room: '知行205', meta: '知行 205 · 06-07 节', status: '待上课', state: 'upcoming', slot: 2 }
    ]
  },
  completed: {
    capsuleText: '今日已结课 · 明日首节 08:00',
    summaryPill: '共3节 · 已结课',
    compactBadge: '已结课',
    focusTitle: '今日课程已结束',
    focusTimeRoom: '共 3 节课程已全部完成',
    focusVinylMeta: '今日 3 节音轨已全部播放完毕',
    focusStatus: '今日已结课',
    compactNext: '明日周四 08:00 数据结构 · 宁远 312',
    footerText: '明日周四共 2 节 · 首节 08:00 数据结构 · 宁远 312',
    emptyTitle: '今日课程已全部结束',
    emptySub: '明日周四共 2 节 · 首节 08:00 数据结构 · 宁远 312',
    rows: []
  }
};

const REFRESH_ICON_SVG = '<svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M21 12a9 9 0 1 1-2.64-6.36"/><polyline points="21 3 21 9 15 9"/></svg>';

let activeWidgetType = 'list';
let activeWidgetPhase = 'in_progress';
let widgetLyricIndex = 0;

const widgetShowcaseEl = document.getElementById('widget-showcase');
const widgetStageEl = document.getElementById('widget-stage-panel');
const widgetThemeCycleBtn = document.getElementById('widget-theme-cycle');
const widgetThemeNameEl = document.getElementById('widget-theme-name');
const widgetLiveCapsuleTextEl = document.getElementById('widget-live-capsule-text');

function syncWidgetPaletteVars(palette) {
  if (!widgetShowcaseEl) return;
  widgetShowcaseEl.style.setProperty('--w-surface', palette.surface);
  widgetShowcaseEl.style.setProperty('--w-elevated', palette.elevated);
  widgetShowcaseEl.style.setProperty('--w-border', palette.border);
  widgetShowcaseEl.style.setProperty('--w-divider', palette.divider);
  widgetShowcaseEl.style.setProperty('--w-primary', palette.primary);
  widgetShowcaseEl.style.setProperty('--w-secondary', palette.secondary);
  widgetShowcaseEl.style.setProperty('--w-on-surface', palette.onSurface);
  widgetShowcaseEl.style.setProperty('--w-muted', palette.muted);
  widgetShowcaseEl.style.setProperty('--w-completed', palette.completed);
  widgetShowcaseEl.style.setProperty('--w-active-bg', palette.activeRowBg);
  widgetShowcaseEl.style.setProperty('--w-pill-bg', palette.pillBg);
  widgetShowcaseEl.style.setProperty('--w-pill-text', palette.pillText);
}

function mountWidgetCard() {
  if (!widgetStageEl) return;
  const palette = WIDGET_PALETTES[currentTheme.id] || WIDGET_PALETTES.ZTMY;
  const snap = WIDGET_PHASE_SNAPSHOTS[activeWidgetPhase] || WIDGET_PHASE_SNAPSHOTS.in_progress;
  const accents = currentTheme.accents;

  syncWidgetPaletteVars(palette);
  if (widgetThemeNameEl) widgetThemeNameEl.textContent = currentTheme.displayName;
  if (widgetLiveCapsuleTextEl) widgetLiveCapsuleTextEl.textContent = snap.capsuleText;

  widgetStageEl.setAttribute('aria-labelledby', `wtab-${activeWidgetType}`);

  if (activeWidgetType === 'list') {
    const bodyHtml = snap.rows.length
      ? `<div class="ct-widget-rows">${snap.rows.map((r) => `
          <div class="ct-widget-row${r.state === 'active' ? ' is-active' : ''}${r.state === 'done' ? ' is-done' : ''}">
            <span class="ct-widget-bar" data-slot="${r.slot}" style="--item-accent: ${accents[r.slot % accents.length]};" aria-hidden="true"></span>
            <div class="ct-widget-time">
              <strong>${r.start}</strong>
              <span>${r.end}</span>
            </div>
            <div class="ct-widget-info">
              <strong>${r.name}</strong>
              <span>${r.meta}</span>
            </div>
            <span class="ct-widget-row-status">${r.status}</span>
          </div>`).join('')}</div>`
      : `<div class="ct-widget-empty-box">
          <strong>${snap.emptyTitle}</strong>
          <span>${snap.emptySub}</span>
        </div>`;

    widgetStageEl.innerHTML = `
      <div class="ct-widget ct-widget--list" aria-label="4乘3 今日课表清单桌面小组件预览">
        <div class="ct-widget-surface">
          <div class="ct-widget-head">
            <span class="ct-widget-date">周三 · 12/02</span>
            <span class="ct-widget-week">第14周</span>
            <span class="ct-widget-pill">${snap.summaryPill}</span>
            <button type="button" class="ct-widget-refresh" data-widget-refresh aria-label="刷新今日课表小组件">${REFRESH_ICON_SVG}</button>
          </div>
          <div class="ct-widget-divider" aria-hidden="true"></div>
          ${bodyHtml}
          <div class="ct-widget-footer">${snap.footerText}</div>
        </div>
      </div>`;
  } else if (activeWidgetType === 'dual') {
    const rightRowsHtml = snap.rows.length
      ? `<div class="ct-dual-mini-rows">${snap.rows.map((r) => `
          <div class="ct-dual-mini-row${r.state === 'active' ? ' is-active' : ''}${r.state === 'done' ? ' is-done' : ''}">
            <span class="ct-dual-mini-bar" data-slot="${r.slot}" style="--item-accent: ${accents[r.slot % accents.length]};" aria-hidden="true"></span>
            <span class="ct-dual-mini-time">${r.start}</span>
            <span class="ct-dual-mini-name">${r.name}</span>
            <span class="ct-dual-mini-room">${r.room}</span>
          </div>`).join('')}</div>`
      : `<div class="ct-widget-empty-box" style="margin: auto 0; padding: 10px;">
          <strong style="font-size: 11.5px;">今日已结课</strong>
          <span style="font-size: 10px;">明日周四共 2 节<br>首节 08:00 数据结构</span>
        </div>`;

    widgetStageEl.innerHTML = `
      <div class="ct-widget ct-widget--dual" aria-label="4乘2 今日双栏课表桌面小组件预览">
        <div class="ct-widget-surface">
          <div class="ct-dual-left">
            <div class="ct-dual-left-head">
              <span class="ct-widget-week">周三 · 第14周</span>
              <button type="button" class="ct-widget-refresh" data-widget-refresh aria-label="刷新双栏小组件">${REFRESH_ICON_SVG}</button>
            </div>
            <div class="ct-dual-left-title">${snap.focusTitle}</div>
            <div>
              <div class="ct-dual-left-meta">${snap.focusTimeRoom}</div>
              <span class="ct-widget-pill" style="display: inline-block; margin-top: 5px;">${snap.focusStatus}</span>
            </div>
          </div>
          <div class="ct-dual-right">
            <div class="ct-dual-right-head">
              <strong>今日日程</strong>
              <span>${snap.summaryPill}</span>
            </div>
            ${rightRowsHtml}
          </div>
        </div>
      </div>`;
  } else if (activeWidgetType === 'compact') {
    widgetStageEl.innerHTML = `
      <div class="ct-widget ct-widget--compact" aria-label="2乘2 今日速览方卡桌面小组件预览">
        <div class="ct-widget-surface">
          <div class="ct-widget-head">
            <span class="ct-widget-week">周三 · 第14周</span>
            <span class="ct-widget-pill">${snap.compactBadge}</span>
          </div>
          <div class="ct-compact-body">
            <div class="ct-compact-title-row">
              <span class="ct-compact-bar" aria-hidden="true"></span>
              <span class="ct-compact-title">${snap.focusTitle}</span>
            </div>
            <div class="ct-compact-meta">${snap.focusTimeRoom}</div>
            <div class="ct-compact-status">${snap.focusStatus}</div>
          </div>
          <div>
            <div class="ct-widget-divider" style="margin: 4px 0 5px;" aria-hidden="true"></div>
            <div class="ct-widget-footer" style="margin-top: 0;">${snap.compactNext}</div>
          </div>
        </div>
      </div>`;
  } else {
    const lyricList = WIDGET_BILINGUAL_LYRICS[currentTheme.id] || WIDGET_BILINGUAL_LYRICS.ZTMY;
    const lyricPair = lyricList[widgetLyricIndex % lyricList.length];
    widgetStageEl.innerHTML = `
      <div class="ct-widget ct-widget--vinyl" aria-label="4乘2 焦点音轨与歌词桌面小组件预览">
        <div class="ct-widget-surface">
          <div class="ct-widget-head">
            <span class="ct-widget-week" data-widget-vinyl-title>${currentTheme.displayName} · 周三 · 第14周</span>
            <span class="ct-widget-pill">${snap.summaryPill}</span>
            <button type="button" class="ct-vinyl-lyric-btn" id="widget-next-lyric-btn" aria-label="切换下一句双语歌词">换词</button>
          </div>
          <div class="ct-vinyl-focus">
            <span class="ct-vinyl-focus-bar" aria-hidden="true"></span>
            <div class="ct-vinyl-focus-body">
              <strong>${snap.focusTitle}</strong>
              <span>${snap.focusVinylMeta}</span>
            </div>
          </div>
          <div class="ct-vinyl-lyrics">
            <div class="ct-vinyl-lyric-orig">${lyricPair.orig}</div>
            <div class="ct-vinyl-lyric-cn">${lyricPair.cn}</div>
          </div>
        </div>
      </div>`;
  }
}

// 切主题原地更新小组件变量与行色条（绝不销毁重建 .ct-widget DOM，完整保留 0.25s 色彩过渡）
function updateWidgetThemeInPlace(animateLyric = false) {
  if (!widgetStageEl) return;
  const existingCard = widgetStageEl.querySelector('.ct-widget');
  if (!existingCard) {
    mountWidgetCard();
    return;
  }

  const palette = WIDGET_PALETTES[currentTheme.id] || WIDGET_PALETTES.ZTMY;
  const snap = WIDGET_PHASE_SNAPSHOTS[activeWidgetPhase] || WIDGET_PHASE_SNAPSHOTS.in_progress;
  const accents = currentTheme.accents;

  syncWidgetPaletteVars(palette);
  if (widgetThemeNameEl) widgetThemeNameEl.textContent = currentTheme.displayName;
  if (widgetLiveCapsuleTextEl) widgetLiveCapsuleTextEl.textContent = snap.capsuleText;

  existingCard.querySelectorAll('[data-slot]').forEach((bar) => {
    const slot = Number(bar.getAttribute('data-slot')) || 0;
    bar.style.setProperty('--item-accent', accents[slot % accents.length]);
  });

  if (activeWidgetType === 'vinyl') {
    const titleEl = existingCard.querySelector('[data-widget-vinyl-title]');
    if (titleEl) titleEl.textContent = `${currentTheme.displayName} · 周三 · 第14周`;
    updateWidgetLyricInPlace(animateLyric);
  }
}

function updateWidgetLyricInPlace(animate = true) {
  if (!widgetStageEl) return;
  const lyricList = WIDGET_BILINGUAL_LYRICS[currentTheme.id] || WIDGET_BILINGUAL_LYRICS.ZTMY;
  const lyricPair = lyricList[widgetLyricIndex % lyricList.length];
  const origEl = widgetStageEl.querySelector('.ct-vinyl-lyric-orig');
  const cnEl = widgetStageEl.querySelector('.ct-vinyl-lyric-cn');
  const wrapEl = widgetStageEl.querySelector('.ct-vinyl-lyrics');
  if (origEl) origEl.textContent = lyricPair.orig;
  if (cnEl) cnEl.textContent = lyricPair.cn;

  if (animate && wrapEl && !isMotionPaused() && typeof wrapEl.animate === 'function') {
    wrapEl.animate(
      [
        { opacity: 0, transform: 'translate3d(0, 7px, 0)' },
        { opacity: 1, transform: 'translate3d(0, 0, 0)' }
      ],
      {
        duration: 180,
        easing: 'cubic-bezier(0.22, 1, 0.36, 1)'
      }
    );
  }
}

// 4 款小组件形态切换：启用局部隔离 View Transitions（关闭 :root 快照以彻底隔离 WebGL，防快点重入与竞态）
let activeWidgetTransition = null;
let widgetTransitionTimeout = 0;
let lastWidgetVtStartAt = 0;
let widgetSwitchVersion = 0;
function switchWidgetType(nextType) {
  if (nextType === activeWidgetType) return;
  const myWidgetVersion = ++widgetSwitchVersion;
  activeWidgetType = nextType;
  document.querySelectorAll('[data-widget-type]').forEach((t) => {
    const active = t.getAttribute('data-widget-type') === nextType;
    t.classList.toggle('is-active', active);
    t.setAttribute('aria-selected', active ? 'true' : 'false');
  });
  widgetTabsThumb?.update();

  const root = document.documentElement;
  const now = performance.now();
  if (activeWidgetTransition || (now - lastWidgetVtStartAt) < 340) {
    if (activeWidgetTransition) {
      const pending = activeWidgetTransition;
      activeWidgetTransition = null;
      clearTimeout(widgetTransitionTimeout);
      widgetTransitionTimeout = 0;
      root.classList.remove('vt-widget-morph');
      try {
        pending.skipTransition?.();
      } catch {}
    }
    mountWidgetCard();
    return;
  }

  const canWidgetVT = !isMotionPaused() && typeof document.startViewTransition === 'function';
  if (!canWidgetVT) {
    mountWidgetCard();
    const card = widgetStageEl?.querySelector('.ct-widget');
    if (card && !isMotionPaused() && typeof card.animate === 'function') {
      card.animate(
        [
          { opacity: 0, transform: 'scale(0.96)' },
          { opacity: 1, transform: 'scale(1)' }
        ],
        { duration: 200, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' }
      );
    }
    return;
  }

  lastWidgetVtStartAt = now;
  root.classList.add('vt-widget-morph');
  let vt = null;
  try {
    vt = document.startViewTransition(() => {
      if (myWidgetVersion !== widgetSwitchVersion) return;
      mountWidgetCard();
    });
  } catch {
    root.classList.remove('vt-widget-morph');
    mountWidgetCard();
    return;
  }

  activeWidgetTransition = vt;
  const cleanupWidgetVT = () => {
    if (activeWidgetTransition === vt) {
      activeWidgetTransition = null;
      clearTimeout(widgetTransitionTimeout);
      widgetTransitionTimeout = 0;
      root.classList.remove('vt-widget-morph');
    }
  };
  widgetTransitionTimeout = setTimeout(cleanupWidgetVT, 600);

  vt.ready.catch(() => {});
  vt.finished
    .catch(() => {})
    .finally(cleanupWidgetVT);
}

function switchWidgetPhase(nextPhase) {
  if (nextPhase === activeWidgetPhase) return;
  activeWidgetPhase = nextPhase;
  document.querySelectorAll('[data-widget-phase]').forEach((b) => {
    const active = b.getAttribute('data-widget-phase') === nextPhase;
    b.classList.toggle('is-active', active);
    b.setAttribute('aria-pressed', active ? 'true' : 'false');
  });
  widgetPhaseThumb?.update();
  mountWidgetCard();
  const surface = widgetStageEl?.querySelector('.ct-widget-surface');
  if (surface && !isMotionPaused() && typeof surface.animate === 'function') {
    surface.animate(
      [
        { opacity: 0.4, transform: 'translate3d(0, 4px, 0)' },
        { opacity: 1, transform: 'translate3d(0, 0, 0)' }
      ],
      { duration: 180, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' }
    );
  }
}

document.querySelectorAll('[data-widget-type]').forEach((tab) => {
  tab.addEventListener('click', () => {
    switchWidgetType(tab.getAttribute('data-widget-type') || 'list');
  });
});

document.querySelectorAll('[data-widget-phase]').forEach((btn) => {
  btn.addEventListener('click', () => {
    switchWidgetPhase(btn.getAttribute('data-widget-phase') || 'in_progress');
  });
});

widgetThemeCycleBtn?.addEventListener('click', () => {
  const idx = ARTIST_THEMES.findIndex((t) => t.id === currentTheme.id);
  const next = ARTIST_THEMES[(idx + 1) % ARTIST_THEMES.length];
  widgetLyricIndex = 0;
  applyTheme(next.id, false);
});

widgetStageEl?.addEventListener('click', (e) => {
  const target = e.target instanceof Element ? e.target : null;
  if (!target) return;
  const lyricBtn = target.closest('#widget-next-lyric-btn');
  if (lyricBtn) {
    widgetLyricIndex += 1;
    updateWidgetLyricInPlace(true);
    return;
  }
  const refreshBtn = target.closest('[data-widget-refresh]');
  if (refreshBtn && !isMotionPaused()) {
    refreshBtn.classList.remove('is-spinning');
    void refreshBtn.offsetWidth;
    refreshBtn.classList.add('is-spinning');
  }
});

document.querySelectorAll('[role="tablist"]').forEach((tablist) => {
  tablist.addEventListener('keydown', (e) => {
    if (e.key !== 'ArrowLeft' && e.key !== 'ArrowRight' && e.key !== 'Home' && e.key !== 'End') return;
    const tabs = Array.from(tablist.querySelectorAll('[role="tab"]'));
    const cur = tabs.indexOf(document.activeElement);
    if (cur < 0 || !tabs.length) return;
    e.preventDefault();
    const nextIdx = e.key === 'Home' ? 0
      : e.key === 'End' ? tabs.length - 1
      : (cur + (e.key === 'ArrowRight' ? 1 : -1) + tabs.length) % tabs.length;
    tabs[nextIdx].focus();
    tabs[nextIdx].click();
  });
});

renderDotMatrix(18);
applyTheme('ZTMY', false);
requestAnimationFrame(() => {
  syncPreviewThumbs(true);
  widgetTabsThumb?.update(true);
  widgetPhaseThumb?.update(true);
});

// ============================================================
// 6. 极简黑胶画廊 Carousel（遵循 modern-web-guidance）
// ============================================================
const track = document.getElementById('vinyl-track');
const markersNav = document.getElementById('carousel-markers');
const statusRegion = document.getElementById('carousel-status');
const prevBtn = document.getElementById('carousel-prev');
const nextBtn = document.getElementById('carousel-next');

const carouselMobileQuery = window.matchMedia('(max-width: 640px)');
let carouselStops = [];
let settledIndex = 0;
let pendingIndex = null;
let settleFallbackTimer = 0;

function computeCarouselStops() {
  const slides = Array.from(track.children);
  if (!slides.length) return [];
  const maxScroll = Math.max(0, track.scrollWidth - track.clientWidth);
  const padLeft = parseFloat(getComputedStyle(track).paddingLeft) || 0;
  const isSingleCard = carouselMobileQuery.matches;

  const stops = [];
  slides.forEach((s, i) => {
    const rawLeft = isSingleCard
      ? s.offsetLeft - (track.clientWidth - s.offsetWidth) / 2
      : s.offsetLeft - padLeft;
    const clampedLeft = Math.round(Math.max(0, Math.min(maxScroll, rawLeft)));
    const title = s.querySelector('.vinyl-title')?.textContent || '';
    if (!stops.length || Math.abs(clampedLeft - stops[stops.length - 1].left) > 4) {
      stops.push({ left: clampedLeft, slideIndex: i, title });
    }
  });
  return stops;
}

function updateMarkers(activeIdx) {
  markersNav.querySelectorAll('.carousel-marker-btn').forEach((b, i) => {
    if (i === activeIdx) b.setAttribute('aria-current', 'true');
    else b.removeAttribute('aria-current');
  });
}

function renderCarouselMarkers() {
  carouselStops = computeCarouselStops();
  markersNav.innerHTML = '';
  const activeIdx = Math.min(nearestStopIndex(), Math.max(0, carouselStops.length - 1));
  carouselStops.forEach((_, i) => {
    const markerBtn = document.createElement('button');
    markerBtn.type = 'button';
    markerBtn.className = 'carousel-marker-btn';
    markerBtn.setAttribute('aria-label', `跳转到第 ${i + 1} 组专辑`);
    if (i === activeIdx) markerBtn.setAttribute('aria-current', 'true');
    markerBtn.innerHTML = '<span class="marker-pill"></span>';
    markerBtn.addEventListener('click', () => scrollToStop(i));
    markersNav.appendChild(markerBtn);
  });
  settledIndex = activeIdx;
}

function syncActiveAlbumCard(themeId) {
  const vinylTrackEl = document.getElementById('vinyl-track');
  if (!vinylTrackEl) return;
  vinylTrackEl.querySelectorAll('.vinyl-slide').forEach((slide) => {
    const isCurrent = slide.getAttribute('data-theme-id') === themeId;
    slide.classList.toggle('is-current-album', isCurrent);
    const btn = slide.querySelector('.vinyl-cover-btn');
    if (btn) btn.setAttribute('aria-pressed', isCurrent ? 'true' : 'false');
  });
}

let activeAlbumGenre = 'ALL';

function buildVinylGallery(genreFilter = activeAlbumGenre) {
  activeAlbumGenre = genreFilter;
  const visibleThemes = genreFilter === 'ALL'
    ? ARTIST_THEMES
    : ARTIST_THEMES.filter((t) => t.genre === genreFilter);
  track.innerHTML = '';
  visibleThemes.forEach((theme, i) => {
    const slide = document.createElement('article');
    slide.className = 'vinyl-slide';
    slide.setAttribute('data-theme-id', theme.id);
    slide.setAttribute('role', 'group');
    slide.setAttribute('aria-roledescription', 'slide');
    slide.setAttribute('aria-label', `第 ${i + 1} 张，共 ${visibleThemes.length} 张`);

    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'vinyl-cover-btn';
    btn.innerHTML = `
      <div class="vinyl-cover-box" style="background: linear-gradient(145deg, ${theme.surface}, ${theme.surfaceVariant}); color: ${theme.text};">
        <div class="vinyl-cover-top">
          <span class="vinyl-cover-badge" style="color: ${theme.primary};">${theme.badgeText}</span>
          <span class="vinyl-playing-badge" style="--badge-accent: ${theme.primary};">正在预览</span>
        </div>
        <div class="vinyl-spectrum-bar" aria-hidden="true">
          <span style="background: ${theme.spectrum[0]};"></span>
          <span style="background: ${theme.spectrum[1]};"></span>
          <span style="background: ${theme.spectrum[2]};"></span>
        </div>
        <div class="vinyl-cover-disc" style="--disc-accent: ${theme.primary};" aria-hidden="true"></div>
      </div>
      <div>
        <div class="vinyl-title">${theme.displayName}</div>
        <div class="vinyl-sub">${theme.artistName} · ${theme.genreLabel}</div>
        <div class="vinyl-meta-chips">
          <span class="vinyl-meta-chip">${theme.isDark ? '深色' : '浅色'}</span>
          <span class="vinyl-meta-chip">${FONT_PRESET_LABELS[theme.fontPreset] || '无衬线'}</span>
          <span class="vinyl-meta-chip">${CARD_STYLE_LABELS[theme.cardStyle] || '彩条'}</span>
        </div>
      </div>
    `;
    btn.addEventListener('click', () => {
      applyTheme(theme.id, true);
      document.getElementById('preview').scrollIntoView({
        behavior: isMotionPaused() ? 'auto' : 'smooth',
        block: 'start'
      });
    });
    slide.appendChild(btn);
    track.appendChild(slide);
  });

  track.scrollLeft = 0;
  pendingIndex = null;
  syncActiveAlbumCard(currentTheme.id);
  renderCarouselMarkers();
}

document.querySelectorAll('#album-genre-filter .genre-filter-btn').forEach((btn) => {
  btn.addEventListener('click', () => {
    const genre = btn.getAttribute('data-genre') || 'ALL';
    document.querySelectorAll('#album-genre-filter .genre-filter-btn').forEach((b) => {
      const active = b === btn;
      b.classList.toggle('is-active', active);
      b.setAttribute('aria-selected', active ? 'true' : 'false');
    });
    buildVinylGallery(genre);
  });
});

function nearestStopIndex() {
  if (!carouselStops.length) return 0;
  const sl = track.scrollLeft;
  const maxScroll = Math.max(0, track.scrollWidth - track.clientWidth);
  if (sl <= 2) return 0;
  if (maxScroll > 2 && sl >= maxScroll - 2) return carouselStops.length - 1;
  let best = 0;
  let minD = Infinity;
  carouselStops.forEach((stop, i) => {
    const d = Math.abs(stop.left - sl);
    if (d < minD) {
      minD = d;
      best = i;
    }
  });
  return best;
}

function handleScrollSettled(forcedIdx = null) {
  clearTimeout(settleFallbackTimer);
  const idx = typeof forcedIdx === 'number' ? forcedIdx : nearestStopIndex();
  pendingIndex = null;
  updateMarkers(idx);
  if (idx !== settledIndex) {
    settledIndex = idx;
    const stop = carouselStops[idx];
    if (stop) {
      statusRegion.textContent = `当前第 ${idx + 1} / ${carouselStops.length} 组：${stop.title}`;
    }
  }
}

function scrollToStop(targetIdx) {
  if (!carouselStops.length) return;
  const wrapped = ((targetIdx % carouselStops.length) + carouselStops.length) % carouselStops.length;
  const targetLeft = carouselStops[wrapped].left;
  pendingIndex = wrapped;
  updateMarkers(wrapped);

  if (Math.abs(targetLeft - track.scrollLeft) < 2) {
    handleScrollSettled(wrapped);
    return;
  }

  clearTimeout(settleFallbackTimer);
  settleFallbackTimer = setTimeout(() => handleScrollSettled(), 650);
  track.scrollTo({
    left: targetLeft,
    behavior: isMotionPaused() ? 'auto' : 'smooth'
  });
}

prevBtn.addEventListener('click', () => scrollToStop((pendingIndex ?? nearestStopIndex()) - 1));
nextBtn.addEventListener('click', () => scrollToStop((pendingIndex ?? nearestStopIndex()) + 1));

let rAFScheduled = false;
track.addEventListener('scroll', () => {
  if (pendingIndex !== null || rAFScheduled) return;
  rAFScheduled = true;
  requestAnimationFrame(() => {
    rAFScheduled = false;
    updateMarkers(nearestStopIndex());
  });
}, { passive: true });

if ('onscrollend' in window) {
  track.addEventListener('scrollend', () => handleScrollSettled());
} else {
  let tId = 0;
  track.addEventListener('scroll', () => {
    clearTimeout(tId);
    tId = setTimeout(() => handleScrollSettled(), 140);
  }, { passive: true });
}

let carouselResizeTimer = 0;
window.addEventListener('resize', () => {
  clearTimeout(carouselResizeTimer);
  carouselResizeTimer = setTimeout(() => {
    pendingIndex = null;
    renderCarouselMarkers();
  }, 120);
}, { passive: true });

buildVinylGallery();

// ============================================================
// 7. 弹窗控制（公告条、移动抽屉、17 所高校清单、常见问题 FAQ）
// ============================================================
const ANNOUNCEMENT_STORAGE_KEY = 'classtrack-dismissed-announcement';
const announcementBar = document.getElementById('announcement-bar');
const announcementCloseBtn = document.getElementById('announcement-close');
const announcementId = announcementBar?.getAttribute('data-announcement-id') || 'v2.0.0';

try {
  if (localStorage.getItem(ANNOUNCEMENT_STORAGE_KEY) === announcementId && announcementBar) {
    announcementBar.hidden = true;
    document.documentElement.setAttribute('data-announcement-dismissed', 'true');
  }
} catch {}

announcementCloseBtn?.addEventListener('click', () => {
  try {
    localStorage.setItem(ANNOUNCEMENT_STORAGE_KEY, announcementId);
  } catch {}
  if (!announcementBar) return;
  const finishDismiss = () => {
    announcementBar.hidden = true;
    announcementBar.classList.remove('is-closing');
    document.documentElement.setAttribute('data-announcement-dismissed', 'true');
  };
  if (isMotionPaused()) {
    finishDismiss();
    return;
  }
  announcementBar.classList.add('is-closing');
  setTimeout(finishDismiss, 200);
});

const mobileDrawer = document.getElementById('mobile-drawer');
const mobileMenuBtn = document.getElementById('mobile-menu-btn');
mobileMenuBtn.addEventListener('click', () => {
  mobileDrawer.showModal();
  mobileMenuBtn.setAttribute('aria-expanded', 'true');
  requestAnimationFrame(() => drawerThemeThumb?.update(true));
});
document.getElementById('mobile-drawer-close').addEventListener('click', () => mobileDrawer.close());
mobileDrawer.addEventListener('close', () => mobileMenuBtn.setAttribute('aria-expanded', 'false'));
mobileDrawer.addEventListener('click', (e) => {
  if (e.target === mobileDrawer || e.target.tagName === 'A') mobileDrawer.close();
});

const portalsDialog = document.getElementById('portals-dialog');
const portalsList = document.getElementById('portals-list');
UNIVERSITY_PORTALS.forEach(([school, sys]) => {
  const row = document.createElement('div');
  row.className = 'portal-item';
  row.innerHTML = `<span>${school}</span><em>${sys}</em>`;
  portalsList.appendChild(row);
});
document.getElementById('open-portals-btn').addEventListener('click', () => portalsDialog.showModal());
document.getElementById('portals-dialog-close').addEventListener('click', () => portalsDialog.close());
portalsDialog.addEventListener('click', (e) => { if (e.target === portalsDialog) portalsDialog.close(); });

const faqDialog = document.getElementById('faq-dialog');
const openFaqModal = () => faqDialog?.showModal();
document.getElementById('open-faq-btn')?.addEventListener('click', openFaqModal);
document.getElementById('dark-open-faq')?.addEventListener('click', openFaqModal);
document.getElementById('mobile-open-faq')?.addEventListener('click', () => {
  mobileDrawer.close();
  openFaqModal();
});
document.getElementById('faq-dialog-close')?.addEventListener('click', () => faqDialog?.close());
faqDialog?.addEventListener('click', (e) => { if (e.target === faqDialog) faqDialog.close(); });

// ============================================================
// 8. 禁止宣传页文本选中、长按菜单与粘贴高亮
// ============================================================
const isEditableTarget = (target) =>
  target instanceof HTMLElement &&
  (target.isContentEditable || target.tagName === 'INPUT' || target.tagName === 'TEXTAREA');

document.addEventListener('selectstart', (e) => {
  if (!isEditableTarget(e.target)) {
    e.preventDefault();
  }
});

document.addEventListener('paste', (e) => {
  if (!isEditableTarget(e.target)) {
    e.preventDefault();
  }
});

const coarsePointerQuery = window.matchMedia('(pointer: coarse)');
document.addEventListener('contextmenu', (e) => {
  if (isEditableTarget(e.target)) return;
  if (coarsePointerQuery.matches) {
    e.preventDefault();
    return;
  }
  if (e.target instanceof Element && e.target.closest('a, button, img, svg, canvas')) {
    e.preventDefault();
  }
});

// ============================================================
// 9. 课轨 v2.0.0 45 秒宣传片剧场交互（不自动外放，响应全局动效开关）
// ============================================================
const filmSection = document.getElementById('film');
const filmStage = document.getElementById('film-stage');
const promoVideo = document.getElementById('promo-video');
const filmPlayOverlay = document.getElementById('film-play-overlay');
const filmMuteBtn = document.getElementById('film-mute-btn');
const filmMuteLabel = document.getElementById('film-mute-label');
const filmFullscreenBtn = document.getElementById('film-fullscreen-btn');
const heroWatchFilmBtn = document.getElementById('hero-watch-film');

if (promoVideo && filmPlayOverlay) {
  let filmHasStarted = false;

  const syncFilmOverlay = () => {
    const shouldHide = filmHasStarted || !promoVideo.paused;
    filmPlayOverlay.classList.toggle('is-hidden', shouldHide);
  };

  const syncFilmMuteBtn = () => {
    if (!filmMuteBtn) return;
    const isMuted = Boolean(promoVideo.muted || promoVideo.volume === 0);
    filmMuteBtn.setAttribute('aria-pressed', isMuted ? 'true' : 'false');
    filmMuteBtn.setAttribute('aria-label', isMuted ? '取消静音' : '静音');
    if (filmMuteLabel) {
      filmMuteLabel.textContent = isMuted ? '开声' : '静音';
    }
  };

  const playPromoVideo = ({ withSound = true } = {}) => {
    if (withSound) {
      promoVideo.muted = false;
      if (promoVideo.volume === 0) promoVideo.volume = 1;
      syncFilmMuteBtn();
    }
    const playPromise = promoVideo.play();
    if (playPromise && typeof playPromise.then === 'function') {
      playPromise.catch(() => {
        syncFilmOverlay();
      });
    }
  };

  filmPlayOverlay.addEventListener('click', () => {
    playPromoVideo({ withSound: true });
  });

  promoVideo.addEventListener('play', () => {
    filmHasStarted = true;
    syncFilmOverlay();
  });

  promoVideo.addEventListener('playing', () => {
    filmHasStarted = true;
    syncFilmOverlay();
  });

  promoVideo.addEventListener('pause', () => {
    syncFilmOverlay();
  });

  promoVideo.addEventListener('ended', () => {
    filmHasStarted = false;
    syncFilmOverlay();
  });

  promoVideo.addEventListener('volumechange', syncFilmMuteBtn);

  filmMuteBtn?.addEventListener('click', () => {
    const nextMuted = !(promoVideo.muted || promoVideo.volume === 0);
    promoVideo.muted = nextMuted;
    if (!nextMuted && promoVideo.volume === 0) {
      promoVideo.volume = 1;
    }
    syncFilmMuteBtn();
  });

  filmFullscreenBtn?.addEventListener('click', () => {
    const target = filmStage || promoVideo;
    if (document.fullscreenElement) {
      document.exitFullscreen?.().catch(() => {});
      return;
    }
    if (typeof target.requestFullscreen === 'function') {
      target.requestFullscreen().catch(() => {});
    } else if (typeof promoVideo.webkitEnterFullscreen === 'function') {
      promoVideo.webkitEnterFullscreen();
    }
  });

  heroWatchFilmBtn?.addEventListener('click', (e) => {
    e.preventDefault();
    const scrollTarget = filmStage || filmSection;
    scrollTarget?.scrollIntoView({
      behavior: isMotionPaused() ? 'auto' : 'smooth',
      block: 'center'
    });
    playPromoVideo({ withSound: true });
  });

  syncFilmOverlay();
  syncFilmMuteBtn();
}
