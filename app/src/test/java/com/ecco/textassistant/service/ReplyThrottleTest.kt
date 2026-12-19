package com.ecco.textassistant.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplyThrottleTest {

    @Test
    fun blocksRepeatsInsideCooldownThenAllowsAgain() {
        var now = 0L
        val throttle = ReplyThrottle { now }

        assertTrue(throttle.tryAcquire("chat-a", 1_000))
        now = 999
        assertFalse(throttle.tryAcquire("chat-a", 1_000))
        now = 1_000
        assertTrue(throttle.tryAcquire("chat-a", 1_000))
    }

    @Test
    fun conversationsAreIndependent() {
        val throttle = ReplyThrottle { 0L }

        assertTrue(throttle.tryAcquire("chat-a", 1_000))
        assertTrue(throttle.tryAcquire("chat-b", 1_000))
    }

    @Test
    fun releaseAllowsImmediateRetry() {
        val throttle = ReplyThrottle { 0L }

        assertTrue(throttle.tryAcquire("chat-a", 1_000))
        throttle.release("chat-a")
        assertTrue(throttle.tryAcquire("chat-a", 1_000))
    }
}
