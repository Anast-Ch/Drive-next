package com.example.myproject.data.repository

import com.example.myproject.data.local.AuthPreferences

// Local fixtures for the educational app; not production authentication.
object UserRepository {
    const val GOOGLE_EMAIL = "google.user@gmail.com"
    private const val MOCK_PASSWORD = "12345678"

    private data class MockUser(
        val email: String,
        val firstName: String,
        val lastName: String,
        val gender: String,
        val licenseNumber: String,
        val googleEmail: String? = null
    )

    private val users = listOf(
        MockUser("demo@drivenext.ru", "Иван", "Иванов", "Мужской", "1234567890", "ivanov@gmail.com"),
        MockUser("test@drivenext.ru", "Алексей", "Петров", "Мужской", "9876543210")
    ).associateBy { it.email }

    fun canLogin(preferences: AuthPreferences, email: String, password: String): Boolean {
        val normalized = AuthPreferences.normalizeEmail(email)
        if (normalized in users) return password == MOCK_PASSWORD
        // Preserve the existing simulated login for users who completed registration.
        return preferences.hasRegisteredProfile(normalized) && password.length >= 6
    }

    // Called after saveSession; never overwrite existing profile data.
    fun initializeProfile(preferences: AuthPreferences, email: String) {
        val normalized = AuthPreferences.normalizeEmail(email)
        if (preferences.getUserEmail() != normalized) return
        val user = users[normalized] ?: return
        if (preferences.getFirstName().isNullOrBlank() && preferences.getLastName().isNullOrBlank()) {
            preferences.saveProfile(user.firstName, user.lastName, user.gender)
        }
        if (preferences.getLicenseNumber().isNullOrBlank()) {
            preferences.saveLicenseNumber(user.licenseNumber)
        }
        if (preferences.getGoogleEmail().isNullOrBlank()) {
            user.googleEmail?.let { preferences.saveGoogleEmail(it) }
        }
    }
}
