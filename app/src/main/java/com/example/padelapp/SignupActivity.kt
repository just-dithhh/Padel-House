package com.example.padelapp

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.padelapp.api.RetrofitClient
import com.example.padelapp.models.LoginResponse
import com.example.padelapp.models.RegisterRequest
import com.example.padelapp.utils.SessionManager
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SignupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etEmail = findViewById<EditText>(R.id.etEmailSignup)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etPassword = findViewById<EditText>(R.id.etPasswordSignup)
        val btnSignUp = findViewById<MaterialButton>(R.id.btnSignUp)
        val tvLogIn = findViewById<TextView>(R.id.tvLogIn)

        btnSignUp.setOnClickListener {
            val name = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isEmpty()) {
                etFullName.error = "Nama lengkap wajib diisi!"
                etFullName.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                etEmail.error = "Email wajib diisi!"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (phone.isEmpty()) {
                etPhone.error = "Nomor telepon wajib diisi!"
                etPhone.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                etPassword.error = "Password wajib diisi!"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            if (password.length < 6) {
                etPassword.error = "Password minimal 6 karakter"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            btnSignUp.isEnabled = false

            RetrofitClient.getClient()
                .register(RegisterRequest(name, email, password))
                .enqueue(object : Callback<LoginResponse> {
                    override fun onResponse(
                        call: Call<LoginResponse>,
                        response: Response<LoginResponse>
                    ) {
                        btnSignUp.isEnabled = true

                        if (response.isSuccessful && response.body()?.success == true) {
                            val body = response.body()!!
                            val user = body.user

                            SessionManager(this@SignupActivity).saveLogin(
                                token = body.token ?: "",
                                userId = user?.id ?: 0,
                                name = user?.name ?: name,
                                email = user?.email ?: email,
                                role = user?.role ?: "user"
                            )

                            Toast.makeText(
                                this@SignupActivity,
                                "Akun berhasil dibuat",
                                Toast.LENGTH_SHORT
                            ).show()

                            startActivity(Intent(this@SignupActivity, MainActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(
                                this@SignupActivity,
                                "Gagal daftar. Periksa email/password.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                        btnSignUp.isEnabled = true
                        Toast.makeText(
                            this@SignupActivity,
                            "Gagal koneksi: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
        }

        tvLogIn.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
