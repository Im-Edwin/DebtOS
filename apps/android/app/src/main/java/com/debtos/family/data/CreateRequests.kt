package com.debtos.family.data

data class CreateDebtRequest(
    val title: String,
    val principal: Double,
    val dueDate: String,
    val userId: String
)

data class CreatePaymentRequest(
    val debtId: String,
    val userId: String,
    val amount: Double,
    val paidAt: String
)
