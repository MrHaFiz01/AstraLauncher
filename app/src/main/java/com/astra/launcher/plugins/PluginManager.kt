package com.astra.launcher.plugins

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class AstraPlugin(
    val id: String,
    val name: String,
    val version: String,
    val author: String,
    val description: String,
    val type: PluginType,
    val fileName: String,
    val enabled: Boolean = true,
    val minLauncherVersion: String = "1.0.0"
)

enum class PluginType {
    RENDERER, BACKGROUND, UTILITY, MOD_LOADER
}

interface AstraPluginApi {
    val pluginId: String
    val pluginName: String
    val pluginVersion: String
    fun onLoad(context: Context)
    fun onEnable()
    fun onDisable()
    fun onUnload()
}

class PluginManager(private val context: Context) {

    companion object {
        private const val TAG = "AstraPluginManager"
    }

    private val pluginDir = File(context.filesDir, "plugins")
    private val _plugins = MutableStateFlow<List<AstraPlugin>>(emptyList())
    val plugins: StateFlow<List<AstraPlugin>> = _plugins
    private val loadedPlugins = mutableMapOf<String, AstraPluginApi>()

    init {
        pluginDir.mkdirs()
        scanPlugins()
    }

    fun scanPlugins() {
        val found = mutableListOf<AstraPlugin>()
        pluginDir.listFiles()?.forEach { file ->
            try {
                when (file.extension) {
                    "jar" -> found.add(AstraPlugin(
                        id = file.nameWithoutExtension,
                        name = file.nameWithoutExtension.replace("_", " ").replace("-", " ")
                            .split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } },
                        version = "1.0.0", author = "Unknown",
                        description = "Plugin from ${file.name}",
                        type = PluginType.UTILITY, fileName = file.name
                    ))
                    "so" -> found.add(AstraPlugin(
                        id = file.nameWithoutExtension,
                        name = file.nameWithoutExtension.removePrefix("lib"),
                        version = "1.0.0", author = "Unknown",
                        description = "Native plugin ${file.name}",
                        type = PluginType.RENDERER, fileName = file.name
                    ))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error scanning plugin: ${file.name}", e)
            }
        }
        _plugins.value = found
    }

    fun enablePlugin(pluginId: String) {
        _plugins.value = _plugins.value.map {
            if (it.id == pluginId) it.copy(enabled = true) else it
        }
        loadedPlugins[pluginId]?.onEnable()
        Log.i(TAG, "Plugin enabled: $pluginId")
    }

    fun disablePlugin(pluginId: String) {
        _plugins.value = _plugins.value.map {
            if (it.id == pluginId) it.copy(enabled = false) else it
        }
        loadedPlugins[pluginId]?.onDisable()
        Log.i(TAG, "Plugin disabled: $pluginId")
    }

    fun reloadPlugin(pluginId: String) {
        loadedPlugins[pluginId]?.let { plugin ->
            plugin.onUnload()
            plugin.onLoad(context)
            plugin.onEnable()
        }
        Log.i(TAG, "Plugin reloaded: $pluginId")
    }

    fun removePlugin(pluginId: String): Boolean {
        val plugin = _plugins.value.find { it.id == pluginId } ?: return false
        loadedPlugins[pluginId]?.onUnload()
        loadedPlugins.remove(pluginId)
        val file = File(pluginDir, plugin.fileName)
        val result = file.delete()
        scanPlugins()
        return result
    }

    fun importPlugin(sourceFile: File): Boolean {
        return try {
            val targetFile = File(pluginDir, sourceFile.name)
            sourceFile.copyTo(targetFile, overwrite = true)
            scanPlugins()
            Log.i(TAG, "Plugin imported: ${sourceFile.name}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to import plugin", e)
            false
        }
    }

    fun getPluginDir(): File = pluginDir
}
