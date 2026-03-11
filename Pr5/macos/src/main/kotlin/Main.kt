import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlin.math.ceil

// ── Task 1 constants (same as task1.js) ──────────────────────────────────────

private const val COEFFICIENT_SCHEDULED_DOWNTIME = 0.00589

// ── Task 2 constants (same as task2.js) ──────────────────────────────────────

private const val FAILURE_RATE = 0.01
private const val AVERAGE_TRANSFORMER_RECOVERY_TIME = 0.045
private const val AVERAGE_PLANNED_DOWNTIME = 0.004

// ── Task 1 calculation functions (exact replicas of task1.js) ────────────────

/** calculateSum — sum of selected failure rates */
private fun calculateSum(
    v110Value: Double,
    t110Value: Double,
    z10kVValue: Double,
    quantity: Int,
    pl110kVValue: Double,
    pl35kVValue: Double
): Double {
    val raw = v110Value + t110Value + z10kVValue * quantity + pl110kVValue + pl35kVValue
    return "%.3f".format(raw).toDouble()
}

/** getAverageRecoveryTime */
private fun getAverageRecoveryTime(
    v110TV: Double,
    t110TV: Double,
    z10kTV: Double,
    quantity: Int,
    pl110kTV: Double,
    pl35kTV: Double,
    sum: Double
): Double {
    val raw = (v110TV + t110TV + z10kTV * quantity + pl110kTV + pl35kTV) / sum
    return "%.1f".format(raw).toDouble()
}

/** getCoefficientEmergencyDowntime */
private fun getCoefficientEmergencyDowntime(sum: Double, average: Double): Double {
    val raw = (sum * average) / 8760.0
    return "%.5f".format(raw).toDouble()
}

/** getFailureFrequencyTwoCircles */
private fun getFailureFrequencyTwoCircles(
    sum: Double,
    coefficientEmergencyDowntime: Double,
    coefficientScheduledDowntime: Double
): Double {
    val raw = sum * 2 * (coefficientEmergencyDowntime + coefficientScheduledDowntime)
    return "%.5f".format(raw).toDouble()
}

/** getFailFreq2CirclesSwitch */
private fun getFailFreq2CirclesSwitch(calcFailureFrequencyTwoCircles: Double): Double {
    val raw = calcFailureFrequencyTwoCircles + 0.02
    return "%.4f".format(raw).toDouble()
}

// ── Task 2 calculation functions (exact replicas of task2.js) ────────────────

/** getMathExpectationEmerg */
private fun getMathExpectationEmerg(failureRate: Double, avgRecoveryTime: Double): Double {
    val rawResult = failureRate * avgRecoveryTime * 5120.0 * 6451.0
    return ceil(rawResult / 100.0) * 100.0
}

/** getMathExpectationPlaned */
private fun getMathExpectationPlaned(avgPlannedDowntime: Double): Double {
    return avgPlannedDowntime * 5120.0 * 6451.0
}

/** getMathExpectationTotal */
private fun getMathExpectationTotal(
    lossEmergShutdowns: Double,
    lossPlanedShutdowns: Double,
    mathExpectationEmerg: Double,
    mathExpectationPlaned: Double
): Double {
    val raw = lossEmergShutdowns * mathExpectationEmerg + lossPlanedShutdowns * mathExpectationPlaned
    return "%.3f".format(raw).toDouble()
}

// ── Compose UI ───────────────────────────────────────────────────────────────

@Composable
@Preview
fun App() {
    val lavender = Color(0xFFE6E6FA)

    // ── Task 1 state ─────────────────────────────────────────────────────────
    var v110Checked by remember { mutableStateOf(false) }
    var t110Checked by remember { mutableStateOf(false) }
    var z10kVChecked by remember { mutableStateOf(false) }
    var pl110kVChecked by remember { mutableStateOf(false) }
    var pl35kVChecked by remember { mutableStateOf(false) }
    var quantityText by remember { mutableStateOf("") }
    var task1Result by remember { mutableStateOf("") }

    // ── Task 2 state ─────────────────────────────────────────────────────────
    var lossEmergText by remember { mutableStateOf("") }
    var lossPlanedText by remember { mutableStateOf("") }
    var task2Result by remember { mutableStateOf("") }

    // ── Derived values for task 1 (mirror task1.js updateValue logic) ────────
    val v110Value = if (v110Checked) 0.01 else 0.0
    val t110Value = if (t110Checked) 0.015 else 0.0
    val z10kVValue = if (z10kVChecked) 0.03 else 0.0
    val pl110kVValue = if (pl110kVChecked) 0.07 else 0.0
    val pl35kVValue = if (pl35kVChecked) 0.02 else 0.0

    val v110TV = v110Value * 30
    val t110TV = t110Value * 100
    val z10kTV = z10kVValue * 2
    val pl110kTV = pl110kVValue * 10
    val pl35kTV = pl35kVValue * 15

    val quantity = quantityText.toDoubleOrNull()?.toInt()?.coerceAtLeast(1) ?: 1

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = lavender) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // ── Header ───────────────────────────────────────────────────
                Text(
                    "Надійність електропостачальних систем.",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Веб-калькулятор для порівняння надійності одноколової та двоколової систем " +
                            "електропередачі та розрахунку збитків від перерв електропостачання.",
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(24.dp))

                // ── Task 1 section ───────────────────────────────────────────
                Text(
                    "Оберіть елементи одноколової системи електропередачі:",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))

                // Checkbox: В-110 кВ(елегазовий) — value 0.01
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = v110Checked, onCheckedChange = { v110Checked = it })
                    Spacer(Modifier.width(8.dp))
                    Text("В-110 кВ(елегазовий)")
                }

                // Checkbox: Т-110 кВ — value 0.015
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = t110Checked, onCheckedChange = { t110Checked = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Т-110 кВ")
                }

                // Checkbox: Збірні шини 10 кВ на ___ приєднань — value 0.03
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = z10kVChecked, onCheckedChange = { z10kVChecked = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Збірні шини 10 кВ на")
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        modifier = Modifier.width(80.dp),
                        singleLine = true
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("приєднань")
                }

                // Checkbox: ПЛ-110 кВ — value 0.07
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = pl110kVChecked, onCheckedChange = { pl110kVChecked = it })
                    Spacer(Modifier.width(8.dp))
                    Text("ПЛ-110 кВ")
                }

                // Checkbox: ПЛ-10 кВ — value 0.02
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = pl35kVChecked, onCheckedChange = { pl35kVChecked = it })
                    Spacer(Modifier.width(8.dp))
                    Text("ПЛ-10 кВ")
                }

                Spacer(Modifier.height(12.dp))

                Button(onClick = {
                    val sum = calculateSum(v110Value, t110Value, z10kVValue, quantity, pl110kVValue, pl35kVValue)
                    if (sum == 0.0) {
                        task1Result = ""
                        return@Button
                    }
                    val averageRecoveryTime = getAverageRecoveryTime(
                        v110TV, t110TV, z10kTV, quantity, pl110kTV, pl35kTV, sum
                    )
                    val coefficientEmergencyDowntime = getCoefficientEmergencyDowntime(sum, averageRecoveryTime)
                    val calcFailureFrequencyTwoCircles = getFailureFrequencyTwoCircles(
                        sum, coefficientEmergencyDowntime, COEFFICIENT_SCHEDULED_DOWNTIME
                    )
                    val calcFailFreq2CirclesSwitch = getFailFreq2CirclesSwitch(calcFailureFrequencyTwoCircles)

                    task1Result = if (calcFailFreq2CirclesSwitch < sum) {
                        "Надійність двоколової системи електропередачі є вищою ніж одноколової."
                    } else {
                        "Надійність одноколової системи електропередачі є вищою ніж двоколової."
                    }
                }) {
                    Text("Submit")
                }

                if (task1Result.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(task1Result, fontSize = 14.sp)
                }

                Spacer(Modifier.height(32.dp))

                // ── Task 2 section ───────────────────────────────────────────
                Text(
                    "Впишіть збитки разі аварійних мкнень та разі планових вимкнень:",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))

                // З_пер.а input
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(buildAnnotatedString {
                        append("З")
                        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) {
                            append("пер.а")
                        }
                        append(", грн/кВт*год:")
                    })
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = lossEmergText,
                        onValueChange = { lossEmergText = it },
                        modifier = Modifier.width(160.dp),
                        singleLine = true
                    )
                }

                Spacer(Modifier.height(8.dp))

                // З_пер.п input
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(buildAnnotatedString {
                        append("З")
                        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) {
                            append("пер.п")
                        }
                        append(", грн/кВт*год:")
                    })
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = lossPlanedText,
                        onValueChange = { lossPlanedText = it },
                        modifier = Modifier.width(160.dp),
                        singleLine = true
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(onClick = {
                    val lossEmerg = lossEmergText.toDoubleOrNull() ?: return@Button
                    val lossPlaned = lossPlanedText.toDoubleOrNull() ?: return@Button

                    val mathExpectationEmerg = getMathExpectationEmerg(FAILURE_RATE, AVERAGE_TRANSFORMER_RECOVERY_TIME)
                    val mathExpectationPlaned = getMathExpectationPlaned(AVERAGE_PLANNED_DOWNTIME)
                    val total = getMathExpectationTotal(lossEmerg, lossPlaned, mathExpectationEmerg, mathExpectationPlaned)

                    task2Result = "Математичне сподівання збитків від переривання електропостачання: $total грн."
                }) {
                    Text("Submit")
                }

                if (task2Result.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(task2Result, fontSize = 14.sp)
                }
            }
        }
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Веб-калькулятор",
        state = rememberWindowState(width = 700.dp, height = 700.dp)
    ) {
        App()
    }
}
