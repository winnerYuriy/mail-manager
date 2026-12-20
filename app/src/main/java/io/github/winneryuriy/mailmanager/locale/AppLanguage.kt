package io.github.winneryuriy.mailmanager.locale

/** Мова застосунку (DEC-025): системна або вибрана вручну. Порожній тег — мова системи. */
enum class AppLanguage(val tag: String) {
    System(""),
    Ukrainian("uk"),
    English("en"),
    ;

    companion object {
        /** Вибір із тегів, які повертає Android (`uk-UA,en` тощо). Невідома мова — системна. */
        fun fromTags(tags: String): AppLanguage {
            val first = tags.split(',').firstOrNull()?.trim()?.substringBefore('-')?.lowercase().orEmpty()
            return entries.firstOrNull { it.tag.isNotEmpty() && it.tag == first } ?: System
        }
    }
}
