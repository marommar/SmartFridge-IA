package com.manuromero.smartfridge.data.remote

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import com.manuromero.smartfridge.BuildConfig
import com.manuromero.smartfridge.domain.model.Receta
import com.manuromero.smartfridge.domain.model.TipoDieta
import com.manuromero.smartfridge.domain.repository.RecetaGeneradorRepository
import kotlinx.serialization.json.Json

/**
 * Wrapper sobre Google Generative AI (Gemini) para generación de recetas.
 * Implementa la interfaz RecetaGeneradorRepository para agnosticismo de proveedor.
 *
 * Si se desea cambiar a OpenAI o similar, basta con crear otra implementación
 * de RecetaGeneradorRepository y sustituir la inyección.
 */
class GeminiAiClient : RecetaGeneradorRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                temperature = 0.7f
                topK = 40
                topP = 0.95f
                maxOutputTokens = 4096
            }
        )
    }

    override suspend fun generarRecetas(
        ingredientes: List<String>,
        tipoDieta: TipoDieta?,
        tiempoMaximo: Int?,
        numeroRecetas: Int
    ): Result<List<Receta>> = runCatching {
        val prompt = buildPrompt(ingredientes, tipoDieta, tiempoMaximo, numeroRecetas)
        val response = generativeModel.generateContent(prompt)
        val responseText = response.text ?: throw IllegalStateException("La IA no devolvió respuesta")

        parseRecetasFromResponse(responseText)
    }

    private fun buildPrompt(
        ingredientes: List<String>,
        tipoDieta: TipoDieta?,
        tiempoMaximo: Int?,
        numeroRecetas: Int
    ): String {
        val dietaFilter = tipoDieta?.let { "- Tipo de dieta: ${it.displayName}" } ?: ""
        val tiempoFilter = tiempoMaximo?.let { "- Tiempo máximo de preparación: $it minutos" } ?: ""

        return """
            Eres un chef experto. Genera exactamente $numeroRecetas recetas basadas en estos ingredientes disponibles:
            ${ingredientes.joinToString(", ")}
            
            Restricciones:
            $dietaFilter
            $tiempoFilter
            
            IMPORTANTE: Responde EXCLUSIVAMENTE con un JSON array válido sin markdown ni texto adicional.
            Cada receta debe tener exactamente esta estructura:
            [
              {
                "titulo": "Nombre de la receta",
                "ingredientes": ["ingrediente 1", "ingrediente 2"],
                "pasos": ["Paso 1: ...", "Paso 2: ..."],
                "tiempoEstimado": 30,
                "tipoDieta": "Omnívora",
                "calorias": 350.0,
                "proteinas": 25.0,
                "carbohidratos": 40.0,
                "grasas": 12.0
              }
            ]
            
            Asegúrate de que:
            - Los pasos sean claros y detallados
            - Las calorías y macros sean estimaciones razonables
            - Priorices el uso de los ingredientes disponibles
            - Los títulos sean creativos y atractivos
        """.trimIndent()
    }

    private fun parseRecetasFromResponse(responseText: String): List<Receta> {
        // Extraer el JSON del response (puede venir como bloque de código markdown)
        val jsonString = extractJsonArray(responseText)
        return json.decodeFromString<List<Receta>>(jsonString)
    }

    /**
     * Extrae un JSON array de la respuesta, manejando el caso
     * de que la IA envuelva el JSON en bloques de código markdown.
     */
    private fun extractJsonArray(text: String): String {
        // Intentar extraer de bloque ```json ... ```
        val codeBlockRegex = Regex("```(?:json)?\\s*\\n?(\\[.*?])\\s*\\n?```", RegexOption.DOT_MATCHES_ALL)
        val codeBlockMatch = codeBlockRegex.find(text)
        if (codeBlockMatch != null) {
            return codeBlockMatch.groupValues[1]
        }

        // Intentar encontrar directamente el JSON array
        val arrayRegex = Regex("\\[\\s*\\{.*}\\s*]", RegexOption.DOT_MATCHES_ALL)
        val arrayMatch = arrayRegex.find(text)
        if (arrayMatch != null) {
            return arrayMatch.value
        }

        // Último recurso: devolver el texto tal cual
        return text.trim()
    }
}
