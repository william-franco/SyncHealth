package br.com.williamfranco.synchealthwear

import android.app.Application
import androidx.work.Configuration
import br.com.williamfranco.synchealthwear.src.ble.BleGattServer
import br.com.williamfranco.synchealthwear.src.di.wearAppModule
import br.com.williamfranco.synchealthwear.src.services.WearSyncEventCoordinator
import br.com.williamfranco.synchealthwear.src.sensors.StepCounterSensorManager
import br.com.williamfranco.synchealthwear.src.features.steps.repositories.StepsRepository
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class SyncHealthWearApplication : Application(), Configuration.Provider {
    private val bleGattServer: BleGattServer by inject()
    private val stepCounterSensorManager: StepCounterSensorManager by inject()
    private val stepsRepository: StepsRepository by inject()

    private val syncCoordinator: WearSyncEventCoordinator by inject()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@SyncHealthWearApplication)
            modules(wearAppModule)
        }
        bleGattServer.start()
        syncCoordinator.start()
        stepCounterSensorManager.onStepsDetected = { delta ->
            kotlinx.coroutines.runBlocking {
                stepsRepository.addSteps(delta)
            }
        }
        stepCounterSensorManager.start()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()
}
