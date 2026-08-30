package br.com.williamfranco.synchealthwear.src.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories.HeartRateRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class HeartRatePeriodicWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params), KoinComponent {
    private val heartRateRepository: HeartRateRepository by inject()

    override suspend fun doWork(): Result {
        heartRateRepository.recordPeriodic()
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "heart_rate_periodic"

        fun schedule(context: Context, intervalMinutes: Int) {
            val request = PeriodicWorkRequestBuilder<HeartRatePeriodicWorker>(
                intervalMinutes.toLong().coerceAtLeast(15),
                TimeUnit.MINUTES,
            ).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }
    }
}
