package com.kowiste.tracker.utils

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("TrackerPrefs", Context.MODE_PRIVATE)

    var mqttUri: String
        get() = prefs.getString("mqtt_uri", "tcp://mqtt.example.com:1883") ?: "tcp://mqtt.example.com:1883"
        set(value) = prefs.edit().putString("mqtt_uri", value).apply()

    var clientId: String
        get() = prefs.getString("client_id", "android_tracker") ?: "android_tracker"
        set(value) = prefs.edit().putString("client_id", value).apply()

    var username: String
        get() = prefs.getString("username", "") ?: ""
        set(value) = prefs.edit().putString("username", value).apply()

    var password: String
        get() = prefs.getString("password", "") ?: ""
        set(value) = prefs.edit().putString("password", value).apply()

    var topic: String
        get() = prefs.getString("topic", "devices/DEVICE_ID/data") ?: "devices/DEVICE_ID/data"
        set(value) = prefs.edit().putString("topic", value).apply()

    var tenant: String
        get() = prefs.getString("tenant", "test") ?: "test"
        set(value) = prefs.edit().putString("tenant", value).apply()

    var branch: String
        get() = prefs.getString("branch", "default") ?: "default"
        set(value) = prefs.edit().putString("branch", value).apply()

    var intervalSeconds: Int
        get() = prefs.getInt("interval", 10)
        set(value) = prefs.edit().putInt("interval", value).apply()
}
