package dev.meloda.shelt.web.admin.panel.common.di

import dev.meloda.shelt.web.admin.panel.common.AppDirProvider
import dev.meloda.shelt.web.admin.panel.common.DispatchersProvider
import dev.meloda.shelt.web.admin.panel.settings.di.KEY_APP_DIR
import io.github.aakira.napier.Napier
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val commonModule = module {
    single<String>(named(KEY_APP_DIR)) {
        val appDir = AppDirProvider().provideAppDir()
        Napier.d("APP_DIR: $appDir")
        appDir
    }
    singleOf(::DispatchersProvider)
}
