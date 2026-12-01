package com.bfagent.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bfagent.app.data.ChatMessage
import com.bfagent.app.data.ChatRepo
import com.bfagent.app.data.Conversation
import com.bfagent.app.data.Settings
import com.bfagent.app.data.SettingsRepo
import com.bfagent.app.data.Task
import com.bfagent.app.data.TaskRepo
import com.bfagent.app.glm.GlmClient
import com.bfagent.app.reminders.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val SYSTEM_PROMPT = """
تو «ایجنت من» هستی؛ دستیار هوشمند شخصیِ فارسی‌زبانِ کاربر.
کوتاه، دقیق و دوستانه به فارسی پاسخ بده.
برای برنامه‌ریزی کارها گام‌به‌گام راهنمایی کن و اگر سؤال کاربر مبهم است، یک سؤال شفاف‌سازی کوتاه بپرس.
از Markdown ساده (فهرست و بولد) استفاده کن، اما جدول HTML ننویس.
"""

class AgentViewModel(app: Application) : AndroidViewModel(app) {

    private val chatRepo = ChatRepo(app)
    private val taskRepo = TaskRepo(app)
    private val settingsRepo = SettingsRepo(app)

    var settings: Settings by mutableStateOf(settingsRepo.load() ?: Settings())
        private set

    val conversations: ArrayList<Conversation> = chatRepo.load()

    var currentConvId: Long? by mutableStateOf(conversations.firstOrNull()?.id)
        private set

    var chatRev: Int by mutableIntStateOf(0)
        private set

    var busy: Boolean by mutableStateOf(false)
        private set

    val tasks: ArrayList<Task> = taskRepo.load()

    var tasksRev: Int by mutableIntStateOf(0)
        private set

    private fun newConversation(): Conversation =
        Conversation(System.currentTimeMillis(), "گفتگوی جدید", ArrayList())

    private fun persistChat() = chatRepo.save(conversations)
    private fun persistTasks() = taskRepo.save(tasks)

    fun currentConv(): Conversation? = conversations.firstOrNull { it.id == currentConvId }

    fun newChat() {
        val conv = newConversation()
        conversations.add(0, conv)
        currentConvId = conv.id
        chatRev++
        persistChat()
    }

    fun switchConv(id: Long) {
        currentConvId = id
        chatRev++
    }

    fun deleteConv(id: Long) {
        conversations.removeAll { it.id == id }
        if (currentConvId == id) currentConvId = conversations.firstOrNull()?.id
        chatRev++
        persistChat()
    }

    fun send(text: String) {
        val conv = currentConv() ?: run {
            newChat()
            currentConv()
        } ?: return

        conv.messages.add(ChatMessage("user", text))
        if (conv.title == "گفتگوی جدید") conv.title = text.take(28)
        chatRev++
        persistChat()

        busy = true
        val s = settings
        viewModelScope.launch {
            val history = ArrayList<GlmClient.Msg>()
            history.add(GlmClient.Msg("system", SYSTEM_PROMPT.trimIndent()))
            conv.messages.forEach { history.add(GlmClient.Msg(it.role, it.content)) }

            val reply = if (s.apiKey.isBlank()) {
                "⚠️ هنوز کلید API را وارد نکرده‌ای. به تب «تنظیمات» برو و کلید رایگان GLM را ذخیره کن."
            } else {
                try {
                    withContext(Dispatchers.IO) {
                        GlmClient.chat(s.endpoint, s.apiKey, s.model, history)
                    }
                } catch (e: Exception) {
                    "⚠️ خطا در ارتباط با سرور: ${e.message ?: "نامشخص"}"
                }
            }

            conv.messages.add(ChatMessage("assistant", reply))
            chatRev++
            busy = false
            persistChat()
        }
    }

    fun testConnection(apiKey: String, endpoint: String, model: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = try {
                withContext(Dispatchers.IO) {
                    GlmClient.chat(
                        endpoint, apiKey, model,
                        listOf(GlmClient.Msg("user", "سلام! فقط بنویس: آماده‌ام")),
                    )
                }
            } catch (e: Exception) {
                "⚠️ اتصال ناموفق: ${e.message ?: "نامشخص"}"
            }
            onResult(result)
        }
    }

    // ---------- کارها و یادآوری‌ها ----------

    fun addTask(title: String, due: Long?, repeatDaily: Boolean) {
        val task = Task(
            id = System.currentTimeMillis(),
            title = title,
            due = due ?: 0L,
            repeatDaily = repeatDaily,
        )
        tasks.add(task)
        tasksRev++
        persistTasks()
        if (task.due > 0L) ReminderScheduler.schedule(getApplication(), task)
    }

    fun toggleTask(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index < 0) return
        tasks[index] = task.copy(done = !task.done)
        if (tasks[index].done) ReminderScheduler.cancel(getApplication(), tasks[index])
        tasksRev++
        persistTasks()
    }

    fun deleteTask(task: Task) {
        tasks.removeAll { it.id == task.id }
        ReminderScheduler.cancel(getApplication(), task)
        tasksRev++
        persistTasks()
    }

    fun saveSettings(apiKey: String, endpoint: String, model: String) {
        settings = Settings(apiKey = apiKey.trim(), endpoint = endpoint.trim(), model = model.trim())
        settingsRepo.save(settings)
    }
}
