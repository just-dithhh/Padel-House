package com.example.padelapp.models

data class AvailableSlotResponse(
    val success: Boolean,
    val court_id: Int,
    val date: String,
    val slots: List<AvailableSlot>
)