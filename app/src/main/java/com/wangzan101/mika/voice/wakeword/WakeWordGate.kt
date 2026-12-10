package com.wangzan101.mika.voice.wakeword

/**
 * Prevents one spoken wake phrase from opening multiple assistant sessions.
 *
 * The caller must pass monotonic elapsed time (for example SystemClock.elapsedRealtime()).
 * This class intentionally does not own microphone or service lifecycle.
 */
internal class WakeWordGate(
    private val cooldownMs: Long = DEFAULT_COOLDOWN_MS,
) {
    init {
        require(cooldownMs >= 0) { "cooldownMs must not be negative" }
    }

    private var lastAcceptedAt: Long? = null

    @Synchronized
    fun allow(nowMs: Long): Boolean {
        require(nowMs >= 0) { "nowMs must be monotonic elapsed time" }
        val previous = lastAcceptedAt
        if (previous != null) {
            if (nowMs < previous || nowMs - previous < cooldownMs) return false
        }
        lastAcceptedAt = nowMs
        return true
    }

    @Synchronized
    fun reset() {
        lastAcceptedAt = null
    }

    companion object {
        const val DEFAULT_COOLDOWN_MS = 1_800L
    }
}
