package com.fahad.wijha.core.settings

enum class ThemeSetting {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class LanguageSetting {
    SYSTEM,
    ARABIC,
    ENGLISH,
}

/** Everything the user can change in the settings screens. */
data class AppSettings(
    val theme: ThemeSetting = ThemeSetting.SYSTEM,
    val language: LanguageSetting = LanguageSetting.SYSTEM,
)
