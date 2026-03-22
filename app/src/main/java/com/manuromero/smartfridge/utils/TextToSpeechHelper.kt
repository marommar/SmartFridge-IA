package com.manuromero.smartfridge.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Wrapper sobre Android TTS para lectura de recetas en voz alta.
 * Principio de agnosticismo: encapsula TTS para facilitar sustitución futura.
 */
class TextToSpeechHelper(context: Context) {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("es", "ES")
                isInitialized = true
            }
        }
    }

    fun speak(text: String) {
        if (!isInitialized) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "recipe_step")
    }

    fun stop() {
        tts?.stop()
    }

    fun isSpeaking(): Boolean {
        return tts?.isSpeaking ?: false
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        isInitialized = false
    }
}
