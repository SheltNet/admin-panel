package dev.meloda.shelt.web.admin.panel.settings

import dev.meloda.shelt.web.admin.panel.settings.model.ThemeMode
import dev.meloda.shelt.web.admin.panel.ext.setValue
import dev.meloda.shelt.web.admin.panel.settings.model.AppSettings
import io.github.xxfast.kstore.KStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsController(storeProvider: SettingsStoreProvider) {
    private val store: KStore<AppSettings> = storeProvider.provideStore()

    private val _settings = MutableStateFlow(AppSettings.EMPTY)
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    suspend fun saveAppSettings() {
        store.set(settings.value)
    }

    suspend fun updateAppSettings(update: (AppSettings) -> AppSettings) {
        val newSettings = update(settings.value)
        _settings.setValue { newSettings }
        store.set(newSettings)
    }

    suspend fun loadAppSettings(): AppSettings {
        val loadedSettings = store.get() ?: AppSettings.EMPTY
        _settings.setValue { loadedSettings }
        return loadedSettings
    }

    fun updateUrl(newUrl: String) {
        _settings.setValue { settings.value.copy(url = newUrl) }
    }

    fun updateToken(newToken: String) {
        _settings.setValue { settings.value.copy(token = newToken) }
    }

    fun updateThemeMode(newThemeMode: ThemeMode) {
        _settings.setValue { settings.value.copy(themeMode = newThemeMode) }
    }
}
