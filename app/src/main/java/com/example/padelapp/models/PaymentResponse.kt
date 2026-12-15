package com.example.padelapp.models

import com.google.gson.annotations.SerializedName

data class PaymentResponse(
    val success: Boolean?,
    val booking_id: Int?,
    @SerializedName(
        value = "snap_token",
        alternate = ["snapToken", "token"]
    )
    val snap_token: String?,
    val data: PaymentData?,
    val message: String?,
    val error: String?
)

data class PaymentData(
    @SerializedName(
        value = "snap_token",
        alternate = ["snapToken", "token"]
    )
    val snap_token: String?
)
