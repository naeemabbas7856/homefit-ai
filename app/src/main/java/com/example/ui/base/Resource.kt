package com.example.ui.base

/**
 * A generic class that holds a value with its loading status.
 * Used to communicate state from Data/Domain layers to the UI.
 */
sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val exception: Throwable, val message: String? = exception.localizedMessage) : Resource<Nothing>()
    object Loading : Resource<Nothing>()
}
