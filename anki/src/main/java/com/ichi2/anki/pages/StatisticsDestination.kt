// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.anki.pages

import android.content.Context
import android.content.Intent
import com.ichi2.anki.SingleFragmentActivity
import com.ichi2.anki.common.destinations.StatisticsDestination

/**
 * Builds the [Intent] that opens the statistics screen.
 *
 * PodClassic：上游的 [Statistics] 是 WebView 图表页，本机 WebView 70 会白屏，
 * 因此改为原生报表页 [PodStatisticsFragment]。
 */
fun StatisticsDestination.toIntent(context: Context): Intent = SingleFragmentActivity.getIntent(context, fragmentClass = PodStatisticsFragment::class)
