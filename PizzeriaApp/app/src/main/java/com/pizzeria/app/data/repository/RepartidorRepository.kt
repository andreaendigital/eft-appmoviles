package com.pizzeria.app.data.repository

import com.pizzeria.app.data.model.Repartidor
import com.pizzeria.app.data.model.ResultadoOperacion

class RepartidorRepository {

    private val repartidores = mutableListOf(
        Repartidor("u2", "Carlos López", "923456789", "Moto Honda Wave"),
        Repartidor("u3", "María Pérez",  "934567890", "Bicicleta eléctrica")
    )

    fun obtenerTodos(): List<Repartidor> = repartidores.toList()

    fun obtenerDisponibles(): List<Repartidor> =
        repartidores.filter { it.disponible }

    fun obtenerPorId(id: String): Repartidor? =
        repartidores.find { it.id == id }

    fun actualizarDisponibilidad(id: String, disponible: Boolean): ResultadoOperacion<Repartidor> {
        return try {
            val repartidor = repartidores.find { it.id == id }
                ?: return ResultadoOperacion(false, error = "Repartidor no encontrado")
            repartidor.disponible = disponible
            ResultadoOperacion(true, datos = repartidor)
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al actualizar disponibilidad: ${e.message}")
        }
    }

    fun asignarPedido(repartidorId: String, pedidoId: String): ResultadoOperacion<Repartidor> {
        return try {
            val repartidor = repartidores.find { it.id == repartidorId }
                ?: return ResultadoOperacion(false, error = "Repartidor no encontrado")
            if (!repartidor.disponible)
                return ResultadoOperacion(false, error = "El repartidor no está disponible")
            repartidor.pedidosAsignados.add(pedidoId)
            ResultadoOperacion(true, datos = repartidor)
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al asignar pedido: ${e.message}")
        }
    }
}
