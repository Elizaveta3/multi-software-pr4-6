package org.example

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.round

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Веб-калькулятор"
    ) {
        MaterialTheme {
            CalculatorApp()
        }
    }
}

@Composable
fun CalculatorApp() {
    var averageCapacity by remember { mutableStateOf("5") }
    var meanSquareDeviation by remember { mutableStateOf("1") }
    var oversight by remember { mutableStateOf("0.25") }
    var costElectricity by remember { mutableStateOf("7") }

    var shareEnergy by remember { mutableStateOf("") }
    var w1 by remember { mutableStateOf("") }
    var profit1 by remember { mutableStateOf("") }
    var w2 by remember { mutableStateOf("") }
    var fine1 by remember { mutableStateOf("") }
    var improvedShareEnergy by remember { mutableStateOf("") }
    var w3 by remember { mutableStateOf("") }
    var profit2 by remember { mutableStateOf("") }
    var w4 by remember { mutableStateOf("") }
    var fine2 by remember { mutableStateOf("") }
    var mainProfit by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ПРАКТИЧНА РОБОТА №6. Розрахунок прибутку від сонячних електростанцій з встановленою системою прогнозування сонячної потужності.",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Внесіть дані до розрахунку прибутку від сонячних електростанцій:",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = averageCapacity,
                onValueChange = { averageCapacity = it },
                label = { Text("Pс, МВт") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = meanSquareDeviation,
                onValueChange = { meanSquareDeviation = it },
                label = { Text("Сер. квад. відхилення, МВт") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = oversight,
                onValueChange = { oversight = it },
                label = { Text("Зменшити похибку до") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = costElectricity,
                onValueChange = { costElectricity = it },
                label = { Text("В, грн/кВт*год") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    try {
                        val avg = averageCapacity.replace(",", ".").toDouble()
                        val msd = meanSquareDeviation.replace(",", ".").toDouble()
                        val over = oversight.replace(",", ".").toDouble()
                        val cost = costElectricity.replace(",", ".").toDouble()

                        val calcShareEnergy = getShareEnergy(avg, msd)
                        val calcW1 = getW1(avg, calcShareEnergy)
                        val calcProfit1 = getProfit(calcW1, cost)
                        val calcW2 = getW2(avg, calcShareEnergy)
                        val calcFine1 = getFine(calcW2, cost)

                        val calcImprovedShareEnergy = getShareEnergy(avg, over)
                        val calcW3 = getW1(avg, calcImprovedShareEnergy)
                        val calcProfit2 = getProfit(calcW3, cost)
                        val calcW4 = getW2(avg, calcImprovedShareEnergy)
                        val calcFine2 = getFine(calcW4, cost)
                        val calcMainProfit = getMainProfit(calcProfit2, calcFine2)

                        shareEnergy = calcShareEnergy.toString()
                        w1 = formatNumber(calcW1)
                        profit1 = formatNumber(calcProfit1)
                        w2 = formatNumber(calcW2)
                        fine1 = formatNumber(calcFine1)
                        improvedShareEnergy = calcImprovedShareEnergy.toString()
                        w3 = formatNumber(calcW3)
                        profit2 = formatNumber(calcProfit2)
                        w4 = formatNumber(calcW4)
                        fine2 = formatNumber(calcFine2)
                        mainProfit = formatNumber(calcMainProfit)

                        errorText = ""
                    } catch (e: Exception) {
                        errorText = "Помилка: введіть коректні числові значення."
                    }
                }
            ) {
                Text("Submit")
            }

            if (errorText.isNotEmpty()) {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            ResultRow("Частка енергії, що генерується без небалансів:", "$shareEnergy %")
            ResultRow("W1:", "$w1 МВт*год")
            ResultRow("Прибуток 1:", "$profit1 тис. грн")
            ResultRow("W2:", "$w2 МВт*год")
            ResultRow("Штраф 1:", "$fine1 тис. грн")
            ResultRow(
                "Після вдосконалення системи прогнозу частка енергії, що генерується без небалансів:",
                "$improvedShareEnergy %"
            )
            ResultRow("W3:", "$w3 МВт*год")
            ResultRow("Прибуток 2:", "$profit2 тис. грн")
            ResultRow("W4:", "$w4 МВт*год")
            ResultRow("Штраф 2:", "$fine2 тис. грн")
            ResultRow("Головний прибуток:", "$mainProfit тис. грн")
        }
    }
}

@Composable
fun ResultRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Medium
        )
        Text(text = value, modifier = Modifier.weight(1f))
    }
}

fun getShareEnergy(averageCapacity: Double, meanSquareDev: Double): Int {
    val lowerBound = 4.75
    val upperBound = 5.25

    val result = 0.5 * (
        erf((upperBound - averageCapacity) / (kotlin.math.sqrt(2.0) * meanSquareDev)) -
            erf((lowerBound - averageCapacity) / (kotlin.math.sqrt(2.0) * meanSquareDev))
        )

    return round(result).toInt()
}

fun erf(xInput: Double): Double {
    val p = 0.3275911
    val a1 = 0.254829592
    val a2 = -0.284496736
    val a3 = 1.421413741
    val a4 = -1.453152027
    val a5 = 1.061405429

    val sign = if (xInput >= 0) 1 else -1
    val x = abs(xInput)

    val t = 1.0 / (1.0 + p * x)
    val y = 1.0 - (((((a5 * t + a4) * t) + a3) * t + a2) * t + a1) * t * exp(-x * x)

    return sign * y * 100
}

fun getW1(averageCapacity: Double, calcShareEnergy: Int): Double {
    return (averageCapacity * 24 * calcShareEnergy) / 100.0
}

fun getProfit(w: Double, costElectricity: Double): Double {
    return w * costElectricity
}

fun getW2(averageCapacity: Double, calcShareEnergy: Int): Double {
    return (averageCapacity * 24 * (100 - calcShareEnergy)) / 100.0
}

fun getFine(w: Double, costElectricity: Double): Double {
    return w * costElectricity
}

fun getMainProfit(profit: Double, fine: Double): Double {
    return profit - fine
}

fun formatNumber(value: Double): String {
    return String.format("%.1f", value)
}