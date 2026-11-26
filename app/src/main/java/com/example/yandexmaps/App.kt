package com.example.yandexmaps

import android.app.Application
import com.yandex.mapkit.MapKitFactory

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        MapKitFactory.setApiKey("5df9ec84-ab52-47cf-b26f-35458c46c69f")  // ← тот же ключ
        MapKitFactory.initialize(this)
    }
}