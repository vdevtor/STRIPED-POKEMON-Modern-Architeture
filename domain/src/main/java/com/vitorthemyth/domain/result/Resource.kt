package com.vitorthemyth.domain.result

sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val throwable: Throwable) : Resource<Nothing>()

    override fun toString(): String {
        return when(this) {
            Loading -> "Loading"
            is Success -> "Success[data=$data]"
            is Error -> "Error[throwable=$throwable]"
        }
    }
}