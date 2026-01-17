package com.kowiste.tracker.data

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.util.Log

class SensorHelper(private val context: Context) : SensorEventListener, LocationListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    // Current Values
    var currentGps: String? = null
    var currentGx: String? = null
    var currentGy: String? = null
    var currentGz: String? = null
    var currentGyro: String? = null
    var currentAccel: String? = null
    var currentMag: String? = null

    @SuppressLint("MissingPermission") // Checked in Service/Activity
    fun startListening() {
        // Sensors
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val mag = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        accel?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        gyro?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        mag?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }

        // Location
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 5f, this)
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000L, 5f, this)
            }
        } catch (e: Exception) {
            Log.e("SensorHelper", "Error requesting location updates", e)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
        locationManager.removeUpdates(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                // Not splitting axes separately in requirement (gx,gy,gz usually gyro or accel components)
                // App requirement: gx, gy, gz, gyro, accel, mag
                // Assuming gx, gy, gz, gyro refer to GYROSCOPE? OR gx/gy/gz are ACCEL vector?
                // Usually:
                // Accel: x, y, z
                // Gyro: x, y, z
                
                // Based on "gx": "0.8", "gy": "0.9", "gz": "1.0", "gyro": "1.1", "accel": "1.2"
                // It looks like gx, gy, gz are components, and gyro/accel are magnitudes.
                // Or gx, gy, gz are Gyro X, Y, Z. And "gyro" is magnitude.
                
                // Let's assume Accel provides "accel" magnitude and maybe raw components if needed, 
                // but usually gx/gy/gz implies Gyroscope.
                // However, user example: "accel": "1.2".
                
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val magnitude = Math.sqrt((x*x + y*y + z*z).toDouble()).toFloat()
                currentAccel = String.format("%.2f", magnitude)
            }
            Sensor.TYPE_GYROSCOPE -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val magnitude = Math.sqrt((x*x + y*y + z*z).toDouble()).toFloat()
                
                currentGx = String.format("%.2f", x)
                currentGy = String.format("%.2f", y)
                currentGz = String.format("%.2f", z)
                currentGyro = String.format("%.2f", magnitude)
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val magnitude = Math.sqrt((x*x + y*y + z*z).toDouble()).toFloat()
                currentMag = String.format("%.2f", magnitude)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onLocationChanged(location: Location) {
        currentGps = String.format("%.4f,%.4f", location.latitude, location.longitude)
    }
    
    // Abstract interface methods
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
}
