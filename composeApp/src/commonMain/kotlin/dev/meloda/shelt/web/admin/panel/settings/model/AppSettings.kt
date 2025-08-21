package dev.meloda.shelt.web.admin.panel.settings.model

import dev.meloda.overseerr.settings.model.ThemeMode
import kotlinx.serialization.Serializable

@Serializable
data class AppSettings(
    val url: String? = null,
    val token: String? = null,
    val themeMode: ThemeMode = ThemeMode.System,
) {
    companion object {
        val EMPTY: AppSettings = AppSettings()
    }
}
