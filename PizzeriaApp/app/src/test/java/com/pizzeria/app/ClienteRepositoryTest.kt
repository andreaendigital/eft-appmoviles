package com.pizzeria.app

import com.pizzeria.app.data.model.Cliente
import com.pizzeria.app.data.repository.ClienteRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ClienteRepositoryTest {

    private lateinit var repo: ClienteRepository

    @Before
    fun setUp() { repo = ClienteRepository() }

    @Test
    fun `obtenerTodos devuelve lista no vacia`() {
        assertTrue(repo.obtenerTodos().isNotEmpty())
    }

    @Test
    fun `buscar por nombre encuentra resultado`() {
        val resultado = repo.buscar("Juan")
        assertTrue(resultado.any { it.nombre.contains("Juan", ignoreCase = true) })
    }

    @Test
    fun `buscar termino inexistente devuelve lista vacia`() {
        assertTrue(repo.buscar("xyzabc123").isEmpty())
    }

    @Test
    fun `ordenarPorNombre ascendente ordena correctamente`() {
        val lista = repo.ordenarPorNombre(ascendente = true)
        for (i in 0 until lista.size - 1) {
            assertTrue(lista[i].nombre <= lista[i + 1].nombre)
        }
    }

    @Test
    fun `agregar cliente valido devuelve exito`() {
        val resultado = repo.agregar(clienteFake())
        assertTrue(resultado.exito)
        assertNotNull(resultado.datos?.id)
    }

    @Test
    fun `agregar cliente sin nombre devuelve error`() {
        assertFalse(repo.agregar(clienteFake().copy(nombre = "")).exito)
    }

    @Test
    fun `agregar cliente email invalido devuelve error`() {
        assertFalse(repo.agregar(clienteFake().copy(email = "noemail")).exito)
    }

    @Test
    fun `actualizar cliente existente devuelve exito`() {
        val cliente = repo.obtenerTodos().first()
        val actualizado = cliente.copy(telefono = "999999999")
        assertTrue(repo.actualizar(actualizado).exito)
        assertEquals("999999999", repo.obtenerPorId(cliente.id)?.telefono)
    }

    @Test
    fun `eliminar cliente existente devuelve exito`() {
        val id = repo.obtenerTodos().first().id
        assertTrue(repo.eliminar(id).exito)
        assertNull(repo.obtenerPorId(id))
    }

    @Test
    fun `eliminar cliente inexistente devuelve error`() {
        assertFalse(repo.eliminar("no_existe").exito)
    }

    private fun clienteFake() = Cliente(
        id          = "",
        nombre      = "Test Usuario",
        telefono    = "912345678",
        direccion   = "Calle Test 123",
        email       = "test@correo.cl"
    )
}
