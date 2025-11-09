package com.gotem2006.vitaltech.core.common

sealed interface AppResult<out T> {
    data class Ok<T>(val value: T) : AppResult<T>
    data class Err(val throwable: Throwable) : AppResult<Nothing>
}
