package com.waenhancer.xposed.features.media

import android.content.Context
import android.content.SharedPreferences
import com.waenhancer.xposed.core.BaseFeature
import de.robv.android.xposed.XC_MethodHook
import android.app.Activity
import android.app.AlertDialog
import android.database.sqlite.SQLiteDatabase
import android.view.Menu
import com.waenhancer.xposed.core.db.MessageStore
import com.waenhancer.xposed.utils.ActivityTracker
import java.io.File
import java.lang.ref.WeakReference
import kotlinx.coroutines.*

class StickerRestoreHook(ctx: Context, loader: ClassLoader, settings: SharedPreferences) :
    BaseFeature(ctx, loader, settings) {
    override val name = "Restore favorite stickers"

    override fun hook() {
        if (!isEnabled("restore_stickers")) return
        val home = listOf("com.whatsapp.home.ui.HomeActivity", "com.whatsapp.HomeActivity")
            .firstNotNullOf { XposedHelpers.findClassIfExists(it, classLoader) }
        val callback = object : XC_MethodHook() {
            override fun afterHookedMethod(p: MethodHookParam) {
                val activity = p.thisObject as? Activity ?: return
                if (!home.isInstance(activity)) return
                val menu = p.args[0] as? Menu ?: return
                val id = 0x57415354
                if (menu.findItem(id) == null) menu.add(0, id, 0, "Restore stickers")
                    .setOnMenuItemClickListener {
                        preview(WeakReference(activity))
                        true
                    }
            }
        }
        XposedBridge.hookMethod(home.getMethod("onCreateOptionsMenu", Menu::class.java), callback)
    }

    private fun preview(owner: WeakReference<Activity>) {
        CoroutineScope(Dispatchers.IO).launch {
            val dir = MessageStore.findAccountDataDir(context)
            val pending = runCatching {
                open(dir, SQLiteDatabase.OPEN_READONLY).use { db ->
                    val skip = mutableSetOf<String>()
                    db.rawQuery("SELECT plain_file_hash FROM stickers UNION SELECT plaintext_hash FROM starred_stickers",
                        null).use { c -> while (c.moveToNext()) c.getString(0)?.let(skip::add) }
                    requireNotNull(File(dir, "files/Stickers").listFiles()).filter {
                        it.isFile && it.length() > 0 && it.extension in setOf("webp", "was") &&
                            it.hashKey() !in skip && it.hashKey().length == 44 && it.canonicalFile == it.absoluteFile
                    }
                }
            }.getOrNull()
            withContext(Dispatchers.Main) {
                val activity = owner.get() ?: return@withContext
                if (activity.isDestroyed || activity.isFinishing || ActivityTracker.getCurrentActivity() !== activity)
                    return@withContext
                val dialog = AlertDialog.Builder(activity).setTitle("Restore stickers")
                    .setNegativeButton(android.R.string.cancel, null)
                when {
                    pending == null -> dialog.setMessage("Could not read stickers for the current account.")
                    pending.isEmpty() -> dialog.setMessage("No new saved stickers found.")
                    else -> dialog.setMessage("Add " + pending.size + " saved stickers to Favorites in this account? " +
                        "This includes stickers you never favorited. You will have to remove them manually.")
                        .setPositiveButton("Add to Favorites") { _, _ ->
                            context.mediaTask { restore(dir, pending) }
                        }
                }
                dialog.show()
            }
        }
    }

    private fun File.hashKey() = nameWithoutExtension.replace('-', '/')

    private fun open(dir: File, flags: Int): SQLiteDatabase {
        check(dir == MessageStore.findAccountDataDir(context))
        return SQLiteDatabase.openDatabase(File(dir, "databases/stickers.db").path, null,
            flags or SQLiteDatabase.NO_LOCALIZED_COLLATORS)
    }

    private fun restore(dir: File, files: List<File>): String {
        val metadata = MessageStore.getInstance(context).database
        var count = 0
        open(dir, SQLiteDatabase.OPEN_READWRITE).use { db ->
            db.beginTransaction()
            try {
                val sql = """INSERT OR IGNORE INTO starred_stickers
                    (plaintext_hash,timestamp,url,enc_hash,direct_path,mimetype,media_key,file_size,
                    width,height,is_first_party,is_avatar,is_fun_sticker,is_lottie,premium)
                    VALUES (?,?,NULL,?,?,?,?,?,?,?,0,0,0,?,0)"""
                db.compileStatement(sql).use { insert ->
                    for (file in files) {
                        if (!file.isFile || file.length() == 0L) continue
                        val hash = file.hashKey()
                        val animated = file.extension == "was"
                        insert.clearBindings()
                        insert.bindString(1, hash)
                        insert.bindLong(2, file.lastModified())
                        insert.bindString(5, if (animated) "application/was" else "image/webp")
                        insert.bindLong(7, file.length())
                        insert.bindLong(8, 512)
                        insert.bindLong(9, 512)
                        insert.bindLong(10, if (animated) 1L else 0L)
                        metadata?.rawQuery("SELECT enc_file_hash,direct_path,mime_type,media_key,width,height " +
                            "FROM message_media WHERE file_hash=? AND media_key IS NOT NULL AND direct_path IS NOT NULL LIMIT 1",
                            arrayOf(hash))?.use { row ->
                            if (row.moveToFirst()) {
                                for (i in 0..3) row.getString(i)?.let { insert.bindString(i + 3, it) }
                                for (i in 4..5) if (row.getLong(i) > 0) insert.bindLong(i + 4, row.getLong(i))
                            }
                        }
                        count += insert.executeUpdateDelete()
                    }
                }
                check(dir == MessageStore.findAccountDataDir(context))
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
        return "Added $count stickers. Reopen WhatsApp to refresh Favorites."
    }
}
