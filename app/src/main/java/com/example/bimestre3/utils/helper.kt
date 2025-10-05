package com.example.bimestre3.utils

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.firebase.firestore.FirebaseFirestore


object helper {


    val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    data class ValidarResultado(
        val ok: Boolean,
        val errores: List<String> = emptyList()
    )

    data class LoginResult(
        val ok: Boolean,
        val mensaje: String? = null,
        val usuario: Map<String, Any>? = null
    )

    data class Ejercicio(
        val nombre: String,
        val repeticiones: Int,
        val peso: Int,
        val fecha: String = hoyString()
    )

     fun hoyString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun guardarReg(
        nombre: String,
        apellido: String,
        correo: String,
        password: String,
        sexo: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        // crear usuario
        auth.createUserWithEmailAndPassword(correo.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        val nuevoRegistro = hashMapOf(
                            "uid" to user.uid,
                            "nombre" to nombre,
                            "apellido" to apellido,
                            "correo" to correo.trim(),
                            "sexo" to sexo
                        )

                        db.collection("usuarios")
                            .document(user.uid)
                            .set(nuevoRegistro)
                            .addOnSuccessListener {
                                onResult(true, "Usuario registrado con éxito")
                            }
                            .addOnFailureListener { e ->
                                onResult(false, "Error al guardar en Firestore: ${e.message}")
                            }
                    } else {
                        onResult(false, "No se pudo obtener el usuario después del registro")
                    }
                } else {
                    onResult(false, "Error en Firebase Auth: ${task.exception?.message}")
                }
            }
    }

    fun validarRegistro(
        nombre: String,
        apellido: String,
        correo: String,
        password: String,
        sexo: String
    ): Boolean {
        return nombre.isNotBlank() &&
                apellido.isNotBlank() &&
                correo.isNotBlank() &&
                password.isNotBlank() &&
                sexo.isNotBlank()
    }


    fun autenticar(correo: String, password: String, onResult: (LoginResult) -> Unit) {
        auth.signInWithEmailAndPassword(correo.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    db.collection("usuarios")
                        .document(user!!.uid)
                        .get()
                        .addOnSuccessListener { doc ->
                            onResult(LoginResult(true, usuario = doc.data))
                        }
                        .addOnFailureListener { e ->
                            onResult(LoginResult(false, "Error al obtener datos: ${e.message}"))
                        }
                } else {
                    onResult(LoginResult(false, "Usuario o contraseña incorrecta"))
                }
            }
    }



    // --- Lista de ejercicios ---
    private var fechaActual: String = hoyString()
    private val listaActual: SnapshotStateList<Ejercicio> = mutableStateListOf()

    private fun ensureHoy() {
        val hoy = hoyString()
        if (hoy != fechaActual) {
            fechaActual = hoy
            listaActual.clear()
        }
    }

    // aregar ejercicio
    fun agregarEjercicio(nombre: String, repeticiones: Int, peso: Int, onResult: ((Boolean, String?) -> Unit)? = null): Boolean {
        if (nombre.isBlank() || repeticiones <= 0 || peso <= 0) return false
        ensureHoy()

        val user = auth.currentUser ?: run {
            onResult?.invoke(false, "Usuario no logueado")
            return false
        }

        val ejercicio = Ejercicio(nombre.trim(), repeticiones, peso, hoyString())

        // Actualizar Firestore
        val docRef = db.collection("usuarios")
            .document(user.uid)
            .collection("ejercicios")
            .document(ejercicio.fecha)

        docRef.get().addOnSuccessListener { snapshot ->
            val listaExistente = snapshot.get("lista") as? List<Map<String, Any>> ?: emptyList()
            val nuevaLista = listaExistente.toMutableList()
            nuevaLista.add(mapOf(
                "nombre" to ejercicio.nombre,
                "repeticiones" to ejercicio.repeticiones,
                "peso" to ejercicio.peso
            ))
            docRef.set(mapOf("lista" to nuevaLista))
                .addOnSuccessListener { onResult?.invoke(true, null) }
                .addOnFailureListener { e -> onResult?.invoke(false, e.message) }
        }.addOnFailureListener { e ->
            onResult?.invoke(false, e.message)
        }

        listaActual.add(ejercicio)
        return true
    }

    // cargar ejercicio
    fun cargarEjerciciosHoy() {
        val user = auth.currentUser ?: return
        val hoy = hoyString()
        val docRef = db.collection("usuarios")
            .document(user.uid)
            .collection("ejercicios")
            .document(hoy)

        docRef.get().addOnSuccessListener { snapshot ->
            val listaFirebase = snapshot.get("lista") as? List<Map<String, Any>> ?: emptyList()
            listaActual.clear()
            listaFirebase.forEach { map ->
                val nombre = map["nombre"] as? String ?: ""
                val reps = (map["repeticiones"] as? Long)?.toInt() ?: 0
                val peso = (map["peso"] as? Long)?.toInt() ?: 0
                listaActual.add(Ejercicio(nombre, reps, peso, hoy))
            }
        }
    }

    fun ejerciciosHoy(): List<Ejercicio> = listaActual

    fun cargaTotalHoy(): Int = listaActual.sumOf { it.repeticiones * it.peso }

    fun limpiarHoy(onResult: ((Boolean, String?) -> Unit)? = null) {
        listaActual.clear()
        val user = auth.currentUser ?: run { onResult?.invoke(false, "Usuario no logueado"); return }
        val hoy = hoyString()
        db.collection("usuarios")
            .document(user.uid)
            .collection("ejercicios")
            .document(hoy)
            .delete()
            .addOnSuccessListener { onResult?.invoke(true, null) }
            .addOnFailureListener { e -> onResult?.invoke(false, e.message) }
    }

    //obtener fechas
    fun obtenerDiasConRegistros(onResult: (List<String>) -> Unit) {
        val user = auth.currentUser ?: return
        db.collection("usuarios")
            .document(user.uid)
            .collection("ejercicios")
            .get()
            .addOnSuccessListener { snapshot ->
                val fechas = snapshot.documents.map { it.id }.sortedDescending()
                onResult(fechas)
            }
    }

    //registros del dia
    fun cargarEjerciciosDeDia(fecha: String, onResult: (List<Ejercicio>) -> Unit) {
        val user = auth.currentUser ?: return
        db.collection("usuarios")
            .document(user.uid)
            .collection("ejercicios")
            .document(fecha)
            .get()
            .addOnSuccessListener { snapshot ->
                val listaFirebase = snapshot.get("lista") as? List<Map<String, Any>> ?: emptyList()
                val lista = listaFirebase.map { map ->
                    val nombre = map["nombre"] as? String ?: ""
                    val reps = (map["repeticiones"] as? Long)?.toInt() ?: 0
                    val peso = (map["peso"] as? Long)?.toInt() ?: 0
                    Ejercicio(nombre, reps, peso, fecha)
                }
                onResult(lista)
            }
    }

    //cerrar sesion
    fun clearLocalCache() {
        listaActual.clear()
    }

}
