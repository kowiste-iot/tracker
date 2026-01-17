package com.kowiste.tracker.mqtt

import android.content.Context
import android.util.Log
import info.mqtt.android.service.Ack
import info.mqtt.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.*

class MqttClientManager(private val context: Context) {

    private var mqttClient: MqttAndroidClient? = null
    private val TAG = "MqttClientManager"

    fun connect(uri: String, clientId: String, username: String, pass: String, onConnected: () -> Unit, onError: (String) -> Unit) {
        if (mqttClient != null && mqttClient!!.isConnected) {
            onConnected()
            return
        }

        try {
            mqttClient = MqttAndroidClient(context, uri, clientId, Ack.AUTO_ACK)
            
            val options = MqttConnectOptions()
            options.userName = username
            options.password = pass.toCharArray()
            options.isAutomaticReconnect = true
            options.isCleanSession = false
            options.connectionTimeout = 10
            options.keepAliveInterval = 60
            
            if (uri.startsWith("ssl://") || uri.startsWith("tls://") || uri.startsWith("tcps://")) {
                try {
                    options.socketFactory = javax.net.ssl.SSLSocketFactory.getDefault()
                } catch (e: Exception) {
                    Log.e(TAG, "Error setting SSL Socket Factory", e)
                }
            }

            mqttClient!!.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "Connected to MQTT")
                    onConnected()
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.e(TAG, "Failed to connect", exception)
                    onError(exception?.message ?: "Unknown error")
                }
            })
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing MQTT", e)
            onError(e.message ?: "Initialization error")
        }
    }

    fun publish(topic: String, payload: String, onError: (String) -> Unit) {
        if (mqttClient == null || !mqttClient!!.isConnected) {
            // onError("Client not connected") 
            // Better: try to reconnect implicitly or logic in Service handles this.
            // For now, just log.
            Log.w(TAG, "Cannot publish, client not connected")
            return
        }

        try {
            val message = MqttMessage(payload.toByteArray())
            message.qos = 1
            mqttClient!!.publish(topic, message)
            Log.d(TAG, "Message published to $topic")
        } catch (e: Exception) {
            Log.e(TAG, "Error publishing", e)
            onError(e.message ?: "Publish error")
        }
    }

    fun disconnect() {
        try {
            mqttClient?.disconnect()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun isConnected(): Boolean {
        return mqttClient?.isConnected == true
    }
}
