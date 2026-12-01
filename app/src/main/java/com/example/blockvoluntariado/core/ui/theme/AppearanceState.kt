package com.example.blockvoluntariado.core.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

private const val STORE = "bv_display_options"
private const val DARK = "dark"
private const val LANG = "lang"

class AppearanceState(private val context: Context) {
    private val storage = context.getSharedPreferences(STORE, Context.MODE_PRIVATE)
    var darkMode by mutableStateOf(storage.getBoolean(DARK, false))
        private set
    var language by mutableStateOf(storage.getString(LANG, "en") ?: "en")
        private set

    fun toggleTheme() {
        darkMode = !darkMode
        storage.edit().putBoolean(DARK, darkMode).apply()
    }

    fun toggleLanguage(activity: Activity) {
        language = if (language == "es") "en" else "es"
        storage.edit().putString(LANG, language).apply()
        activity.recreate()
    }
}

val LocalAppearanceState = staticCompositionLocalOf<AppearanceState> {
    error("AppearanceState must be supplied in MainActivity")
}

@Composable
fun rememberAppearanceState(context: Context): AppearanceState =
    remember(context.applicationContext) { AppearanceState(context.applicationContext) }

fun Context.withSavedLanguage(): Context {
    val language = getSharedPreferences(STORE, Context.MODE_PRIVATE)
        .getString(LANG, "en") ?: "en"
    val tag = if (language == "es") "es-419" else "en-US"
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(Locale.forLanguageTag(tag))
    return createConfigurationContext(configuration)
}

fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        val next = current.baseContext
        if (next === current) break
        current = next
    }
    return current as? Activity
}
