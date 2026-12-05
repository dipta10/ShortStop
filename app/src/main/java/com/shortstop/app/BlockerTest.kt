package com.shortstop.app

import android.os.SystemClock

/** In-memory, one-shot setup test. All callers run on the main thread. */
internal object BlockerTest {
    enum class Result { NOT_OBSERVED, PASSED }

    class Attempt(val target: BlockTarget, val packageName: String) {
        private val deadline = SystemClock.elapsedRealtime() + 120_000
        var passed = false
            private set

        fun isOpen() = !passed && SystemClock.elapsedRealtime() < deadline
        fun markPassed() { passed = true }
    }

    private var current: Attempt? = null

    fun start(target: BlockTarget, packageName: String) {
        current = Attempt(target, packageName)
    }

    fun activeAttempt(): Attempt? = current?.takeIf { it.isOpen() }

    fun pass(attempt: Attempt) {
        if (current === attempt && attempt.isOpen()) attempt.markPassed()
    }

    fun finish(): Result? {
        val attempt = current ?: return null
        current = null
        return if (attempt.passed) Result.PASSED else Result.NOT_OBSERVED
    }
}
