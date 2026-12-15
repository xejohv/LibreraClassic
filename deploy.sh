#!/usr/bin/env bash
# PodClassic-XZs 一键部署 / one-shot deploy
#
#   ./deploy.sh
#   ./deploy.sh PodClassic-XZs-1.41.apk
#
# 1) 覆盖安装  2) 授予 WRITE_SECURE_SETTINGS（自动切输入法靠它）
# 3) 重新绑定无障碍服务  4) 默认输入法复位中文并冷启动
set -euo pipefail

APK="${1:-./PodClassic-XZs-1.41.apk}"
PKG="io.github.xejohv.libreraclassic"
SVC="$PKG/io.github.xejohv.podclassicxzs.gestures.GestureService"
IME_ZH="com.sonyericsson.textinput.chinese/.glue.InputMethodServiceGlue"
MAIN="$PKG/io.github.xejohv.podclassicxzs.activity.MainActivity"

command -v adb >/dev/null || { echo "找不到 adb，请先装 platform-tools 并加进 PATH"; exit 1; }
[ -f "$APK" ] || { echo "找不到安装包：$APK"; exit 1; }

echo "[1/5] 安装 $APK"
adb install -r "$APK"

echo "[2/5] 授予 WRITE_SECURE_SETTINGS"
adb shell pm grant "$PKG" android.permission.WRITE_SECURE_SETTINGS

echo "[3/5] 绑定无障碍服务"
adb shell settings put secure accessibility_enabled 0
adb shell settings put secure enabled_accessibility_services "$SVC"
adb shell settings put secure accessibility_enabled 1

echo "[4/5] 默认输入法复位为中文"
adb shell ime set "$IME_ZH"

echo "[5/5] 冷启动"
adb shell am force-stop "$PKG"
sleep 1
adb shell am start -n "$MAIN"

echo
echo "完成。标题栏若出现红色 ! ，再跑一次本脚本。"