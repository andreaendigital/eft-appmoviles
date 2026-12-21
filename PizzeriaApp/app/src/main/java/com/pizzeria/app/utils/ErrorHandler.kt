package com.pizzeria.app.utils

import android.util.Log

/**
 * Manejo centralizado de excepciones no controladas.
 *
 * Categoriza el error, lo registra y devuelve un mensaje
 * legible para mostrar en la UI sin exponer detalles internos.
 */
object ErrorHandler {

    private const val TAG = "PizzeriaApp"

    /**
     * Convierte una excepción en un mensaje de usuario apropiado
     * y la registra en el log de depuración.
     */
    fun manejar(e: Exception, contexto: String = ""): String {
        val mensaje = when (e) {
            is IllegalArgumentException ->
                "Datos inválidos: ${e.message}"
            is IllegalStateException ->
                "Estado incorrecto de la operación"
            is NullPointerException ->
                "No se encontró el elemento solicitado"
            is IndexOutOfBoundsException ->
                "Error al acceder a los datos"
            is NumberFormatException ->
                "El valor ingresado no es un número válido"
            else ->
                "Ha ocurrido un error inesperado. Intenta de nuevo."
        }
        Log.e(TAG, "[$contexto] ${e::class.simpleName}: ${e.message}", e)
        return mensaje
    }

    /**
     * Envuelve un bloque de código en try-catch y devuelve
     * el resultado o un mensaje de error si falla.
     */
    fun <T> ejecutarSeguro(contexto: String = "", bloque: () -> T): Pair<T?, String?> {
        return try {
            Pair(bloque(), null)
        } catch (e: Exception) {
            Pair(null, manejar(e, contexto))
        }
    }
}
