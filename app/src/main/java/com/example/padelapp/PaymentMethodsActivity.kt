package com.example.padelapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.padelapp.api.ApiService
import com.example.padelapp.api.RetrofitClient
import com.example.padelapp.databinding.ActivityPaymentMethodsBinding
import com.example.padelapp.models.PaymentMethodRequest
import com.example.padelapp.models.PaymentMethodResponse
import com.example.padelapp.utils.SessionManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PaymentMethodsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentMethodsBinding
    private lateinit var paymentAdapter: PaymentMethodAdapter
    private lateinit var apiService: ApiService
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPaymentMethodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val token = sessionManager.getToken()

        if (token.isEmpty()) {
            Toast.makeText(
                this,
                "Silakan login terlebih dahulu",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        apiService = RetrofitClient.getClient(token)

        setupRecyclerView()
        setupActions()
        fetchPaymentMethods()
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnAddNewPayment.setOnClickListener {
            showAddPaymentMethodSheet()
        }
    }

    private fun setupRecyclerView() {
        paymentAdapter = PaymentMethodAdapter(
            list = emptyList(),
            onDeleteClick = { payment ->
                confirmDeletePaymentMethod(payment.id)
            },
            onCardClick = { payment ->
                if (!payment.is_primary) {
                    setPrimaryPaymentMethod(payment.id)
                }
            }
        )

        binding.rvPaymentMethods.apply {
            layoutManager = LinearLayoutManager(this@PaymentMethodsActivity)
            adapter = paymentAdapter
        }
    }

    private fun fetchPaymentMethods() {
        apiService.getPaymentMethods().enqueue(object : Callback<PaymentMethodResponse> {
            override fun onResponse(
                call: Call<PaymentMethodResponse>,
                response: Response<PaymentMethodResponse>
            ) {
                if (response.isSuccessful) {
                    paymentAdapter.updateData(response.body()?.data.orEmpty())
                } else {
                    showToast(parseErrorMessage(response) ?: "Gagal memuat metode pembayaran")
                }
            }

            override fun onFailure(
                call: Call<PaymentMethodResponse>,
                t: Throwable
            ) {
                showToast("Koneksi ke server gagal: ${t.message}")
            }
        })
    }

    private fun setPrimaryPaymentMethod(id: Int) {
        if (id <= 0) {
            showToast("Metode pembayaran tidak valid")
            return
        }

        apiService.setPrimary(id).enqueue(object : Callback<Void> {
            override fun onResponse(
                call: Call<Void>,
                response: Response<Void>
            ) {
                if (response.isSuccessful) {
                    showToast("Metode utama diperbarui")
                    fetchPaymentMethods()
                } else {
                    showToast(parseErrorMessage(response) ?: "Gagal mengubah metode utama")
                }
            }

            override fun onFailure(
                call: Call<Void>,
                t: Throwable
            ) {
                showToast("Gagal mengubah status: ${t.message}")
            }
        })
    }

    private fun confirmDeletePaymentMethod(id: Int) {
        if (id <= 0) {
            showToast("Metode pembayaran tidak valid")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Hapus metode pembayaran")
            .setMessage("Metode ini akan dihapus dari akun kamu.")
            .setPositiveButton("Hapus") { _, _ ->
                deletePaymentMethod(id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deletePaymentMethod(id: Int) {
        apiService.deletePaymentMethod(id).enqueue(object : Callback<Void> {
            override fun onResponse(
                call: Call<Void>,
                response: Response<Void>
            ) {
                if (response.isSuccessful) {
                    showToast("Metode pembayaran berhasil dihapus")
                    fetchPaymentMethods()
                } else {
                    showToast(parseErrorMessage(response) ?: "Gagal menghapus metode pembayaran")
                }
            }

            override fun onFailure(
                call: Call<Void>,
                t: Throwable
            ) {
                showToast("Gagal menghapus: ${t.message}")
            }
        })
    }

    private fun showAddPaymentMethodSheet() {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_add_payment_method, null)
        dialog.setContentView(view)

        val spinnerWalletType = view.findViewById<Spinner>(R.id.spinnerWalletType)
        val etAccountNumber = view.findViewById<EditText>(R.id.etAccountNumber)
        val btnSavePayment = view.findViewById<AppCompatButton>(R.id.btnSavePayment)

        val walletOptions = arrayOf("GOPAY_WALLET", "DANA_BALANCE")
        spinnerWalletType.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            walletOptions
        )

        btnSavePayment.setOnClickListener {
            val selectedType = spinnerWalletType.selectedItem.toString()
            val accountNumber = etAccountNumber.text.toString().trim()

            if (!isValidAccountNumber(accountNumber)) {
                etAccountNumber.error = "Masukkan nomor HP/akun minimal 8 digit"
                etAccountNumber.requestFocus()
                return@setOnClickListener
            }

            btnSavePayment.isEnabled = false
            btnSavePayment.text = "Saving..."

            apiService.addPaymentMethod(
                PaymentMethodRequest(
                    type = selectedType,
                    account_number = accountNumber
                )
            ).enqueue(object : Callback<Void> {
                override fun onResponse(
                    call: Call<Void>,
                    response: Response<Void>
                ) {
                    btnSavePayment.isEnabled = true
                    btnSavePayment.text = "Save Method"

                    if (response.isSuccessful) {
                        showToast("Metode pembayaran berhasil ditambahkan")
                        dialog.dismiss()
                        fetchPaymentMethods()
                    } else {
                        showToast(parseErrorMessage(response) ?: "Gagal menyimpan metode pembayaran")
                    }
                }

                override fun onFailure(
                    call: Call<Void>,
                    t: Throwable
                ) {
                    btnSavePayment.isEnabled = true
                    btnSavePayment.text = "Save Method"
                    showToast("Koneksi gagal: ${t.message}")
                }
            })
        }

        dialog.show()
    }

    private fun isValidAccountNumber(accountNumber: String): Boolean {
        return accountNumber.filter { it.isDigit() }.length >= 8
    }

    private fun showToast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun parseErrorMessage(response: Response<*>): String? {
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