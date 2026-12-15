package com.example.padelapp.models

data class PaymentMethodRequest(
    val type: String,
    val account_number: String
)
