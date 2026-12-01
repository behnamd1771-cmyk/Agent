package com.bfagent.app.glm

import com.google.gson.Gson
import com.google.gson.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * کلاینت سادهٔ GLM (سازگار با open.bigmodel.cn و api.z.ai).
 * مدل glm-4-flash در bigmodel رایگان است؛ کلید API را در تب «تنظیمات» وارد کن.
 */
object GlmClient {

    const val DEFAULT_ENDPOINT = "https://open.bigmodel.cn/api/paas/v4/chat/completions"
    const val ZAI_ENDPOINT = "https://api.z.ai/api/paas/v4/chat/completions"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    data class Msg(val role: String, val content: String)

    /** یک درخواست هم‌زمان (blocking) — از داخل Dispatchers.IO صدا زده شود. */
    fun chat(endpoint: String, apiKey: String, model: String, messages: List<Msg>): String {
        val payload = gson.toJson(
            mapOf(
                "model" to model,
                "messages" to messages,
                "temperature" to 0.7,
                "max_tokens" to 2048,
            )
        )
        val request = Request.Builder()
            .url(endpoint.trim())
            .header("Authorization", "Bearer $apiKey")
            .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException("کد ${response.code} — ${body.take(200)}")
            }
            val root = gson.fromJson(body, JsonObject::class.java)
                ?: throw IOException("پاسخ نامعتبر از سرور")
            val choices = root.getAsJsonArray("choices")
                ?: throw IOException("پاسخ فاقد choices است")
            if (choices.size() == 0) throw IOException("پاسخ خالی از سرور")
            val message = choices[0].asJsonObject.get("message")?.asJsonObject
                ?: throw IOException("پاسخ فاقد message است")
            return message.get("content")?.asString
                ?: throw IOException("محتوای پاسخ یافت نشد")
        }
    }
}
