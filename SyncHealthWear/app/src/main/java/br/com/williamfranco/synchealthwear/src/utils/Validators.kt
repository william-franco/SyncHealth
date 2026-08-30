package br.com.williamfranco.synchealthwear.src.utils

object StepsGoalValidator {
    fun validate(target: Int): Int = target.coerceIn(1_000, 100_000)
}

object HydrationGoalValidator {
    fun validate(targetMl: Int): Int = targetMl.coerceIn(500, 10_000)
}

object HydrationAmountValidator {
    val quickAmounts = listOf(200, 300, 500)

    fun validate(amountMl: Int): Int = amountMl.coerceIn(50, 2_000)
}
