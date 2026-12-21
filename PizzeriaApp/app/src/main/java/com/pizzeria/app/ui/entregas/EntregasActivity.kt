package com.pizzeria.app.ui.entregas

import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pizzeria.app.R
import com.pizzeria.app.data.model.EstadoPedido
import com.pizzeria.app.data.model.Pedido
import com.pizzeria.app.data.model.Repartidor
import com.pizzeria.app.ui.pedidos.PedidoAdapter
import com.pizzeria.app.ui.pedidos.PedidoViewModel

/**
 * Pantalla de coordinación de entregas para repartidores y administradores.
 * Muestra pedidos activos (en preparación o en camino) y permite:
 *   - Asignar un repartidor disponible a un pedido
 *   - Actualizar el estado de la entrega en tiempo real
 */
class EntregasActivity : AppCompatActivity() {

    private val viewModel: PedidoViewModel by viewModels()

    private lateinit var recyclerEntregas: RecyclerView
    private lateinit var spinnerRepartidor: Spinner
    private lateinit var tvRepartidorInfo: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvSinEntregas: TextView

    private lateinit var adapter: PedidoAdapter
    private var repartidores: List<Repartidor> = emptyList()
    private var repartidorSeleccionado: Repartidor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_entregas)

        inicializarVistas()
        configurarRecycler()
        configurarObservadores()
        configurarSpinnerRepartidores()

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Coordinación de Entregas"
        }

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        recyclerEntregas.startAnimation(fadeIn)
    }

    private fun inicializarVistas() {
        recyclerEntregas   = findViewById(R.id.recyclerEntregas)
        spinnerRepartidor  = findViewById(R.id.spinnerFiltroRepartidor)
        tvRepartidorInfo   = findViewById(R.id.tvRepartidorInfo)
        progressBar        = findViewById(R.id.progressBarEntregas)
        tvSinEntregas      = findViewById(R.id.tvSinEntregas)
    }

    private fun configurarRecycler() {
        adapter = PedidoAdapter(
            onEstadoClick   = { pedido -> mostrarDialogoEstado(pedido) },
            onEliminarClick = { _      -> /* Las entregas no permiten eliminar desde aquí */ },
            onAsignarClick  = { pedido -> mostrarDialogoAsignar(pedido) }
        )
        recyclerEntregas.layoutManager = LinearLayoutManager(this)
        recyclerEntregas.adapter = adapter
    }

    private fun configurarObservadores() {
        // Mostrar solo pedidos activos (no entregados ni cancelados)
        viewModel.pedidos.observe(this) { todos ->
            val activos = todos.filter {
                it.estado == EstadoPedido.EN_PREPARACION || it.estado == EstadoPedido.EN_CAMINO
            }
            adapter.submitList(activos)
            tvSinEntregas.visibility = if (activos.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.repartidores.observe(this) { lista ->
            repartidores = lista
            actualizarSpinnerRepartidores(lista)
        }

        viewModel.cargando.observe(this) { cargando ->
            progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        viewModel.operacion.observe(this) { resultado ->
            val msg = if (resultado.exito) "✅ Actualizado correctamente"
                      else "❌ ${resultado.error ?: "Error desconocido"}"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun configurarSpinnerRepartidores() {
        viewModel.cargarRepartidores()
    }

    private fun actualizarSpinnerRepartidores(lista: List<Repartidor>) {
        val opciones = listOf("Todos los pedidos") +
            lista.map { "${it.nombre} — ${it.vehiculo}" }

        spinnerRepartidor.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, opciones
        )

        spinnerRepartidor.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                repartidorSeleccionado = if (pos == 0) null else lista[pos - 1]
                mostrarInfoRepartidor(repartidorSeleccionado)
                filtrarPorRepartidor(repartidorSeleccionado?.id)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun mostrarInfoRepartidor(r: Repartidor?) {
        if (r == null) {
            tvRepartidorInfo.visibility = View.GONE
            return
        }
        tvRepartidorInfo.visibility = View.VISIBLE
        tvRepartidorInfo.text =
            "🏍 ${r.nombre}  |  📞 ${r.telefono}  |  " +
            "Pedidos asignados: ${r.pedidosAsignados.size}  |  " +
            if (r.disponible) "✅ Disponible" else "⛔ No disponible"
    }

    private fun filtrarPorRepartidor(repartidorId: String?) {
        val todos = viewModel.pedidos.value ?: return
        val filtrados = if (repartidorId == null)
            todos.filter { it.estado == EstadoPedido.EN_PREPARACION || it.estado == EstadoPedido.EN_CAMINO }
        else
            todos.filter { it.repartidorId == repartidorId }
        adapter.submitList(filtrados)
    }

    private fun mostrarDialogoEstado(pedido: Pedido) {
        // Solo estados relevantes para entrega
        val estados = arrayOf(
            EstadoPedido.EN_PREPARACION.etiqueta,
            EstadoPedido.EN_CAMINO.etiqueta,
            EstadoPedido.ENTREGADO.etiqueta
        )
        AlertDialog.Builder(this)
            .setTitle("Actualizar estado — Pedido #${pedido.id}")
            .setMessage("Cliente: ${pedido.clienteNombre}\nDirección: ${pedido.direccionEntrega}")
            .setItems(estados) { _, indice ->
                val nuevoEstado = when (indice) {
                    0 -> EstadoPedido.EN_PREPARACION
                    1 -> EstadoPedido.EN_CAMINO
                    else -> EstadoPedido.ENTREGADO
                }
                viewModel.actualizarEstado(pedido.id, nuevoEstado)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDialogoAsignar(pedido: Pedido) {
        val disponibles = repartidores.filter { it.disponible }
        if (disponibles.isEmpty()) {
            Toast.makeText(this, "No hay repartidores disponibles en este momento", Toast.LENGTH_SHORT).show()
            return
        }
        val nombres = disponibles.map { "${it.nombre} (${it.vehiculo})" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Asignar repartidor — Pedido #${pedido.id}")
            .setItems(nombres) { _, i ->
                viewModel.asignarRepartidor(pedido.id, disponibles[i].id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarPedidos()
        viewModel.cargarRepartidores()
    }
}
