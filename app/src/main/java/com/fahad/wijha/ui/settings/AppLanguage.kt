package com.fahad.wijha.ui.settings

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.fahad.wijha.core.settings.LanguageSetting
import java.util.Locale

private const val ARABIC_LANGUAGE_CODE = "ar"
private const val ENGLISH_LANGUAGE_CODE = "en"

/**
 * Applies the chosen language to everything below it. The app has no per-app locale of its own, so
 * the current configuration is copied with the wanted locale and handed to Compose, which makes
 * every string and the layout direction follow the choice immediately, without a restart.
 */
@Composable
fun AppLanguage(
    language: LanguageSetting,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current

    val locale = remember(language, configuration) {
        when (language) {
            LanguageSetting.SYSTEM -> configuration.locales[0] ?: Locale.getDefault()
            LanguageSetting.ARABIC -> Locale(ARABIC_LANGUAGE_CODE)
            LanguageSetting.ENGLISH -> Locale(ENGLISH_LANGUAGE_CODE)
        }
    }

    val localizedConfiguration = remember(configuration, locale) {
        Configuration(configuration).apply { setLocale(locale) }
    }
    val localizedContext = remember(context, localizedConfiguration) {
        LocalizedContext(base = context, configuration = localizedConfiguration)
    }
    val layoutDirection = remember(locale) {
        if (locale.language == ARABIC_LANGUAGE_CODE) LayoutDirection.Rtl else LayoutDirection.Ltr
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfiguration,
        LocalLayoutDirection provides layoutDirection,
        content = content,
    )
}

/**
 * Keeps the wrapped context in the chain, because Compose finds the activity behind it for
 * activity results and other owners, and only replaces the resources with the localized ones.
 */
private class LocalizedContext(
    base: Context,
    configuration: Configuration,
) : ContextWrapper(base) {

    private val localizedResources: Resources =
        base.createConfigurationContext(configuration).resources

    override fun getResources(): Resources = localizedResources
}
