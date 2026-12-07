package com.example.shortsblocker

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.materialswitch.MaterialSwitch

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var enableServiceBtn: Button
    private lateinit var blockingSwitch: MaterialSwitch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        enableServiceBtn = findViewById(R.id.enableServiceBtn)
        blockingSwitch = findViewById(R.id.blockingSwitch)

        val prefs = getSharedPreferences("blocker_prefs", Context.MODE_PRIVATE)
        blockingSwitch.isChecked = prefs.getBoolean("is_enabled", true)

        blockingSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("is_enabled", isChecked).apply()
        }

        enableServiceBtn.setOnClickListener {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        updateServiceStatus()
    }

    private fun updateServiceStatus() {
        val isActive = isAccessibilityServiceEnabled()
        if (isActive) {
            statusText.text = "Сервис активен"
            statusText.setTextColor(getColor(android.R.color.holo_green_dark))
            enableServiceBtn.text = "Настройки спец. возможностей"
        } else {
            statusText.text = "Сервис выключен (требуется разрешение)"
            statusText.setTextColor(getColor(android.R.color.holo_red_dark))
            enableServiceBtn.text = "Включить сервис"
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponent = ComponentName(this, ShortsBlockerService::class.java)
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val component = ComponentName.unflattenFromString(splitter.next())
            if (component == expectedComponent) return true
        }
        return false
    }
}
