package br.com.williamfranco.synchealthwear.src.utils

import br.com.williamfranco.synchealth.core.models.HeartRateZone

data class HeartRateZoneConfig(
    val restMaxBpm: Int = 80,
    val moderateMaxBpm: Int = 120,
)

object HeartRateZoneCalculator {
    fun zoneFor(bpm: Int, config: HeartRateZoneConfig = HeartRateZoneConfig()): HeartRateZone =
        when {
            bpm <= config.restMaxBpm -> HeartRateZone.REST
            bpm <= config.moderateMaxBpm -> HeartRateZone.MODERATE
            else -> HeartRateZone.INTENSE
        }

    fun zoneLabel(zone: HeartRateZone): String = when (zone) {
        HeartRateZone.REST -> "Repouso"
        HeartRateZone.MODERATE -> "Moderado"
        HeartRateZone.INTENSE -> "Intenso"
    }
}

object HeartRateAlertEvaluator {
    fun isOutOfRange(bpm: Int, minBpm: Int, maxBpm: Int): Boolean =
        bpm < minBpm || bpm > maxBpm
}
