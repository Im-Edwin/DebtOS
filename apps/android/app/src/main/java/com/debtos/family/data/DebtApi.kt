package com.debtos.family.data

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface DebtApi {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("debts")
    suspend fun debts(@Header("Authorization") authorization: String): Response<List<DebtDto>>

    @GET("users")
    suspend fun users(@Header("Authorization") authorization: String): Response<List<UserDto>>

    @POST("debts")
    suspend fun createDebt(
        @Header("Authorization") authorization: String,
        @Body body: CreateDebtRequest,
    ): Response<JsonObject>

    @POST("payments")
    suspend fun createPayment(
        @Header("Authorization") authorization: String,
        @Body body: CreatePaymentRequest,
    ): Response<JsonObject>
}
