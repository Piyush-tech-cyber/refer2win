package com.family.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Restarts the background service after the phone reboots or the app is updated. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val prefs = Prefs(context)
            if (prefs.hasAgreedToConsent && !prefs.botToken.isNullOrBlank() && !prefs.chatId.isNullOrBlank()) {
                try { ForwardService.start(context) } catch (e: Exception) { e.printStackTrace() }
                Jobs.scheduleWatchdog(context)
                Jobs.scheduleFlush(context)
            }
        }
    }
}
