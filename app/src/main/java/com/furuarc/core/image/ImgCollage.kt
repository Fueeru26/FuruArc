package com.furuarc.core.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import kotlin.math.max

/** Builds a collage project: every photo is an image layer, cropped to its cell with a layer mask. */
object ImgCollage {
    const val SIDE = 2048

    /** Cells of the templates as fractions (left, top, right, bottom). */
    private val CELLS: List<List<FloatArray>> = listOf(
        listOf(floatArrayOf(0f, 0f, 0.5f, 1f), floatArrayOf(0.5f, 0f, 1f, 1f)),
        listOf(floatArrayOf(0f, 0f, 1f, 0.5f), floatArrayOf(0f, 0.5f, 1f, 1f)),
        listOf(floatArrayOf(0f, 0f, 0.5f, 0.5f), floatArrayOf(0.5f, 0f, 1f, 0.5f), floatArrayOf(0f, 0.5f, 0.5f, 1f), floatArrayOf(0.5f, 0.5f, 1f, 1f)),
        listOf(floatArrayOf(0f, 0f, 1f, 0.6f), floatArrayOf(0f, 0.6f, 0.5f, 1f), floatArrayOf(0.5f, 0.6f, 1f, 1f)),
    )

    fun cellCount(template: Int) = CELLS[template.coerceIn(0, CELLS.size - 1)].size

    /** [spacing] in 0..1 of the canvas side / 10. */
    fun build(ctx: Context, uris: List<Uri>, template: Int, spacing: Float, bg: Int, name: String, layerName: String): Doc? {
        val cells = CELLS[template.coerceIn(0, CELLS.size - 1)]
        val doc = Doc(SIDE, SIDE)
        doc.bg = bg; doc.name = name
        val gap = SIDE * 0.1f * spacing
        var n = 0
        for ((i, u) in uris.withIndex()) {
            if (i >= cells.size) break
            val b = ImgStore.decode(ctx, u, SIDE) ?: continue
            val c = cells[i]
            val x0 = c[0] * SIDE + (if (c[0] == 0f) gap else gap / 2f); val y0 = c[1] * SIDE + (if (c[1] == 0f) gap else gap / 2f)
            val x1 = c[2] * SIDE - (if (c[2] == 1f) gap else gap / 2f); val y1 = c[3] * SIDE - (if (c[3] == 1f) gap else gap / 2f)
            val cw = max(1f, x1 - x0); val ch = max(1f, y1 - y0)
            val f = max(cw / b.width, ch / b.height)
            val l = doc.addBitmap(LKind.IMAGE, b, "$layerName ${++n}")
            l.sx = f; l.sy = f
            l.cx = (x0 + x1) / 2f; l.cy = (y0 + y1) / 2f
            val m = Bitmap.createBitmap(b.width, b.height, Bitmap.Config.ALPHA_8)
            val lw = cw / f; val lh = ch / f
            val p = Paint(); p.color = 0xFF000000.toInt()
            Canvas(m).drawRect(RectF(b.width / 2f - lw / 2f, b.height / 2f - lh / 2f, b.width / 2f + lw / 2f, b.height / 2f + lh / 2f), p)
            l.mask = m
        }
        if (n == 0) return null
        doc.resetHistory("collage")
        return doc
    }
}
