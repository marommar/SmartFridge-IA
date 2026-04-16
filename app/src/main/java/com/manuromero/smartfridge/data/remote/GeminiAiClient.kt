package com.manuromero.smartfridge.data.remote

import android.graphics.Bitmap
import android.util.Base64
import com.manuromero.smartfridge.BuildConfig
import com.manuromero.smartfridge.domain.model.DetectedFood
import com.manuromero.smartfridge.domain.model.Receta
import com.manuromero.smartfridge.domain.model.TipoDieta
import com.manuromero.smartfridge.domain.repository.RecetaGeneradorRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Wrapper sobre Google Generative AI (Gemini) REST API para:
 *  1. Generación de recetas (texto).
 *  2. Detección de alimentos desde imágenes (multimodal / Vision).
 *
 * NOTA: Esta implementación usa HttpURLConnection nativo de Android y
 * Kotlinx Serialization para evitar conflictos de compatibilidad binaria
 * entre las librerías de Ktor (requerido por Supabase) y el AI SDK oficial.
 */
class GeminiAiClient : RecetaGeneradorRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    // ===================== RECETAS (TEXTO) =====================

    override suspend fun generarRecetas(
        ingredientes: List<String>,
        tipoDieta: TipoDieta?,
        tiempoMaximo: Int?,
        numeroRecetas: Int
    ): Result<List<Receta>> = runCatching {
        val prompt = buildRecipePrompt(ingredientes, tipoDieta, tiempoMaximo, numeroRecetas)
        val payload = buildRequestPayload(prompt = prompt, isVision = false)
        val responseJson = sendGenerateRequest(payload)
        val responseText = extractTextFromResponse(responseJson)
        parseRecetasFromResponse(responseText)
    }

    // ===================== ESCÁNER DE ALIMENTOS (VISION) =====================

    suspend fun detectarAlimentosDesdeImagen(bitmap: Bitmap): Result<List<DetectedFood>> = runCatching {
        val prompt = buildVisionPrompt()
        val payload = buildRequestPayload(prompt = prompt, bitmap = bitmap, isVision = true)
        val responseJson = sendGenerateRequest(payload)
        val responseText = extractTextFromResponse(responseJson)
        parseDetectedFoodsFromResponse(responseText)
    }

    // ===================== API REST CLIENT =====================

    private fun buildGenerationConfig(isVision: Boolean): JsonObject = buildJsonObject {
        put("responseMimeType", "application/json")
        put("temperature", if (isVision) 0.3 else 0.7)
        put("topK", if (isVision) 32 else 40)
        put("topP", if (isVision) 0.9 else 0.95)
        put("maxOutputTokens", 4096)
    }

    private fun buildRequestPayload(prompt: String, bitmap: Bitmap? = null, isVision: Boolean): String {
        return buildJsonObject {
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("parts", buildJsonArray {
                        // Imagen primero si está disponible (recomendado por Gemini para multimodalidad)
                        if (bitmap != null) {
                            val outputStream = ByteArrayOutputStream()
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
                            val base64String = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                            
                            add(buildJsonObject {
                                put("inlineData", buildJsonObject {
                                    put("mimeType", "image/jpeg")
                                    put("data", base64String)
                                })
                            })
                        }
                        // Texto después
                        add(buildJsonObject { put("text", prompt) })
                    })
                })
            })
            put("generationConfig", buildGenerationConfig(isVision))
        }.toString()
    }

    private suspend fun sendGenerateRequest(payload: String): String = withContext(Dispatchers.IO) {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${BuildConfig.GEMINI_API_KEY}")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.doOutput = true

        connection.outputStream.use { os ->
            os.write(payload.toByteArray())
        }

        val responseCode = connection.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            connection.inputStream.bufferedReader().use { it.readText() }
        } else {
            val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() }
            throw IllegalStateException("API Error ($responseCode): $errorText")
        }
    }

    private fun extractTextFromResponse(responseJson: String): String {
        val jsonObject = json.parseToJsonElement(responseJson).jsonObject
        val candidates = jsonObject["candidates"]?.jsonArray
        if (candidates.isNullOrEmpty()) throw IllegalStateException("La IA no devolvió candidatos")
        
        val firstCandidate = candidates[0].jsonObject
        val parts = firstCandidate["content"]?.jsonObject?.get("parts")?.jsonArray
        if (parts.isNullOrEmpty()) throw IllegalStateException("La IA no devolvió 'parts'")
        
        return parts[0].jsonObject["text"]?.jsonPrimitive?.content ?: throw IllegalStateException("La IA no devolvió texto")
    }

    // ===================== PROMPTS =====================

    private fun buildRecipePrompt(
        ingredientes: List<String>,
        tipoDieta: TipoDieta?,
        tiempoMaximo: Int?,
        numeroRecetas: Int
    ): String {
        val dietaFilter = tipoDieta?.let { "- Tipo de dieta: ${it.displayName}" } ?: ""
        val tiempoFilter = tiempoMaximo?.let { 
            "- Tiempo máximo de preparación: $it minutos" 
        } ?: "- Variedad de tiempos: Genera una receta rápida (<20 min), una media (20-40 min) y una más elaborada (>40 min) si es posible."

        return """
            Eres un chef experto y super creativo. Genera exactamente $numeroRecetas recetas distintas y variadas basadas en estos ingredientes disponibles:
            ${ingredientes.joinToString(", ")}
            
            Restricciones y preferencias:
            $dietaFilter
            $tiempoFilter
            - Intenta ofrecer opciones muy diferentes entre sí (por ejemplo: un entrante, un plato principal y algo ligero).
            - Incluye SIEMPRE la cantidad exacta y la unidad de medida al comienzo de cada ingrediente.
            - NUNCA uses comillas dobles (") dentro de los textos (títulos, ingredientes, pasos). Si necesitas citar algo, usa comillas simples (').
            
            IMPORTANTE: Responde EXCLUSIVAMENTE con un JSON array válido sin markdown ni texto adicional.
            Cada receta debe tener exactamente esta estructura:
            [
              {
                "titulo": "Tortilla de Patatas",
                "ingredientes": ["3 huevos", "500g de patatas", "1 cucharada de aceite"],
                "pasos": ["Paso 1: Pelar...", "Paso 2: Freír..."],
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

    private fun buildVisionPrompt(): String = """
        Analiza esta imagen. Puede ser una foto de un frigorífico/nevera abierta o un ticket/recibo de compra.
        
        Identifica TODOS los alimentos que puedas ver en la imagen.
        
        Para cada alimento detectado, estima:
        - nombre: nombre del alimento en español
        - cantidad: cantidad estimada (número)
        - unidad: unidad de medida (g, kg, ml, L, uds.)
        - categoria: una de estas categorías EXACTAS: LACTEOS, CARNES, FRUTAS, VERDURAS, CEREALES, BEBIDAS, OTROS
        
        IMPORTANTE: Responde EXCLUSIVAMENTE con un JSON array válido sin markdown ni texto adicional.
        Estructura exacta:
        [
          {
            "nombre": "Leche entera",
            "cantidad": 1.0,
            "unidad": "L",
            "categoria": "LACTEOS"
          }
        ]
        
        Si no detectas alimentos, devuelve un array vacío: []
    """.trimIndent()

    // ===================== PARSERS =====================

    private fun parseRecetasFromResponse(responseText: String): List<Receta> {
        val jsonString = extractJsonArray(responseText)
        return json.decodeFromString<List<Receta>>(jsonString)
    }

    private fun parseDetectedFoodsFromResponse(responseText: String): List<DetectedFood> {
        val jsonString = extractJsonArray(responseText)

        @kotlinx.serialization.Serializable
        data class DetectedFoodDto(
            val nombre: String,
            val cantidad: Float = 1f,
            val unidad: String = "uds.",
            val categoria: String = "OTROS"
        )

        val dtos = json.decodeFromString<List<DetectedFoodDto>>(jsonString)
        return dtos.map { dto ->
            DetectedFood(
                nombre = dto.nombre,
                cantidad = dto.cantidad,
                unidad = dto.unidad,
                categoria = dto.categoria,
                isSelected = true
            )
        }
    }

    private fun extractJsonArray(text: String): String {
        // Intentar extraer de bloque ```json ... ```
        val codeBlockRegex = Regex("```(?:json)?\\s*\\n?(\\[.*?])\\s*\\n?```", RegexOption.DOT_MATCHES_ALL)
        val codeBlockMatch = codeBlockRegex.find(text)
        if (codeBlockMatch != null) {
            return codeBlockMatch.groupValues[1]
        }

        val arrayRegex = Regex("\\[\\s*\\{.*\\}\\s*\\]", RegexOption.DOT_MATCHES_ALL)
        val arrayMatch = arrayRegex.find(text)
        if (arrayMatch != null) {
            return arrayMatch.value
        }

        return text.trim()
    }
}
