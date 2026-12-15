# v1.41 — 背诵：把 AnkiDroid 装进 iPod

一个单 APK：iPod Classic 外观的音乐播放器 + 本地阅读器 + **完全离线的 Anki 背诵**，跑在 Sony Xperia XZs（SO-03J，Android 8.0）上。

- 安装包：[`dist/PodClassic-XZs-1.41.apk`](../dist/PodClassic-XZs-1.41.apk)（26.7 MiB）
- 包名 `io.github.xejohv.libreraclassic` · 对外版本 1.41
- 适用：SO-03J / Xperia XZs，Android 8.0；不需要 root，不解锁 BL

## 一键部署

把 APK 和 `deploy.ps1` 放同一目录，插线执行：

```powershell
powershell -ExecutionPolicy Bypass -File deploy.ps1
```

脚本做五件事：覆盖安装 → 授予 `WRITE_SECURE_SETTINGS` → 重绑无障碍服务 → 默认输入法复位中文 → 冷启动。
macOS / Linux 用 `deploy.sh`。

## 这一版新增

**背诵（附加程序 → 背诵）**

- 合并 AnkiDroid 2.25.3，独立进程 `:anki` 运行，题库再大也不拖累桌面与音乐。
- 彻底离线：账户、AnkiWeb 同步、共享牌组下载、jsaddons、第三方读取卡片的 ContentProvider、桌面小组件、崩溃上报、检查更新——入口与代码全部移除，manifest 不再注册。牌组通过 apkg 导入。
- 预置「日语 JLPT 10k 词汇」示例牌组（N5→N1，20 个子牌组，27,100 个媒体文件，NHK 发音与例句）。
- 卡片正反面都有发音键：正面是模板里的空音频容器，运行时注入，点 ▶ 就念。
- 界面按 iPod 重排：抽屉只留 牌组 / 统计 / 返回音乐 / 设置；牌组页右上只有放大镜和「更多」（检查媒体 / 卡片浏览器 / 导入 / 导出）；设置压到两页。
- **进背诵自动暂停音乐**，退出接着放。
- **输入法自动切换**：平时中文，进背诵自动换日语假名（POBox Plus），回桌面换回中文，不需要手动切。

**语言**：简中 / 繁中 / English / 日本語，切换即时生效，Anki 侧跟随。

## 这一版修复

- 改版本号后进背诵必闪退：`VersionUtils` 对两位 `versionCode` 取下标越界。
- 牌组页底部统计条压住列表文字。
- 牌组页右上角出现两组三点：菜单里残留的 `showAsAction="never"` 项导致系统多画一个溢出图标；上游那个溢出菜单在本机触屏上点不开，改成大字号弹窗。
- 搜索时输入法键盘底边被裁掉一行：早期手工设的 `wm overscan` 连键盘一起裁了。
- 设置子页标题与入口名称不一致；卡片正面缺发音键。

## 已知限制

- 没有网络同步，多设备之间请用 apkg 导出导入。
- 卡片硬件渲染默认关闭：本机 WebView 硬件合成会让牌组页出现画面叠影。
- 首次导入大牌组（2 万余媒体）需要几十秒，属正常。

## 版权

本包合并三块上游代码，均保留原始版权与许可文件，见 [NOTICE.md](../NOTICE.md)：

| 目录 | 上游 | 许可 |
| --- | --- | --- |
| `app/` | PodClassic（iPod 外观与交互） | MIT |
| `reader/` | Librera Reader 10.1.14 | GPL-3.0-or-later |
| `anki/` 等 | AnkiDroid 2.25.3 | GPL-3.0-or-later |

AnkiDroid 由 AnkiDroid Open Source Team 与 Ankitects Pty Ltd 开发；示例牌组来自 [5mdld/anki-jlpt-decks](https://github.com/5mdld/anki-jlpt-decks)。本包为修改版，与上述上游无隶属关系。

---

## English

A single APK for Sony Xperia XZs (SO-03J, Android 8.0): iPod Classic style player, local reader, and a **fully offline Anki study mode**.

Highlights: AnkiDroid 2.25.3 merged in its own `:anki` process; every network path (accounts, AnkiWeb sync, shared decks, jsaddons, card ContentProvider, home-screen widget, crash reporting, update check) removed from both UI and code; a bundled JLPT N5–N1 deck; audio buttons on both card sides; music auto-pauses when you enter Study; the IME switches to Japanese kana automatically and back to Chinese when you leave.

Install: put the APK next to `deploy.ps1` and run `powershell -ExecutionPolicy Bypass -File deploy.ps1` (or `deploy.sh`).

Known limits: no sync — move decks with apkg; hardware card rendering is off by default because this device's WebView shows ghosting on the deck list.

## 日本語

Sony Xperia XZs（SO-03J / Android 8.0）向けの単一 APK。iPod Classic 風プレーヤー、ローカル閲覧、そして**完全オフラインの Anki 学習モード**を一つにまとめました。

AnkiDroid 2.25.3 を `:anki` プロセスに統合し、アカウント・AnkiWeb 同期・共有デッキ・jsaddons・カード ContentProvider・ウィジェット・クラッシュ報告・更新確認を UI とコードの両方から削除。JLPT N5〜N1 の例デッキを同梱し、カードの表裏どちらからも音声を再生できます。学習モードに入ると音楽は自動で一時停止し、入力方式も日本語かなへ自動で切り替わります。

導入は APK と `deploy.ps1`（macOS / Linux は `deploy.sh`）を同じフォルダに置いて実行するだけです。

既知の制限：同期機能はありません（apkg で受け渡し）。カードのハードウェア描画は既定で無効です（この端末の WebView では一覧にゴーストが出るため）。
