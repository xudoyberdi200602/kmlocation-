package com.kmlocation.app

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.kmlocation.app.databinding.ActivityMainBinding
import com.kmlocation.app.service.LocationTrackingService
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var polyline: Polyline? = null
    private var currentMarker: Marker? = null
    private val trackPoints = mutableListOf<GeoPoint>()

    private val locationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val lat = intent.getDoubleExtra(LocationTrackingService.EXTRA_LAT, 0.0)
            val lon = intent.getDoubleExtra(LocationTrackingService.EXTRA_LON, 0.0)
            val distance = intent.getDoubleExtra(LocationTrackingService.EXTRA_DISTANCE, 0.0)
            onLocationUpdated(lat, lon, distance)
        }
    }

    private val permissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val fineGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (fineGranted) {
            toggleTracking()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid_prefs", MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue = packageName

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMap()

        binding.startStopButton.setOnClickListener {
            if (LocationTrackingService.isRunning) {
                toggleTracking()
            } else {
                requestPermissionsAndStart()
            }
        }

        binding.historyButton.setOnClickListener {
            startActivity(Intent(this, TripHistoryActivity::class.java))
        }

        updateButtonLabel()
    }

    private fun setupMap() {
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK)
        binding.mapView.setMultiTouchControls(true)
        binding.mapView.controller.setZoom(16.0)
        binding.mapView.controller.setCenter(GeoPoint(41.311081, 69.240562)) // Tashkent default

        polyline = Polyline(binding.mapView).apply {
            outlinePaint.strokeWidth = 8f
        }
        binding.mapView.overlays.add(polyline)
    }

    private fun requestPermissionsAndStart() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val allGranted = permissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            toggleTracking()
        } else {
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }

    private fun toggleTracking() {
        val serviceIntent = Intent(this, LocationTrackingService::class.java)
        if (LocationTrackingService.isRunning) {
            serviceIntent.action = LocationTrackingService.ACTION_STOP
            startService(serviceIntent)
        } else {
            trackPoints.clear()
            polyline?.setPoints(trackPoints)
            binding.mapView.invalidate()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        }
        binding.mapView.postDelayed({ updateButtonLabel() }, 300)
    }

    private fun updateButtonLabel() {
        binding.startStopButton.text = if (LocationTrackingService.isRunning) "To'xtatish" else "Boshlash"
    }

    private fun onLocationUpdated(lat: Double, lon: Double, distanceMeters: Double) {
        val point = GeoPoint(lat, lon)
        trackPoints.add(point)
        polyline?.setPoints(trackPoints)

        if (currentMarker == null) {
            currentMarker = Marker(binding.mapView)
            binding.mapView.overlays.add(currentMarker)
        }
        currentMarker?.position = point
        currentMarker?.title = "Joriy joylashuv"

        binding.mapView.controller.animateTo(point)
        binding.mapView.invalidate()

        val km = distanceMeters / 1000.0
        binding.distanceText.text = String.format("Masofa: %.2f km", km)
        updateButtonLabel()
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
        val filter = IntentFilter(LocationTrackingService.ACTION_LOCATION_UPDATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(locationReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(locationReceiver, filter)
        }
        updateButtonLabel()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
        try {
            unregisterReceiver(locationReceiver)
        } catch (e: IllegalArgumentException) {
            // receiver was not registered
        }
    }
}
