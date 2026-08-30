package br.com.williamfranco.synchealthwear.src.di

import br.com.williamfranco.synchealthwear.src.ble.BleConnectionStateMachine
import br.com.williamfranco.synchealthwear.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthwear.src.ble.BleSyncEngineImpl
import br.com.williamfranco.synchealthwear.src.ble.BleGattServer
import br.com.williamfranco.synchealth.ble.protocol.BleMessageCodec
import br.com.williamfranco.synchealthwear.src.ble.PendingMessageQueue
import br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories.HeartRateRepository
import br.com.williamfranco.synchealthwear.src.features.hydration.repositories.HydrationRepository
import br.com.williamfranco.synchealthwear.src.features.sleep.repositories.SleepRepository
import br.com.williamfranco.synchealthwear.src.features.steps.repositories.StepsRepository
import br.com.williamfranco.synchealthwear.src.features.workout.repositories.WorkoutRepository
import br.com.williamfranco.synchealthwear.src.data.local.WearDatabase
import br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories.WearHeartRateRepositoryImpl
import br.com.williamfranco.synchealthwear.src.features.heart_rate.view_models.WearHeartRateViewModel
import br.com.williamfranco.synchealthwear.src.features.heart_rate.view_models.WearHeartRateViewModelImpl
import br.com.williamfranco.synchealthwear.src.features.hydration.repositories.WearHydrationRepositoryImpl
import br.com.williamfranco.synchealthwear.src.features.hydration.view_models.WearHydrationViewModel
import br.com.williamfranco.synchealthwear.src.features.hydration.view_models.WearHydrationViewModelImpl
import br.com.williamfranco.synchealthwear.src.features.sleep.repositories.WearSleepRepositoryImpl
import br.com.williamfranco.synchealthwear.src.features.sleep.view_models.WearSleepViewModel
import br.com.williamfranco.synchealthwear.src.features.sleep.view_models.WearSleepViewModelImpl
import br.com.williamfranco.synchealthwear.src.features.steps.repositories.WearStepsRepositoryImpl
import br.com.williamfranco.synchealthwear.src.features.steps.view_models.WearStepsViewModel
import br.com.williamfranco.synchealthwear.src.features.steps.view_models.WearStepsViewModelImpl
import br.com.williamfranco.synchealthwear.src.features.workout.repositories.WearWorkoutRepositoryImpl
import br.com.williamfranco.synchealthwear.src.features.workout.view_models.WearWorkoutViewModel
import br.com.williamfranco.synchealthwear.src.features.workout.view_models.WearWorkoutViewModelImpl
import br.com.williamfranco.synchealthwear.src.notifications.HydrationReminderSchedulerImpl
import br.com.williamfranco.synchealthwear.src.services.WearSyncEventCoordinator
import br.com.williamfranco.synchealthwear.src.sensors.HealthServicesExerciseClient
import br.com.williamfranco.synchealthwear.src.sensors.HeartRateSensorManager
import br.com.williamfranco.synchealthwear.src.sensors.StepCounterSensorManager
import br.com.williamfranco.synchealthwear.src.sensors.WorkoutSessionManager
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val wearAppModule = module {
    single { WearDatabase.build(androidContext()) }
    single { BleMessageCodec() }
    single { PendingMessageQueue(androidContext()) }
    single { BleConnectionStateMachine() }
    single { BleGattServer(androidContext(), get(), get(), get()) }
    single<BleSyncEngine> { BleSyncEngineImpl(get()) }

    single { StepCounterSensorManager(androidContext()) }
    single { HeartRateSensorManager(androidContext()) }
    single { HealthServicesExerciseClient(androidContext()) }
    single { HydrationReminderSchedulerImpl(androidContext()) }

    single<StepsRepository> { WearStepsRepositoryImpl(get(), get()) }
    single<HydrationRepository> { WearHydrationRepositoryImpl(get(), get()) }
    single<HeartRateRepository> { WearHeartRateRepositoryImpl(get(), get(), get()) }
    single<SleepRepository> { WearSleepRepositoryImpl(get(), get()) }
    single<WorkoutRepository> { WearWorkoutRepositoryImpl(get()) }
    single { WorkoutSessionManager(get(), get(), get()) }
    single { WearSyncEventCoordinator(get(), get(), get(), get(), get(), get(), get(), androidContext()) }

    viewModelOf(::WearStepsViewModelImpl) { bind<WearStepsViewModel>() }
    viewModelOf(::WearHydrationViewModelImpl) { bind<WearHydrationViewModel>() }
    viewModelOf(::WearHeartRateViewModelImpl) { bind<WearHeartRateViewModel>() }
    viewModelOf(::WearSleepViewModelImpl) { bind<WearSleepViewModel>() }
    viewModelOf(::WearWorkoutViewModelImpl) { bind<WearWorkoutViewModel>() }
}
