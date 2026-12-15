package com.arzobispado.redpatrimonial

import android.app.Application
import com.arzobispado.redpatrimonial.data.AppContainer
import org.osmdroid.config.Configuration
import java.io.File

class RedPatrimonialApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // Configuración de OpenStreetMap (osmdroid): caché de mapas dentro de la app
        Configuration.getInstance().apply {
            userAgentValue = BuildConfig.APPLICATION_ID
            osmdroidBasePath = File(cacheDir, "osmdroid")
            osmdroidTileCache = File(osmdroidBasePath, "tiles")
        }
    }
}
