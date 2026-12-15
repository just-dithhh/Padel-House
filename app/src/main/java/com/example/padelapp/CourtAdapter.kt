package com.example.padelapp.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.padelapp.DetailActivity
import com.example.padelapp.R
import com.example.padelapp.models.Court

class CourtAdapter(
    private val courts: List<Court>
) : RecyclerView.Adapter<CourtAdapter.ViewHolder>() {

    class ViewHolder(view: View)
        : RecyclerView.ViewHolder(view) {

        val imgCourt =
            view.findViewById<ImageView>(R.id.imgCourt)

        val txtName =
            view.findViewById<TextView>(R.id.txtName)

        val txtLocation =
            view.findViewById<TextView>(R.id.txtLocation)

        val txtPrice =
            view.findViewById<TextView>(R.id.txtPrice)

        val btnBook =
            view.findViewById<Button>(R.id.btnBook)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(
            parent.context
        ).inflate(
            R.layout.item_court,
            parent,
            false
        )

        return ViewHolder(view)
    }

    override fun getItemCount() = courts.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val court = courts[position]

        holder.txtName.text = court.name
        holder.txtLocation.text = court.location
        holder.txtPrice.text =
            "Rp ${court.price}/jam"

        Glide.with(holder.itemView.context)
            .load(court.image_url)
            .into(holder.imgCourt)

        holder.btnBook.setOnClickListener {

            val intent = Intent(
                holder.itemView.context,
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

            holder.itemView.context
                .startActivity(intent)
        }
    }


}