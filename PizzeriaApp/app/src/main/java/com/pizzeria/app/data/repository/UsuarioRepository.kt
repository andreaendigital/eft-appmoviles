package com.pizzeria.app.data.repository

import com.pizzeria.app.data.model.ResultadoOperacion
import com.pizzeria.app.data.model.RolUsuario
import com.pizzeria.app.data.model.Usuario

/**
 * Repositorio de usuarios con datos en memoria.
 * En producción se reemplaza por Room o Retrofit manteniendo la misma interfaz.
 */
class UsuarioRepository {

    // Usuarios precargados para demostración
    private val usuarios = mutableListOf(
        Usuario("u1", "Admin Pizza",   "admin@pizzeria.cl",      "admin123",     RolUsuario.ADMIN,       "912345678"),
        Usuario("u2", "Carlos López",  "carlos@pizzeria.cl",     "repartidor1",  RolUsuario.REPARTIDOR,  "923456789"),
        Usuario("u3", "María Pérez",   "maria@pizzeria.cl",      "repartidor2",  RolUsuario.REPARTIDOR,  "934567890"),
        Usuario("u4", "Juan Cliente",  "juan@correo.cl",         "cliente123",   RolUsuario.CLIENTE,     "945678901"),
        Usuario("u5", "Ana González",  "ana@correo.cl",          "cliente456",   RolUsuario.CLIENTE,     "956789012")
    )

    fun iniciarSesion(email: String, password: String): ResultadoOperacion<Usuario> {
        return try {
            if (email.isBlank() || password.isBlank()) {
                return ResultadoOperacion(false, error = "Email y contraseña son obligatorios")
            }
            val usuario = usuarios.find {
                it.email.equals(email.trim(), ignoreCase = true) && it.password == password
            }
            if (usuario != null && usuario.activo) {
                ResultadoOperacion(true, datos = usuario)
            } else {
                ResultadoOperacion(false, error = "Credenciales incorrectas o cuenta inactiva")
            }
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al iniciar sesión: ${e.message}")
        }
    }

    fun recuperarPassword(email: String): ResultadoOperacion<String> {
        return try {
            if (email.isBlank()) {
                return ResultadoOperacion(false, error = "El email es obligatorio")
            }
            val existe = usuarios.any { it.email.equals(email.trim(), ignoreCase = true) }
            if (existe) {
                // En producción aquí se enviaría un correo real
                ResultadoOperacion(
                    true,
                    datos = "Se ha enviado un enlace de recuperación a $email"
                )
            } else {
                ResultadoOperacion(false, error = "No existe una cuenta con ese email")
            }
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al recuperar contraseña: ${e.message}")
        }
    }

    fun obtenerUsuarioPorId(id: String): Usuario? =
        usuarios.find { it.id == id }

    fun obtenerTodos(): List<Usuario> = usuarios.toList()

    fun agregarUsuario(usuario: Usuario): ResultadoOperacion<Usuario> {
        return try {
            if (usuarios.any { it.email.equals(usuario.email, ignoreCase = true) }) {
                ResultadoOperacion(false, error = "Ya existe un usuario con ese email")
            } else {
                usuarios.add(usuario)
                ResultadoOperacion(true, datos = usuario)
            }
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al agregar usuario: ${e.message}")
        }
    }

    fun actualizarUsuario(usuario: Usuario): ResultadoOperacion<Usuario> {
        return try {
            val indice = usuarios.indexOfFirst { it.id == usuario.id }
            if (indice >= 0) {
                usuarios[indice] = usuario
                ResultadoOperacion(true, datos = usuario)
            } else {
                ResultadoOperacion(false, error = "Usuario no encontrado")
            }
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al actualizar usuario: ${e.message}")
        }
    }

    fun cambiarPassword(usuarioId: String, nuevaPassword: String): ResultadoOperacion<Unit> {
        return try {
            val indice = usuarios.indexOfFirst { it.id == usuarioId }
            if (indice >= 0) {
                usuarios[indice] = usuarios[indice].copy(password = nuevaPassword)
                ResultadoOperacion(true)
            } else {
                ResultadoOperacion(false, error = "Usuario no encontrado")
            }
        } catch (e: Exception) {
            ResultadoOperacion(false, error = "Error al cambiar contraseña: ${e.message}")
        }
    }
}
