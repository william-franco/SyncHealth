package br.com.williamfranco.synchealthwear.src.ble

import br.com.williamfranco.synchealth.core.ble.BleConnectionStatus
import br.com.williamfranco.synchealth.core.models.ActiveWorkoutState
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DailyProgress
import br.com.williamfranco.synchealth.core.models.HeartRateState
import br.com.williamfranco.synchealth.core.models.HydrationState
import br.com.williamfranco.synchealth.core.models.SleepState
import br.com.williamfranco.synchealth.core.models.StepsState
import br.com.williamfranco.synchealth.core.models.SyncAck
import br.com.williamfranco.synchealth.core.sync.AckListener
import br.com.williamfranco.synchealth.core.sync.ConnectionStateListener
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealth.core.sync.SyncEventListener
import kotlinx.coroutines.flow.StateFlow

interface BleTransport {
    val isConnected: StateFlow<Boolean>
    val connectionStatus: StateFlow<BleConnectionStatus>
    suspend fun sendEvent(event: SyncEvent)
    suspend fun sendGoals(goals: DailyGoals)
    suspend fun sendStepsState(state: StepsState)
    suspend fun sendHydrationState(state: HydrationState)
    suspend fun sendHeartRateState(state: HeartRateState)
    suspend fun sendSleepState(state: SleepState)
    suspend fun sendWorkoutState(state: ActiveWorkoutState)
    suspend fun sendAck(ack: SyncAck)
    suspend fun flushPendingQueue()
    fun retryNow()
    fun addEventListener(listener: SyncEventListener)
    fun removeEventListener(listener: SyncEventListener)
    fun addConnectionListener(listener: ConnectionStateListener)
    fun removeConnectionListener(listener: ConnectionStateListener)
    fun addAckListener(listener: AckListener)
    fun removeAckListener(listener: AckListener)
}

interface BleSyncEngine {
    val isConnected: StateFlow<Boolean>
    val connectionStatus: StateFlow<BleConnectionStatus>
    suspend fun publishEvent(event: SyncEvent)
    suspend fun publishGoals(goals: DailyGoals)
    suspend fun publishStepsState(state: StepsState)
    suspend fun publishHydrationState(state: HydrationState)
    suspend fun publishHeartRateState(state: HeartRateState)
    suspend fun publishSleepState(state: SleepState)
    suspend fun publishWorkoutState(state: ActiveWorkoutState)
    suspend fun acknowledgeEvent(eventId: String)
    suspend fun reconcileOnReconnect()
    fun retryConnection()
    fun addEventListener(listener: SyncEventListener)
    fun removeEventListener(listener: SyncEventListener)
    fun addAckListener(listener: AckListener)
    fun removeAckListener(listener: AckListener)
}

class BleSyncEngineImpl(
    private val transport: BleTransport,
) : BleSyncEngine {
    override val isConnected = transport.isConnected
    override val connectionStatus = transport.connectionStatus

    override suspend fun publishEvent(event: SyncEvent) = transport.sendEvent(event)
    override suspend fun publishGoals(goals: DailyGoals) = transport.sendGoals(goals)
    override suspend fun publishStepsState(state: StepsState) = transport.sendStepsState(state)
    override suspend fun publishHydrationState(state: HydrationState) = transport.sendHydrationState(state)
    override suspend fun publishHeartRateState(state: HeartRateState) = transport.sendHeartRateState(state)
    override suspend fun publishSleepState(state: SleepState) = transport.sendSleepState(state)
    override suspend fun publishWorkoutState(state: ActiveWorkoutState) = transport.sendWorkoutState(state)
    override suspend fun acknowledgeEvent(eventId: String) = transport.sendAck(SyncAck(eventId = eventId))
    override suspend fun reconcileOnReconnect() = transport.flushPendingQueue()
    override fun retryConnection() = transport.retryNow()
    override fun addEventListener(listener: SyncEventListener) = transport.addEventListener(listener)
    override fun removeEventListener(listener: SyncEventListener) = transport.removeEventListener(listener)
    override fun addAckListener(listener: AckListener) = transport.addAckListener(listener)
    override fun removeAckListener(listener: AckListener) = transport.removeAckListener(listener)
}

object ReconciliationPolicy {
    fun shouldApplyGoals(incoming: DailyGoals, current: DailyGoals?): Boolean =
        current == null || incoming.updatedAt >= current.updatedAt

    fun shouldApplyProgress(incoming: DailyProgress, current: DailyProgress?): Boolean =
        current == null || incoming.updatedAt >= current.updatedAt
}
