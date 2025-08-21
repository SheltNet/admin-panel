package dev.meloda.shelt.web.admin.panel.network

import io.ktor.client.engine.HttpClientEngineFactory

expect class HttpClientEngineFactoryProvider() {
    fun get(): HttpClientEngineFactory<*>
}
