package com.pizzeria.app.data.model

import java.util.Date

// ─── Enumeraciones ───────────────────────────────────────────────────────────

enum class RolUsuario { ADMIN, REPARTIDOR, CLIENTE }

enum class EstadoPedido(val etiqueta: String) {
    EN_PREPARACION("En preparación"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado")
}

enum class TamanoPizza(val etiqueta: String) {
    PERSONAL("Personal"),
    MEDIANA("Mediana"),
    GRANDE("Grande"),
    FAMILIAR("Familiar")
}

enum class TipoEntrega(val etiqueta: String) {
    DOMICILIO("A domicilio"),
    RETIRO("Retiro en local")
}

// ─── Modelos de datos ────────────────────────────────────────────────────────

data class Usuario(
    val id: String,
    val nombre: String,
    val email: String,
    val password: String,
    val rol: RolUsuario,
    val telefono: String = "",
    val activo: Boolean = true
)

data class Cliente(
    val id: String,
    val nombre: String,
    val telefono: String,
    val direccion: String,
    val email: String,
    val preferencias: String = "",
    val fechaRegistro: Date = Date()
)

data class Pizza(
    val tipo: String,
    val ingredientes: List<String>,
    val tamano: TamanoPizza,
    val precioBase: Double
) {
    val precioFinal: Double
        get() = when (tamano) {
            TamanoPizza.PERSONAL  -> precioBase
            TamanoPizza.MEDIANA   -> precioBase * 1.5
            TamanoPizza.GRANDE    -> precioBase * 2.0
            TamanoPizza.FAMILIAR  -> precioBase * 2.5
        }
}

data class Pedido(
    val id: String,
    val clienteId: String,
    val clienteNombre: String,
    val pizzas: List<Pizza>,
    val tipoEntrega: TipoEntrega,
    val direccionEntrega: String,
    var estado: EstadoPedido = EstadoPedido.EN_PREPARACION,
    val fechaCreacion: Date = Date(),
    var fechaActualizacion: Date = Date(),
    var repartidorId: String? = null,
    val notas: String = ""
) {
    val total: Double get() = pizzas.sumOf { it.precioFinal }
}

data class Repartidor(
    val id: String,
    val nombre: String,
    val telefono: String,
    val vehiculo: String,
    var disponible: Boolean = true,
    var pedidosAsignados: MutableList<String> = mutableListOf()
)

data class Notificacion(
    val id: String,
    val destinatarioId: String,
    val titulo: String,
    val mensaje: String,
    val fecha: Date = Date(),
    var leida: Boolean = false,
    val tipo: TipoNotificacion = TipoNotificacion.INFO
)

enum class TipoNotificacion { INFO, ALERTA, PROMOCION }

data class ResultadoOperacion<T>(
    val exito: Boolean,
    val datos: T? = null,
    val error: String? = null
)
