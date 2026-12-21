package com.pizzeria.app.ui.notificaciones

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pizzeria.app.data.model.Notificacion
import com.pizzeria.app.data.model.TipoNotificacion
import com.pizzeria.app.data.repository.NotificacionRepository
import com.pizzeria.app.ui.auth.AuthViewModel

class NotificacionViewModel : ViewModel() {

    private val repository = NotificacionRepository()

    private val _notificaciones = MutableLiveData<List<Notificacion>>(emptyList())
    val notificaciones: LiveData<List<Notificacion>> = _notificaciones

    private val _noLeidas = MutableLiveData(0)
    val noLeidas: LiveData<Int> = _noLeidas

    init { cargar() }

    fun cargar() {
        val usuarioId = AuthViewModel.usuarioActual?.id ?: return
        try {
            _notificaciones.value = repository.obtenerPorDestinatario(usuarioId)
            _noLeidas.value       = repository.contarNoLeidas(usuarioId)
        } catch (e: Exception) {
            _notificaciones.value = emptyList()
        }
    }

    fun marcarLeida(notificacionId: String) {
        try {
            repository.marcarLeida(notificacionId)
            cargar()
        } catch (e: Exception) { /* log */ }
    }

    fun marcarTodasLeidas() {
        val usuarioId = AuthViewModel.usuarioActual?.id ?: return
        try {
            repository.marcarTodasLeidas(usuarioId)
            cargar()
        } catch (e: Exception) { /* log */ }
    }

    fun enviarPromocion(mensaje: String) {
        // Simula envío de promoción al usuario actual
        val usuarioId = AuthViewModel.usuarioActual?.id ?: return
        try {
            repository.enviar(
                destinatarioId = usuarioId,
                titulo         = "🍕 Promoción especial",
                mensaje        = mensaje,
                tipo           = TipoNotificacion.PROMOCION
            )
            cargar()
        } catch (e: Exception) { /* log */ }
    }
}
