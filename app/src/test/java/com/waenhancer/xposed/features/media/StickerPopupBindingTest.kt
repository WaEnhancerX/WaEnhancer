package com.waenhancer.xposed.features.media

import android.view.View
import android.view.ViewGroup
import org.junit.Assert.*
import org.junit.Test

@Suppress("UNUSED_PARAMETER")
class StickerPopupBindingTest {
    private class Holder(val root: View?)
    private class Adapter {
        fun create(parent: ViewGroup, position: Int) = Holder(null)
        fun render(holder: Holder, position: Int) {}
        fun unrelated(holder: Holder, position: Int, other: Boolean) {}
    }
    private class Dropdown(val adapter: Adapter, val other: Any)
    private class Ambiguous(val first: Adapter, val second: Adapter)

    @Test fun findsRenamedCallbacksAndRowFieldByTheirTypes() {
        val binding = StickerPopupBinding.resolve(Dropdown::class.java)
        val adapter = Adapter()
        assertSame(adapter, binding.adapter.get(Dropdown(adapter, Any())))
        assertEquals("render", binding.bind.name)
        assertEquals("root", binding.item.name)
    }

    @Test fun ignoresAmbiguousDropdowns() {
        assertThrows(IllegalArgumentException::class.java) {
            StickerPopupBinding.resolve(Ambiguous::class.java)
        }
    }
}
