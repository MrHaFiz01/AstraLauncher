package com.astra.launcher

import android.app.Application
import com.astra.launcher.downloader.AstraDownloadManager
import com.astra.launcher.engine.GameEngine
import com.astra.launcher.plugins.PluginManager
import com.astra.launcher.profiles.ProfileManager
import com.astra.launcher.renderer.RendererManager
import com.astra.launcher.runtime.RuntimeManager

class AstraApp : Application() {

    lateinit var runtimeManager: RuntimeManager
        private set
    lateinit var rendererManager: RendererManager
        private set
    lateinit var pluginManager: PluginManager
        private set
    lateinit var downloadManager: AstraDownloadManager
        private set
    lateinit var profileManager: ProfileManager
        private set
    lateinit var gameEngine: GameEngine
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        initializeManagers()
    }

    private fun initializeManagers() {
        runtimeManager = RuntimeManager(this)
        rendererManager = RendererManager(this)
        pluginManager = PluginManager(this)
        downloadManager = AstraDownloadManager(this)
        profileManager = ProfileManager(this)
        gameEngine = GameEngine(this)
    }

    companion object {
        lateinit var instance: AstraApp
            private set
    }
}
