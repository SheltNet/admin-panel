package dev.meloda.shelt.web.admin.panel.android.common

import android.app.Application
import ca.gosyer.appdirs.impl.attachAppDirs

class AppGlobal : Application() {

    override fun onCreate() {
        super.onCreate()
        attachAppDirs()
    }
}
