package com.waenhancer.xposed.features.media

import android.os.Bundle
import android.os.Parcelable
import android.view.View
import java.lang.reflect.Method
import java.lang.reflect.Modifier

/** Optimized builds may rename onViewCreated and reverse its parameters. */
internal class StickerDetailsBinding private constructor(
    val bind: Method,
    val viewIndex: Int,
    private val sticker: (Any) -> Any?
) {
    fun values(owner: Any): List<String> {
        val model = sticker(owner) ?: return emptyList()
        return model.javaClass.declaredFields.mapNotNull {
            if (it.type != String::class.java || Modifier.isStatic(it.modifiers)) return@mapNotNull null
            it.isAccessible = true
            it.get(model) as? String
        }
    }

    companion object {
        @Suppress("DEPRECATION")
        fun resolve(sheet: Class<*>): StickerDetailsBinding {
            val candidates = sheet.declaredMethods.filter {
                val args = it.parameterTypes
                !Modifier.isStatic(it.modifiers) && it.returnType == Void.TYPE &&
                    args.size == 2 && View::class.java in args && Bundle::class.java in args
            }
            val bind = candidates.singleOrNull { it.name == "onViewCreated" }
                ?: candidates.singleOrNull()
                ?: error("Sticker details view callback missing or ambiguous")
            val arguments = sheet.methods.firstOrNull {
                it.name == "requireArguments" && it.parameterCount == 0 && it.returnType == Bundle::class.java
            }
            val field = sheet.declaredFields.singleOrNull { field ->
                !Modifier.isStatic(field.modifiers) && Parcelable::class.java.isAssignableFrom(field.type) &&
                    field.type.declaredFields.count { it.type == String::class.java && !Modifier.isStatic(it.modifiers) } >= 5
            }?.apply { isAccessible = true }
            check(arguments != null || field != null) { "Sticker details model unavailable" }
            return StickerDetailsBinding(bind, bind.parameterTypes.indexOf(View::class.java)) { owner ->
                val args = arguments?.invoke(owner) as? Bundle
                args?.getParcelable<Parcelable>("arg_sticker") ?: field?.get(owner)
            }
        }
    }
}
