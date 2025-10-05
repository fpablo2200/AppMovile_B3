package com.example.bimestre3.vista.app


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bimestre3.ui.theme.Bimestre3Theme
import com.example.bimestre3.utils.helper



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleApp(onBack: () -> Unit) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    when {
                        currentRoute == "lista" -> Text("Historial de ejercicios")
                        currentRoute?.startsWith("detalle/") == true -> Text("Detalle del día")
                        else -> Text("Ejercicios")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    if (currentRoute != "lista") {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBackIosNew,
                                contentDescription = "Volver"
                            )
                        }
                    }
                },
                actions = {
                    if (currentRoute == "lista") {
                        IconButton(onClick = {
                            helper.auth.signOut()
                            helper.clearLocalCache()
                            onBack()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Opciones"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "lista",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("lista") {
                ListaDiasScreen(
                    onDiaSeleccionado = { fecha ->
                        navController.navigate("detalle/$fecha")
                    },
                    onHoy = {
                        navController.navigate("detalle/${helper.hoyString()}")
                    }
                )
            }

            composable("detalle/{fecha}") { backStack ->
                val fecha = backStack.arguments?.getString("fecha") ?: helper.hoyString()
                DetalleDiaScreen(
                    fecha = fecha,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}



@Composable
fun Cronometro() {
    var tiempo by remember { mutableStateOf(0L) }
    var corriendo by remember { mutableStateOf(false) }


    LaunchedEffect(corriendo) {
        while (corriendo) {
            kotlinx.coroutines.delay(1000L)
            tiempo += 1
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        val minutos = tiempo / 60
        val segundos = tiempo % 60
        Text(
            text = String.format("%02d:%02d", minutos, segundos),
            fontSize = 32.sp,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { corriendo = !corriendo }) {
                Text(if (corriendo) "Detener" else "Iniciar")
            }
            Button(onClick = {
                tiempo = 0
                corriendo = false
            }) {
                Text("Reiniciar")
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun SaludoPreview() {
    Bimestre3Theme(dynamicColor = false, darkTheme = false) {
        DetalleApp(onBack = {})
    }
}