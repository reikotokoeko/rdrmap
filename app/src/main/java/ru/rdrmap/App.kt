package ru.rdrmap

import android.app.Application
import ru.dgis.sdk.Context
import ru.dgis.sdk.DGis

class App : Application() {
    companion object {
        lateinit var sdkContext: Context
            private set
    }

    override fun onCreate() {
        super.onCreate()
        // Ключ dgissdk.key лежит в app/src/main/assets (в CI создаётся из секрета DGIS_KEY_B64).
        sdkContext = DGis.initialize(this)
    }
}
