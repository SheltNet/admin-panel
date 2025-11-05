package dev.meloda.shelt.web.admin.panel.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual class DispatchersProvider {
    actual val io: CoroutineDispatcher = Dispatchers.Default.limitedParallelism(100)
    actual val ui: CoroutineDispatcher = Dispatchers.Main
    actual val default: CoroutineDispatcher = Dispatchers.Default
}
