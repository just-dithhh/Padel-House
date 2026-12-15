package com.example.padelapp

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MembershipDetailsActivity : AppCompatActivity() {

    // Simpan referensi timer di level class agar tidak gampang di-clear oleh sistem
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_membership_details)

        val txtActiveSession = findViewById<TextView>(R.id.txtActiveSession)

        // 3 minggu dihitung dalam milidetik (Long) -> 1.814.400.000 ms
        val totalTimeInMs: Long = 21L * 24L * 3600L * 1000L

        // Inisialisasi timer ke dalam variabel
        countDownTimer = object : CountDownTimer(totalTimeInMs, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val hours = (millisUntilFinished / 3600000)
                val minutes = (millisUntilFinished % 3600000) / 60000
                val seconds = (millisUntilFinished % 60000) / 1000

                // Menggunakan %03d karena total jamnya ratusan (504 jam), agar formatnya rapih
                val timeString = String.format(Locale.getDefault(), "%03d:%02d:%02d", hours, minutes, seconds)
                txtActiveSession.text = "● Active Session: $timeString"
            }

            override fun onFinish() {
                txtActiveSession.text = "● Session Ended"
            }
        }

        // PENTING: Panggil fungsi start() di sini untuk menjalankan timernya
        countDownTimer?.start()
    }

    // Tips Tambahan: Hentikan timer jika Activity dihancurkan agar tidak terjadi memory leak
    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}