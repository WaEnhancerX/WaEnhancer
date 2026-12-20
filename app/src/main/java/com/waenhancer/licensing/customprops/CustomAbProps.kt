 // Modified for Yamikaze
package com.waenhancer.licensing.customprops

import org.json.JSONArray
import org.json.JSONObject

/**
 * Open-source model and JSON codec for user-defined AB property overrides.
 */
object CustomAbProps {
    const val ENABLED_KEY = "custom_ab_props"
    const val PREF_KEY = "custom_ab_props_items"

    enum class Type {
        BOOLEAN,
        INTEGER,
        FLOAT,
        STRING,
        JSON,
        LIST
    }

    enum class ListItemType {
        STRING,
        INTEGER,
        FLOAT,
        BOOLEAN
    }

    data class Entry(
        val id: Int,
        val type: Type,
        val value: String,
        val note: String = "",
        val listItemType: ListItemType = ListItemType.STRING
    )

    @JvmStatic
    fun decode(raw: String?): List<Entry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (index in 0 until array.length()) {
                    val obj = array.optJSONObject(index) ?: continue
                    val id = obj.optInt("id", -1)
                    if (id <= 0) continue
                    val type = parseEnum(obj.optString("type", Type.BOOLEAN.name), Type.BOOLEAN)
                    val listItemType = parseEnum(
                        obj.optString("listItemType", ListItemType.STRING.name),
                        ListItemType.STRING
                    )
                    add(
                        Entry(
                            id = id,
                            type = type,
                            value = obj.optString("value", ""),
                            note = obj.optString("note", ""),
                            listItemType = listItemType
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    @JvmStatic
    fun encode(entries: List<Entry>): String {
        val array = JSONArray()
        for (entry in entries) {
            val obj = JSONObject()
            obj.put("id", entry.id)
            obj.put("type", entry.type.name)
            obj.put("value", entry.value)
            if (entry.note.isNotEmpty()) {
                obj.put("note", entry.note)
            }
            if (entry.type == Type.LIST) {
                obj.put("listItemType", entry.listItemType.name)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String, fallback: T): T =
        try {
            enumValueOf<T>(raw.trim().uppercase())
        } catch (_: IllegalArgumentException) {
            fallback
        }
}
