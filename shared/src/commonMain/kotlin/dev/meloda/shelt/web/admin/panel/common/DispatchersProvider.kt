package dev.meloda.shelt.web.admin.panel.common

import kotlinx.coroutines.CoroutineDispatcher

expect class DispatchersProvider() {
    val io: CoroutineDispatcher
    val ui: CoroutineDispatcher
    val default: CoroutineDispatcher
}
