package com.manuromero.smartfridge.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.manuromero.smartfridge.databinding.ActivityLoginBinding
import com.manuromero.smartfridge.ui.main.MainActivity

/**
 * Pantalla de inicio de sesión.
 * UI "tonta" — solo muestra datos y delega acciones al ViewModel.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // La verificación de sesión ahora es asíncrona a través de AuthViewModel.
        // viewModel.authState automáticamente emitirá Success si hay una sesión guardada.

        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.loginButton.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString()
            viewModel.login(email, password)
        }

        binding.registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.forgotPasswordLink.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }

    private fun observeState() {
        viewModel.authState.observe(this) { state ->
            when (state) {
                is AuthViewModel.AuthState.Idle -> {
                    binding.loadingIndicator.visibility = View.GONE
                    binding.errorText.visibility = View.GONE
                    binding.loginButton.isEnabled = true
                }
                is AuthViewModel.AuthState.Loading -> {
                    binding.loadingIndicator.visibility = View.VISIBLE
                    binding.errorText.visibility = View.GONE
                    binding.loginButton.isEnabled = false
                }
                is AuthViewModel.AuthState.Success -> {
                    binding.loadingIndicator.visibility = View.GONE
                    navigateToMain()
                }
                is AuthViewModel.AuthState.Error -> {
                    binding.loadingIndicator.visibility = View.GONE
                    binding.errorText.text = state.message
                    binding.errorText.visibility = View.VISIBLE
                    binding.loginButton.isEnabled = true
                }
            }
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
