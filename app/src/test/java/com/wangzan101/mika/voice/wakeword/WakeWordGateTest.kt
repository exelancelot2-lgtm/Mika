package com.wangzan101.mika.voice.wakeword

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WakeWordGateTest {
    @Test fun acceptsFirstDetectionAndRejectsDuplicatesDuringCooldown() {
        val gate = WakeWordGate(1_800)
        assertTrue(gate.allow(10_000))
        assertFalse(gate.allow(10_200))
        assertFalse(gate.allow(11_799))
        assertTrue(gate.allow(11_800))
    }

    @Test fun rejectsClockRollbackAndAcceptsAfterTimeCatchesUp() {
        val gate = WakeWordGate(1_000)
        assertTrue(gate.allow(5_000))
        assertFalse(gate.allow(4_000))
        assertTrue(gate.allow(6_000))
    }

    @Test fun resetAllowsImmediateNextDetection() {
        val gate = WakeWordGate(10_000)
        assertTrue(gate.allow(100))
        gate.reset()
        assertTrue(gate.allow(101))
    }
}
