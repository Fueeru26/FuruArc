package com.furuarc.core.media

import com.furuarc.core.image.G00Image
import com.furuarc.core.image.MajiroImage
import com.furuarc.core.image.PgdImage
import com.furuarc.core.image.TlgImage
import com.furuarc.core.image.YcgImage
import com.furuarc.core.script.circus.Crx
import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Round trip of the "Convert to Special Assets" image writers against the app's own readers (pure JVM). */
class SpecialWritersTest {
    private fun image(w: Int, h: Int, alpha: Boolean, seed: Long): RgbaImage {
        val r = Random(seed)
        val b = ByteArray(w * h * 4)
        for (y in 0 until h) for (x in 0 until w) {
            val i = (y * w + x) * 4
            val flat = (x / 16 + y / 16) % 3 == 0
            b[i] = (if (flat) 200 else (x * 3 + y) and 255).toByte()
            b[i + 1] = (if (flat) 40 else (y * 2 + r.nextInt(8)) and 255).toByte()
            b[i + 2] = (if (flat) 90 else (x xor y) and 255).toByte()
            b[i + 3] = if (alpha) (if ((x + y) % 7 == 0) 0 else if (x > w / 2) 128 else 255).toByte() else 255.toByte()
        }
        return RgbaImage(w, h, b)
    }

    private fun assertSame(what: String, a: RgbaImage, b: RgbaImage, channels: Int = 4) {
        assertEquals("$what width", a.width, b.width)
        assertEquals("$what height", a.height, b.height)
        for (i in 0 until a.width * a.height) for (k in 0 until channels) {
            if (a.rgba[i * 4 + k] != b.rgba[i * 4 + k]) throw AssertionError("$what: pixel $i channel $k differs")
        }
    }

    private fun crxRgba(c: com.furuarc.core.script.circus.CrxImage): RgbaImage {
        val out = ByteArray(c.width * c.height * 4)
        for (y in 0 until c.height) for (x in 0 until c.width) {
            val s = y * c.stride
            val o = (y * c.width + x) * 4
            if (c.bpp == 24) {
                out[o] = c.data[s + x * 3 + 2]; out[o + 1] = c.data[s + x * 3 + 1]; out[o + 2] = c.data[s + x * 3]; out[o + 3] = -1
            } else {
                out[o] = c.data[s + x * 4 + 2]; out[o + 1] = c.data[s + x * 4 + 1]; out[o + 2] = c.data[s + x * 4]; out[o + 3] = c.data[s + x * 4 + 3]
            }
        }
        return RgbaImage(c.width, c.height, out)
    }

    @Test
    fun imageWritersRoundTrip() {
        for ((w, h) in listOf(1 to 1, 7 to 5, 64 to 48, 131 to 77)) for (alpha in listOf(false, true)) {
            val img = image(w, h, alpha, (w * 31 + h).toLong())
            val tag = "${w}x$h alpha=$alpha"
            for (c in listOf(false, true)) {
                assertSame("g00 $tag c=$c", img, G00Image.decode(SpecialEnc.g00(img, c)))
                assertSame("pgd $tag c=$c", img, PgdImage.decode(SpecialEncImg.pgd(img, c)))
                assertSame("ycg $tag c=$c", img, YcgImage.decode(SpecialEncImg.ycg(img, c)))
                assertSame("crx $tag c=$c", img, crxRgba(Crx.decode(SpecialEncImg.crx(img, c))))
            }
            assertSame("tlg $tag", img, TlgImage.decode(SpecialEncImg.tlg5(img)))
            val rct = SpecialEnc.rct(img)
            assertSame("rct $tag", img, MajiroImage.decode(rct), 3)
            val gray = MajiroImage.decode(SpecialEncImg.rc8Gray(img))
            assertEquals(w, gray.width)
            assertEquals(h, gray.height)
            assertSame("rct + alpha mask $tag", img, MajiroImage.decode(rct, SpecialEncImg.rc8Mask(img), null, null))
        }
    }

    @Test
    fun lzMakesRepetitiveDataSmaller() {
        val img = image(300, 200, false, 5)
        assertTrue(SpecialEnc.g00(img, true).size < SpecialEnc.g00(img, false).size)
        assertTrue(SpecialEncImg.pgd(img, true).size < SpecialEncImg.pgd(img, false).size)
    }
}
