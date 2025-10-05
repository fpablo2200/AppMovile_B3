package com.example.bimestre3.vista.app

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.filled.MicNone
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bimestre3.utils.helper
import java.util.Locale


@Composable
fun DetalleDiaScreen(fecha: String, onBack: () -> Unit) {
    val context = LocalContext.current

    var nombreEjercicio by remember { mutableStateOf("") }
    var repeticiones by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    var ejercicios by remember { mutableStateOf(listOf<helper.Ejercicio>()) }

    LaunchedEffect(fecha) {
        helper.cargarEjerciciosDeDia(fecha) { lista ->
            ejercicios = lista
        }
    }

    // reconocimiento de voz
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                nombreEjercicio = spokenText
            } else {
                Toast.makeText(context, "No se reconoció nada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            "Ejercicios del día $fecha",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (fecha == helper.hoyString()) {
            // cronometro
            Cronometro()

            OutlinedTextField(
                value = nombreEjercicio,
                onValueChange = { nombreEjercicio = it },
                label = { Text("Nombre del ejercicio") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                trailingIcon = {
                    IconButton(onClick = {

                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(
                                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                            )
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Di el nombre del ejercicio")
                        }
                        speechLauncher.launch(intent)
                    }) {
                        Icon(
                            imageVector = Icons.Default.MicNone,
                            contentDescription = "Hablar"
                        )
                    }
                }
            )

            OutlinedTextField(
                value = repeticiones,
                onValueChange = { repeticiones = it.filter { c -> c.isDigit() } },
                label = { Text("Repeticiones") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            OutlinedTextField(
                value = peso,
                onValueChange = { peso = it.filter { c -> c.isDigit() } },
                label = { Text("Peso (kg)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            ButtonView(
                nombreEjercicio = nombreEjercicio,
                repeticiones = repeticiones,
                peso = peso,
                onNombreChange = { nombreEjercicio = it },
                onRepeticionesChange = { repeticiones = it },
                onPesoChange = { peso = it },
                onAdded = {

                    helper.cargarEjerciciosDeDia(fecha) { lista -> ejercicios = lista }
                },
                onError = { err ->
                    mensaje = err ?: "Error al agregar ejercicio"
                }
            )

            if (mensaje.isNotEmpty()) {
                Text(
                    mensaje,
                    color = if (mensaje.contains("correctamente")) Color.Green else Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }


        FragmentView(ejercicios = ejercicios)

        Spacer(modifier = Modifier.height(16.dp))


        ContentView(ejercicios = ejercicios)
    }
}

@Composable
fun FragmentView(ejercicios: List<helper.Ejercicio>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF061A30))
            .padding(12.dp)
    ) {
        Text(
            "Detalle de ejercicios",
            fontSize = 16.sp,
            color = Color(0xFFFFC107)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ejercicios.size) { index ->
                val e = ejercicios[index]
                Text(
                    "- ${e.nombre} | ${e.repeticiones} rep x ${e.peso} kg",
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ContentView(ejercicios: List<helper.Ejercicio>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF061A30))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ejercicios.forEach { e ->
            Text(
                "- ${e.nombre} | ${e.repeticiones} rep x ${e.peso} kg",
                fontSize = 14.sp,
                color = Color(0xFFFFC107),
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        if (ejercicios.isNotEmpty()) {
            val cargaTotal = ejercicios.sumOf { it.repeticiones * it.peso }
            Text(
                "Carga total de la fecha: $cargaTotal kg",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
@Composable
fun ButtonView(
    nombreEjercicio: String,
    repeticiones: String,
    peso: String,
    onNombreChange: (String) -> Unit,
    onRepeticionesChange: (String) -> Unit,
    onPesoChange: (String) -> Unit,
    onAdded: () -> Unit,
    onError: (String?) -> Unit
) {
    var mensaje by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Button(
            onClick = {
                val reps = repeticiones.toIntOrNull() ?: 0
                val kg = peso.toIntOrNull() ?: 0

                // validar
                if (nombreEjercicio.isBlank() || reps <= 0 || kg <= 0) {
                    mensaje = "Complete todos los campos correctamente"
                    onError(mensaje)
                    return@Button
                }

                helper.agregarEjercicio(nombreEjercicio, reps, kg) { ok, error ->
                    if (ok) {
                        onNombreChange("")
                        onRepeticionesChange("")
                        onPesoChange("")
                        mensaje = "Ejercicio agregado correctamente"
                        onAdded()
                    } else {
                        mensaje = error ?: "Error al agregar ejercicio"
                        onError(mensaje)
                    }
                }
            },
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            Text("Agregar ejercicio")
        }

        if (mensaje.isNotEmpty()) {
            Text(
                mensaje,
                color = if (mensaje.contains("correctamente")) Color.Green else Color.Red,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}


