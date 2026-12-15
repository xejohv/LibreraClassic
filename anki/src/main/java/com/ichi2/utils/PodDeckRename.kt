// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.utils

import android.content.Context
import com.ichi2.anki.libanki.Collection

/**
 * PodClassic：把牌组包自带的原始英文牌组名换成看得懂的名字。
 *
 * 牌组名存在集合里，只有集合线程能改，所以这里只提供"该改什么"和"怎么改"，
 * 由界面在集合打开后调用一次。处理过就记账，不会每次启动都动集合。
 */
object PodDeckRename {

    private const val PREF_NAME = "pod_deck_rename"

    /** 旧名（随牌组包导入时的名字）→ 新名；名字里的 `::` 表示子牌组层级 */
    private val RENAMES = listOf(
        "eggrolls-JLPT10k-v3.5" to "日语 JLPT 10k 词汇",
    )

    /** 还没处理过的改名项；全部处理过则返回 null */
    fun pending(context: Context): Pair<String, String>? {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return RENAMES.firstOrNull { !sp.getBoolean(it.first, false) }
    }

    fun markDone(context: Context, oldName: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(oldName, true)
            .apply()
    }

    /**
     * 在集合线程调用。返回是否真的改了名。
     * 旧名不存在（用户已删牌组 / 已改过）或新名已被占用时不动手。
     */
    fun apply(col: Collection, oldName: String, newName: String): Boolean {
        val deck = col.decks.byName(oldName) ?: return false
        if (col.decks.byName(newName) != null) return false
        col.decks.rename(deck, newName)
        return true
    }
}
