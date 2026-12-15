package com.example.padelapp

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import android.widget.Toast
import com.example.padelapp.api.RetrofitClient
import com.example.padelapp.models.PaymentRequest
import com.example.padelapp.models.PaymentResponse
import com.example.padelapp.utils.SessionManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.midtrans.sdk.uikit.external.UiKitApi
import androidx.activity.result.contract.ActivityResultContracts

class PaymentActivity : AppCompatActivity() {

    private val paymentLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                Toast.makeText(
                    this,
                    "Pembayaran selesai",
                    Toast.LENGTH_LONG
                ).show()

                startActivity(
                    Intent(
                        this,
                        SuccessActivity::class.java
                    )
                )

                finish()
            }
        }

    private var isMethodSelected = false
    private var selectedPaymentMethod = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        // 1. Inisialisasi komponen UI
        val tvCourtName = findViewById<TextView>(R.id.tv_payment_court_name)
        val tvClubName = findViewById<TextView>(R.id.tv_payment_club_name)
        val tvDateTime = findViewById<TextView>(R.id.tv_payment_date_time)
        val tvTotalPrice = findViewById<TextView>(R.id.tv_payment_total_price)
        val btnBack = findViewById<ImageView>(R.id.btn_back_payment)

        // Komponen Utama: CardView GoPay dan Tombol Pay Now
        val cardGoPay = findViewById<CardView>(R.id.card_gopay)
        val btnPayNow = findViewById<Button>(R.id.btn_pay_now)

        // --- SETTING AWAL (Tombol Pay Now dimatikan dulu) ---
        btnPayNow.isEnabled = false
        btnPayNow.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#BDBDBD"))

        // 2. Tangkap data dari Intent
        val courtName = intent.getStringExtra("EXTRA_COURT_NAME")
        val clubName = intent.getStringExtra("EXTRA_CLUB_NAME")
        val dateTime = intent.getStringExtra("EXTRA_DATE_TIME")
        val totalPrice = intent.getStringExtra("EXTRA_TOTAL_PRICE")

        val bookingId =
            intent.getIntExtra(
                "BOOKING_ID",
                0
            )

        tvCourtName.text = courtName ?: "Court 1"
        tvClubName.text = clubName ?: "Elite Padel Center"
        tvDateTime.text = dateTime ?: "Oct 24, 18:00 - 19:30"
        tvTotalPrice.text = totalPrice ?: "IDR 450.000"

        // 3. Logika Klik GoPay (CardView yang sudah kamu buat di XML)
        cardGoPay.setOnClickListener {
            isMethodSelected = true
            selectedPaymentMethod = "gopay"

            // Efek Visual: CardView berubah warna dikit biar user tahu sudah terpilih
            cardGoPay.setCardBackgroundColor(Color.parseColor("#E8ECE8"))
            cardGoPay.cardElevation = 12f // Kasih bayangan biar kelihatan menonjol

            // AKTIFKAN tombol Pay Now
            btnPayNow.isEnabled = true
            // Ubah warna tombol jadi hijau gelap sesuai desainmu (#062B22)
            btnPayNow.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#062B22"))
        }

        // 4. Logika Tombol Pay Now pindah ke SuccessActivity
        btnPayNow.setOnClickListener {

            if (!isMethodSelected) {
                return@setOnClickListener
            }

            if (bookingId <= 0) {
                Toast.makeText(
                    this,
                    "Data booking tidak valid. Silakan ulangi booking.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            val token =
                SessionManager(this)
                    .getToken()

            if (token.isEmpty()) {
                Toast.makeText(
                    this,
                    "Silakan login terlebih dahulu",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            btnPayNow.isEnabled = false
            btnPayNow.text = "Processing..."
            btnPayNow.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#BDBDBD"))

            RetrofitClient
                .getClient(token)
                .createPayment(
                    PaymentRequest(
                        booking_id = bookingId,
                        payment_method = selectedPaymentMethod
                    )
                )
                .enqueue(
                    object : Callback<PaymentResponse> {

                        override fun onResponse(
                            call: Call<PaymentResponse>,
                            response: Response<PaymentResponse>
                        ) {

                            if (
                                response.isSuccessful &&
                                response.body()?.success == true
                            ) {

                                val snapToken =
                                    response.body()?.snap_token
                                        ?: response.body()?.data?.snap_token

                                if (snapToken.isNullOrBlank()) {
                                    showPaymentError(
                                        btnPayNow,
                                        "Snap token kosong dari server"
                                    )
                                    return
                                }

                                android.util.Log.d(
                                    "MIDTRANS_DEBUG",
                                    "Snap Token = $snapToken"
                                )

                                UiKitApi
                                    .getDefaultInstance()
                                    .startPaymentUiFlow(
                                        this@PaymentActivity,
                                        paymentLauncher,
                                        snapToken
                                    )

                            } else {
                                showPaymentError(
                                    btnPayNow,
                                    response.body()?.message
                                        ?: response.body()?.error
                                        ?: parseErrorMessage(response)
                                        ?: "Gagal membuat pembayaran"
                                )
                            }
                        }

                        override fun onFailure(
                            call: Call<PaymentResponse>,
                            t: Throwable
                        ) {
                            showPaymentError(
                                btnPayNow,
                                "Gagal koneksi: ${t.message}"
                            )
                        }
                    }
                )
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun showPaymentError(
        btnPayNow: Button,
        message: String
    ) {
        btnPayNow.isEnabled = true
        btnPayNow.text = "Pay Now"
        btnPayNow.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#062B22"))

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun parseErrorMessage(
        response: Response<PaymentResponse>
    ): String? {
        return try {
            val errorJson =
                response.errorBody()
                    ?.charStream()
                    ?.use {
                        Gson().fromJson(
                            it,
                            JsonObject::class.java
                        )
                    }

            errorJson
                ?.get("message")
                ?.asString
                ?: errorJson
                    ?.get("error")
                    ?.asString
        } catch (_: Exception) {
            null
        }
    }
}
