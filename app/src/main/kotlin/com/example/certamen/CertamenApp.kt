package com.example.certamen

import android.app.Application

class CertamenApp : Application() {

    val container: AppContainer by lazy { AppContainer(this) }
}
