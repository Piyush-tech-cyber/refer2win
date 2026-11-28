package com.family.smsforwarder

import android.content.Context
import org.json.JSONArray
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Persistent queue: every SMS is saved here first, then sent. If the internet is
 * down or the app is killed, the message stays queued and is sent later.
 */
object Outbox {
    private val lock = Any()
    private val flushing = AtomicBoolean(false)
    private const val MAX_ITEMS = 200

    private fun sp(ctx: Context) =
        ctx.applicationContext.getSharedPreferences("sms_outbox", Context.MODE_PRIVATE)

    private fun load(ctx: Context): MutableList<String> = synchronized(lock) {
        val list = mutableListOf<String>()
        try {
            val arr = JSONArray(sp(ctx).getString("items", "[]") ?: "[]")
            for (i in 0 until arr.length()) list.add(arr.getString(i))
        } catch (e: Exception) { /* corrupted -> start empty */ }
        list
    }

    private fun save(ctx: Context, list: List<String>) = synchronized(lock) {
        sp(ctx).edit().putString("items", JSONArray(list).toString()).commit()
    }

    fun add(ctx: Context, text: String) {
        synchronized(lock) {
            val list = load(ctx)
            list.add(text)
            while (list.size > MAX_ITEMS) list.removeAt(0)
            save(ctx, list)
        }
    }

    /** Sends queued messages in order. Returns true if the queue is empty at the end. */
    fun flush(ctx: Context): Boolean {
        val prefs = Prefs(ctx)
        val token = prefs.botToken
        val chat = prefs.chatId
        if (token.isNullOrBlank() || chat.isNullOrBlank()) return true
        if (!flushing.compareAndSet(false, true)) return true // another flush is already running
        try {
            var list = load(ctx)
            while (list.isNotEmpty()) {
                val code = TelegramApi.send(token, chat, list[0])
                // 200 = sent. Other 4xx (except 429) = permanent error -> drop so it can't block the queue.
                val done = code == 200 || (code in 400..499 && code != 429)
                if (!done) return false
                synchronized(lock) {
                    val cur = load(ctx)
                    if (cur.isNotEmpty()) cur.removeAt(0)
                    save(ctx, cur)
                }
                list = load(ctx)
            }
            return true
        } finally {
            flushing.set(false)
        }
    }
}
