package com.example.padelapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import android.widget.Toast
import com.example.padelapp.api.RetrofitClient
import com.example.padelapp.models.BookingRequest
import com.example.padelapp.models.BookingResponse
import com.example.padelapp.utils.SessionManager
import com.google.gson.Gson
import com.google.gson.JsonObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.util.Log
import com.example.padelapp.models.AvailableSlot
import com.example.padelapp.models.AvailableSlotResponse

class DetailActivity : AppCompatActivity() {

    private var courtId = 0

    private lateinit var slotCards: List<CardView>

    private val slotValues = listOf(
        "08:00",
        "09:30",
        "11:00",
        "14:00",
        "15:30",
        "17:00",
        "18:30",
        "20:00",
        "21:30"
    )

    private var tanggalTerpilih = LocalDate.now().toString()
    private var labelTanggalTerpilih = ""
    private var jamTerpilih = "14:00"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // =========================
        // DATA DARI HALAMAN SEBELUMNYA
        // =========================
        courtId =
            intent.getIntExtra(
                "COURT_ID",
                0
            )

        val clubName =
            intent.getStringExtra(
                "COURT_NAME"
            ) ?: "Padel Club"

        val address =
            intent.getStringExtra(
                "COURT_LOCATION"
            ) ?: "-"

        val price =
            intent.getIntExtra(
                "COURT_PRICE",
                0
            )

        // =========================
        // VIEW
        // =========================
        val btnBack = findViewById<ImageView>(R.id.btn_back)

        val tvClubName = findViewById<TextView>(R.id.tv_club_name)
        val tvClubAddress = findViewById<TextView>(R.id.tv_club_address)
        val tvTotalPrice = findViewById<TextView>(R.id.tv_total_price)

        // =========================
        // SET DATA
        // =========================
        tvClubName.text = clubName
        tvClubAddress.text = address
        tvTotalPrice.text = "Rp $price"

        // =========================
        // BACK BUTTON
        // =========================
        btnBack.setOnClickListener {
            finish()
        }

        // =========================
        // SELECT DATE
        // =========================
        val dateCardIds = listOf(
            R.id.btn_date_mon12,
            R.id.btn_date_tue13,
            R.id.btn_date_wed14,
            R.id.btn_date_thu15,
            R.id.btn_date_fri16
        )

        val dateTextIds = listOf(
            R.id.tv_date_mon12,
            R.id.tv_date_tue13,
            R.id.tv_date_wed14,
            R.id.tv_date_thu15,
            R.id.tv_date_fri16
        )

        val dateFormatter =
            DateTimeFormatter.ofPattern("EEE d", Locale.ENGLISH)

        val dateValues =
            (0..4).map { LocalDate.now().plusDays(it.toLong()) }

        val dateLabels =
            dateValues.map { it.format(dateFormatter) }

        val dateCards = dateCardIds.map {
            findViewById<CardView>(it)
        }

        val dateTexts = dateTextIds.map {
            findViewById<TextView>(it)
        }

        fun updateDateSelection(selectedIndex: Int) {
            tanggalTerpilih = dateValues[selectedIndex].toString()
            labelTanggalTerpilih = dateLabels[selectedIndex]
            dateTexts[selectedIndex].text = labelTanggalTerpilih

            for (i in dateCards.indices) {
                dateTexts[i].text = dateLabels[i]

                if (i == selectedIndex) {
                    dateCards[i].setCardBackgroundColor(
                        ContextCompat.getColor(
                            this,
                            R.color.padel_dark_green
                        )
                    )

                    dateTexts[i].setTextColor(
                        ContextCompat.getColor(
                            this,
                            R.color.white
                        )
                    )
                } else {
                    dateCards[i].setCardBackgroundColor(
                        ContextCompat.getColor(
                            this,
                            R.color.white
                        )
                    )

                    dateTexts[i].setTextColor(
                        ContextCompat.getColor(
                            this,
                            R.color.text_dark
                        )
                    )
                }
            }
        }

        dateCards.forEachIndexed { index, cardView ->
            cardView.setOnClickListener {

                updateDateSelection(index)

                loadAvailableSlots()
            }
        }

        updateDateSelection(0)
        loadAvailableSlots()

        // =========================
        // SELECT SLOT
        // =========================
        val slotCardIds = listOf(
            R.id.btn_slot_0800,
            R.id.btn_slot_0930,
            R.id.btn_slot_1100,
            R.id.btn_slot_1400,
            R.id.btn_slot_1530,
            R.id.btn_slot_1700,
            R.id.btn_slot_1830,
            R.id.btn_slot_2000,
            R.id.btn_slot_2130
        )

        val slotTextIds = listOf(
            R.id.tv_slot_0800,
            R.id.tv_slot_0930,
            R.id.tv_slot_1100,
            R.id.tv_slot_1400,
            R.id.tv_slot_1530,
            R.id.tv_slot_1700,
            R.id.tv_slot_1830,
            R.id.tv_slot_2000,
            R.id.tv_slot_2130
        )

        val slotValues = listOf(
            "08:00",
            "09:30",
            "11:00",
            "14:00",
            "15:30",
            "17:00",
            "18:30",
            "20:00",
            "21:30"
        )

        slotCards = slotCardIds.map {
            findViewById<CardView>(it)
        }

        val slotTexts = slotTextIds.map {
            findViewById<TextView>(it)
        }


        fun updateSlotSelection(selectedIndex: Int) {

            jamTerpilih = slotValues[selectedIndex]

            for (i in slotCards.indices) {

                if (i == selectedIndex) {

                    slotCards[i].setCardBackgroundColor(
                        ContextCompat.getColor(
                            this,
                            R.color.padel_dark_green
                        )
                    )

                    slotTexts[i].setTextColor(
                        ContextCompat.getColor(
                            this,
                            R.color.white
                        )
                    )

                } else {

                    slotCards[i].setCardBackgroundColor(
                        ContextCompat.getColor(
                            this,
                            R.color.white
                        )
                    )

                    slotTexts[i].setTextColor(
                        ContextCompat.getColor(
                            this,
                            R.color.text_dark
                        )
                    )
                }
            }
        }

        slotCards.forEachIndexed { index, cardView ->
            cardView.setOnClickListener {
                updateSlotSelection(index)
            }
        }

        // =========================
        // BOOK NOW
        // =========================
        val btnBookNow = findViewById<CardView>(R.id.btn_book_now)

        btnBookNow.setOnClickListener {

            val session =
                SessionManager(this)

            if (courtId <= 0) {
                Toast.makeText(
                    this,
                    "Pilih lapangan dari halaman Search agar data booking valid",
                    Toast.LENGTH_LONG
                ).show()
                startActivity(Intent(this, SearchActivity::class.java))
                return@setOnClickListener
            }

            val token =
                session.getToken()

            if (token.isEmpty()) {

                Toast.makeText(
                    this,
                    "Silakan login terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val bookingRequest =
                BookingRequest(
                    court_id = courtId,
                    booking_date = tanggalTerpilih,
                    start_time = jamTerpilih,
                    end_time = getEndTime(jamTerpilih)
                )

            RetrofitClient.getClient(token)
                .createBooking(bookingRequest)
                .enqueue(object : Callback<BookingResponse> {

                    override fun onResponse(
                        call: Call<BookingResponse>,
                        response: Response<BookingResponse>
                    ) {

                        if (
                            response.isSuccessful &&
                            response.body()?.success == true
                        ) {

                            val bookingId =
                                response.body()!!
                                    .data.id

                            val intent =
                                Intent(
                                    this@DetailActivity,
                                    PaymentActivity::class.java
                                )

                            intent.putExtra(
                                "BOOKING_ID",
                                bookingId
                            )

                            intent.putExtra(
                                "EXTRA_COURT_NAME",
                                clubName
                            )

                            intent.putExtra(
                                "EXTRA_DATE_TIME",
                                "$labelTanggalTerpilih @ $jamTerpilih"
                            )

                            intent.putExtra(
                                "EXTRA_TOTAL_PRICE",
                                "Rp $price"
                            )

                            startActivity(intent)

                        } else {

                            Log.e(
                                "BOOKING_ERROR",
                                response.errorBody()?.string()
                                    ?: "No Error Body"
                            )


                            Toast.makeText(
                                this@DetailActivity,
                                parseErrorMessage(response)
                                    ?: "Booking gagal. Kode: ${response.code()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(
                        call: Call<BookingResponse>,
                        t: Throwable
                    ) {

                        Toast.makeText(
                            this@DetailActivity,
                            t.message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
        }
    }
    private fun loadAvailableSlots() {

        RetrofitClient.getClient()
            .getAvailableSlots(
                courtId,
                tanggalTerpilih
            )
            .enqueue(object : Callback<AvailableSlotResponse> {

                override fun onResponse(
                    call: Call<AvailableSlotResponse>,
                    response: Response<AvailableSlotResponse>
                ) {

                    if (!response.isSuccessful) {
                        Log.e(
                            "AVAILABLE_SLOT",
                            "Error ${response.code()}"
                        )
                        return
                    }

                    val slots =
                        response.body()?.slots ?: return

                    slots.forEach { slot ->

                        val index =
                            slotValues.indexOf(slot.time)

                        if (index != -1) {

                            if (slot.available) {

                                slotCards[index].isEnabled = true
                                slotCards[index].alpha = 1f

                            } else {

                                slotCards[index].isEnabled = false
                                slotCards[index].alpha = 0.3f
                            }
                        }
                    }
                }

                override fun onFailure(
                    call: Call<AvailableSlotResponse>,
                    t: Throwable
                ) {

                    Log.e(
                        "AVAILABLE_SLOT",
                        t.message ?: "Unknown error"
                    )
                }
            })
    }
    private fun getEndTime(
        startTime: String
    ): String {

        return when (startTime) {

            "08:00" -> "09:30"
            "09:30" -> "11:00"
            "11:00" -> "12:30"
            "14:00" -> "15:30"
            "15:30" -> "17:00"
            "17:00" -> "18:30"
            "18:30" -> "20:00"
            "20:00" -> "21:30"
            "21:30" -> "23:00"

            else -> "09:30"
        }
    }

    private fun parseErrorMessage(
        response: Response<BookingResponse>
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
