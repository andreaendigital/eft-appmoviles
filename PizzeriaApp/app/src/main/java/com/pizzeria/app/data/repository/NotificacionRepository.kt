package com.pizzeria.app.data.repository

import com.pizzeria.app.data.model.Notificacion
import com.pizzeria.app.data.model.ResultadoOperacion
import com.pizzeria.app.data.model.TipoNotificacion
import java.util.Date

class NotificacionRepository {

    private val notificaciones = mutableListOf(
        Notificacion("n1", "c1", "Pedido recibido",    "Tu pedido #p1 está en preparación",        tipo = TipoNotificacion.INFO),
        Notificacion("n2", "c2", "Pedido en camino",   "Tu pedido #p2 está en camino",             tipo = TipoNotificacion.INFO),
        Notificacion("n3", "c1", "Promoción especial", "2x1 en pizzas familiares este fin de semana", tipo = TipoNotificacion.PROMOCION),
        Notificacion("n4", "c3", "Pedido entregado",   "Tu pedido #p3 ha sido entregado. ¡Buen provecho!", tipo = TipoNotificacion.INFO)
    )

    private var contadorId = 5

    fun obtenerPorDestinatario(destinatarioId: String): List<Notificacion> =
        notificaciones
            .filter { it.destinatarioId == destinatarioId }
            .sortedByDescending { it.fecha }

    fun obtenerNoLeidas(destinatarioId: String): List<Notificacion> =
        notificaciones.filter { it.destinatarioId == destinatarioId && !it.leida }

    fun contarNoLeidas(destinatarioId: String): Int =
        notificaciones.count { it.destinatarioId == destinatarioId && !it.leida }

    fun enviar(
        destinatarioId: String,
        titulo: String,
        mensaje: String,
        tipo: TipoNotificacion = TipoNotificacion.INFO
    ): ResultadoOperacion<Notificacion> {
        return try {
            val nueva = Notificacion(
                id = "n${contadorId++}",
                destinatarioId = destinatarioId,
                titulo = titulo,
                mensaje = mensaje,
                fecha = Date(),
                tipo = tipo
            )
            notificaciones.add(nueva)
            ResultadoOperacion(true, datos = nueva)
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al enviar notificación: ${e.message}")
        }
    }

    fun marcarLeida(notificacionId: String): ResultadoOperacion<Unit> {
        return try {
            val notif = notificaciones.find { it.id == notificacionId }
                ?: return ResultadoOperacion(false, error = "Notificación no encontrada")
            notif.leida = true
            ResultadoOperacion(true)
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al marcar notificación: ${e.message}")
        }
    }

    fun marcarTodasLeidas(destinatarioId: String) {
        notificaciones
            .filter { it.destinatarioId == destinatarioId }
            .forEach { it.leida = true }
    }

    /**
     * Envía notificaciones automáticas según el cambio de estado de un pedido.
     */
    fun notificarCambioEstado(
        clienteId: String,
        pedidoId: String,
        nuevoEstado: com.pizzeria.app.data.model.EstadoPedido
    ) {
        val (titulo, mensaje) = when (nuevoEstado) {
            com.pizzeria.app.data.model.EstadoPedido.EN_PREPARACION ->
                "Pedido en preparación" to "Tu pedido #$pedidoId está siendo preparado."
            com.pizzeria.app.data.model.EstadoPedido.EN_CAMINO ->
                "¡Tu pedido viene en camino!" to "Tu pedido #$pedidoId está en camino. Estará pronto en tu puerta."
            com.pizzeria.app.data.model.EstadoPedido.ENTREGADO ->
                "Pedido entregado" to "Tu pedido #$pedidoId fue entregado. ¡Buen provecho!"
            com.pizzeria.app.data.model.EstadoPedido.CANCELADO ->
                "Pedido cancelado" to "Tu pedido #$pedidoId ha sido cancelado."
        }
        enviar(clienteId, titulo, mensaje, TipoNotificacion.INFO)
    }
}
