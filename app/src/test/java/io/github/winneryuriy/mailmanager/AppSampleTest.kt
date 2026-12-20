package io.github.winneryuriy.mailmanager

import io.github.winneryuriy.mailmanager.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

/** Тест-зразок модуля :app: локальний unit-тест на JVM, без пристрою. */
class AppSampleTest {
    @Test
    fun threeThemeModes() {
        assertEquals(3, ThemeMode.entries.size)
    }
}
