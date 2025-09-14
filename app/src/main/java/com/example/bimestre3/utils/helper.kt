package com.example.bimestre3.utils

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

object helper {

    var registro = mutableListOf<Map<String, String>>()

    data class validarReultado(
        val ok: Boolean,
        val errores:List<String> = emptyList()
    )

    data class LoginResult(
        val ok: Boolean,
        val mensaje: String? = null,
        val usuario: Map<String, String>? = null
    )

    data class Ejercicio(
        val nombre: String,
        val repeticiones: Int,
        val peso: Int
    )

    private fun hoyString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun guardarReg(
        nombre: String,
        apellido: String,
        correo: String,
        password: String,
        sexo: String
    ) {
        val nuevoRegistro = mapOf(
            "nombre" to nombre,
            "apellido" to apellido,
            "correo" to correo,
            "password" to password,
            "sexo" to sexo
        )

        registro.add(nuevoRegistro)
    }


    fun autenticar(correo: String, password: String): LoginResult {
        val correoLimpi = correo.trim().lowercase()
        val user = registro.firstOrNull { it["correo"]?.trim()?.lowercase() == correoLimpi }
            ?: return LoginResult(ok = false, "usuario o contraseña incorrecta")

        return if (user["password"] == password) {
            LoginResult(true, usuario = user)
        } else {
            LoginResult(false, "usuario o contraseña incorrecta")
        }
    }

    // lista de ejercicios
    private val registrosPorDia = mutableMapOf<LocalDate, MutableList<Ejercicio>>()
    private var fechaActual: String = hoyString()
    private val listaActual: SnapshotStateList<Ejercicio> = mutableStateListOf()

    private fun ensureHoy() {
        val hoy = hoyString()
        if (hoy != fechaActual) {
            fechaActual = hoy
            listaActual.clear() // si cambió el día, limpiar la lista
        }
    }
    fun agregarEjercicio(nombre: String, repeticiones: Int, peso: Int): Boolean {
        if (nombre.isBlank() || repeticiones <= 0 || peso <= 0) return false
        ensureHoy()
        listaActual.add(Ejercicio(nombre.trim(), repeticiones, peso))
        return true
    }

    // Devuelve la lista observable del día actual
    fun ejerciciosHoy(): List<Ejercicio> = listaActual

    fun cargaTotalHoy(): Int = listaActual.sumOf { it.repeticiones * it.peso }

    fun limpiarHoy() { listaActual.clear() }

}
