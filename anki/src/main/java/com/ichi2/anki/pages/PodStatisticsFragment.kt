// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.anki.pages

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import anki.decks.DeckTreeNode
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.ichi2.anki.CollectionManager.withCol
import com.ichi2.anki.R
import com.ichi2.anki.libanki.sched.Counts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * 原生统计页。
 *
 * 上游的统计页是 WebView 绘制的图表，本机 WebView 70 直接白屏，
 * 这里改成原生只读报表：今日学习量、待学计数、各牌组待学、集合总量。
 */
class PodStatisticsFragment : Fragment(R.layout.fragment_pod_stats) {
    private data class DeckStat(
        val name: String,
        val level: Int,
        val newCount: Int,
        val learnCount: Int,
        val reviewCount: Int,
    )

    private data class StatsData(
        val todayReviewed: Int,
        val todayCorrect: Int,
        val todayMillis: Int,
        val counts: Counts,
        val decks: List<DeckStat>,
        val cards: Int,
        val notes: Int,
    )

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar?.title = getString(R.string.pod_stats_title)
        toolbar?.setNavigationOnClickListener { requireActivity().finish() }

        val container = view.findViewById<LinearLayout>(R.id.pod_stats_content)
        val progress = view.findViewById<CircularProgressIndicator>(R.id.pod_stats_progress)

        viewLifecycleOwner.lifecycleScope.launch {
            val result = runCatching { withContext(Dispatchers.Main) { loadStats() } }
            if (!view.isAttachedToWindow) {
                return@launch
            }
            progress.isVisible = false
            result.fold(
                onSuccess = { render(container, it) },
                onFailure = {
                    Timber.e(it, "failed to load statistics")
                    addSection(container, getString(R.string.pod_stats_failed))
                    addRow(container, it.message ?: it.javaClass.simpleName, null)
                },
            )
        }
    }

    private suspend fun loadStats(): StatsData =
        withCol {
            // sched.dayCutoff 实际是「今天结束、明天切换」的时间点（nextDayAt），
            // 所以要减去一天才是今天 0 点之后的第一条 revlog。
            val cutoff = (sched.dayCutoff - 86_400L) * 1000
            val reviewed = db.queryScalar("SELECT count() FROM revlog WHERE id > ?", cutoff)
            val correct = db.queryScalar("SELECT count() FROM revlog WHERE id > ? AND ease > 1", cutoff)
            val millis = db.queryScalar("SELECT coalesce(sum(time), 0) FROM revlog WHERE id > ?", cutoff)
            val counts = sched.counts()
            val decks = mutableListOf<DeckStat>()
            fun walk(node: DeckTreeNode) {
                if (node.name.isNotBlank()) {
                    decks.add(
                        DeckStat(
                            name = node.name,
                            level = node.level,
                            newCount = node.newCount,
                            learnCount = node.learnCount,
                            reviewCount = node.reviewCount,
                        ),
                    )
                }
                for (child in node.childrenList) {
                    walk(child)
                }
            }
            sched.deckDueTree(topDeckId = null)?.let { walk(it) }
            StatsData(
                todayReviewed = reviewed,
                todayCorrect = correct,
                todayMillis = millis,
                counts = counts,
                decks = decks,
                cards = cardCount(),
                notes = noteCount(),
            )
        }

    private fun render(
        container: LinearLayout,
        data: StatsData,
    ) {
        container.removeAllViews()

        addSection(container, getString(R.string.pod_stats_today))
        addRow(container, getString(R.string.pod_stats_reviewed), getString(R.string.pod_stats_cards_count, data.todayReviewed))
        addRow(container, getString(R.string.pod_stats_time), formatDuration(data.todayMillis))
        val accuracy = if (data.todayReviewed == 0) "—" else "${data.todayCorrect * 100 / data.todayReviewed}%"
        addRow(container, getString(R.string.pod_stats_accuracy), accuracy)

        addSection(container, getString(R.string.pod_stats_due_current))
        addRow(container, getString(R.string.pod_stats_new), "${data.counts.new}")
        addRow(container, getString(R.string.pod_stats_learning), "${data.counts.lrn}")
        addRow(container, getString(R.string.pod_stats_review), "${data.counts.rev}")

        addSection(container, getString(R.string.pod_stats_by_deck))
        if (data.decks.isEmpty()) {
            addRow(container, getString(R.string.pod_stats_no_deck), null)
        } else {
            for (deck in data.decks) {
                val label = "　".repeat((deck.level - 1).coerceAtLeast(0)) + deck.name
                val due = getString(R.string.pod_stats_due_line, deck.newCount, deck.learnCount, deck.reviewCount)
                addRow(container, label, due)
            }
        }

        addSection(container, getString(R.string.pod_stats_total))
        addRow(container, getString(R.string.pod_stats_cards), "${data.cards}")
        addRow(container, getString(R.string.pod_stats_notes), "${data.notes}")
        addRow(container, getString(R.string.pod_stats_decks), "${data.decks.size}")
    }

    private fun formatDuration(millis: Int): String {
        if (millis <= 0) {
            return getString(R.string.pod_stats_duration_zero)
        }
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return if (minutes <= 0) {
            getString(R.string.pod_stats_duration_sec, seconds)
        } else {
            getString(R.string.pod_stats_duration_min_sec, minutes, seconds)
        }
    }

    private fun addSection(
        container: LinearLayout,
        title: String,
    ) {
        val context = container.context
        val header = TextView(context).apply {
            text = title
            textSize = 13f
            letterSpacing = 0.06f
            setPadding(dp(20), dp(18), dp(20), dp(6))
            setTextColor(0xFF6B6539.toInt())
            setTypeface(typeface, Typeface.BOLD)
        }
        container.addView(header)
    }

    private fun addRow(
        container: LinearLayout,
        label: String,
        value: String?,
    ) {
        val context = container.context
        val row =
            LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(20), dp(14), dp(20), dp(14))
            }

        val nameView = TextView(context).apply {
            text = label
            textSize = 17f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setTextColor(0xFF111111.toInt())
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        row.addView(nameView)

        if (value != null) {
            val valueView = TextView(context).apply {
                text = value
                textSize = 16f
                gravity = Gravity.END
                setTextColor(0xFF6B6539.toInt())
            }
            row.addView(valueView)
        }

        container.addView(row)

        val divider = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
            setBackgroundColor(0x1F000000)
        }
        val dividerWrapper = LinearLayout(context).apply {
            setPadding(dp(20), 0, dp(20), 0)
        }
        dividerWrapper.addView(divider)
        container.addView(dividerWrapper)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
