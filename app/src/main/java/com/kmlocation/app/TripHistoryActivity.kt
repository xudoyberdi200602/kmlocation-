package com.kmlocation.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.kmlocation.app.adapter.TripAdapter
import com.kmlocation.app.data.AppDatabase
import com.kmlocation.app.databinding.ActivityTripHistoryBinding

class TripHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTripHistoryBinding
    private lateinit var adapter: TripAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTripHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = getString(R.string.trip_history)

        adapter = TripAdapter(emptyList()) { trip ->
            val intent = Intent(this, TripDetailActivity::class.java)
            intent.putExtra("trip_id", trip.id)
            startActivity(intent)
        }

        binding.tripsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.tripsRecyclerView.adapter = adapter

        val db = AppDatabase.getDatabase(applicationContext)
        db.tripDao().getAllTrips().observe(this) { trips ->
            adapter.updateData(trips)
            binding.emptyText.visibility = if (trips.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
}
