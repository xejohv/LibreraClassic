// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.anki.pages

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import anki.import_export.ImportAnkiPackageOptions
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.ichi2.anki.CollectionManager.withCol
import com.ichi2.anki.R
import com.ichi2.anki.SingleFragmentActivity
import com.ichi2.anki.observability.undoableOp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File

/**
 * 原生牌组包导入页。
 *
 * 上游用 WebView 加载 `import-anki-package` 网页，本机 WebView 70 跑不了该页面（白屏），
 * 这里直接调用 Rust 后端的 importAnkiPackage，不依赖 WebView。
 */
class AnkiPackageImporterFragment : Fragment(R.layout.fragment_pod_import) {
    private var running = false

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar?.title = getString(R.string.pod_import_title)
        toolbar?.setNavigationOnClickListener { if (!running) requireActivity().finish() }

        val progress = view.findViewById<CircularProgressIndicator>(R.id.pod_import_progress)
        val status = view.findViewById<TextView>(R.id.pod_import_status)
        val action = view.findViewById<MaterialButton>(R.id.pod_import_action)
        action.setOnClickListener { requireActivity().finish() }

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (!running) {
                        requireActivity().finish()
                    }
                }
            },
        )

        if (savedInstanceState != null) {
            progress.isVisible = false
            status.text = getString(R.string.pod_import_resume)
            action.isVisible = true
            return
        }

        val filePath = requireArguments().getString(KEY_FILE_PATH)
        if (filePath.isNullOrEmpty()) {
            progress.isVisible = false
            status.text = getString(R.string.pod_import_no_path)
            action.isVisible = true
            return
        }

        val fileName = File(filePath).name
        running = true
        status.text = getString(R.string.pod_import_running, fileName)

        viewLifecycleOwner.lifecycleScope.launch {
            val result = runCatching {
                withContext(Dispatchers.Main) {
                    val options =
                        ImportAnkiPackageOptions.newBuilder()
                            .setWithScheduling(true)
                            .setWithDeckConfigs(true)
                            .setMergeNotetypes(true)
                            .build()
                    val output = withCol { importAnkiPackage(filePath, options) }
                    undoableOp { output.changes }
                    // 牌组包常把「牌组路径 + 版本号」写进笔记标签，模板再用 {{Tags}} 渲染出来，
                    // 于是卡面上会顶着一行 "xxx::4-N2::1-高频 xxx::v26.11.20" 的水印。
                    // 这里把模板里的 {{Tags}} 去掉，标签数据本身保留（仍可检索）。
                    runCatching { stripTagPlaceholder() }.onFailure { Timber.w(it, "strip tags failed") }
                    output
                }
            }

            running = false
            if (view.isAttachedToWindow.not()) {
                return@launch
            }
            progress.isVisible = false
            action.isVisible = true

            result.fold(
                onSuccess = { output ->
                    val log = output.log
                    val ctx = requireContext()
                    val text = buildString {
                        append(ctx.getString(R.string.pod_import_done)).append("\n\n")
                        append(ctx.getString(R.string.pod_import_new, log.newCount)).append('\n')
                        if (log.updatedCount > 0) {
                            append(ctx.getString(R.string.pod_import_updated, log.updatedCount)).append('\n')
                        }
                        if (log.duplicateCount > 0) {
                            append(ctx.getString(R.string.pod_import_duplicate, log.duplicateCount)).append('\n')
                        }
                        if (log.conflictingCount > 0) {
                            append(ctx.getString(R.string.pod_import_conflict, log.conflictingCount)).append('\n')
                        }
                        if (log.missingNotetypeCount > 0) {
                            append(ctx.getString(R.string.pod_import_missing_notetype, log.missingNotetypeCount)).append('\n')
                        }
                        if (log.missingDeckCount > 0) {
                            append(ctx.getString(R.string.pod_import_missing_deck, log.missingDeckCount)).append('\n')
                        }
                    }
                    status.text = text
                    // 导入完成后删除系统文件选择器复制到缓存的副本，避免占用双份空间
                    runCatching { File(filePath).delete() }
                },
                onFailure = { error ->
                    Timber.e(error, "package import failed")
                    status.text = getString(R.string.pod_import_failed) + "\n\n" + (error.message ?: error.javaClass.simpleName)
                },
            )
        }
    }

    companion object {
        private const val KEY_FILE_PATH = "filePath"

        /** 去掉所有笔记类型模板里的 {{Tags}} 占位符（卡面牌组名/版本号水印的来源） */
        private suspend fun stripTagPlaceholder() {
            withCol {
                var touched = 0
                for (notetype in notetypes.all()) {
                    var changed = false
                    for (template in notetype.templates) {
                        val question = template.qfmt
                        if (question.contains("{{Tags}}")) {
                            template.qfmt = question.replace("{{Tags}}", "")
                            changed = true
                        }
                        val answer = template.afmt
                        if (answer.contains("{{Tags}}")) {
                            template.afmt = answer.replace("{{Tags}}", "")
                            changed = true
                        }
                    }
                    if (changed) {
                        notetypes.update(notetype)
                        touched++
                    }
                }
                Timber.i("stripped {{Tags}} placeholder from %d note types", touched)
            }
        }

        fun getIntent(
            context: Context,
            filePath: String,
        ): Intent {
            val arguments = Bundle().apply { putString(KEY_FILE_PATH, filePath) }
            return SingleFragmentActivity.getIntent(context, AnkiPackageImporterFragment::class, arguments)
        }
    }
}
