package com.example.calculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calculator.logic.Task2Calculator

@Composable
fun Task2Screen() {
    var powerKz by remember { mutableStateOf("") }

    var resultXs by remember { mutableStateOf("") }
    var resultXt by remember { mutableStateOf("") }
    var resultTotalResistance by remember { mutableStateOf("") }
    var resultInitialCurrentValues by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Внесіть дані для визначення струму КЗ на шинах 10 кВ ГПП:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = powerKz,
            onValueChange = { powerKz = it },
            label = { Text("Sк, МВ*А:") },
            placeholder = { Text("200") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val pk = powerKz.replace(",", ".").toDoubleOrNull() ?: return@Button
                val result = Task2Calculator.calculate(pk)
                resultXs = result.xs.toString()
                resultXt = result.xt.toString()
                resultTotalResistance = result.totalResistance.toString()
                resultInitialCurrentValues = result.initialCurrentValues.toString()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (resultXs.isNotEmpty()) {
            Text(
                text = "Опори елементів заступної схеми: Хс=$resultXs Ом, Хт=$resultXt Ом",
                modifier = Modifier.padding(vertical = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            ResultRow(
                prefix = "Сумарний опір для точкі К1: ",
                value = resultTotalResistance,
                suffix = " Ом"
            )
            ResultRow(
                prefix = "Початкові значення струму трифазного КЗ: ",
                value = resultInitialCurrentValues,
                suffix = " кА"
            )
        }
    }
}
