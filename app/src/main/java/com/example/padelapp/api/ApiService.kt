package com.example.padelapp.api

import com.example.padelapp.models.AvailableSlotResponse
import com.example.padelapp.models.CourtResponse
import com.example.padelapp.models.LoginRequest
import com.example.padelapp.models.LoginResponse
import com.example.padelapp.models.BookingRequest
import com.example.padelapp.models.BookingResponse
import com.example.padelapp.models.PaymentRequest
import com.example.padelapp.models.PaymentResponse
import com.example.padelapp.models.CourtDetailResponse
import com.example.padelapp.models.PaymentMethodRequest
import com.example.padelapp.models.PaymentMethodResponse
import com.example.padelapp.models.RegisterRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("register")
    fun register(
        @Body request: RegisterRequest
    ): Call<LoginResponse>

    @POST("login")
    fun login(
        @Body request: LoginRequest
    ): Call<LoginResponse>

    @GET("courts")
    fun getCourts(): Call<CourtResponse>

    @GET("courts/{id}")
    fun getCourtDetail(
        @Path("id") id: Int
    ): Call<CourtDetailResponse>

    @POST("bookings")
    fun createBooking(
        @Body request: BookingRequest
    ): Call<BookingResponse>

    @POST("payment/create")
    fun createPayment(
        @Body request: PaymentRequest
    ): Call<PaymentResponse>

    @GET("my-bookings")
    fun getMyBookings(): Call<List<com.example.padelapp.models.Booking>>

    @GET("courts/{id}/available-slots")
    fun getAvailableSlots(
        @Path("id") courtId: Int,
        @Query("date") date: String
    ): Call<AvailableSlotResponse>

    @GET("payment-methods")
    fun getPaymentMethods(): Call<PaymentMethodResponse>

    @POST("payment-methods/set-primary/{id}")
    fun setPrimary(
        @Path("id") id: Int
    ): Call<Void>

    @DELETE("payment-methods/{id}")
    fun deletePaymentMethod(
        @Path("id") id: Int
    ): Call<Void>

    @POST("payment-methods")
    fun addPaymentMethod(
        @Body body: PaymentMethodRequest
    ): Call<Void>
}
