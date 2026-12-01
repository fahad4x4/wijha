package com.fahad.wijha.core.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsParsingTest {

    @Test
    fun `known theme names are parsed`() {
        assertEquals(ThemeSetting.SYSTEM, parseThemeSetting("SYSTEM"))
        assertEquals(ThemeSetting.LIGHT, parseThemeSetting("LIGHT"))
        assertEquals(ThemeSetting.DARK, parseThemeSetting("DARK"))
    }

    @Test
    fun `missing theme falls back to system`() {
        assertEquals(ThemeSetting.SYSTEM, parseThemeSetting(null))
    }

    @Test
    fun `empty theme falls back to system`() {
        assertEquals(ThemeSetting.SYSTEM, parseThemeSetting(""))
        assertEquals(ThemeSetting.SYSTEM, parseThemeSetting("   "))
    }

    @Test
    fun `unknown theme falls back to system`() {
        assertEquals(ThemeSetting.SYSTEM, parseThemeSetting("PURPLE"))
        assertEquals(ThemeSetting.SYSTEM, parseThemeSetting("dark"))
        assertEquals(ThemeSetting.SYSTEM, parseThemeSetting("DARK "))
        assertEquals(ThemeSetting.SYSTEM, parseThemeSetting("1"))
    }

    @Test
    fun `known language names are parsed`() {
        assertEquals(LanguageSetting.SYSTEM, parseLanguageSetting("SYSTEM"))
        assertEquals(LanguageSetting.ARABIC, parseLanguageSetting("ARABIC"))
        assertEquals(LanguageSetting.ENGLISH, parseLanguageSetting("ENGLISH"))
    }

    @Test
    fun `missing empty and unknown language fall back to system`() {
        assertEquals(LanguageSetting.SYSTEM, parseLanguageSetting(null))
        assertEquals(LanguageSetting.SYSTEM, parseLanguageSetting(""))
        assertEquals(LanguageSetting.SYSTEM, parseLanguageSetting("FRENCH"))
        assertEquals(LanguageSetting.SYSTEM, parseLanguageSetting("arabic"))
    }

    @Test
    fun `parsing never throws on corrupted values`() {
        val corrupted = listOf(null, "", " ", "\u0000", "???", "-1", "SYSTEM;DROP TABLE")

        corrupted.forEach { raw ->
            parseThemeSetting(raw)
            parseLanguageSetting(raw)
        }
    }

    @Test
    fun `system theme follows the system dark flag`() {
        assertEquals(true, resolveDarkTheme(ThemeSetting.SYSTEM, systemInDarkTheme = true))
        assertEquals(false, resolveDarkTheme(ThemeSetting.SYSTEM, systemInDarkTheme = false))
    }

    @Test
    fun `light theme ignores the system dark flag`() {
        assertEquals(false, resolveDarkTheme(ThemeSetting.LIGHT, systemInDarkTheme = true))
        assertEquals(false, resolveDarkTheme(ThemeSetting.LIGHT, systemInDarkTheme = false))
    }

    @Test
    fun `dark theme ignores the system dark flag`() {
        assertEquals(true, resolveDarkTheme(ThemeSetting.DARK, systemInDarkTheme = true))
        assertEquals(true, resolveDarkTheme(ThemeSetting.DARK, systemInDarkTheme = false))
    }

    @Test
    fun `defaults are system for both settings`() {
        assertEquals(ThemeSetting.SYSTEM, AppSettings().theme)
        assertEquals(LanguageSetting.SYSTEM, AppSettings().language)
    }
}
