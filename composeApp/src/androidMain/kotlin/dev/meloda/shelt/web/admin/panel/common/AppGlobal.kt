package dev.meloda.shelt.web.admin.panel.common

import android.app.Application
import dev.meloda.shelt.web.admin.panel.di.appModule
import org.koin.core.context.startKoin

class AppGlobal : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            modules(appModule)
        }
    }
}
