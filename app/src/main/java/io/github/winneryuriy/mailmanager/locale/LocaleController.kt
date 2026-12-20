package io.github.winneryuriy.mailmanager.locale

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * Ручний вибір мови через AppCompat (TASK-01.06). Android 13+ зберігає вибір сам і показує його
 * в системних налаштуваннях мови застосунку; на 10–12 вибір зберігає AppCompat (див. маніфест).
 * Після зміни AppCompat перестворює активність, застосунок не перезапускається.
 */
object LocaleController {
    fun current(): AppLanguage = AppLanguage.fromTags(AppCompatDelegate.getApplicationLocales().toLanguageTags())

    fun apply(language: AppLanguage) {
        val locales = if (language == AppLanguage.System) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(language.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
