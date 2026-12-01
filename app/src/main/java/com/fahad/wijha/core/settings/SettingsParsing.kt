package com.fahad.wijha.core.settings

/**
 * Reads a stored theme name. Anything missing, blank or unknown falls back to
 * [ThemeSetting.SYSTEM] so a corrupted preference can never break the app.
 */
fun parseThemeSetting(raw: String?): ThemeSetting =
    ThemeSetting.entries.firstOrNull { setting -> raw != null && setting.name == raw }
        ?: ThemeSetting.SYSTEM

/** Reads a stored language name, falling back to [LanguageSetting.SYSTEM]. */
fun parseLanguageSetting(raw: String?): LanguageSetting =
    LanguageSetting.entries.firstOrNull { setting -> raw != null && setting.name == raw }
        ?: LanguageSetting.SYSTEM

/** Whether the app should be drawn dark, given the user's choice and the system setting. */
fun resolveDarkTheme(theme: ThemeSetting, systemInDarkTheme: Boolean): Boolean = when (theme) {
    ThemeSetting.SYSTEM -> systemInDarkTheme
    ThemeSetting.LIGHT -> false
    ThemeSetting.DARK -> true
}
