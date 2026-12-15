// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import timber.log.Timber
import java.io.File
import java.util.Locale

/**
 * PodClassic：宿主（iPod 外壳）与 AnkiDroid 是两个进程，语言怎么对齐。
 *
 * 背景：AnkiDroid 的界面语言是 AppCompat 的"应用级 locale"，在进程初始化那一刻定死。
 * 宿主后来在设置里改了语言，`:anki` 进程若还活着就继续用旧语言——
 * 表现就是"音乐已是简体中文，背诵还是日语"。
 *
 * 为什么不用 SharedPreferences 传值：默认 prefs 在各自进程里有内存缓存，
 * 另一个进程写入后这边读不到新值（不是多进程模式）。
 * 所以宿主把当前语言标签写成一个几十字节的小文件，背诵每次建界面读一次，永远是最新的。
 */
object PodHostLocale {

    private const val FILE_NAME = "pod_language_tag"

    /** 读宿主当前语言标签；空串表示"跟随系统"，没有文件返回 null（回落 Anki 自己的逻辑） */
    fun currentTag(context: Context): String? =
        try {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) {
                null
            } else {
                file.readText().trim()
            }
        } catch (t: Throwable) {
            Timber.w(t, "PodHostLocale: 读取宿主语言标记失败")
            null
        }

    /**
     * 把本进程的应用级语言对齐到 [tag]。
     * 空串 = 跟随系统；界面资源已经一致时不再重复设置（避免反复重建界面），
     * 但后端（rslib/Fluent）语言每次都要对齐——它是独立全局量，
     * 不会因为 AppCompat 的 locale 没变就自动跟着走，否则长按菜单这类后端文案会混排。
     */
    fun apply(base: Context, tag: String?) {
        val target =
            if (tag.isNullOrEmpty()) {
                LocaleListCompat.getEmptyLocaleList()
            } else {
                LocaleListCompat.forLanguageTags(tag)
            }
        try {
            LanguageUtil.setDefaultBackendLanguages(if (tag.isNullOrEmpty()) null else tag)
        } catch (t: Throwable) {
            Timber.w(t, "PodHostLocale: 同步后端语言失败")
        }
        val current = AppCompatDelegate.getApplicationLocales()
        if (current.toLanguageTags() == target.toLanguageTags()) return
        try {
            if (!tag.isNullOrEmpty()) {
                Locale.setDefault(Locale.forLanguageTag(tag))
            }
            AppCompatDelegate.setApplicationLocales(target)
            Timber.i("PodHostLocale: 语言对齐为 %s", target.toLanguageTags())
        } catch (t: Throwable) {
            Timber.w(t, "PodHostLocale: 设置语言失败")
        }
    }
}
