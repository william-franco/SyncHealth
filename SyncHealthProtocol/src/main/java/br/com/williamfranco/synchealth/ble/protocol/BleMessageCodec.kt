package br.com.williamfranco.synchealth.ble.protocol

import br.com.williamfranco.synchealth.core.models.ActiveWorkoutState
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.HeartRateState
import br.com.williamfranco.synchealth.core.models.HydrationState
import br.com.williamfranco.synchealth.core.models.SleepState
import br.com.williamfranco.synchealth.core.models.StepsState
import br.com.williamfranco.synchealth.core.models.SyncAck
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class BleMessageCodec(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    },
) {
    fun encodeGoals(goals: DailyGoals): ByteArray = json.encodeToString(goals).toByteArray()
    fun decodeGoals(bytes: ByteArray): DailyGoals = json.decodeFromString(String(bytes))
    fun encodeStepsState(state: StepsState): ByteArray = json.encodeToString(state).toByteArray()
    fun decodeStepsState(bytes: ByteArray): StepsState = json.decodeFromString(String(bytes))
    fun encodeHydrationState(state: HydrationState): ByteArray = json.encodeToString(state).toByteArray()
    fun decodeHydrationState(bytes: ByteArray): HydrationState = json.decodeFromString(String(bytes))
    fun encodeHeartRateState(state: HeartRateState): ByteArray = json.encodeToString(state).toByteArray()
    fun decodeHeartRateState(bytes: ByteArray): HeartRateState = json.decodeFromString(String(bytes))
    fun encodeSleepState(state: SleepState): ByteArray = json.encodeToString(state).toByteArray()
    fun decodeSleepState(bytes: ByteArray): SleepState = json.decodeFromString(String(bytes))
    fun encodeWorkoutState(state: ActiveWorkoutState): ByteArray = json.encodeToString(state).toByteArray()
    fun decodeWorkoutState(bytes: ByteArray): ActiveWorkoutState = json.decodeFromString(String(bytes))
    fun encodeEvent(event: SyncEvent): ByteArray = json.encodeToString(event).toByteArray()
    fun decodeEvent(bytes: ByteArray): SyncEvent = json.decodeFromString(String(bytes))
    fun encodeAck(ack: SyncAck): ByteArray = json.encodeToString(ack).toByteArray()
    fun decodeAck(bytes: ByteArray): SyncAck = json.decodeFromString(String(bytes))
}
