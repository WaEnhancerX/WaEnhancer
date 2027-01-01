package com.waenhancer.xposed.features.media

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.CRC32

class DocumentImagesTest {
    @get:Rule val tmp = TemporaryFolder()
    private val cache get() = File(tmp.root, "cache")
    private val secret = "camera GPS 123".toByteArray()
    private val tiff = ByteBuffer.allocate(26).order(ByteOrder.LITTLE_ENDIAN)
        .putShort(0x4949).putShort(42).putInt(8).putShort(1).putShort(274).putShort(3)
        .putInt(1).putShort(6).putShort(0).putInt(0).array()
    private fun file(bytes: ByteArray) = tmp.newFile().apply { writeBytes(bytes) }
    private fun int(n: Int) = ByteBuffer.allocate(4).putInt(n).array()
    private fun le(n: Int) = int(n).reversedArray()
    // Minimal containers isolate marker boundaries, byte stuffing and restart markers.
    private val jpeg = byteArrayOf(-1, -40, -1, -38, 0, 2) + ByteArray(32767) +
        byteArrayOf(-1, 0, 5, -1, -47, 4, -1, -39)
    private val png = byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10) +
        int(13) + "IHDR".toByteArray() + ByteArray(17) +
        int(1) + "IDAT".toByteArray() + ByteArray(5) + int(0) + "IEND".toByteArray() + ByteArray(4)

    private fun clean(bytes: ByteArray): ByteArray {
        val source = file(bytes)
        val result = DocumentImages.clean(source, cache)
        assertNotEquals(source, result)
        assertArrayEquals(bytes, source.readBytes())
        return result.readBytes().also { assertFalse(String(it, Charsets.ISO_8859_1).contains(String(secret))) }
    }

    @Test fun jpegPreservesCompressedScanAndOnlyRotation() {
        val original = jpeg
        fun segment(marker: Int, data: ByteArray) =
            byteArrayOf(-1, marker.toByte(), 0, (data.size + 2).toByte()) + data
        val app = segment(225, "Exif\u0000\u0000".toByteArray() + tiff + secret)
        val icc = segment(226, "ICC_PROFILE".toByteArray())
        val rest = icc + original.copyOfRange(2, original.size)
        val out = clean(original.copyOf(2) + app + segment(237, secret) + segment(254, secret) + rest)
        assertArrayEquals(rest, out.copyOfRange(38, out.size))
        assertEquals(6, out[31].toInt())
    }

    @Test fun pngKeepsPixelsAndWritesValidExifCrc() {
        fun chunk(tag: String, data: ByteArray): ByteArray {
            val body = tag.toByteArray() + data
            return int(data.size) + body + int(CRC32().apply { update(body) }.value.toInt())
        }
        val original = png
        val rest = original.copyOfRange(33, original.size)
        val out = clean(original.copyOf(33) + chunk("iTXt", secret) + chunk("eXIf", tiff + secret) + rest)
        assertArrayEquals(rest, out.copyOfRange(71, out.size))
        assertArrayEquals(chunk("eXIf", out.copyOfRange(41, 67)), out.copyOfRange(33, 71))
        assertEquals(6, out[60].toInt())
    }

    private fun chunk(tag: String, data: ByteArray) =
        tag.toByteArray() + le(data.size) + data + ByteArray(data.size % 2)
    private fun webp(body: ByteArray) =
        "RIFF".toByteArray() + le(body.size + 4) + "WEBP".toByteArray() + body
    private fun flags(value: Int) = chunk("VP8X", byteArrayOf(value.toByte()) + ByteArray(9))

    @Test fun webpRemovesPaddedChunksWithoutLosingAnimation() {
        val frames = chunk("ANIM", ByteArray(6)) + chunk("ANMF", ByteArray(16) + chunk("VP8L", ByteArray(15)))
        val bytes = webp(flags(14) + frames + chunk("EXIF", secret) + chunk("XMP ", secret + 0))
        val out = clean(bytes)
        assertArrayEquals(webp(flags(2) + frames), out)
        assertTrue(DocumentImages.animatedSticker(file(out)))
    }

    @Test fun staticWebpIgnoresFakeFrameNamesAndKeepsOrientation() {
        val pixels = chunk("VP8L", "ANMF".toByteArray())
        val out = clean(webp(flags(12) + pixels + chunk("EXIF", tiff + secret) + chunk("XMP ", secret)))
        assertFalse(DocumentImages.animatedSticker(file(out)))
        assertEquals(8, out[20].toInt())
        assertEquals(6, out[out.size - 7].toInt())
        assertEquals(out.size - 8, ByteBuffer.wrap(out, 4, 4).order(ByteOrder.LITTLE_ENDIAN).int)
    }

    @Test fun cleanAndUnrelatedFilesPassThrough() {
        for (bytes in listOf(jpeg, png, "%PDF".toByteArray())) {
            val source = file(bytes)
            assertEquals(source, DocumentImages.clean(source, cache))
        }
        assertFalse(cache.exists())
    }

    @Test fun brokenOrCompoundImagesNeverProducePartialFiles() {
        for (bytes in listOf(jpeg + secret, jpeg.copyOf(70), png.copyOf(38),
            webp(flags(2) + chunk("ANIM", ByteArray(6)) + chunk("ANMF", ByteArray(32))),
            webp(flags(2) + chunk("VP8L", secret)), webp(chunk("EXIF", secret) + int(0)))) {
            val source = file(bytes)
            assertThrows(Exception::class.java) { DocumentImages.clean(source, cache) }
            assertArrayEquals(bytes, source.readBytes())
        }
        assertFalse(cache.exists())
    }
}
