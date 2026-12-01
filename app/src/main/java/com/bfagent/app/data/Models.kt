package com.bfagent.app.data

import com.bfagent.app.glm.GlmClient

/** یک پیام در گفتگو؛ role یکی از "user" یا "assistant" است. */
data class ChatMessage(
    val role: String,
    val content: String,
    val time: Long = System.currentTimeMillis(),
)

/** یک گفتگوی کامل در تاریخچه. */
data class Conversation(
    val id: Long,
    var title: String,
    val messages: ArrayList<ChatMessage> = ArrayList(),
)

/** یک کار با یادآوری اختیاری. due = زمان هشدار (میلی‌ثانیه)؛ صفر یعنی بدون یادآوری. */
data class Task(
    val id: Long,
    val title: String,
    val due: Long = 0L,
    val repeatDaily: Boolean = false,
    val done: Boolean = false,
)

/** تنظیمات اتصال به GLM. کلید API فقط روی گوشی خودت ذخیره می‌شود. */
data class Settings(
    val apiKey: String = "",
    val endpoint: String = GlmClient.DEFAULT_ENDPOINT,
    val model: String = "glm-4-flash",
)
