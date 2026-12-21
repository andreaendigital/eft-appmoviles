package com.pizzeria.app.data.repository

import com.pizzeria.app.data.model.Cliente
import com.pizzeria.app.data.model.ResultadoOperacion
import java.util.Date

class ClienteRepository {

    private val clientes = mutableListOf(
        Cliente("c1", "Juan Cliente",  "945678901", "Av. Siempre Viva 742",   "juan@correo.cl",  "Sin anchoas"),
        Cliente("c2", "Ana González",  "956789012", "Calle Falsa 123",        "ana@correo.cl",   "Masa delgada"),
        Cliente("c3", "Pedro Soto",    "967890123", "Pasaje Los Pinos 45",    "pedro@correo.cl", "Extra queso"),
        Cliente("c4", "Laura Muñoz",   "978901234", "Villa Las Rosas 8",      "laura@correo.cl", "Sin gluten"),
        Cliente("c5", "Roberto Vega",  "989012345", "Condominio El Sol 3",    "roberto@correo.cl","Sin cebolla")
    )

    private var contadorId = 6

    fun obtenerTodos(): List<Cliente> = clientes.toList()

    fun obtenerPorId(id: String): Cliente? = clientes.find { it.id == id }

    fun buscar(termino: String): List<Cliente> {
        if (termino.isBlank()) return clientes.toList()
        val t = termino.lowercase()
        return clientes.filter {
            it.nombre.lowercase().contains(t) ||
            it.telefono.contains(t) ||
            it.email.lowercase().contains(t) ||
            it.direccion.lowercase().contains(t)
        }
    }

    fun ordenarPorNombre(ascendente: Boolean = true): List<Cliente> =
        if (ascendente) clientes.sortedBy { it.nombre }
        else clientes.sortedByDescending { it.nombre }

    fun agregar(cliente: Cliente): ResultadoOperacion<Cliente> {
        return try {
            validar(cliente)?.let { return ResultadoOperacion(false, error = it) }
            val nuevo = cliente.copy(id = "c${contadorId++}", fechaRegistro = Date())
            clientes.add(nuevo)
            ResultadoOperacion(true, datos = nuevo)
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al agregar cliente: ${e.message}")
        }
    }

    fun actualizar(cliente: Cliente): ResultadoOperacion<Cliente> {
        return try {
            validar(cliente)?.let { return ResultadoOperacion(false, error = it) }
            val indice = clientes.indexOfFirst { it.id == cliente.id }
            if (indice < 0) return ResultadoOperacion(false, error = "Cliente no encontrado")
            clientes[indice] = cliente
            ResultadoOperacion(true, datos = cliente)
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al actualizar cliente: ${e.message}")
        }
    }

    fun eliminar(id: String): ResultadoOperacion<Unit> {
        return try {
            val eliminado = clientes.removeIf { it.id == id }
            if (eliminado) ResultadoOperacion(true)
            else ResultadoOperacion(false, error = "Cliente no encontrado")
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al eliminar cliente: ${e.message}")
        }
    }

    private fun validar(cliente: Cliente): String? {
        if (cliente.nombre.isBlank()) return "El nombre es obligatorio"
        if (cliente.telefono.isBlank()) return "El teléfono es obligatorio"
        if (cliente.direccion.isBlank()) return "La dirección es obligatoria"
        if (cliente.email.isBlank() || !cliente.email.contains("@")) return "Email inválido"
        return null
    }
}
