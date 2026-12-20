package io.github.winneryuriy.mailmanager

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Каркас інструментальних тестів: запускається на телефоні або емуляторі (connectedDebugAndroidTest). */
@RunWith(AndroidJUnit4::class)
class AppInstrumentedTest {
    @Test
    fun debugPackageName() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("io.github.winneryuriy.mailmanager.debug", context.packageName)
    }
}
