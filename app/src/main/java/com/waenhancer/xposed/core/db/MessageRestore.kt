package com.waenhancer.xposed.core.db

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.system.Os
import android.util.Base64
import org.json.JSONObject

/** A snapshot contains native SQLite values, never the vault's display labels. */
object MessageRestore {
    const val ACTION = "com.waenhancer.action.RESTORE_PRESERVED_MESSAGE"
    const val RESTORED = 1
    const val EXISTS = 2
    const val WRONG_ACCOUNT = 3
    const val FAILED = 4
    const val PRO_REQUIRED = 5
    const val MEDIA_UNAVAILABLE = 7
    const val MAX_BYTES = 192 * 1024
    private val children = listOf("message_text", "message_media", "message_quoted")

    // Row ids are local to one specific database. Reject switched or rebuilt stores.
    private fun identity(db: SQLiteDatabase): String =
        Os.stat(db.path).let { "${db.path}:${it.st_ino}" }

    private fun jid(db: SQLiteDatabase, id: Long): String =
        db.rawQuery("SELECT raw_string FROM jid WHERE _id=?", arrayOf(id.toString())).use {
            check(it.moveToFirst())
            it.getString(0)
        }

    private fun chatJid(db: SQLiteDatabase, id: Long): String =
        db.rawQuery("SELECT jid_row_id FROM chat WHERE _id=?", arrayOf(id.toString())).use {
            check(it.moveToFirst())
            jid(db, it.getLong(0))
        }

    private fun row(db: SQLiteDatabase, table: String, column: String, id: Long): JSONObject? =
        db.query(table, null, "$column=?", arrayOf(id.toString()), null, null, null).use { c ->
            if (!c.moveToFirst()) return null
            val values = JSONObject()
            for ((index, name) in c.columnNames.withIndex()) {
                val value: Any = when (c.getType(index)) {
                    Cursor.FIELD_TYPE_NULL -> JSONObject.NULL
                    Cursor.FIELD_TYPE_INTEGER -> c.getLong(index)
                    Cursor.FIELD_TYPE_FLOAT -> c.getDouble(index)
                    Cursor.FIELD_TYPE_BLOB -> JSONObject().put("blob", Base64.encodeToString(c.getBlob(index), Base64.NO_WRAP))
                    else -> c.getString(index)
                }
                values.put(name, value)
            }
            check(!c.moveToNext())
            values
        }

    fun capture(db: SQLiteDatabase, id: Long, chat: String): ByteArray? {
        val message = row(db, "message", "_id", id) ?: return null
        if (message.getInt("message_type") !in setOf(0, 1, 2, 3, 9, 13, 20, 81)) return null
        if (message.optInt("from_me") == 1 && message.optInt("status", -1) in 0..1) return null
        check(chatJid(db, message.getLong("chat_row_id")) == chat)
        val data = JSONObject().put("database", identity(db)).put("chat", chat).put("message", message)
        val sender = message.optLong("sender_jid_row_id")
        if (sender > 0) data.put("sender", jid(db, sender))
        db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name IN (?,?,?)",
            children.toTypedArray()).use { tables ->
            while (tables.moveToNext()) {
                val table = tables.getString(0)
                row(db, table, "message_row_id", id)?.let { data.put(table, it) }
            }
        }
        if (message.getInt("message_type") != 0 && !data.has("message_media")) return null
        return data.toString().toByteArray().takeIf { it.size <= MAX_BYTES }
    }

    private fun values(row: JSONObject) = ContentValues().apply {
        for (key in row.keys()) {
            require(key.matches(Regex("[a-zA-Z_][a-zA-Z_0-9]*")))
            when (val value = row.get(key)) {
                JSONObject.NULL -> putNull(key)
                is Number -> if (value is Double) put(key, value) else put(key, value.toLong())
                is String -> put(key, value)
                is JSONObject -> put(key, Base64.decode(value.getString("blob"), Base64.NO_WRAP))
                else -> error("Invalid SQLite value")
            }
        }
    }

    // Captions and hidden previews must never turn an attachment into free text.
    private fun textOnly(data: JSONObject): Boolean =
        data.getJSONObject("message").getInt("message_type") == 0 && !data.has("message_media")

    fun isTextOnly(bytes: ByteArray): Boolean = textOnly(JSONObject(String(bytes, Charsets.UTF_8)))

    @JvmOverloads
    fun restore(
        db: SQLiteDatabase,
        bytes: ByteArray,
        allowMedia: Boolean = false,
        verifyMedia: ((String) -> Boolean)? = null
    ): Int {
        require(bytes.size <= MAX_BYTES)
        val data = JSONObject(String(bytes, Charsets.UTF_8))
        if (!textOnly(data) && !allowMedia) return PRO_REQUIRED
        if (identity(db) != data.getString("database")) return WRONG_ACCOUNT
        if (verifyMedia != null && !textOnly(data)) {
            val path = data.optJSONObject("message_media")?.optString("file_path").orEmpty()
            if (!verifyMedia(path)) return MEDIA_UNAVAILABLE
        }
        val message = data.getJSONObject("message")
        val id = message.getLong("_id")
        val chat = message.getLong("chat_row_id")
        val sender = message.optLong("sender_jid_row_id")
        db.beginTransaction()
        try {
            if (chatJid(db, chat) != data.getString("chat") ||
                (sender > 0 && jid(db, sender) != data.getString("sender"))) return WRONG_ACCOUNT
            db.rawQuery("SELECT 1 FROM message WHERE chat_row_id=? AND key_id=? AND from_me=? LIMIT 1",
                arrayOf(chat.toString(), message.getString("key_id"), message.getString("from_me"))).use {
                if (it.moveToFirst()) return EXISTS
            }
            // Retain the original position and links. Never replace a reused id.
            check(db.insertOrThrow("message", null, values(message)) == id)
            for (table in children) {
                val child = data.optJSONObject(table) ?: continue
                check(child.getLong("message_row_id") == id)
                db.insertOrThrow(table, null, values(child))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return RESTORED
    }
}
