package com.astra.launcher.auth

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable

@Serializable
data class AstraAccount(
    val username: String,
    val uuid: String = "",
    val accessToken: String = "",
    val type: AccountType = AccountType.OFFLINE,
    val skinUrl: String = ""
)

enum class AccountType {
    OFFLINE, MICROSOFT
}

class AuthManager(private val context: Context) {

    private val _currentAccount = MutableStateFlow(AstraAccount(username = "Steve", type = AccountType.OFFLINE))
    val currentAccount: StateFlow<AstraAccount> = _currentAccount

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    fun loginOffline(username: String) {
        _currentAccount.value = AstraAccount(
            username = username,
            uuid = generateOfflineUUID(username),
            type = AccountType.OFFLINE
        )
        _isLoggedIn.value = true
    }

    fun loginMicrosoft(onAuthUrl: (String) -> Unit) {
        // Microsoft OAuth flow:
        // 1. Open browser to Microsoft login URL
        // 2. User authenticates and grants permissions
        // 3. Receive authorization code via redirect
        // 4. Exchange code for Microsoft token
        // 5. Authenticate with Xbox Live
        // 6. Get XSTS token
        // 7. Authenticate with Minecraft services
        // 8. Get Minecraft profile (username, UUID, skin)

        val authUrl = buildString {
            append("https://login.live.com/oauth20_authorize.srf")
            append("?client_id=00000000402b5328")
            append("&response_type=code")
            append("&scope=service::user.auth.xboxlive.com::MBI_SSL")
            append("&redirect_uri=https://login.live.com/oauth20_desktop.srf")
        }
        onAuthUrl(authUrl)
    }

    fun handleMicrosoftCallback(code: String) {
        // Exchange auth code for tokens
        // This would involve multiple API calls in sequence:
        // Microsoft -> Xbox Live -> XSTS -> Minecraft
        // For now, store as placeholder
        _currentAccount.value = AstraAccount(
            username = "Player",
            uuid = "",
            accessToken = code,
            type = AccountType.MICROSOFT
        )
        _isLoggedIn.value = true
    }

    fun logout() {
        _currentAccount.value = AstraAccount(username = "Steve", type = AccountType.OFFLINE)
        _isLoggedIn.value = false
    }

    fun getAccessToken(): String = _currentAccount.value.accessToken

    fun getUsername(): String = _currentAccount.value.username

    fun getUUID(): String = _currentAccount.value.uuid

    private fun generateOfflineUUID(username: String): String {
        val bytes = "OfflinePlayer:$username".toByteArray()
        val md = java.security.MessageDigest.getInstance("MD5")
        val digest = md.digest(bytes)
        digest[6] = (digest[6].toInt() and 0x0f or 0x30).toByte()
        digest[8] = (digest[8].toInt() and 0x3f or 0x80).toByte()

        val hex = digest.joinToString("") { "%02x".format(it) }
        return "${hex.substring(0, 8)}-${hex.substring(8, 12)}-${hex.substring(12, 16)}-${hex.substring(16, 20)}-${hex.substring(20)}"
    }
}
