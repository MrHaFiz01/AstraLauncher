package com.astra.launcher.renderer

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class RendererInfo(
    val name: String,
    val displayName: String,
    val libraryName: String,
    val status: String = "stable",
    val isAvailable: Boolean = true,
    val supportsShaders: Boolean = false,
    val description: String = ""
)

@Serializable
data class RendererPluginInfo(
    val name: String,
    val version: String,
    val author: String,
    val fileName: String,
    val type: String, // "native" or "jar"
    val enabled: Boolean = true,
    val description: String = ""
)

interface RendererPlugin {
    val name: String
    val version: String
    fun initialize(): Boolean
    fun destroy()
    fun getLibraryPath(): String
}

class RendererManager(private val context: Context) {

    companion object {
        private const val TAG = "AstraRendererManager"
    }

    private val pluginDir = File(context.filesDir, "renderer_plugins")
    private val _activeRenderer = MutableStateFlow("OpenGL")
    val activeRenderer: StateFlow<String> = _activeRenderer

    private val _plugins = MutableStateFlow<List<RendererPluginInfo>>(emptyList())
    val plugins: StateFlow<List<RendererPluginInfo>> = _plugins

    val availableRenderers = listOf(
        RendererInfo("opengl", "OpenGL", "libgl4es_114.so", "stable", true, false, "Default OpenGL ES 3.2 renderer using gl4es"),
        RendererInfo("vulkan", "Vulkan", "libvulkan_renderer.so", "preview", false, true, "Experimental Vulkan rendering backend"),
        RendererInfo("angle", "ANGLE", "libEGL_angle.so", "stable", true, false, "Google ANGLE OpenGL ES translation layer"),
        RendererInfo("zink", "Zink", "libzink.so", "beta", false, true, "OpenGL over Vulkan via Mesa Zink driver")
    )

    init {
        pluginDir.mkdirs()
        scanPlugins()
    }

    fun setRenderer(rendererName: String) {
        val renderer = availableRenderers.find { it.name.equals(rendererName, ignoreCase = true) }
        if (renderer != null && renderer.isAvailable) {
            _activeRenderer.value = renderer.displayName
            Log.i(TAG, "Renderer set to: ${renderer.displayName}")
        }
    }

    fun getRendererLibrary(rendererName: String): String {
        return availableRenderers
            .find { it.name.equals(rendererName, ignoreCase = true) }
            ?.libraryName ?: "libgl4es_114.so"
    }

    fun scanPlugins() {
        val found = mutableListOf<RendererPluginInfo>()
        pluginDir.listFiles()?.forEach { file ->
            when (file.extension) {
                "so" -> found.add(RendererPluginInfo(
                    name = file.nameWithoutExtension,
                    version = "1.0.0", author = "Unknown",
                    fileName = file.name, type = "native"
                ))
                "jar" -> found.add(RendererPluginInfo(
                    name = file.nameWithoutExtension,
                    version = "1.0.0", author = "Unknown",
                    fileName = file.name, type = "jar"
                ))
            }
        }
        _plugins.value = found
    }

    fun loadPlugin(plugin: RendererPluginInfo): Boolean {
        val file = File(pluginDir, plugin.fileName)
        if (!file.exists()) return false

        return try {
            if (plugin.type == "native") {
                System.load(file.absolutePath)
            }
            Log.i(TAG, "Plugin loaded: ${plugin.name}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load plugin: ${plugin.name}", e)
            false
        }
    }

    fun removePlugin(fileName: String): Boolean {
        val file = File(pluginDir, fileName)
        val result = file.delete()
        scanPlugins()
        return result
    }

    fun getPluginDir(): File = pluginDir
}
