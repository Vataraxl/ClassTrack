# 课轨 (ClassTrack)

🌐 **在线介绍页**：[https://vataraxl.github.io/ClassTrack/](https://vataraxl.github.io/ClassTrack/) · 📦 **安装包下载**：[GitHub Releases](https://github.com/Vataraxl/ClassTrack/releases)

一个纯本地运行、无广告的 Android 大学课表应用（支持 Android 8.0 及以上）。界面采用音乐专辑与黑胶唱片的配色思路，重点做了高校教务系统导课兼容、跨节长课排版、今日课表桌面小组件，以及状态栏/通知栏的上课实时提醒。

所有课表和设置都保存在设备本地（SQLite 与 SharedPreferences），不需要注册账号，也不会上传课表数据。

## 下载与安装

前往 [GitHub Releases](https://github.com/Vataraxl/ClassTrack/releases) 下载最新 `v2.0.0` 签名安装包（`ClassTrack-v2.0.0-release.apk`），直接在手机上安装即可使用；已安装 `v1.2.0` 或更早版本的设备可直接覆盖升级，不会丢失本地课表与自定义主题。

## 功能概览

### 课表视图与作息管理
- **周/日双视图课表**：周视图支持左右滑动切换周次与一键回到本周，自动合并连堂课（包括 3 节及以上的实验课、专业长课）并处理单双周与离散周次；新增「日视图」今日时间轴模式，实时呈现当前课节状态、下课倒计时与下节预告。
- **自定义作息**：支持 6–16 节每日课表长度调整，可单独修改每节课上下课时刻，或按间隔顺延后续节次。
- **桌面小组件**：提供 4 款桌面 Widget（今日课表清单 4×3、今日双栏课表 4×2、今日速览方卡 2×2、焦点音轨与歌词 4×2），支持主题联动与自动状态刷新。
- **应用内更新与 3D 光学「关于课轨」**：设置页支持直接检测 GitHub Releases 新版并在应用内下载直装；全新重构的「关于课轨」独立于应用音乐主题与字体，采用 API 33+ AGSL 单 Pass 闭式解析 3D 光学玻璃轨道雕塑（零第三方 3D 引擎膨胀，兼容陀螺仪视差、水平拖拽阻尼回弹与点击光波，API 26–32 自动切换多层光学 Canvas 回退），并内置周一至周日 7 色真实排课分布条与精准 ROM 识别。

### 教务导课与数据备份
- **内置教务网页抓取**：通过应用内 WebView 登录学校教务系统后直接提取课表，针对二维表格跨行合并、同格多门课、非补零节次等常见教务页面格式做了兼容。目前已预置北京林业大学、对外经济贸易大学（综合教务与 `bkjw` 新端）、中国农业大学、北邮、北航、北理工、人大、北师大、浙大、武大、复旦、上交、南大等高校入口，支持强智、正方/新正方、青果、树维/URP、金智等常见教务系统，也可手动输入任意教务网址。
- **多格式导入导出**：支持导出完整 JSON 备份、生成分享口令，也支持粘贴 CSV 文本导入，或借助提示词让大模型将课表截图/文本整理为标准 JSON 后导入。

### 主题与界面风格
所有视觉样式统一收拢在底部「主题」页管理：
- **两种界面风格**：可在「主题」页切换「经典纯净」（实色卡片与细边框）与「液态玻璃」（半透磨砂背景与漫射色块）。
- **内置字体与课卡样式库**：内置 4 套排版字体（无衬线 / 几何黑体 / 杂志衬线 / 科技等宽）、4 种课程卡样式（柔色极简 / 左侧彩条 / 柔光实底 / 细描线框）、网格与圆角风格预设，切主题时自动联动匹配，也支持手动自由混搭。
- **16 套内置音乐人主题（四大流派 × 各 4 套，每流派 2 浅 2 深）**：
  - 华语：周杰伦（叶惠美·范特西）、陶喆（黑色柳丁）、王菲（菲林夜色）、陈奕迅（唱片留声）
  - 欧美：Taylor Swift（午夜星辰）、The Weeknd（余晖幻夜）、Frank Ocean（白昼画册）、Lana Del Rey（海滨胶片）
  - K-Pop：aespa（超新星金属）、NewJeans（夏日牛仔）、IU（丁香花语）、BLACKPINK（粉墨黑胶）
  - 日音：ずっと真夜中でいいのに。（真夜霓虹）、ヨルシカ（盗作之夏）、藤井 風（落日微风）、YOASOBI（群青夜游）
- **AI 定制与分享**：提供两步式引导，填写灵感描述即可生成提示词并交给 DeepSeek、豆包等大模型定制配色与歌词；导入后支持在应用内微调名称、主色、圆角与展示短句，并一键生成主题口令分享给好友。

### 上课提醒与状态栏实况通知
- **定时调度**：基于 `AlarmManager` 未来 14 天排程叠加后台巡检，在课前提醒、上课切换与下课节点准时触发，支持提前 10 / 15 / 20 / 30 分钟提醒。
- **两种通知形态**：
  - **点阵进度卡**：首行展示时间与教室，配合 28 点横向进度条显示当前课程进度，支持在通知上点击「已到教室」直接收起。
  - **状态栏实况胶囊**：适配 Android 16 实况通知及部分国产系统顶栏胶囊协议（ColorOS 流体云、OriginOS 原子岛、HyperOS 焦点通知、MagicOS 实况窗）。
- **后台自检**：设置页内置通知权限、精确闹钟、电池优化白名单与自启动引导检查。

## 开发环境与构建

### 环境要求
- JDK 21
- Android SDK（`compileSdk 36`，`minSdk 26`）
- Gradle 9.1（仓库自带 Wrapper）

### 常用命令

克隆仓库并构建 Debug 安装包：

```bash
git clone https://github.com/Vataraxl/ClassTrack.git
cd ClassTrack
./gradlew assembleDebug
```

生成的 Debug APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

运行本地单元测试：

```bash
./gradlew testDebugUnitTest
```

### 正式签名打包（可选）

如需构建带个人签名的 Release 包，可在项目根目录新建 `keystore.properties`（已被 `.gitignore` 忽略，不会提交到仓库）：

```properties
storeFile=keystore/classtrack-release.jks
storePassword=你的密钥库密码
keyAlias=你的密钥别名
keyPassword=你的密钥密码
```

然后执行：

```bash
./gradlew assembleRelease
```

产物位于 `app/build/outputs/apk/release/app-release.apk`。未配置 `keystore.properties` 时不影响常规克隆与调试编译。

## 目录结构

```text
app/src/main/kotlin/com/classtrack/app/
├── data/          # SQLite 数据库、课表解析导入器 (CourseImporter / TimetableCellParser)、Repository
├── system/        # 闹钟排程 (CourseAlarmScheduler)、实况通知与流体云适配、前台保活服务、应用内更新 (AppUpdateManager)
├── ui/
│   ├── main/      # 周/日双视图课表、导课与主题工作台、内置教务 WebView、设置页、「关于课轨」与 3D 光学玻璃 Hero (`AboutOrbit3DHero.kt`)
│   └── theme/     # 16 套预设色板、字体与课卡样式库、液态玻璃 AGSL 着色器与转场动效
├── widget/        # 桌面 AppWidget 小组件
└── res/font/      # 内置几何无衬线 / 衬线 / 等宽字体资源
```

## 许可协议

[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](LICENSE)

本项目采用 [MIT + NO CLAUDE License (MITNC-1.0)](LICENSE) 协议（`LicenseRef-MITNC-1.0`）。
