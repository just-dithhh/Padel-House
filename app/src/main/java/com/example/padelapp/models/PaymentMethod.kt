package com.example.padelapp.models

data class PaymentMethod(
    val id: Int = 0,
    val type: String = "",
    val account_number: String = "",
    val is_primary: Boolean = false
)
