package dev.meloda.shelt.web.admin.panel.common

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

@Composable
actual fun getAppLevelViewModelStoreOwner(): ViewModelStoreOwner? {
    // TODO: 05-Nov-25, Danil Nikolaev: find better solution
    return LocalViewModelStoreOwner.current
}
