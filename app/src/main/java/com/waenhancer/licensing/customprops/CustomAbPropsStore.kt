 // Modified for Yamikaze
package com.waenhancer.licensing.customprops

/**
 * Storage contract consumed by Custom AB Props management screens.
 */
interface CustomAbPropsStore {
    fun getBoolean(key: String, defaultValue: Boolean): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun getString(key: String, defaultValue: String?): String?
    fun putString(key: String, value: String?)
}
