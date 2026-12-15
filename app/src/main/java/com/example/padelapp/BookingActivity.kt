package com.example.padelapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.padelapp.api.RetrofitClient
import com.example.padelapp.models.Booking
import com.example.padelapp.utils.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BookingActivity : AppCompatActivity() {

    private lateinit var content: LinearLayout
    private lateinit var countBadge: TextView
    private val dynamicStartIndex = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bookings)

        content = findViewById(R.id.bookings_content)
        countBadge = findViewById(R.id.tv_booking_count)

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        findViewById<ExtendedFloatingActionButton>(R.id.fab_book).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        setupBottomNavigation()
        loadBookings()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_bookings

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_search -> {
                    startActivity(Intent(this, SearchActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_bookings -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadBookings() {
        val token = SessionManager(this).getToken()

        if (token.isEmpty()) {
            showEmptyState("Login untuk melihat booking kamu.")
            return
        }

        showLoading()

        RetrofitClient.getClient(token)
            .getMyBookings()
            .enqueue(object : Callback<List<Booking>> {
                override fun onResponse(
                    call: Call<List<Booking>>,
                    response: Response<List<Booking>>
                ) {
                    if (response.isSuccessful) {
                        renderBookings(response.body().orEmpty())
                    } else {
                        showEmptyState("Belum bisa memuat booking.")
                    }
                }

                override fun onFailure(call: Call<List<Booking>>, t: Throwable) {
                    showEmptyState("Koneksi gagal.")
                    Toast.makeText(this@BookingActivity, t.message, Toast.LENGTH_LONG).show()
                }
            })
    }

    private fun showLoading() {
        clearDynamicViews()
        countBadge.text = "Loading"
        content.addView(simpleText("Memuat booking...", 16, R.color.text_secondary))
    }

    private fun renderBookings(bookings: List<Booking>) {
        clearDynamicViews()
        countBadge.text = "${bookings.size} Bookings"

        if (bookings.isEmpty()) {
            showEmptyState("Belum ada booking. Pilih lapangan dan mulai jadwalkan permainan.")
            return
        }

        val upcoming = bookings.filter { it.status != "cancelled" && it.payment_status != "paid" }
        val completed = bookings.filter { it.payment_status == "paid" || it.status == "paid" }

        content.addView(sectionTitle("Upcoming"))
        upcoming.ifEmpty { bookings }.forEach { content.addView(bookingCard(it, true)) }

        if (completed.isNotEmpty()) {
            content.addView(sectionTitle("Completed"))
            completed.forEach { content.addView(bookingCard(it, false)) }
        }
    }

    private fun showEmptyState(message: String) {
        clearDynamicViews()
        countBadge.text = "0 Bookings"
        content.addView(sectionTitle("My Bookings"))
        content.addView(simpleText(message, 16, R.color.text_secondary))
    }

    private fun clearDynamicViews() {
        while (content.childCount > dynamicStartIndex) {
            content.removeViewAt(dynamicStartIndex)
        }
    }

    private fun sectionTitle(text: String): TextView {
        return simpleText(text, 20, R.color.text_primary).apply {
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(16), 0, dp(12))
        }
    }

    private fun bookingCard(booking: Booking, prominent: Boolean): MaterialCardView {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(14)
            }
            radius = dp(12).toFloat()
            cardElevation = 0f
            setCardBackgroundColor(Color.WHITE)
            strokeWidth = dp(1)
            strokeColor = ContextCompat.getColor(
                this@BookingActivity,
                if (prominent) R.color.green_dark else R.color.divider_color
            )
        }

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val courtName = booking.court?.name ?: "Court #${booking.court_id}"
        val status = "${booking.status} / ${booking.payment_status}".uppercase()

        body.addView(simpleText(courtName, 20, R.color.green_dark).apply {
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        body.addView(simpleText(booking.court?.location ?: "Padel House", 13, R.color.text_secondary))
        body.addView(simpleText("${booking.booking_date}  ${booking.start_time.take(5)} - ${booking.end_time.take(5)}", 14, R.color.text_primary))
        body.addView(simpleText("Rp ${booking.total_price}", 16, R.color.green_dark).apply {
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        body.addView(simpleText(status, 11, R.color.text_secondary))

        card.addView(body)
        return card
    }

    private fun simpleText(text: String, sp: Int, colorRes: Int): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = sp.toFloat()
            setTextColor(ContextCompat.getColor(this@BookingActivity, colorRes))
            setPadding(0, dp(4), 0, dp(4))
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
