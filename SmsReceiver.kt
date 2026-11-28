package com.family.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val prefs = Prefs(context)
        if (!prefs.hasAgreedToConsent) return
        if (prefs.botToken.isNullOrBlank() || prefs.chatId.isNullOrBlank()) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        val sender = messages[0].originatingAddress ?: "Unknown"
        val body = messages.joinToString(separator = "") { it.messageBody ?: "" }
        val timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

        val formatted = buildString {
            append("📩 New SMS\n")
            append("From: ").append(sender).append("\n")
            append("Time: ").append(timestamp).append("\n\n")
            append(body)
        }

        val app = context.applicationContext
        // 1) Save first so the message can never be lost.
        Outbox.add(app, formatted)

        // 2) Try to send right now; if it fails, WorkManager retries when internet returns.
        val pending = goAsync()
        thread {
            try {
                if (!Outbox.flush(app)) Jobs.scheduleFlush(app)
            } catch (e: Exception) {
                Jobs.scheduleFlush(app)
            } finally {
                pending.finish()
            }
        }
    }
}
