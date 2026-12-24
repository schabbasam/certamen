package com.example.certamen.ui

import com.example.certamen.hackatime.domain.api.HackatimeError

fun HackatimeError.toMessage(): String =
    when (this) {
        is HackatimeError.Unauthorized ->
            "Hackatime rejected your key. Sign out and enter it again."
        is HackatimeError.Network -> "Can't reach Hackatime. Check your connection and try again."
        is HackatimeError.Parse -> "Hackatime sent data the app couldn't read. Try again."
        is HackatimeError.Http -> "Hackatime returned an error (${code}). Try again."
    }
