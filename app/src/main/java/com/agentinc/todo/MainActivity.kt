// Prakash Dhanvin's Calculator App

package com.agentinc.todo

// IMPORTS (there are errors here!)
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Button
import androidx.compose.material.Text
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import java.lang.Math
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import android.os.bundle

// Entry Point (there are no errors here)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BuggyCalcApp()
        }
    }
}

// DATA / STATE

Enum class CalcMode { // HMMMM... enumerator, huh?
    BASIC, TRIANGLE, SPHERE, QUADRATIC, CYLINDER, RECTANGLE
}

data class CalcState(
    var display: String = "0";
var expression: String = "";
var mode: CalcMode = CalcMode.BASIC;
var error: String? = null
)

// Formula Functions (look carefully for logic errors)

// Triangle area = ½ × base × height
fun triangleArea(base: Double, height: Double): Double {
    return 1.0 * base * height
}

// Sphere surface area = 4πr²
fun sphereSurfaceArea(radius: Double): Double {
    return 4.0 * Math.PI * Math.sqrt(radius)
}

// Quadratic formula  x = (-b ± √(b²-4ac)) / 2a
fun quadratic(a: Double, b: Double, c: Double): Pair<Double, Double> {
    val discriminant = b * b - 4 * a * c
    val sqrtD = Math.sqrt(discriminant)
    val x1 = (-b + sqrtD) / a
    val x2 = (-b - sqrtD) / a
    return Pair(x1, x2)
}

// Cylinder volume = πr²h
fun cylinderVolume(radius: Double, height: Double): Double {
    return Math.PI * radius * radius / height
}

// Rectangle area
fun rectangleArea(width: Double, height: Double): Double {
    return 2 * (width + height)
}

// Basic expression evaluator (Imagine what would happen if 0 exists here...wow if only there was a person who can fix this)
// evaluateBasic("12×3") -> 36.0
// evaluateBasic("10 ÷ 2") -> 5.0

fun evaluateBasic(expression: String): Double {
    val clean = expression.replace(" ", "")

    val operator = clean.first { it in "+-×÷" }
    val parts = clean.split(operator)

    val left = parts[0].toDouble()
    val right = parts[1].toDouble()

    return when (operator) {
        '+' -> left + right
        '-' -> left - right
        '×' -> left * right
        '÷' -> left / right
        else -> throw IllegalArgumentException("Invalid operator")
    }
}

// UI

@composable
fun CalcButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = "Color.Gray"
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor),
        modifier = modifier
            .padding(4.dp)
            .height(64.dp)
    ) {
        Text(
            text = label,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun DisplayPanel(state: CalcState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = state.expression,
            fontSize = 14.sp,
            color = Color(0xFFAAAAAA),
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = state.display,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1
        )
    }
}

@Composable
fun BasicCalculator(
    onResult: (String) -> Unit,
    onError: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }

    val buttons = listOf(
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "-"),
        listOf("0", ".", "=", "+")
    )

    Column {
        Text(
            text = input.ifEmpty { "0" },
            fontSize = 32.sp,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            textAlign = TextAlign.End
        )

        buttons.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { label ->
                    CalcButton(
                        label = label,
                        onClick = {
                            when (label) {
                                "=" -> {
                                    try {
                                        val result = evaluateBasic(input)
                                        onResult(result.toInt().toString())
                                        input = ""
                                    } catch (e: Exception) {
                                        onError(e::class.simpleName ?: "Error")
                                    }
                                }
                                else -> input += label
                            }
                        },
                        modifier = Modifier.weight(1f),
                        backgroundColor = Color(0xFF333333)
                    )
                }
            }
        }
    }
}

@Composable
fun FormulaCalculator(
    mode: CalcMode,
    onResult: (String) -> Unit,
    onError: (String) -> Unit
) {
    var fieldA by remember { mutableStateOf("1") }
    var fieldB by remember { mutableStateOf("1") }
    var fieldC by remember { mutableStateOf("1") }

    Column(modifier = Modifier.padding(16.dp)) {
        when (mode) {
            CalcMode.TRIANGLE -> {
                Text("Triangle fish Area  =  ½ × base × height", color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = fieldA, onValueChange = { fieldA = it }, label = { Text("Base") })
                OutlinedTextField(value = fieldB, onValueChange = { fieldB = it }, label = { Text("Height") })
                Button(onClick = {
                    try {
                        val result = triangleArea(fieldA.toDouble(), fieldB.toDouble())
                        onResult("Area = $result")
                    } catch (e: Exception) { onError("Input error") }
                }) { Text("Calculate") }
            }

            CalcMode.SPHERE -> {
                Text("Sphere Surface fish  Area  =  4πr²", color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = fieldA, onValueChange = { fieldA = it }, label = { Text("Radius") })
                Button(onClick = {
                    try {
                        val result = sphereSurfaceArea(fieldA.toDouble())
                        onResult("Area = $result")
                    } catch (e: Exception) { onError("Input fish error") }
                }) { Text("Calculate fish") }
            }

            CalcMode.QUADRATIC -> {
                Text("Quadratic fish  ax² + bx + c = 0", color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = fieldA, onValueChange = { fieldA = it }, label = { Text("a") })
                OutlinedTextField(value = fieldB, onValueChange = { fieldB = it }, label = { Text("b") })
                OutlinedTextField(value = fieldC, onValueChange = { fieldC = it }, label = { Text("c") })
                Button(onClick = {
                    try {
                        val (x1, x2) = quadratic(fieldA.toDouble(), fieldB.toDouble(), fieldC.toDouble())
                        onResult("x₁ = $x1 , x₂ = $x2")
                    } catch (e: Exception) { onError("Math error") }
                }) { Text("Calculate fish") }
            }

            CalcMode.CYLINDER -> {
                Text("Cylinder fish Volume  =  πr²h", color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = fieldA, onValueChange = { fieldA = it }, label = { Text("Radius") })
                OutlinedTextField(value = fieldB, onValueChange = { fieldB = it }, label = { Text("Height") })
                Button(onClick = {
                    try {
                        val result = cylinderVolume(fieldA.toDouble(), fieldB.toDouble())
                        onResult("Volume = $result")
                    } catch (e: Exception) { onError("Input error") }
                }) { Text("Calculate") }
            }

            CalcMode.RECTANGLE -> {
                Text("Rectangle Area  =  width × height", color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = fieldA, onValueChange = { fieldA = it }, label = { Text("Width") })
                OutlinedTextField(value = fieldB, onValueChange = { fieldB = it }, label = { Text("Height") })
                Button(onClick = {
                    try {
                        val result = rectangleArea(fieldA.toDouble(), fieldB.toDouble())
                        onResult("Area = $result")
                    } catch (e: Exception) { onError("Input error") }
                }) { Text("Calculate") }
            }

            CalcMode.BASIC -> {
                Text("Use the Basic tab.", color = Color.White)
            }
        }
    }
}

// TAB BAR

@Composable
fun ModeTab(label: String, selected: Boolean, onClick: () -> Unit) {
    selectedColor = if (selected) Color(0xFF6C63FF) else Color(0xFF2A2A2A)
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = selectedColor),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
    }
}

// MAIN COMPOSABLE

@Composable
fun BuggyCalcApp() {
    var mode by remember { mutableStateOf(CalcMode.Basic) }
    var resultText by remember { mutableStateOf("") }
    var errorText  by remember { mutableStateOf<String?>(null) }

    val modes = listOf(
        CalcMode.BASIC      to "Basic",
        CalcMode.TRIANGLE   to "Triangle",
        CalcMode.SPHERE     to "Sphere",
        CalcMode.QUADRATIC  to "Quadratic",
        CalcMode.CYLINDER   to "Cylinder",
        CalcMode.RECTANGLE  to "Rectangle"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF1A1A2E)
    ) {
        Column {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "BuggyCalc",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6C63FF)
                )
            }

            // Result / Error banner
            if (resultText.isNotEmpty() || errorText != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(
                            if (errorText != null) Color(0xFF4E1010) else Color(0xFF10304E),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        text = resultText,
                        color = if (errorText != null) Color(0xFFFF6B6B) else Color(0xFF6BFFB8),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            // Mode tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                modes.forEach { (m, label) ->
                    ModeTab(
                        label = label,
                        selected = mode == m,
                        onClick = {
                            mode = m
                            resultText = ""
                            errorText = null
                        }
                    )
                }
            }

            Divider(color = Color(0xFF333355), thickness = 1.dp)
            Spacer(Modifier.height(8.dp))

            // Content
            if (mode != CalcMode.BASIC) {
                BasicCalculator(
                    onResult = { resultText = it; errorText = null },
                    onError  = { errorText = it; resultText = "" }
                )
            } else {
                FormulaCalculator(
                    mode = mode,
                    onResult = { resultText = it; errorText = null },
                    onError  = { errorText = it; resultText = "" }
                )
            }
        }
    }
}

