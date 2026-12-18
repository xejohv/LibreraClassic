package io.github.xejohv.podclassicxzs.util

import io.github.xejohv.podclassicxzs.bean.Music
import io.github.xejohv.podclassicxzs.service.MediaPresenter
import io.github.xejohv.podclassicxzs.storage.SPManager
import java.io.File
import java.util.Locale

/**
 * 故事库：直接从 TF 卡（或内置存储）读目录，不经过 MediaStore。
 *
 * 目录里放了 .nomedia，系统媒体库不会把这几千集当成"专辑 / 表演者"扫进音乐，
 * 音乐页永远是歌，故事页永远是故事。
 *
 * 约定结构（整理脚本按这个写）：
 *   Stories/凯叔讲故事/001 封神演义/001 狐狸间谍.mp3
 *   Stories/凯叔讲故事/018 口袋神探/01 口袋神探1/001 第1集 密室包子失窃案.mp3
 * 没有二级目录的系列（封神演义这种平铺）也照样能读。
 */
object Stories {

    private const val SP_LAST_FILE = "story_last_file"
    private const val SP_LAST_SERIES = "story_last_series"
    private const val SP_LAST_TITLE = "story_last_title"

    /** 库目录候选：整理后的标准位置优先，其次是直接摆在卡根的老结构 */
    private val LIB_NAMES = arrayOf("凯叔讲故事", "故事")
    private val NUMBERED = Regex("^\\d{1,4}[.、_\\-－ ]")

    @Volatile
    private var cachedRoot: File? = null

    /** 找故事库根目录；找不到返回 null（卡没插、卡换了都能落到这里） */
    fun findRoot(): File? {
        cachedRoot?.let { if (it.isDirectory) return it }
        for (mount in mountPoints()) {
            for (name in LIB_NAMES) {
                val nested = File(mount, "Stories/$name")
                if (nested.isDirectory) {
                    cachedRoot = nested
                    return nested
                }
                val loose = File(mount, name)
                if (loose.isDirectory) {
                    cachedRoot = loose
                    return loose
                }
            }
            val stories = File(mount, "Stories")
            if (stories.isDirectory) {
                cachedRoot = stories
                return stories
            }
            // 兜底：系列目录直接摊在卡根（没整理过、或者用户自己拷进去的）
            if (looksLikeLibrary(mount)) {
                cachedRoot = mount
                return mount
            }
        }
        cachedRoot = null
        return null
    }

    /** 一级目录里有 3 个以上"编号 + 名字"的目录且里面有音频，就当这是故事库 */
    private fun looksLikeLibrary(dir: File): Boolean {
        var hit = 0
        for (f in dir.listFiles() ?: return false) {
            if (!f.isDirectory || f.name.startsWith(".")) continue
            if (!NUMBERED.containsMatchIn(f.name)) continue
            if (hasAudio(f)) {
                hit++
                if (hit >= 3) return true
            }
        }
        return false
    }

    private fun hasAudio(dir: File): Boolean {
        for (f in dir.listFiles() ?: return false) {
            if (f.isFile && FileUtil.isAudio(f)) return true
            if (f.isDirectory && !f.name.startsWith(".") && hasAudio(f)) return true
        }
        return false
    }

    /** 挂载点：先可移动卡（/storage/XXXX-XXXX），再内置存储 */
    private fun mountPoints(): List<File> {
        val out = ArrayList<File>(4)
        val storage = File("/storage")
        storage.listFiles()?.forEach { f ->
            val name = f.name
            if (name == "emulated" || name == "self" || name.startsWith(".")) return@forEach
            if (f.isDirectory) out.add(f)
        }
        val internal = android.os.Environment.getExternalStorageDirectory()
        if (internal != null && out.none { it.absolutePath == internal.absolutePath }) {
            out.add(internal)
        }
        return out
    }

    /** 系列：故事库下的一级目录（系统目录不算，卡根当库时会看到它们） */
    fun series(root: File? = findRoot()): List<File> {
        val dir = root ?: return emptyList()
        val names = dir.list() ?: return emptyList()
        // 只看名字判断是不是音频文件，避免对上万个文件逐个 stat（exFAT 上那样会卡好几秒）
        return names
            .filter { !isSystemDir(it) && !looksAudio(it) }
            .map { File(dir, it) }
            .filter { it.isDirectory }
            .sortedWith(compareBy({ underScoreLast(it.name) }, { it.name }))
    }

    /** 只按扩展名判断，不碰磁盘 */
    private fun looksAudio(name: String): Boolean {
        val n = name.lowercase()
        return n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".m4b") || n.endsWith(".aac") ||
                n.endsWith(".flac") || n.endsWith(".wav") || n.endsWith(".ogg") || n.endsWith(".opus") ||
                n.endsWith(".wma") || n.endsWith(".ape") || n.endsWith(".mpc") || n.endsWith(".wv")
    }

    private fun isSystemDir(name: String): Boolean {
        if (name.startsWith(".")) return true
        return name == "Android" || name == "System Volume Information" || name == "LOST.DIR" ||
                name == "Music" || name == "Download" || name == "DCIM" || name == "Pictures"
    }

    /** 卷：系列下的子目录（没有就是平铺系列） */
    fun volumes(dir: File): List<File> {
        val names = dir.list() ?: return emptyList()
        return names
            .filter { !it.startsWith(".") && !looksAudio(it) }
            .map { File(dir, it) }
            .filter { it.isDirectory }
            .sortedWith(compareBy({ underScoreLast(it.name) }, { it.name }))
    }

    /** 某一层里的曲目（只看本层，不进子目录） */
    fun tracks(dir: File): List<File> {
        val names = dir.list() ?: return emptyList()
        return names
            .filter { !it.startsWith(".") && looksAudio(it) }
            .sorted()
            .map { File(dir, it) }
    }

    /** 整系列的全部曲目，按「卷目录名 / 文件名」的自然顺序，用于跨卷连播 */
    fun allTracks(seriesDir: File): List<File> {
        val out = ArrayList<File>()
        collect(seriesDir, out)
        out.sortBy { it.absolutePath }
        return out
    }

    private fun collect(dir: File, out: ArrayList<File>) {
        val names = dir.list() ?: return
        for (name in names) {
            if (name.startsWith(".")) continue
            val f = File(dir, name)
            if (looksAudio(name)) {
                out.add(f)
            } else if (f.isDirectory) {
                collect(f, out)
            }
        }
    }

    fun trackCount(dir: File): Int = dir.list()?.count { !it.startsWith(".") && looksAudio(it) } ?: 0

    /** 卡上总集数（系列卡片上给个量级） */
    fun totalCount(root: File? = findRoot()): Int {
        var n = 0
        for (s in series(root)) n += allTracks(s).size
        return n
    }

    /**
     * 显示用名字：去掉「001 」「002.」「003_」这类排序前缀，保留「第N集」这种正片编号。
     */
    fun displayName(raw: String): String {
        var s = raw.trim()
        s = s.replace(Regex("^_+"), "")   // _花絮 → 花絮
        s = s.replace(Regex("^\\d{1,4}\\s*[.、_\\-－]\\s*"), "")
        s = s.replace(Regex("^\\d{1,4}\\s+"), "")
        return s.trim().ifEmpty { raw.trim() }
    }

    private fun underScoreLast(name: String): Int = if (name.startsWith("_")) 1 else 0

    fun toMusic(file: File, seriesName: String): Music {
        return Music(
            displayName(file.nameWithoutExtension),
            null,
            seriesName,
            seriesName,
            null,
            0L,
            file.absolutePath,
            null
        )
    }

    /**
     * 播放某一集：队列是整系列（跨卷），播到最后一集停下。
     * 故事不写进音乐的收藏/播放列表，只是借同一个播放器。
     */
    fun playTrack(seriesDir: File, file: File): Boolean {
        val all = allTracks(seriesDir)
        if (all.isEmpty()) return false
        val list = ArrayList<Music>(all.size)
        var index = 0
        var found = false
        all.forEachIndexed { i, f ->
            list.add(toMusic(f, displayName(seriesDir.name)))
            if (!found && f.absolutePath == file.absolutePath) {
                index = i
                found = true
            }
        }
        MediaPresenter.setPlayMode(io.github.xejohv.podclassicxzs.media.PlayMode.ORDER)
        MediaPresenter.setPlaylist(list, index)
        MediaPresenter.setStopAtEnd(true)
        MediaPresenter.play()
        remember(file, seriesDir)
        return true
    }

    /**
     * 「继续收听」以正在播的那一集为准：用户用上一曲/下一曲翻过集数，
     * 或者自动连播往后走了，回到故事页也能接着最后一集。
     */
    fun syncNow() {
        val path = MediaPresenter.getCurrent()?.data ?: return
        rememberIfInLibrary(path)
    }

    fun rememberIfInLibrary(path: String) {
        val root = findRoot() ?: return
        if (!path.startsWith(root.absolutePath)) return
        val f = File(path)
        if (!f.isFile) return
        val series = seriesOf(f) ?: return
        remember(f, series)
    }

    /** 由某一集反推它属于哪个系列目录（库根的直接子目录） */
    private fun seriesOf(file: File): File? {
        val root = findRoot() ?: return null
        var p = file.parentFile
        while (p != null && p.absolutePath != root.absolutePath) {
            if (p.parentFile?.absolutePath == root.absolutePath) return p
            p = p.parentFile
        }
        return null
    }

    fun remember(file: File, seriesDir: File) {        SPManager.setString(SP_LAST_FILE, file.absolutePath)
        SPManager.setString(SP_LAST_SERIES, seriesDir.absolutePath)
        SPManager.setString(SP_LAST_TITLE, displayName(file.nameWithoutExtension))
    }

    fun lastFile(): File? {
        val path = SPManager.getString(SP_LAST_FILE) ?: return null
        val f = File(path)
        return if (f.isFile) f else null
    }

    fun lastSeries(): File? {
        val path = SPManager.getString(SP_LAST_SERIES) ?: return null
        val f = File(path)
        return if (f.isDirectory) f else null
    }

    fun lastTitle(): String = SPManager.getString(SP_LAST_TITLE) ?: ""

    fun lastSeriesName(): String = lastSeries()?.let { displayName(it.name) } ?: ""

    /** 列表里「继续收听」那一行：只放集名，右边已有「继续」标签，系列名太长会被截断 */
    fun resumeLine(): String = lastTitle()
}
