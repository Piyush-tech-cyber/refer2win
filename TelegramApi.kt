package com.family.smsforwarder

import java.net.URL
import java.net.URLEncoder
import javax.net.ssl.HttpsURLConnection

object TelegramApi {
    /** Returns the HTTP status code, or -1 on a network error. */
    fun send(botToken: String, chatId: String, text: String): Int {
        return try {
            val body = "chat_id=" + URLEncoder.encode(chatId, "UTF-8") +
                    "&text=" + URLEncoder.encode(text.take(4000), "UTF-8")
            val conn = URL("https://api.telegram.org/bot$botToken/sendMessage")
                .openConnection() as HttpsURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            conn.disconnect()
            code
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        }
    }
}
