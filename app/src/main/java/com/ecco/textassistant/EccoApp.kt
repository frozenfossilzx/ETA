package com.ecco.textassistant

import android.app.Application
import com.ecco.textassistant.data.SettingsRepository

class EccoApp : Application() {

    lateinit var settings: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)
    }
}
