package com.pizzeria.app.ui.pedidos

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pizzeria.app.data.model.*
import com.pizzeria.app.data.repository.NotificacionRepository
import com.pizzeria.app.data.repository.PedidoRepository
import com.pizzeria.app.data.repository.RepartidorRepository

class PedidoViewModel : ViewModel() {

    private val pedidoRepo       = PedidoRepository()
    private val notifRepo        = NotificacionRepository()
    private val repartidorRepo   = RepartidorRepository()

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    private val _pedidoSeleccionado = MutableLiveData<Pedido?>()
    val pedidoSeleccionado: LiveData<Pedido?> = _pedidoSeleccionado

    private val _repartidores = MutableLiveData<List<Repartidor>>(emptyList())
    val repartidores: LiveData<List<Repartidor>> = _repartidores

    private val _operacion = MutableLiveData<ResultadoOperacion<Any>>()
    val operacion: LiveData<ResultadoOperacion<Any>> = _operacion

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    // Filtro activo
    var filtroEstado: EstadoPedido? = null
    var filtroTipoEntrega: TipoEntrega? = null

    init {
        cargarPedidos()
        cargarRepartidores()
    }

    fun cargarPedidos() {
        _cargando.value = true
        try {
            _pedidos.value = pedidoRepo.filtrarYOrdenar(filtroEstado, filtroTipoEntrega)
        } catch (e: Exception) {
            _operacion.value = ResultadoOperacion(false, error = "Error al cargar pedidos: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun cargarRepartidores() {
        _repartidores.value = repartidorRepo.obtenerDisponibles()
    }

    fun seleccionarPedido(pedido: Pedido) {
        _pedidoSeleccionado.value = pedido
    }

    fun agregarPedido(pedido: Pedido) {
        _cargando.value = true
        try {
            val resultado = pedidoRepo.agregar(pedido)
            if (resultado.exito) {
                // Notificar al cliente automáticamente
                notifRepo.notificarCambioEstado(pedido.clienteId, resultado.datos!!.id, EstadoPedido.EN_PREPARACION)
                cargarPedidos()
            }
            @Suppress("UNCHECKED_CAST")
            _operacion.value = resultado as ResultadoOperacion<Any>
        } catch (e: Exception) {
            _operacion.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun actualizarEstado(pedidoId: String, nuevoEstado: EstadoPedido) {
        _cargando.value = true
        try {
            val resultado = pedidoRepo.actualizarEstado(pedidoId, nuevoEstado)
            if (resultado.exito) {
                val pedido = resultado.datos!!
                notifRepo.notificarCambioEstado(pedido.clienteId, pedidoId, nuevoEstado)
                cargarPedidos()
            }
            @Suppress("UNCHECKED_CAST")
            _operacion.value = resultado as ResultadoOperacion<Any>
        } catch (e: Exception) {
            _operacion.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun asignarRepartidor(pedidoId: String, repartidorId: String) {
        _cargando.value = true
        try {
            val resultado = pedidoRepo.asignarRepartidor(pedidoId, repartidorId)
            if (resultado.exito) {
                repartidorRepo.asignarPedido(repartidorId, pedidoId)
                val pedido = resultado.datos!!
                notifRepo.notificarCambioEstado(pedido.clienteId, pedidoId, EstadoPedido.EN_CAMINO)
                cargarPedidos()
                cargarRepartidores()
            }
            @Suppress("UNCHECKED_CAST")
            _operacion.value = resultado as ResultadoOperacion<Any>
        } catch (e: Exception) {
            _operacion.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun eliminarPedido(pedidoId: String) {
        _cargando.value = true
        try {
            val resultado = pedidoRepo.eliminar(pedidoId)
            if (resultado.exito) cargarPedidos()
            @Suppress("UNCHECKED_CAST")
            _operacion.value = resultado as ResultadoOperacion<Any>
        } catch (e: Exception) {
            _operacion.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun aplicarFiltro(estado: EstadoPedido?, tipoEntrega: TipoEntrega?) {
        filtroEstado      = estado
        filtroTipoEntrega = tipoEntrega
        cargarPedidos()
    }
}
