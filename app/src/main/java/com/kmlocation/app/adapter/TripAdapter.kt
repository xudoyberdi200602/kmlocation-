package com.kmlocation.app.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kmlocation.app.data.Trip
import com.kmlocation.app.databinding.ItemTripBinding
import java.text.SimpleDateFormat
import java.util.*

class TripAdapter(
    private var trips: List<Trip>,
    private val onClick: (Trip) -> Unit
) : RecyclerView.Adapter<TripAdapter.TripViewHolder>() {

    inner class TripViewHolder(val binding: ItemTripBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TripViewHolder {
        val binding = ItemTripBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TripViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TripViewHolder, position: Int) {
        val trip = trips[position]
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        holder.binding.tripDate.text = sdf.format(Date(trip.startTime))

        val km = trip.distanceMeters / 1000.0
        val durationMin = if (trip.endTime > trip.startTime) {
            (trip.endTime - trip.startTime) / 60000
        } else 0
        holder.binding.tripDistance.text = String.format("%.2f km  •  %d daq", km, durationMin)

        holder.itemView.setOnClickListener { onClick(trip) }
    }

    override fun getItemCount(): Int = trips.size

    fun updateData(newTrips: List<Trip>) {
        trips = newTrips
        notifyDataSetChanged()
    }
}
