package com.ngoctientnt.template.core.designsystem.component.state

/** Shared screen state vocabulary; feature-specific payloads stay in feature modules. */
sealed interface AppContentState<out T> {
    data object Loading : AppContentState<Nothing>
    data class Content<T>(val value: T) : AppContentState<T>
    data object Empty : AppContentState<Nothing>
    data class Error(val message: String) : AppContentState<Nothing>
}
