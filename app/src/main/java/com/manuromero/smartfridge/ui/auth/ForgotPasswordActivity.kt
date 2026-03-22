package com.manuromero.smartfridge.ui.auth

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.manuromero.smartfridge.databinding.ActivityForgotPasswordBinding

/**
 * Pantalla de recuperación de contraseña.
 */
class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.backButton.setOnClickListener { finish() }

        binding.sendButton.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            viewModel.resetPassword(email)
        }
    }

    private fun observeState() {
        viewModel.authState.observe(this) { state ->
            when (state) {
                is AuthViewModel.AuthState.Idle -> {
                    binding.loadingIndicator.visibility = View.GONE
                    binding.errorText.visibility = View.GONE
                    binding.successText.visibility = View.GONE
                    binding.sendButton.isEnabled = true
                }
                is AuthViewModel.AuthState.Loading -> {
                    binding.loadingIndicator.visibility = View.VISIBLE
                    binding.errorText.visibility = View.GONE
                    binding.successText.visibility = View.GONE
                    binding.sendButton.isEnabled = false
                }
                is AuthViewModel.AuthState.Success -> {
                    binding.loadingIndicator.visibility = View.GONE
                    binding.successText.visibility = View.VISIBLE
                    binding.sendButton.isEnabled = false
                }
                is AuthViewModel.AuthState.Error -> {
                    binding.loadingIndicator.visibility = View.GONE
                    binding.errorText.text = state.message
                    binding.errorText.visibility = View.VISIBLE
                    binding.sendButton.isEnabled = true
                }
            }
        }
    }
}
