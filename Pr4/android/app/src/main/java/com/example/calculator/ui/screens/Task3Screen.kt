package com.example.calculator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calculator.logic.Task3Calculator

@Composable
fun Task3Screen() {
    var rSn by remember { mutableStateOf("") }
    var xSn by remember { mutableStateOf("") }
    var rSMin by remember { mutableStateOf("") }
    var xSMin by remember { mutableStateOf("") }

    var result by remember { mutableStateOf<Task3Calculator.Result?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Внесіть дані для визначення струмів КЗ Хмельницьких північних електричних мереж (ХПнЕМ):",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = rSn,
            onValueChange = { rSn = it },
            label = { Text("Rс.н, Ом:") },
            placeholder = { Text("10,65") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            singleLine = true
        )
        OutlinedTextField(
            value = xSn,
            onValueChange = { xSn = it },
            label = { Text("Xс.н, Ом:") },
            placeholder = { Text("24,02") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            singleLine = true
        )
        OutlinedTextField(
            value = rSMin,
            onValueChange = { rSMin = it },
            label = { Text("Rс.min, Ом:") },
            placeholder = { Text("34,88") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            singleLine = true
        )
        OutlinedTextField(
            value = xSMin,
            onValueChange = { xSMin = it },
            label = { Text("Xс.min, Ом:") },
            placeholder = { Text("65,68") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val r = rSn.replace(",", ".").toDoubleOrNull() ?: return@Button
                val x = xSn.replace(",", ".").toDoubleOrNull() ?: return@Button
                val rMin = rSMin.replace(",", ".").toDoubleOrNull() ?: return@Button
                val xMin = xSMin.replace(",", ".").toDoubleOrNull() ?: return@Button
                result = Task3Calculator.calculate(r, x, rMin, xMin)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }

        Spacer(modifier = Modifier.height(12.dp))

        result?.let { r ->
            Text(
                text = "Cтруми трифазного та двофазного КЗ на шинах 10 кВ в норм. та мін. режимах, приведені до напригу 110 кВ: " +
                        "Iш⁽³⁾=${r.iSh3} A, Iш⁽²⁾=${r.iSh2} A, Iш.min⁽³⁾=${r.iShMin3} A, Iш.min⁽²⁾=${r.iShMin2} A",
                modifier = Modifier.padding(vertical = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Дійсні струми трифазного та двофазного КЗ на шинах 10 кВ в норм. та мін. режимах: " +
                        "Iш.н⁽³⁾=${r.iShn3} A, Iш.н⁽²⁾=${r.iShn2} A, Iш.н.min⁽³⁾=${r.iShn3Min} A, Iш.н.min⁽²⁾=${r.iShn2Min} A",
                modifier = Modifier.padding(vertical = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Струми трифазного та двофазного КЗ в точці 10 в норм. та мін. режимах: " +
                        "Iл.н⁽³⁾=${r.iLn3} A, Iл.н⁽²⁾=${r.iLn2} A, Iл.н.min⁽³⁾=${r.iLnMin3} A, Iл.н.min⁽²⁾=${r.iLnMin2} A",
                modifier = Modifier.padding(vertical = 4.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
