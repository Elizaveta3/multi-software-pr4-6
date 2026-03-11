package com.example.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ReliabilityApp()
                }
            }
        }
    }
}

@Composable
fun ReliabilityApp() {
    var v110Checked by remember { mutableStateOf(false) }
    var t110Checked by remember { mutableStateOf(false) }
    var z10Checked by remember { mutableStateOf(false) }
    var pl110Checked by remember { mutableStateOf(false) }
    var pl10Checked by remember { mutableStateOf(false) }

    var quantity by remember { mutableStateOf("1") }
    var task1Result by remember { mutableStateOf("") }

    var lossEmergency by remember { mutableStateOf("") }
    var lossPlanned by remember { mutableStateOf("") }
    var task2Result by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Надійність електропостачальних систем",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Мобільний калькулятор для порівняння надійності одноколової та двоколової систем електропередачі та розрахунку збитків від перерв електропостачання."
        )

        Spacer(modifier = Modifier.height(16.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Оберіть елементи одноколової системи електропередачі:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        CheckboxRow(
            text = "В-110 кВ (елегазовий)",
            checked = v110Checked,
            onCheckedChange = { v110Checked = it }
        )

        CheckboxRow(
            text = "Т-110 кВ",
            checked = t110Checked,
            onCheckedChange = { t110Checked = it }
        )

        CheckboxRow(
            text = "Збірні шини 10 кВ",
            checked = z10Checked,
            onCheckedChange = { z10Checked = it }
        )

        OutlinedTextField(
            value = quantity,
            onValueChange = { quantity = it },
            label = { Text("Кількість приєднань") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        CheckboxRow(
            text = "ПЛ-110 кВ",
            checked = pl110Checked,
            onCheckedChange = { pl110Checked = it }
        )

        CheckboxRow(
            text = "ПЛ-10 кВ",
            checked = pl10Checked,
            onCheckedChange = { pl10Checked = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val quantityValue = quantity.toDoubleOrNull()?.takeIf { it > 0 } ?: 1.0

                val result = ReliabilityCalculator.calculateTask1(
                    v110Checked = v110Checked,
                    t110Checked = t110Checked,
                    z10Checked = z10Checked,
                    pl110Checked = pl110Checked,
                    pl10Checked = pl10Checked,
                    quantity = quantityValue
                )

                task1Result = buildString {
                    appendLine("Частота відмов одноколової системи: ${result.sum}")
                    appendLine("Середній час відновлення: ${result.averageRecoveryTime} год")
                    appendLine("Коефіцієнт аварійного простою: ${result.coefficientEmergencyDowntime}")
                    appendLine("Частота відмов двоколової системи: ${result.failureFrequencyTwoCircles}")
                    appendLine("Частота відмов двоколової системи з секційним вимикачем: ${result.failureFrequencyTwoCirclesWithSwitch}")
                    appendLine()
                    append(result.comparisonText)
                }
            }
        ) {
            Text("Обчислити")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (task1Result.isNotEmpty()) {
            Text(task1Result)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Впишіть збитки при аварійних та планових вимкненнях:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = lossEmergency,
            onValueChange = { lossEmergency = it },
            label = { Text("Зпер.а, грн/кВт*год") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = lossPlanned,
            onValueChange = { lossPlanned = it },
            label = { Text("Зпер.п, грн/кВт*год") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val emergencyValue = lossEmergency.toDoubleOrNull() ?: 0.0
                val plannedValue = lossPlanned.toDoubleOrNull() ?: 0.0

                val result = ReliabilityCalculator.calculateTask2(
                    lossEmergencyShutdowns = emergencyValue,
                    lossPlannedShutdowns = plannedValue
                )

                task2Result = buildString {
                    appendLine("Математичне сподівання аварійних збитків: ${result.mathExpectationEmergency} грн")
                    appendLine("Математичне сподівання планових збитків: ${result.mathExpectationPlanned} грн")
                    append("Математичне сподівання збитків від переривання електропостачання: ${result.totalLoss} грн")
                }
            }
        ) {
            Text("Обчислити")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (task2Result.isNotEmpty()) {
            Text(task2Result)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun CheckboxRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(text = text)
    }
}