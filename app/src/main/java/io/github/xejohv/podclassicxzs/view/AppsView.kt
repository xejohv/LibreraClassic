package io.github.xejohv.podclassicxzs.view

import android.content.Context
import io.github.xejohv.podclassicxzs.R
import io.github.xejohv.podclassicxzs.base.Core
import io.github.xejohv.podclassicxzs.bean.App
import io.github.xejohv.podclassicxzs.gestures.GestureService
import io.github.xejohv.podclassicxzs.game.BreakoutGame
import io.github.xejohv.podclassicxzs.game.MinesweeperGame
import io.github.xejohv.podclassicxzs.game.ShooterGame
import io.github.xejohv.podclassicxzs.game.SnakeGame
import io.github.xejohv.podclassicxzs.game.SudokuGame
import io.github.xejohv.podclassicxzs.game.TetrisGame
import io.github.xejohv.podclassicxzs.storage.AppTable
import io.github.xejohv.podclassicxzs.util.ReaderBridge
import io.github.xejohv.podclassicxzs.values.Strings
import io.github.xejohv.podclassicxzs.values.Values
import io.github.xejohv.podclassicxzs.widget.RecyclerListView

class AppsView(context: Context) : ItemListView(
    context,
    arrayListOf(),
    Strings.EXTRA_APPLICATION,
    null
) {

    init {
        this.defaultOnItemClickListener = object : OnItemClickListener {
            override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                val app = listView.getItem(index).extra as? App
                if (app != null) {
                    context.startActivity(app.intent)
                    return true
                }
                return false
            }

            override fun onItemLongClick(index: Int, listView: RecyclerListView): Boolean {
                val app = listView.getItem(index).extra as? App
                if (app != null) {
                    AppTable.favourite.remove(app)
                    onViewAdd()
                    return true
                }
                return false
            }
        }
    }

    // 游戏二级菜单（俄罗斯方块 / 贪吃蛇 / 飞机大战）
    private val gameItem = Item(Strings.GAME, object : OnItemClickListener {
        override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
            val itemList = arrayListOf(
                Item("俄罗斯方块", object : OnItemClickListener {
                    override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                        Core.addView(TetrisGame(context))
                        return true
                    }
                }, true),
                Item("贪吃蛇", object : OnItemClickListener {
                    override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                        Core.addView(SnakeGame(context))
                        return true
                    }
                }, true),
                Item("飞机大战", object : OnItemClickListener {
                    override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                        Core.addView(ShooterGame(context))
                        return true
                    }
                }, true),
                Item("打砖块", object : OnItemClickListener {
                    override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                        Core.addView(BreakoutGame(context))
                        return true
                    }
                }, true),
                Item("数独", object : OnItemClickListener {
                    override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                        Core.addView(SudokuGame(context))
                        return true
                    }
                }, true),
                Item("扫雷", object : OnItemClickListener {
                    override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
                        Core.addView(MinesweeperGame(context))
                        return true
                    }
                }, true)
            )
            Core.addView(ItemListView(context, itemList, Strings.GAME, null))
            return true
        }
    }, true)

    // 录音（语音备忘录）：iPod Classic 的基础能力，放在附加程序里
    private val recordItem = Item(Strings.RECORD, object : OnItemClickListener {
        override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
            Core.addView(RecordView(context))
            return true
        }
    }, true)

    // 阅读：拉起独立进程的 Librera Classic；阅读器缺失时只提示，不影响桌面与播放
    private val readerItem = Item(Strings.BOOKS, object : OnItemClickListener {
        override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
            // 有书在后台就回到原书原页码，没有才进书库
            if (!ReaderBridge.resumeOrOpen(context)) {
                android.widget.Toast.makeText(context, "阅读器启动失败", android.widget.Toast.LENGTH_SHORT).show()
            }
            return true
        }
    }, true)

    // 背诵：拉起独立进程的 AnkiDroid，和阅读一样只发 Intent，桌面不加载题库代码
    private val ankiItem = Item(context.getString(R.string.anki_entry), object : OnItemClickListener {
        override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
            if (!io.github.xejohv.podclassicxzs.util.AnkiBridge.open(context)) {
                android.widget.Toast.makeText(context, context.getString(R.string.anki_entry_failed), android.widget.Toast.LENGTH_SHORT).show()
            }
            return true
        }
    }, true)

    // 机身配色入口：四色严格按官方发布颜色命名
    private val themeItem = Item(Strings.THEME, object : OnItemClickListener {
        override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
            Core.addView(ThemeView(context))
            return true
        }
    }, true)

    // 相机：直接拉起索尼原厂相机，界面、功能都用系统的；
    // 因为这台机器的导航栏被整体拿掉了，进外部 App 以后没有返回入口，
    // 所以同时盖一条自己的控制条（← 返回 / iPod），回本应用时由 onResume 收掉
    private val cameraItem = Item(Strings.CAMERA, object : OnItemClickListener {
        override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
            try {
                val intent = android.content.Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                // 按用户要求贴到屏幕最下沿：原厂相机快门中心在它上方，不会挡住拍照
                GestureService.showExitBar(false)
            } catch (e: Exception) {
                // 兜底：没有系统相机时退回内置相机
                Core.addView(CameraView(context))
            }
            return true
        }
    }, true)

    // 文件浏览器：侧栏腾给「故事」以后收在这里，临时看 txt、视频、图片还能用
    private val fileItem = Item(Strings.FILE, object : OnItemClickListener {
        override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
            Core.addView(FileView(context, mediaRoots(), Strings.FILE))
            return true
        }
    }, true)

    // 蓝牙设置入口（单实例，重复进页也不会重复添加）
    private val btItem = Item(Strings.BLUETOOTH, object : OnItemClickListener {
        override fun onItemClick(index: Int, listView: RecyclerListView): Boolean {
            Core.addView(BluetoothView(context))
            return true
        }
    }, true)

    init {
        // 属性都初始化完之后，页面一创建就把行填好，不完全依赖 onViewAdd 的时序
        buildRows()
    }

    override fun onViewAdd() {
        buildRows()
    }

    private fun buildRows() {
        // 整页重建，保证顺序稳定、不会因为反复进出而堆叠重复行
        val rows = arrayListOf<Item>()
        rows.add(gameItem)
        rows.add(recordItem)
        // 按规格装入口：纯音乐版没有阅读器，音乐+背诵版没有阅读器，其余同理，
        // 缺哪个模块就不摆哪一行，点了也不会出现"启动失败"
        if (io.github.xejohv.podclassicxzs.BuildConfig.HAS_READER) {
            rows.add(readerItem)
        }
        if (io.github.xejohv.podclassicxzs.BuildConfig.HAS_ANKI) {
            rows.add(ankiItem)
        }
        rows.add(cameraItem)

        // 「所有程序」这一级去掉，程序直接摆在二级菜单里
        if (Values.LAUNCHER) {
            try {
                for (app in appList()) {
                    rows.add(Item(app.name, null, true).apply {
                        extra = app
                    })
                }
            } catch (e: Exception) {
                android.util.Log.e("AppsView", "appList failed", e)
            }
        }

        rows.add(btItem)
        rows.add(themeItem)
        rows.add(fileItem)
        itemList = rows
    }

    /** 文件浏览器要看的两个地方：内置 Music 与 SD 卡根，合并成一张列表 */
    private fun mediaRoots(): List<java.io.File> {
        val out = ArrayList<java.io.File>(2)
        val internalMusic = java.io.File(android.os.Environment.getExternalStorageDirectory(), "Music")
        if (!internalMusic.exists()) {
            internalMusic.mkdirs()
        }
        out.add(internalMusic)
        try {
            io.github.xejohv.podclassicxzs.util.FileUtil.getSDCardPath()?.let { path ->
                val sd = java.io.File(path)
                if (sd.isDirectory) {
                    val sdMusic = java.io.File(sd, "Music")
                    out.add(if (sdMusic.isDirectory) sdMusic else sd)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("AppsView", "sd card path failed", e)
        }
        return out
    }

    // 收藏里挑出来的常用程序（相机已改为内嵌页面，不再列系统相机）
    private fun appList(): ArrayList<App> {
        val result = arrayListOf<App>()
        val seen = HashSet<String>()
        for (app in AppTable.favourite.list) {
            if (app.packageName == "com.android.documentsui") {
                continue
            }
            if (seen.add(app.packageName)) {
                result.add(app)
            }
        }
        return result
    }

    override fun getTitle(): String {
        return Strings.EXTRA_APPLICATION
    }
}
