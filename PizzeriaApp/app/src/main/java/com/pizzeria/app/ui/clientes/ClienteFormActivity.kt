package com.pizzeria.app.ui.clientes

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.pizzeria.app.R
import com.pizzeria.app.data.model.Cliente

class ClienteFormActivity : AppCompatActivity() {

    private val viewModel: ClienteViewModel by viewModels()

    private lateinit var etNombre:       EditText
    private lateinit var etTelefono:     EditText
    private lateinit var etDireccion:    EditText
    private lateinit var etEmail:        EditText
    private lateinit var etPreferencias: EditText
    private lateinit var btnGuardar:     Button
    private lateinit var progressBar:    ProgressBar

    private var clienteId: String? = null
    private var esEdicion  = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_form)

        inicializarVistas()
        configurarObservadores()
        configurarListeners()

        clienteId = intent.getStringExtra("cliente_id")
        esEdicion  = clienteId != null

        if (esEdicion) {
            cargarDatosCliente()
            supportActionBar?.title = "Editar Cliente"
        } else {
            supportActionBar?.title = "Nuevo Cliente"
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun inicializarVistas() {
        etNombre       = findViewById(R.id.etNombreClienteForm)
        etTelefono     = findViewById(R.id.etTelefonoClienteForm)
        etDireccion    = findViewById(R.id.etDireccionClienteForm)
        etEmail        = findViewById(R.id.etEmailClienteForm)
        etPreferencias = findViewById(R.id.etPreferenciasClienteForm)
        btnGuardar     = findViewById(R.id.btnGuardarCliente)
        progressBar    = findViewById(R.id.progressBarClienteForm)
    }

    private fun cargarDatosCliente() {
        // En producción se consultaría al repositorio por ID
        viewModel.clientes.value
            ?.find { it.id == clienteId }
            ?.let { poblarFormulario(it) }
            ?: run {
                // Si los clientes no están cargados aún, forzar carga
                viewModel.cargarClientes()
                viewModel.clientes.observeOnce(this) { lista ->
                    lista.find { it.id == clienteId }?.let { poblarFormulario(it) }
                }
            }
    }

    private fun poblarFormulario(c: Cliente) {
        etNombre.setText(c.nombre)
        etTelefono.setText(c.telefono)
        etDireccion.setText(c.direccion)
        etEmail.setText(c.email)
        etPreferencias.setText(c.preferencias)
    }

    private fun configurarObservadores() {
        viewModel.operacion.observe(this) { resultado ->
            if (resultado.exito) {
                Toast.makeText(this, "Cliente guardado exitosamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, resultado.error ?: "Error", Toast.LENGTH_LONG).show()
            }
        }

        viewModel.cargando.observe(this) { cargando ->
            progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
            btnGuardar.isEnabled   = !cargando
        }
    }

    private fun configurarListeners() {
        btnGuardar.setOnClickListener {
            if (validarFormulario()) guardar()
        }
    }

    private fun validarFormulario(): Boolean {
        var valido = true
        if (etNombre.text.isBlank()) {
            etNombre.error = "Nombre requerido"; valido = false
        }
        if (etTelefono.text.isBlank()) {
            etTelefono.error = "Teléfono requerido"; valido = false
        }
        if (etDireccion.text.isBlank()) {
            etDireccion.error = "Dirección requerida"; valido = false
        }
        if (etEmail.text.isBlank() || !etEmail.text.contains("@")) {
            etEmail.error = "Email inválido"; valido = false
        }
        return valido
    }

    private fun guardar() {
        val cliente = Cliente(
            id           = clienteId ?: "",
            nombre       = etNombre.text.toString().trim(),
            telefono     = etTelefono.text.toString().trim(),
            direccion    = etDireccion.text.toString().trim(),
            email        = etEmail.text.toString().trim(),
            preferencias = etPreferencias.text.toString().trim()
        )
        if (esEdicion) viewModel.actualizar(cliente)
        else           viewModel.agregar(cliente)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}

// Extension helper para observar LiveData una sola vez
fun <T> androidx.lifecycle.LiveData<T>.observeOnce(
    owner: androidx.lifecycle.LifecycleOwner,
    observer: (T) -> Unit
) {
    observe(owner, object : androidx.lifecycle.Observer<T> {
        override fun onChanged(value: T) {
            observer(value)
            removeObserver(this)
        }
    })
}
