package com.waenhancer.xposed.features.media

import android.content.Context
import android.content.SharedPreferences
import android.widget.LinearLayout
import android.widget.PopupWindow
import com.waenhancer.xposed.core.BaseFeature
import com.waenhancer.xposed.core.devkit.DexSearchEngine
import com.waenhancer.xposed.core.wa.WaMessage
import com.waenhancer.xposed.features.homescreen.MenuIconLoader
import de.robv.android.xposed.XC_MethodHook
import org.luckypray.dexkit.query.FindClass
import org.luckypray.dexkit.query.enums.StringMatchType
import org.luckypray.dexkit.query.matchers.ClassMatcher
import java.lang.ref.WeakReference
import java.lang.reflect.Modifier
import java.util.WeakHashMap

/** Floating message menus have their own adapter and never invoke ActionMode.Callback. */
class StickerPopupHook(ctx: Context, loader: ClassLoader, settings: SharedPreferences) :
    BaseFeature(ctx, loader, settings) {
    override val name = "Save sticker from floating menu"

    private class Selection(window: PopupWindow, controller: Any, message: Any) {
        val popup = WeakReference(window)
        val owner = WeakReference(controller)
        val sticker = WeakReference(message)
    }

    // UI thread only. A submenu has a different adapter and must not inherit the action.
    private val selections = WeakHashMap<Any, Selection>()

    override fun hook() {
        if (!isEnabled("export_stickers")) return
        WaMessage.init(context, classLoader)
        val dropdown = classLoader.loadClass("com.whatsapp.conversation.selection.MessageSelectionDropDownRecyclerView")
        val popup = requireNotNull(DexSearchEngine.getInstance().findClassWithCache(
            context, classLoader, "waex_sticker_popup_v1"
        ) { dex, loader ->
            dex.findClass(FindClass.create().matcher(ClassMatcher.create()
                .superClass(PopupWindow::class.java.name)
                .addUsingString(dropdown.name, StringMatchType.Contains)))
                .singleOrNull()?.getInstance(loader)
        })
        val controller = popup.declaredConstructors.flatMap { it.parameterTypes.toList() }.distinct()
            .single { type -> type.declaredFields.any { it.type == dropdown } }
        val menuField = controller.declaredFields.single { it.type == dropdown }.apply { isAccessible = true }
        val messages = controller.declaredFields.single {
            it.type == List::class.java && !Modifier.isStatic(it.modifiers)
        }.apply { isAccessible = true }
        fun selected(owner: Any) = (messages.get(owner) as? List<*>)?.singleOrNull()
        val binding = StickerPopupBinding.resolve(dropdown)
        XposedBridge.hookAllConstructors(popup, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable() || !isEnabled("export_stickers")) return
                val owner = param.args.singleOrNull(controller::isInstance) ?: return
                val menu = menuField.get(owner) ?: return
                val key = binding.adapter.get(menu) ?: return
                selections.remove(key)
                val message = selected(owner) ?: return
                if (!param.args.any { it === message } || !StickerExportHook.isSticker(message)) return
                selections[key] = Selection(param.thisObject as PopupWindow, owner, message)
            }
        })
        XposedBridge.hookMethod(binding.bind, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable()) return
                val row = binding.item.get(param.args[0]) as? LinearLayout ?: return
                StickerPopupRow.clear(row)
                if (param.args[1] != 0 || !isEnabled("export_stickers")) return
                val state = selections[param.thisObject] ?: return
                val message = state.sticker.get() ?: return
                if (selected(state.owner.get() ?: return) !== message) return
                StickerPopupRow.add(row, StickerExportHook.label(), MenuIconLoader.load(context, "ic_waex_download")) {
                    val window = state.popup.get() ?: return@add
                    if (!window.isShowing || !isEnabled("export_stickers") ||
                        selected(state.owner.get() ?: return@add) !== message) return@add
                    window.dismiss()
                    StickerExportHook.saveMessage(context, message)
                }
            }
        })
    }
}
