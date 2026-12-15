package com.example.padelapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        val prefs =
            getSharedPreferences(
                "PADEL_APP",
                MODE_PRIVATE
            )

        val token =
            prefs.getString(
                "TOKEN",
                null
            )

        if (token.isNullOrEmpty()) {

            startActivity(
                Intent(
                    this,
                    LoginActivity::class.java
                )
            )

        } else {

            startActivity(
                Intent(
                    this,
                    MainActivity::class.java
                )
            )
        }

        finish()
    }
}