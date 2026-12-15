package com.example.padelapp.models

data class BookingRequest(
    val court_id: Int,
    val booking_date: String,
    val start_time: String,
    val end_time: String
)