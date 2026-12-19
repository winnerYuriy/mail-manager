package io.github.winneryuriy.mailmanager.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MailManagerCoreTest {
    @Test
    fun limitsMatchApprovedDecisions() {
        assertEquals(20, MailManagerCore.MAX_ACCOUNTS)
        assertEquals(3, MailManagerCore.MAX_IDLE_ACCOUNTS)
    }

    @Test
    fun coreHasNoAndroidOnClasspath() {
        val android = runCatching { Class.forName("android.content.Context") }.isSuccess
        assertTrue(!android, ":core не повинен бачити Android SDK")
    }
}
