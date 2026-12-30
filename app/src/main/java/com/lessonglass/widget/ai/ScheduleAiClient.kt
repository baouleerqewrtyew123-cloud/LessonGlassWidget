package com.lessonglass.widget.ai

import com.lessonglass.widget.data.AiProvider
import com.lessonglass.widget.data.AiSettings
import com.lessonglass.widget.data.Schedule
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException

/**
 * Blocking HTTP client. Call it from Dispatchers.IO.
 * Supports native Google Gemini generateContent and OpenAI-compatible /chat/completions.
 */
object ScheduleAiClient {
    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 180_000

    private const val SYSTEM_PROMPT = """Ты — точный парсер школьного расписания уроков по фотографиям.
Извлекай только то, что реально видно на изображениях. Не придумывай уроки, дни, кабинеты или учителей.

Верни СТРОГО один JSON-объект без markdown, без комментариев и без текста вокруг, строго по схеме:
{
  "days": [
    {
      "day": "monday",
      "lessons": [
        {"start": "08:30", "end": "09:15", "subject": "Алгебра", "room": "204", "teacher": "Иванова И.И."}
      ]
    }
  ]
}

Правила:
- day: только одно из monday, tuesday, wednesday, thursday, friday, saturday, sunday.
- Если на фото несколько дней или страниц, объедини их в один массив days.
- Время в 24-часовом формате HH:mm. Если видно начало и конец — используй их. Если видно начало и продолжительность — вычисли конец. Если время не читается — пропусти этот урок.
- subject: название предмета как на фото; можно аккуратно сократить длинные подписи, не меняя смысл.
- room: только номер или название кабинета (без слов «кабинет» обязательно). teacher: ФИО учителя, если видно.
- Не добавляй пустые дни. Убирай точные дубликаты. Сортируй уроки каждого дня по времени начала.
- Если расписание не читается или на фото нет уроков, верни {"days": []}."""

    private const val USER_PROMPT =
        "Распознай расписание уроков на прикреплённых фото и верни JSON по заданной схеме."

    fun recognize(settings: AiSettings, images: List<PreparedImage>): Schedule {
        if (images.isEmpty()) throw AiException("Добавьте хотя бы одно фото расписания.")

        val provider = settings.activeProvider
        val profile = settings.activeProfile
        val key = profile.apiKey.trim()
        val model = profile.model.trim().ifEmpty { provider.defaultModel }
        val baseUrl = profile.baseUrl.trim().trimEnd('/').ifEmpty { provider.defaultBaseUrl }

        if (provider.keyRequired && key.isEmpty()) {
            throw AiException(
                "Не указан API-ключ для ${provider.title}. Откройте «Настройки» и добавьте ключ.",
            )
        }

        val raw = when (provider) {
            AiProvider.GEMINI -> callGemini(baseUrl, key, model, images)
            else -> callOpenAiCompatible(provider, baseUrl, key, model, images)
        }
        return AiScheduleParser.parse(raw)
    }

    private fun callGemini(
        baseUrl: String,
        apiKey: String,
        model: String,
        images: List<PreparedImage>,
    ): String {
        val root = baseUrl
            .removeSuffix("/v1beta")
            .removeSuffix("/v1")
            .trimEnd('/')
        val cleanModel = model.removePrefix("models/")
        val encodedModel = URLEncoder.encode(cleanModel, "UTF-8")
        val url = "$root/v1beta/models/$encodedModel:generateContent"

        val parts = JSONArray()
        parts.put(JSONObject().put("text", USER_PROMPT))
        images.forEach { image ->
            parts.put(
                JSONObject().put(
                    "inline_data",
                    JSONObject()
                        .put("mime_type", image.mimeType)
                        .put("data", image.base64),
                ),
            )
        }

        val body = JSONObject()
            .put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", SYSTEM_PROMPT)),
                ),
            )
            .put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", parts),
                ),
            )
            .put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0)
                    .put("responseMimeType", "application/json"),
            )

        val response = postJson(
            url = url,
            headers = mapOf("x-goog-api-key" to apiKey),
            body = body.toString(),
        )
        return parseGeminiResponse(response)
    }

    private fun parseGeminiResponse(response: String): String {
        val root = JSONObject(response)
        root.optJSONObject("error")?.let { error ->
            throw AiException("Gemini: ${error.optString("message").ifBlank { "ошибка API" }}")
        }

        val candidates = root.optJSONArray("candidates")
        val first = candidates?.optJSONObject(0)
        val parts = first?.optJSONObject("content")?.optJSONArray("parts")
        val text = StringBuilder()
        if (parts != null) {
            for (index in 0 until parts.length()) {
                val partText = parts.optJSONObject(index)?.optString("text").orEmpty()
                if (partText.isNotEmpty()) text.append(partText)
            }
        }
        val result = text.toString().trim()
        if (result.isNotEmpty()) return result

        val blockReason = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
        val finishReason = first?.optString("finishReason").orEmpty()
        val reason = when {
            blockReason.isNotBlank() -> "запрос заблокирован ($blockReason)"
            finishReason.isNotBlank() -> "модель остановилась ($finishReason)"
            else -> "пустой ответ"
        }
        throw AiException("Gemini не вернул расписание: $reason. Попробуйте другое фото или модель.")
    }

    private fun callOpenAiCompatible(
        provider: AiProvider,
        baseUrl: String,
        apiKey: String,
        model: String,
        images: List<PreparedImage>,
    ): String {
        val url = chatEndpoint(baseUrl)

        val content = JSONArray()
        content.put(JSONObject().put("type", "text").put("text", USER_PROMPT))
        images.forEach { image ->
            content.put(
                JSONObject()
                    .put("type", "image_url")
                    .put(
                        "image_url",
                        JSONObject().put(
                            "url",
                            "data:${image.mimeType};base64,${image.base64}",
                        ),
                    ),
            )
        }

        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", SYSTEM_PROMPT))
            .put(JSONObject().put("role", "user").put("content", content))

        val body = JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("stream", false)

        val headers = linkedMapOf<String, String>()
        if (apiKey.isNotEmpty()) headers["Authorization"] = "Bearer $apiKey"
        if (provider == AiProvider.OPENROUTER) {
            headers["HTTP-Referer"] =
                "https://github.com/baouleerqewrtyew123-cloud/LessonGlassWidget"
            headers["X-Title"] = "Lesson Glass Widget"
        }

        val response = postJson(url, headers, body.toString())
        return parseOpenAiResponse(response)
    }

    private fun parseOpenAiResponse(response: String): String {
        val root = JSONObject(response)
        root.optJSONObject("error")?.let { error ->
            val message = error.optString("message").ifBlank { error.toString() }
            throw AiException("API: $message")
        }

        val choice = root.optJSONArray("choices")?.optJSONObject(0)
            ?: throw AiException("API вернул пустой ответ без choices.")
        val message = choice.optJSONObject("message")
        val content = message?.opt("content")
        val text = when (content) {
            is String -> content
            is JSONArray -> buildList {
                for (index in 0 until content.length()) {
                    val part = content.optJSONObject(index)
                    val value = if (part != null) {
                        part.optString("text").ifBlank { part.optString("content") }
                    } else {
                        content.opt(index) as? String ?: ""
                    }
                    if (value.isNotBlank()) add(value)
                }
            }.joinToString("\n")
            else -> ""
        }.trim()

        if (text.isEmpty()) {
            val refusal = message?.optString("refusal").orEmpty()
            throw AiException(
                if (refusal.isNotBlank()) {
                    "Модель отказалась обработать запрос: $refusal"
                } else {
                    "Модель вернула пустой ответ. Попробуйте другую модель или более чёткое фото."
                },
            )
        }
        return text
    }

    private fun chatEndpoint(baseUrl: String): String {
        val trimmed = baseUrl.trim().trimEnd('/')
        return when {
            trimmed.endsWith("/chat/completions") -> trimmed
            Regex(""".*/v\d+$""").matches(trimmed) -> "$trimmed/chat/completions"
            trimmed.endsWith("/openai") -> "$trimmed/chat/completions"
            else -> "$trimmed/v1/chat/completions"
        }
    }

    private fun postJson(
        url: String,
        headers: Map<String, String>,
        body: String,
    ): String {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                headers.forEach { (name, value) -> setRequestProperty(name, value) }
            }
            connection.outputStream.use { stream ->
                stream.write(body.toByteArray(Charsets.UTF_8))
                stream.flush()
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw AiException(httpError(code, text))
            return text
        } catch (error: AiException) {
            throw error
        } catch (error: SocketTimeoutException) {
            throw AiException("Превышено время ожидания ответа API. Попробуйте ещё раз.")
        } catch (error: UnknownHostException) {
            throw AiException("Не удалось подключиться к API. Проверьте интернет и Base URL.")
        } catch (error: MalformedURLException) {
            throw AiException("Некорректный Base URL: ${error.message ?: "проверьте адрес"}")
        } catch (error: IOException) {
            throw AiException("Сетевая ошибка: ${error.message ?: "нет соединения"}")
        } catch (error: Exception) {
            throw AiException("Ошибка запроса: ${error.message ?: "неизвестная ошибка"}")
        } finally {
            connection?.disconnect()
        }
    }

    private fun httpError(code: Int, body: String): String {
        val parsed = runCatching {
            JSONObject(body).optJSONObject("error")?.optString("message")
        }.getOrNull()?.takeIf { it.isNotBlank() }
        val cleaned = (parsed ?: body).replace(Regex("\\s+"), " ").trim().take(320)
        val hint = when (code) {
            400 -> "Проверьте модель, Base URL и поддержку изображений. "
            401, 403 -> "Проверьте API-ключ и доступ к модели. "
            404 -> "Модель или endpoint не найдены. "
            413 -> "Фото слишком большие. "
            429 -> "Лимит запросов или закончился баланс API. "
            in 500..599 -> "Сервер API временно недоступен. "
            else -> ""
        }
        return "$hint[HTTP $code]${if (cleaned.isNotEmpty()) " $cleaned" else ""}"
    }
}
