package com.kmlocation.app

import android.app.Application
import org.osmdroid.config.Configuration
import java.io.File

class KmApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val osmConf = Configuration.getInstance()
        osmConf.load(this, getSharedPreferences("osmdroid_prefs", MODE_PRIVATE))
        osmConf.userAgentValue = packageName

        // Use app-specific storage so no WRITE_EXTERNAL_STORAGE permission is needed
        val basePath = File(cacheDir, "osmdroid")
        val tileCache = File(basePath, "tiles")
        basePath.mkdirs()
        tileCache.mkdirs()
        osmConf.osmdroidBasePath = basePath
        osmConf.osmdroidTileCache = tileCache
    }
}
