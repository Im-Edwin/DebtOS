package com.debtos.family.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.debtos.family.DebtOsApplication
import com.debtos.family.data.CreateDebtRequest
import com.debtos.family.data.CreatePaymentRequest
import com.debtos.family.data.DebtDto
import com.debtos.family.data.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DebtsUiState(
    val loading: Boolean = false,
    val items: List<DebtDto> = emptyList(),
    val users: List<UserDto> = emptyList(),
    val isAdmin: Boolean = false,
    val error: String? = null,
)

class DebtsViewModel(private val app: DebtOsApplication) : ViewModel() {

    private val _state = MutableStateFlow(DebtsUiState())
    val state = _state.asStateFlow()

    fun refresh() {
        val token = app.tokenStore.get().orEmpty()
        val role = app.tokenStore.getRole().orEmpty()
        val isAdmin = role == "ADMIN"

        if (token.isBlank() || role.isBlank()) {
            _state.value =
                DebtsUiState(
                    loading = false,
                    isAdmin = isAdmin,
                    error = "No hay sesion (vuelve a iniciar sesion).",
                )
            return
        }

        viewModelScope.launch {
            _state.value =
                DebtsUiState(
                    loading = true,
                    items = emptyList(),
                    users = emptyList(),
                    isAdmin = isAdmin,
                    error = null,
                )

            val debtsResult = app.repository.debts(token)
            debtsResult
                .onSuccess { debts ->
                    if (isAdmin) {
                        app
                            .repository
                            .users(token)
                            .onSuccess { users ->
                                _state.value =
                                    DebtsUiState(
                                        loading = false,
                                        items = debts,
                                        users = users,
                                        isAdmin = true,
                                        error = null,
                                    )
                            }
                            .onFailure {
                                _state.value =
                                    DebtsUiState(
                                        loading = false,
                                        items = debts,
                                        users = emptyList(),
                                        isAdmin = true,
                                        error =
                                            "Deudas ok, usuarios fallo (${it.message ?: it}).",
                                    )
                            }
                    } else {
                        _state.value =
                            DebtsUiState(
                                loading = false,
                                items = debts,
                                users = emptyList(),
                                isAdmin = false,
                                error = null,
                            )
                    }
                }
                .onFailure {
                    _state.value =
                        DebtsUiState(
                            loading = false,
                            isAdmin = isAdmin,
                            error = "No se pudo cargar (${it.message ?: "desconocido"}).",
                        )
                }
        }
    }

    fun createDebt(title: String, principal: Double, dueDate: String, userId: String) {
        val token = app.tokenStore.get().orEmpty()
        if (!_state.value.isAdmin || token.isBlank()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            app
                .repository
                .createDebt(
                    token,
                    CreateDebtRequest(title.trim(), principal, dueDate, userId.trim()),
                )
                .onSuccess { refresh() }
                .onFailure {
                    _state.value =
                        _state.value.copy(loading = false, error = "No se creo la deuda (${it.message}).")
                }
        }
    }

    fun registerPayment(debtId: String, payerUserId: String, amount: Double) {
        val token = app.tokenStore.get().orEmpty()
        if (!_state.value.isAdmin || token.isBlank()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            app
                .repository
                .createPayment(
                    token,
                    CreatePaymentRequest(debtId, payerUserId, amount, isoNow()),
                )
                .onSuccess { refresh() }
                .onFailure {
                    _state.value =
                        _state.value.copy(loading = false, error = "No se registro el pago (${it.message}).")
                }
        }
    }

    fun logout(onDone: () -> Unit) {
        app.tokenStore.clear()
        onDone()
    }

    companion object {
        fun factory(app: DebtOsApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    DebtsViewModel(app) as T
            }

        private fun isoNow(): String = java.time.ZonedDateTime.now().toInstant().toString()
    }
}
