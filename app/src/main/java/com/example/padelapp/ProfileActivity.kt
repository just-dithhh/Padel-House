package com.example.padelapp

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.example.padelapp.utils.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val session = SessionManager(this)

        val tvUserName =
            findViewById<TextView>(R.id.tvUserName)

        val tvUserEmail =
            findViewById<TextView>(R.id.tvUserEmail)

        val btnLogout =
            findViewById<AppCompatButton>(R.id.btnLogout)

        tvUserName.text = session.getName().ifEmpty { "Guest" }
        tvUserEmail.text = session.getEmail().ifEmpty { "-" }

        // Bottom Navigation
        val bottomNav =
            findViewById<BottomNavigationView>(
                R.id.bottom_navigation
            )

        bottomNav.selectedItemId =
            R.id.nav_profile

        bottomNav.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                    startActivity(
                        Intent(
                            this,
                            MainActivity::class.java
                        )
                    )
                    true
                }

                R.id.nav_search -> {
                    startActivity(
                        Intent(
                            this,
                            SearchActivity::class.java
                        )
                    )
                    true
                }

                R.id.nav_bookings -> {
                    startActivity(
                        Intent(
                            this,
                            BookingActivity::class.java
                        )
                    )
                    true
                }

                R.id.nav_profile -> true

                else -> false
            }
        }

        // DEKLARASI MENU-MENU
        val menuMembership =
            findViewById<LinearLayout>(
                R.id.menuMembership
            )

        val menuNotifications =
            findViewById<LinearLayout>(
                R.id.menuNotifications
            )

        val menuHelp =
            findViewById<LinearLayout>(
                R.id.menuHelp
            )

        val menuBookings =
            findViewById<LinearLayout>(
                R.id.menuBookings
            )

        // 🔴 TAMBAHKAN INI: Inisialisasi Menu Payment Methods
        val menuPayments =
            findViewById<LinearLayout>(
                R.id.menuPayments
            )

        // SET ACTION CLICK MENU
        menuMembership.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    MembershipActivity::class.java
                )
            )
        }

        menuNotifications.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    NotificationActivity::class.java
                )
            )
        }

        menuHelp.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    HelpSupportActivity::class.java
                )
            )
        }

        menuBookings.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    BookingActivity::class.java
                )
            )
        }

        // 🔴 TAMBAHKAN INI: Klik untuk pindah ke halaman Payment Methods
        menuPayments.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    PaymentMethodsActivity::class.java
                )
            )
        }

        // LOGOUT
        btnLogout.setOnClickListener {

            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Yakin ingin logout?")
                .setPositiveButton("Ya") { _, _ ->

                    session.logout()

                    startActivity(
                        Intent(
                            this,
                            LoginActivity::class.java
                        )
                    )

                    finishAffinity()
                }
                .setNegativeButton(
                    "Batal",
                    null
                )
                .show()
        }
    }
}