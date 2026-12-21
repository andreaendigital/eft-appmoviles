package com.pizzeria.app.ui.pedidos

import android.content.Intent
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

class PedidosActivity : AppCompatActivity() {

    private val viewModel: PedidoViewModel by viewModels()

    private lateinit var recyclerPedidos: RecyclerView
    private lateinit var spinnerFiltroEstado: Spinner
    private lateinit var btnNuevoPedido: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvSinPedidos: TextView

    private lateinit var adapter: PedidoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pedidos)

        inicializarVistas()
        configurarRecycler()
        configurarFiltros()
        configurarObservadores()
        configurarListeners()

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Gestión de Pedidos"
        }

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        recyclerPedidos.startAnimation(fadeIn)
    }

    private fun inicializarVistas() {
        recyclerPedidos    = findViewById(R.id.recyclerPedidos)
        spinnerFiltroEstado = findViewById(R.id.spinnerFiltroEstado)
        btnNuevoPedido     = findViewById(R.id.btnNuevoPedido)
        progressBar        = findViewById(R.id.progressBarPedidos)
        tvSinPedidos       = findViewById(R.id.tvSinPedidos)
    }

    private fun configurarRecycler() {
        adapter = PedidoAdapter(
            onEstadoClick  = { pedido -> mostrarDialogoEstado(pedido) },
            onEliminarClick = { pedido -> confirmarEliminar(pedido) },
            onAsignarClick  = { pedido -> mostrarDialogoAsignar(pedido) }
        )
        recyclerPedidos.layoutManager = LinearLayoutManager(this)
        recyclerPedidos.adapter = adapter
    }

    private fun configurarFiltros() {
        val opciones = listOf("Todos") + EstadoPedido.values().map { it.etiqueta }
        spinnerFiltroEstado.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opciones)
        spinnerFiltroEstado.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                val estado = if (pos == 0) null else EstadoPedido.values()[pos - 1]
                viewModel.aplicarFiltro(estado, viewModel.filtroTipoEntrega)
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun configurarObservadores() {
        viewModel.pedidos.observe(this) { lista ->
            adapter.submitList(lista)
            tvSinPedidos.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.cargando.observe(this) { cargando ->
            progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
        }

        viewModel.operacion.observe(this) { resultado ->
            val msg = if (resultado.exito) "Operación exitosa" else resultado.error ?: "Error"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun configurarListeners() {
        btnNuevoPedido.setOnClickListener {
            startActivity(Intent(this, NuevoPedidoActivity::class.java))
        }
    }

    private fun mostrarDialogoEstado(pedido: Pedido) {
        val estados = EstadoPedido.values().map { it.etiqueta }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Cambiar estado del pedido #${pedido.id}")
            .setItems(estados) { _, indice ->
                viewModel.actualizarEstado(pedido.id, EstadoPedido.values()[indice])
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDialogoAsignar(pedido: Pedido) {
        val repartidores = viewModel.repartidores.value ?: emptyList()
        if (repartidores.isEmpty()) {
            Toast.makeText(this, "No hay repartidores disponibles", Toast.LENGTH_SHORT).show()
            return
        }
        val nombres = repartidores.map { it.nombre }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Asignar repartidor al pedido #${pedido.id}")
            .setItems(nombres) { _, indice ->
                viewModel.asignarRepartidor(pedido.id, repartidores[indice].id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarEliminar(pedido: Pedido) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar pedido")
            .setMessage("¿Estás seguro de eliminar el pedido #${pedido.id} de ${pedido.clienteNombre}?")
            .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminarPedido(pedido.id) }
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
    }
}
