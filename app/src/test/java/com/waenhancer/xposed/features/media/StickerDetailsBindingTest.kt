package com.waenhancer.xposed.features.media

import android.os.Bundle
import android.os.Parcel
import android.os.Parcelable
import android.view.View
import org.junit.Assert.*
import org.junit.Test

@Suppress("UNUSED_PARAMETER")
class StickerDetailsBindingTest {
    private class Sticker : Parcelable {
        val path = "/stickers/example.webp"
        val b = "b"
        val c = "c"
        val d = "d"
        val e = "e"
        override fun describeContents() = 0
        override fun writeToParcel(dest: Parcel, flags: Int) {}
    }

    private class Current(val sticker: Sticker) {
        fun onViewCreated(view: View, saved: Bundle?) {}
        fun other(saved: Bundle?, view: View) {}
    }
    private class Legacy(val sticker: Sticker) {
        fun A0Z(saved: Bundle?, view: View) {}
    }
    private class Ambiguous(val sticker: Sticker) {
        fun A0Z(saved: Bundle?, view: View) {}
        fun A0Y(view: View, saved: Bundle?) {}
    }

    @Test fun selectsLifecycleCallbackAndReadsSticker() {
        val binding = StickerDetailsBinding.resolve(Current::class.java)
        assertEquals("onViewCreated", binding.bind.name)
        assertEquals(0, binding.viewIndex)
        assertTrue(binding.values(Current(Sticker())).contains("/stickers/example.webp"))
    }

    @Test fun handlesReorderedObfuscatedCallback() {
        assertEquals(1, StickerDetailsBinding.resolve(Legacy::class.java).viewIndex)
    }

    @Test fun rejectsUnrelatedOverloadsWithoutGuessing() {
        assertThrows(IllegalStateException::class.java) {
            StickerDetailsBinding.resolve(Ambiguous::class.java)
        }
    }
}
