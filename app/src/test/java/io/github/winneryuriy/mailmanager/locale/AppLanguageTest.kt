package io.github.winneryuriy.mailmanager.locale

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {
    @Test
    fun emptyTagsMeanSystem() {
        assertEquals(AppLanguage.System, AppLanguage.fromTags(""))
    }

    @Test
    fun regionalTagsMapToLanguage() {
        assertEquals(AppLanguage.Ukrainian, AppLanguage.fromTags("uk-UA"))
        assertEquals(AppLanguage.English, AppLanguage.fromTags("en-GB,uk"))
    }

    @Test
    fun unsupportedLanguageFallsBackToSystem() {
        assertEquals(AppLanguage.System, AppLanguage.fromTags("pl-PL"))
    }
}
