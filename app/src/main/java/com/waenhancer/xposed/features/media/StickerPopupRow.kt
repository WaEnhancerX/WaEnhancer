package com.waenhancer.xposed.features.media

import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.widget.LinearLayout
import android.widget.TextView

/** Keep the host's row, position and click handler intact when the menu recycles holders. */
internal object StickerPopupRow {
    private const val TAG = "waex.sticker.popup.action"

    fun clear(row: LinearLayout) {
        val first = row.getChildAt(0)
        if (first?.tag == TAG) row.removeViewAt(0)
    }

    fun add(row: LinearLayout, title: String, icon: Drawable?, clicked: () -> Unit) {
        if (row.orientation != LinearLayout.VERTICAL || row.childCount != 1) return
        val template = row.getChildAt(0) as? TextView ?: return
        val action = TextView(row.context).apply {
            tag = TAG
            text = title
            setTextColor(template.textColors)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, template.textSize)
            typeface = template.typeface
            gravity = template.gravity
            setPaddingRelative(template.paddingStart, template.paddingTop, template.paddingEnd, template.paddingBottom)
            compoundDrawablePadding = template.compoundDrawablePadding
            val download = icon?.mutate()?.apply { setTint(template.currentTextColor) }
            setCompoundDrawablesRelativeWithIntrinsicBounds(download, null, null, null)
            minHeight = template.layoutParams.height.coerceAtLeast(template.minimumHeight)
            val ripple = TypedValue()
            if (context.theme.resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
                setBackgroundResource(ripple.resourceId)
            }
            setOnClickListener { clicked() }
        }
        row.addView(action, 0, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT))
    }
}
