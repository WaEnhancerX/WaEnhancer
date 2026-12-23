package com.waenhancer.xposed.features.media

import android.content.Context
import android.content.SharedPreferences
import com.waenhancer.xposed.core.BaseFeature
import de.robv.android.xposed.XC_MethodHook
import android.media.MediaExtractor
import android.media.MediaFormat
import com.waenhancer.xposed.core.devkit.DexSearchEngine
import org.luckypray.dexkit.query.FindClass
import org.luckypray.dexkit.query.matchers.ClassMatcher
import java.io.File

class AudioCompatibilityHook(ctx: Context, loader: ClassLoader, settings: SharedPreferences) :
    BaseFeature(ctx, loader, settings) {
    override val name = "Video audio compatibility"

    override fun hook() {
        if (!isEnabled("transcode_unsupported_aac")) return
        val engine = DexSearchEngine.getInstance()
        engine.initialize(context)
        val bridge = requireNotNull(engine.bridge)
        val type = requireNotNull(engine.findClassWithCache(context, classLoader, "video.audio.params.v1") { dex, cl ->
            dex.findClass(FindClass.create().matcher(ClassMatcher.create()
                .addUsingString("shouldTranscodeAudio").addUsingString("isSkipAudioTrack")))
                .singleOrNull()?.getInstance(cl)
        })
        val info = requireNotNull(bridge.getMethodData(type.getDeclaredMethod("toString")))
        val names = info.usingStrings.filterNot { it == "enableAVSynchronizedTranscoding" || it == "sonicFactory" }
        val fields = names.zip(info.usingFields).associate { (label, access) ->
            label to access.field.getFieldInstance(classLoader).apply { isAccessible = true }
        }
        val input = fields.getValue("inputFile")
        val skip = fields.getValue("isSkipAudioTrack")
        val convert = fields.getValue("shouldTranscodeAudio")
        require(input.type == File::class.java && skip.type == Boolean::class.javaPrimitiveType &&
            convert.type == Boolean::class.javaPrimitiveType && skip != convert)
        XposedBridge.hookAllConstructors(type, object : XC_MethodHook() {
            override fun afterHookedMethod(p: MethodHookParam) {
                if (p.hasThrowable() || skip.getBoolean(p.thisObject) || convert.getBoolean(p.thisObject)) return
                val file = input.get(p.thisObject) as? File ?: return
                if (runCatching { needsConversion(file) }.getOrDefault(false)) convert.setBoolean(p.thisObject, true)
            }
        })
    }

    private fun needsConversion(file: File): Boolean {
        if (!file.isFile || file.length() == 0L) return false
        val reader = MediaExtractor()
        try {
            reader.setDataSource(file.absolutePath)
            for (i in 0 until reader.trackCount) {
                val track = reader.getTrackFormat(i)
                val mime = track.getString(MediaFormat.KEY_MIME) ?: continue
                if (!mime.startsWith("audio/")) continue
                if (mime != MediaFormat.MIMETYPE_AUDIO_AAC) return false
                val config = track.getByteBuffer("csd-0")?.duplicate()
                val profile = if (config != null && config.hasRemaining()) {
                    val first = config.get().toInt() and 255
                    if (first < 248) first shr 3
                    else 32 + (first and 7) * 8 + ((config.get().toInt() and 255) shr 5)
                } else track.getInteger(MediaFormat.KEY_AAC_PROFILE)
                return profile > 0 && profile !in listOf(1, 2, 5, 29)
            }
            return false
        } finally {
            reader.release()
        }
    }
}
