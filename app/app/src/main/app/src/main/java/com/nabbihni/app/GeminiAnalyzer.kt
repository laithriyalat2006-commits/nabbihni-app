package com.nabbihni.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class AiDecision(
    val important: Boolean,
    val title: String,
    val summary: String
)

object GeminiAnalyzer {
    private val client = OkHttpClient()

    private const val SYSTEM_PROMPT = """
أنت مساعد ذكي لطالب جامعي يفلتر إشعارات Microsoft Teams.
الرسائل المهمة فقط: كويز، امتحان، واجب أو تسليم، تغيير موعد أو قاعة، إلغاء أو تأجيل محاضرة، إعلان رسمي.
الرسائل غير المهمة: دردشة، تحيات، مزاح، أسئلة جانبية.

أعد JSON فقط بهذا الشكل:
{"important": true, "title": "عنوان قصير", "summary": "ملخص سطر واحد"}
"""

    suspend fun analyze(apiKey: String, sender: String, text: String): AiDecision? =
        withContext(Dispatchers.IO) {
            if (apiKey.isBlank()) return@withContext null

            val endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${apiKey.trim()}"

            val payload = JSONObject().apply {
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", SYSTEM_PROMPT)))
                })
                put("contents", JSONArray().put(JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", "المرسل: $sender\nالرسالة: $text")))
                }))
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put("temperature", 0.1)
                })
            }

            val req = Request.Builder()
                .url(endpoint)
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@withContext null
                val body = res.body?.string() ?: return@withContext null

                val rawJson = JSONObject(body)
                    .optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                    ?: return@withContext null

                val parsed = JSONObject(rawJson)
                AiDecision(
                    important = parsed.optBoolean("important", false),
                    title = parsed.optString("title", "تنبيه مهم من Teams"),
                    summary = parsed.optString("summary", text)
                )
            }
        }
}
