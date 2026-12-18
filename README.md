# Librera Classic（PodClassic-XZs）

把一台 **Sony Xperia XZs（SO-03J，Android 8.0）** 改成 iPod Classic 的样子：本地音乐、电子书、日语背诵，住在同一个 APK、同一个桌面、同一个转盘里。

**当前版本 1.50 / versionCode 82** · 包名 `io.github.xejohv.libreraclassic` ·
[下载](https://github.com/xejohv/LibreraClassic/releases/latest) ·
[版本变化](./docs/CHANGELOG.md) · [完整重建与排障](./docs/DEPLOY.md)

## 下载哪个

五个规格同一个包名、同一套签名，装哪个用哪个，覆盖安装即切换。

| 规格 | 文件 | 内容 | 大小 |
| --- | --- | --- | --- |
| 完整 | `PodClassic-XZs-1.50-full.apk` | 音乐 + 故事 + 阅读 + 背诵，保留 PDF，只砍 DJVU | 26.0 MiB |
| 迷你 | `PodClassic-XZs-1.50-mini.apk` | 音乐 + 故事 + 阅读 + 背诵，PDF / DJVU / MOBI 全砍 | 23.4 MiB |
| 纯音乐 | `PodClassic-XZs-1.50-music.apk` | 只有音乐与故事 | 1.6 MiB |
| 音乐+阅读 | `PodClassic-XZs-1.50-reader.apk` | 音乐 + 故事 + 阅读，保留 PDF，无背诵 | 7.9 MiB |
| 音乐+背诵 | `PodClassic-XZs-1.50-anki.apk` | 音乐 + 故事 + 背诵，无阅读 | 19.8 MiB |

版本编号 `vYYYY.MMDD.NN`：构建日期 + 当天序号，按名称排序即时间顺序。旧的 `1.x` 只作对照保留。

---

## 中文

### 外观与系统

- 金色机身 + 黑转盘 + 白色三角，满幅贴边；四套配色（暖银 / 暗黑 / 冰蓝 / 金桔）。
- 顶部单行：时间、播放状态、电量；无障碍服务掉线时右侧出现红色「!」。
- 状态栏和导航栏在任何界面都不显示，下拉通知栏被顶部拦截条挡住。
- 本应用就是桌面（`CATEGORY_HOME`），冷启动只起主进程，约 1 秒；锁定竖屏。

### 音乐

- 转盘：上一曲 / 下一曲 / 快进快退；中央键：播放暂停；MENU：菜单。
- **音量直接画在进度条上**：条身不动，两端时间位换成喇叭图标，停手 2 秒回进度。
- 长按中央键收藏；随机 / 单曲 / 顺序 / 全部循环从右上角切换；CoverFlow 可左右转专辑。
- LRC 歌词、睡眠定时、均衡器、AGC、胆机音效、DC 相位线性器。
- 切歌震动只给手动操作，自动播完续下一首不震。

### 故事

- 侧栏第二项。音频按「系列 / 卷 / 集」丢进卡上 `Stories/凯叔讲故事`，书架自己出来。
- 目录有几层就走几层；集直接摆在系列目录的平铺结构也能读，旁边的 `_花絮` 排在本层曲目之后。
- 点任意一集，队列是整个系列（跨卷），一集接一集往下走，整套播完停下，不循环。
- 第一行「继续」回到上次那一集。库根放 `.nomedia`，几千集不会漏进音乐页。

### 阅读（内建 Librera Reader）

- 与音乐同一个 APK：附加程序 → 阅读。有书在后台时直接回到原书原页。
- 阅读器跑在独立进程 `:reader`，桌面与音乐进程里没有阅读器类。
- 书库是木纹书架，打开落在「最近」，另有「全部」与「回收站」。
- 导入：书丢进 `Download`，书库顶栏出现「导入 N」，确认后搬进 `Download/Books`（Android 8 的 MTP 不显示自建根目录）。
- 五套纸色；PDF / DjVu / 漫画按原色显示，只让页边跟随纸色。
- 单指只在左右窄边翻页，双指缩放平移、抬手吸附；点「缩放 128%」回 100%。
- 左右边缘上下滑：左边调亮度，右边调字号。提示是一行白字（`78%`、`Aa 15`），不铺底板、不压正文。
- 格式：PDF、EPUB、MOBI / AZW / AZW3 / PDB / PRC、TXT、Markdown、HTML、DOC / DOCX / RTF / ODT / CHM / LIT、CBZ / CBR / ZIP、DjVu、TIFF。
- 删书进回收站保留 7 天（`/sdcard/.PodClassicTrash/`）。

### 背诵（内建 AnkiDroid 2.25.3）

- 附加程序 → 背诵，跑在独立进程 `:anki`，题库再大也不拖慢桌面和音乐。
- **纯单机**：账户、AnkiWeb 同步、共享牌组、jsaddons、第三方读取卡片的 ContentProvider、小组件、崩溃上报、检查更新，入口与代码一并移除。牌组靠 `导出 / 导入 apkg` 搬运。
- **预置「日语 JLPT 10k 词汇」**：N5→N1 共 20 个牌组、27,100 个媒体文件，NHK 发音与例句，正反面各有一个发音键。
- 界面按 iPod 重排：抽屉只留「牌组 / 统计 / 返回音乐 / 设置」；牌组页右上只有搜索和「更多」（检查媒体 / 卡片浏览器 / 导入 / 导出）；设置只有「外观与显示」「高级设置」两页。
- 四语言：简中 / 繁中 / English / 日本語，切换后背诵界面与卡片菜单即时跟随。
- 进背诵自动暂停音乐，回来接着放；输入法平时中文，进背诵自动换日语假名（索尼 POBox），回来换回中文。

### 快门键

- 半按不做任何事（行程太短，看书时容易蹭到），但事件仍被吞掉，不会拉起相机。
- 全按 = 界面切换：音乐 → 上次的书页；书页 / 书库 → 音乐，书留在后台。
- 亮屏但未解锁时不响应，不会越过解锁进阅读。
- 锁屏下短按 = 播放 / 暂停，长按 = 下一首（对齐有线耳机的线控手感）。

### 附加程序与设置

- 侧栏：音乐 / 故事 / 照片 / 视频 / 附加程序 / 设置。
- 附加程序：游戏（俄罗斯方块、贪吃蛇、飞机大战、打砖块、数独、扫雷）、录音、阅读、背诵、相机、蓝牙、主题、文件。
- 设置分组：播放与显示 / 音效 / 录音 / 外观与操作 / 系统。
- 「关于本机」只读，版本行连点 6 次进系统设置；「资源监视器」固定八行，按中心键重读；「结束阅读进程」右侧实时显示 `:reader` 状态。

### 数据目录

| 路径 | 内容 |
| --- | --- |
| `Download/Books` | 书库 |
| `Stories/凯叔讲故事` | 故事库（TF 卡或内置存储的同名目录，可多层） |
| `Music/` | 音乐，插线直接拷 |
| `Recordings/` | 录音 |
| `.PodClassicTrash/` | 删书回收站，保留 7 天 |
| `Android/data/io.github.xejohv.libreraclassic/files/anki/` | 题库与媒体 |

---

## English

**What it is.** A single-APK retrofit that turns a Sony Xperia XZs (SO-03J) into an iPod Classic: local music, an e-book reader and a Japanese flashcard trainer in one package, one home screen, one click wheel. Portrait only.

- **Look.** Gold body, black click wheel, four body themes, one-line title bar (time / playback / battery; red `!` when the accessibility service drops). No status or navigation bar anywhere; the app *is* the launcher.
- **Music.** Wheel for previous / next / seek, centre for play-pause, MENU for the menu. Volume is drawn on the progress bar itself and falls back after 2 s. LRC lyrics, sleep timer, equalizer, AGC, tube-amp and DC phase linearizer, CoverFlow. Haptics only on manual track changes.
- **Stories.** Second item on the menu. Put audio under `Stories/凯叔讲故事` on the SD card as series / volume / track and the shelf builds itself — any depth, flat series included. Tapping a track queues the whole series across volumes, advancing one at a time and stopping at the end. The first row resumes the last episode. A `.nomedia` in the library root keeps thousands of episodes out of the music side.
- **Reading** (built-in Librera Reader, own process `:reader`). Wood-shelf library opening on Recent; books are imported from `Download` into `Download/Books`. Five paper colours; PDF / DjVu / comics keep their original colour and only the margin follows the paper. Single-finger paging only in two narrow edge strips, two-finger zoom with snap-back. Swipe a margin vertically: brightness on the left, text size on the right — the hint is one line of white text (`78%`, `Aa 15`), with no plate behind it.
- **Study** (built-in AnkiDroid 2.25.3, own process `:anki`). Fully offline: accounts, sync, shared decks, add-ons, widgets, crash reporting and update checks are gone. A 20-deck Japanese JLPT set with 27,100 media files ships preloaded, with audio on both card sides. Drawer keeps Decks / Stats / Back to music / Settings; Settings has two pages. Music pauses on entry, and the keyboard switches to Japanese kana automatically (needs `WRITE_SECURE_SETTINGS`).
- **Shutter key.** Half press does nothing. Full press toggles music ↔ the last book page. On the lock screen: short press play-pause, long press next track.
- **Formats.** PDF, EPUB, MOBI / AZW / AZW3 / PDB / PRC, TXT, Markdown, HTML, DOC / DOCX / RTF / ODT / CHM / LIT, CBZ / CBR / ZIP, DjVu, TIFF.

---

## 日本語

**概要。** Sony Xperia XZs（SO-03J）を iPod Classic の姿で使うための単一 APK です。音楽プレーヤー、電子書籍リーダー、日本語単語帳が 1 つのパッケージ、1 つのホーム画面、1 つのクリックホイールに収まっています。縦画面固定。

- **外観。** ゴールドのボディに黒いクリックホイール、4 色の本体テーマ。1 行のタイトルバー（時刻・再生状態・電池。アクセシビリティサービスが切れると赤い「!」）。ステータスバーとナビゲーションバーは常に非表示で、このアプリ自体がホーム画面です。
- **音楽。** ホイールで前曲・次曲・早送り、中央で再生／一時停止、MENU でメニュー。音量は進行バー自体に描画され、2 秒で経過時間に戻ります。LRC 歌詞、スリープタイマー、イコライザー、AGC、真空管シミュレーター、DC 位相リニアライザー、CoverFlow。触覚フィードバックは手動で曲を変えたときだけです。
- **物語。** メニューの 2 番目。SD カードの `Stories/凯叔讲故事` にシリーズ／巻／話の階層で音声を置くと、本棚が自動で並びます（階層は何段でも可、平置きも可）。どの話を押してもキューはシリーズ全体（巻をまたぐ）で、1 話ずつ進み、最後で停止。先頭の「続きから」で前回の話へ。ライブラリ直下の `.nomedia` により、数千話が音楽側に混ざりません。
- **読書**（Librera Reader 内蔵、独立プロセス `:reader`）。木目調の本棚で、開くと「最近」から。書籍は `Download` から `Download/Books` へ取り込みます。用紙色は 5 種類、PDF・DjVu・コミックは本文を元の色のまま表示し、余白だけ用紙色に合わせます。ページ送りは左右の細い端のみ、拡大は 2 本指で自動スナップ。左右の端を上下になぞると、左は明るさ、右は文字サイズ。表示は白い一行（`78%`、`Aa 15`）だけで、下地は付けません。
- **暗記**（AnkiDroid 2.25.3 内蔵、独立プロセス `:anki`）。完全オフライン：アカウント、同期、共有デッキ、アドオン、ウィジェット、クラッシュ送信、更新確認は削除済みです。「日语 JLPT 10k 词汇」20 デッキ・メディア 27,100 ファイルをプリインストールし、表裏の両方に再生ボタンがあります。ドロワーは 4 項目、設定は 2 ページのみ。暗記に入ると音楽は自動で一時停止し、キーボードは日本語かなに切り替わります（`WRITE_SECURE_SETTINGS` が必要）。
- **シャッターキー。** 半押しは無効。全押しで音楽 ↔ 最後に読んでいたページ。ロック画面では短押しで再生／一時停止、長押しで次の曲。
- **対応形式。** PDF、EPUB、MOBI / AZW / AZW3 / PDB / PRC、TXT、Markdown、HTML、DOC / DOCX / RTF / ODT / CHM / LIT、CBZ / CBR / ZIP、DjVu、TIFF。

---

## 安装与一键部署

手机开 USB 调试、插线、授权本机，把 APK 和脚本放在同一个目录执行：

```powershell
# Windows
powershell -ExecutionPolicy Bypass -File deploy.ps1
```

```bash
# macOS / Linux
./deploy.sh
```

脚本做五件事：覆盖安装 → 授予 `WRITE_SECURE_SETTINGS` → 重新绑定无障碍服务 → 默认输入法复位中文 → 冷启动。

不用脚本就一行（Windows PowerShell，`dist\` 换成你放 APK 的目录）：

```powershell
adb install -r dist\PodClassic-XZs-1.50-full.apk; adb shell pm grant io.github.xejohv.libreraclassic android.permission.WRITE_SECURE_SETTINGS; adb shell settings put secure enabled_accessibility_services io.github.xejohv.libreraclassic/io.github.xejohv.podclassicxzs.gestures.GestureService; adb shell settings put secure accessibility_enabled 1; adb shell ime set com.sonyericsson.textinput.chinese/.glue.InputMethodServiceGlue
```

每次覆盖安装后无障碍绑定会被系统清空（标题栏出现红色「!」），重跑上面这段即可。

## 从源码构建

```powershell
$env:JAVA_HOME        = "<工作目录>\build-env\jdk-21.0.13+9"
$env:ANDROID_HOME     = "<工作目录>\build-env\sdk"
$env:GRADLE_USER_HOME = "<工作目录>\build-env\gradle-home"

cmd /c ".\gradlew.bat :app:assembleFullPod"
adb install -r D:\pcbuild\app\outputs\apk\full\pod\app-full-pod.apk
```

Flavor：`assembleFullPod` / `assembleMiniPod` / `assembleMusicPod` / `assembleMusicreaderPod` / `assembleMusicankiPod`。

签名读 `local.properties` + 仓库根 `podclassic.keystore`（都不入库）。缺失时退回 debug 签名：能装，但与正式签名不兼容，覆盖安装要卸载重装（会清数据）。这两份东西是长期原地升级的唯一凭证，务必备份。

## 适用机型与已知限制

| 项 | 值 |
| --- | --- |
| 机型 | Sony SO-03J（Xperia XZs，docomo 日版） |
| 系统 | Android 8.0.0（API 26），arm64-v8a |
| 屏幕 | 1080×1920，density 480（densityDpi 540） |
| minSdk / targetSdk | 26 / 34 |
| applicationId | `io.github.xejohv.libreraclassic` |

- 只在 SO-03J 上验证；触摸区、字号、沉浸式全屏按这块屏校准，其它机型未测；仅竖屏。
- **不要给屏幕设 `wm overscan`**：会裁掉输入法键盘底边。全屏由应用自己处理，overscan 必须为 0。
- Android 8 的 MTP 不显示自建根目录，书必须经 `Download` 导入。
- 阅读器不含批注、绘图、词典、OPDS 与网页词典（入口已移除，格式支持保留）。
- 背诵没有网络同步、共享牌组与插件；牌组靠 apkg 搬运。
- 无障碍服务关闭时，手势、电源菜单、插线自动应答、悬浮返回条全部失效。
- 本包按单机自用调整，不作为通用播放器 / 阅读器 / 背单词软件发布。

## 源流与版权

本项目是 fork 合并体，不是原创：

| 组成 | 上游 | 版权 | 许可 |
| --- | --- | --- | --- |
| 启动器、音乐、相册、视频、游戏、设置（`app/`） | PodClassic → PodClassicMod → PodClassic-XZs | 0x1317bf7（PodClassic）、Dora-z（PodClassicMod）、xejohv（本分支） | MIT |
| 阅读器（`reader/`，`com.foobnix.*`） | Librera Reader 10.1.14（[foobnix/LibreraReader](https://github.com/foobnix/LibreraReader)） | Ivan Ivanenko 及上游贡献者 | GPL-3.0-or-later |
| 背诵（`anki/` 等，`com.ichi2.*`） | AnkiDroid 2.25.3（[ankidroid/Anki-Android](https://github.com/ankidroid/Anki-Android)） | AnkiDroid Open Source Team、Ankitects Pty Ltd 及上游贡献者 | GPL-3.0-or-later |
| 示例牌组（设备内预置，不入仓库） | [5mdld/anki-jlpt-decks](https://github.com/5mdld/anki-jlpt-decks) | 归该仓库作者与 NHK 等原始音频权利人 | 见该仓库声明 |

- 阅读器与背诵都不是本项目写的，本项目做的是 iPod 化的界面、裁剪与合并；未删除或修改任何上游版权与许可声明。
- 合并后的 APK 整体按 **GPL-3.0-or-later** 分发：仓库根 [LICENSE](./LICENSE) 为 GPLv3 全文，PodClassic 派生的 MIT 条款见 [LICENSE-MIT.txt](./LICENSE-MIT.txt)，第三方归属见 [NOTICE.md](./NOTICE.md)。本仓库公开的源码即 GPLv3 要求的对应源码。
- 第三方原生库与素材（PDFium、libarchive、libtiff、DjVuLibre、libmobi、LAME、字体等）各归其上游许可。
- 「iPod」「iPod Classic」是 Apple Inc. 的商标，「Sony」「Xperia」是 Sony 的商标，「Anki」与 AnkiDroid 标志归其权利人。本项目与这些公司无关联、未获授权或背书，只是给自己一台旧机器做的界面致敬。
- 上游 PodClassic 仓库与账号已下线（IzzyOnDroid 标记 `NoSourceSince`），本仓库是这条代码线的现存延续。
