package com.lonewalkerstudios.tiptatious

import android.app.Application

class TiptatiousApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeSettings.applyNightMode(this)
    }
}
