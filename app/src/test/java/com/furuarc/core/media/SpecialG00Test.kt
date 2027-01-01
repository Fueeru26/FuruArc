package com.furuarc.core.media

import com.furuarc.core.image.G00Image
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class SpecialG00Test {
    private fun img(w: Int, h: Int, f: (Int, Int) -> Int): RgbaImage {
        val d = ByteArray(w * h * 4)
        for (y in 0 until h) for (x in 0 until w) {
            val c = f(x, y)
            val i = (y * w + x) * 4
            d[i] = (c shr 16).toByte(); d[i + 1] = (c shr 8).toByte(); d[i + 2] = c.toByte(); d[i + 3] = (c ushr 24).toByte()
        }
        return RgbaImage(w, h, d)
    }

    @Test
    fun type2KeepsLayoutAndTakesNewPixels() {
        val orig = img(40, 30) { x, y -> if (x in 4..20 && y in 3..10) 0xFF102030.toInt() else 0 }
        val tpl = SpecialEnc.g00(orig, true)
        val neu = img(40, 30) { x, y -> if (x in 2..37 && y in 2..25) (0x80000000.toInt() or (x * 5 shl 8) or y) else 0 }
        val out = SpecialG00.rebuild(tpl, mapOf(0 to neu))
        val back = G00Image.decodeAll(out)
        assertEquals(1, back.size)
        assertArrayEquals(neu.rgba, back[0].rgba)
    }

    @Test
    fun type0KeepsSize() {
        val orig = img(16, 8) { x, y -> 0xFF000000.toInt() or (x shl 16) or y }
        val tpl = SpecialEnc.g00(orig, true)
        val neu = img(16, 8) { x, y -> 0xFF000000.toInt() or (y shl 16) or x }
        val back = G00Image.decode(SpecialG00.rebuild(tpl, mapOf(0 to neu)))
        assertArrayEquals(neu.rgba, back.rgba)
    }
}
