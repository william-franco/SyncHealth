package br.com.williamfranco.synchealthwear.src.features.workout.helpers

import br.com.williamfranco.synchealth.core.models.GpsSource
import br.com.williamfranco.synchealth.core.models.WorkoutSession

object WorkoutMetricsCalculator {
    fun mergeDistance(watchMeters: Int?, phoneMeters: Int?): Int? =
        when {
            phoneMeters != null && phoneMeters > 0 -> phoneMeters
            watchMeters != null && watchMeters > 0 -> watchMeters
            else -> null
        }

    fun preferredGpsSource(hasPhoneGps: Boolean, hasWatchEstimate: Boolean): GpsSource = when {
        hasPhoneGps -> GpsSource.PHONE
        hasWatchEstimate -> GpsSource.WATCH
        else -> GpsSource.NONE
    }

    fun estimateCalories(durationMinutes: Int, avgBpm: Int?, type: br.com.williamfranco.synchealth.core.models.WorkoutType): Int {
        val base = when (type) {
            br.com.williamfranco.synchealth.core.models.WorkoutType.RUN -> 10
            br.com.williamfranco.synchealth.core.models.WorkoutType.WALK -> 4
            br.com.williamfranco.synchealth.core.models.WorkoutType.CYCLING -> 8
        }
        val hrBoost = ((avgBpm ?: 100) - 80).coerceAtLeast(0) / 10
        return (durationMinutes * (base + hrBoost)).coerceAtLeast(1)
    }

    fun mergeSession(existing: WorkoutSession, update: WorkoutSession): WorkoutSession =
        existing.copy(
            endTime = update.endTime ?: existing.endTime,
            durationMinutes = update.durationMinutes.coerceAtLeast(existing.durationMinutes),
            distanceMeters = mergeDistance(existing.distanceMeters, update.distanceMeters),
            avgHeartRateBpm = update.avgHeartRateBpm ?: existing.avgHeartRateBpm,
            calories = update.calories ?: existing.calories,
            gpsSource = if (update.gpsSource == GpsSource.PHONE) GpsSource.PHONE else existing.gpsSource,
            timestamp = update.timestamp,
        )
}
