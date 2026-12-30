package com.waenhancer.xposed.features.media

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

internal object StickerEncoder {
    fun export(source: File, cache: File, publish: (File) -> Unit) {
        val size = source.length()
        require(size in 20L..8L * 1024 * 1024)
        // Validate and publish the same snapshot even if the pack is refreshed mid-export.
        val snapshot = File.createTempFile("sticker-", ".webp", cache)
        try {
            source.inputStream().use { input ->
                snapshot.outputStream().use { output ->
                    val buffer = ByteArray(32768)
                    var left = size
                    while (left > 0) {
                        val count = input.read(buffer, 0, minOf(buffer.size, left.toInt()))
                        check(count > 0)
                        output.write(buffer, 0, count)
                        left -= count
                    }
                    check(input.read() == -1)
                }
            }
            if (DocumentImages.animatedSticker(snapshot)) return publish(snapshot)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(snapshot.path, bounds)
            require(bounds.outWidth in 1..2048 && bounds.outHeight in 1..2048)
            val png = File.createTempFile("sticker-", ".png", cache)
            try {
                val image = requireNotNull(BitmapFactory.decodeFile(snapshot.path))
                try {
                    png.outputStream().use { check(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                } finally {
                    image.recycle()
                }
                publish(png)
            } finally {
                png.delete()
            }
        } finally {
            snapshot.delete()
        }
    }
}
