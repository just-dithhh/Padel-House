package com.example.padelapp.models

data class Booking(
    val id: Int,
    val user_id: Int,
    val court_id: Int,
    val booking_date: String,
    val start_time: String,
    val end_time: String,
    val total_price: Int,
    val status: String,
    val payment_status: String,
    val court: Court? = null
)
