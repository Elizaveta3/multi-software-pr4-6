package com.example.android


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                CalculatorApp()
            }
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

    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Розрахунок прибутку СЕС",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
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
            label = { Text("Сер. квад. відхилення") },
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
            label = { Text("Вартість електроенергії") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {

                try {

                    val avg = averageCapacity.replace(",", ".").toDouble()
                    val msd = meanSquareDeviation.replace(",", ".").toDouble()
                    val over = oversight.replace(",", ".").toDouble()
                    val cost = costElectricity.replace(",", ".").toDouble()

                    val share = getShareEnergy(avg, msd)
                    val w1Calc = getW1(avg, share)
                    val profit1Calc = getProfit(w1Calc, cost)
                    val w2Calc = getW2(avg, share)
                    val fine1Calc = getFine(w2Calc, cost)

                    val share2 = getShareEnergy(avg, over)
                    val w3Calc = getW1(avg, share2)
                    val profit2Calc = getProfit(w3Calc, cost)
                    val w4Calc = getW2(avg, share2)
                    val fine2Calc = getFine(w4Calc, cost)

                    val mainProfitCalc = getMainProfit(profit2Calc, fine2Calc)

                    shareEnergy = "$share %"
                    w1 = format(w1Calc)
                    profit1 = format(profit1Calc)
                    w2 = format(w2Calc)
                    fine1 = format(fine1Calc)

                    improvedShareEnergy = "$share2 %"
                    w3 = format(w3Calc)
                    profit2 = format(profit2Calc)
                    w4 = format(w4Calc)
                    fine2 = format(fine2Calc)

                    mainProfit = format(mainProfitCalc)

                    errorText = ""

                } catch (e: Exception) {
                    errorText = "Помилка введення даних"
                }

            }
        ) {
            Text("Розрахувати")
        }

        if (errorText.isNotEmpty()) {
            Text(errorText, color = MaterialTheme.colorScheme.error)
        }

        Divider()

        ResultRow("Частка енергії:", shareEnergy)
        ResultRow("W1:", w1)
        ResultRow("Прибуток 1:", profit1)
        ResultRow("W2:", w2)
        ResultRow("Штраф 1:", fine1)

        Divider()

        ResultRow("Частка після покращення:", improvedShareEnergy)
        ResultRow("W3:", w3)
        ResultRow("Прибуток 2:", profit2)
        ResultRow("W4:", w4)
        ResultRow("Штраф 2:", fine2)

        Divider()

        ResultRow("Головний прибуток:", mainProfit)
    }
}

@Composable
fun ResultRow(label: String, value: String) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(label)
        Text(value)

    }
}

fun getShareEnergy(avg: Double, dev: Double): Int {

    val lower = 4.75
    val upper = 5.25

    val result = 0.5 * (
            erf((upper - avg) / (sqrt(2.0) * dev)) -
                    erf((lower - avg) / (sqrt(2.0) * dev))
            )

    return (result * 100).roundToInt()
}

fun erf(x: Double): Double {

    val p = 0.3275911
    val a1 = 0.254829592
    val a2 = -0.284496736
    val a3 = 1.421413741
    val a4 = -1.453152027
    val a5 = 1.061405429

    val sign = if (x >= 0) 1 else -1
    val absX = abs(x)

    val t = 1.0 / (1.0 + p * absX)

    val y = 1.0 - (((((a5 * t + a4) * t) + a3) * t + a2) * t + a1) * t * exp(-absX * absX)

    return sign * y
}

fun getW1(avg: Double, share: Int): Double {

    return avg * 24 * share / 100
}

fun getW2(avg: Double, share: Int): Double {

    return avg * 24 * (100 - share) / 100
}

fun getProfit(w: Double, cost: Double): Double {

    return w * cost
}

fun getFine(w: Double, cost: Double): Double {

    return w * cost
}

fun getMainProfit(profit: Double, fine: Double): Double {

    return profit - fine
}

fun format(value: Double): String {

    return String.format("%.2f", value)
}