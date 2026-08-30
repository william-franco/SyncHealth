package br.com.williamfranco.synchealthapp.src.di

import br.com.williamfranco.synchealthapp.src.ble.BleConnectionStateMachine
import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngineImpl
import br.com.williamfranco.synchealthapp.src.ble.BleGattClient
import br.com.williamfranco.synchealth.ble.protocol.BleMessageCodec
import br.com.williamfranco.synchealthapp.src.ble.PendingMessageQueue
import br.com.williamfranco.synchealthapp.src.ble.PairedDeviceStore
import br.com.williamfranco.synchealthapp.src.features.heart_rate.repositories.HeartRateRepository
import br.com.williamfranco.synchealthapp.src.features.hydration.repositories.HydrationRepository
import br.com.williamfranco.synchealthapp.src.features.sleep.repositories.SleepRepository
import br.com.williamfranco.synchealthapp.src.services.sync.SleepSyncHandler
import br.com.williamfranco.synchealthapp.src.features.steps.repositories.StepsRepository
import br.com.williamfranco.synchealthapp.src.features.workout.repositories.WorkoutRepository
import br.com.williamfranco.synchealthapp.src.services.sync.WorkoutSyncHandler
import br.com.williamfranco.synchealthapp.src.data.local.SyncHealthDatabase
import br.com.williamfranco.synchealthapp.src.features.heart_rate.repositories.PhoneHeartRateRepositoryImpl
import br.com.williamfranco.synchealthapp.src.features.heart_rate.view_models.HeartRateViewModel
import br.com.williamfranco.synchealthapp.src.features.heart_rate.view_models.HeartRateViewModelImpl
import br.com.williamfranco.synchealthapp.src.features.home.view_models.HomeViewModel
import br.com.williamfranco.synchealthapp.src.features.home.view_models.HomeViewModelImpl
import br.com.williamfranco.synchealthapp.src.features.hydration.repositories.PhoneHydrationRepositoryImpl
import br.com.williamfranco.synchealthapp.src.features.hydration.view_models.HydrationViewModel
import br.com.williamfranco.synchealthapp.src.features.hydration.view_models.HydrationViewModelImpl
import br.com.williamfranco.synchealthapp.src.features.settings.repositories.SettingsRepository
import br.com.williamfranco.synchealthapp.src.features.settings.repositories.SettingsRepositoryImpl
import br.com.williamfranco.synchealthapp.src.features.settings.view_models.SettingsViewModel
import br.com.williamfranco.synchealthapp.src.features.settings.view_models.SettingsViewModelImpl
import br.com.williamfranco.synchealthapp.src.features.sleep.repositories.PhoneSleepRepositoryImpl
import br.com.williamfranco.synchealthapp.src.features.sleep.view_models.SleepViewModel
import br.com.williamfranco.synchealthapp.src.features.sleep.view_models.SleepViewModelImpl
import br.com.williamfranco.synchealthapp.src.features.steps.repositories.PhoneStepsRepositoryImpl
import br.com.williamfranco.synchealthapp.src.features.steps.view_models.StepsViewModel
import br.com.williamfranco.synchealthapp.src.features.steps.view_models.StepsViewModelImpl
import br.com.williamfranco.synchealthapp.src.features.sync.view_models.SyncViewModel
import br.com.williamfranco.synchealthapp.src.features.sync.view_models.SyncViewModelImpl
import br.com.williamfranco.synchealthapp.src.features.workout.repositories.PhoneWorkoutRepositoryImpl
import br.com.williamfranco.synchealthapp.src.features.workout.view_models.WorkoutViewModel
import br.com.williamfranco.synchealthapp.src.features.workout.view_models.WorkoutViewModelImpl
import br.com.williamfranco.synchealthapp.src.services.PhoneGpsBridgeController
import br.com.williamfranco.synchealthapp.src.services.SyncEventCoordinator
import br.com.williamfranco.synchealthapp.src.sensors.PhoneStepCounterManager
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { SyncHealthDatabase.build(androidContext()) }
    single { BleMessageCodec() }
    single { PendingMessageQueue(androidContext()) }
    single { BleConnectionStateMachine() }
    single { PairedDeviceStore(androidContext()) }
    single { BleGattClient(androidContext(), get(), get(), get(), get()) }
    single<BleSyncEngine> { BleSyncEngineImpl(get()) }

    single { PhoneStepCounterManager(androidContext()) }

    single<StepsRepository> { PhoneStepsRepositoryImpl(get(), get(), get()) }
    single<HydrationRepository> { PhoneHydrationRepositoryImpl(get(), get()) }
    single<HeartRateRepository> { PhoneHeartRateRepositoryImpl(get(), get()) }
    single<SleepRepository> { PhoneSleepRepositoryImpl(get(), get()) }
    single<WorkoutRepository> { PhoneWorkoutRepositoryImpl(get(), get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get(), get()) }
    single { SleepSyncHandler(get()) }
    single { WorkoutSyncHandler(get()) }
    single { PhoneGpsBridgeController(androidContext()) }
    single { SyncEventCoordinator(get(), get(), get(), get(), get(), get(), get(), get()) }

    viewModelOf(::HomeViewModelImpl) { bind<HomeViewModel>() }
    viewModelOf(::StepsViewModelImpl) { bind<StepsViewModel>() }
    viewModelOf(::HydrationViewModelImpl) { bind<HydrationViewModel>() }
    viewModelOf(::HeartRateViewModelImpl) { bind<HeartRateViewModel>() }
    viewModelOf(::SleepViewModelImpl) { bind<SleepViewModel>() }
    viewModelOf(::WorkoutViewModelImpl) { bind<WorkoutViewModel>() }
    viewModelOf(::SettingsViewModelImpl) { bind<SettingsViewModel>() }
    viewModelOf(::SyncViewModelImpl) { bind<SyncViewModel>() }
}
