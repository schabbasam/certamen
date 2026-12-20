package com.example.certamen

import android.content.Context

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val httpClient: HttpClient by lazy { HttpClient(OkHttp) { configureHackatime() } }
    val apiKeyStore: ApiKeyStore by lazy { ApiKeyStore(appContext) }
}
