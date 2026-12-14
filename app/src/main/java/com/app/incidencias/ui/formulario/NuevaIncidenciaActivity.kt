package com.app.incidencias.ui.formulario

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.app.incidencias.data.model.Catalogos
import com.app.incidencias.data.model.Incidencia
import com.app.incidencias.databinding.ActivityNuevaIncidenciaBinding
import com.app.incidencias.util.Campo
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.text.DateFormat

/**
 * Una sola pantalla para Crear (sin extra) y para Detalle/Editar/Borrar (con EXTRA_ID).
 */
class NuevaIncidenciaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNuevaIncidenciaBinding
    private val viewModel: FormularioViewModel by viewModels()
    private val idEdicion: String? by lazy { intent.getStringExtra(EXTRA_ID) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNuevaIncidenciaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (idEdicion == null) "Nueva incidencia" else "Detalle de incidencia"
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.actCategoria.setSimpleItems(Catalogos.CATEGORIAS.toTypedArray())
        binding.actPrioridad.setSimpleItems(Catalogos.PRIORIDADES.toTypedArray())
        binding.actEstado.setSimpleItems(Catalogos.ESTADOS.toTypedArray())

        val modoEdicion = idEdicion != null
        binding.tilEstado.isVisible = modoEdicion    // al crear, el estado siempre es "Abierta"
        binding.tvMetadatos.isVisible = modoEdicion
        if (!modoEdicion && savedInstanceState == null) {
            binding.actEstado.setText(Catalogos.ESTADO_INICIAL, false)
        }
        idEdicion?.let(viewModel::cargar)

        binding.btnGuardar.setOnClickListener {
            viewModel.guardar(
                titulo = texto(binding.etTitulo.text),
                descripcion = texto(binding.etDescripcion.text),
                categoria = texto(binding.actCategoria.text),
                prioridad = texto(binding.actPrioridad.text),
                estadoIncidencia = texto(binding.actEstado.text),
                diagnostico = texto(binding.etDiagnostico.text)
            )
        }
        binding.btnSugerirIA.setOnClickListener {
            viewModel.pedirSugerencia(texto(binding.etTitulo.text), texto(binding.etDescripcion.text))
        }
        binding.btnAplicarSugerencia.setOnClickListener { viewModel.aplicarSugerencia() }
        binding.btnDescartarSugerencia.setOnClickListener { viewModel.descartarSugerencia() }
        binding.btnEliminar.setOnClickListener { confirmarBorrado() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.estado.collect(::pintar) }
                launch { viewModel.eventos.collect(::manejarEvento) }
            }
        }
    }

    private fun pintar(s: FormularioUiState) {
        binding.progreso.isVisible = s.cargando
        binding.btnGuardar.isEnabled = !s.cargando
        binding.btnEliminar.isVisible = s.incidencia != null && s.esCreador
        binding.btnEliminar.isEnabled = !s.cargando

        binding.progresoIA.isVisible = s.consultandoIA
        binding.btnSugerirIA.isEnabled = !s.consultandoIA

        binding.tilTitulo.error = s.errores[Campo.TITULO]
        binding.tilDescripcion.error = s.errores[Campo.DESCRIPCION]
        binding.tilCategoria.error = s.errores[Campo.CATEGORIA]
        binding.tilPrioridad.error = s.errores[Campo.PRIORIDAD]
        binding.tilEstado.error = s.errores[Campo.ESTADO]

        binding.cardSugerencia.isVisible = s.sugerencia != null
        s.sugerencia?.let {
            binding.tvSugerencia.text = buildString {
                appendLine("Categoría: ${it.categoria}   Prioridad: ${it.prioridad}")
                appendLine()
                appendLine("Descripción sugerida:")
                appendLine(it.descripcionClara)
                appendLine()
                appendLine("Diagnóstico inicial:")
                append(it.diagnostico)
            }
        }

        s.incidencia?.let { inc ->
            if (!viewModel.camposRellenados) {   // rellena una sola vez; tras rotar, las vistas conservan lo editado
                rellenar(inc)
                viewModel.camposRellenados = true
            }
            val fecha = inc.fechaCreacion?.toDate()?.let {
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(it)
            } ?: "—"
            binding.tvMetadatos.text = "${inc.codigo}\nReportado por: ${inc.reportadoPor}\nCreada: $fecha"
        }
    }

    private fun manejarEvento(e: EventoFormulario) {
        when (e) {
            is EventoFormulario.AplicarSugerencia -> {
                binding.etDescripcion.setText(e.sugerencia.descripcionClara)
                binding.actCategoria.setText(e.sugerencia.categoria, false)
                binding.actPrioridad.setText(e.sugerencia.prioridad, false)
                binding.etDiagnostico.setText(e.sugerencia.diagnostico)
            }
            is EventoFormulario.Mensaje ->
                Snackbar.make(binding.root, e.texto, Snackbar.LENGTH_LONG).show()
            is EventoFormulario.Cerrar -> {
                Toast.makeText(this, e.texto, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun rellenar(inc: Incidencia) {
        binding.etTitulo.setText(inc.titulo)
        binding.etDescripcion.setText(inc.descripcion)
        binding.actCategoria.setText(inc.categoria, false)
        binding.actPrioridad.setText(inc.prioridad, false)
        binding.actEstado.setText(inc.estado, false)
        binding.etDiagnostico.setText(inc.diagnosticoIA)
    }

    private fun confirmarBorrado() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar incidencia")
            .setMessage("Esta acción no se puede deshacer.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminar() }
            .show()
    }

    private fun texto(cs: CharSequence?) = cs?.toString().orEmpty()

    companion object {
        const val EXTRA_ID = "com.app.incidencias.EXTRA_ID"
    }
}
