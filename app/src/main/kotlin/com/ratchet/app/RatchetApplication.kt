package com.ratchet.app

import android.app.Application
import com.ratchet.app.di.AppContainer

class RatchetApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
