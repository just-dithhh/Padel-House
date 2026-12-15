package com.example.padelapp.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.padelapp.DetailActivity
import com.example.padelapp.R
import com.example.padelapp.models.Court

class MainCourtAdapter(
    private var courts: List<Court>
) : RecyclerView.Adapter<MainCourtAdapter.ViewHolder>() {

    class ViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val image: ImageView =
            view.findViewById(R.id.img_main_court)

        val name: TextView =
            view.findViewById(R.id.tv_main_court_name)

        val location: TextView =
            view.findViewById(R.id.tv_main_court_location)

        val status: TextView =
            view.findViewById(R.id.tv_main_court_status)

        val price: TextView =
            view.findViewById(R.id.tv_main_court_price)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view =
            LayoutInflater
                .from(parent.context)
                .inflate(
                    R.layout.item_main_court,
                    parent,
                    false
                )

        return ViewHolder(view)
    }

    override fun getItemCount(): Int =
        courts.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val court =
            courts[position]

        holder.name.text =
            court.name

        holder.location.text =
            court.location

        holder.status.text =
            court.status.uppercase()

        holder.price.text =
            "Rp ${formatPrice(court.price)}/hr"

        Glide.with(holder.itemView.context)
            .load(court.image_url)
            .placeholder(R.drawable.img_lapangan)
            .error(R.drawable.img_lapangan)
            .into(holder.image)

        holder.itemView.setOnClickListener {
            val context =
                holder.itemView.context

            val intent =
                Intent(
                    context,
                    DetailActivity::class.java
                )

            intent.putExtra(
                "COURT_ID",
                court.id
            )

            intent.putExtra(
                "COURT_NAME",
                court.name
            )

            intent.putExtra(
                "COURT_LOCATION",
                court.location
            )

            intent.putExtra(
                "COURT_PRICE",
                court.price
            )

            context.startActivity(intent)
        }
    }

    fun submitList(
        newCourts: List<Court>
    ) {
        courts =
            newCourts

        notifyDataSetChanged()
    }

    private fun formatPrice(
        price: Int
    ): String {
        return if (price >= 1000) {
            "${price / 1000}K"
        } else {
            price.toString()
        }
    }
}
