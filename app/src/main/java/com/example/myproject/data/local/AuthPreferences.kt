package com.example.myproject.data.local

import android.content.Context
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

    fun getUserEmail(): String? = normalizeEmail(prefs.getString("auth_email", null))
        .takeIf { it.isNotEmpty() }

    fun getEmailOrDefault(): String = getUserEmail() ?: "—"

    fun setActiveEmail(email: String) {
        prefs.edit().putString("auth_email", normalizeEmail(email)).apply()
    }

    fun clearSession() {
        prefs.edit().remove("auth_email").apply()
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

    fun getLicenseNumber(): String? = profilePrefs()?.getString("license_number", null)

    fun saveLastSearchQuery(query: String) {
        profilePrefs()?.edit()?.putString("last_search_query", query)?.apply()
    }

    fun getLastSearchQuery(): String = profilePrefs()?.getString("last_search_query", null).orEmpty()

    fun saveAvatarBytes(bytes: ByteArray) {
        val file = avatarStorageFile ?: return
        file.writeBytes(bytes)
    }

    fun clearAvatarCache() {
        avatarStorageFile?.delete()
    }

    fun getAvatarFile(): File? = avatarStorageFile?.takeIf { it.exists() && it.length() > 0L }

    companion object {
        fun normalizeEmail(email: String?): String = email.orEmpty().trim().lowercase(Locale.ROOT)

        private fun accountKey(email: String): String = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(normalizeEmail(email).toByteArray(Charsets.UTF_8))
    }
}
