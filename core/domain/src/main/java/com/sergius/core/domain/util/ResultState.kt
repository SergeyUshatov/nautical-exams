package com.sergius.core.domain.util

sealed interface ResultState<out D, out E: Error> {
    data class Success<out D>(val data: D): ResultState<D, Nothing>
    data class Error<out E: com.sergius.core.domain.util.Error>(val error: E): ResultState<Nothing, E>
}

inline fun <T, E: Error, R> ResultState<T, E>.map(map: (T) -> R): ResultState<R, E> {
    return when(this) {
        is ResultState.Error -> ResultState.Error(error)
        is ResultState.Success -> ResultState.Success(map(data))
    }
}

fun <T, E: Error> ResultState<T, E>.asEmptyDataResult(): EmptyResult<E> {
    return map {  }
}

typealias EmptyResult<E> = ResultState<Unit, E>