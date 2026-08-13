package com.kmlocation.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startTime: Long = 0,
    var endTime: Long = 0,
    var distanceMeters: Double = 0.0,
    var name: String = ""
)
