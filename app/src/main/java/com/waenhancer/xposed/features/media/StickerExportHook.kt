package com.waenhancer.xposed.features.media

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Parcelable
import android.view.Menu
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import com.waenhancer.app.R
import com.waenhancer.utils.UiText
import com.waenhancer.xposed.core.BaseFeature
import com.waenhancer.xposed.core.db.MessageStore
import com.waenhancer.xposed.core.wa.WaMessage
import de.robv.android.xposed.XC_MethodHook
import java.io.File
import java.lang.reflect.Modifier

class StickerExportHook(ctx: Context, loader: ClassLoader, settings: SharedPreferences) :
    BaseFeature(ctx, loader, settings) {
    override val name = "Save sticker from details"

    override fun hook() {
        if (!isEnabled("export_stickers")) return
        val sheet = classLoader.loadClass("com.whatsapp.stickers.ui.info.bottomsheet.StickerInfoBottomSheet")
        val bind = sheet.declaredMethods.single {
            it.returnType == Void.TYPE && it.parameterTypes.contentEquals(arrayOf(Bundle::class.java, View::class.java))
        }
        val model = sheet.declaredFields.single { field ->
            !Modifier.isStatic(field.modifiers) && Parcelable::class.java.isAssignableFrom(field.type) &&
                field.type.declaredFields.count { it.type == String::class.java && !Modifier.isStatic(it.modifiers) } >= 5
        }.apply { isAccessible = true }
        val strings = model.type.declaredFields.filter {
            it.type == String::class.java && !Modifier.isStatic(it.modifiers)
        }.onEach { it.isAccessible = true }
        XposedBridge.hookMethod(bind, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable() || !isEnabled("export_stickers")) return
                val owner = param.thisObject
                val container = (param.args[1] as View).child("button_container_view") as? LinearLayout ?: return
                val button = Button(container.context, null, android.R.attr.borderlessButtonStyle).apply {
                    text = label()
                    isAllCaps = false
                    setOnClickListener {
                        if (!isEnabled("export_stickers")) return@setOnClickListener
                        val sticker = model.get(owner) ?: return@setOnClickListener
                        val values = strings.mapNotNull { it.get(sticker) as? String }
                        save(context) { folders -> findSticker(values, folders) }
                    }
                }
                // The host rebuilds this group when the sticker pack finishes loading.
                fun attach() {
                    if (button.parent == null && container.findViewWithTag<View>(TAG) == null) {
                        button.tag = TAG
                        container.addView(button, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    }
                }
                container.post { attach() }
                container.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> attach() }
            }
        })
    }

    companion object {
        private const val TAG = "waex.saveSticker"
        private const val MENU_ID = 0x57415853
        private val hash = Regex("[A-Za-z0-9+/]{43}=")
        internal fun label() = UiText.get(R.string.save_sticker_action, "Save sticker to gallery")

        internal fun isSticker(message: Any) = when (WaMessage.mediaType(message)) {
            20, 105 -> true
            else -> false
        }

        internal fun saveMessage(ctx: Context, message: Any) {
            save(ctx) { folders -> messageFile(ctx, message, WaMessage.id(message), folders) }
        }

        internal fun bindSelection(ctx: Context, menu: Menu, message: Any?, current: () -> Any?) {
            val item = menu.findItem(MENU_ID)
            if (message == null || !isSticker(message)) {
                if (item != null) menu.removeItem(MENU_ID)
                return
            }
            val id = WaMessage.id(message)
            (item ?: menu.add(0, MENU_ID, 0, label())).setOnMenuItemClickListener {
                val selected = current()
                if (selected === message || (selected != null && !id.isNullOrBlank() &&
                        WaMessage.id(selected) == id && WaMessage.remoteJid(selected) == WaMessage.remoteJid(message))) {
                    saveMessage(ctx, message)
                }
                true
            }
        }

        private fun messageFile(ctx: Context, message: Any, id: String?, folders: Set<File>): File? {
            // Prefer the selected row. A reply may also reference a different sticker.
            if (!id.isNullOrBlank()) {
                val store = MessageStore.getInstance(ctx)
                val row = store.getIdFromKey(id)
                val path = if (row > 0) store.getMediaFromId(row) else null
                if (!path.isNullOrBlank()) {
                    val file = File(path)
                    if (file.isAbsolute) return file.takeIf { allowed(it, folders) }
                    return folders.map { File(it, file.name) }
                        .filter { allowed(it, folders) }.singleOrNull()
                }
            }
            val candidates = mutableSetOf<File>()
            MediaFileLocator.find(message, 2, MediaFileLocator.Mode.SHALLOW) {
                if (allowed(it, folders)) candidates.add(it.canonicalFile)
                false // Collect all matches instead of guessing by file size.
            }
            return candidates.singleOrNull()
        }

        private fun allowed(file: File, folders: Set<File>): Boolean {
            if (!file.extension.equals("webp", true) || !file.isFile || !file.canRead()) return false
            val parent = file.canonicalFile.parentFile ?: return false
            return parent in folders
        }

        private fun findSticker(values: List<String>, folders: Set<File>): File? {
            val paths = values.filter { it.startsWith('/') && it.endsWith(".webp", true) }
                .map { File(it) }.filter { allowed(it, folders) }.distinct()
            if (paths.isNotEmpty()) return paths.singleOrNull()
            val names = values.filter { hash.matches(it) }.map { it.replace('/', '-') + ".webp" }
            return folders.flatMap { dir -> names.map { File(dir, it) } }
                .filter { allowed(it, folders) }.distinct().singleOrNull()
        }

        private fun save(ctx: Context, locate: (Set<File>) -> File?) {
            val app = ctx.applicationContext
            app.mediaTask {
                val account = MessageStore.findAccountDataDir(app)
                val folders = StickerFiles.folders(app, account).map { it.canonicalFile }.toSet()
                val file = locate(folders) ?: return@mediaTask UiText.get(R.string.save_sticker_missing,
                    "Download a WebP sticker first")
                StickerEncoder.export(file, app.cacheDir) {
                    check(account == MessageStore.findAccountDataDir(app))
                    GalleryMediaExporter.export(app, it)
                }
                UiText.get(R.string.save_sticker_success, "Sticker saved to gallery")
            }
        }
    }
}
