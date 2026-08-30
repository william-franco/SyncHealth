package br.com.williamfranco.synchealthwear.src.sensors

import android.content.Context
import br.com.williamfranco.synchealth.core.models.WorkoutType

class HealthServicesExerciseClient(
    @Suppress("UNUSED_PARAMETER") context: Context,
) {
    fun mapType(type: WorkoutType): String = when (type) {
        WorkoutType.RUN -> "running"
        WorkoutType.WALK -> "walking"
        WorkoutType.CYCLING -> "biking"
    }

    suspend fun isAvailable(): Boolean = false
}
