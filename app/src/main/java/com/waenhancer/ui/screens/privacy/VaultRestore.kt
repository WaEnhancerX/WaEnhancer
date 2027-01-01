package com.waenhancer.ui.screens.privacy

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.ResultReceiver
import com.waenhancer.app.R
import com.waenhancer.licensing.ProFeatureGate
import com.waenhancer.licensing.features.vault.VaultMedia
import com.waenhancer.utils.UiText
import com.waenhancer.xposed.core.db.MessageRestore
import com.waenhancer.xposed.core.db.PreservedMessageStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

internal data class VaultRestoreRequest(val id: Long, val media: Boolean)

internal suspend fun prepareVaultRestore(context: Context, id: Long) = withContext(Dispatchers.IO) {
    runCatching {
        PreservedMessageStore.getInstance(context).restoreCopy(id)?.let {
            VaultRestoreRequest(id, !MessageRestore.isTextOnly(it.bytes))
        }
    }.getOrNull()
}

private const val CLEANUP_FAILED = 6
private val cleanupScope = CoroutineScope(Dispatchers.IO)

internal suspend fun restoreVaultMessage(context: Context, request: VaultRestoreRequest): String {
    val result = withContext(Dispatchers.IO) {
        try {
            val store = PreservedMessageStore.getInstance(context)
            val copy = store.restoreCopy(request.id) ?: return@withContext null
            val media = !MessageRestore.isTextOnly(copy.bytes)
            if (request.media != media) return@withContext MessageRestore.FAILED
            if (media && !ProFeatureGate.isEntitled(context, ProFeatureGate.VAULT_MEDIA)) {
                return@withContext MessageRestore.PRO_REQUIRED
            }
            val hasVaultMedia = media && JSONObject(String(copy.bytes, Charsets.UTF_8)).let { data ->
                val message = data.getJSONObject("message")
                VaultMedia.hasCopy(context, data.getString("chat"), message.getString("key_id"),
                    message.getInt("from_me") == 1)
            }
            val reply = CompletableDeferred<Int>()
            val callback = object : ResultReceiver(null) {
                override fun onReceiveResult(resultCode: Int, resultData: Bundle?) {
                    if (resultCode != MessageRestore.RESTORED) {
                        reply.complete(resultCode)
                        return
                    }
                    // The chat may already be closed when WhatsApp confirms its transaction.
                    cleanupScope.launch {
                        val cleaned = runCatching {
                            val removed = store.removeRestored(request.id, copy) ?: return@runCatching false
                            !hasVaultMedia || VaultMedia.removeCopy(context, removed.jid, removed.messageId, removed.sent)
                        }.getOrDefault(false)
                        reply.complete(if (cleaned) MessageRestore.RESTORED else CLEANUP_FAILED)
                    }
                }
            }
            context.sendBroadcast(Intent(MessageRestore.ACTION).setPackage(copy.target)
                .addFlags(Intent.FLAG_RECEIVER_REGISTERED_ONLY or Intent.FLAG_RECEIVER_FOREGROUND)
                .putExtra("allowMedia", media)
                .putExtra("hasVaultMedia", hasVaultMedia)
                .putExtra("snapshot", copy.bytes).putExtra("reply", callback))
            withTimeoutOrNull(8000) { reply.await() } ?: 0
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            MessageRestore.FAILED
        }
    }
    return when (result) {
        null -> missingRestoreMessage()
        0 -> UiText.get(R.string.vault_restore_timeout, "No confirmation. Open WhatsApp with WAEX active and check the chat before retrying.")
        MessageRestore.RESTORED -> UiText.get(R.string.vault_restored, "Message restored. Reopen the chat to see it.")
        MessageRestore.EXISTS -> UiText.get(R.string.vault_restore_exists, "This message is already in the chat.")
        MessageRestore.WRONG_ACCOUNT -> UiText.get(R.string.vault_restore_account, "Open the original WhatsApp account and try again.")
        MessageRestore.PRO_REQUIRED -> UiText.get(R.string.vault_restore_pro, "Restoring media requires Pro.")
        MessageRestore.MEDIA_UNAVAILABLE -> UiText.get(R.string.vault_restore_media_missing, "WhatsApp cannot access the original media file. Your vault copy was kept.")
        CLEANUP_FAILED -> UiText.get(R.string.vault_restore_cleanup_failed, "Message restored, but vault cleanup could not be completed.")
        else -> UiText.get(R.string.vault_restore_failed, "Could not restore the message. The vault copy is still available.")
    }
}

internal fun missingRestoreMessage() = UiText.get(R.string.vault_restore_missing,
    "This copy lacks the original message or account details needed to restore it.")
