package com.astra.launcher.engine

import android.app.Activity
import android.os.Bundle
import android.util.Log
import com.astra.launcher.native.NativeLoader

class GameActivity : Activity() {

    companion object {
        private const val TAG = "AstraGameActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val command = intent.getStringArrayExtra("command") ?: run {
            Log.e(TAG, "No command provided")
            finish()
            return
        }
        val gameDir = intent.getStringExtra("gameDir") ?: ""
        val renderer = intent.getStringExtra("renderer") ?: "OpenGL"

        Log.i(TAG, "Starting Minecraft with renderer: $renderer")
        Log.i(TAG, "Game directory: $gameDir")
        Log.i(TAG, "Command: ${command.joinToString(" ")}")

        try {
            NativeLoader.loadRenderer(renderer)
            NativeLoader.loadLWJGL()

            // In a full implementation, this would invoke the JVM
            // through JNI to run Minecraft's main class
            Log.i(TAG, "Game engine initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start game", e)
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i(TAG, "Game activity destroyed")
    }
}
