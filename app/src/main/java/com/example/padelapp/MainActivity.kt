package com.example.padelapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.padelapp.adapters.MainCourtAdapter
import com.example.padelapp.api.RetrofitClient
import com.example.padelapp.models.Court
import com.example.padelapp.models.CourtResponse
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var topRatedAdapter: MainCourtAdapter
    private lateinit var nearbyAdapter: MainCourtAdapter
    private lateinit var tvCourtsStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Status bar transparan
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )

        // --- 1. INISIALISASI SEMUA VIEW ---
        val btnBookCourt = findViewById<CardView>(R.id.btn_book_court)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        val tvUserName =
            findViewById<TextView>(R.id.tvUserName)
        val rvTopRatedCourts =
            findViewById<RecyclerView>(R.id.rv_top_rated_courts)
        val rvNearbyCourts =
            findViewById<RecyclerView>(R.id.rv_nearby_courts)
        tvCourtsStatus =
            findViewById(R.id.tv_courts_status)

        topRatedAdapter =
            MainCourtAdapter(emptyList())

        nearbyAdapter =
            MainCourtAdapter(emptyList())

        rvTopRatedCourts.layoutManager =
            LinearLayoutManager(this)

        rvTopRatedCourts.adapter =
            topRatedAdapter

        rvNearbyCourts.layoutManager =
            LinearLayoutManager(this)

        rvNearbyCourts.adapter =
            nearbyAdapter

        val prefs =
            getSharedPreferences(
                "PADEL_APP",
                MODE_PRIVATE
            )

        tvUserName.text =
            prefs.getString(
                "USER_NAME",
                "Guest"
            )

        // --- 2. LOGIKA NAVIGASI MENU BAWAH (NAVBAR) ---
        // Pindahkan keluar agar aktif sejak aplikasi dibuka
        bottomNav.selectedItemId =
            R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Sudah di Home, tidak perlu pindah
                    true
                }
                R.id.nav_search -> {
                    startActivity(Intent(this, SearchActivity::class.java))
                    true
                }
                R.id.nav_bookings -> { // TOMBOL NOMOR 3
                    val intent = Intent(this, BookingActivity::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_profile -> { // TAMBAHKAN INI
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }

        // --- 3. LOGIKA KLIK TOMBOL & GAMBAR ---

        btnBookCourt.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        loadCourts()
    }

    private fun loadCourts() {
        tvCourtsStatus.visibility =
            View.VISIBLE

        tvCourtsStatus.text =
            "Loading courts..."

        RetrofitClient
            .getClient()
            .getCourts()
            .enqueue(
                object : Callback<CourtResponse> {

                    override fun onResponse(
                        call: Call<CourtResponse>,
                        response: Response<CourtResponse>
                    ) {

                        if (
                            response.isSuccessful &&
                            response.body()?.success == true
                        ) {
                            val courts =
                                response.body()?.data.orEmpty()

                            showCourts(courts)
                        } else {
                            showCourtsError(
                                "Gagal mengambil data court"
                            )
                        }
                    }

                    override fun onFailure(
                        call: Call<CourtResponse>,
                        t: Throwable
                    ) {
                        showCourtsError(
                            t.message
                                ?: "Tidak bisa terhubung ke API"
                        )
                    }
                }
            )
    }

    private fun showCourts(
        courts: List<Court>
    ) {
        if (courts.isEmpty()) {
            tvCourtsStatus.visibility =
                View.VISIBLE

            tvCourtsStatus.text =
                "Belum ada data court"

            topRatedAdapter.submitList(emptyList())
            nearbyAdapter.submitList(emptyList())
            return
        }

        tvCourtsStatus.visibility =
            View.GONE

        topRatedAdapter.submitList(
            courts.take(3)
        )

        nearbyAdapter.submitList(
            courts.drop(3).ifEmpty {
                courts
            }
        )
    }

    private fun showCourtsError(
        message: String
    ) {
        tvCourtsStatus.visibility =
            View.VISIBLE

        tvCourtsStatus.text =
            message

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

}
