package com.waenhancer.xposed.features.media

import android.graphics.drawable.ColorDrawable
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28, 34])
class StickerPopupRowTest {
    @Test fun firstRowKeepsBothClickTargetsAndRecyclesCleanly() {
        val ctx = RuntimeEnvironment.getApplication()
        val row = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val original = TextView(ctx).apply { text = "Reply" }
        row.addView(original, -1, 96)
        var replies = 0
        var saves = 0
        row.setOnClickListener { replies++ }
        repeat(3) {
            StickerPopupRow.clear(row)
            StickerPopupRow.add(row, "Save sticker to gallery", ColorDrawable()) { saves++ }
            assertEquals(2, row.childCount)
            assertSame(original, row.getChildAt(1))
        }
        row.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        row.layout(0, 0, 400, row.measuredHeight)
        val action = row.getChildAt(0) as TextView
        assertEquals("Save sticker to gallery", action.text.toString())
        assertTrue(action.height >= 96 && original.top >= action.bottom)
        assertTrue(action.performClick())
        assertEquals(1, saves)
        assertEquals(0, replies)
        StickerPopupRow.clear(row)
        assertEquals(1, row.childCount)
        assertSame(original, row.getChildAt(0))
        assertTrue(row.performClick())
        assertEquals(1, replies)
    }
}
