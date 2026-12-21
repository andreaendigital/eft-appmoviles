package com.pizzeria.app

import com.pizzeria.app.utils.Validaciones
import org.junit.Assert.*
import org.junit.Test

class ValidacionesTest {

    // ── Email ────────────────────────────────────────────────────────────────
    @Test fun `email valido retorna null`()           { assertNull(Validaciones.validarEmail("a@b.cl")) }
    @Test fun `email sin arroba retorna error`()      { assertNotNull(Validaciones.validarEmail("sinArroba.cl")) }
    @Test fun `email vacio retorna error`()           { assertNotNull(Validaciones.validarEmail("")) }

    // ── Password ─────────────────────────────────────────────────────────────
    @Test fun `password 6 chars retorna null`()       { assertNull(Validaciones.validarPassword("abc123")) }
    @Test fun `password corta retorna error`()        { assertNotNull(Validaciones.validarPassword("abc")) }
    @Test fun `password vacia retorna error`()        { assertNotNull(Validaciones.validarPassword("")) }

    // ── Nombre ───────────────────────────────────────────────────────────────
    @Test fun `nombre valido retorna null`()          { assertNull(Validaciones.validarNombre("Juan Pérez")) }
    @Test fun `nombre con numeros retorna error`()    { assertNotNull(Validaciones.validarNombre("Juan123")) }
    @Test fun `nombre vacio retorna error`()          { assertNotNull(Validaciones.validarNombre("")) }

    // ── Teléfono ─────────────────────────────────────────────────────────────
    @Test fun `telefono 9 digitos retorna null`()     { assertNull(Validaciones.validarTelefono("912345678")) }
    @Test fun `telefono muy corto retorna error`()    { assertNotNull(Validaciones.validarTelefono("123")) }
    @Test fun `telefono con letras retorna error`()   { assertNotNull(Validaciones.validarTelefono("9123abc78")) }

    // ── validarCampos (mapa) ─────────────────────────────────────────────────
    @Test
    fun `validarCampos sin errores devuelve mapa vacio`() {
        val errores = Validaciones.validarCampos(mapOf(
            "email"  to { Validaciones.validarEmail("ok@ok.cl") },
            "nombre" to { Validaciones.validarNombre("Ana") }
        ))
        assertTrue(errores.isEmpty())
    }

    @Test
    fun `validarCampos con errores devuelve entradas correspondientes`() {
        val errores = Validaciones.validarCampos(mapOf(
            "email"  to { Validaciones.validarEmail("") },
            "nombre" to { Validaciones.validarNombre("") }
        ))
        assertEquals(2, errores.size)
        assertTrue(errores.containsKey("email"))
        assertTrue(errores.containsKey("nombre"))
    }
}
