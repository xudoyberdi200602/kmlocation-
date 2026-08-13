package com.kmlocation.app.service

import android.app.*
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.*
import com.kmlocation.app.MainActivity
import com.kmlocation.app.R
import com.kmlocation.app.data.AppDatabase
import com.kmlocation.app.data.LocationPoint
import com.kmlocation.app.data.Trip
import kotlinx.coroutines.launch

class LocationTrackingService : LifecycleService() {

    companion object {
        const val ACTION_LOCATION_UPDATE = "com.kmlocation.app.LOCATION_UPDATE"
        const val ACTION_STOP = "com.kmlocation.app.STOP_TRACKING"
        const val EXTRA_LAT = "extra_lat"
        const val EXTRA_LON = "extra_lon"
        const val EXTRA_DISTANCE = "extra_distance"
        const val EXTRA_TRIP_ID = "extra_trip_id"

        const val NOTIFICATION_CHANNEL_ID = "km_location_channel"
        const val NOTIFICATION_ID = 1001

        var isRunning = false
            private set
    }

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private lateinit var db: AppDatabase

    private var currentTripId: Long = -1
    private var lastLocation: Location? = null
    private var totalDistanceMeters: Double = 0.0

    override fun onCreate() {
        super.onCreate()
        db = AppDatabase.getDatabase(applicationContext)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                onNewLocation(location)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        if (intent?.action == ACTION_STOP) {
            stopTracking()
            return START_NOT_STICKY
        }

        if (!isRunning) {
            startTracking()
        }
        return START_STICKY
    }

    private fun startTracking() {
        isRunning = true
        totalDistanceMeters = 0.0
        lastLocation = null

        startForeground(NOTIFICATION_ID, buildNotification("Kuzatuv boshlandi", 0.0))

        lifecycleScope.launch {
            val trip = Trip(startTime = System.currentTimeMillis())
            currentTripId = db.tripDao().insertTrip(trip)
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 4000L)
            .setMinUpdateIntervalMillis(2000L)
            .setMinUpdateDistanceMeters(3f)
            .build()

        try {
            fusedLocationClient.requestLocationUpdates(
                request,
                locationCallback,
                mainLooper
            )
        } catch (e: SecurityException) {
            stopTracking()
        }
    }

    private fun onNewLocation(location: Location) {
        lastLocation?.let { prev ->
            totalDistanceMeters += prev.distanceTo(location)
        }
        lastLocation = location

        val tripIdSnapshot = currentTripId
        lifecycleScope.launch {
            if (tripIdSnapshot > 0) {
                db.tripDao().insertPoint(
                    LocationPoint(
                        tripId = tripIdSnapshot,
                        lat = location.latitude,
                        lon = location.longitude,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }

        updateNotification(totalDistanceMeters)

        val broadcastIntent = Intent(ACTION_LOCATION_UPDATE).apply {
            putExtra(EXTRA_LAT, location.latitude)
            putExtra(EXTRA_LON, location.longitude)
            putExtra(EXTRA_DISTANCE, totalDistanceMeters)
            putExtra(EXTRA_TRIP_ID, currentTripId)
            setPackage(packageName)
        }
        sendBroadcast(broadcastIntent)
    }

    private fun stopTracking() {
        isRunning = false
        fusedLocationClient.removeLocationUpdates(locationCallback)

        val tripIdSnapshot = currentTripId
        val distanceSnapshot = totalDistanceMeters
        lifecycleScope.launch {
            if (tripIdSnapshot > 0) {
                val trip = db.tripDao().getTripById(tripIdSnapshot)
                trip?.let {
                    it.endTime = System.currentTimeMillis()
                    it.distanceMeters = distanceSnapshot
                    db.tripDao().updateTrip(it)
                }
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
        currentTripId = -1
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Joylashuv kuzatuvi",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Joriy trayektoriya kuzatuvi bildirishnomasi"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String, distanceMeters: Double): Notification {
        val contentIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val km = distanceMeters / 1000.0
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("KmLocation kuzatmoqda")
            .setContentText(String.format("Masofa: %.2f km", km))
            .setSmallIcon(R.drawable.ic_location)
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(distanceMeters: Double) {
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, buildNotification("", distanceMeters))
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }
}
