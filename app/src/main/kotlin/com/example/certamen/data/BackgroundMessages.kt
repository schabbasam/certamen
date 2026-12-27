package com.example.certamen.data

import com.example.certamen.hackatime.domain.api.HackatimeError

// background because it doesn't affect the UI
fun HackatimeError.toBackgroundMessage(): String =
    when (this) {
        is HackatimeError.Network -> "Could not reach Hackatime. Check your connection."
        is HackatimeError.Unauthorized -> "Your API key is invalid."
        is HackatimeError.Parse -> "Hackatime sent data the app couldn't read :/"
        is HackatimeError.Http -> "Hackatime returned an error ($code)."
    }
