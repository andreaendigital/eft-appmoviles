package com.pizzeria.app.ui.clientes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pizzeria.app.data.model.Cliente
import com.pizzeria.app.data.model.ResultadoOperacion
import com.pizzeria.app.data.repository.ClienteRepository

class ClienteViewModel : ViewModel() {

    private val repository = ClienteRepository()

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _clienteSeleccionado = MutableLiveData<Cliente?>()
    val clienteSeleccionado: LiveData<Cliente?> = _clienteSeleccionado

    private val _operacion = MutableLiveData<ResultadoOperacion<Any>>()
    val operacion: LiveData<ResultadoOperacion<Any>> = _operacion

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    init { cargarClientes() }

    fun cargarClientes(termino: String = "", ordenAscendente: Boolean = true) {
        _cargando.value = true
        try {
            val lista = if (termino.isBlank())
                repository.ordenarPorNombre(ordenAscendente)
            else
                repository.buscar(termino)
            _clientes.value = lista
        } catch (e: Exception) {
            _operacion.value = ResultadoOperacion(false, error = "Error al cargar clientes: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun seleccionarCliente(cliente: Cliente) {
        _clienteSeleccionado.value = cliente
    }

    fun agregar(cliente: Cliente) {
        _cargando.value = true
        try {
            val resultado = repository.agregar(cliente)
            if (resultado.exito) cargarClientes()
            @Suppress("UNCHECKED_CAST")
            _operacion.value = resultado as ResultadoOperacion<Any>
        } catch (e: Exception) {
            _operacion.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun actualizar(cliente: Cliente) {
        _cargando.value = true
        try {
            val resultado = repository.actualizar(cliente)
            if (resultado.exito) cargarClientes()
            @Suppress("UNCHECKED_CAST")
            _operacion.value = resultado as ResultadoOperacion<Any>
        } catch (e: Exception) {
            _operacion.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun eliminar(clienteId: String) {
        _cargando.value = true
        try {
            val resultado = repository.eliminar(clienteId)
            if (resultado.exito) cargarClientes()
            @Suppress("UNCHECKED_CAST")
            _operacion.value = resultado as ResultadoOperacion<Any>
        } catch (e: Exception) {
            _operacion.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }
}
