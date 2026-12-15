package com.example.padelapp

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.padelapp.databinding.ItemPaymentMethodBinding
import com.example.padelapp.models.PaymentMethod

class PaymentMethodAdapter(
    private var list: List<PaymentMethod>,
    private val onDeleteClick: (PaymentMethod) -> Unit,
    private val onCardClick: (PaymentMethod) -> Unit
) : RecyclerView.Adapter<PaymentMethodAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemPaymentMethodBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPaymentMethodBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        with(holder.binding) {
            tvPaymentTitle.text = formatType(item.type)
            tvAccountNumber.text = maskAccountNumber(item.account_number)

            // Atur Visibilitas Badge PRIMARY
            if (item.is_primary) {
                badgePrimary.visibility = View.VISIBLE
            } else {
                badgePrimary.visibility = View.GONE
            }

            when (item.type) {
                "GOPAY_WALLET" -> {
                    tvLogoText.text = "Go"
                    logoContainer.setBackgroundResource(R.drawable.bg_logo_gopay)
                }

                "DANA_BALANCE" -> {
                    tvLogoText.text = "DA"
                    logoContainer.setBackgroundResource(R.drawable.bg_logo_dana)
                }

                else -> {
                    tvLogoText.text = "PM"
                    logoContainer.setBackgroundColor(Color.parseColor("#0D3B32"))
                }
            }

            // Aksi Klik Hapus
            btnDelete.setOnClickListener { onDeleteClick(item) }

            // Aksi Klik Kartu (Misal untuk mengubah jadi PRIMARY)
            root.setOnClickListener { onCardClick(item) }
        }
    }

    override fun getItemCount(): Int = list.size

    // Fungsi untuk memperbarui data list dari API secara realtime
    fun updateData(newList: List<PaymentMethod>) {
        this.list = newList
        notifyDataSetChanged()
    }

    private fun formatType(type: String): String {
        return type
            .lowercase()
            .split("_")
            .joinToString(" ") { word ->
                word.replaceFirstChar { it.uppercase() }
            }
    }

    private fun maskAccountNumber(accountNumber: String): String {
        val visibleDigits = accountNumber.filter { it.isDigit() }
        if (visibleDigits.length <= 4) {
            return accountNumber
        }

        return "**** ${visibleDigits.takeLast(4)}"
    }
}
