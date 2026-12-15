package com.example.padelapp.models

data class BookingResponse(
    val success: Boolean,
    val message: String,
    val data: Booking
)