package com.waenhancer.xposed.features.conversation

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewTreeObserver
import android.widget.ImageButton
import android.widget.RelativeLayout
import kotlin.math.roundToInt

/** The host can inflate or replace its scroll control after the conversation opens. */
internal object FirstMessageShortcut {
    private const val TAG = "waex.firstMessage"

    fun attach(anchor: View, searchId: Int, label: String, jump: () -> Unit) {
        val parent = anchor.parent as? RelativeLayout ?: return
        if (!anchor.isAttachedToWindow || anchor.id <= 0 || parent.findViewWithTag<View>(TAG) != null) return
        val density = anchor.resources.displayMetrics.density
        val size = (48 * density).roundToInt()
        val button = ImageButton(anchor.context).apply {
            tag = TAG
            contentDescription = label
            visibility = View.INVISIBLE
            setImageResource(android.R.drawable.arrow_up_float)
            setColorFilter(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0xff176b59.toInt())
            }
            elevation = 4 * density
            setOnClickListener { jump() }
        }
        val params = RelativeLayout.LayoutParams(size, size).apply {
            addRule(RelativeLayout.ABOVE, anchor.id)
            addRule(RelativeLayout.ALIGN_RIGHT, anchor.id)
            bottomMargin = (4 * density).roundToInt()
        }
        parent.addView(button, params)
        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            val search = if (searchId > 0) parent.findViewById<View>(searchId) else null
            val visible = anchor.isShown && anchor.alpha > 0f && search?.isShown != true &&
                button.top >= parent.paddingTop && button.left >= parent.paddingLeft
            button.visibility = if (visible) View.VISIBLE else View.INVISIBLE
        }
        anchor.viewTreeObserver.addOnGlobalLayoutListener(listener)
        anchor.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) {
                v.removeOnAttachStateChangeListener(this)
                v.viewTreeObserver.takeIf { it.isAlive }?.removeOnGlobalLayoutListener(listener)
                button.visibility = View.INVISIBLE
                button.tag = null
                // Never mutate the child list during the host's detach traversal.
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    if (button.parent === parent) parent.removeView(button)
                }
            }
        })
    }
}
