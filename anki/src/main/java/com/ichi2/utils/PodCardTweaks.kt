// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.utils

import com.ichi2.anki.libanki.Collection

/**
 * PodClassic：牌组模板的本地化调整。
 *
 * 两件事：
 * 1. 这台机器不联网、也不装浏览器，模板上的"查词放大镜"和"反馈 / 检查更新"两个链接
 *    点下去只会抛异常，表现为"按钮点了没反应"。既然用不了，就在样式里直接隐藏。
 * 2. 模板原本只在答案页放发音按钮。正面看单词时也应该能听读音，
 *    所以把正面的空音频容器填上字段，让 AnkiDroid 渲染出播放按钮。
 *
 * 只改样式与正面容器，不动卡片结构；都做成幂等，重复执行不会叠加。
 */
object PodCardTweaks {

    private const val MARK = "/* PodClassic-offline */"

    private const val OFFLINE_HIDE_CSS =
        "\n$MARK\n.Search, .Feedback { display: none !important; }\n"

    /** 需要处理的记号：模板里出现这些才说明有联网入口 */
    private val NETWORK_ENTRY_MARKERS = listOf(".Search", ".Feedback")

    /** 正面的空音频容器 */
    private val FRONT_AUDIO_EMPTY = Regex("""<div class="VocabAudio">\s*</div>""")

    /** 填上字段后，AnkiDroid 会把它渲染成可点的播放按钮 */
    private const val FRONT_AUDIO_FILLED = """<div class="VocabAudio">{{VocabAudio}}</div>"""

    /** 隐藏联网入口；返回被改写的笔记类型个数 */
    fun hideNetworkEntries(col: Collection): Int {
        var changed = 0
        for (notetype in col.notetypes.all()) {
            val css = notetype.css
            if (css.contains(MARK)) continue
            if (NETWORK_ENTRY_MARKERS.none { css.contains(it) }) continue
            notetype.css = css + OFFLINE_HIDE_CSS
            col.notetypes.save(notetype)
            changed++
        }
        return changed
    }

    /** 正面补发音按钮；返回被改写的笔记类型个数 */
    fun addFrontAudioButton(col: Collection): Int {
        var changed = 0
        for (notetype in col.notetypes.all()) {
            var touched = false
            for (template in notetype.templates) {
                val front = template.qfmt
                if (!FRONT_AUDIO_EMPTY.containsMatchIn(front)) continue
                template.qfmt = FRONT_AUDIO_EMPTY.replace(front, FRONT_AUDIO_FILLED)
                touched = true
            }
            if (!touched) continue
            col.notetypes.save(notetype)
            changed++
        }
        return changed
    }
}
