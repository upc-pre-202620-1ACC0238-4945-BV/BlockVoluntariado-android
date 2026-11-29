package com.example.blockvoluntariado.core.ui.theme

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

private const val PREFS_NAME = "blockvoluntariado_appearance"
private const val DARK_KEY = "dark_mode"
private const val LANG_KEY = "language"

// Se conserva entre cierres de la aplicación; no modifica el usuario autenticado.
class AppearanceState(private val context: Context) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var darkMode by mutableStateOf(preferences.getBoolean(DARK_KEY, false))
        private set

    var language by mutableStateOf(preferences.getString(LANG_KEY, "es") ?: "es")
        private set

    fun toggleTheme() {
        darkMode = !darkMode
        preferences.edit().putBoolean(DARK_KEY, darkMode).apply()
    }

    // La recreación actualiza todos los recursos strings.xml de forma oficial.
    fun toggleLanguage(activity: Activity) {
        language = if (language == "es") "en" else "es"
        preferences.edit().putString(LANG_KEY, language).apply()
        activity.recreate()
    }
}

val LocalAppearanceState = staticCompositionLocalOf<AppearanceState> {
    error("AppearanceState must be provided from MainActivity")
}

@Composable
fun rememberAppearanceState(context: Context): AppearanceState =
    remember(context.applicationContext) { AppearanceState(context.applicationContext) }

fun Context.withStoredLanguage(): Context {
    val language = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(LANG_KEY, "es") ?: "es"
    val config = Configuration(resources.configuration)
    config.setLocale(Locale.forLanguageTag(language))
    return createConfigurationContext(config)
}
