package com.kowiste.tracker.data

import com.google.gson.annotations.SerializedName

data class TrackerPayload(
    @SerializedName("id") val id: String,
    @SerializedName("tenant") val tenant: String,
    @SerializedName("branch") val branch: String,
    @SerializedName("data") val data: SensorData
)

data class SensorData(
    @SerializedName("gps") val gps: String?, // "lat,lon"
    @SerializedName("gx") val gx: String?,
    @SerializedName("gy") val gy: String?,
    @SerializedName("gz") val gz: String?,
    @SerializedName("gyro") val gyro: String?, // Magnitude
    @SerializedName("accel") val accel: String?, // Magnitude
    @SerializedName("mag") val mag: String? // Magnitude
    // Add more if needed
)
