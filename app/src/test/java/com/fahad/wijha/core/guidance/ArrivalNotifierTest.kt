package com.fahad.wijha.core.guidance

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArrivalNotifierTest {

    @Test
    fun `the first arrival notifies`() {
        assertTrue(ArrivalNotifier().shouldNotify(targetId = 7L, arrived = true))
    }

    @Test
    fun `staying arrived does not notify again`() {
        val notifier = ArrivalNotifier()
        assertTrue(notifier.shouldNotify(7L, arrived = true))

        repeat(5) { assertFalse(notifier.shouldNotify(7L, arrived = true)) }
    }

    @Test
    fun `leaving arrival re-arms the notification`() {
        val notifier = ArrivalNotifier()
        assertTrue(notifier.shouldNotify(7L, arrived = true))
        assertFalse(notifier.shouldNotify(7L, arrived = false))

        assertTrue(notifier.shouldNotify(7L, arrived = true))
    }

    @Test
    fun `switching target re-arms the notification`() {
        val notifier = ArrivalNotifier()
        assertTrue(notifier.shouldNotify(7L, arrived = true))

        assertTrue(notifier.shouldNotify(9L, arrived = true))
    }

    @Test
    fun `a new target that is not reached yet does not notify`() {
        val notifier = ArrivalNotifier()
        assertTrue(notifier.shouldNotify(7L, arrived = true))

        assertFalse(notifier.shouldNotify(9L, arrived = false))
        assertTrue(notifier.shouldNotify(9L, arrived = true))
    }

    @Test
    fun `no target never notifies`() {
        val notifier = ArrivalNotifier()

        assertFalse(notifier.shouldNotify(null, arrived = false))
        assertFalse(notifier.shouldNotify(null, arrived = true))
    }

    @Test
    fun `reset makes the next arrival notify again`() {
        val notifier = ArrivalNotifier()
        assertTrue(notifier.shouldNotify(7L, arrived = true))

        notifier.reset()

        assertTrue(notifier.shouldNotify(7L, arrived = true))
    }

    @Test
    fun `not arriving first never notifies`() {
        val notifier = ArrivalNotifier()

        assertFalse(notifier.shouldNotify(7L, arrived = false))
        assertFalse(notifier.shouldNotify(7L, arrived = false))
        assertTrue(notifier.shouldNotify(7L, arrived = true))
    }
}
