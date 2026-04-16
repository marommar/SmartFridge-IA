package com.manuromero.smartfridge.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manuromero.smartfridge.data.supabase.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch

/**
 * ViewModel para operaciones de autenticación.
 * Gestiona estados: Idle, Loading, Success, Error.
 * La UI solo observa el estado; la lógica vive aquí.
 */
class AuthViewModel : ViewModel() {

    sealed class AuthState {
        data object Idle : AuthState()
        data object Loading : AuthState()
        data object Success : AuthState()
        data class Error(val message: String) : AuthState()
    }

    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState

    private val supabaseClient = SupabaseClientProvider.getClient()

    init {
        // Observar el estado de la sesión para el autologin (restauración desde storage)
        viewModelScope.launch {
            supabaseClient.auth.sessionStatus.collect { status ->
                when (status) {
                    is io.github.jan.supabase.auth.status.SessionStatus.Authenticated -> {
                        _authState.postValue(AuthState.Success)
                    }
                    is io.github.jan.supabase.auth.status.SessionStatus.NotAuthenticated -> {
                        _authState.postValue(AuthState.Idle)
                    }
                    else -> {
                        // Estados iniciales como LoadingFromStorage o NetworkRecovery
                        _authState.postValue(AuthState.Loading)
                    }
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (!validateInput(email, password)) return

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                supabaseClient.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                _authState.postValue(AuthState.Success)
            } catch (e: Exception) {
                _authState.postValue(
                    AuthState.Error(e.message ?: "Error al iniciar sesión")
                )
            }
        }
    }

    fun register(email: String, password: String, confirmPassword: String) {
        if (!validateInput(email, password)) return
        if (password != confirmPassword) {
            _authState.value = AuthState.Error("Las contraseñas no coinciden")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                supabaseClient.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }
                _authState.postValue(AuthState.Success)
            } catch (e: Exception) {
                _authState.postValue(
                    AuthState.Error(e.message ?: "Error al crear la cuenta")
                )
            }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _authState.value = AuthState.Error("Introduce tu correo electrónico")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                supabaseClient.auth.resetPasswordForEmail(email)
                _authState.postValue(AuthState.Success)
            } catch (e: Exception) {
                _authState.postValue(
                    AuthState.Error(e.message ?: "Error al enviar el enlace")
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                supabaseClient.auth.signOut()
                SupabaseClientProvider.reset()
                _authState.postValue(AuthState.Idle)
            } catch (e: Exception) {
                _authState.postValue(
                    AuthState.Error(e.message ?: "Error al cerrar sesión")
                )
            }
        }
    }

    fun getCurrentUserId(): String? {
        return try {
            supabaseClient.auth.currentUserOrNull()?.id
        } catch (e: Exception) {
            null
        }
    }

    fun isLoggedIn(): Boolean {
        return getCurrentUserId() != null
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    private fun validateInput(email: String, password: String): Boolean {
        if (email.isBlank()) {
            _authState.value = AuthState.Error("Introduce tu correo electrónico")
            return false
        }
        if (password.isBlank()) {
            _authState.value = AuthState.Error("Introduce tu contraseña")
            return false
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("La contraseña debe tener al menos 6 caracteres")
            return false
        }
        return true
    }
}
