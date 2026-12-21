package com.pizzeria.app

import com.pizzeria.app.data.model.*
import com.pizzeria.app.data.repository.PedidoRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class PedidoRepositoryTest {

    private lateinit var repo: PedidoRepository

    @Before
    fun setUp() { repo = PedidoRepository() }

    // ── Lectura ──────────────────────────────────────────────────────────────

    @Test
    fun `obtenerTodos devuelve lista no vacia`() {
        assertTrue(repo.obtenerTodos().isNotEmpty())
    }

    @Test
    fun `obtenerPorEstado filtra correctamente`() {
        val enPrep = repo.obtenerPorEstado(EstadoPedido.EN_PREPARACION)
        enPrep.forEach { assertEquals(EstadoPedido.EN_PREPARACION, it.estado) }
    }

    @Test
    fun `filtrarYOrdenar masRecientesPrimero ordena por fecha desc`() {
        val lista = repo.filtrarYOrdenar(masRecientesPrimero = true)
        for (i in 0 until lista.size - 1) {
            assertTrue(lista[i].fechaCreacion >= lista[i + 1].fechaCreacion)
        }
    }

    // ── Creación ─────────────────────────────────────────────────────────────

    @Test
    fun `agregar pedido valido devuelve exito`() {
        val pedido = pedidoFake()
        val resultado = repo.agregar(pedido)
        assertTrue(resultado.exito)
        assertNotNull(resultado.datos?.id)
    }

    @Test
    fun `agregar pedido sin pizzas devuelve error`() {
        val resultado = repo.agregar(pedidoFake().copy(pizzas = emptyList()))
        assertFalse(resultado.exito)
    }

    @Test
    fun `agregar pedido sin cliente devuelve error`() {
        val resultado = repo.agregar(pedidoFake().copy(clienteNombre = ""))
        assertFalse(resultado.exito)
    }

    // ── Actualización ────────────────────────────────────────────────────────

    @Test
    fun `actualizarEstado cambia estado del pedido`() {
        val id = repo.obtenerTodos().first().id
        val resultado = repo.actualizarEstado(id, EstadoPedido.EN_CAMINO)
        assertTrue(resultado.exito)
        assertEquals(EstadoPedido.EN_CAMINO, resultado.datos?.estado)
    }

    @Test
    fun `actualizarEstado id inexistente devuelve error`() {
        val resultado = repo.actualizarEstado("id_falso", EstadoPedido.ENTREGADO)
        assertFalse(resultado.exito)
    }

    // ── Eliminación ──────────────────────────────────────────────────────────

    @Test
    fun `eliminar pedido existente devuelve exito`() {
        val id = repo.obtenerTodos().first().id
        val resultado = repo.eliminar(id)
        assertTrue(resultado.exito)
        assertNull(repo.obtenerPorId(id))
    }

    @Test
    fun `eliminar pedido inexistente devuelve error`() {
        assertFalse(repo.eliminar("no_existe").exito)
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private fun pedidoFake() = Pedido(
        id               = "",
        clienteId        = "c1",
        clienteNombre    = "Test Cliente",
        pizzas           = listOf(Pizza("Margarita", listOf("Tomate", "Queso"), TamanoPizza.MEDIANA, 7990.0)),
        tipoEntrega      = TipoEntrega.RETIRO,
        direccionEntrega = "Local"
    )
}
