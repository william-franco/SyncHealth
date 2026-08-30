package br.com.williamfranco.synchealthwear.src.ble

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.com.williamfranco.synchealth.core.ble.BleError
import br.com.williamfranco.synchealth.core.sync.PendingSyncMessage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.pendingQueueDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "synchealth_pending_queue",
)

class PendingMessageQueue(
    private val context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true },
    private val maxRetries: Int = 10,
) {
    private val queueKey = stringPreferencesKey("pending_messages")
    private val deadLetterKey = stringPreferencesKey("dead_letters")

    suspend fun enqueue(message: PendingSyncMessage) {
        val current = getAll().toMutableList()
        current.removeAll { it.id == message.id }
        current.add(message)
        saveAll(current)
    }

    suspend fun getAll(): List<PendingSyncMessage> = decodeList(queueKey)

    suspend fun getDeadLetters(): List<PendingSyncMessage> = decodeList(deadLetterKey)

    suspend fun remove(messageId: String) {
        saveAll(getAll().filterNot { it.id == messageId })
    }

    suspend fun incrementRetry(messageId: String): Boolean {
        val updated = getAll().map { message ->
            if (message.id == messageId) message.copy(retryCount = message.retryCount + 1) else message
        }
        val target = updated.find { it.id == messageId } ?: return false
        if (target.retryCount >= maxRetries) {
            moveToDeadLetter(target)
            return false
        }
        saveAll(updated)
        return true
    }

    suspend fun clear() = saveAll(emptyList())

    suspend fun count(): Int = getAll().size

    private suspend fun moveToDeadLetter(message: PendingSyncMessage) {
        val remaining = getAll().filterNot { it.id == message.id }
        saveAll(remaining)
        val dead = getDeadLetters().toMutableList()
        dead.add(message)
        context.pendingQueueDataStore.edit { prefs ->
            prefs[deadLetterKey] = json.encodeToString(ListSerializer(PendingSyncMessage.serializer()), dead)
        }
    }

    private suspend fun decodeList(key: Preferences.Key<String>): List<PendingSyncMessage> {
        val raw = context.pendingQueueDataStore.data.map { prefs -> prefs[key].orEmpty() }.first()
        if (raw.isBlank()) return emptyList()
        return json.decodeFromString(ListSerializer(PendingSyncMessage.serializer()), raw)
    }

    private suspend fun saveAll(messages: List<PendingSyncMessage>) {
        context.pendingQueueDataStore.edit { prefs ->
            prefs[queueKey] = json.encodeToString(ListSerializer(PendingSyncMessage.serializer()), messages)
        }
    }
}

fun BleError.message(): String = when (this) {
    BleError.ScanTimeout -> "Tempo de scan esgotado"
    is BleError.GattError -> "Erro GATT: $status"
    BleError.WriteTimeout -> "Timeout ao escrever characteristic"
    is BleError.AdvertisingFailed -> "Falha no advertising: $errorCode"
    BleError.MaxRetriesExceeded -> "Máximo de tentativas excedido"
}
