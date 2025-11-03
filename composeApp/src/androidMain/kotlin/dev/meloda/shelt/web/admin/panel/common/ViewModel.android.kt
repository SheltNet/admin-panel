package dev.meloda.shelt.web.admin.panel.common

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelStoreOwner

@Composable
actual fun getAppLevelViewModelStoreOwner(): ViewModelStoreOwner? {
    return LocalRootViewModelStoreOwner.current
}
