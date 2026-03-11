package com.example.calculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.logic.Task1Calculator

@Composable
fun Task1Screen() {
    var current by remember { mutableStateOf("") }
    var highVoltage by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var calculatedLoad by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }

    var resultCurrentNormal by remember { mutableStateOf("") }
    var resultCurrentPostAccident by remember { mutableStateOf("") }
    var resultEconomicCrossSection by remember { mutableStateOf("") }
    var resultThermalStability by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Внесіть дані для вибору кабеля для живлення двотрансформаторної підстанції системи внутрішнього електропостачання підприємства:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        InputField(
            label = buildAnnotatedString {
                append("I")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("к") }
                append(", кА:")
            }.toString(),
            value = current,
            onValueChange = { current = it },
            placeholder = "2,5"
        )
        InputField(
            label = buildAnnotatedString {
                append("U")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ном") }
                append(", кВ:")
            }.toString(),
            value = highVoltage,
            onValueChange = { highVoltage = it },
            placeholder = "10"
        )
        InputField(
            label = buildAnnotatedString {
                append("t")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ф") }
                append(", с:")
            }.toString(),
            value = time,
            onValueChange = { time = it },
            placeholder = "2,5"
        )
        InputField(
            label = buildAnnotatedString {
                append("S")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("M") }
                append(", кВ*А:")
            }.toString(),
            value = calculatedLoad,
            onValueChange = { calculatedLoad = it },
            placeholder = "1300"
        )
        InputField(
            label = buildAnnotatedString {
                append("Т")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("M") }
                append(", год:")
            }.toString(),
            value = hours,
            onValueChange = { hours = it },
            placeholder = "4000"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val c = current.replace(",", ".").toDoubleOrNull() ?: return@Button
                val hv = highVoltage.replace(",", ".").toDoubleOrNull() ?: return@Button
                val t = time.replace(",", ".").toDoubleOrNull() ?: return@Button
                val cl = calculatedLoad.replace(",", ".").toDoubleOrNull() ?: return@Button
                val h = hours.replace(",", ".").toDoubleOrNull() ?: return@Button

                val result = Task1Calculator.calculate(c, hv, t, cl, h)
                resultCurrentNormal = result.currentNormal.toString()
                resultCurrentPostAccident = result.currentPostAccident.toString()
                resultEconomicCrossSection = result.economicCrossSection.toString()
                resultThermalStability = result.thermalStability.toString()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }

        Spacer(modifier = Modifier.height(12.dp))

        ResultRow(
            prefix = "Розрахунковий струм для нормального режима: ",
            value = resultCurrentNormal,
            suffix = " А"
        )
        ResultRow(
            prefix = "Розрахунковий струм для післяаварійного режима: ",
            value = resultCurrentPostAccident,
            suffix = " А"
        )
        ResultRow(
            prefix = "Для внутрізаводської мережі вибираємо броньовані кабелі з паперовою ізоляцією в алюмінієвій оболонці типу ААБ з економічним перерізом : ",
            value = resultEconomicCrossSection,
            suffix = " мм²"
        )
        ResultRow(
            prefix = "Вибираємо кабель ААБ 10 3×25 з допустимим струмом 90 А. Однак за термічною стійкістю до дії струмів КЗ: ",
            value = resultThermalStability,
            suffix = " мм²"
        )
    }
}

@Composable
fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        singleLine = true
    )
}

@Composable
fun ResultRow(prefix: String, value: String, suffix: String) {
    if (value.isNotEmpty()) {
        Text(
            text = "$prefix$value$suffix",
            modifier = Modifier.padding(vertical = 4.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
