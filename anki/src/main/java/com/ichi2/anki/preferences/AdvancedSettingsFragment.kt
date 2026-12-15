// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.anki.preferences

import com.ichi2.anki.R

/**
 * PodClassic：高级设置。
 *
 * 这里原来有换集合目录、重置语言、双击滚动、输入框兼容、媒体导入白名单、
 * 模板录音、固定端口、插件 API、第三方应用、TTS 等十来项，
 * 对一台离线单机设备来说全是学习成本，已经连同接线代码一起删掉。
 * 现在只剩"软件渲染"——卡片真出现渲染异常时能自救的最后一个开关。
 */
class AdvancedSettingsFragment : SettingsFragment() {
    override val preferenceResource: Int
        get() = R.xml.preferences_advanced
    override val analyticsScreenNameConstant: String
        get() = "prefs.advanced"

    override fun initSubscreen() {
        // 只剩一个自带的开关，没有需要额外接线的逻辑
    }
}
