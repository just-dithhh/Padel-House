package com.example.padelapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.padelapp.adapters.CourtAdapter
import com.example.padelapp.api.RetrofitClient
import com.example.padelapp.models.CourtResponse
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SearchActivity : AppCompatActivity() {

    private lateinit var rvCourts: RecyclerView

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        rvCourts =
            findViewById(R.id.rvCourts)

        rvCourts.layoutManager =
            LinearLayoutManager(this)

        loadCourts()

        val bottomNav =
            findViewById<BottomNavigationView>(
                R.id.bottom_navigation
            )

        bottomNav.selectedItemId =
            R.id.nav_search

        bottomNav.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.nav_home -> {
                    startActivity(
                        Intent(
                            this,
                            MainActivity::class.java
                        )
                    )
                    true
                }

                R.id.nav_search -> true

                R.id.nav_bookings -> {
                    startActivity(
                        Intent(
                            this,
                            BookingActivity::class.java
                        )
                    )
                    true
                }

                R.id.nav_profile -> {
                    startActivity(
                        Intent(
                            this,
                            ProfileActivity::class.java
                        )
                    )
                    true
                }

                else -> false
            }
        }
    }

    private fun loadCourts() {

        RetrofitClient
            .getClient()
            .getCourts()
            .enqueue(
                object : Callback<CourtResponse> {

                    override fun onResponse(
                        call: Call<CourtResponse>,
                        response: Response<CourtResponse>
                    ) {

                        if (response.isSuccessful) {

                            rvCourts.adapter =
                                CourtAdapter(
                                    response.body()?.data
                                        ?: emptyList()
                                )

                        }
                    }

                    override fun onFailure(
                        call: Call<CourtResponse>,
                        t: Throwable
                    ) {

                        Toast.makeText(
                            this@SearchActivity,
                            t.message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            )
    }
}