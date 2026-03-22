package com.manuromero.smartfridge.ui.auth

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.manuromero.smartfridge.databinding.ActivityRegisterBinding

/**
 * Pantalla de registro de nueva cuenta.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.backButton.setOnClickListener { finish() }

        binding.registerButton.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString()
            val confirmPassword = binding.confirmPasswordInput.text.toString()
            viewModel.register(email, password, confirmPassword)
        }

        binding.loginLink.setOnClickListener { finish() }
    }

    private fun observeState() {
        viewModel.authState.observe(this) { state ->
            when (state) {
                is AuthViewModel.AuthState.Idle -> {
                    binding.loadingIndicator.visibility = View.GONE
                    binding.errorText.visibility = View.GONE
                    binding.registerButton.isEnabled = true
                }
                is AuthViewModel.AuthState.Loading -> {
                    binding.loadingIndicator.visibility = View.VISIBLE
                    binding.errorText.visibility = View.GONE
                    binding.registerButton.isEnabled = false
                }
                is AuthViewModel.AuthState.Success -> {
                    binding.loadingIndicator.visibility = View.GONE
                    // Volver al login tras registro exitoso
                    finish()
                }
                is AuthViewModel.AuthState.Error -> {
                    binding.loadingIndicator.visibility = View.GONE
                    binding.errorText.text = state.message
                    binding.errorText.visibility = View.VISIBLE
                    binding.registerButton.isEnabled = true
                }
            }
        }
    }
}
