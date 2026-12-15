package com.example.padelapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MembershipActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_membership_details)

        // Logika tombol back
        // Gunakan ImageView standar Android
        val btnBack = findViewById<android.widget.ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }
        }
    }

