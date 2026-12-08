package com.furuarc.ui.media

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.furuarc.core.media.AudioEngine
import com.furuarc.core.media.MItem
import com.furuarc.core.media.MList
import com.furuarc.core.media.MediaLib
import com.furuarc.core.media.MediaPrefs
import com.furuarc.engine.Engine
import com.furuarc.i18n.PlayerStr
import com.furuarc.i18n.playerStr
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.MenuCard
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.theme.LocalLang

/**
 * Lists of the Media Player screens (kept while the app is open) and the hand-off used by "Open with" and Game Assets.
 * Kinds: 1 = images (the gallery list), 2 = audio (the queue), 3 = video (the queue).
 */
object PlayerHub {
    var image by mutableStateOf<List<MItem>>(emptyList())
    var audio by mutableStateOf<List<MItem>>(emptyList())
    var video by mutableStateOf<List<MItem>>(emptyList())
    var label by mutableStateOf<Map<Int, String>>(emptyMap())
    val tree = HashMap<Int, Uri>()

    /** Index of the video shown in the Player tab (-1 = none). */
    var videoIndex by mutableStateOf(-1)
    var videoFull by mutableStateOf(false)
    /** Position (ms) the next video start resumes from (used when the video view is rebuilt, e.g. fullscreen). */
    var videoResume = 0
    /** true = the next prepared video starts playing (chosen by the user / next video); false = stay paused (re-entering the screen). */
    var videoWant = false
    /** Key of the video that must continue from [sessionPos] when it is prepared again (screen re-entered, app reopened). */
    var videoRestore: String? = null
    /** Last known position (ms) of videos played while the app is open. */
    val sessionPos = HashMap<String, Int>()

    /** Selected tab per kind, kept while the app is open. */
    val tab = HashMap<Int, Int>()

    /** (kind, index) opened automatically by the list screen of that kind; set by "Open with", Game Assets etc. */
    var autoOpen by mutableStateOf<Pair<Int, Int>?>(null)

    /** Set by MainActivity: switches to the Media Player screen of a kind (1 image, 2 audio, 3 video). */
    var navigate: ((Int) -> Unit)? = null

    /** Set by MainActivity: opens a file in File Inspection. */
    var openInspect: ((Uri) -> Unit)? = null

    private var inited = false

    fun init(ctx: android.content.Context) {
        if (inited) return
        inited = true
        MediaPrefs.init(ctx)
        MediaLib.init(ctx)
        if (MediaPrefs.restoreQueue) {
            for (k in 1..3) {
                if (items(k).isNotEmpty()) continue
                val (l, lb) = MediaLib.loadQueue(k)
                if (l.isNotEmpty()) setRaw(k, l, lb)
            }
            restoreLast()
        }
    }

    /** After a settings import: reload gallery, queues and last played from the stored data. */
    fun reloadFromStore() {
        init(Engine.app)
        for (k in 1..3) {
            val (l, lb) = MediaLib.loadQueue(k)
            if (k == 2) AudioEngine.stop()
            if (k == 3) videoIndex = -1
            setRaw(k, l, lb)
        }
        if (MediaPrefs.restoreQueue) restoreLast()
    }

    private fun restoreLast() {
        run {
            // bring back the last played audio / video (paused, at its last position)
            val ak = MediaPrefs.lastKey(2)
            if (ak != null && AudioEngine.current == null) {
                val i = audio.indexOfFirst { it.key == ak }
                if (i >= 0) AudioEngine.restore(audio, i, MediaPrefs.lastPos(2))
            }
            val vk = MediaPrefs.lastKey(3)
            if (vk != null && videoIndex < 0) {
                val i = video.indexOfFirst { it.key == vk }
                if (i >= 0) { videoIndex = i; sessionPos[vk] = MediaPrefs.lastPos(3); videoRestore = vk }
            }
        }
    }

    fun items(kind: Int): List<MItem> = when (kind) { 1 -> image; 2 -> audio; else -> video }

    private fun setRaw(kind: Int, list: List<MItem>, text: String) {
        when (kind) { 1 -> image = list; 2 -> audio = list; else -> video = list }
        label = label + (kind to text)
    }

    /** Replaces the list of a kind (a folder, playlist ...). */
    fun set(kind: Int, list: List<MItem>, text: String) {
        init(Engine.app)
        stash.remove(kind)
        if (kind == 2) AudioEngine.stop()
        setRaw(kind, list, text)
        if (kind == 3) videoIndex = -1
        MediaLib.saveQueue(kind, list, text)
    }

    /** "Muat" (replace) or "Tambahkan" (append, without duplicates) a folder / playlist / collection to the gallery or queue. */
    fun apply(kind: Int, list: List<MItem>, text: String, add: Boolean) {
        init(Engine.app)
        val cur = items(kind)
        if (!add || cur.isEmpty()) { set(kind, list, text); return }
        val have = cur.map { it.key }.toHashSet()
        update(kind, cur + list.filter { have.add(it.key) })
    }

    /** Replaces the list after reordering / removing / adding, keeping the playing item. */
    fun update(kind: Int, list: List<MItem>) {
        val old = items(kind)
        if (list.isEmpty()) {
            // an empty queue also empties the player
            if (kind == 2) AudioEngine.stop()
            if (kind == 3) videoIndex = -1
        }
        when (kind) {
            2 -> {
                val same = AudioEngine.queue === old
                setRaw(kind, list, label[kind] ?: "")
                if (same) AudioEngine.updateQueue(list)
            }
            3 -> {
                val key = old.getOrNull(videoIndex)?.key
                setRaw(kind, list, label[kind] ?: "")
                videoIndex = if (key == null) -1 else list.indexOfFirst { it.key == key }
            }
            else -> setRaw(kind, list, label[kind] ?: "")
        }
        if (!isTemp(kind)) MediaLib.saveQueue(kind, list, label[kind] ?: "")
    }

    // ---- temporary lists ("Open with…", Game Assets): the stored gallery / queue is stashed and restored afterwards
    private class Stash(val items: List<MItem>, val label: String, val videoIndex: Int)
    private val stash = HashMap<Int, Stash>()

    fun isTemp(kind: Int): Boolean = stash.containsKey(kind)

    /** Shows [list] temporarily: nothing is saved, and the previous list comes back with [endTemp]. */
    fun openTemp(kind: Int, list: List<MItem>) {
        init(Engine.app)
        if (!stash.containsKey(kind)) stash[kind] = Stash(items(kind), label[kind] ?: "", videoIndex)
        if (kind == 2) AudioEngine.stop()
        setRaw(kind, list, "")
        if (kind == 3) videoIndex = -1
        tree.remove(kind)
        tab[kind] = 0
        autoOpen = kind to 0
    }

    /** Restores the list that was replaced by [openTemp] (does nothing when the list is not temporary). */
    fun endTemp(kind: Int) {
        val st = stash.remove(kind) ?: return
        setRaw(kind, st.items, st.label)
        if (kind == 3) videoIndex = -1
    }

    /** Puts one item temporarily into the list of its kind and asks the list screen to open it. */
    fun openSingle(kind: Int, item: MItem, text: String) = openTemp(kind, listOf(item))
}

fun itemOfUri(ctx: android.content.Context, uri: Uri): MItem {
    var name = ""
    var size = 0L
    try {
        ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                name = c.getString(0) ?: ""
                size = if (c.isNull(1)) 0L else c.getLong(1)
            }
        }
    } catch (e: Exception) { }
    if (name.isEmpty()) name = uri.lastPathSegment?.substringAfterLast('/') ?: "file"
    return MItem(name, uri, null, size)
}

internal fun sizeText(b: Long): String = when {
    b >= 1048576L -> "%.1f MB".format(b / 1048576.0)
    b >= 1024L -> "%.0f KB".format(b / 1024.0)
    else -> "$b B"
}

internal fun toastMsg(ctx: android.content.Context, msg: String) {
    try { Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show() } catch (e: Exception) { }
}

internal fun listTitle(pl: PlayerStr, l: MList): String = if (l.id == MediaLib.FAV) pl.favorites else l.name

// ------------------------------------------------------------------ menu

@Composable
fun PlayerMenuScreen(onImage: () -> Unit, onAudio: () -> Unit, onVideo: () -> Unit, onSettings: () -> Unit, onBack: () -> Unit) {
    val pl = playerStr(LocalLang.current)
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(pl.menuTitle, onBack)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(ScreenGap)) {
            MenuCard(AppIcons.Image, pl.imageTitle, pl.imageSub, onImage)
            MenuCard(AppIcons.MusicNote, pl.audioTitle, pl.audioSub, onAudio)
            MenuCard(AppIcons.Videocam, pl.videoTitle, pl.videoSub, onVideo)
            MenuCard(AppIcons.Gear, pl.settingsTitle, pl.settingsSub, onSettings)
        }
    }
}

// ------------------------------------------------------------------ shared small pieces
