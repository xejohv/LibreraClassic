// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.anki.provider

import com.ichi2.anki.libanki.Card
import com.ichi2.anki.libanki.Collection

/**
 * PodClassic：朗读（TTS）只念答案那一段。
 *
 * 原来这个扩展住在第三方 ContentProvider 文件里，Provider 已经删掉，
 * 但朗读还要用，所以单独留在这里。
 */
private const val ANSWER_MARKER = "<hr id=answer>"

fun Card.pureAnswer(col: Collection): String {
    val answer = this.answer(col)
    val index = answer.indexOf(ANSWER_MARKER)
    return if (index >= 0) answer.substring(index + ANSWER_MARKER.length) else answer
}
