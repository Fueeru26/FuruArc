package com.furuarc.core.common

/** 1536 -> "1.5 KB" */
fun formatBytes(b: Long): String {
    if (b < 1024) return "$b B"
    val units = arrayOf("KB", "MB", "GB", "TB")
    var v = b.toDouble()
    var i = -1
    while (v >= 1024 && i < units.size - 1) {
        v /= 1024
        i++
    }
    return "%.1f %s".format(v, units[i])
}

/** 75 -> "01:15", 3700 -> "1:01:40" */
fun formatDuration(sec: Long): String {
    val s = if (sec < 0) 0L else sec
    val h = s / 3600
    val m = (s % 3600) / 60
    val ss = s % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, ss) else "%02d:%02d".format(m, ss)
}

/** 1536 -> "1.5 KB", 5 MB -> "5.00 MB", 3 GB -> "3.00 GB" (file sizes in tool screens). */
fun formatFileSize(b: Long): String = when {
    b >= 1L shl 30 -> String.format("%.2f GB", b / 1073741824.0)
    b >= 1L shl 20 -> String.format("%.2f MB", b / 1048576.0)
    b >= 1L shl 10 -> String.format("%.1f KB", b / 1024.0)
    else -> "$b B"
}

/** Bytes -> lowercase hex, "0aff" */
fun toHex(b: ByteArray): String {
    val d = "0123456789abcdef"
    val sb = StringBuilder(b.size * 2)
    for (x in b) {
        val v = x.toInt() and 0xFF
        sb.append(d[v shr 4]).append(d[v and 15])
    }
    return sb.toString()
}

/** Hex pairs -> bytes ("0aff" -> [10, -1]); the caller guarantees an even length of hex digits. */
fun fromHex(s: String): ByteArray = ByteArray(s.length / 2) { s.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
