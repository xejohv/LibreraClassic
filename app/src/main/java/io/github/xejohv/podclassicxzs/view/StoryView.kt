package io.github.xejohv.podclassicxzs.view

import android.content.Context
import io.github.xejohv.podclassicxzs.base.Core
import io.github.xejohv.podclassicxzs.service.MediaPresenter
import io.github.xejohv.podclassicxzs.util.Stories
import io.github.xejohv.podclassicxzs.values.Strings
import io.github.xejohv.podclassicxzs.widget.RecyclerListView
import io.github.xejohv.podclassicxzs.widget.RecyclerListView.Item
import java.io.File

/**
 * 故事页：系列书架 →（卷 → 子卷 …）→ 集。
 *
 * 目录有几层就往下走几层，神奇图书馆这种「系列/卷/子卷/集」也能进去。
 * 点任意一集，队列都是整个系列，播完一集自动下一集，整系列播完停下。
 */
object StoryView {

    private const val TIP_NO_CARD = "没找到故事卡"

    fun open(context: Context) {
        Stories.syncNow()
        if (Stories.findRoot() == null) {
            Core.addView(
                ItemListView(
                    context,
                    arrayListOf(Item(TIP_NO_CARD, null, true)),
                    Strings.STORY,
                    null
                )
            )
            return
        }
        Core.addView(SeriesListView(context, Strings.STORY))
    }

    /** 每次回到这一页都重扫一遍卡：换卡、新拷进来的系列不用退出 App */
    private class SeriesListView(context: Context, title: String) :
        ItemListView(context, arrayListOf(), title, null) {
        init {
            Stories.findRoot()?.let { itemList = seriesItems(context, it) }
        }

        override fun onViewResume() {
            Stories.findRoot()?.let { itemList = seriesItems(context, it) }
            super.onViewResume()
        }
    }

    fun seriesItems(context: Context, root: File): ArrayList<Item> {
        val items = ArrayList<Item>()

        // 继续收听：上一次听到的那一集，点一下接着往后连播
        val last = Stories.lastFile()
        if (last != null) {
            val line = Stories.resumeLine()
            items.add(Item(line.ifEmpty { last.nameWithoutExtension }, object : RecyclerListView.OnItemClickListener {
                override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                    val series = Stories.lastSeries() ?: last.parentFile ?: return false
                    return play(context, series, last)
                }
            }, "继续"))
        }

        for (dir in Stories.series(root)) {
            val own = Stories.trackCount(dir)
            val subs = Stories.volumes(dir)
            // 本层就有集（平铺系列）：报集数；只有卷才报卷数
            val right = if (own > 0) "$own 集" else "${subs.size} 卷"
            items.add(Item(Stories.displayName(dir.name), object : RecyclerListView.OnItemClickListener {
                override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                    Core.addView(browse(context, dir, dir, Stories.displayName(dir.name)))
                    return true
                }
            }, right))
        }
        if (items.isEmpty()) {
            items.add(Item(TIP_NO_CARD, null, true))
        }
        return items
    }

    /**
     * 一层一层往下看：本层曲目先列，再列子目录。
     * 封神演义这种「集直接摆在系列目录、旁边只有一个 _花絮」的混合结构，
     * 以前只看到 _花絮 一集，正式集全被藏起来了。
     */
    private fun browse(context: Context, seriesDir: File, dir: File, title: String): ItemListView {
        val items = ArrayList<Item>()
        for (f in Stories.tracks(dir)) {
            items.add(Item(Stories.displayName(f.nameWithoutExtension), object : RecyclerListView.OnItemClickListener {
                override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                    return play(context, seriesDir, f)
                }
            }, true))
        }
        for (sub in Stories.volumes(dir)) {
            val own = Stories.trackCount(sub)
            val childCount = Stories.volumes(sub).size
            val right = if (own > 0) "$own 集" else "$childCount 卷"
            items.add(Item(Stories.displayName(sub.name), object : RecyclerListView.OnItemClickListener {
                override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                    Core.addView(browse(context, seriesDir, sub, Stories.displayName(sub.name)))
                    return true
                }
            }, right))
        }
        if (items.isEmpty()) {
            items.add(Item(Strings.EMPTY, null, true))
        }
        return ItemListView(context, items, title, null)
    }

    private fun play(context: Context, seriesDir: File, file: File): Boolean {
        if (!Stories.playTrack(seriesDir, file)) {
            return false
        }
        Core.addView(MusicPlayerView(context))
        return true
    }

    /** 让「正在播放」这类判断能认出当前曲目是否属于故事库 */
    fun isStoryPlaying(): Boolean {
        val data = MediaPresenter.getCurrent()?.data ?: return false
        val root = Stories.findRoot() ?: return false
        return data.startsWith(root.absolutePath)
    }
}
