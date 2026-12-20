package io.github.winneryuriy.mailmanager

import android.content.Context
import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

/** Ресурси для різних мов (DEC-025): українські множинні форми і англійська для непідтримуваних мов. */
@RunWith(AndroidJUnit4::class)
class LocaleResourcesTest {
    private fun contextFor(tag: String): Context {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val config = Configuration(base.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
        return base.createConfigurationContext(config)
    }

    private fun subtitle(tag: String, count: Int): String =
        contextFor(tag).resources.getQuantityString(R.plurals.start_subtitle, count, count)

    @Test
    fun ukrainianPluralForms() {
        assertEquals("Монітор нової пошти до 1 скриньки", subtitle("uk", 1))
        assertEquals("Монітор нової пошти до 3 скриньок", subtitle("uk", 3))
        assertEquals("Монітор нової пошти до 20 скриньок", subtitle("uk", 20))
        assertEquals("Монітор нової пошти до 21 скриньки", subtitle("uk", 21))
    }

    @Test
    fun unsupportedLanguageFallsBackToEnglish() {
        assertEquals("Monitor for new mail in up to 20 mailboxes", subtitle("pl", 20))
        assertEquals("Language", contextFor("de").getString(R.string.language_title))
    }
}
