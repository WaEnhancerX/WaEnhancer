package com.waenhancer.xposed.features.media

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.CRC32

/** Plan changes against one read-only descriptor. Encoded pixels are never decoded or recompressed. */
internal object DocumentImages {
    private const val MAX_BYTES = 128L * 1024 * 1024
    private const val PNG = -8552249625308161526L // 89 50 4e 47 0d 0a 1a 0a
    private const val RIFF = 0x52494646
    private const val WEBP = 0x57454250
    private val pngMetadata = setOf("eXIf", "tEXt", "iTXt", "zTXt", "tIME")
    private val jpegMetadata = setOf(0xe1, 0xec, 0xed, 0xfe)
    private data class Edit(val start: Long, val end: Long, val replacement: ByteArray = byteArrayOf())

    fun clean(source: File, directory: File): File {
        require(source.isFile)
        if (source.length() < 2) return source
        RandomAccessFile(source, "r").use { input ->
            val size = input.length()
            val plan = Plan(input, size)
            val suffix = when {
                input.readUnsignedShort() == 0xffd8 -> ".jpg"
                size >= 8 && input.at(0).readLong() == PNG -> ".png"
                size >= 12 && input.at(0).readInt() == RIFF && input.at(8).readInt() == WEBP -> ".webp"
                else -> return source
            }
            require(size <= MAX_BYTES)
            when (suffix) {
                ".jpg" -> plan.jpeg()
                ".png" -> plan.png()
                else -> plan.webp()
            }
            if (plan.edits.isEmpty()) return source
            check(directory.mkdirs() || directory.isDirectory)
            val copy = File.createTempFile("document-", suffix, directory)
            try {
                plan.write(copy)
                check(input.length() == size)
                return copy
            } catch (failure: Throwable) {
                copy.delete()
                throw failure
            }
        }
    }

    /** Validate the actual chunk boundaries, never infer animation from text inside a payload. */
    fun animatedSticker(file: File): Boolean = RandomAccessFile(file, "r").use {
        require(it.length() in 20L..8L * 1024 * 1024)
        Plan(it, it.length()).webp()
    }

    private fun RandomAccessFile.at(position: Long) = apply { seek(position) }
    private fun RandomAccessFile.tag() = String(ByteArray(4).also { readFully(it) }, Charsets.US_ASCII)
    private fun little(value: Int) = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array()

    private class Plan(val input: RandomAccessFile, val size: Long) {
        val edits = mutableListOf<Edit>()
        private val buffer = ByteArray(32768)
        private var blocks = 0

        private fun end(start: Long, count: Long): Long {
            require(++blocks <= 65536 && count >= 0 && count <= size - start && edits.size < 4096)
            return start + count
        }

        fun write(file: File) {
            file.outputStream().buffered().use { output ->
                var position = 0L
                fun copyUntil(limit: Long) {
                    require(limit in position..size)
                    input.seek(position)
                    while (position < limit) {
                        val n = minOf(buffer.size.toLong(), limit - position).toInt()
                        input.readFully(buffer, 0, n)
                        output.write(buffer, 0, n)
                        position += n
                    }
                }
                for (edit in edits.sortedBy { it.start }) {
                    copyUntil(edit.start)
                    output.write(edit.replacement)
                    position = edit.end
                }
                copyUntil(size)
            }
        }

        fun webp(): Boolean {
            require(input.at(0).readInt() == RIFF && Integer.reverseBytes(input.readInt()).toLong() == size - 8)
            require(input.readInt() == WEBP)
            var pos = 12L
            var flags = 0
            var hasImage = false
            var animation = false
            var frames = 0
            var removed = 0L
            var keepOrientation = false
            while (pos < size) {
                val tag = input.at(pos).tag()
                val length = Integer.reverseBytes(input.readInt()).toLong()
                require(length >= 0)
                val next = end(pos + 8, length + length % 2)
                when (tag) {
                    "VP8X" -> {
                        require(pos == 12L && length == 10L)
                        flags = input.readUnsignedByte()
                    }
                    "EXIF", "XMP " -> {
                        var replacement = byteArrayOf()
                        if (tag == "EXIF") {
                            val prefix = length >= 6 && input.at(pos + 8).readInt() == 0x45786966 &&
                                input.readUnsignedShort() == 0
                            val skip = if (prefix) 6 else 0
                            val value = orientation(pos + 8 + skip, length.toInt() - skip)
                            if (value in 2..8) {
                                val tiff = orientationTiff(value)
                                replacement = "EXIF".toByteArray() + little(tiff.size) + tiff
                                keepOrientation = true
                            }
                        }
                        edits.add(Edit(pos, next, replacement))
                        removed += next - pos - replacement.size
                    }
                    "VP8 ", "VP8L" -> { require(length > 0); hasImage = true }
                    "ANIM" -> { require(length == 6L); animation = true }
                    "ANMF" -> {
                        require(animation && length >= 26)
                        val limit = pos + 8 + length
                        var frame = pos + 24
                        if (input.at(frame).tag() == "ALPH") {
                            frame = frameChunkEnd(frame, limit)
                        }
                        require(input.at(frame).tag() in setOf("VP8 ", "VP8L"))
                        require(frameChunkEnd(frame, limit) == limit)
                        frames++
                    }
                }
                pos = next
            }
            val animated = flags and 2 != 0
            require(if (animated) animation && frames > 0 && !hasImage else hasImage && !animation && frames == 0)
            if (removed != 0L) edits.add(Edit(4, 8, little((size - 8 - removed).toInt())))
            val updated = (flags and 12.inv()) or (if (keepOrientation) 8 else 0)
            if (flags != updated) edits.add(Edit(20, 21, byteArrayOf(updated.toByte())))
            return animated
        }

        private fun frameChunkEnd(start: Long, limit: Long): Long {
            require(start <= limit - 8)
            val length = Integer.reverseBytes(input.at(start + 4).readInt()).toLong()
            require(length > 0)
            return end(start + 8, length + length % 2).also { require(it <= limit) }
        }

        fun png() {
            var pos = 8L
            var pixels = false
            while (pos < size) {
                val length = input.at(pos).readInt()
                val tag = input.tag()
                require((pos == 8L) == (tag == "IHDR"))
                val next = end(pos + 12, length.toLong())
                when (tag) {
                    "IHDR" -> require(length == 13)
                    "IDAT" -> pixels = true
                    "IEND" -> {
                        require(pixels && length == 0 && next == size)
                        return
                    }
                    in pngMetadata -> {
                        val orientation = if (tag == "eXIf") orientation(pos + 8, length) else 1
                        edits.add(Edit(pos, next, orientationChunk(orientation, true)))
                    }
                }
                pos = next
            }
            error("Missing PNG end")
        }

        fun jpeg() {
            var pos = 2L
            var pixels = false
            while (pos < size) {
                require(input.at(pos).readUnsignedByte() == 255)
                var marker = input.readUnsignedByte()
                while (marker == 255) marker = input.readUnsignedByte()
                if (marker == 0xd9) {
                    require(pixels)
                    // Never silently truncate a second image or a motion photo.
                    require(input.filePointer == size)
                    return
                }
                require(marker !in 0xd0..0xd8 && marker > 1)
                val start = input.filePointer
                val length = input.readUnsignedShort()
                require(length >= 2)
                val next = end(start, length.toLong())
                if (marker in jpegMetadata) {
                    val orientation = if (marker == 0xe1 && length >= 16 && input.readInt() == 0x45786966 &&
                        input.readUnsignedShort() == 0) orientation(start + 8, length - 8) else 1
                    edits.add(Edit(pos, next, orientationChunk(orientation, false)))
                }
                if (marker == 0xda) {
                    pixels = true
                    pos = nextMarker(next)
                } else pos = next
            }
            error("Missing JPEG end")
        }

        // Progressive JPEG can carry additional segments between scans.
        private fun nextMarker(offset: Long): Long {
            var ff = -1L
            input.seek(offset)
            var index = offset
            while (index < size) {
                val n = minOf(buffer.size.toLong(), size - index).toInt()
                input.readFully(buffer, 0, n)
                for (i in 0 until n) {
                    val b = buffer[i].toInt() and 255
                    if (b == 255) {
                        if (ff < 0) ff = index + i
                    } else if (ff >= 0) {
                        if (b != 0 && b !in 0xd0..0xd7) return ff
                        ff = -1
                    }
                }
                index += n
            }
            error("Truncated JPEG scan")
        }

        // Read only the inline TIFF orientation tag. Never follow GPS, thumbnail or MakerNote pointers.
        private fun orientation(offset: Long, length: Int): Int {
            if (length < 10) return 1
            val order = when (input.at(offset).readUnsignedShort()) {
                0x4949 -> ByteOrder.LITTLE_ENDIAN
                0x4d4d -> ByteOrder.BIG_ENDIAN
                else -> return 1
            }
            val head = ByteBuffer.wrap(ByteArray(6).also { input.readFully(it) }).order(order)
            if (head.short.toInt() != 42) return 1
            val directory = head.int
            if (directory !in 8..length - 2) return 1
            val count = input.at(offset + directory).readUnsignedShort()
            val entries = if (order == ByteOrder.BIG_ENDIAN) count else Integer.reverseBytes(count) ushr 16
            val field = ByteBuffer.allocate(12).order(order)
            repeat(minOf(entries, (length - directory - 2) / 12, 1024)) {
                input.readFully(field.array())
                if (field.getShort(0).toInt() == 274 && field.getShort(2).toInt() == 3 && field.getInt(4) == 1)
                    return field.getShort(8).toInt()
            }
            return 1
        }

        private fun orientationTiff(value: Int) = ByteBuffer.allocate(26).putShort(0x4d4d).putShort(42).putInt(8).putShort(1)
                .putShort(274).putShort(3).putInt(1).putShort(value.toShort()).putShort(0).putInt(0).array()

        private fun orientationChunk(value: Int, png: Boolean): ByteArray {
            if (value !in 2..8) return byteArrayOf()
            val tiff = orientationTiff(value)
            if (!png) return ByteBuffer.allocate(36).putShort(0xffe1.toShort()).putShort(34)
                .putInt(0x45786966).putShort(0).put(tiff).array()
            val body = "eXIf".toByteArray() + tiff
            val crc = CRC32().apply { update(body) }
            return ByteBuffer.allocate(38).putInt(tiff.size).put(body).putInt(crc.value.toInt()).array()
        }
    }
}
