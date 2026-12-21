package com.pizzeria.app.data.repository

import com.pizzeria.app.data.model.*
import java.util.Date

class PedidoRepository {

    private val pedidos = mutableListOf(
        Pedido(
            id = "p1",
            clienteId = "c1",
            clienteNombre = "Juan Cliente",
            pizzas = listOf(
                Pizza("Napolitana", listOf("Tomate", "Mozzarella", "Albahaca"), TamanoPizza.GRANDE, 8990.0)
            ),
            tipoEntrega = TipoEntrega.DOMICILIO,
            direccionEntrega = "Av. Siempre Viva 742",
            estado = EstadoPedido.EN_PREPARACION,
            repartidorId = null
        ),
        Pedido(
            id = "p2",
            clienteId = "c2",
            clienteNombre = "Ana González",
            pizzas = listOf(
                Pizza("Pepperoni", listOf("Tomate", "Mozzarella", "Pepperoni"), TamanoPizza.MEDIANA, 7990.0),
                Pizza("Hawaiana",  listOf("Tomate", "Mozzarella", "Jamón", "Piña"), TamanoPizza.PERSONAL, 6990.0)
            ),
            tipoEntrega = TipoEntrega.DOMICILIO,
            direccionEntrega = "Calle Falsa 123",
            estado = EstadoPedido.EN_CAMINO,
            repartidorId = "u2"
        ),
        Pedido(
            id = "p3",
            clienteId = "c3",
            clienteNombre = "Pedro Soto",
            pizzas = listOf(
                Pizza("Cuatro Quesos", listOf("Mozzarella", "Gouda", "Parmesano", "Azul"), TamanoPizza.FAMILIAR, 9990.0)
            ),
            tipoEntrega = TipoEntrega.RETIRO,
            direccionEntrega = "Local Pizzería",
            estado = EstadoPedido.ENTREGADO,
            repartidorId = null
        )
    )

    private var contadorId = 4

    fun obtenerTodos(): List<Pedido> = pedidos.toList()

    fun obtenerPorId(id: String): Pedido? = pedidos.find { it.id == id }

    fun obtenerPorCliente(clienteId: String): List<Pedido> =
        pedidos.filter { it.clienteId == clienteId }

    fun obtenerPorEstado(estado: EstadoPedido): List<Pedido> =
        pedidos.filter { it.estado == estado }

    fun obtenerPorRepartidor(repartidorId: String): List<Pedido> =
        pedidos.filter { it.repartidorId == repartidorId }

    fun filtrarYOrdenar(
        estado: EstadoPedido? = null,
        tipoEntrega: TipoEntrega? = null,
        masRecientesPrimero: Boolean = true
    ): List<Pedido> {
        var resultado = pedidos.toList()
        estado?.let      { resultado = resultado.filter { p -> p.estado == it } }
        tipoEntrega?.let { resultado = resultado.filter { p -> p.tipoEntrega == it } }
        return if (masRecientesPrimero)
            resultado.sortedByDescending { it.fechaCreacion }
        else
            resultado.sortedBy { it.fechaCreacion }
    }

    fun agregar(pedido: Pedido): ResultadoOperacion<Pedido> {
        return try {
            if (pedido.pizzas.isEmpty())
                return ResultadoOperacion(false, error = "El pedido debe tener al menos una pizza")
            if (pedido.clienteNombre.isBlank())
                return ResultadoOperacion(false, error = "El nombre del cliente es obligatorio")
            val nuevo = pedido.copy(id = "p${contadorId++}", fechaCreacion = Date())
            pedidos.add(nuevo)
            ResultadoOperacion(true, datos = nuevo)
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al agregar pedido: ${e.message}")
        }
    }

    fun actualizarEstado(pedidoId: String, nuevoEstado: EstadoPedido): ResultadoOperacion<Pedido> {
        return try {
            val pedido = pedidos.find { it.id == pedidoId }
                ?: return ResultadoOperacion(false, error = "Pedido no encontrado")
            pedido.estado = nuevoEstado
            pedido.fechaActualizacion = Date()
            ResultadoOperacion(true, datos = pedido)
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al actualizar estado: ${e.message}")
        }
    }

    fun asignarRepartidor(pedidoId: String, repartidorId: String): ResultadoOperacion<Pedido> {
        return try {
            val pedido = pedidos.find { it.id == pedidoId }
                ?: return ResultadoOperacion(false, error = "Pedido no encontrado")
            pedido.repartidorId = repartidorId
            pedido.estado = EstadoPedido.EN_CAMINO
            pedido.fechaActualizacion = Date()
            ResultadoOperacion(true, datos = pedido)
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al asignar repartidor: ${e.message}")
        }
    }

    fun eliminar(id: String): ResultadoOperacion<Unit> {
        return try {
            val eliminado = pedidos.removeIf { it.id == id }
            if (eliminado) ResultadoOperacion(true)
            else ResultadoOperacion(false, error = "Pedido no encontrado")
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al eliminar pedido: ${e.message}")
        }
    }
}
