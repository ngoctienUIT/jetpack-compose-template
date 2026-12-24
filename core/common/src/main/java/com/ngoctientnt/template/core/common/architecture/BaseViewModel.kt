package com.ngoctientnt.template.core.common.architecture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Stable MVI contract shared by every feature module. */
abstract class BaseViewModel<S, I, E>(initialState: S) : ViewModel() {
    private val mutableUiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = mutableUiState.asStateFlow()

    private val effectChannel = Channel<E>(capacity = Channel.BUFFERED)
    val effect = effectChannel.receiveAsFlow()

    protected val currentState: S
        get() = uiState.value

    abstract fun onIntent(intent: I)

    protected fun reduce(block: S.() -> S) {
        mutableUiState.update(block)
    }

    protected fun sendEffect(effect: E) {
        effectChannel.trySend(effect).getOrThrow()
    }

    /**
     * Launches feature work with an explicit failure boundary. Feature ViewModels decide how a
     * failure changes state or is exposed as a one-time effect.
     */
    protected fun launchSafely(
        onError: (Throwable) -> Unit,
        block: suspend () -> Unit,
    ) = viewModelScope.launch(CoroutineExceptionHandler { _, throwable -> onError(throwable) }) {
        block()
    }

    override fun onCleared() {
        effectChannel.close()
    }
}
