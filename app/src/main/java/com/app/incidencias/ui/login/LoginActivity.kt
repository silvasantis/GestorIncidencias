package com.app.incidencias.ui.login

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.app.incidencias.databinding.ActivityLoginBinding
import com.app.incidencias.ui.lista.MainActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (viewModel.haySesion) { irALista(); return }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEntrar.setOnClickListener {
            viewModel.iniciarSesion(
                binding.etEmail.text?.toString().orEmpty(),
                binding.etPassword.text?.toString().orEmpty()
            )
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    binding.progreso.isVisible = estado is LoginUiState.Cargando
                    binding.btnEntrar.isEnabled = estado !is LoginUiState.Cargando
                    binding.tilPassword.error = (estado as? LoginUiState.Error)?.mensaje
                    if (estado is LoginUiState.Exito) irALista()
                }
            }
        }
    }

    private fun irALista() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
