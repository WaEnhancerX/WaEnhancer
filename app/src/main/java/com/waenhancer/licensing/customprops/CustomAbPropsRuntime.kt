 // Modified for Yamikaze
package com.waenhancer.licensing.customprops

import android.content.SharedPreferences
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads persisted Custom AB Prop overrides into PropsOverrideHook lookup tables.
 */
object CustomAbPropsRuntime {
    @JvmStatic
    fun loadInto(
        prefs: SharedPreferences?,
        booleans: ConcurrentHashMap<Int, Boolean>,
        integers: ConcurrentHashMap<Int, Int>,
        floats: ConcurrentHashMap<Int, Float>,
        strings: ConcurrentHashMap<Int, String>
    ): Boolean {
        if (prefs == null || !prefs.getBoolean(CustomAbProps.ENABLED_KEY, false)) {
            return false
        }
        val entries = CustomAbProps.decode(prefs.getString(CustomAbProps.PREF_KEY, ""))
        if (entries.isEmpty()) {
            return true
        }
        for (entry in entries) {
            when (entry.type) {
                CustomAbProps.Type.BOOLEAN -> {
                    if (entry.value.equals("true", ignoreCase = true)
                        || entry.value.equals("false", ignoreCase = true)
                    ) {
                        booleans[entry.id] = entry.value.equals("true", ignoreCase = true)
                    }
                }
                CustomAbProps.Type.INTEGER -> {
                    entry.value.trim().toIntOrNull()?.let { integers[entry.id] = it }
                }
                CustomAbProps.Type.FLOAT -> {
                    entry.value.trim().toFloatOrNull()?.takeIf { it.isFinite() }?.let {
                        floats[entry.id] = it
                    }
                }
                CustomAbProps.Type.STRING,
                CustomAbProps.Type.JSON,
                CustomAbProps.Type.LIST -> {
                    strings[entry.id] = entry.value
                }
            }
        }
        return true
    }
}
