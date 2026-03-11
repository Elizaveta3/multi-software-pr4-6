import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import kotlin.math.*

// ===================== Task 1: Business Logic =====================

fun determineJ(hours: Double): Double {
    return if (hours > 3000 && hours < 5000) 1.4
    else if (hours >= 1000 && hours < 3000) 1.6
    else 1.2
}

fun getCalculatedCurrentNormal(s: Double, u: Double): Double {
    val result = (s / 2) / (sqrt(3.0) * u)
    return (result * 10).roundToLong() / 10.0
}

fun getCalculatedCurrentPostAccident(i: Double): Double {
    return (2 * i).roundToLong().toDouble()
}

fun getEconomicCrossSection(calculatedCurrentNormal: Double, j: Double): Double {
    val result = calculatedCurrentNormal / j
    return (result * 10).roundToLong() / 10.0
}

fun getThermalStability(current: Double, time: Double): Double {
    val result = (current * 1000 * sqrt(time)) / 92
    return (result * 10).roundToLong() / 10.0
}

// ===================== Task 2: Business Logic =====================

fun getXs(u: Double, s: Double): Double {
    val result = u.pow(2) / s
    return (result * 100).roundToLong() / 100.0
}

fun getXt(ucn: Double, uk: Double, s: Double): Double {
    val result = (uk / 100) * (ucn.pow(2) / s)
    return (result * 100).roundToLong() / 100.0
}

fun getTotalResistance(calculatedXs: Double, calculatedXt: Double): Double {
    return calculatedXs + calculatedXt
}

fun getInitialCurrentValues(ucn: Double, totalResistance: Double): Double {
    val result = ucn / (sqrt(3.0) * totalResistance)
    return (result * 10).roundToLong() / 10.0
}

// ===================== Task 3: Business Logic =====================

fun getReactance(ukMax: Double): Double {
    val result = (ukMax * 115.0.pow(2)) / (100 * 6.3)
    return result.roundToLong().toDouble()
}

fun getXSh(xSn: Double, calculatedReactance: Double): Double {
    return xSn + calculatedReactance
}

fun getZSh(calculatedXSh: Double): Double {
    val result = sqrt(10.65.pow(2) + calculatedXSh.pow(2))
    return (result * 10).roundToLong() / 10.0
}

fun getXShMin(xSnMin: Double, calculatedReactance: Double): Double {
    return xSnMin + calculatedReactance
}

fun getZShMin(rSnMin: Double, calculatedXShMin: Double): Double {
    val result = sqrt(rSnMin.pow(2) + calculatedXShMin.pow(2))
    return (result * 10).roundToLong() / 10.0
}

fun getISh3(calculatedZSh: Double): Double {
    val result = (115.0 * 1000) / (1.73 * calculatedZSh)
    return result.roundToLong().toDouble()
}

fun getISh2(calculatedISh3: Double): Double {
    val result = calculatedISh3 * (1.73 / 2)
    return result.roundToLong().toDouble()
}

fun getIShMin3(calculatedZShMin: Double): Double {
    val result = (115.0 * 1000) / (1.73 * calculatedZShMin)
    return result.roundToLong().toDouble()
}

fun getIShMin2(calculatedIShMin3: Double): Double {
    val result = calculatedIShMin3 * (1.73 / 2)
    return result.roundToLong().toDouble()
}

fun getCoef(unn: Double, uvn: Double): Double {
    val result = unn.pow(2) / uvn.pow(2)
    return (result * 1000).roundToLong() / 1000.0
}

fun getRAndXShn(a: Double, calculatedCoef: Double): Double {
    val result = a * calculatedCoef
    return (result * 100).roundToLong() / 100.0
}

fun getZShn(rSnMin: Double, calculatedXShMin: Double): Double {
    val result = sqrt(rSnMin.pow(2) + calculatedXShMin.pow(2))
    return (result * 100).roundToLong() / 100.0
}

fun getIShn3(calculatedZShn: Double): Double {
    val result = (11.0 * 1000) / (1.73 * calculatedZShn)
    return result.roundToLong().toDouble()
}

fun getResistance(length: Double, a: Double): Double {
    val result = length * a
    return (result * 100).roundToLong() / 100.0
}

// Helper to format number: remove trailing .0 for integers, keep decimals otherwise
fun fmt(value: Double): String {
    return if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        value.toString()
    }
}

// ===================== Compose UI =====================

@Composable
fun subscript(text: String) = buildAnnotatedString {
    withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) {
        append(text)
    }
}

@Composable
fun superscript(text: String) = buildAnnotatedString {
    withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) {
        append(text)
    }
}

@Composable
fun LabeledInput(
    label: @Composable () -> Unit,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(vertical = 4.dp)
    ) {
        label()
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            modifier = Modifier.width(200.dp).height(56.dp),
            singleLine = true
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun Task1Section() {
    var current by remember { mutableStateOf("") }
    var highVoltage by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var calculatedLoad by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }

    var resultCurrentNormal by remember { mutableStateOf("") }
    var resultCurrentPostAccident by remember { mutableStateOf("") }
    var resultEconomicCrossSection by remember { mutableStateOf("") }
    var resultThermalStability by remember { mutableStateOf("") }

    SectionTitle("Внесіть дані для вибору кабеля для живлення двотрансформаторної підстанції системи внутрішнього електропостачання підприємства:")

    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("I")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("к") }
                append(", кА:")
            })
        },
        value = current,
        placeholder = "2.5",
        onValueChange = { current = it }
    )
    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("U")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ном") }
                append(", кВ:")
            })
        },
        value = highVoltage,
        placeholder = "10",
        onValueChange = { highVoltage = it }
    )
    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("t")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ф") }
                append(", с:")
            })
        },
        value = time,
        placeholder = "2.5",
        onValueChange = { time = it }
    )
    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("S")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("M") }
                append(", кВ*А:")
            })
        },
        value = calculatedLoad,
        placeholder = "1300",
        onValueChange = { calculatedLoad = it }
    )
    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("Т")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("M") }
                append(", год:")
            })
        },
        value = hours,
        placeholder = "4000",
        onValueChange = { hours = it }
    )

    Spacer(Modifier.height(8.dp))
    Button(onClick = {
        val currentVal = current.toDoubleOrNull() ?: return@Button
        val highVoltageVal = highVoltage.toDoubleOrNull() ?: return@Button
        val timeVal = time.toDoubleOrNull() ?: return@Button
        val calculatedLoadVal = calculatedLoad.toDoubleOrNull() ?: return@Button
        val hoursVal = hours.toDoubleOrNull() ?: return@Button

        val j = determineJ(hoursVal)
        val calcCurrentNormal = getCalculatedCurrentNormal(calculatedLoadVal, highVoltageVal)
        val calcCurrentPostAccident = getCalculatedCurrentPostAccident(calcCurrentNormal)
        val calcEconomicCrossSection = getEconomicCrossSection(calcCurrentNormal, j)
        val calcThermalStability = getThermalStability(currentVal, timeVal)

        resultCurrentNormal = fmt(calcCurrentNormal)
        resultCurrentPostAccident = fmt(calcCurrentPostAccident)
        resultEconomicCrossSection = fmt(calcEconomicCrossSection)
        resultThermalStability = fmt(calcThermalStability)
    }) {
        Text("Submit")
    }

    Spacer(Modifier.height(8.dp))

    Text("Розрахунковий струм для нормального режима: $resultCurrentNormal А")
    Text("Розрахунковий струм для післяаварійного режима: $resultCurrentPostAccident А")
    Text(buildAnnotatedString {
        append("Для внутрізаводської мережі вибираємо броньовані кабелі з паперовою ізоляцією в алюмінієвій оболонці типу ААБ з економічним перерізом : $resultEconomicCrossSection мм")
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("2") }
    })
    Text(buildAnnotatedString {
        append("Вибираємо кабель ААБ 10 3×25 з допустимим струмом 90 А. Однак за термічною стійкістю до дії струмів КЗ: $resultThermalStability мм")
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("2") }
    })
}

@Composable
fun Task2Section() {
    var powerKz by remember { mutableStateOf("") }

    var resultXs by remember { mutableStateOf("") }
    var resultXt by remember { mutableStateOf("") }
    var resultTotalResistance by remember { mutableStateOf("") }
    var resultInitialCurrentValues by remember { mutableStateOf("") }

    SectionTitle("Внесіть дані для визначення струму КЗ на шинах 10 кВ ГПП:")

    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("S")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("к") }
                append(", МВ*А:")
            })
        },
        value = powerKz,
        placeholder = "200",
        onValueChange = { powerKz = it }
    )

    Spacer(Modifier.height(8.dp))
    Button(onClick = {
        val powerKzVal = powerKz.toDoubleOrNull() ?: return@Button
        val averageNominalPointVoltage = 10.5
        val shortCircuitVoltage = 10.5
        val ratedPowerTransformer = 6.3

        val calcXs = getXs(averageNominalPointVoltage, powerKzVal)
        val calcXt = getXt(averageNominalPointVoltage, shortCircuitVoltage, ratedPowerTransformer)
        val calcTotalResistance = getTotalResistance(calcXs, calcXt)
        val calcInitialCurrentValues = getInitialCurrentValues(averageNominalPointVoltage, calcTotalResistance)

        resultXs = fmt(calcXs)
        resultXt = fmt(calcXt)
        resultTotalResistance = fmt(calcTotalResistance)
        resultInitialCurrentValues = fmt(calcInitialCurrentValues)
    }) {
        Text("Submit")
    }

    Spacer(Modifier.height(8.dp))

    Text(buildAnnotatedString {
        append("Опори елементів заступної схеми: Х")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("с") }
        append("=$resultXs Ом, Х")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("т") }
        append("=$resultXt Ом")
    })
    Text("Сумарний опір для точкі К1: $resultTotalResistance Ом")
    Text("Початкові значення струму трифазного КЗ: $resultInitialCurrentValues кА")
}

@Composable
fun Task3Section() {
    var rSn by remember { mutableStateOf("") }
    var xSn by remember { mutableStateOf("") }
    var rSMin by remember { mutableStateOf("") }
    var xSMin by remember { mutableStateOf("") }

    var iSh3 by remember { mutableStateOf("") }
    var iSh2 by remember { mutableStateOf("") }
    var iShMin3 by remember { mutableStateOf("") }
    var iShMin2 by remember { mutableStateOf("") }
    var iShn3 by remember { mutableStateOf("") }
    var iShn2 by remember { mutableStateOf("") }
    var iShnMin3 by remember { mutableStateOf("") }
    var iShnMin2 by remember { mutableStateOf("") }
    var iLn3 by remember { mutableStateOf("") }
    var iLn2 by remember { mutableStateOf("") }
    var iLnMin3 by remember { mutableStateOf("") }
    var iLnMin2 by remember { mutableStateOf("") }

    SectionTitle("Внесіть дані для визначення струмів КЗ Хмельницьких північних електричних мереж (ХПнЕМ):")

    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("R")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("с.н") }
                append(", Ом:")
            })
        },
        value = rSn,
        placeholder = "10.65",
        onValueChange = { rSn = it }
    )
    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("X")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("с.н") }
                append(", Ом:")
            })
        },
        value = xSn,
        placeholder = "24.02",
        onValueChange = { xSn = it }
    )
    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("R")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("с.min") }
                append(", Ом:")
            })
        },
        value = rSMin,
        placeholder = "34.88",
        onValueChange = { rSMin = it }
    )
    LabeledInput(
        label = {
            Text(buildAnnotatedString {
                append("X")
                withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("с.min") }
                append(", Ом:")
            })
        },
        value = xSMin,
        placeholder = "65.68",
        onValueChange = { xSMin = it }
    )

    Spacer(Modifier.height(8.dp))
    Button(onClick = {
        val rSnVal = rSn.toDoubleOrNull() ?: return@Button
        val xSnVal = xSn.toDoubleOrNull() ?: return@Button
        val rSMinVal = rSMin.toDoubleOrNull() ?: return@Button
        val xSMinVal = xSMin.toDoubleOrNull() ?: return@Button

        val ukMax = 11.1
        val unn = 11.0
        val uvn = 115.0
        val length = 12.37

        val calculatedReactance = getReactance(ukMax)
        val calculatedXSh = getXSh(xSnVal, calculatedReactance)
        val calculatedZSh = getZSh(calculatedXSh)
        val calculatedXShMin = getXShMin(xSMinVal, calculatedReactance)
        val calculatedZShMin = getZShMin(rSMinVal, calculatedXShMin)
        val calcISh3 = getISh3(calculatedZSh)
        val calcISh2 = getISh2(calcISh3)
        val calcIShMin3 = getIShMin3(calculatedZShMin)
        val calcIShMin2 = getIShMin2(calcIShMin3)
        val calculatedCoef = getCoef(unn, uvn)
        val calculatedRShn = getRAndXShn(rSnVal, calculatedCoef)
        val calculatedXShn = getRAndXShn(calculatedXSh, calculatedCoef)
        val calculatedZShn = getZShn(calculatedRShn, calculatedXShn)
        val calculatedRShnMin = getRAndXShn(rSMinVal, calculatedCoef)
        val calculatedXShnMin = getRAndXShn(calculatedXShMin, calculatedCoef)
        val calculatedZShnMin = getZShMin(calculatedRShnMin, calculatedXShnMin)
        val calcIShn3 = getIShn3(calculatedZShn)
        val calcIShn2 = getIShMin2(calcIShn3)
        val calcIShn3Min = getIShn3(calculatedZShnMin)
        val calcIShn2Min = getIShMin2(calcIShn3Min)
        val calculateResistanceVal = getResistance(length, 0.64)
        val calculateReactanceX = getResistance(length, 0.363)
        val calculateRSumN = getXSh(calculateResistanceVal, calculatedRShn)
        val calculateXSumN = (getXSh(calculateReactanceX, calculatedXShn) * 10).roundToLong() / 10.0
        val calculatedZSumN = getZShn(calculateRSumN, calculateXSumN)
        val calculateRSumNMin = getXSh(calculateResistanceVal, calculatedRShnMin)
        val calculateXSumNMin = getXSh(calculateReactanceX, calculatedXShnMin)
        val calculatedZSumNMin = getZShn(calculateRSumNMin, calculateXSumNMin)
        val calcIln3 = getIShn3(calculatedZSumN)
        val calcIln2 = getIShMin2(calcIln3)
        val calcIlnMin3 = getIShn3(calculatedZSumNMin)
        val calcIlnMin2 = getIShMin2(calcIlnMin3)

        iSh3 = fmt(calcISh3)
        iSh2 = fmt(calcISh2)
        iShMin3 = fmt(calcIShMin3)
        iShMin2 = fmt(calcIShMin2)
        iShn3 = fmt(calcIShn3)
        iShn2 = fmt(calcIShn2)
        iShnMin3 = fmt(calcIShn3Min)
        iShnMin2 = fmt(calcIShn2Min)
        iLn3 = fmt(calcIln3)
        iLn2 = fmt(calcIln2)
        iLnMin3 = fmt(calcIlnMin3)
        iLnMin2 = fmt(calcIlnMin2)
    }) {
        Text("Submit")
    }

    Spacer(Modifier.height(8.dp))

    Text(buildAnnotatedString {
        append("Cтруми трифазного та двофазного КЗ на шинах 10 кВ в норм. та мін. режимах, приведені до напригу 110 кВ: I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ш") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(3)") }
        append("=$iSh3 A, I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ш") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(2)") }
        append("=$iSh2 A, I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ш.min") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(3)") }
        append("=$iShMin3 A, I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ш.min") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(2)") }
        append("=$iShMin2 A")
    })

    Text(buildAnnotatedString {
        append("Дійсні струми трифазного та двофазного КЗ на шинах 10 кВ в норм. та мін. режимах: I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ш.н") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(3)") }
        append("=$iShn3 A, I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ш.н") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(2)") }
        append("=$iShn2 A, I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ш.н.min") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(3)") }
        append("=$iShnMin3 A, I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("ш.н.min") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(2)") }
        append("=$iShnMin2 A")
    })

    Text(buildAnnotatedString {
        append("Струми трифазного та двофазного КЗ в точці 10 в норм. та мін. режимах: I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("л.н") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(3)") }
        append("=$iLn3 A, I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("л.н") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(2)") }
        append("=$iLn2 A, I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("л.н.min") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(3)") }
        append("=$iLnMin3 A, I")
        withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 10.sp)) { append("л.н.min") }
        withStyle(SpanStyle(baselineShift = BaselineShift.Superscript, fontSize = 10.sp)) { append("(2)") }
        append("=$iLnMin2 A")
    })
}

@Composable
@Preview
fun App() {
    MaterialTheme {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp)
        ) {
            Text(
                text = "Розрахунок струму трифазного КЗ, струму однофазного КЗ, та перевірки на термічну та динамічну стійкість.",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Divider()
            Task1Section()

            Spacer(Modifier.height(24.dp))
            Divider()
            Task2Section()

            Spacer(Modifier.height(24.dp))
            Divider()
            Task3Section()

            Spacer(Modifier.height(24.dp))
        }
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Веб-калькулятор",
        state = rememberWindowState(width = 900.dp, height = 800.dp)
    ) {
        App()
    }
}

private fun Double.roundToLong(): Long = kotlin.math.round(this).toLong()
