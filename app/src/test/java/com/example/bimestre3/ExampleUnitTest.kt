package com.example.bimestre3

import com.example.bimestre3.utils.helper.validarRegistro
import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun `registro valido retorna true`() {
        val resultado = validarRegistro(
            "Juan", "Perez", "correo@test.com", "1234", "Masculino"
        )
        assertTrue(resultado)
    }

    @Test
    fun `registro con campos vacios retorna false`() {
        val resultado = validarRegistro(
            "", "Perez", "correo@test.com", "1234", "Masculino"
        )
        assertFalse(resultado)
    }
}