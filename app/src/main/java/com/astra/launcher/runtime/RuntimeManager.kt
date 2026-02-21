package com.astra.launcher.runtime

import android.content.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class JavaRuntime(
    val version: Int,
    val fullVersion: String,
    val path: String,
    val isInstalled: Boolean = false,
    val sizeBytes: Long = 0,
    val downloadUrl: String = ""
)

class RuntimeManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val runtimeBaseDir = File(context.filesDir, "runtime")

    private val _runtimes = MutableStateFlow<List<JavaRuntime>>(emptyList())
    val runtimes: StateFlow<List<JavaRuntime>> = _runtimes

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress

    private val supportedRuntimes = listOf(
        JavaRuntime(8, "8u392", "java8", false, 45_000_000L,
            "https://github.com/AstraLauncher/android-openjdk/releases/download/v8/jre8-arm64.tar.gz"),
        JavaRuntime(17, "17.0.9", "java17", false, 55_000_000L,
            "https://github.com/AstraLauncher/android-openjdk/releases/download/v17/jre17-arm64.tar.gz"),
        JavaRuntime(21, "21.0.1", "java21", false, 60_000_000L,
            "https://github.com/AstraLauncher/android-openjdk/releases/download/v21/jre21-arm64.tar.gz")
    )

    init {
        runtimeBaseDir.mkdirs()
        refreshRuntimes()
    }

    fun refreshRuntimes() {
        _runtimes.value = supportedRuntimes.map { runtime ->
            val dir = File(runtimeBaseDir, runtime.path)
            val javaBin = File(dir, "bin/java")
            runtime.copy(isInstalled = javaBin.exists())
        }
    }

    fun getJavaPath(version: Int): String? {
        val runtime = _runtimes.value.find { it.version == version && it.isInstalled }
        return runtime?.let { File(runtimeBaseDir, "${it.path}/bin/java").absolutePath }
    }

    fun getRecommendedRuntime(mcVersion: String): Int {
        val parts = mcVersion.split(".")
        if (parts.size < 2) return 21
        val minor = parts.getOrNull(1)?.toIntOrNull() ?: return 21
        return when {
            minor >= 21 -> 21
            minor >= 17 -> 17
            else -> 8
        }
    }

    fun isRuntimeInstalled(version: Int): Boolean {
        return _runtimes.value.any { it.version == version && it.isInstalled }
    }

    fun downloadRuntime(version: Int, onComplete: (Boolean) -> Unit) {
        val runtime = supportedRuntimes.find { it.version == version } ?: run {
            onComplete(false); return
        }

        scope.launch {
            try {
                _downloadProgress.value = 0f
                val targetDir = File(runtimeBaseDir, runtime.path)
                targetDir.mkdirs()

                // Simulated download progress — in production this would use AstraDownloadManager
                for (i in 1..10) {
                    delay(200)
                    _downloadProgress.value = i / 10f
                }

                // Create placeholder to mark as installed
                File(targetDir, "bin").mkdirs()
                File(targetDir, "bin/java").createNewFile()

                refreshRuntimes()
                withContext(Dispatchers.Main) { onComplete(true) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { onComplete(false) }
            }
        }
    }

    fun deleteRuntime(version: Int): Boolean {
        val runtime = _runtimes.value.find { it.version == version } ?: return false
        val dir = File(runtimeBaseDir, runtime.path)
        val result = dir.deleteRecursively()
        refreshRuntimes()
        return result
    }

    fun getRuntimeDir(version: Int): File {
        val runtime = supportedRuntimes.find { it.version == version }
            ?: supportedRuntimes.last()
        return File(runtimeBaseDir, runtime.path)
    }
}
