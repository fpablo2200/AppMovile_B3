package com.example.bimestre3.vista.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bimestre3.utils.helper

@Composable
fun ListaDiasScreen(onDiaSeleccionado: (String) -> Unit, onHoy: () -> Unit) {
    var dias by remember { mutableStateOf(listOf<String>()) }

    LaunchedEffect(Unit) {
        helper.obtenerDiasConRegistros { fechas -> dias = fechas }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = onHoy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ir al registro de HOY")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Historial de ejercicios:", style = MaterialTheme.typography.titleMedium)

        LazyColumn {
            items(dias.size) { index ->
                val dia = dias[index]
                Text(
                    text = dia,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDiaSeleccionado(dia) }
                        .padding(12.dp),
                    fontSize = 16.sp
                )
            }
        }
    }
}

