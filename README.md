# Librera Classic（PodClassic-XZs）

把一台 **Sony Xperia XZs（SO-03J，docomo 日版，Android 8.0）** 改成 iPod Classic 形态的单包设备：本地音乐 + 电子书阅读 + 日语背诵，一个包名、一个桌面、一次安装，转盘通吃三种事。

A single-APK retrofit that turns a **Sony Xperia XZs (SO-03J, docomo)** into an iPod Classic-shaped device: local music, an e-book reader and a Japanese flashcard trainer in one package, one home screen, one click wheel.

**对外发布版本 v2026.1216.05（原 1.45）/ versionCode 52 · 26.7 MiB** · 包名 `io.github.xejohv.libreraclassic`
安装包：[dist/PodClassic-XZs-1.45.apk](./dist/PodClassic-XZs-1.45.apk) ｜ 逐版本变化：[docs/CHANGELOG.md](./docs/CHANGELOG.md) ｜ 完整重建与排障：[docs/DEPLOY.md](./docs/DEPLOY.md)

> **版本编号规则（自 2026-12-16 起）**：`vYYYY.MMDD.NN` —— 构建日期 + 当天序号。按名称排序即为时间顺序，永不撞号。
> 旧的 `1.x` 编号只保留在标题里作对照（例如 `v2026.1216.05 — PodClassic XZs 1.45`）。
> 全部 174 个历史构建都已上传，见 [Releases](https://github.com/xejohv/LibreraClassic/releases) 里的 `archive` 归档页。

---

## 源流与版权 / Lineage & Copyright

**本项目是 fork 合并体，不是原创项目，三块代码都来自别人：**

| 组成 | 上游 | 作者 / 版权 | 许可 |
| --- | --- | --- | --- |
| 启动器、音乐、相册、视频、游戏、设置（`app/`） | PodClassic → PodClassicMod → PodClassic-XZs | Copyright (c) 2021 **0x1317bf7**（PodClassic）；**Dora-z**（PodClassicMod）；**xejohv**（本分支改动） | MIT |
| 阅读器（`reader/`，包名 `com.foobnix.*`） | **Librera Reader 10.1.14**（[foobnix/LibreraReader](https://github.com/foobnix/LibreraReader)） | Copyright (C) **Ivan Ivanenko**（GitHub @foobnix）及上游贡献者 | GPL-3.0-or-later |
| 背诵（`anki/` 等模块，包名 `com.ichi2.*`） | **AnkiDroid 2.25.3**（[ankidroid/Anki-Android](https://github.com/ankidroid/Anki-Android)） | Copyright (c) **AnkiDroid Open Source Team**、Ankitects Pty Ltd（Anki 内核）及上游贡献者 | GPL-3.0-or-later |
| 示例牌组（设备内预置，不入仓库） | **5mdld/anki-jlpt-decks** | 归该仓库作者与 NHK 等原始音频权利人 | 见该仓库声明 |

要点：

- **阅读器不是本项目写的**：`reader/` 整套来自 Librera Reader，本项目只在它上面做 iPod 化的界面、纸色、菜单与进程隔离，未删除、未修改任何上游版权与许可声明。
- **背诵不是本项目写的**：Anki 内核、调度算法、卡片模板系统、媒体与发音链路全部来自 AnkiDroid 2.25.3。本项目做的是**裁剪与合并**：删掉网络同步与在线服务，把它塞进这个单包，按 iPod 的观感重排了界面、设置和菜单。
- **合并后的 APK 整体按 GPL-3.0-or-later 分发**：`reader/` 与 `anki/` 都是 GPLv3 代码，合并产物属于 GPLv3 衍生作品，APK 与这两部分的源码必须同许可提供；`app/` 里 PodClassic 派生的代码保留 MIT。再分发 APK 或修改版时须保留全部版权声明、公开对应源码、衍生作品沿用 GPLv3。
- 全部源码在本仓库公开，即 GPLv3 要求的「对应源码」。仓库根 [LICENSE](./LICENSE) 为 GPLv3 全文（覆盖整体），PodClassic 派生的 MIT 条款单列在 [LICENSE-MIT.txt](./LICENSE-MIT.txt)，第三方组件归属见 [NOTICE.md](./NOTICE.md)。
- 第三方原生库与素材（PDFium、libarchive、libtiff、DjVuLibre、libmobi、LAME、字体等）各归其上游许可，随源码仓库一并提供。
- 「iPod」「iPod Classic」是 Apple Inc. 的商标，「Sony」「Xperia」是 Sony 的商标，「Anki」与 AnkiDroid 标志归其各自权利人。本项目与这些公司无任何关联，未获其授权或背书，仅为自己一台旧机器的界面致敬。
- 上游 PodClassic 的原始仓库与账号已下线（IzzyOnDroid 标记 `NoSourceSince`），本仓库是这条代码线的现存延续。

---

# 中文

## 外观与系统

- 金色机身配色 + 黑转盘 + 白色三角，满幅贴边；四套机身配色（暖银 / 暗黑 / 冰蓝 / 金桔）。
- 顶部单行标题栏：时间、播放状态、电量；无障碍服务掉线时在标题右侧画一枚红色「!」。
- 状态栏、导航栏在任何界面都不显示；下拉通知栏被顶部拦截条挡住。
- 本应用就是桌面（`CATEGORY_HOME`），冷启动只起主进程，约 1 秒；锁定竖屏。

## 音乐

- 转盘 = 上一曲 / 下一曲 / 快进快退，中央键 = 播放暂停，MENU = 菜单。
- **音量画在进度条本身**：转动盘或按机身音量键时，同一根条改画音量格数（两端时间位换成喇叭图标），条身位置不动；停手 2 秒自动回进度显示。
- 长按中央键 = 收藏 / 取消收藏（收藏项名前顶 ★）；随机 / 单曲 / 顺序 / 全部循环从右上角图标切换。
- 开关打开时按 LRC 显示歌词；睡眠定时、均衡器、AGC、胆机音效、DC 相位线性器都在设置里。
- CoverFlow 可左右转动浏览专辑；列表分歌曲 / 专辑 / 表演者 / 收藏 / 当前播放列表。
- **切歌震动**：手动切歌（转盘、机身键、耳机线控）轻震一下；自动播完续下一首完全不震。

## 阅读（内建 Librera Reader）

- 和音乐在同一个 APK 里：附加程序 → 阅读。有书页在后台时直接回到原书原页，没有才开书库。
- **阅读器跑在独立进程 `:reader`**，桌面与音乐进程里没有任何阅读器类。
- **书库是木纹书架**，打开即落在「最近」（按最后打开时间倒序，卡片带进度），另有「全部」与「回收站」。
- **导入**：电子书丢进内部存储的 `Download` 根目录，书库顶栏显示「导入 N」，确认后搬进 `Download/Books`。Android 8 的 MTP 只把系统目录下的二级目录画成文件夹，自建根目录会显示成一张空白文件。
- **五套纸色**：白纸、米黄、护眼绿、夜间、深灰；PDF / DjVu / 漫画按原色显示，只让页边跟着纸色走。
- **翻页与缩放**：单指只在左右两条窄边翻页，中间单指拖动不移动页面；双指缩放 + 平移，抬手自动吸附；亮度行右侧显示「缩放 128%」，点一下回 100%。
- 格式：PDF、EPUB、MOBI / AZW / AZW3 / PDB / PRC、TXT / LOG / INI、Markdown、HTML / XML、DOC / DOCX / RTF / ODT / CHM / LIT、CBZ / CBR / ZIP、DjVu、TIFF。
- 删除进回收站保留 7 天（`/sdcard/.PodClassicTrash/`），可恢复或彻底删除。

## 背诵（内建 AnkiDroid 2.25.3）

- 附加程序 → 背诵。**跑在独立进程 `:anki`**，题库再大也不会拖慢桌面和音乐。
- **纯单机，没有网络**：账户登录、AnkiWeb 同步、共享牌组下载、jsaddons 插件（AnkiWeb 版）、第三方应用读取卡片的 ContentProvider、桌面小组件、崩溃上报、检查更新——入口与代码一并移除，manifest 不再注册。牌组只能通过 `导出 / 导入 apkg` 或直接替换集合文件来搬。
- **预置「日语 JLPT 10k 词汇」**：按 N5→N1 分 20 个牌组，27,100 个媒体文件，每个词配 NHK 发音与例句，正反面各有一个发音键（点单词右侧的 ▶ 就念）。
- **背诵界面按 iPod 重排**：抽屉只留「牌组 / 统计 / 返回音乐 / 设置」；牌组页右上只有放大镜和一个「更多」，更多里是检查媒体 / 卡片浏览器 / 导入 / 导出；设置只剩两页——「外观与显示」（卡片缩放、两行大按钮、发音按钮、剩余数量）和「高级设置」（禁用卡片硬件渲染）。
- **设置页 5 秒自动退回**这类上游行为不影响使用：精简后一页最多四项，转盘一下就能翻完。
- **语言四种**：简体中文 / 繁體中文 / English / 日本語，切换后背诵界面与卡片菜单即时跟随（`:anki` 进程独立，通过宿主下发的语言标记同步）。
- **进背诵自动暂停音乐**：背单词要听发音，歌还在放根本听不清；暂停而非停止，回到音乐接着放。
- **输入法自动切换**：平时中文，一进背诵自动换成日语假名键盘（索尼 POBox），回到桌面自动换回中文。依赖 `WRITE_SECURE_SETTINGS`，一键部署脚本已经带上这一步。
- 卡片渲染默认关闭硬件层：这台机器的 WebView 硬件合成会让牌组页出现画面叠影，软件渲染后显示正常。

## 快门键

- **半按不承担任何功能**：Xperia 的半按行程极短，看书时手指一蹭就会触发，所以这个手势整体取消；`FOCUS` 事件仍被吞掉，避免系统把它当对焦拉起相机。
- **全按 = 界面切换**：音乐界面 → 回到上次的书页；书页 / 书库 → 回音乐，书页留在后台任务里不清空。
- **锁屏时不响应**：亮屏但未解锁时，半按与全按都被吞掉，不会越过解锁直接跳进阅读。

## 附加程序

- 侧栏一级菜单：音乐 / 照片 / 视频 / 文件 / 附加程序 / 设置。
- 附加程序里：游戏、录音、阅读、背诵、相机（快门键拍照）、蓝牙页、主题（机身配色）。
- 录音：开始 / 停止、实时走时、倒序列表、直接播放、长按二次确认删除；三档质量，文件存 `Recordings/`。
- 视频：进度条可拖动快进，半屏靠 MENU 退出，全屏靠右下角按钮收回。
- 6 个游戏：俄罗斯方块、贪吃蛇、飞机大战、打砖块、数独、扫雷。

## 设置

| 分组 | 内容 |
| --- | --- |
| 播放与显示 | 自动播放、播放顺序、随机、重复、睡眠定时、歌词、歌手与专辑、时间、CoverFlow |
| 音效 | 均衡器、系统 AGC、TomSteady、胆机音效、DC 相位线性器 |
| 录音 | 录音质量 |
| 外观与操作 | 夜间模式、机身配色、屏幕亮度、按键反馈 |
| 系统 | 关于本机、语言、辅助功能、资源监视器、结束阅读进程、锁屏自动熄屏、恢复所有设置 |

- **关于本机**只读：音乐 / 视频 / 照片 / 容量 / 版本 / S/N；版本行连点 6 次进系统设置。
- **资源监视器**固定八行（内存、CPU、进程、电池、温度），进页面读一次，按中心键重读。
- **结束阅读进程**：右侧实时显示 `:reader` 状态，点一下当场结束。
- **锁屏自动熄屏**：亮屏锁屏后 5 秒无人操作自动熄屏（只申请熄屏，不申请擦除数据、不设密码）。
- 语言：自动 / 简体中文 / 繁体中文 / English / 日本語。

## 无障碍增强（需开启本应用的无障碍服务）

- 底部上滑 = 回桌面，上滑长按 = 最近任务；左右侧滑 = 返回。
- 长按音量下键 1.2 秒 = 回桌面（从相机等外部应用逃生）。
- 顶部拦截下拉状态栏；系统电源菜单被替换；锁屏是自绘滑动解锁，时钟每秒刷新。
- 插线自动选「传输文件」，MTP 授权弹窗自动点「允许」。
- 每次覆盖安装后无障碍绑定会被系统清空，标题栏出现红色「!」，需重新开启（`deploy.ps1` 已代劳）。

## 数据目录

| 路径 | 内容 |
| --- | --- |
| `Download/Books` | 书库 |
| `Music/` | 音乐，插线直接拷 |
| `Recordings/` | 录音 |
| `.PodClassicTrash/` | 删书回收站，保留 7 天 |
| `Android/data/io.github.xejohv.libreraclassic/files/anki/` | 题库集合与媒体（AnkiDroid 目录结构） |

## 一键部署

手机开 USB 调试、插线、授权本机，然后把 **APK 和脚本放在同一个目录**执行：

```powershell
# Windows
powershell -ExecutionPolicy Bypass -File deploy.ps1
```

APK 直接从这里下（Release 附件，28 MB）：
<https://github.com/xejohv/LibreraClassic/releases/download/v2026.1216.05/PodClassic-XZs-1.45.apk>

```bash
# macOS / Linux
./deploy.sh
```

脚本做五件事：覆盖安装 → 授予 `WRITE_SECURE_SETTINGS`（自动切输入法靠它）→ 重新绑定无障碍服务 → 默认输入法复位中文 → 冷启动。

不想用脚本，就一行命令（Windows PowerShell，整段复制）：

```powershell
adb install -r dist\PodClassic-XZs-1.45.apk; adb shell pm grant io.github.xejohv.libreraclassic android.permission.WRITE_SECURE_SETTINGS; adb shell settings put secure enabled_accessibility_services io.github.xejohv.libreraclassic/io.github.xejohv.podclassicxzs.gestures.GestureService; adb shell settings put secure accessibility_enabled 1; adb shell ime set com.sonyericsson.textinput.chinese/.glue.InputMethodServiceGlue
```

从源码构建：

```powershell
$env:JAVA_HOME        = "<工作目录>\build-env\jdk-21.0.13+9"
$env:ANDROID_HOME     = "<工作目录>\build-env\sdk"
$env:GRADLE_USER_HOME = "<工作目录>\build-env\gradle-home"

cmd /c ".\gradlew.bat :app:assemblePod"
adb install -r D:\pcbuild\app\outputs\apk\pod\app-pod.apk
```

- 签名读 `local.properties` + 仓库根 `podclassic.keystore`（两者都不入库）。缺失时退回 debug 签名：能装，但与旧正式签名不兼容，覆盖安装要卸载重装（会清数据）。
- 备份 keystore 与 local.properties，这是长期原地升级的唯一凭证。

## 适用机型

| 项 | 值 |
| --- | --- |
| 机型 | Sony SO-03J（Xperia XZs，docomo 日版） |
| 系统 | Android 8.0.0（API 26），arm64-v8a |
| 分辨率 | 1080×1920，density 480（densityDpi 540） |
| minSdk / targetSdk | 26 / 34 |
| applicationId | `io.github.xejohv.libreraclassic` |
| 版本 | v2026.1216.05（原 1.45，versionCode 52） |

## 已知限制

- 只在 SO-03J 上验证；触摸区、字号、沉浸式全屏按该分辨率校准，其它机型未测。
- 仅竖屏。
- **不要给屏幕设 `wm overscan`**：早期为了挤出全屏手工设过，结果输入法键盘底边被裁掉一截。现在全屏由应用自己处理，overscan 必须是 0。
- Android 8 的 MTP 无法把自建根目录显示成文件夹，书必须经 `Download` 导入。
- 阅读器不含批注、绘图、词典、OPDS 书库与网页词典（原版入口已移除，格式支持保留）。
- 背诵没有网络同步、没有共享牌组下载、没有插件；牌组靠 apkg 搬运。
- 背诵里默认日语键盘，想用中文输入需到系统语言和输入法里手动切（退出再进背诵会自动回到日语）。
- 无障碍服务关闭时，手势、电源菜单、插线自动应答、悬浮返回条全部失效。
- 本包按单机使用场景调整，不作为通用播放器、通用阅读器或通用背单词软件发布；图书阅读不单独发布。

---
# English

## What it is

A single-APK retrofit for a **Sony Xperia XZs (SO-03J)**: an iTunes-era iPod Classic shell (click wheel, gold body, full-bleed screen) wrapping three things that share one package and one home screen — a local music player, a full e-book reader, and a Japanese flashcard trainer. `io.github.xejohv.libreraclassic`, no second app, portrait locked.

## Look and system

- Gold body with black click wheel; four body themes (Warm Silver / Black / Ice Blue / Citrus).
- One-line title bar: time, playback state, battery; a red `!` appears when the accessibility service drops.
- Status and navigation bars are hidden everywhere; notification-shade pulls are blocked.
- The app **is** the home screen (`CATEGORY_HOME`); cold start brings up only the main process (~1 s).

## Music

- Click wheel: previous / next / seek; centre = play/pause; MENU = menu.
- **Volume lives on the progress bar itself** — the same bar redraws as volume ticks (time labels become speaker icons) without moving, and falls back to elapsed time 2 s after the last input.
- Long-press centre = favourite; shuffle / single / sequential / repeat from the top-right icon.
- LRC lyrics, sleep timer, equalizer, AGC, tube-amp and DC phase linearizer.
- CoverFlow browsing; lists for songs / albums / artists / favourites / current playlist.
- **Haptics**: manual track changes buzz for 15 ms; tracks advancing by themselves stay silent.

## Reading (built-in Librera Reader)

- Same APK as the player: Extra Apps → Reading. A book page still in the background is restored to the same page.
- The reader runs in its own process `:reader`; the launcher process carries no reader classes.
- Wood-shelf library opening on **Recent**; All and Trash one tap away.
- Import: drop e-books into `Download`; the library header offers "Import N" and moves them into `Download/Books` (Android 8 MTP shows self-made root folders as blank files).
- Five paper colours; PDF / DjVu / comics keep their original colour and only the margin follows the paper.
- Single-finger paging only in two narrow edge strips; two-finger zoom and pan with snap-back; tap the zoom readout to return to 100%.
- Formats: PDF, EPUB, MOBI / AZW / AZW3 / PDB / PRC, TXT / LOG / INI, Markdown, HTML / XML, DOC / DOCX / RTF / ODT / CHM / LIT, CBZ / CBR / ZIP, DjVu, TIFF.
- Deleting a book parks it in a 7-day trash.

## Study (built-in AnkiDroid 2.25.3)

- Extra Apps → Study. Runs in its own process `:anki`, so a large collection never slows the home screen or the player.
- **Fully offline**: accounts, AnkiWeb sync, shared-deck downloads, jsaddons (AnkiWeb flavour), the third-party card ContentProvider, home-screen widgets, crash reporting and update checks are removed from both UI and manifest. Decks move in and out as `.apkg` files.
- **Preloaded "日语 JLPT 10k 词汇"**: 20 decks from N5 to N1, 27,100 media files, NHK audio and example sentences, with a play button on both the front (next to the headword) and the back.
- **Reskinned for the iPod**: drawer reduced to Decks / Stats / Back to music / Settings; the deck screen keeps a magnifier and a single "More" holding Check media, Card browser, Import, Export; Settings is two pages — Appearance (card scale, two-row answer buttons, audio buttons, remaining count) and Advanced (disable card hardware rendering).
- **Four languages**: Simplified Chinese, Traditional Chinese, English, Japanese — the `:anki` process follows the host through a published locale tag.
- **Music pauses when you enter Study**, and resumes when you go back (pause, not stop).
- **Keyboard switches automatically**: Chinese by default, Japanese kana (Sony POBox) inside Study, back to Chinese on return. Needs `WRITE_SECURE_SETTINGS`; the one-shot deploy script grants it.
- Card hardware rendering is off by default: WebView hardware composition ghosts the deck screen on this device.

## Shutter button

- **Half press does nothing** (the travel is too short and reading fingers brush it constantly); the `FOCUS` event is still swallowed so the system cannot jump into the camera.
- **Full press switches screens**: music → the last book page; book / library → music, with the book kept alive in the background.
- **Ignored while locked**: with the screen on but not unlocked, both presses are swallowed.

## Extra Apps

Games, voice memos, reading, study, camera (shutter key), Bluetooth page, themes. Six games: Tetris, Snake, Shooter, Breakout, Sudoku, Minesweeper.

## Settings

| Group | Items |
| --- | --- |
| Playback & display | autoplay, play order, shuffle, repeat, sleep timer, lyrics, artist & album, time, CoverFlow |
| Sound | equalizer, system AGC, TomSteady, tube amp, DC phase linearizer |
| Recording | recording quality |
| Look & controls | night mode, body colour, brightness, key feedback |
| System | About, language, accessibility, resource monitor, end reader process, lock-screen auto sleep, restore all settings |

Language: auto / Simplified Chinese / Traditional Chinese / English / Japanese.

## Accessibility add-ons (service required)

Swipe gestures (home / recents / back), hold volume-down 1.2 s for home, notification-shade blocker, custom power menu, custom lock screen with a per-second clock, USB "Transfer files" auto-answer, floating back bar over system screens. Every reinstall clears the binding and brings the red `!` back — `deploy.ps1` re-binds it.

## Data folders

| Path | Contents |
| --- | --- |
| `Download/Books` | Library |
| `Music/` | Music |
| `Recordings/` | Voice memos |
| `.PodClassicTrash/` | Deleted books, 7 days |
| `Android/data/io.github.xejohv.libreraclassic/files/anki/` | Collection and media |

## One-shot deploy

Enable USB debugging, plug in, authorise the computer, then put the **APK next to the script** and run:

```powershell
# Windows
powershell -ExecutionPolicy Bypass -File deploy.ps1
```

Grab the APK from the release asset:
<https://github.com/xejohv/LibreraClassic/releases/download/v2026.1216.05/PodClassic-XZs-1.45.apk>

```bash
# macOS / Linux
./deploy.sh
```

It installs over the existing app, grants `WRITE_SECURE_SETTINGS` (needed for the automatic keyboard switch), re-binds the accessibility service, resets the default keyboard to Chinese, and cold-starts the app.

Or a single line (Windows PowerShell):

```powershell
adb install -r dist\PodClassic-XZs-1.45.apk; adb shell pm grant io.github.xejohv.libreraclassic android.permission.WRITE_SECURE_SETTINGS; adb shell settings put secure enabled_accessibility_services io.github.xejohv.libreraclassic/io.github.xejohv.podclassicxzs.gestures.GestureService; adb shell settings put secure accessibility_enabled 1; adb shell ime set com.sonyericsson.textinput.chinese/.glue.InputMethodServiceGlue
```

Signing reads `local.properties` plus `podclassic.keystore`; neither is committed. Without them the build falls back to a debug key, incompatible with older releases (uninstall wipes data).

## Device

| Item | Value |
| --- | --- |
| Device | Sony SO-03J (Xperia XZs, docomo) |
| OS | Android 8.0.0 (API 26), arm64-v8a |
| Screen | 1080×1920, density 480 (densityDpi 540) |
| minSdk / targetSdk | 26 / 34 |
| applicationId | `io.github.xejohv.libreraclassic` |
| Version | v2026.1216.05 (was 1.45, versionCode 52) |

## Known limits

- Verified only on SO-03J; touch zones, font sizes and immersive full screen are calibrated for that panel.
- Portrait only.
- **Never set `wm overscan`**: an early full-screen hack clipped the bottom row of the on-screen keyboard. Full screen is handled inside the app now; overscan must stay 0.
- Android 8 MTP cannot expose self-made root folders; books must go through `Download` + Import.
- The reader ships without annotation, drawing, dictionary, OPDS and web-dictionary entries.
- Study has no network sync, no shared decks, no add-ons; decks travel as `.apkg`.
- Inside Study the keyboard is Japanese; to type Chinese, switch manually in system settings (entering Study again restores Japanese).
- With the accessibility service off, gestures, power menu, USB auto-answer and the floating back bar stop working.
- Tuned for one device used standalone; not published as a general-purpose player, reader or SRS app. The reading feature is not released separately.

---
# 日本語

## 概要

**Sony Xperia XZs（SO-03J、docomo 版、Android 8.0）** を iPod Classic の姿で使うための単一 APK です。音楽プレーヤー・電子書店リーダー・日本語単語帳が 1 つのパッケージ、1 つのホーム画面、1 つのクリックホイールにまとまっています。

パッケージ名 `io.github.xejohv.libreraclassic`／バージョン **v2026.1216.05（舊 1.45、versionCode 52）**／APK は [dist/PodClassic-XZs-1.45.apk](./dist/PodClassic-XZs-1.45.apk)。

## 主な機能

**音楽**
- クリックホイールで前曲・次曲・早送り、中央ボタンで再生／一時停止、MENU でメニュー。
- 音量は進行バー自体に描画されます（バーは動かず、目盛りだけが音量に変わる）。入力が止まると 2 秒で経過時間表示に戻ります。
- LRC 歌詞、スリープタイマー、イコライザー、AGC、真空管シミュレーター、DC 位相リニアライザー。
- 手動で曲を変えたときだけ 15 ms の触覚フィードバック。自動で次曲に進むときは無振動です。

**読書（Librera Reader 内蔵）**
- 同じ APK の中にあります（追加アプリ → 読書）。読書画面は独立プロセス `:reader` で動作するため、ホーム画面や音楽の動作を妨げません。
- 対応形式：PDF、EPUB、MOBI／AZW／AZW3、TXT、Markdown、HTML、DOC／DOCX、CBZ／CBR、DjVu、TIFF など。
- 用紙色は 5 種類。PDF・DjVu・コミックは本文を元の色のまま表示し、余白だけ用紙色に合わせます。
- 単指は左右の細い端でのみページ送り、拡大縮小は 2 本指。離すと自動でスナップします。

**暗記（AnkiDroid 2.25.3 内蔵）**
- 追加アプリ → 暗記。独立プロセス `:anki` で動作します。
- **完全オフライン**：アカウント、AnkiWeb 同期、共有デッキのダウンロード、jsaddons、外部アプリ向け ContentProvider、ウィジェット、クラッシュ送信、更新確認は UI とマニフェストの両方から削除済みです。デッキの受け渡しは `.apkg` のみ。
- **「日语 JLPT 10k 词汇」をプリインストール**：N5〜N1 の 20 デッキ、メディア 27,100 ファイル、NHK 音声と例文つき。表（見出し語の右）と裏の両方に再生ボタンがあります。
- ドロワーは「デッキ／統計／音楽に戻る／設定」の 4 項目のみ。デッキ画面の右上は検索と「その他」（メディア検査・カードブラウザ・インポート・エクスポート）。設定は「外観と表示」「詳細設定」の 2 ページだけです。
- **言語は 4 種類**：簡体字中国語／繁体字中国語／English／日本語。独立プロセスの `:anki` もホストの言語に追従します。
- **暗記に入ると音楽は自動で一時停止**します（停止ではなく一時停止なので、戻れば続きから再生）。
- **キーボードも自動で切り替わります**：通常は中国語、暗記に入ると日本語かな（Sony POBox）、戻ると中国語。`WRITE_SECURE_SETTINGS` が必要で、ワンコマンド導入スクリプトが付与します。

## ワンコマンド導入

USB デバッグを有効にし、ケーブルで接続して端末を許可したうえで、**APK とスクリプトを同じフォルダ**に置いて実行します。

```powershell
# Windows
powershell -ExecutionPolicy Bypass -File deploy.ps1
```

APK はリリースの添付ファイルから：
<https://github.com/xejohv/LibreraClassic/releases/download/v2026.1216.05/PodClassic-XZs-1.45.apk>

```bash
# macOS / Linux
./deploy.sh
```

スクリプトは 5 つの処理を行います：上書きインストール → `WRITE_SECURE_SETTINGS` の付与 → アクセシビリティサービスの再バインド → 既定キーボードを中国語に戻す → コールドスタート。

スクリプトを使わない場合は 1 行で（Windows PowerShell）：

```powershell
adb install -r dist\PodClassic-XZs-1.45.apk; adb shell pm grant io.github.xejohv.libreraclassic android.permission.WRITE_SECURE_SETTINGS; adb shell settings put secure enabled_accessibility_services io.github.xejohv.libreraclassic/io.github.xejohv.podclassicxzs.gestures.GestureService; adb shell settings put secure accessibility_enabled 1; adb shell ime set com.sonyericsson.textinput.chinese/.glue.InputMethodServiceGlue
```

## 既知の制限

- SO-03J でのみ検証済み。他の解像度ではタッチ領域・文字サイズが最適化されていません。
- 縦画面固定です。
- **`wm overscan` は設定しないでください**：以前フルスクリーン用に設定したところ、ソフトキーボードの最下段が切れました。現在フルスクリーンはアプリ側で処理しており、overscan は 0 が前提です。
- Android 8 の MTP では自作ルートフォルダが表示されないため、書籍は `Download` 経由で取り込みます。
- 暗記にネットワーク同期・共有デッキ・アドオンはありません。
- 暗記の中ではキーボードが日本語になります。中国語を入力したい場合はシステム設定で手動切り替えが必要です（入り直すと日本語に戻ります）。
- アクセシビリティサービスを無効にすると、ジェスチャー・電源メニュー・USB 自動応答・戻るバーが動作しません。
- 単体利用の私的な端末向けであり、汎用のプレーヤー／リーダー／単語帳としての配布ではありません。読書機能の単独配布は行いません。

---

## License summary

`app/` (PodClassic lineage) is MIT. `reader/` (Librera Reader, Copyright (C) Ivan Ivanenko / foobnix) and `anki/` (AnkiDroid 2.25.3, Copyright (c) AnkiDroid Open Source Team, Ankitects Pty Ltd) are GPL-3.0-or-later, therefore the combined APK is distributed under GPL-3.0-or-later. The root [LICENSE](./LICENSE) holds the full GPL-3.0 text; the MIT terms for the PodClassic-derived part are kept separately in [LICENSE-MIT.txt](./LICENSE-MIT.txt); third-party attribution in [NOTICE.md](./NOTICE.md). Not affiliated with Apple, Sony, Anki or AnkiDroid; "iPod", "Xperia", "Anki" and the AnkiDroid logo belong to their respective owners.