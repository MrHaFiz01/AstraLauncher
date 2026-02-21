package com.astra.launcher.profiles

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class GameProfile(
    val id: String,
    val name: String,
    val versionId: String,
    val javaVersion: Int = 17,
    val renderer: String = "OpenGL",
    val memoryMb: Int = 2048,
    val javaArgs: String = "",
    val modLoader: String = "", // Forge, Fabric, NeoForge, or empty
    val modLoaderVersion: String = "",
    val enabledMods: List<String> = emptyList(),
    val lastPlayed: Long = 0,
    val totalPlayTime: Long = 0, // seconds
    val icon: String = "default"
)

class ProfileManager(private val context: Context) {

    private val profilesFile = File(context.filesDir, "profiles.json")
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    private val _profiles = MutableStateFlow<List<GameProfile>>(emptyList())
    val profiles: StateFlow<List<GameProfile>> = _profiles

    private val _activeProfile = MutableStateFlow<GameProfile?>(null)
    val activeProfile: StateFlow<GameProfile?> = _activeProfile

    init {
        loadProfiles()
        if (_profiles.value.isEmpty()) {
            createDefaultProfile()
        }
        _activeProfile.value = _profiles.value.firstOrNull()
    }

    private fun loadProfiles() {
        try {
            if (profilesFile.exists()) {
                val data = profilesFile.readText()
                _profiles.value = json.decodeFromString(data)
            }
        } catch (_: Exception) {
            _profiles.value = emptyList()
        }
    }

    private fun saveProfiles() {
        try {
            profilesFile.writeText(json.encodeToString(_profiles.value))
        } catch (_: Exception) { }
    }

    private fun createDefaultProfile() {
        val default = GameProfile(
            id = "default",
            name = "Default",
            versionId = "1.20.4",
            javaVersion = 17,
            renderer = "OpenGL",
            memoryMb = 2048
        )
        _profiles.value = listOf(default)
        saveProfiles()
    }

    fun createProfile(profile: GameProfile) {
        _profiles.value = _profiles.value + profile
        saveProfiles()
    }

    fun updateProfile(profile: GameProfile) {
        _profiles.value = _profiles.value.map {
            if (it.id == profile.id) profile else it
        }
        if (_activeProfile.value?.id == profile.id) {
            _activeProfile.value = profile
        }
        saveProfiles()
    }

    fun deleteProfile(profileId: String) {
        _profiles.value = _profiles.value.filter { it.id != profileId }
        if (_activeProfile.value?.id == profileId) {
            _activeProfile.value = _profiles.value.firstOrNull()
        }
        saveProfiles()
    }

    fun setActiveProfile(profileId: String) {
        _activeProfile.value = _profiles.value.find { it.id == profileId }
    }

    fun recordPlaySession(profileId: String, durationSeconds: Long) {
        _profiles.value = _profiles.value.map {
            if (it.id == profileId) it.copy(
                lastPlayed = System.currentTimeMillis(),
                totalPlayTime = it.totalPlayTime + durationSeconds
            ) else it
        }
        saveProfiles()
    }

    fun getProfilesForVersion(versionId: String): List<GameProfile> {
        return _profiles.value.filter { it.versionId == versionId }
    }
}
