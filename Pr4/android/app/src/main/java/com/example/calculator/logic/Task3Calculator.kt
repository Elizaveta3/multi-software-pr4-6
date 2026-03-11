package com.example.calculator.logic

import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

object Task3Calculator {

    fun getReactance(ukMax: Double): Int {
        val result = (ukMax * 115.0.pow(2)) / (100 * 6.3)
        return result.roundToInt()
    }

    fun getXSh(xSn: Double, reactance: Double): Double = xSn + reactance

    fun getZSh(calculatedXSh: Double): Double {
        val result = sqrt(10.65.pow(2) + calculatedXSh.pow(2))
        return (result * 10).roundToInt() / 10.0
    }

    fun getXShMin(xSnMin: Double, reactance: Double): Double = xSnMin + reactance

    fun getZShMin(rSnMin: Double, xShMin: Double): Double {
        val result = sqrt(rSnMin.pow(2) + xShMin.pow(2))
        return (result * 10).roundToInt() / 10.0
    }

    fun getISh3(zSh: Double): Int {
        val result = (115.0 * 1000) / (1.73 * zSh)
        return result.roundToInt()
    }

    fun getISh2(iSh3: Double): Int {
        val result = iSh3 * (1.73 / 2)
        return result.roundToInt()
    }

    fun getIShMin3(zShMin: Double): Int {
        val result = (115.0 * 1000) / (1.73 * zShMin)
        return result.roundToInt()
    }

    fun getIShMin2(iShMin3: Double): Int {
        val result = iShMin3 * (1.73 / 2)
        return result.roundToInt()
    }

    fun getCoef(unn: Double, uvn: Double): Double {
        val result = unn.pow(2) / uvn.pow(2)
        return (result * 1000).roundToInt() / 1000.0
    }

    fun getRAndXShn(a: Double, coef: Double): Double {
        val result = a * coef
        return (result * 100).roundToInt() / 100.0
    }

    fun getZShn(r: Double, x: Double): Double {
        val result = sqrt(r.pow(2) + x.pow(2))
        return (result * 100).roundToInt() / 100.0
    }

    fun getIShn3(zShn: Double): Int {
        val result = (11.0 * 1000) / (1.73 * zShn)
        return result.roundToInt()
    }

    fun getResistance(length: Double, a: Double): Double {
        val result = length * a
        return (result * 100).roundToInt() / 100.0
    }

    data class Result(
        val iSh3: Int,
        val iSh2: Int,
        val iShMin3: Int,
        val iShMin2: Int,
        val iShn3: Int,
        val iShn2: Int,
        val iShn3Min: Int,
        val iShn2Min: Int,
        val iLn3: Int,
        val iLn2: Int,
        val iLnMin3: Int,
        val iLnMin2: Int
    )

    fun calculate(rSn: Double, xSn: Double, rSnMin: Double, xSnMin: Double): Result {
        val ukMax = 11.1
        val unn = 11.0
        val uvn = 115.0
        val length = 12.37

        val calculatedReactance = getReactance(ukMax)
        val calculatedXSh = getXSh(xSn, calculatedReactance.toDouble())
        val calculatedZSh = getZSh(calculatedXSh)
        val calculatedXShMin = getXShMin(xSnMin, calculatedReactance.toDouble())
        val calculatedZShMin = getZShMin(rSnMin, calculatedXShMin)

        val calculatedISh3 = getISh3(calculatedZSh)
        val calculatedISh2 = getISh2(calculatedISh3.toDouble())
        val calculatedIShMin3 = getIShMin3(calculatedZShMin)
        val calculatedIShMin2 = getIShMin2(calculatedIShMin3.toDouble())

        val calculatedCoef = getCoef(unn, uvn)
        val calculatedRShn = getRAndXShn(rSn, calculatedCoef)
        val calculatedXShn = getRAndXShn(calculatedXSh, calculatedCoef)
        val calculatedZShn = getZShn(calculatedRShn, calculatedXShn)

        val calculatedRShnMin = getRAndXShn(rSnMin, calculatedCoef)
        val calculatedXShnMin = getRAndXShn(calculatedXShMin, calculatedCoef)
        val calculatedZShnMin = getZShMin(calculatedRShnMin, calculatedXShnMin)

        val calculatedIShn3 = getIShn3(calculatedZShn)
        val calculatedIShn2 = getIShMin2(calculatedIShn3.toDouble())
        val calculatedIShn3Min = getIShn3(calculatedZShnMin)
        val calculatedIShn2Min = getIShMin2(calculatedIShn3Min.toDouble())

        val calculateResistance = getResistance(length, 0.64)
        val calculateReactanceX = getResistance(length, 0.363)

        val calculateRSumN = getXSh(calculateResistance, calculatedRShn)
        val calculateXSumN = (getXSh(calculateReactanceX, calculatedXShn) * 10).roundToInt() / 10.0
        val calculatedZSumN = getZShn(calculateRSumN, calculateXSumN)

        val calculateRSumNMin = getXSh(calculateResistance, calculatedRShnMin)
        val calculateXSumNMin = getXSh(calculateReactanceX, calculatedXShnMin)
        val calculatedZSumNMin = getZShn(calculateRSumNMin, calculateXSumNMin)

        val calculatedIln3 = getIShn3(calculatedZSumN)
        val calculatedIln2 = getIShMin2(calculatedIln3.toDouble())
        val calculatedIlnMin3 = getIShn3(calculatedZSumNMin)
        val calculatedIlnMin2 = getIShMin2(calculatedIlnMin3.toDouble())

        return Result(
            iSh3 = calculatedISh3,
            iSh2 = calculatedISh2,
            iShMin3 = calculatedIShMin3,
            iShMin2 = calculatedIShMin2,
            iShn3 = calculatedIShn3,
            iShn2 = calculatedIShn2,
            iShn3Min = calculatedIShn3Min,
            iShn2Min = calculatedIShn2Min,
            iLn3 = calculatedIln3,
            iLn2 = calculatedIln2,
            iLnMin3 = calculatedIlnMin3,
            iLnMin2 = calculatedIlnMin2
        )
    }
}
