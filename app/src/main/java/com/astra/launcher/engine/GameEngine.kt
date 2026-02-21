package com.astra.launcher.engine

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class MinecraftVersion(
    val id: String,
    val type: String,
    val url: String = "",
    val sha1: String = "",
    val releaseTime: String = "",
    val javaVersion: Int = 17
)

enum class LaunchState {
    IDLE, PREPARING, DOWNLOADING, VERIFYING, LAUNCHING, RUNNING, CRASHED, STOPPED
}

class GameEngine(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _launchState = MutableStateFlow(LaunchState.IDLE)
    val launchState: StateFlow<LaunchState> = _launchState

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress

    val gameDir: File get() = File(context.filesDir, "minecraft")
    val versionsDir: File get() = File(gameDir, "versions")
    val librariesDir: File get() = File(gameDir, "libraries")
    val assetsDir: File get() = File(gameDir, "assets")
    val runtimeDir: File get() = File(context.filesDir, "runtime")
    val nativeDir: File get() = File(context.filesDir, "native")

    init {
        listOf(gameDir, versionsDir, librariesDir, assetsDir, runtimeDir, nativeDir).forEach { it.mkdirs() }
    }

    fun launchGame(
        version: MinecraftVersion,
        javaPath: String,
        renderer: String,
        memoryMb: Int,
        extraArgs: List<String> = emptyList()
    ) {
        scope.launch {
            try {
                _launchState.value = LaunchState.PREPARING
                _progress.value = 0f

                // Verify version files
                _launchState.value = LaunchState.VERIFYING
                _progress.value = 0.2f
                verifyVersionFiles(version)

                // Build classpath
                _progress.value = 0.5f
                val classpath = buildClasspath(version)

                // Build launch command
                _progress.value = 0.7f
                val command = buildLaunchCommand(
                    javaPath = javaPath,
                    version = version,
                    classpath = classpath,
                    renderer = renderer,
                    memoryMb = memoryMb,
                    extraArgs = extraArgs
                )

                // Launch
                _launchState.value = LaunchState.LAUNCHING
                _progress.value = 0.9f

                val intent = Intent(context, GameActivity::class.java).apply {
                    putExtra("command", command.toTypedArray())
                    putExtra("gameDir", gameDir.absolutePath)
                    putExtra("renderer", renderer)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)

                _launchState.value = LaunchState.RUNNING
                _progress.value = 1f
            } catch (e: Exception) {
                _launchState.value = LaunchState.CRASHED
            }
        }
    }

    private suspend fun verifyVersionFiles(version: MinecraftVersion) {
        val versionDir = File(versionsDir, version.id)
        val versionJar = File(versionDir, "${version.id}.jar")
        val versionJson = File(versionDir, "${version.id}.json")

        if (!versionJar.exists() || !versionJson.exists()) {
            // Download would happen here
            versionDir.mkdirs()
        }
    }

    private fun buildClasspath(version: MinecraftVersion): String {
        val jars = mutableListOf<String>()
        val versionJar = File(versionsDir, "${version.id}/${version.id}.jar")
        if (versionJar.exists()) jars.add(versionJar.absolutePath)

        librariesDir.walkTopDown()
            .filter { it.extension == "jar" }
            .forEach { jars.add(it.absolutePath) }

        return jars.joinToString(":")
    }

    private fun buildLaunchCommand(
        javaPath: String,
        version: MinecraftVersion,
        classpath: String,
        renderer: String,
        memoryMb: Int,
        extraArgs: List<String>
    ): List<String> {
        return buildList {
            add(javaPath)
            add("-Xmx${memoryMb}M")
            add("-Xms${memoryMb / 2}M")
            add("-Djava.library.path=${nativeDir.absolutePath}")
            add("-Dorg.lwjgl.opengl.libname=libgl4es_114.so")
            add("-Drenderer=$renderer")
            add("-cp")
            add(classpath)
            addAll(extraArgs)
            add("net.minecraft.client.main.Main")
            add("--gameDir")
            add(gameDir.absolutePath)
            add("--assetsDir")
            add(assetsDir.absolutePath)
            add("--version")
            add(version.id)
        }
    }

    fun stopGame() {
        _launchState.value = LaunchState.STOPPED
    }

    fun isVersionInstalled(versionId: String): Boolean {
        val jar = File(versionsDir, "$versionId/$versionId.jar")
        return jar.exists()
    }

    fun getInstalledVersions(): List<String> {
        return versionsDir.listFiles()
            ?.filter { it.isDirectory }
            ?.map { it.name }
            ?: emptyList()
    }

    fun deleteVersion(versionId: String): Boolean {
        val dir = File(versionsDir, versionId)
        return dir.deleteRecursively()
    }
}
