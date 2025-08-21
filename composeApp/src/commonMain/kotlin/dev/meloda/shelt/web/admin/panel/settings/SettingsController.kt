package dev.meloda.shelt.web.admin.panel.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.meloda.overseerr.settings.model.ThemeMode
import dev.meloda.shelt.web.admin.panel.settings.model.AppSettings
import io.github.xxfast.kstore.KStore

class SettingsController(private val store: KStore<AppSettings>) {

    var settings by mutableStateOf(AppSettings.EMPTY)
        private set

    suspend fun saveAppSettings() {
        store.set(settings)
    }

    suspend fun updateAppSettings(update: (AppSettings) -> AppSettings) {
        store.set(update(settings))
    }

    suspend fun loadAppSettings(): AppSettings {
        val loadedSettings = store.get() ?: AppSettings.EMPTY
        settings = loadedSettings
        return loadedSettings
    }

    fun updateUrl(newUrl: String) {
        settings = settings.copy(url = newUrl)
    }

    fun updateToken(newToken: String) {
        settings = settings.copy(token = newToken)
    }

    fun updateThemeMode(newThemeMode: ThemeMode) {
        settings = settings.copy(themeMode = newThemeMode)
    }
}
