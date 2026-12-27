package dev.meloda.shelt.web.admin.panel.common

import ca.gosyer.appdirs.AppDirs
import java.io.File

actual class AppDirProvider {
    actual fun provideAppDir(): String {
        val appDirs = AppDirs {
            appName = "shelt-admin-panel"
            appAuthor = "meloda"
        }

        val path = appDirs.getUserConfigDir()
        File(path).mkdirs()
        return path
    }
}
