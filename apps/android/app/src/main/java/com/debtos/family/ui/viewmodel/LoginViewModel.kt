package com.debtos.family.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.debtos.family.DebtOsApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "admin@debtos.local",
    val password: String = "Admin123!",
    val loading: Boolean = false,
    val error: String? = null
)

class LoginViewModel(private val app: DebtOsApplication) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    fun email(value: String) {
        _state.value = _state.value.copy(email = value, error = null)
    }

    fun password(value: String) {
        _state.value = _state.value.copy(password = value, error = null)
    }

    fun submit(onSuccess: () -> Unit) {
        val snapshot = _state.value
        if (snapshot.loading) return
        viewModelScope.launch {
            _state.value = snapshot.copy(loading = true, error = null)
            val result =
                app.repository.login(
                    email = snapshot.email.trim(),
                    password = snapshot.password
                )
            result
                .onSuccess { resp ->
                    app.tokenStore.saveSession(
                        resp.accessToken,
                        resp.user.id,
                        resp.user.role,
                    )
                    _state.value = _state.value.copy(loading = false)
                    onSuccess()
                }
                .onFailure {
                    _state.value =
                        _state.value.copy(
                            loading = false,
                            error = "No se pudo iniciar sesion (${it.message ?: "desconocido"})."
                        )
                }
        }
    }

    companion object {
        fun factory(app: DebtOsApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    LoginViewModel(app) as T
            }
    }
}
