package br.com.williamfranco.synchealthapp

import android.app.Application
import br.com.williamfranco.synchealthapp.src.di.appModule
import br.com.williamfranco.synchealthapp.src.services.SyncEventCoordinator
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class SyncHealthApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@SyncHealthApplication)
            modules(appModule)
        }
        org.koin.java.KoinJavaComponent.get<SyncEventCoordinator>(SyncEventCoordinator::class.java).start()
    }
}
