package com.furuarc.ui.textedit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.setValue
import com.furuarc.core.common.Json
import com.furuarc.core.common.JsonTree
import com.furuarc.core.text.TxtDoc
import com.furuarc.jobs.MediaItem

/** The currently open JSON document: tree (root), current path, and undo/redo history based on text copies. */
internal class JsonDoc(val item: MediaItem, val created: Boolean, bytes0: ByteArray, loaded0: TxtDoc.Loaded, root0: Any?, valid0: Boolean, val serial: Int) {
    var bytes by mutableStateOf(bytes0)
    var loaded by mutableStateOf(loaded0)
    var root by mutableStateOf<Any?>(root0, referentialEqualityPolicy())
    var valid by mutableStateOf(valid0)
    var rev by mutableStateOf(0)
    var path by mutableStateOf<List<Any>>(emptyList())
    /** true while the tree is unchanged: the original text (original formatting) is used for the Text view and saving. */
    var pristine = true
    val memo = SaveMemo()
    val fmt = DocFormat()
    var outName by mutableStateOf(item.name)

    private val undoS = ArrayList<String>()
    private val redoS = ArrayList<String>()
    private var chars = 0L

    fun pushUndo() {
        if (!valid) return
        val s = Json.write(root, false)
        undoS.add(s); chars += s.length
        while ((undoS.size > 40 || chars > 24_000_000L) && undoS.size > 1) chars -= undoS.removeAt(0).length
        redoS.clear()
    }

    private fun fixPath() {
        while (path.isNotEmpty() && (!JsonTree.exists(root, path) || !JsonTree.isContainer(JsonTree.get(root, path)))) path = path.dropLast(1)
    }

    fun undo(): Boolean {
        if (undoS.isEmpty()) return false
        redoS.add(Json.write(root, false))
        val s = undoS.removeAt(undoS.size - 1)
        chars -= s.length
        root = Json.parse(s); rev++; pristine = false; fixPath()
        return true
    }

    fun redo(): Boolean {
        if (redoS.isEmpty()) return false
        undoS.add(Json.write(root, false))
        root = Json.parse(redoS.removeAt(redoS.size - 1)); rev++; pristine = false; fixPath()
        return true
    }
}
