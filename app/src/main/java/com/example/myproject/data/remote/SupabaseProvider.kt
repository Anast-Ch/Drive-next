package com.example.myproject.data.remote

import com.example.myproject.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseProvider {
    val client: SupabaseClient by lazy {
        val url = BuildConfig.SUPABASE_URL
        val key = BuildConfig.SUPABASE_PUBLISHABLE_KEY

        require(url.startsWith("https://")) { "Set SUPABASE_URL in local.properties" }
        require(key.startsWith("sb_publishable_")) {
            "Set SUPABASE_PUBLISHABLE_KEY in local.properties (never use a secret key)"
        }

        createSupabaseClient(
            supabaseUrl = url.trimEnd('/'),
            supabaseKey = key
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }
}
