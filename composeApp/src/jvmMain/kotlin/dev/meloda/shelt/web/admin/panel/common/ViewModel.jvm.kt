package dev.meloda.shelt.web.admin.panel.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.InternalComposeApi
import androidx.compose.ui.platform.findComposeDefaultViewModelStoreOwner
import androidx.lifecycle.ViewModelStoreOwner

@OptIn(InternalComposeApi::class)
@Composable
actual fun getAppLevelViewModelStoreOwner(): ViewModelStoreOwner? {
    return findComposeDefaultViewModelStoreOwner()
}
