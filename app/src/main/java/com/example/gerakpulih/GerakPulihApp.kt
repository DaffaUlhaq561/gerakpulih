package com.example.gerakpulih

import android.app.Application
import com.example.gerakpulih.di.AppContainer

class GerakPulihApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}