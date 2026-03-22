package com.manuromero.smartfridge.data.supabase

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import com.manuromero.smartfridge.BuildConfig

/**
 * Singleton que provee el cliente Supabase.
 * Wrapper intermedio para agnosticismo de dependencias —
 * si cambiamos de backend, solo editamos este archivo.
 */
object SupabaseClientProvider {

    private var client: SupabaseClient? = null

    fun getClient(): SupabaseClient {
        return client ?: createClient().also { client = it }
    }

    private fun createClient(): SupabaseClient {
        return createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }

    /**
     * Resetea el cliente (útil para logout/reinicio).
     */
    fun reset() {
        client = null
    }
}
