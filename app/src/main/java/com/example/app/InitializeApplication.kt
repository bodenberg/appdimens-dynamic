package com.example.app

import android.app.Application
import com.appdimens.dynamic.code.custom.loadAsset
import com.appdimens.dynamic.custom.ScalingStrategies

class InitializeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // EN Registers the strategies of the JSON once; screens then ask for them by id.
        // PT Registra as estratégias do JSON uma vez; as telas pedem cada uma pelo id.
        ScalingStrategies.loadAsset(this, "appdimens-strategies.json")
    }
}
