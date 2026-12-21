package com.pizzeria.app.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pizzeria.app.data.model.ResultadoOperacion
import com.pizzeria.app.data.model.Usuario
import com.pizzeria.app.data.repository.UsuarioRepository

class AuthViewModel : ViewModel() {

    private val repository = UsuarioRepository()

    // Estado de la sesión activa (singleton en memoria)
    companion object {
        var usuarioActual: Usuario? = null
    }

    private val _resultadoLogin = MutableLiveData<ResultadoOperacion<Usuario>>()
    val resultadoLogin: LiveData<ResultadoOperacion<Usuario>> = _resultadoLogin

    private val _resultadoRecuperar = MutableLiveData<ResultadoOperacion<String>>()
    val resultadoRecuperar: LiveData<ResultadoOperacion<String>> = _resultadoRecuperar

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    fun iniciarSesion(email: String, password: String) {
        _cargando.value = true
        try {
            val resultado = repository.iniciarSesion(email.trim(), password)
            if (resultado.exito) {
                usuarioActual = resultado.datos
            }
            _resultadoLogin.value = resultado
        } catch (e: Exception) {
            _resultadoLogin.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun recuperarPassword(email: String) {
        _cargando.value = true
        try {
            _resultadoRecuperar.value = repository.recuperarPassword(email.trim())
        } catch (e: Exception) {
            _resultadoRecuperar.value = ResultadoOperacion(false, error = "Error inesperado: ${e.message}")
        } finally {
            _cargando.value = false
        }
    }

    fun cerrarSesion() {
        usuarioActual = null
    }
}
