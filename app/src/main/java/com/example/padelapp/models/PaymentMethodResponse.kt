package com.example.padelapp.models

data class PaymentMethodResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<PaymentMethod> = emptyList()
)
