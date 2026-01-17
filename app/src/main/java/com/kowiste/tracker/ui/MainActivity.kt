package com.kowiste.tracker.ui

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.kowiste.tracker.databinding.ActivityMainBinding
import com.kowiste.tracker.service.TrackerService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isRunning = false

    private val logReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val message = intent?.getStringExtra("log")
            if (message != null) {
                appendLog(message)
                if (message == "Service Started") updateStatus(true)
                if (message == "Stopping Service...") updateStatus(false)
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            startServiceAction()
        } else {
            Toast.makeText(this, "Permissions are required to run the tracker", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        binding.tvConsole.movementMethod = ScrollingMovementMethod()

        binding.btnStart.setOnClickListener {
            checkPermissionsAndStart()
        }

        binding.btnStop.setOnClickListener {
            stopServiceAction()
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        
        // Register receiver for logs (Note: RECEIVER_EXPORTED or NOT_EXPORTED flag might be needed on new Androids if receiver is dynamic and targetting SDK 34)
        // With local broadcast or explicit intent, it can be safe. 
        // TrackerService sends explicit intent? No, simple sendBroadcast.
        // We should use Context.RECEIVER_NOT_EXPORTED for security on API 33+
        val filter = IntentFilter(TrackerService.BROADCAST_LOG)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
             if (Build.VERSION.SDK_INT >= 33) {
                 registerReceiver(logReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
             } else {
                 registerReceiver(logReceiver, filter)
             }
        } else {
             registerReceiver(logReceiver, filter)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(logReceiver)
    }

    private fun checkPermissionsAndStart() {
        val permissions = mutableListOf<String>()
        
        // Location
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
             permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        // Notification (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
             if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                 permissions.add(Manifest.permission.POST_NOTIFICATIONS)
             }
        }
        
        if (permissions.isNotEmpty()) {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        } else {
            startServiceAction()
        }
    }

    private fun startServiceAction() {
        val intent = Intent(this, TrackerService::class.java)
        intent.action = TrackerService.ACTION_START
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        updateStatus(true)
    }

    private fun stopServiceAction() {
        val intent = Intent(this, TrackerService::class.java)
        intent.action = TrackerService.ACTION_STOP
        startService(intent) // Deliver the stop intent
        updateStatus(false)
    }

    private fun updateStatus(running: Boolean) {
        isRunning = running
        binding.btnStart.isEnabled = !running
        binding.btnStop.isEnabled = running
        binding.tvStatus.text = if (running) getString(com.kowiste.tracker.R.string.status_running) else getString(com.kowiste.tracker.R.string.status_stopped)
    }

    private fun appendLog(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val text = "$time: $msg\n${binding.tvConsole.text}"
        binding.tvConsole.text = text
    }
}
