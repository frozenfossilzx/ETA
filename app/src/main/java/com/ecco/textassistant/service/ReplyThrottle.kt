package com.ecco.textassistant.service

import java.util.concurrent.ConcurrentHashMap

/**
 * Allows at most one reply per conversation key within a cooldown window.
 * This is what stops reply loops (an app echoing our own reply back as a new
 * notification) and prevents spamming a contact who sends several messages.
 */
class ReplyThrottle(
    private val clockMs: () -> Long = { System.nanoTime() / 1_000_000L },
) {
    private val lastReplyAt = ConcurrentHashMap<String, Long>()

    /** Returns true (and starts the cooldown) if a reply may be sent now. */
    fun tryAcquire(key: String, cooldownMs: Long): Boolean {
        val now = clockMs()
        var allowed = false
        lastReplyAt.compute(key) { _, previous ->
            if (previous == null || now - previous >= cooldownMs) {
                allowed = true
                now
            } else {
                previous
            }
        }
        if (lastReplyAt.size > MAX_ENTRIES) prune(now)
        return allowed
    }

    /** Frees the key again, e.g. when sending failed and a retry is fine. */
    fun release(key: String) {
        lastReplyAt.remove(key)
    }

    private fun prune(now: Long) {
        lastReplyAt.entries.removeIf { now - it.value > ONE_DAY_MS }
    }

    private companion object {
        const val MAX_ENTRIES = 500
        const val ONE_DAY_MS = 24L * 60 * 60 * 1000
    }
}
