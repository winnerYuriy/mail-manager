package io.github.winneryuriy.mailmanager.platform

import io.github.winneryuriy.mailmanager.core.MailManagerCore
import org.junit.Assert.assertEquals
import org.junit.Test

/** Тест-зразок модуля :platform: локальний unit-тест на JVM, без пристрою. */
class PlatformSampleTest {
    @Test
    fun seesCoreThroughApi() {
        assertEquals(3, MailManagerCore.MAX_IDLE_ACCOUNTS)
    }
}
