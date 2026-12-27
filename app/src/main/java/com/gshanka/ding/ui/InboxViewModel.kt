package com.gshanka.ding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gshanka.ding.data.InboxRepository
import com.gshanka.ding.data.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InboxUiState(
    val messages: List<Message> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class InboxViewModel(
    private val repository: InboxRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(InboxUiState())
    val uiState: StateFlow<InboxUiState> = _uiState.asStateFlow()

    fun refresh() {
        if (_uiState.value.loading) return
        _uiState.update { state -> state.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val messages = repository.loadMessages()
                _uiState.update { InboxUiState(messages = messages) }
            } catch (error: SecurityException) {
                _uiState.update { state ->
                    state.copy(
                        loading = false,
                        error = "SMS access is unavailable. Grant SMS permission and try again."
                    )
                }
            } catch (error: Exception) {
                _uiState.update { state ->
                    state.copy(
                        loading = false,
                        error = error.message ?: "Unable to load messages"
                    )
                }
            }
        }
    }

    companion object {
        fun factory(repository: InboxRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(InboxViewModel::class.java)) {
                        return modelClass.cast(InboxViewModel(repository))
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}
