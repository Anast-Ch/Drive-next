package com.example.myproject.data.local

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.Base64
import java.util.Locale

class AuthPreferences(context: Context, private val accountEmail: String? = null) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private fun profilePrefs() = ownerEmail()?.let {
        appContext.getSharedPreferences("profile_${accountKey(it)}", Context.MODE_PRIVATE)
    }

    private fun ownerEmail(): String? = normalizeEmail(accountEmail ?: getUserEmail())
        .takeIf { it.isNotEmpty() }

    private val avatarStorageFile: File?
        get() = ownerEmail()?.let { File(appContext.filesDir, "avatar_${accountKey(it)}.jpg") }

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank() && !getUserEmail().isNullOrBlank()
    fun getToken(): String? = prefs.getString("auth_token", null)
    fun getUserEmail(): String? = normalizeEmail(prefs.getString("auth_email", null))
        .takeIf { it.isNotEmpty() }
    fun getEmailOrDefault(): String = getUserEmail() ?: "—"

    fun saveSession(token: String, email: String? = null) {
        prefs.edit().putString("auth_token", token)
            .putString("auth_email", normalizeEmail(email)).apply()
    }

    fun clearSession() {
        prefs.edit().remove("auth_token").remove("auth_email").apply()
    }

    fun saveProfile(firstName: String, lastName: String, gender: String) {
        profilePrefs()?.edit()?.putString("first_name", firstName)
            ?.putString("last_name", lastName)?.putString("gender", gender)?.apply()
    }

    fun getFirstName(): String? = profilePrefs()?.getString("first_name", null)
    fun getLastName(): String? = profilePrefs()?.getString("last_name", null)
    fun getFullName(): String = listOfNotNull(getFirstName(), getLastName())
        .filter { it.isNotBlank() }.joinToString(" ").ifBlank { "—" }
    fun getGenderOrDefault(): String = profilePrefs()?.getString("gender", null)
        ?.takeIf { it.isNotBlank() } ?: "—"

    fun saveLicenseNumber(number: String) {
        profilePrefs()?.edit()?.putString("license_number", number.trim())?.apply()
    }

    fun saveGoogleEmail(email: String) {
        profilePrefs()?.edit()?.putString("google_email", email)?.apply()
    }

    fun getGoogleEmail(): String? = profilePrefs()?.getString("google_email", null)

    fun hasRegisteredProfile(email: String): Boolean {
        val normalized = normalizeEmail(email)
        if (normalized.isEmpty()) return false
        val profile = appContext.getSharedPreferences("profile_${accountKey(normalized)}", Context.MODE_PRIVATE)
        return !profile.getString("first_name", null).isNullOrBlank() &&
            !profile.getString("license_number", null).isNullOrBlank()
    }

    fun getLicenseNumber(): String? = profilePrefs()?.getString("license_number", null)

    fun saveLastSearchQuery(query: String) {
        profilePrefs()?.edit()?.putString("last_search_query", query)?.apply()
    }
    fun getLastSearchQuery(): String = profilePrefs()?.getString("last_search_query", null).orEmpty()

    fun saveAvatarFromUri(uri: Uri): Boolean {
        val file = avatarStorageFile ?: return false
        return try {
            val input = appContext.contentResolver.openInputStream(uri) ?: return false
            input.use { source -> file.outputStream().use { target -> source.copyTo(target) } }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getAvatarFile(): File? = avatarStorageFile?.takeIf { it.exists() && it.length() > 0L }

    companion object {
        fun normalizeEmail(email: String?): String = when (val value = email.orEmpty().trim().lowercase(Locale.ROOT)) {
            "demo@drivenext.ru" -> "demo@mail.ru"
            "test@drivenext.ru" -> "test@mail.ru"
            else -> value
        }
        internal fun accountKey(email: String): String = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(when (val value = normalizeEmail(email)) {
                "demo@mail.ru" -> "demo@drivenext.ru"
                "test@mail.ru" -> "test@drivenext.ru"
                else -> value
            }.toByteArray(Charsets.UTF_8))
    }
}
