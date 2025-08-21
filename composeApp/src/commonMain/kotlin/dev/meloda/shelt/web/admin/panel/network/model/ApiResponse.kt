package dev.meloda.shelt.web.admin.panel.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    private val response: T?,
    private val error: ApiError?,
    private val success: Boolean,
) {
    fun fold(
        onSuccess: (T) -> Unit,
        onFailure: (ApiError) -> Unit,
    ) {
        if (success) {
            onSuccess(requireNotNull(response))
        } else {
            onFailure(requireNotNull(error))
        }
    }

    fun getOrNull(): T? = response
    fun getOrThrow(): T = requireNotNull(response)
    fun getErrorOrNull(): ApiError? = error
    fun getErrorOrThrow(): ApiError = requireNotNull(error)
}
