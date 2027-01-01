package com.waenhancer.xposed.core.db

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.sqlite.SQLiteDatabase
import android.os.Build
import android.os.ResultReceiver
import com.waenhancer.licensing.features.vault.VaultMedia
import java.io.File
import java.util.concurrent.Executors

class RestoreReceiver private constructor() : BroadcastReceiver() {
    companion object {
        private val worker = Executors.newSingleThreadExecutor()

        @JvmStatic
        fun register(context: Context, permission: String) {
            val filter = IntentFilter(MessageRestore.ACTION)
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(RestoreReceiver(), filter, permission, null, Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(RestoreReceiver(), filter, permission, null)
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != MessageRestore.ACTION || intent.`package` != context.packageName) return
        val callback = intent.getParcelableExtra<ResultReceiver>("reply") ?: return
        val snapshot = intent.getByteArrayExtra("snapshot") ?: return
        val pending = goAsync()
        worker.execute {
            try {
                val result = runCatching {
                    val account = MessageStore.findAccountDataDir(context)
                    val file = if (account.parentFile?.name == "accounts") {
                        File(account, "databases/msgstore.db")
                    } else MessageStore.findMsgstoreDbFile(context)
                    if (file == null || !file.isFile) return@runCatching MessageRestore.WRONG_ACCOUNT
                    // Never invoke Android's default delete-on-corruption handler on a host database.
                    SQLiteDatabase.openDatabase(file.path, null,
                        SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.NO_LOCALIZED_COLLATORS,
                        { throw IllegalStateException("Cannot open message store") }
                    ).use { db ->
                        MessageRestore.restore(db, snapshot, intent.getBooleanExtra("allowMedia", false)) { path ->
                            !intent.getBooleanExtra("hasVaultMedia", false) ||
                                VaultMedia.originalAvailable(context, db, path)
                        }
                    }
                }.getOrDefault(MessageRestore.FAILED)
                callback.send(result, null)
            } finally {
                pending.finish()
            }
        }
    }
}
