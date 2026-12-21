package com.pizzeria.app.utils

/**
 * Funciones de validación reutilizables en formularios.
 * Devuelven null si es válido, o el mensaje de error si no lo es.
 */
object Validaciones {

    fun validarEmail(email: String): String? {
        if (email.isBlank()) return "El email es obligatorio"
        if (!email.contains("@") || !email.contains("."))
            return "Formato de email inválido"
        return null
    }

    fun validarPassword(password: String): String? {
        if (password.isBlank()) return "La contraseña es obligatoria"
        if (password.length < 6) return "La contraseña debe tener al menos 6 caracteres"
        return null
    }

    fun validarNombre(nombre: String): String? {
        if (nombre.isBlank()) return "El nombre es obligatorio"
        if (nombre.trim().length < 2) return "El nombre debe tener al menos 2 caracteres"
        // Solo letras y espacios
        if (!nombre.matches(Regex("[a-zA-ZáéíóúÁÉÍÓÚñÑ ']+")))
            return "El nombre solo puede contener letras"
        return null
    }

    fun validarTelefono(telefono: String): String? {
        if (telefono.isBlank()) return "El teléfono es obligatorio"
        val soloDigitos = telefono.replace(Regex("[\\s\\-+()]"), "")
        if (soloDigitos.length < 8 || soloDigitos.length > 15)
            return "El teléfono debe tener entre 8 y 15 dígitos"
        if (!soloDigitos.all { it.isDigit() })
            return "El teléfono solo puede contener números"
        return null
    }

    fun validarDireccion(direccion: String): String? {
        if (direccion.isBlank()) return "La dirección es obligatoria"
        if (direccion.trim().length < 5) return "La dirección parece muy corta"
        return null
    }

    /**
     * Valida un mapa de campo → valor y retorna la lista de errores encontrados.
     * Si la lista está vacía, todos los campos son válidos.
     *
     * Uso:
     *   val errores = Validaciones.validarCampos(mapOf(
     *       "email" to { validarEmail(email) },
     *       "nombre" to { validarNombre(nombre) }
     *   ))
     */
    fun validarCampos(campos: Map<String, () -> String?>): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        campos.forEach { (campo, validar) ->
            validar()?.let { errores[campo] = it }
        }
        return errores
    }
}
