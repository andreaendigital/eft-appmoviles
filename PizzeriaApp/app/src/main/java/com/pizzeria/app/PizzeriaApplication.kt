package com.pizzeria.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log

/**
 * Clase Application de PizzeriaApp.
 *
 * Responsabilidades:
 *   1. Crear el canal de notificaciones del sistema (requerido desde Android 8+)
 *   2. Configurar el manejador global de excepciones no capturadas
 */
class PizzeriaApplication : Application() {

    companion object {
        const val CANAL_PEDIDOS     = "canal_pedidos"
        const val CANAL_PROMOCIONES = "canal_promociones"
        private const val TAG = "PizzeriaApp"
    }

    override fun onCreate() {
        super.onCreate()
        crearCanalesNotificacion()
        configurarManejadorExcepciones()
        Log.i(TAG, "Aplicación iniciada correctamente")
    }

    /**
     * Crea los canales de notificación requeridos por Android 8+ (API 26+).
     * Sin canal, las notificaciones no se muestran en dispositivos modernos.
     */
    private fun crearCanalesNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            // Canal para actualizaciones de pedidos
            val canalPedidos = NotificationChannel(
                CANAL_PEDIDOS,
                "Estado de pedidos",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones sobre el estado de tus pedidos"
                enableVibration(true)
            }

            // Canal para promociones
            val canalPromociones = NotificationChannel(
                CANAL_PROMOCIONES,
                "Promociones y ofertas",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Ofertas especiales y descuentos de la pizzería"
            }

            manager.createNotificationChannels(listOf(canalPedidos, canalPromociones))
            Log.d(TAG, "Canales de notificación creados")
        }
    }

    /**
     * Captura excepciones no manejadas para registrarlas antes de que
     * la app se cierre, evitando pérdida de información de diagnóstico.
     */
    private fun configurarManejadorExcepciones() {
        val manejadorOriginal = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { hilo, excepcion ->
            Log.e(TAG, "Excepción no capturada en hilo '${hilo.name}': ${excepcion.message}", excepcion)
            manejadorOriginal?.uncaughtException(hilo, excepcion)
        }
    }
}
