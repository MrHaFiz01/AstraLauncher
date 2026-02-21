package com.astra.launcher.native

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File

object NativeLoader {

    private const val TAG = "AstraNativeLoader"

    private val requiredLibraries = listOf(
        "libgl4es_114.so",
        "liblwjgl.so",
        "liblwjgl_opengl.so",
        "liblwjgl_stb.so",
        "liblwjgl_tinyfd.so",
        "liblwjgl_glfw.so",
        "libglfw.so",
        "libopenal.so"
    )

    private var nativeDir: File? = null
    private var isInitialized = false

    fun initialize(context: Context) {
        if (isInitialized) return

        nativeDir = File(context.filesDir, "native/arm64-v8a")
        nativeDir?.mkdirs()

        Log.i(TAG, "Native loader initialized")
        Log.i(TAG, "ABI: ${Build.SUPPORTED_ABIS.joinToString()}")
        Log.i(TAG, "Native directory: ${nativeDir?.absolutePath}")

        isInitialized = true
    }

    fun loadRenderer(rendererName: String) {
        val libName = when (rendererName.lowercase()) {
            "opengl" -> "libgl4es_114.so"
            "vulkan" -> "libvulkan_renderer.so"
            "angle" -> "libEGL_angle.so"
            "zink" -> "libzink.so"
            else -> "libgl4es_114.so"
        }

        loadNativeLibrary(libName)
        Log.i(TAG, "Renderer loaded: $rendererName ($libName)")
    }

    fun loadLWJGL() {
        val lwjglLibs = listOf(
            "liblwjgl.so",
            "liblwjgl_opengl.so",
            "liblwjgl_stb.so",
            "liblwjgl_tinyfd.so",
            "liblwjgl_glfw.so"
        )

        lwjglLibs.forEach { loadNativeLibrary(it) }
        Log.i(TAG, "LWJGL libraries loaded")
    }

    fun loadNativeLibrary(libraryName: String): Boolean {
        val dir = nativeDir ?: run {
            Log.e(TAG, "Native loader not initialized")
            return false
        }

        val libFile = File(dir, libraryName)
        return try {
            if (libFile.exists()) {
                System.load(libFile.absolutePath)
                Log.d(TAG, "Loaded: $libraryName")
                true
            } else {
                Log.w(TAG, "Library not found: $libraryName")
                false
            }
        } catch (e: UnsatisfiedLinkError) {
            Log.e(TAG, "Failed to load $libraryName: ${e.message}")
            false
        }
    }

    fun loadExternalPlugin(pluginPath: String): Boolean {
        return try {
            System.load(pluginPath)
            Log.i(TAG, "Plugin loaded: $pluginPath")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load plugin: $pluginPath", e)
            false
        }
    }

    fun verifyNativeLibraries(): Map<String, Boolean> {
        val dir = nativeDir ?: return emptyMap()
        return requiredLibraries.associateWith { lib ->
            File(dir, lib).exists()
        }
    }

    fun getMissingLibraries(): List<String> {
        return verifyNativeLibraries()
            .filter { !it.value }
            .keys.toList()
    }

    fun getNativeDir(): File? = nativeDir
}
