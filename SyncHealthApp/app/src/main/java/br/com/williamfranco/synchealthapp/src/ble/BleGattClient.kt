package br.com.williamfranco.synchealthapp.src.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.ParcelUuid
import br.com.williamfranco.synchealthapp.src.ble.BleConnectionStateMachine
import br.com.williamfranco.synchealthapp.src.ble.BleTransport
import br.com.williamfranco.synchealth.ble.protocol.BleMessageCodec
import br.com.williamfranco.synchealth.ble.protocol.BleUuids
import br.com.williamfranco.synchealthapp.src.ble.PendingMessageQueue
import br.com.williamfranco.synchealthapp.src.ble.PairedDeviceStore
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
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.coroutines.resume

@SuppressLint("MissingPermission")
class BleGattClient(
    private val context: Context,
    private val codec: BleMessageCodec = BleMessageCodec(),
    private val pendingQueue: PendingMessageQueue,
    private val stateMachine: BleConnectionStateMachine,
    private val pairedDeviceStore: PairedDeviceStore,
) : BleTransport {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val eventListeners = CopyOnWriteArrayList<SyncEventListener>()
    private val connectionListeners = CopyOnWriteArrayList<ConnectionStateListener>()
    private val ackListeners = CopyOnWriteArrayList<AckListener>()
    private val json = Json { ignoreUnknownKeys = true }
    private val writeCallbacks = ConcurrentHashMap<Int, (Boolean) -> Unit>()

    private var bluetoothGatt: BluetoothGatt? = null
    private var eventsChar: BluetoothGattCharacteristic? = null
    private var goalsChar: BluetoothGattCharacteristic? = null
    private var stepsChar: BluetoothGattCharacteristic? = null
    private var hydrationChar: BluetoothGattCharacteristic? = null
    private var heartRateChar: BluetoothGattCharacteristic? = null
    private var sleepChar: BluetoothGattCharacteristic? = null
    private var workoutChar: BluetoothGattCharacteristic? = null
    private var ackChar: BluetoothGattCharacteristic? = null

    override val isConnected: StateFlow<Boolean> = stateMachine.isConnected
    override val connectionStatus: StateFlow<BleConnectionStatus> = stateMachine.status

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS && newState != BluetoothProfile.STATE_CONNECTED) {
                stateMachine.onFailed(BleError.GattError(status))
            }
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    stateMachine.onConnected()
                    notifyConnection(true)
                    scope.launch { pairedDeviceStore.saveAddress(gatt.device.address) }
                    gatt.requestMtu(517)
                    gatt.discoverServices()
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    stateMachine.onDisconnected()
                    notifyConnection(false)
                    scope.launch { scheduleReconnect() }
                }
            }
        }

        override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) gatt.discoverServices()
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                stateMachine.onFailed(BleError.GattError(status))
                return
            }
            val service = gatt.getService(BleUuids.SERVICE) ?: return
            eventsChar = service.getCharacteristic(BleUuids.EVENTS)
            goalsChar = service.getCharacteristic(BleUuids.DAILY_GOALS)
            stepsChar = service.getCharacteristic(BleUuids.STEPS_STATE)
            hydrationChar = service.getCharacteristic(BleUuids.HYDRATION_STATE)
            heartRateChar = service.getCharacteristic(BleUuids.HEART_RATE_STATE)
            sleepChar = service.getCharacteristic(BleUuids.SLEEP_STATE)
            workoutChar = service.getCharacteristic(BleUuids.WORKOUT_STATE)
            ackChar = service.getCharacteristic(BleUuids.SYNC_ACK)
            listOf(eventsChar, stepsChar, hydrationChar, heartRateChar, sleepChar, workoutChar, goalsChar)
                .forEach { enableNotifications(gatt, it) }
            scope.launch {
                stateMachine.onSyncing(pendingQueue.count())
                flushPendingQueue()
                stateMachine.onConnected()
            }
        }

        override fun onCharacteristicWrite(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            writeCallbacks.remove(characteristic.hashCode())?.invoke(status == BluetoothGatt.GATT_SUCCESS)
        }

        @Deprecated("Deprecated in API 33")
        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            handleIncoming(characteristic.uuid, characteristic.value ?: return)
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
            handleIncoming(characteristic.uuid, value)
        }
    }

    fun startScanning() {
        scope.launch {
            val lastAddress = pairedDeviceStore.getAddress()
            if (lastAddress != null) {
                val device = bluetoothAdapter()?.getRemoteDevice(lastAddress)
                if (device != null) {
                    stateMachine.onConnecting()
                    connect(device)
                    return@launch
                }
            }
            startGenericScan()
        }
    }

    private fun startGenericScan() {
        val adapter = bluetoothAdapter() ?: return
        val scanner = adapter.bluetoothLeScanner ?: return
        stateMachine.onScanning()
        val filter = ScanFilter.Builder().setServiceUuid(ParcelUuid(BleUuids.SERVICE)).build()
        val settings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
        scanner.startScan(listOf(filter), settings, scanCallback)
    }

    fun stopScanning() {
        bluetoothAdapter()?.bluetoothLeScanner?.stopScan(scanCallback)
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            stopScanning()
            stateMachine.onConnecting()
            connect(result.device)
        }
    }

    fun connect(device: BluetoothDevice) {
        bluetoothGatt?.close()
        bluetoothGatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
    }

    override fun retryNow() {
        scope.launch {
            stopScanning()
            disconnect()
            startScanning()
        }
    }

    override suspend fun sendEvent(event: SyncEvent) {
        enqueueOrSend(SyncMessageType.EVENT, extractEventId(event), json.encodeToString(event), eventsChar, codec.encodeEvent(event))
    }

    override suspend fun sendGoals(goals: DailyGoals) {
        enqueueOrSend(SyncMessageType.GOALS, "goals-${goals.updatedAt}", json.encodeToString(goals), goalsChar, codec.encodeGoals(goals))
    }

    override suspend fun sendStepsState(state: StepsState) {
        enqueueOrSend(SyncMessageType.STEPS_STATE, "steps-${state.updatedAt}", json.encodeToString(state), stepsChar, codec.encodeStepsState(state))
    }

    override suspend fun sendHydrationState(state: HydrationState) {
        enqueueOrSend(SyncMessageType.HYDRATION_STATE, "hyd-${state.updatedAt}", json.encodeToString(state), hydrationChar, codec.encodeHydrationState(state))
    }

    override suspend fun sendHeartRateState(state: HeartRateState) {
        enqueueOrSend(SyncMessageType.HEART_RATE_STATE, "hr-${state.updatedAt}", json.encodeToString(state), heartRateChar, codec.encodeHeartRateState(state))
    }

    override suspend fun sendSleepState(state: SleepState) {
        enqueueOrSend(SyncMessageType.SLEEP_STATE, "sleep-${state.updatedAt}", json.encodeToString(state), sleepChar, codec.encodeSleepState(state))
    }

    override suspend fun sendWorkoutState(state: ActiveWorkoutState) {
        enqueueOrSend(SyncMessageType.WORKOUT_STATE, "workout-${state.updatedAt}", json.encodeToString(state), workoutChar, codec.encodeWorkoutState(state))
    }

    override suspend fun sendAck(ack: SyncAck) {
        enqueueOrSend(SyncMessageType.ACK, ack.eventId, json.encodeToString(ack), ackChar, codec.encodeAck(ack))
    }

    override suspend fun flushPendingQueue() {
        val pending = pendingQueue.getAll()
        stateMachine.onSyncing(pending.size)
        pending.forEach { message ->
            val char = characteristicFor(message.type) ?: return@forEach
            val success = writeCharacteristic(char, message.payload.toByteArray())
            if (success) pendingQueue.remove(message.id)
            else if (!pendingQueue.incrementRetry(message.id)) stateMachine.onFailed(BleError.MaxRetriesExceeded)
        }
        val remaining = pendingQueue.getAll()
        stateMachine.updatePendingCount(remaining.size)
    }

    override fun addEventListener(listener: SyncEventListener) { eventListeners.add(listener) }
    override fun removeEventListener(listener: SyncEventListener) { eventListeners.remove(listener) }
    override fun addConnectionListener(listener: ConnectionStateListener) { connectionListeners.add(listener) }
    override fun removeConnectionListener(listener: ConnectionStateListener) { connectionListeners.remove(listener) }
    override fun addAckListener(listener: AckListener) { ackListeners.add(listener) }
    override fun removeAckListener(listener: AckListener) { ackListeners.remove(listener) }

    fun disconnect() {
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        stateMachine.onDisconnected()
    }

    private suspend fun enqueueOrSend(type: SyncMessageType, id: String, payload: String, char: BluetoothGattCharacteristic?, bytes: ByteArray) {
        if (!writeCharacteristic(char, bytes)) {
            pendingQueue.enqueue(PendingSyncMessage(id = id, type = type.name, payload = payload))
            stateMachine.updatePendingCount(pendingQueue.getAll().size)
        }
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

    private fun enableNotifications(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic?) {
        characteristic ?: return
        gatt.setCharacteristicNotification(characteristic, true)
        val descriptor = characteristic.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")) ?: return
        descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
        gatt.writeDescriptor(descriptor)
    }

    private suspend fun writeCharacteristic(characteristic: BluetoothGattCharacteristic?, value: ByteArray): Boolean {
        val gatt = bluetoothGatt ?: return false
        val target = characteristic ?: return false
        if (!isConnected.value) return false
        return withTimeoutOrNull(5_000L) {
            suspendCancellableCoroutine { continuation ->
                target.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                target.value = value
                writeCallbacks[target.hashCode()] = { success -> continuation.resume(success) }
                val started = gatt.writeCharacteristic(target)
                if (!started) {
                    writeCallbacks.remove(target.hashCode())
                    continuation.resume(false)
                }
            }
        } ?: false.also { stateMachine.onFailed(BleError.WriteTimeout) }
    }

    private suspend fun scheduleReconnect() {
        kotlinx.coroutines.delay(2_000)
        startScanning()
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
