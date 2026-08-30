package br.com.williamfranco.synchealthwear.src.features.hydration.repositories

interface HydrationReminderScheduler {
    fun schedule(intervalMinutes: Int)
    fun cancel()
}
