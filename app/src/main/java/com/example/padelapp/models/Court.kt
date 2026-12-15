package com.example.padelapp.models

data class Court(
    val id: Int,
    val name: String,
    val location: String,
    val price: Int,
    val image_url: String?,
    val description: String?,
    val status: String
)