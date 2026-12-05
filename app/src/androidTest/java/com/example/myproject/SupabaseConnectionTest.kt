package com.example.myproject

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myproject.data.remote.SupabaseProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SupabaseConnectionTest {
    @Test
    fun signInAndReadDatabase() = runBlocking {
        val arguments = InstrumentationRegistry.getArguments()
        val testEmail = arguments.getString("supabaseTestEmail").orEmpty()
        val testPassword = arguments.getString("supabaseTestPassword").orEmpty()
        assumeTrue("Provide credentials of a disposable test account", testEmail.isNotBlank() && testPassword.isNotBlank())

        withTimeout(60_000) {
            val client = SupabaseProvider.client
            client.auth.signInWith(Email) {
                email = testEmail
                password = testPassword
            }

            try {
                val userId = client.auth.currentUserOrNull()?.id
                assertNotNull(userId)
                val profiles = client.from("profiles").select().decodeList<JsonObject>()
                assertTrue(profiles.all { it["id"]?.jsonPrimitive?.content == userId })
                val cars = client.from("cars").select().decodeList<JsonObject>()
                assertTrue(cars.all { it["status"]?.jsonPrimitive?.content == "PUBLISHED" || it["owner_id"]?.jsonPrimitive?.content == userId })
            } finally {
                client.auth.signOut()
            }
        }
    }
}
