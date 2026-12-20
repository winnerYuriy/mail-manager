package io.github.winneryuriy.mailmanager.core

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/** Зразок для майбутнього планувальника опитування: віртуальний час замість справжнього очікування. */
@OptIn(ExperimentalCoroutinesApi::class) // advanceTimeBy і currentTime у kotlinx-coroutines-test досі експериментальні
class CoroutinesTestSample {
    @Test
    fun virtualTimeSkipsDelays() = runTest {
        var polls = 0
        val job = launch {
            repeat(POLLS) {
                delay(POLL_INTERVAL_MS)
                polls++
            }
        }
        advanceTimeBy(POLL_INTERVAL_MS * 2 + 1)
        assertEquals(2, polls, "через 30 хв віртуального часу — два опитування")
        job.join()
        assertEquals(POLLS, polls)
        assertEquals(POLL_INTERVAL_MS * POLLS, currentTime)
    }

    private companion object {
        const val POLLS = 4
        const val POLL_INTERVAL_MS = 15 * 60 * 1000L
    }
}
