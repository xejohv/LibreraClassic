#requires -version 5
<#
  PodClassic-XZs 一键部署 / one-shot deploy

  用法（在解压目录里，手机已开 USB 调试并授权本机）：
      powershell -ExecutionPolicy Bypass -File deploy.ps1
      powershell -ExecutionPolicy Bypass -File deploy.ps1 -Apk .\PodClassic-XZs-1.41.apk

  做四件事：
    1. 覆盖安装 APK（保留数据）
    2. 授予 WRITE_SECURE_SETTINGS —— "进背诵自动切日语、回来切中文"靠它
    3. 重新绑定无障碍服务 —— 每次覆盖安装系统都会清掉这个绑定
    4. 把默认输入法复位成中文，再冷启动应用
#>
param(
    [string]$Apk = ".\PodClassic-XZs-1.41.apk"
)

$ErrorActionPreference = "Stop"

$pkg = "io.github.xejohv.libreraclassic"
$svc = "$pkg/io.github.xejohv.podclassicxzs.gestures.GestureService"
$imeZh = "com.sonyericsson.textinput.chinese/.glue.InputMethodServiceGlue"
$main = "$pkg/io.github.xejohv.podclassicxzs.activity.MainActivity"

if (-not (Get-Command adb -ErrorAction SilentlyContinue)) {
    Write-Host "找不到 adb。请把 platform-tools 加进 PATH，或在本脚本里把 adb 换成完整路径。" -ForegroundColor Red
    exit 1
}
if (-not (Test-Path -LiteralPath $Apk)) {
    Write-Host "找不到安装包：$Apk" -ForegroundColor Red
    exit 1
}

Write-Host "[1/5] 安装 $Apk" -ForegroundColor Cyan
adb install -r $Apk

Write-Host "[2/5] 授予 WRITE_SECURE_SETTINGS" -ForegroundColor Cyan
adb shell pm grant $pkg android.permission.WRITE_SECURE_SETTINGS

Write-Host "[3/5] 绑定无障碍服务" -ForegroundColor Cyan
adb shell settings put secure accessibility_enabled 0
adb shell settings put secure enabled_accessibility_services $svc
adb shell settings put secure accessibility_enabled 1

Write-Host "[4/5] 默认输入法复位为中文" -ForegroundColor Cyan
adb shell ime set $imeZh

Write-Host "[5/5] 冷启动" -ForegroundColor Cyan
adb shell am force-stop $pkg
Start-Sleep -Milliseconds 800
adb shell am start -n $main

Write-Host ""
Write-Host "完成。桌面应已亮起，标题栏若出现红色 ! 就再跑一次本脚本。" -ForegroundColor Green