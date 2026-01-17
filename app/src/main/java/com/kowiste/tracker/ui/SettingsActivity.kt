package com.kowiste.tracker.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kowiste.tracker.databinding.ActivitySettingsBinding
import com.kowiste.tracker.utils.PrefsManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefsManager: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        prefsManager = PrefsManager(this)
        
        loadSettings()
        
        binding.btnSave.setOnClickListener {
            saveSettings()
        }
    }

    private fun loadSettings() {
        binding.etMqttUri.setText(prefsManager.mqttUri)
        binding.etClientId.setText(prefsManager.clientId)
        binding.etUsername.setText(prefsManager.username)
        binding.etPassword.setText(prefsManager.password)
        binding.etTopic.setText(prefsManager.topic)
        
        binding.etTenant.setText(prefsManager.tenant)
        binding.etBranch.setText(prefsManager.branch)
        binding.etInterval.setText(prefsManager.intervalSeconds.toString())
    }

    private fun saveSettings() {
        prefsManager.mqttUri = binding.etMqttUri.text.toString()
        prefsManager.clientId = binding.etClientId.text.toString()
        prefsManager.username = binding.etUsername.text.toString()
        prefsManager.password = binding.etPassword.text.toString()
        prefsManager.topic = binding.etTopic.text.toString()
        
        prefsManager.tenant = binding.etTenant.text.toString()
        prefsManager.branch = binding.etBranch.text.toString()
        
        val interval = binding.etInterval.text.toString().toIntOrNull() ?: 10
        prefsManager.intervalSeconds = interval
        
        Toast.makeText(this, "Settings Saved", Toast.LENGTH_SHORT).show()
        finish()
    }
}
