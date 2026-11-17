package com.example.myproject.data.local

import android.content.Context
import android.net.Uri
import java.io.File

class AuthPreferences(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val avatarStorageFile: File
        get() = File(appContext.filesDir, AVATAR_FILE_NAME)

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getUserEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun getEmailOrDefault(): String = getUserEmail()?.takeIf { it.isNotBlank() } ?: DEFAULT_EMAIL

    fun saveSession(token: String, email: String? = null) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_EMAIL)
            .apply()
        avatarStorageFile.delete()
    }

    fun saveProfile(firstName: String, lastName: String, gender: String) {
        prefs.edit()
            .putString(KEY_FIRST_NAME, firstName)
            .putString(KEY_LAST_NAME, lastName)
            .putString(KEY_GENDER, gender)
            .apply()
    }

    fun getFirstName(): String? = prefs.getString(KEY_FIRST_NAME, null)

    fun getLastName(): String? = prefs.getString(KEY_LAST_NAME, null)

    fun getFullName(): String {
        val fullName = listOfNotNull(getFirstName(), getLastName())
            .filter { it.isNotBlank() }
            .joinToString(separator = " ")
        return fullName.ifBlank { DEFAULT_FULL_NAME }
    }

    fun getGenderOrDefault(): String =
        prefs.getString(KEY_GENDER, null)?.takeIf { it.isNotBlank() } ?: DEFAULT_GENDER

    fun saveLastSearchQuery(query: String) {
        prefs.edit().putString(KEY_LAST_SEARCH_QUERY, query).apply()
    }

    fun getLastSearchQuery(): String = prefs.getString(KEY_LAST_SEARCH_QUERY, null).orEmpty()

    fun saveAvatarFromUri(uri: Uri): Boolean {
        return try {
            val input = appContext.contentResolver.openInputStream(uri) ?: return false
            input.use { source ->
                avatarStorageFile.outputStream().use { target -> source.copyTo(target) }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getAvatarFile(): File? = avatarStorageFile.takeIf { it.exists() && it.length() > 0L }

    companion object {
        private const val PREFS_NAME = "auth_prefs"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_EMAIL = "auth_email"
        private const val KEY_FIRST_NAME = "profile_first_name"
        private const val KEY_LAST_NAME = "profile_last_name"
        private const val KEY_GENDER = "profile_gender"
        private const val KEY_LAST_SEARCH_QUERY = "last_search_query"
        private const val AVATAR_FILE_NAME = "user_avatar.jpg"
        private const val DEFAULT_FULL_NAME = "Иван Иванов"
        private const val DEFAULT_EMAIL = "ivanov@mtuci.ru"
        private const val DEFAULT_GENDER = "Мужской"
    }
}
