// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.anki.preferences

import androidx.preference.SwitchPreferenceCompat
import com.ichi2.anki.CollectionManager
import com.ichi2.anki.CollectionManager.TR
import com.ichi2.anki.R
import com.ichi2.anki.launchCatchingTask
import com.ichi2.anki.utils.CollectionPreferences

/**
 * PodClassic：外观与显示。
 *
 * 原来这里管主题、白天/夜间配色、牌组背景图、自定义按钮、全屏模式、答案按钮位置、
 * 预计时间、牌组标题……对一个离线单机背单词的用户来说全是负担，已经整块删掉。
 * 现在只留四项真正天天用的：卡片字号、大按钮、发音按钮、剩余数量。
 */
class AppearanceSettingsFragment : SettingsFragment() {
    override val preferenceResource: Int
        get() = R.xml.preferences_appearance
    override val analyticsScreenNameConstant: String
        get() = "prefs.appearance"

    override fun initSubscreen() {
        // 标题跟首页那一项保持一致，别一个叫"外观与显示"一个叫"显示"
        preferenceScreen.title = getString(R.string.pod_settings_appearance)

        // 剩余卡片数（存的是集合偏好 dueCounts）
        requirePreference<SwitchPreferenceCompat>(R.string.show_progress_preference).apply {
            launchCatchingTask { isChecked = CollectionPreferences.getShowRemainingDueCounts() }
            setOnPreferenceChangeListener { newValue ->
                launchCatchingTask { CollectionPreferences.setShowRemainingDueCounts(newValue) }
            }
        }

        // 卡片上的发音按钮（集合偏好里存的是"隐藏"，所以取反）
        requirePreference<SwitchPreferenceCompat>(R.string.show_audio_play_buttons_key).apply {
            title = CollectionManager.TR.preferencesShowPlayButtonsOnCardsWith()
            launchCatchingTask { isChecked = !CollectionPreferences.getHidePlayAudioButtons() }
            setOnPreferenceChangeListener { newValue ->
                launchCatchingTask { CollectionPreferences.setHideAudioPlayButtons(!newValue) }
            }
        }
    }
}
