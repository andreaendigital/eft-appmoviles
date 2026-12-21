package com.pizzeria.app.ui.pedidos

import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pizzeria.app.R
import com.pizzeria.app.data.model.EstadoPedido
import com.pizzeria.app.data.model.Pedido
import com.pizzeria.app.data.repository.PedidoRepository
import com.pizzeria.app.ui.auth.AuthViewModel

/**
 * Pantalla exclusiva para clientes: muestra sus pedidos activos e historial.
 * No permite modificar ni eliminar — solo consulta y seguimiento.
 */
class MisPedidosActivity : AppCompatActivity() {

    private lateinit var recyclerMisPedidos: RecyclerView
    private lateinit var tvSinPedidos:        TextView
    private lateinit var tvResumen:           TextView
    private lateinit var progressBar:         ProgressBar

    private val repository = PedidoRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mis_pedidos)

        recyclerMisPedidos = findViewById(R.id.recyclerMisPedidos)
        tvSinPedidos        = findViewById(R.id.tvSinMisPedidos)
        tvResumen           = findViewById(R.id.tvResumenMisPedidos)
        progressBar         = findViewById(R.id.progressBarMisPedidos)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Mis Pedidos"
        }

        cargarMisPedidos()

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        recyclerMisPedidos.startAnimation(fadeIn)
    }

    private fun cargarMisPedidos() {
        progressBar.visibility = View.VISIBLE
        try {
            val clienteId = AuthViewModel.usuarioActual?.id ?: run {
                tvSinPedidos.visibility = View.VISIBLE
                tvSinPedidos.text = "No se pudo identificar al usuario"
                return
            }

            val misPedidos = repository.obtenerPorCliente(clienteId)
                .sortedByDescending { it.fechaCreacion }

            progressBar.visibility = View.GONE

            if (misPedidos.isEmpty()) {
                tvSinPedidos.visibility = View.VISIBLE
                tvResumen.visibility    = View.GONE
                return
            }

            // Resumen estadístico usando colecciones Kotlin
            val activos    = misPedidos.count { it.estado != EstadoPedido.ENTREGADO && it.estado != EstadoPedido.CANCELADO }
            val entregados = misPedidos.count { it.estado == EstadoPedido.ENTREGADO }
            val totalGasto = misPedidos
                .filter { it.estado == EstadoPedido.ENTREGADO }
                .sumOf { it.total }

            tvResumen.visibility = View.VISIBLE
            tvResumen.text = buildString {
                appendLine("📊 Resumen de tus pedidos")
                appendLine("• Total pedidos: ${misPedidos.size}")
                appendLine("• Activos: $activos")
                appendLine("• Entregados: $entregados")
                append("• Total gastado: ${"$%.0f".format(totalGasto)}")
            }

            // Adapter de solo lectura — reutiliza PedidoAdapter con acciones vacías
            val adapter = PedidoAdapter(
                onEstadoClick    = { /* Solo lectura: el cliente no cambia estado */ },
                onEliminarClick  = { /* Solo lectura */ },
                onAsignarClick   = { /* Solo lectura */ }
            )
            recyclerMisPedidos.layoutManager = LinearLayoutManager(this)
            recyclerMisPedidos.adapter       = adapter
            adapter.submitList(misPedidos)

        } catch (e: Exception) {
            progressBar.visibility  = View.GONE
            tvSinPedidos.visibility = View.VISIBLE
            tvSinPedidos.text       = "Error al cargar tus pedidos: ${e.message}"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onResume() {
        super.onResume()
        cargarMisPedidos()
    }
}
