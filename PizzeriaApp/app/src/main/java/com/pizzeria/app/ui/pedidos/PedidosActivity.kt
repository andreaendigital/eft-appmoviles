package com.pizzeria.app.ui.pedidos

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pizzeria.app.R
import com.pizzeria.app.data.model.EstadoPedido
import com.pizzeria.app.data.model.Pedido
import com.pizzeria.app.receiver.PedidoReceiver
import com.pizzeria.app.service.PedidoService

class PedidosActivity : AppCompatActivity() {

    private val viewModel: PedidoViewModel by viewModels()

    private lateinit var recyclerPedidos:    RecyclerView
    private lateinit var spinnerFiltroEstado: Spinner
    private lateinit var btnNuevoPedido:     Button
    private lateinit var progressBar:        ProgressBar
    private lateinit var tvSinPedidos:       TextView

    private lateinit var adapter: PedidoAdapter

    // ── Receiver registrado dinámicamente ───────────────────────────────────
    private val pedidoReceiver = PedidoReceiver().apply {
        onPedidoActualizado = { _, _ -> viewModel.cargarPedidos() }
    }

    // ── Solicitud de permiso POST_NOTIFICATIONS (Android 13+) ───────────────
    private val solicitarPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) arrancarServicio()
            else Toast.makeText(this,
                "Sin el permiso las notificaciones no se mostrarán", Toast.LENGTH_LONG).show()
        }

    // ── Ciclo de vida ────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pedidos)

        inicializarVistas()
        configurarRecycler()
        configurarFiltros()
        configurarObservadores()
        configurarListeners()
        verificarYPedirPermiso()

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Gestión de Pedidos"
        }

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        recyclerPedidos.startAnimation(fadeIn)
    }

    override fun onResume() {
        super.onResume()
        // Registrar receiver solo cuando la pantalla está visible
        val filtro = IntentFilter(PedidoReceiver.ACTION_PEDIDO_ACTUALIZADO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(pedidoReceiver, filtro, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(pedidoReceiver, filtro)
        }
        viewModel.cargarPedidos()
    }

    override fun onPause() {
        super.onPause()
        // Desregistrar para no recibir broadcasts innecesarios en segundo plano
        try { unregisterReceiver(pedidoReceiver) } catch (_: IllegalArgumentException) {}
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    // ── Inicialización ───────────────────────────────────────────────────────

    private fun inicializarVistas() {
        recyclerPedidos     = findViewById(R.id.recyclerPedidos)
        spinnerFiltroEstado = findViewById(R.id.spinnerFiltroEstado)
        btnNuevoPedido      = findViewById(R.id.btnNuevoPedido)
        progressBar         = findViewById(R.id.progressBarPedidos)
        tvSinPedidos        = findViewById(R.id.tvSinPedidos)
    }

    private fun configurarRecycler() {
        adapter = PedidoAdapter(
            onEstadoClick   = { pedido -> mostrarDialogoEstado(pedido) },
            onEliminarClick = { pedido -> confirmarEliminar(pedido) },
            onAsignarClick  = { pedido -> mostrarDialogoAsignar(pedido) }
        )
        recyclerPedidos.layoutManager = LinearLayoutManager(this)
        recyclerPedidos.adapter = adapter
    }

    private fun configurarFiltros() {
        val opciones = listOf("Todos") + EstadoPedido.values().map { it.etiqueta }
        spinnerFiltroEstado.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opciones)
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
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    // ── Permiso en runtime ───────────────────────────────────────────────────

    private fun verificarYPedirPermiso() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED -> arrancarServicio()
                else -> solicitarPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            arrancarServicio()   // API < 33: el permiso es automático
        }
    }

    private fun arrancarServicio() {
        startService(Intent(this, PedidoService::class.java))
    }

    // ── Diálogos ─────────────────────────────────────────────────────────────

    private fun mostrarDialogoEstado(pedido: Pedido) {
        val estados = EstadoPedido.values().map { it.etiqueta }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Cambiar estado — Pedido #${pedido.id}")
            .setItems(estados) { _, i ->
                viewModel.actualizarEstado(pedido.id, EstadoPedido.values()[i])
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
        AlertDialog.Builder(this)
            .setTitle("Asignar repartidor — Pedido #${pedido.id}")
            .setItems(repartidores.map { it.nombre }.toTypedArray()) { _, i ->
                viewModel.asignarRepartidor(pedido.id, repartidores[i].id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarEliminar(pedido: Pedido) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar pedido")
            .setMessage("¿Eliminar el pedido de ${pedido.clienteNombre}?")
            .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminarPedido(pedido.id) }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
