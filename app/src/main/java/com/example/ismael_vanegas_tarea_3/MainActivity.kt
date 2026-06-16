package com.example.ismael_vanegas_tarea_3

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ismael_vanegas_tarea_3.ui.theme.Ismael_vanegas_tarea_3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ismael_vanegas_tarea_3Theme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "pantalla_inicio") {
                    composable("pantalla_inicio") { PantallaInicio(navController) }
                    composable(
                        route = "resultado/{nombre}/{imc}",
                        arguments = listOf(
                            navArgument("nombre") { type = NavType.StringType },
                            navArgument("imc") { type = NavType.FloatType }
                        )
                    ) { backStackEntry ->
                        val nombre = backStackEntry.arguments?.getString("nombre") ?: ""
                        val imc = backStackEntry.arguments?.getFloat("imc") ?: 0f
                        PantallaResultado(nombre, imc, navController)
                    }
                }
            }
        }
    }
}

// Colores reutilizables
private val colorPrincipal = Color(0xFF6C63FF)
private val colorFondo1 = Color(0xFF1A1A2E)
private val colorFondo2 = Color(0xFF16213E)
private val colorCard = Color(0xFF1F1F33)
private val colorTextoClaro = Color(0xFFD1D5DB)

fun colorPorCategoria(imc: Float): Color = when {
    imc < 18.5f -> Color(0xFFFF5252)
    imc < 25f -> Color(0xFF69F0AE)
    imc < 30f -> Color(0xFFFFD740)
    else -> Color(0xFFFF5252)
}

fun iconoPorCategoria(imc: Float): String = when {
    imc < 18.5f -> "⚠️"
    imc < 25f -> "✅"
    imc < 30f -> "⚡"
    else -> "🔴"
}

// Función para los colores de cada TextField — evita repetir el bloque colors = ...
@Composable
private fun coloresTextField(isError: Boolean = false) = OutlinedTextFieldDefaults.colors(
    // Texto que escribe el usuario — FIX: color blanco explícito
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    // Fondo transparente para que se vea el Card oscuro
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    // Bordes
    focusedBorderColor = if (isError) Color(0xFFFF5252) else colorPrincipal,
    unfocusedBorderColor = if (isError) Color(0xFFFF5252).copy(alpha = 0.6f) else colorPrincipal.copy(alpha = 0.6f),
    errorBorderColor = Color(0xFFFF5252),
    // Íconos
    focusedLeadingIconColor = colorPrincipal,
    unfocusedLeadingIconColor = colorPrincipal.copy(alpha = 0.7f),
    errorLeadingIconColor = Color(0xFFFF5252),
    // Label (texto flotante) — FIX: color visible sobre fondo oscuro
    focusedLabelColor = colorPrincipal,
    unfocusedLabelColor = colorTextoClaro,
    errorLabelColor = Color(0xFFFF5252),
    // Cursor
    cursorColor = colorPrincipal,
    errorCursorColor = Color(0xFFFF5252)
)

@Composable
fun PantallaInicio(navController: NavController, modifier: Modifier = Modifier) {
    var nombre by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }
    var mostrarError by remember { mutableStateOf(false) }
    var mostrarAlertaAltura by remember { mutableStateOf(false) }
    var nombrePendiente by remember { mutableStateOf("") }
    var pesoPendiente by remember { mutableStateOf(0.0) }
    var alturaPendiente by remember { mutableStateOf(0.0) }

    val calcularYNavegar: (String, Double, Double) -> Unit = { nombreActual, pesoActual, alturaActual ->
        val imc = pesoActual / (alturaActual * alturaActual)
        Log.d("IMC", "Calculado: $imc")
        val nombreEncoded = Uri.encode(nombreActual)
        nombre = ""
        peso = ""
        altura = ""
        navController.navigate("resultado/$nombreEncoded/${imc.toFloat()}")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = listOf(colorFondo1, colorFondo2))
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = colorCard),
            border = BorderStroke(1.dp, Color(0xFFFF5252).copy(alpha = if (mostrarError) 1f else 0f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Título
                Text(
                    text = "Calculadora IMC",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Ingresa tus datos",
                    fontSize = 13.sp,
                    color = colorTextoClaro
                )

                // Campo Nombre
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = coloresTextField()
                )

                // Campo Peso
                OutlinedTextField(
                    value = peso,
                    onValueChange = {
                        peso = it
                        if (mostrarError) mostrarError = false
                    },
                    label = { Text("Peso (kg)") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.FitnessCenter, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = mostrarError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = coloresTextField(isError = mostrarError)
                )

                // Campo Altura
                OutlinedTextField(
                    value = altura,
                    onValueChange = {
                        altura = it
                        if (mostrarError) mostrarError = false
                    },
                    label = { Text("Altura (m)") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Height, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = mostrarError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = coloresTextField(isError = mostrarError)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Botón calcular
                Button(
                    onClick = {
                        val pesoVal = peso.trim().toDoubleOrNull()
                        val alturaVal = altura.trim().toDoubleOrNull()

                        if (pesoVal == null || alturaVal == null || pesoVal <= 0 || alturaVal <= 0) {
                            mostrarError = true
                        } else {
                            mostrarError = false
                            val nombreLimpio = nombre.trim()
                            if (alturaVal > 2.5) {
                                nombrePendiente = nombreLimpio
                                pesoPendiente = pesoVal
                                alturaPendiente = alturaVal
                                mostrarAlertaAltura = true
                            } else {
                                calcularYNavegar(nombreLimpio, pesoVal, alturaVal)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorPrincipal)
                ) {
                    Text(
                        text = "Calcular IMC →",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Mensaje de error
                AnimatedVisibility(visible = mostrarError) {
                    Text(
                        text = "⚠️ Por favor, ingresa valores válidos",
                        color = Color(0xFFFF5252),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        if (mostrarAlertaAltura) {
            AlertDialog(
                onDismissRequest = { mostrarAlertaAltura = false },
                title = { Text("¿Altura correcta?") },
                text = {
                    Text(
                        "Ingresaste una altura de ${"%.2f".format(alturaPendiente)} m. " +
                            "Ese valor es poco habitual. Si querias ingresar centimetros, " +
                            "usa formato en metros (por ejemplo, 1.68 en lugar de 168). " +
                            "¿Deseas continuar de todos modos?"
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            mostrarAlertaAltura = false
                            calcularYNavegar(nombrePendiente, pesoPendiente, alturaPendiente)
                        }
                    ) {
                        Text("Si, continuar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarAlertaAltura = false }) {
                        Text("Revisar altura")
                    }
                }
            )
        }
    }
}

@Composable
fun PantallaResultado(nombre: String, imc: Float, navController: NavController) {
    val colorCategoria = colorPorCategoria(imc)
    val categoria = when {
        imc < 18.5f -> "Bajo peso"
        imc < 25f   -> "Peso normal"
        imc < 30f   -> "Sobrepeso"
        else        -> "Obesidad"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1F33))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(
                    text = "Hola, $nombre",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "tu resultado es:",
                    fontSize = 14.sp,
                    color = Color(0xFFB0B0B0)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colorCategoria.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "%.1f".format(imc),
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorCategoria,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "IMC",
                            fontSize = 12.sp,
                            color = Color(0xFFB0B0B0),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = iconoPorCategoria(imc),
                    fontSize = 36.sp
                )

                Text(
                    text = categoria,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorCategoria,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6C63FF)
                    )
                ) {
                    Text(text = "← Volver")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ImcCalculatorScreenPreview() {
    Ismael_vanegas_tarea_3Theme {
        PantallaInicio(rememberNavController())
    }
}