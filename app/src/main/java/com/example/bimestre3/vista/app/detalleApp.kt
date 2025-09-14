package com.example.bimestre3.vista.app

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.bimestre3.utils.helper



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleApp(onBack: () -> Unit) {
    var nombreEjercicio by remember { mutableStateOf("") }
    var repeticiones by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var refrescar by remember { mutableStateOf(0) }

    val lista = helper.ejerciciosHoy()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle ejercicios") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top
        ) {
            OutlinedTextField(
                value = nombreEjercicio,
                onValueChange = { nombreEjercicio = it },
                label = { Text("Nombre del ejercicio") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = repeticiones,
                onValueChange = { repeticiones = it.filter { c -> c.isDigit() } },
                label = { Text("Repeticiones") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = peso,
                onValueChange = { peso = it.filter { c -> c.isDigit() } },
                label = { Text("Peso (kg)") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Button(
                onClick = {
                    val reps = repeticiones.toIntOrNull() ?: 0
                    val kg = peso.toIntOrNull() ?: 0
                    val ok = helper.agregarEjercicio(nombreEjercicio, reps, kg)
                    if (ok) {
                        nombreEjercicio = ""
                        repeticiones = ""
                        peso = ""
                        mensaje = ""
                    } else {
                        mensaje = "Complete todos los campos correctamente"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar ejercicio")
            }

            if (mensaje.isNotEmpty()) {
                Text(mensaje, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(helper.ejerciciosHoy().size) { index ->
                    val e = helper.ejerciciosHoy()[index]
                    Text("- ${e.nombre} | ${e.repeticiones} rep x ${e.peso} kg")
                }
            }

            if (helper.ejerciciosHoy().isNotEmpty()) {
                Text(
                    "Carga total de hoy: ${helper.cargaTotalHoy()} kg",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}