package com.pizzeria.app

import com.pizzeria.app.data.repository.UsuarioRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class UsuarioRepositoryTest {

    private lateinit var repo: UsuarioRepository

    @Before
    fun setUp() { repo = UsuarioRepository() }

    @Test
    fun `login correcto devuelve exito`() {
        val resultado = repo.iniciarSesion("admin@pizzeria.cl", "admin123")
        assertTrue(resultado.exito)
        assertNotNull(resultado.datos)
        assertEquals("Admin Pizza", resultado.datos!!.nombre)
    }

    @Test
    fun `login password incorrecto devuelve error`() {
        val resultado = repo.iniciarSesion("admin@pizzeria.cl", "wrong")
        assertFalse(resultado.exito)
        assertNotNull(resultado.error)
    }

    @Test
    fun `login email inexistente devuelve error`() {
        val resultado = repo.iniciarSesion("noexiste@test.cl", "admin123")
        assertFalse(resultado.exito)
    }

    @Test
    fun `login campos vacios devuelve error`() {
        val resultado = repo.iniciarSesion("", "")
        assertFalse(resultado.exito)
        assertEquals("Email y contraseña son obligatorios", resultado.error)
    }

    @Test
    fun `recuperar password email existente devuelve exito`() {
        val resultado = repo.recuperarPassword("admin@pizzeria.cl")
        assertTrue(resultado.exito)
        assertTrue(resultado.datos!!.contains("admin@pizzeria.cl"))
    }

    @Test
    fun `recuperar password email inexistente devuelve error`() {
        val resultado = repo.recuperarPassword("fantasma@test.cl")
        assertFalse(resultado.exito)
    }
}
