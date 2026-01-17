package com.kowiste.tracker.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.gson.Gson
import com.kowiste.tracker.R
import com.kowiste.tracker.data.SensorData
import com.kowiste.tracker.data.SensorHelper
import com.kowiste.tracker.data.TrackerPayload
import com.kowiste.tracker.mqtt.MqttClientManager
import com.kowiste.tracker.ui.MainActivity
import com.kowiste.tracker.utils.PrefsManager
import kotlinx.coroutines.*
import java.util.UUID

class TrackerService : Service() {

    private val CHANNEL_ID = "TrackerChannel"
    private val TAG = "TrackerService"
    private var wakeLock: PowerManager.WakeLock? = null
    
    private lateinit var sensorHelper: SensorHelper
    private lateinit var mqttManager: MqttClientManager
    private lateinit var prefsManager: PrefsManager
    
    private var job: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var isRunning = false

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val BROADCAST_LOG = "com.kowiste.tracker.LOG"
    }

    override fun onCreate() {
        super.onCreate()
        sensorHelper = SensorHelper(this)
        mqttManager = MqttClientManager(this)
        prefsManager = PrefsManager(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopService()
            return START_NOT_STICKY
        }

        if (!isRunning) {
            startForegroundService()
            startTracking()
        }
        
        return START_STICKY
    }

    private fun startTracking() {
        isRunning = true
        broadcastLog("Service Started")
        
        // Wakelock
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Tracker:WakeLock")
        wakeLock?.acquire(24*60*60*1000L /* 24 hours */) 

        // Start Sensors
        sensorHelper.startListening()
        broadcastLog("Sensors Started")

        // Connect MQTT
        broadcastLog("Connecting to MQTT: ${prefsManager.mqttUri}")
        mqttManager.connect(
            prefsManager.mqttUri,
            prefsManager.clientId,
            prefsManager.username,
            prefsManager.password,
            onConnected = {
                broadcastLog("MQTT Connected")
            },
            onError = {
                broadcastLog("MQTT Connection Error: $it")
            }
        )

        // Loop
        job = serviceScope.launch {
            while (isActive) {
                sendData()
                delay(prefsManager.intervalSeconds * 1000L)
            }
        }
    }

    private fun sendData() {
        val payloadData = SensorData(
            gps = sensorHelper.currentGps,
            gx = sensorHelper.currentGx,
            gy = sensorHelper.currentGy,
            gz = sensorHelper.currentGz,
            gyro = sensorHelper.currentGyro,
            accel = sensorHelper.currentAccel,
            mag = sensorHelper.currentMag
        )

        val payload = TrackerPayload(
            id = UUID.randomUUID().toString(),
            tenant = prefsManager.tenant,
            branch = prefsManager.branch,
            data = payloadData
        )

        val json = Gson().toJson(payload)
        
        val topic = prefsManager.topic.replace("DEVICE_ID", prefsManager.clientId) // Dynamic topic?
        // Actually user said topic is like devices/UUID/data. 
        // We will just use the configured topic from prefs. 
        // If user wants dynamic ID in topic, they can config it. 
        // But let's assume PrefsManager.topic IS the full topic.

        broadcastLog("Sending data to ${prefsManager.topic}...")
        
        if (mqttManager.isConnected()) {
            mqttManager.publish(prefsManager.topic, json) { error ->
                broadcastLog("Publish Error: $error")
            }
        } else {
             broadcastLog("MQTT disconnected, skipping publish.")
             // Optional: Try reconnect?
             // mqttManager.connect(...)
        }
    }

    private fun stopService() {
        isRunning = false
        broadcastLog("Stopping Service...")
        try {
            job?.cancel()
            sensorHelper.stopListening()
            mqttManager.disconnect()
            wakeLock?.let {
                if (it.isHeld) it.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        stopForeground(true)
        stopSelf()
    }

    private fun startForegroundService() {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Tracker Running")
            .setContentText("Collecting and sending sensor data...")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Standard icon
            .setContentIntent(pendingIntent)
            .build()
        
        // For Android 14+ need to specify type in manifest AND here if possible, 
        // startForeground(id, notif, type) is new API.
        // But for compatibility we use standard. (Manifest has type).
        
        startForeground(1, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Tracker Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }
    
    private fun broadcastLog(message: String) {
        Log.i(TAG, message)
        val intent = Intent(BROADCAST_LOG)
        intent.putExtra("log", message)
        sendBroadcast(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopService()
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }
}
