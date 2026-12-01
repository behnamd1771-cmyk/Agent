package com.bfagent.app.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

/** نگه‌داری داده‌ها به‌صورت JSON در حافظهٔ داخلی — بدون وابستگی اضافه و بدون خطای نسخه. */
private fun fileOf(ctx: Context, name: String) = File(ctx.filesDir, name)

class ChatRepo(ctx: Context) {
    private val file = fileOf(ctx, "chats.json")
    private val gson = Gson()

    fun load(): ArrayList<Conversation> = try {
        val text = if (file.exists()) file.readText() else ""
        if (text.isBlank()) ArrayList()
        else gson.fromJson(text, object : TypeToken<ArrayList<Conversation>>() {}.type)
    } catch (e: Exception) {
        ArrayList()
    }

    fun save(list: List<Conversation>) {
        try {
            file.writeText(gson.toJson(list))
        } catch (_: Exception) {
        }
    }
}

class TaskRepo(ctx: Context) {
    private val file = fileOf(ctx, "tasks.json")
    private val gson = Gson()

    fun load(): ArrayList<Task> = try {
        val text = if (file.exists()) file.readText() else ""
        if (text.isBlank()) ArrayList()
        else gson.fromJson(text, object : TypeToken<ArrayList<Task>>() {}.type)
    } catch (e: Exception) {
        ArrayList()
    }

    fun save(list: List<Task>) {
        try {
            file.writeText(gson.toJson(list))
        } catch (_: Exception) {
        }
    }
}

class SettingsRepo(ctx: Context) {
    private val file = fileOf(ctx, "settings.json")
    private val gson = Gson()

    fun load(): Settings? = try {
        val text = if (file.exists()) file.readText() else ""
        if (text.isBlank()) null else gson.fromJson(text, Settings::class.java)
    } catch (e: Exception) {
        null
    }

    fun save(settings: Settings) {
        try {
            file.writeText(gson.toJson(settings))
        } catch (_: Exception) {
        }
    }
}
