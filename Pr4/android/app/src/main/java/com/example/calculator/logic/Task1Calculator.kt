package com.example.calculator.logic

import kotlin.math.roundToInt
import kotlin.math.sqrt

object Task1Calculator {

    fun getCalculatedCurrentNormal(s: Double, u: Double): Double {
        val result = (s / 2) / (sqrt(3.0) * u)
        return (result * 10).roundToInt() / 10.0
    }

    fun getCalculatedCurrentPostAccident(i: Double): Int {
        return (2 * i).roundToInt()
    }

    fun getEconomicCrossSection(calculatedCurrentNormal: Double, j: Double): Double {
        val result = calculatedCurrentNormal / j
        return (result * 10).roundToInt() / 10.0
    }

    fun determineJ(hours: Double): Double {
        return when {
            hours > 3000 && hours < 5000 -> 1.4
            hours >= 1000 && hours < 3000 -> 1.6
            else -> 1.2
        }
    }

    fun getThermalStability(current: Double, time: Double): Double {
        val result = (current * 1000 * sqrt(time)) / 92
        return (result * 10).roundToInt() / 10.0
    }

    data class Result(
        val currentNormal: Double,
        val currentPostAccident: Int,
        val economicCrossSection: Double,
        val thermalStability: Double
    )

    fun calculate(
        current: Double,
        highVoltage: Double,
        time: Double,
        calculatedLoad: Double,
        hours: Double
    ): Result {
        val j = determineJ(hours)
        val currentNormal = getCalculatedCurrentNormal(calculatedLoad, highVoltage)
        val currentPostAccident = getCalculatedCurrentPostAccident(currentNormal)
        val economicCrossSection = getEconomicCrossSection(currentNormal, j)
        val thermalStability = getThermalStability(current, time)
        return Result(currentNormal, currentPostAccident, economicCrossSection, thermalStability)
    }
}
