package com.manuromero.smartfridge

import android.app.Application

/**
 * Punto de entrada de la aplicación.
 * Inicializa servicios globales y proveedores.
 */
class SmartFridgeApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Inicialización del cliente Supabase se realiza de forma lazy
        // en SupabaseClientProvider, no hace falta inicializarlo aquí.
    }
}
