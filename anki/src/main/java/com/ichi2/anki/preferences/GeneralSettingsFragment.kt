// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.anki.preferences

import androidx.preference.ListPreference
import androidx.preference.SwitchPreferenceCompat
import anki.config.ConfigKey
import com.ichi2.anki.CollectionManager
import com.ichi2.anki.CollectionManager.TR
import com.ichi2.anki.CollectionManager.withCol
import com.ichi2.anki.R
import com.ichi2.anki.common.crashreporting.CrashReportService
import com.ichi2.anki.common.utils.ext.AddingDefaultsMode
import com.ichi2.anki.common.utils.ext.addingDefaultsMode
import com.ichi2.anki.contextmenu.AnkiCardContextMenu
import com.ichi2.anki.contextmenu.CardBrowserContextMenu
import com.ichi2.anki.launchCatchingTask

class GeneralSettingsFragment : SettingsFragment() {
    override val preferenceResource: Int
        get() = R.xml.preferences_general
    override val analyticsScreenNameConstant: String
        get() = "prefs.general"

    override fun initSubscreen() {
        // Deck for new cards
        requirePreference<ListPreference>(R.string.deck_for_new_cards_key).apply {
            launchCatchingTask { value = withCol { config.addingDefaultsMode }.toPreferenceValue() }
            setOnPreferenceChangeListener { newValue ->
                launchCatchingTask { withCol { config.addingDefaultsMode = newValue.toAddingDefaultsMode() } }
            }
        }
        // Paste PNG
        // Represents in the collection's pref "pastePNG" , i.e.
        // whether to convert clipboard uri to png format or not.
        requirePreference<SwitchPreferenceCompat>(R.string.paste_png_key).apply {
            title = TR.preferencesPasteClipboardImagesAsPng()
            launchCatchingTask { isChecked = withCol { config.getBool(ConfigKey.Bool.PASTE_IMAGES_AS_PNG) } }
            setOnPreferenceChangeListener { newValue ->
                launchCatchingTask { withCol { config.setBool(ConfigKey.Bool.PASTE_IMAGES_AS_PNG, newValue) } }
            }
        }
        // Error reporting mode
        requirePreference<ListPreference>(R.string.error_reporting_mode_key).setOnPreferenceChangeListener { newValue ->
            CrashReportService.onPreferenceChanged(requireContext(), newValue)
        }
        // Anki card context menu
        requirePreference<SwitchPreferenceCompat>(R.string.anki_card_external_context_menu_key).apply {
            title = getString(R.string.card_browser_enable_external_context_menu, getString(R.string.context_menu_anki_card_label))
            summary =
                getString(
                    R.string.card_browser_enable_external_context_menu_summary,
                    getString(R.string.context_menu_anki_card_label),
                )
            setOnPreferenceChangeListener { newValue ->
                AnkiCardContextMenu.ensureConsistentStateWithPreferenceStatus(requireContext(), newValue)
            }
        }
        // Card browser context menu
        requirePreference<SwitchPreferenceCompat>(R.string.card_browser_external_context_menu_key).apply {
            title = getString(R.string.card_browser_enable_external_context_menu, getString(R.string.card_browser_context_menu))
            summary = getString(R.string.card_browser_enable_external_context_menu_summary, getString(R.string.card_browser_context_menu))
            setOnPreferenceChangeListener { newValue ->
                CardBrowserContextMenu.ensureConsistentStateWithPreferenceStatus(requireContext(), newValue)
            }
        }
    }

}

private fun AddingDefaultsMode.toPreferenceValue(): String =
    when (this) {
        AddingDefaultsMode.USE_CURRENT_DECK -> "0"
        AddingDefaultsMode.DECIDE_BY_NOTE_TYPE -> "1"
    }

private fun String.toAddingDefaultsMode(): AddingDefaultsMode =
    if (this == "0") AddingDefaultsMode.USE_CURRENT_DECK else AddingDefaultsMode.DECIDE_BY_NOTE_TYPE
