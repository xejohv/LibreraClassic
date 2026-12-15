// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.anki.preferences

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import com.ichi2.anki.R
import com.ichi2.anki.common.android.AdaptionUtil
import com.ichi2.preferences.HeaderPreference

/**
 * PodClassic：设置首页。
 *
 * 只剩「外观与显示」和「高级」两页。同步、通知、复习提醒、配置档案、备份限制、
 * 控制、无障碍这些一级入口连同对应的搜索索引一并删除——
 * 一台离线背单词的设备，选项越多学习成本越高。
 */
class HeaderFragment : SettingsFragment() {
    override val analyticsScreenNameConstant: String
        get() = "prefs.initialPage"
    override val preferenceResource: Int
        get() = R.xml.preference_headers

    private var highlightedPreferenceKey: String = ""

    override fun initSubscreen() {
        requirePreference<HeaderPreference>(R.string.pref_appearance_screen_key)
            .title = getString(R.string.pod_settings_appearance)

        requirePreference<HeaderPreference>(R.string.pref_advanced_screen_key).apply {
            title = getString(R.string.pref_cat_advanced)
            if (AdaptionUtil.isXiaomiRestrictedLearningDevice) {
                isVisible = false
            }
        }
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.setNavigationOnClickListener {
            requireActivity().finish()
        }
    }

    fun highlightPreference(
        @StringRes keyRes: Int,
    ) {
        val key = getString(keyRes)
        findPreference<HeaderPreference>(highlightedPreferenceKey)?.setHighlighted(false)
        findPreference<HeaderPreference>(key)?.setHighlighted(true)
        highlightedPreferenceKey = key
    }

    companion object {
        /**
         * @return the key for the [HeaderPreference] that corresponds to the given [fragment]
         * in the Preference tree.
         */
        @StringRes
        fun getHeaderKeyForFragment(fragment: Fragment): Int? =
            when (fragment) {
                is AppearanceSettingsFragment -> R.string.pref_appearance_screen_key
                is AdvancedSettingsFragment -> R.string.pref_advanced_screen_key
                else -> null
            }
    }
}
