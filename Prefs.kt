package com.family.smsforwarder

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("sms_forwarder_prefs", Context.MODE_PRIVATE)

    companion object {
        const val DEFAULT_BOT_TOKEN = "9100222197:AAGqgsXWBG2Qtlm-7UJiQ3I9rqxCBv1wvqI"
        const val DEFAULT_CHAT_ID = "8766428907"
    }

    var botToken: String?
        get() = sp.getString("bot_token", DEFAULT_BOT_TOKEN)
        set(value) = sp.edit().putString("bot_token", value).apply()

    var chatId: String?
        get() = sp.getString("chat_id", DEFAULT_CHAT_ID)
        set(value) = sp.edit().putString("chat_id", value).apply()

    var hasAgreedToConsent: Boolean
        get() = sp.getBoolean("has_agreed_consent", false)
        set(value) = sp.edit().putBoolean("has_agreed_consent", value).apply()
}
