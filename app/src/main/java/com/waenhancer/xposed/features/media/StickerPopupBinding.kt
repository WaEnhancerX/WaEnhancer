package com.waenhancer.xposed.features.media

import android.view.View
import android.view.ViewGroup
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.lang.reflect.Modifier

/** Some builds rename both RecyclerView callbacks and the holder's itemView field. */
internal class StickerPopupBinding private constructor(
    val adapter: Field,
    val bind: Method,
    val item: Field
) {
    companion object {
        fun resolve(dropdown: Class<*>): StickerPopupBinding {
            val int = Int::class.javaPrimitiveType
            return dropdown.declaredFields.mapNotNull { field ->
                if (Modifier.isStatic(field.modifiers)) return@mapNotNull null
                val methods = field.type.declaredMethods.filterNot { Modifier.isStatic(it.modifiers) }
                val create = methods.singleOrNull {
                    it.parameterTypes.contentEquals(arrayOf(ViewGroup::class.java, int)) && !it.returnType.isPrimitive
                } ?: return@mapNotNull null
                val holder = create.returnType
                val bind = methods.singleOrNull {
                    it.parameterTypes.contentEquals(arrayOf(holder, int)) && it.returnType == Void.TYPE
                } ?: return@mapNotNull null
                val item = holder.declaredFields.singleOrNull {
                    it.type == View::class.java && Modifier.isFinal(it.modifiers) && !Modifier.isStatic(it.modifiers)
                } ?: return@mapNotNull null
                field.isAccessible = true
                item.isAccessible = true
                StickerPopupBinding(field, bind, item)
            }.single()
        }
    }
}
