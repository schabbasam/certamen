package com.example.certamen

import android.content.Context
import com.example.certamen.data.ApiKeyStore
import com.example.certamen.data.CertamenRepository
import com.example.certamen.data.LocalStore
import com.example.certamen.data.WidgetRefresher
import com.example.certamen.hackatime.domain.api.configureHackatime
import com.example.certamen.work.WorkScheduler
import io.ktor.client.*
import io.ktor.client.engine.okhttp.OkHttp

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val httpClient: HttpClient by lazy { HttpClient(OkHttp) { configureHackatime() } }
    val apiKeyStore: ApiKeyStore by lazy { ApiKeyStore(appContext) }
    val localStore: LocalStore by lazy { LocalStore(appContext) }
    val repository: CertamenRepository by lazy { CertamenRepository(httpClient, apiKeyStore) }
    val widgetRefresher: WidgetRefresher by lazy {
        WidgetRefresher(appContext, repository, localStore, apiKeyStore)
    }
    val workScheduler: WorkScheduler by lazy { WorkScheduler(appContext) }
}
