package com.kmlocation.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.kmlocation.app.data.AppDatabase
import com.kmlocation.app.databinding.ActivityTripDetailBinding
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.*

class TripDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTripDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid_prefs", MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue = packageName

        super.onCreate(savedInstanceState)
        binding = ActivityTripDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = getString(R.string.trip_detail)

        binding.detailMapView.setTileSource(TileSourceFactory.MAPNIK)
        binding.detailMapView.setMultiTouchControls(true)

        val tripId = intent.getLongExtra("trip_id", -1)
        if (tripId <= 0) {
            finish()
            return
        }

        loadTrip(tripId)
    }

    private fun loadTrip(tripId: Long) {
        val db = AppDatabase.getDatabase(applicationContext)
        lifecycleScope.launch {
            val trip = db.tripDao().getTripById(tripId) ?: return@launch
            val points = db.tripDao().getPointsForTrip(tripId)

            if (points.isNotEmpty()) {
                val geoPoints = points.map { GeoPoint(it.lat, it.lon) }
                val polyline = Polyline(binding.detailMapView).apply {
                    outlinePaint.strokeWidth = 8f
                    setPoints(geoPoints)
                }
                binding.detailMapView.overlays.add(polyline)

                val startMarker = Marker(binding.detailMapView).apply {
                    position = geoPoints.first()
                    title = "Boshlanish"
                }
                val endMarker = Marker(binding.detailMapView).apply {
                    position = geoPoints.last()
                    title = "Tugash"
                }
                binding.detailMapView.overlays.add(startMarker)
                binding.detailMapView.overlays.add(endMarker)

                binding.detailMapView.controller.setZoom(15.0)
                binding.detailMapView.controller.setCenter(geoPoints[geoPoints.size / 2])
                binding.detailMapView.invalidate()
            }

            val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            val km = trip.distanceMeters / 1000.0
            val durationMin = if (trip.endTime > trip.startTime) (trip.endTime - trip.startTime) / 60000 else 0
            binding.detailInfoText.text = String.format(
                "Sana: %s\nMasofa: %.2f km\nDavomiyligi: %d daqiqa\nNuqtalar soni: %d",
                sdf.format(Date(trip.startTime)), km, durationMin, points.size
            )
        }
    }

    override fun onResume() {
        super.onResume()
        binding.detailMapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.detailMapView.onPause()
    }
}
