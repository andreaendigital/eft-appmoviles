package com.pizzeria.app.ui.clientes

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
import com.pizzeria.app.data.model.Cliente

class ClientesActivity : AppCompatActivity() {

    private val viewModel: ClienteViewModel by viewModels()

    private lateinit var recyclerClientes: RecyclerView
    private lateinit var etBuscar: EditText
    private lateinit var btnBuscar: Button
    private lateinit var btnNuevoCliente: Button
    private lateinit var btnOrdenar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvSinClientes: TextView

    private lateinit var adapter: ClienteAdapter
    private var ordenAscendente = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clientes)

        inicializarVistas()
        configurarRecycler()
        configurarObservadores()
        configurarListeners()

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Gestión de Clientes"
        }

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        recyclerClientes.startAnimation(fadeIn)
    }

    private fun inicializarVistas() {
        recyclerClientes = findViewById(R.id.recyclerClientes)
        etBuscar         = findViewById(R.id.etBuscarCliente)
        btnBuscar        = findViewById(R.id.btnBuscarCliente)
        btnNuevoCliente  = findViewById(R.id.btnNuevoCliente)
        btnOrdenar       = findViewById(R.id.btnOrdenarClientes)
        progressBar      = findViewById(R.id.progressBarClientes)
        tvSinClientes    = findViewById(R.id.tvSinClientes)
    }

    private fun configurarRecycler() {
        adapter = ClienteAdapter(
            onEditarClick  = { cliente -> abrirFormulario(cliente) },
            onEliminarClick = { cliente -> confirmarEliminar(cliente) }
        )
        recyclerClientes.layoutManager = LinearLayoutManager(this)
        recyclerClientes.adapter = adapter
    }

    private fun configurarObservadores() {
        viewModel.clientes.observe(this) { lista ->
            adapter.submitList(lista)
            tvSinClientes.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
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
        btnBuscar.setOnClickListener {
            viewModel.cargarClientes(termino = etBuscar.text.toString(), ordenAscendente = ordenAscendente)
        }

        btnOrdenar.setOnClickListener {
            ordenAscendente = !ordenAscendente
            btnOrdenar.text = if (ordenAscendente) "A → Z" else "Z → A"
            viewModel.cargarClientes(termino = etBuscar.text.toString(), ordenAscendente = ordenAscendente)
        }

        btnNuevoCliente.setOnClickListener {
            abrirFormulario(null)
        }
    }

    private fun abrirFormulario(cliente: Cliente?) {
        val intent = Intent(this, ClienteFormActivity::class.java)
        cliente?.let { intent.putExtra("cliente_id", it.id) }
        startActivity(intent)
    }

    private fun confirmarEliminar(cliente: Cliente) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar cliente")
            .setMessage("¿Estás seguro de eliminar a ${cliente.nombre}?")
            .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminar(cliente.id) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarClientes()
    }
}
