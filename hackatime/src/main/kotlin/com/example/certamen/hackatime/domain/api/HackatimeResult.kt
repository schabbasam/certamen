package com.example.certamen.hackatime.domain.api

sealed interface HackatimeError {
    data object Unauthorized : HackatimeError

    data class Http(val code: Int, val message: String) : HackatimeError

    data class Network(val cause: Throwable) : HackatimeError

    data class Parse(val cause: Throwable) : HackatimeError
}

sealed interface HackatimeResult<out T> {
    data class Success<T>(val value: T) : HackatimeResult<T>

    data class Failure(val error: HackatimeError) : HackatimeResult<Nothing>
}
