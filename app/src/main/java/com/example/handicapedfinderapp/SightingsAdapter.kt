package com.example.handicapedfinderapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Data Model
class SightingsAdapter(private val sightings: List<Sighting>, private val onItemClick: (Sighting) -> Unit) : RecyclerView.Adapter<SightingsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvSightingName)
        val tvLocation: TextView = view.findViewById(R.id.tvSightingLocation)
        val tvTime: TextView = view.findViewById(R.id.tvSightingTime)
        val tvStatus: TextView = view.findViewById(R.id.tvSightingStatus) 
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sighting, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = sightings[position]
        holder.tvName.text = "Reporter: ${item.reporterName}"
        holder.tvLocation.text = item.location
        holder.tvTime.text = item.timestamp
        holder.tvStatus.text = "Status: ${item.status}"

        val colorCode = when (item.status) {
            "PENDING" -> "#FFC107"
            "APPROVED" -> "#4CAF50"
            "REJECTED" -> "#F44336"
            else -> "#9E9E9E"
        }
        // Parsing color might fail if colorCode is invalid or Context issue, but safe here with Hex
        try {
            holder.tvStatus.background?.setTint(android.graphics.Color.parseColor(colorCode))
        } catch (e: Exception) { }
        
        holder.itemView.setOnClickListener { 
            onItemClick(item)
        }
    }

    override fun getItemCount() = sightings.size
}
