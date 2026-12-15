package com.example.padelapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class SuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_success)

        // Pastikan ID tombol sesuai dengan yang ada di XML
        val btnBackHome = findViewById<Button>(R.id.btn_back_to_home)

        btnBackHome.setOnClickListener {
            // Pindah ke MainActivity
            val intent = Intent(this, MainActivity::class.java)

            // Hapus tumpukan activity agar tidak bisa di-back ke halaman payment
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}