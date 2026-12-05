package com.example.myproject.data.repository

import android.content.Context
import android.net.Uri
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.remote.JpegImage
import com.example.myproject.data.remote.ProfileDto
import com.example.myproject.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object UserRepository {
    private val client get() = SupabaseProvider.client

    suspend fun restoreSession(): String? {
        client.auth.awaitInitialization()
        return client.auth.currentUserOrNull()?.email
    }

    suspend fun signIn(email: String, password: String) {
        client.auth.awaitInitialization()
        client.auth.signInWith(Email) {
            this.email = AuthPreferences.normalizeEmail(email)
            this.password = password
        }
    }

    suspend fun signUp(email: String, password: String) {
        client.auth.awaitInitialization()
        if (client.auth.currentSessionOrNull() != null) {
            client.auth.signOut()
        }

        client.auth.signUpWith(Email) {
            this.email = AuthPreferences.normalizeEmail(email)
            this.password = password
        }
        check(client.auth.currentUserOrNull()?.email != null) {
            "No session after sign-up; check email confirmation settings"
        }
    }

    suspend fun signOut(context: Context) {
        client.auth.signOut()
        AuthPreferences(context).clearSession()
    }

    fun currentUserId(): String = checkNotNull(client.auth.currentUserOrNull()?.id)

    suspend fun getProfile(): ProfileDto? {
        val id = currentUserId()
        return client.from("profiles").select {
            filter { eq("id", id) }
        }.decodeList<ProfileDto>().singleOrNull()
    }

    suspend fun syncProfile(context: Context): Boolean {
        val email = checkNotNull(client.auth.currentUserOrNull()?.email)
        val profile = getProfile()
        val preferences = AuthPreferences(context)

        if (profile == null) {
            preferences.clearSession()
            return false
        }

        preferences.setActiveEmail(email)
        preferences.saveProfile(profile.firstName, profile.lastName, profile.gender)
        preferences.saveLicenseNumber(profile.licenseNumber)

        try {
            if (profile.avatarPath == null) {
                preferences.clearAvatarCache()
            } else {
                val bytes = client.storage.from("avatars").downloadAuthenticated(profile.avatarPath)
                withContext(Dispatchers.IO) { preferences.saveAvatarBytes(bytes) }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
        return true
    }

    suspend fun registerProfile(
        context: Context,
        firstName: String,
        lastName: String,
        gender: String,
        birthDate: String,
        licenseNumber: String,
        licenseIssueDate: String,
        licenseUri: Uri,
        passportUri: Uri,
        avatarUri: Uri?
    ) {
        val id = currentUserId()

        if (getProfile() != null) {
            syncProfile(context)
            return
        }

        val licensePath = "$id/license.jpg"
        val passportPath = "$id/passport.jpg"
        val avatarPath = avatarUri?.let { "$id/avatar.jpg" }
        val documents = client.storage.from("driver-documents")
        val avatars = client.storage.from("avatars")

        try {
            val license = JpegImage.read(context, licenseUri, 2048)
            val passport = JpegImage.read(context, passportUri, 2048)

            documents.upload(licensePath, license) {
                upsert = true
                contentType = ContentType.Image.JPEG
            }
            documents.upload(passportPath, passport) {
                upsert = true
                contentType = ContentType.Image.JPEG
            }

            if (avatarUri != null && avatarPath != null) {
                val avatar = JpegImage.read(context, avatarUri, 480)
                avatars.upload(avatarPath, avatar) {
                    upsert = true
                    contentType = ContentType.Image.JPEG
                }
            }

            val profile = ProfileDto(
                id, firstName, lastName, gender, birthDate, licenseNumber,
                licenseIssueDate, licensePath, passportPath, avatarPath
            )
            client.from("profiles").insert(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            try {
                if (getProfile() != null) {
                    syncProfile(context)
                    return
                }
                documents.delete(listOf(licensePath, passportPath))
                if (avatarPath != null) avatars.delete(listOf(avatarPath))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            }
            throw e
        }

        check(syncProfile(context))
    }

    suspend fun updateAvatar(context: Context, uri: Uri) {
        val id = currentUserId()
        val path = "$id/avatar.jpg"
        val bytes = JpegImage.read(context, uri, 480)

        client.storage.from("avatars").upload(path, bytes) {
            upsert = true
            contentType = ContentType.Image.JPEG
        }
        client.from("profiles").update({ set("avatar_path", path) }) {
            filter { eq("id", id) }
        }

        withContext(Dispatchers.IO) { AuthPreferences(context).saveAvatarBytes(bytes) }
    }
}
