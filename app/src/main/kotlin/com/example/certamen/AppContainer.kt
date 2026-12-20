package com.example.certamen

import android.content.Context
import com.example.certamen.data.ApiKeyStore
import com.example.certamen.hackatime.domain.api.configureHackatime
import io.ktor.client.*
import io.ktor.client.engine.okhttp.OkHttp

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val httpClient: HttpClient by lazy { HttpClient(OkHttp) { configureHackatime() } }
    val apiKeyStore: ApiKeyStore by lazy { ApiKeyStore(appContext) }
}
