package com.app.incidencias.ui.lista

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.app.incidencias.R
import com.app.incidencias.data.model.Incidencia
import com.app.incidencias.databinding.ActivityMainBinding
import com.app.incidencias.ui.formulario.NuevaIncidenciaActivity
import com.app.incidencias.ui.login.LoginActivity
import com.app.incidencias.util.TemaApp
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

/** Lista en tiempo real (Read) + accesos a Crear, Editar/Detalle y Borrar. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ListaViewModel by viewModels()

    private val adapter = IncidenciasAdapter(
        alPulsar = { abrirFormulario(it.id) },
        alMantener = { confirmarBorrado(it) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Firebase.auth.currentUser == null) { irALogin(); return }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        binding.rvIncidencias.adapter = adapter
        binding.fabNueva.setOnClickListener { abrirFormulario(null) }
        binding.btnReintentar.setOnClickListener { viewModel.escuchar() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.estado.collect(::pintar) }
                launch { viewModel.mensajes.collect { Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show() } }
            }
        }
    }

    private fun pintar(estado: ListaUiState) {
        binding.progreso.isVisible = estado is ListaUiState.Cargando
        binding.grupoError.isVisible = estado is ListaUiState.Error
        binding.tvVacio.isVisible = estado is ListaUiState.Exito && estado.incidencias.isEmpty()
        binding.rvIncidencias.isVisible = estado is ListaUiState.Exito
        when (estado) {
            is ListaUiState.Exito -> adapter.submitList(estado.incidencias)
            is ListaUiState.Error -> binding.tvError.text = estado.mensaje
            ListaUiState.Cargando -> Unit
        }
    }

    private fun abrirFormulario(id: String?) {
        startActivity(Intent(this, NuevaIncidenciaActivity::class.java).apply {
            id?.let { putExtra(NuevaIncidenciaActivity.EXTRA_ID, it) }
        })
    }

    private fun confirmarBorrado(incidencia: Incidencia) {
        if (incidencia.creadoPorUid != viewModel.uidActual) {
            Snackbar.make(binding.root, "Solo quien creó la incidencia puede eliminarla", Snackbar.LENGTH_LONG).show()
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar ${incidencia.codigo}")
            .setMessage("¿Seguro que quieres eliminar \"${incidencia.titulo}\"? No se puede deshacer.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminar(incidencia) }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_tema -> { elegirTema(); true }
        R.id.action_cerrar_sesion -> { viewModel.cerrarSesion(); irALogin(); true }
        else -> super.onOptionsItemSelected(item)
    }

    /** Diálogo Sistema / Claro / Oscuro. Al elegir, la pantalla se recrea con el nuevo tema. */
    private fun elegirTema() {
        val actual = TemaApp.OPCIONES.indexOfFirst { it.second == TemaApp.modoGuardado(this) }
        MaterialAlertDialogBuilder(this)
            .setTitle("Tema")
            .setSingleChoiceItems(TemaApp.OPCIONES.map { it.first }.toTypedArray(), actual) { dialogo, i ->
                dialogo.dismiss()
                TemaApp.guardarYAplicar(this, TemaApp.OPCIONES[i].second)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun irALogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
