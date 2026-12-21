package com.pizzeria.app.ui.pedidos

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.pizzeria.app.R
import com.pizzeria.app.data.model.*

class NuevoPedidoActivity : AppCompatActivity() {

    private val viewModel: PedidoViewModel by viewModels()

    private lateinit var etClienteNombre:    EditText
    private lateinit var etDireccion:        EditText
    private lateinit var etNotas:            EditText
    private lateinit var spinnerTipoPizza:   Spinner
    private lateinit var spinnerTamano:      Spinner
    private lateinit var spinnerTipoEntrega: Spinner
    private lateinit var etIngredientes:     EditText
    private lateinit var btnAgregarPedido:   Button
    private lateinit var progressBar:        ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nuevo_pedido)

        inicializarVistas()
        configurarSpinners()
        configurarObservadores()
        configurarListeners()

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Nuevo Pedido"
        }
    }

    private fun inicializarVistas() {
        etClienteNombre    = findViewById(R.id.etClienteNombrePedido)
        etDireccion        = findViewById(R.id.etDireccionPedido)
        etNotas            = findViewById(R.id.etNotasPedido)
        spinnerTipoPizza   = findViewById(R.id.spinnerTipoPizza)
        spinnerTamano      = findViewById(R.id.spinnerTamanoPizza)
        spinnerTipoEntrega = findViewById(R.id.spinnerTipoEntrega)
        etIngredientes     = findViewById(R.id.etIngredientes)
        btnAgregarPedido   = findViewById(R.id.btnAgregarPedido)
        progressBar        = findViewById(R.id.progressBarNuevoPedido)
    }

    private fun configurarSpinners() {
        // Tipos de pizza disponibles
        val tiposPizza = listOf("Napolitana", "Pepperoni", "Hawaiana", "Cuatro Quesos",
                                "Vegetariana", "BBQ Pollo", "Especial de la Casa")
        spinnerTipoPizza.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, tiposPizza)

        // Tamaños
        spinnerTamano.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            TamanoPizza.values().map { it.etiqueta }
        )

        // Tipo de entrega
        spinnerTipoEntrega.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            TipoEntrega.values().map { it.etiqueta }
        )
    }

    private fun configurarObservadores() {
        viewModel.operacion.observe(this) { resultado ->
            if (resultado.exito) {
                Toast.makeText(this, "Pedido registrado exitosamente", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, resultado.error ?: "Error", Toast.LENGTH_LONG).show()
            }
        }

        viewModel.cargando.observe(this) { cargando ->
            progressBar.visibility  = if (cargando) View.VISIBLE else View.GONE
            btnAgregarPedido.isEnabled = !cargando
        }
    }

    private fun configurarListeners() {
        btnAgregarPedido.setOnClickListener {
            if (validarFormulario()) {
                crearPedido()
            }
        }
    }

    private fun validarFormulario(): Boolean {
        return when {
            etClienteNombre.text.isBlank() -> {
                etClienteNombre.error = "Nombre del cliente requerido"
                false
            }
            spinnerTipoEntrega.selectedItemPosition == 0 &&
            etDireccion.text.isBlank() -> {
                etDireccion.error = "Dirección requerida para delivery"
                false
            }
            else -> true
        }
    }

    private fun crearPedido() {
        val tamano = TamanoPizza.values()[spinnerTamano.selectedItemPosition]
        val ingredientesTexto = etIngredientes.text.toString()
        val ingredientes = if (ingredientesTexto.isBlank())
            listOf("Tomate", "Mozzarella")
        else
            ingredientesTexto.split(",").map { it.trim() }.filter { it.isNotBlank() }

        val pizza = Pizza(
            tipo         = spinnerTipoPizza.selectedItem.toString(),
            ingredientes = ingredientes,
            tamano       = tamano,
            precioBase   = 6990.0
        )

        val tipoEntrega = TipoEntrega.values()[spinnerTipoEntrega.selectedItemPosition]
        val direccion   = if (tipoEntrega == TipoEntrega.RETIRO) "Local Pizzería"
                          else etDireccion.text.toString()

        val pedido = Pedido(
            id               = "",   // lo asigna el repositorio
            clienteId        = "c1", // en producción: usuario logueado o selección
            clienteNombre    = etClienteNombre.text.toString().trim(),
            pizzas           = listOf(pizza),
            tipoEntrega      = tipoEntrega,
            direccionEntrega = direccion,
            notas            = etNotas.text.toString().trim()
        )
        viewModel.agregarPedido(pedido)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
