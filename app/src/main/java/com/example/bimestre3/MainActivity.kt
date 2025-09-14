package com.example.bimestre3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bimestre3.ui.theme.Bimestre3Theme
import com.example.bimestre3.utils.helper
import com.example.bimestre3.vista.app.*

import com.example.bimestre3.vista.login.*
import com.example.bimestre3.vista.register.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (helper.registro.isEmpty()) {
            helper.guardarReg(
                nombre = "Admin",
                apellido = "Principal",
                correo = "admin@demo.com",
                password = "1234",
                sexo = "M"
            )
        }
        setContent {
            Bimestre3Theme(dynamicColor = false) {
                AppInicio()
            }
        }
    }
}

// rutas de destino
@Composable
fun AppInicio(){
    var navControler = rememberNavController()

    NavHost(
        navController = navControler,
        startDestination = Routes.LOGIN
    ){
        composable (Routes.LOGIN){
            loginApp(
                onGoRegister = {navControler.navigate(Routes.REGISTER)},
                onGoRecupera = {navControler.navigate(Routes.RECUPERAR)},
                onDetalleApp = {navControler.navigate(Routes.PRINCIPAL)}
            )
        }

        composable (Routes.REGISTER){
            RegisterScreen(onBack = { navControler.popBackStack()})
        }

        composable (Routes.RECUPERAR){
            RecuperarScreen(onBack = { navControler.popBackStack()})
        }

        composable (Routes.PRINCIPAL){
            DetalleApp(onBack = { navControler.popBackStack()})
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProyectoTopAppBar(
    title: String,
    showBack: Boolean,
    onBack: (() -> Unit)? = null ,
    onSetting: (() -> Unit)? = null ,
    onMenu: (() -> Unit)? = null
) {
    TopAppBar(
        title = { Text(
            "Title" ,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold)
        },
        navigationIcon = {
            if(showBack){
                IconButton(onClick = {onBack?.invoke()}) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Regresar"
                    )
                }
            } else{
                IconButton(onClick = {onMenu?.invoke()}) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu"
                    )
                }
            }
        },
        actions = {
            // Boton de configuracion
            IconButton(onClick = {onSetting?.invoke()}) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Ajustes"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun loginApp(onGoRegister: () -> Unit, onGoRecupera: () -> Unit , onDetalleApp: () -> Unit) {

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SVisual") },
                navigationIcon = {
                    IconButton(onClick = { /* acción al presionar */ }) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Menú"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* acción al presionar */ }) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Ajustes"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) {
        padding ->
        // Contenido principal
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column (
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ){
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(240.dp)
                        .padding(bottom = 32.dp , top = 32.dp),
                    contentScale = ContentScale.Fit
                )
                // campo usuario
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Usuario") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // campo contraseña
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // boton de iniciar
                Button(
                    onClick = {
                    /* evento de iniciar sesion */
                        val result = helper.autenticar(username, password)
                        if (result.ok) {
                            onDetalleApp()
                        } else {
                            mensaje = result.mensaje ?: "usuario o contraseña incorrecta"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar Sesión")
                }
                if (mensaje.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(mensaje, color = Color.Red)
                }

                // recuperar  y crear botones
                TextButton(onClick = onGoRegister, modifier = Modifier.fillMaxWidth()) {
                    Text("Registrar")
                }

                TextButton(onClick = onGoRecupera, modifier = Modifier.fillMaxWidth()) {
                    Text("Recuperar contraseña")
                }
            }
        }
    }
}

@Preview
@Composable
fun SaludoPreview(){
    Bimestre3Theme(dynamicColor = false, darkTheme = false) {
        loginApp( onGoRegister = {} ,onGoRecupera = {} ,onDetalleApp = {} )
    }
}
