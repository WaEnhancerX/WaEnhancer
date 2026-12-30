package com.waenhancer.xposed.features.media

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.waenhancer.app.R
import com.waenhancer.utils.UiText
import com.waenhancer.xposed.core.BaseFeature
import com.waenhancer.xposed.core.devkit.DexSearchEngine
import de.robv.android.xposed.XC_MethodHook
import org.luckypray.dexkit.query.FindMethod
import org.luckypray.dexkit.query.matchers.MethodMatcher
import java.io.File
import java.io.IOException
import java.lang.reflect.Modifier
import java.util.concurrent.TimeUnit

/** Intercept the document worker before it measures, thumbnails and copies the attachment. */
class DocumentMetadataHook(ctx: Context, loader: ClassLoader, settings: SharedPreferences) :
    BaseFeature(ctx, loader, settings) {
    override val name = "Remove document image metadata"
    private val pendingUri = ThreadLocal<Uri>()
    private val directory by lazy { File(context.cacheDir, "waex-document-images") }

    override fun hook() {
        if (!isEnabled("remove_document_metadata")) return
        try {
            installDocumentWorker()
        } catch (failure: Throwable) {
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, UiText.get(R.string.document_metadata_unavailable,
                    "EXIF removal is unavailable. Documents may include location data."), Toast.LENGTH_LONG).show()
            }
            throw failure
        }
    }

    private fun installDocumentWorker() {
        val targets = DexSearchEngine.getInstance().findMethodsWithCache(
            context, classLoader, "waex_document_input_v1"
        ) { dex, loader ->
            val worker = dex.findMethod(FindMethod.create().matcher(MethodMatcher.create()
                .addUsingString("prepareDocumentMessage")
                .addUsingString("SendDocumentAsyncTask/doInBackground/exception")))
                .singleOrNull { it.isMethod && it.returnTypeName == "java.lang.Object" }
                ?: return@findMethodsWithCache null
            val resolve = worker.invokes.singleOrNull {
                it.isMethod && it.returnTypeName == "java.io.File" &&
                    it.paramTypeNames == listOf("android.net.Uri", "boolean")
            } ?: return@findMethodsWithCache null
            arrayOf(worker.getMethodInstance(loader), resolve.getMethodInstance(loader))
        }
        check(targets?.size == 2) { "Document input unavailable on this version" }
        val (worker, resolve) = requireNotNull(targets)
        val fields = worker.declaringClass.declaredFields.filterNot { Modifier.isStatic(it.modifiers) }
        val uri = fields.single { it.type == Uri::class.java }.apply { isAccessible = true }
        val supplied = fields.single { it.type == File::class.java }.apply { isAccessible = true }

        // This resolver is shared with other media. Only handle the exact document being sent.
        XposedBridge.hookMethod(resolve, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                val expected = pendingUri.get() ?: return
                if (expected != param.args[0] || param.hasThrowable()) return
                val source = param.result as? File ?: return
                pendingUri.remove()
                try {
                    param.result = prepare(source)
                } catch (failure: Exception) {
                    param.throwable = blocked()
                }
            }
        })
        XposedBridge.hookMethod(worker, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (!isEnabled("remove_document_metadata")) return
                try {
                    val file = supplied.get(param.thisObject) as? File
                    if (file == null) {
                        pendingUri.set(requireNotNull(uri.get(param.thisObject) as? Uri))
                    } else {
                        val clean = prepare(file)
                        if (clean != file) {
                            param.setObjectExtra("waex.document.original", file)
                            supplied.set(param.thisObject, clean)
                        }
                    }
                } catch (failure: Exception) {
                    // This worker delivers IOExceptions as results to its normal failure handler.
                    param.result = blocked()
                }
            }

            override fun afterHookedMethod(param: MethodHookParam) {
                pendingUri.remove()
                val original = param.getObjectExtra("waex.document.original") as? File ?: return
                supplied.set(param.thisObject, original)
            }
        })
    }

    private fun prepare(source: File): File {
        check(Looper.myLooper() != Looper.getMainLooper())
        val copy = DocumentImages.clean(source, directory)
        if (copy != source) {
            // The uploader may retain this path after the worker returns.
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
            directory.listFiles()?.forEach {
                if (it != copy && it.name.startsWith("document-") && it.lastModified() in 1 until cutoff) it.delete()
            }
        }
        return copy
    }

    private fun blocked(): IOException {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, UiText.get(R.string.document_metadata_error,
                "Could not safely prepare the document. Sending stopped."), Toast.LENGTH_LONG).show()
        }
        return IOException("Document metadata processing failed")
    }
}
