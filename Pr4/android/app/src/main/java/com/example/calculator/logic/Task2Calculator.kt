package com.example.calculator.logic

import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

object Task2Calculator {

    fun getXs(u: Double, s: Double): Double {
        val result = u.pow(2) / s
        return (result * 100).roundToInt() / 100.0
    }

    fun getXt(ucn: Double, uk: Double, s: Double): Double {
        val result = (uk / 100) * (ucn.pow(2) / s)
        return (result * 100).roundToInt() / 100.0
    }

    fun getTotalResistance(xs: Double, xt: Double): Double {
        return xs + xt
    }

    fun getInitialCurrentValues(ucn: Double, totalResistance: Double): Double {
        val result = ucn / (sqrt(3.0) * totalResistance)
        return (result * 10).roundToInt() / 10.0
    }

    data class Result(
        val xs: Double,
        val xt: Double,
        val totalResistance: Double,
        val initialCurrentValues: Double
    )

    fun calculate(powerKz: Double): Result {
        val averageNominalPointVoltage = 10.5
        val shortCircuitVoltage = 10.5
        val ratedPowerTransformer = 6.3

        val xs = getXs(averageNominalPointVoltage, powerKz)
        val xt = getXt(averageNominalPointVoltage, shortCircuitVoltage, ratedPowerTransformer)
        val totalResistance = getTotalResistance(xs, xt)
        val initialCurrentValues = getInitialCurrentValues(averageNominalPointVoltage, totalResistance)
        return Result(xs, xt, totalResistance, initialCurrentValues)
    }
}
