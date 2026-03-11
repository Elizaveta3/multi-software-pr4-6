package com.example.android

import kotlin.math.ceil

data class Task1Result(
    val sum: Double,
    val averageRecoveryTime: Double,
    val coefficientEmergencyDowntime: Double,
    val failureFrequencyTwoCircles: Double,
    val failureFrequencyTwoCirclesWithSwitch: Double,
    val comparisonText: String
)

data class Task2Result(
    val mathExpectationEmergency: Double,
    val mathExpectationPlanned: Double,
    val totalLoss: Double
)

object ReliabilityCalculator {

    private const val COEFFICIENT_SCHEDULED_DOWNTIME = 0.00589

    private const val V110_VALUE = 0.01
    private const val T110_VALUE = 0.015
    private const val Z10_VALUE = 0.03
    private const val PL110_VALUE = 0.07
    private const val PL10_VALUE = 0.02

    private const val V110_TV = 0.01 * 30
    private const val T110_TV = 0.015 * 100
    private const val Z10_TV = 0.03 * 2
    private const val PL110_TV = 0.07 * 10
    private const val PL10_TV = 0.02 * 15

    private const val FAILURE_RATE = 0.01
    private const val AVERAGE_TRANSFORMER_RECOVERY_TIME = 0.045
    private const val AVERAGE_PLANNED_DOWNTIME = 0.004

    fun calculateTask1(
        v110Checked: Boolean,
        t110Checked: Boolean,
        z10Checked: Boolean,
        pl110Checked: Boolean,
        pl10Checked: Boolean,
        quantity: Double
    ): Task1Result {
        val v110Value = if (v110Checked) V110_VALUE else 0.0
        val t110Value = if (t110Checked) T110_VALUE else 0.0
        val z10Value = if (z10Checked) Z10_VALUE else 0.0
        val pl110Value = if (pl110Checked) PL110_VALUE else 0.0
        val pl10Value = if (pl10Checked) PL10_VALUE else 0.0

        val v110Tv = if (v110Checked) V110_TV else 0.0
        val t110Tv = if (t110Checked) T110_TV else 0.0
        val z10Tv = if (z10Checked) Z10_TV else 0.0
        val pl110Tv = if (pl110Checked) PL110_TV else 0.0
        val pl10Tv = if (pl10Checked) PL10_TV else 0.0

        val sum = roundTo3(
            v110Value + t110Value + z10Value * quantity + pl110Value + pl10Value
        )

        val averageRecoveryTime = if (sum == 0.0) {
            0.0
        } else {
            roundTo1(
                (v110Tv + t110Tv + z10Tv * quantity + pl110Tv + pl10Tv) / sum
            )
        }

        val coefficientEmergencyDowntime = roundTo5(
            (sum * averageRecoveryTime) / 8760.0
        )

        val failureFrequencyTwoCircles = roundTo5(
            sum * 2 * (coefficientEmergencyDowntime + COEFFICIENT_SCHEDULED_DOWNTIME)
        )

        val failureFrequencyTwoCirclesWithSwitch = roundTo4(
            failureFrequencyTwoCircles + 0.02
        )

        val comparisonText =
            if (failureFrequencyTwoCirclesWithSwitch < sum) {
                "Надійність двоколової системи електропередачі є вищою ніж одноколової."
            } else {
                "Надійність одноколової системи електропередачі є вищою ніж двоколової."
            }

        return Task1Result(
            sum = sum,
            averageRecoveryTime = averageRecoveryTime,
            coefficientEmergencyDowntime = coefficientEmergencyDowntime,
            failureFrequencyTwoCircles = failureFrequencyTwoCircles,
            failureFrequencyTwoCirclesWithSwitch = failureFrequencyTwoCirclesWithSwitch,
            comparisonText = comparisonText
        )
    }

    fun calculateTask2(
        lossEmergencyShutdowns: Double,
        lossPlannedShutdowns: Double
    ): Task2Result {
        val mathExpectationEmergency = getMathExpectationEmergency(
            FAILURE_RATE,
            AVERAGE_TRANSFORMER_RECOVERY_TIME
        )

        val mathExpectationPlanned = getMathExpectationPlanned(
            AVERAGE_PLANNED_DOWNTIME
        )

        val totalLoss = roundTo3(
            lossEmergencyShutdowns * mathExpectationEmergency +
                    lossPlannedShutdowns * mathExpectationPlanned
        )

        return Task2Result(
            mathExpectationEmergency = mathExpectationEmergency,
            mathExpectationPlanned = mathExpectationPlanned,
            totalLoss = totalLoss
        )
    }

    private fun getMathExpectationEmergency(
        failureRate: Double,
        averageTransformerRecoveryTime: Double
    ): Double {
        val rawResult = failureRate * averageTransformerRecoveryTime * 5120 * 6451
        return ceil(rawResult / 100.0) * 100.0
    }

    private fun getMathExpectationPlanned(
        averagePlannedDowntime: Double
    ): Double {
        return averagePlannedDowntime * 5120 * 6451
    }

    private fun roundTo1(value: Double): Double = String.format("%.1f", value).replace(",", ".").toDouble()
    private fun roundTo3(value: Double): Double = String.format("%.3f", value).replace(",", ".").toDouble()
    private fun roundTo4(value: Double): Double = String.format("%.4f", value).replace(",", ".").toDouble()
    private fun roundTo5(value: Double): Double = String.format("%.5f", value).replace(",", ".").toDouble()
}