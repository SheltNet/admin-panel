package dev.meloda.shelt.web.admin.panel.screens.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.meloda.shelt.web.admin.panel.ext.setValue
import dev.meloda.shelt.web.admin.panel.model.dto.UserDto
import dev.meloda.shelt.web.admin.panel.network.Api
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsersViewModel(
    private val api: Api,
) : ViewModel() {

    private val _state = MutableStateFlow(UsersScreenState.EMPTY)
    val state = _state.asStateFlow()

    init {
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            var error: String? = null
            error = try {
                _state.setValue { old -> old.copy(isLoading = true) }

                val users = api.getUsers().getOrThrow()
                    .map(UserDto::mapToEntity)
                    .sortedBy { it.title?.lowercase() }
                _state.setValue { old -> old.copy(users = users) }
                null
            } catch (e: Exception) {
                e.printStackTrace()

                val errorMessage = e.localizedMessage
                errorMessage
            } finally {
                _state.setValue { old -> old.copy(isLoading = false, error = error) }
            }
        }
    }

    fun onRefreshButtonClicked() {
        fetchData()
    }

    fun onConsumeError() {
        _state.setValue { old -> old.copy(error = null) }
    }
}
