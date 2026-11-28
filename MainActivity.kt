package com.family.smsforwarder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private val SMS_PERMISSION_REQUEST_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = Prefs(this)

        val btnAgree = findViewById<Button>(R.id.btnAgree)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnBattery = findViewById<Button>(R.id.btnBattery)
        val etBotToken = findViewById<EditText>(R.id.etBotToken)
        val etChatId = findViewById<EditText>(R.id.etChatId)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        // Pre-fill with saved or default Token & Chat ID
        etBotToken.setText(prefs.botToken ?: Prefs.DEFAULT_BOT_TOKEN)
        etChatId.setText(prefs.chatId ?: Prefs.DEFAULT_CHAT_ID)
        updateStatus(tvStatus)

        if (prefs.hasAgreedToConsent && hasSmsPermission()) {
            btnAgree.text = "Permission di hui hai ✓"
            btnAgree.isEnabled = false
        }

        // Step 1: explicit consent, THEN the system permission dialog.
        btnAgree.setOnClickListener {
            prefs.hasAgreedToConsent = true
            prefs.botToken = etBotToken.text.toString().trim().ifEmpty { Prefs.DEFAULT_BOT_TOKEN }
            prefs.chatId = etChatId.text.toString().trim().ifEmpty { Prefs.DEFAULT_CHAT_ID }
            ensureNotificationPermission()
            requestSmsPermission()
        }

        // Step 2: OK & Save with pre-filled details.
        btnSave.setOnClickListener {
            val token = etBotToken.text.toString().trim()
            val chatId = etChatId.text.toString().trim()

            if (token.isEmpty() || chatId.isEmpty()) {
                Toast.makeText(this, "Bot token aur Chat ID dono bharein", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.hasAgreedToConsent = true
            prefs.botToken = token
            prefs.chatId = chatId

            if (!hasSmsPermission()) {
                ensureNotificationPermission()
                requestSmsPermission()
                Toast.makeText(this, "Pehle upar wala 'Allow' button dabayein", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            ensureNotificationPermission()
            ForwardService.start(this)
            Jobs.scheduleWatchdog(this)
            updateStatus(tvStatus)
            Toast.makeText(this, "Saved! Ab SMS forward honge.", Toast.LENGTH_SHORT).show()
        }

        btnBattery.setOnClickListener { requestBatteryExemption() }

        // Keep the background service running after the app is reopened.
        if (prefs.hasAgreedToConsent && hasSmsPermission() && !prefs.botToken.isNullOrBlank() && !prefs.chatId.isNullOrBlank()) {
            ForwardService.start(this)
            Jobs.scheduleWatchdog(this)
        }
    }

    override fun onResume() {
        super.onResume()
        val btnAgree = findViewById<Button>(R.id.btnAgree)
        if (prefs.hasAgreedToConsent && hasSmsPermission()) {
            btnAgree.text = "Permission di hui hai ✓"
            btnAgree.isEnabled = false
        }
        updateStatus(findViewById(R.id.tvStatus))
    }

    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 102
            )
        }
    }

    private fun requestBatteryExemption() {
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        if (pm.isIgnoringBatteryOptimizations(packageName)) {
            Toast.makeText(this, "Battery restriction pehle se hata hui hai ✓", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startActivity(
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                    .setData(Uri.parse("package:$packageName"))
            )
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }

    private fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) ==
                PackageManager.PERMISSION_GRANTED
    }

    private fun requestSmsPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.RECEIVE_SMS),
            SMS_PERMISSION_REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SMS_PERMISSION_REQUEST_CODE) {
            val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (granted) {
                if (prefs.hasAgreedToConsent && !prefs.botToken.isNullOrBlank() && !prefs.chatId.isNullOrBlank()) {
                    ForwardService.start(this)
                    Jobs.scheduleWatchdog(this)
                }
                updateStatus(findViewById(R.id.tvStatus))
                Toast.makeText(this, "Permission mil gayi", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permission ke bina SMS forward nahi honge", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateStatus(tvStatus: TextView) {
        val configured = prefs.hasAgreedToConsent && !prefs.botToken.isNullOrBlank() && !prefs.chatId.isNullOrBlank() && hasSmsPermission()
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        val batteryOk = pm.isIgnoringBatteryOptimizations(packageName)
        tvStatus.text = when {
            !configured -> getString(R.string.status_not_configured)
            !batteryOk -> getString(R.string.status_configured) + "\n⚠ Neeche wala battery button dabakar 'Allow' karein, warna phone SMS forward rok sakta hai."
            else -> getString(R.string.status_configured) + "\n✓ Background mein chalne ki permission mili hui hai."
        }
    }
}
