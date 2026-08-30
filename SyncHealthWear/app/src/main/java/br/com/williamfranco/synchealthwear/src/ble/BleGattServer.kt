package br.com.williamfranco.synchealthwear.src.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.content.Context
import android.os.ParcelUuid
import br.com.williamfranco.synchealthwear.src.ble.BleConnectionStateMachine
import br.com.williamfranco.synchealthwear.src.ble.BleTransport
import br.com.williamfranco.synchealth.ble.protocol.BleMessageCodec
import br.com.williamfranco.synchealth.ble.protocol.BleUuids
import br.com.williamfranco.synchealthwear.src.ble.PendingMessageQueue
import br.com.williamfranco.synchealth.core.ble.BleConnectionStatus
import br.com.williamfranco.synchealth.core.ble.BleError
import br.com.williamfranco.synchealth.core.models.ActiveWorkoutState
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.HeartRateState
import br.com.williamfranco.synchealth.core.models.HydrationState
import br.com.williamfranco.synchealth.core.models.SleepState
import br.com.williamfranco.synchealth.core.models.StepsState
import br.com.williamfranco.synchealth.core.models.SyncAck
import br.com.williamfranco.synchealth.core.sync.AckListener
import br.com.williamfranco.synchealth.core.sync.ConnectionStateListener
import br.com.williamfranco.synchealth.core.sync.PendingSyncMessage
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealth.core.sync.SyncEventListener
import br.com.williamfranco.synchealth.core.sync.SyncMessageType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

@SuppressLint("MissingPermission")
class BleGattServer(
    private val context: Context,
    private val codec: BleMessageCodec = BleMessageCodec(),
    private val pendingQueue: PendingMessageQueue,
    private val stateMachine: BleConnectionStateMachine,
) : BleTransport {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val eventListeners = CopyOnWriteArrayList<SyncEventListener>()
    private val connectionListeners = CopyOnWriteArrayList<ConnectionStateListener>()
    private val ackListeners = CopyOnWriteArrayList<AckListener>()
    private val json = Json { ignoreUnknownKeys = true }

    private var gattServer: BluetoothGattServer? = null
    private var connectedDevice: BluetoothDevice? = null

    private lateinit var eventsChar: BluetoothGattCharacteristic
    private lateinit var goalsChar: BluetoothGattCharacteristic
    private lateinit var stepsChar: BluetoothGattCharacteristic
    private lateinit var hydrationChar: BluetoothGattCharacteristic
    private lateinit var heartRateChar: BluetoothGattCharacteristic
    private lateinit var sleepChar: BluetoothGattCharacteristic
    private lateinit var workoutChar: BluetoothGattCharacteristic
    private lateinit var ackChar: BluetoothGattCharacteristic

    override val isConnected: StateFlow<Boolean> = stateMachine.isConnected
    override val connectionStatus: StateFlow<BleConnectionStatus> = stateMachine.status

    private val serverCallback = object : BluetoothGattServerCallback() {
        override fun onConnectionStateChange(device: BluetoothDevice, status: Int, newState: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS && newState != BluetoothProfile.STATE_CONNECTED) {
                stateMachine.onFailed(BleError.GattError(status))
            }
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    connectedDevice = device
                    stateMachine.onConnected()
                    notifyConnection(true)
                    scope.launch { flushPendingQueue() }
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    connectedDevice = null
                    stateMachine.onDisconnected()
                    notifyConnection(false)
                    startAdvertising()
                }
            }
        }

        override fun onCharacteristicWriteRequest(
            device: BluetoothDevice,
            requestId: Int,
            characteristic: BluetoothGattCharacteristic,
            preparedWrite: Boolean,
            responseNeeded: Boolean,
            offset: Int,
            value: ByteArray,
        ) {
            handleIncoming(characteristic.uuid, value)
            if (responseNeeded) {
                gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value)
            }
        }
    }

    fun start() {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        gattServer = manager.openGattServer(context, serverCallback)
        setupService()
        startAdvertising()
    }

    fun stop() {
        bluetoothAdapter()?.bluetoothLeAdvertiser?.stopAdvertising(advertiseCallback)
        gattServer?.close()
        gattServer = null
        stateMachine.onDisconnected()
    }

    override fun retryNow() { startAdvertising() }

    override suspend fun sendEvent(event: SyncEvent) {
        enqueueOrNotify(SyncMessageType.EVENT, extractEventId(event), json.encodeToString(event), eventsChar, codec.encodeEvent(event))
    }

    override suspend fun sendGoals(goals: DailyGoals) {
        enqueueOrNotify(SyncMessageType.GOALS, "goals-${goals.updatedAt}", json.encodeToString(goals), goalsChar, codec.encodeGoals(goals))
    }

    override suspend fun sendStepsState(state: StepsState) {
        enqueueOrNotify(SyncMessageType.STEPS_STATE, "steps-${state.updatedAt}", json.encodeToString(state), stepsChar, codec.encodeStepsState(state))
    }

    override suspend fun sendHydrationState(state: HydrationState) {
        enqueueOrNotify(SyncMessageType.HYDRATION_STATE, "hyd-${state.updatedAt}", json.encodeToString(state), hydrationChar, codec.encodeHydrationState(state))
    }

    override suspend fun sendHeartRateState(state: HeartRateState) {
        enqueueOrNotify(SyncMessageType.HEART_RATE_STATE, "hr-${state.updatedAt}", json.encodeToString(state), heartRateChar, codec.encodeHeartRateState(state))
    }

    override suspend fun sendSleepState(state: SleepState) {
        enqueueOrNotify(SyncMessageType.SLEEP_STATE, "sleep-${state.updatedAt}", json.encodeToString(state), sleepChar, codec.encodeSleepState(state))
    }

    override suspend fun sendWorkoutState(state: ActiveWorkoutState) {
        enqueueOrNotify(SyncMessageType.WORKOUT_STATE, "workout-${state.updatedAt}", json.encodeToString(state), workoutChar, codec.encodeWorkoutState(state))
    }

    override suspend fun sendAck(ack: SyncAck) {
        enqueueOrNotify(SyncMessageType.ACK, ack.eventId, json.encodeToString(ack), ackChar, codec.encodeAck(ack))
    }

    override suspend fun flushPendingQueue() {
        val pending = pendingQueue.getAll()
        stateMachine.onSyncing(pending.size)
        pending.forEach { message ->
            val char = characteristicFor(message.type) ?: return@forEach
            if (notifyCharacteristic(char, message.payload.toByteArray())) pendingQueue.remove(message.id)
            else if (!pendingQueue.incrementRetry(message.id)) stateMachine.onFailed(BleError.MaxRetriesExceeded)
        }
        stateMachine.updatePendingCount(pendingQueue.getAll().size)
    }

    override fun addEventListener(listener: SyncEventListener) { eventListeners.add(listener) }
    override fun removeEventListener(listener: SyncEventListener) { eventListeners.remove(listener) }
    override fun addConnectionListener(listener: ConnectionStateListener) { connectionListeners.add(listener) }
    override fun removeConnectionListener(listener: ConnectionStateListener) { connectionListeners.remove(listener) }
    override fun addAckListener(listener: AckListener) { ackListeners.add(listener) }
    override fun removeAckListener(listener: AckListener) { ackListeners.remove(listener) }

    private suspend fun enqueueOrNotify(type: SyncMessageType, id: String, payload: String, char: BluetoothGattCharacteristic, bytes: ByteArray) {
        if (!notifyCharacteristic(char, bytes)) {
            pendingQueue.enqueue(PendingSyncMessage(id = id, type = type.name, payload = payload))
            stateMachine.updatePendingCount(pendingQueue.getAll().size)
        }
    }

    private fun setupService() {
        eventsChar = createCharacteristic(BleUuids.EVENTS)
        goalsChar = createCharacteristic(BleUuids.DAILY_GOALS)
        stepsChar = createCharacteristic(BleUuids.STEPS_STATE)
        hydrationChar = createCharacteristic(BleUuids.HYDRATION_STATE)
        heartRateChar = createCharacteristic(BleUuids.HEART_RATE_STATE)
        sleepChar = createCharacteristic(BleUuids.SLEEP_STATE)
        workoutChar = createCharacteristic(BleUuids.WORKOUT_STATE)
        ackChar = createCharacteristic(BleUuids.SYNC_ACK)
        val service = BluetoothGattService(BleUuids.SERVICE, BluetoothGattService.SERVICE_TYPE_PRIMARY).apply {
            listOf(eventsChar, goalsChar, stepsChar, hydrationChar, heartRateChar, sleepChar, workoutChar, ackChar)
                .forEach { addCharacteristic(it) }
        }
        gattServer?.addService(service)
    }

    private fun createCharacteristic(uuid: UUID) = BluetoothGattCharacteristic(
        uuid,
        BluetoothGattCharacteristic.PROPERTY_READ or BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_NOTIFY,
        BluetoothGattCharacteristic.PERMISSION_READ or BluetoothGattCharacteristic.PERMISSION_WRITE,
    ).apply {
        addDescriptor(BluetoothGattDescriptor(
            UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"),
            BluetoothGattDescriptor.PERMISSION_READ or BluetoothGattDescriptor.PERMISSION_WRITE,
        ))
    }

    private fun startAdvertising() {
        stateMachine.onScanning()
        val adapter = bluetoothAdapter() ?: return
        val advertiser = adapter.bluetoothLeAdvertiser ?: return
        val settings = AdvertiseSettings.Builder().setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY).setConnectable(true).build()
        val data = AdvertiseData.Builder().setIncludeDeviceName(true).addServiceUuid(ParcelUuid(BleUuids.SERVICE)).build()
        advertiser.startAdvertising(settings, data, advertiseCallback)
    }

    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartFailure(errorCode: Int) {
            stateMachine.onFailed(BleError.AdvertisingFailed(errorCode))
        }
    }

    private fun notifyCharacteristic(characteristic: BluetoothGattCharacteristic, value: ByteArray): Boolean {
        val device = connectedDevice ?: return false
        characteristic.value = value
        return gattServer?.notifyCharacteristicChanged(device, characteristic, false) == true
    }

    private fun characteristicFor(type: String): BluetoothGattCharacteristic? = when (SyncMessageType.valueOf(type)) {
        SyncMessageType.EVENT -> eventsChar
        SyncMessageType.GOALS -> goalsChar
        SyncMessageType.STEPS_STATE -> stepsChar
        SyncMessageType.HYDRATION_STATE -> hydrationChar
        SyncMessageType.HEART_RATE_STATE -> heartRateChar
        SyncMessageType.SLEEP_STATE -> sleepChar
        SyncMessageType.WORKOUT_STATE -> workoutChar
        SyncMessageType.ACK -> ackChar
    }

    private fun handleIncoming(uuid: UUID, value: ByteArray) {
        runCatching {
            when (uuid) {
                BleUuids.EVENTS -> eventListeners.forEach { it.onSyncEvent(codec.decodeEvent(value)) }
                BleUuids.DAILY_GOALS -> eventListeners.forEach { it.onSyncEvent(SyncEvent.GoalsUpdated(codec.decodeGoals(value))) }
                BleUuids.SYNC_ACK -> ackListeners.forEach { it.onAckReceived(codec.decodeAck(value).eventId) }
                else -> Unit
            }
        }
    }

    private fun notifyConnection(connected: Boolean) {
        connectionListeners.forEach { it.onConnectionStateChanged(connected) }
    }

    private fun bluetoothAdapter(): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        return manager.adapter
    }

    private fun extractEventId(event: SyncEvent): String = when (event) {
        is SyncEvent.HydrationLogged -> event.entry.id
        is SyncEvent.HeartRateRecorded -> event.entry.id
        is SyncEvent.StepsUpdated -> event.entry.id
        is SyncEvent.GoalsUpdated -> "goals-${event.goals.updatedAt}"
        is SyncEvent.DailyProgressSnapshot -> "progress-${event.progress.updatedAt}"
        is SyncEvent.SleepSessionRecorded -> event.session.id
        is SyncEvent.WorkoutStarted -> event.session.id
        is SyncEvent.WorkoutUpdated -> "${event.session.id}-${event.session.timestamp}"
        is SyncEvent.WorkoutCompleted -> event.session.id
    }
}
