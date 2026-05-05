package com.debtos.family.data

class DebtRepository(
    apiBaseUrl: String,
    enableHttpLogs: Boolean
) {

    private val api = NetworkModule.createApi(apiBaseUrl, enableHttpLogs)

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return runCatching {
            val res = api.login(LoginRequest(email, password))
            if (!res.isSuccessful) throw IllegalStateException("HTTP ${res.code()}")
            res.body() ?: throw IllegalStateException("Sin cuerpo")
        }
    }

    suspend fun debts(bearerAccessToken: String): Result<List<DebtDto>> {
        return runCatching {
            val res = api.debts("Bearer $bearerAccessToken")
            if (!res.isSuccessful) throw IllegalStateException("HTTP ${res.code()}")
            res.body() ?: emptyList()
        }
    }

    suspend fun users(bearerAccessToken: String): Result<List<UserDto>> {
        return runCatching {
            val res = api.users("Bearer $bearerAccessToken")
            if (!res.isSuccessful) throw IllegalStateException("HTTP ${res.code()}")
            res.body() ?: emptyList()
        }
    }

    suspend fun createDebt(bearerAccessToken: String, body: CreateDebtRequest): Result<Unit> {
        return runCatching {
            val res = api.createDebt("Bearer $bearerAccessToken", body)
            if (!res.isSuccessful) throw IllegalStateException("HTTP ${res.code()}")
            Unit
        }
    }

    suspend fun createPayment(bearerAccessToken: String, body: CreatePaymentRequest): Result<Unit> {
        return runCatching {
            val res = api.createPayment("Bearer $bearerAccessToken", body)
            if (!res.isSuccessful) throw IllegalStateException("HTTP ${res.code()}")
            Unit
        }
    }
}
