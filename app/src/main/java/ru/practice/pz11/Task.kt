package ru.practice.pz11

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

internal data class Task(val id: String, val title: String, val completed: Boolean = false)

internal class TaskStorage(context: Context) {
    private val preferences = context.getSharedPreferences("task_list", Context.MODE_PRIVATE)

    fun load(): List<Task> {
        val records = JSONArray(preferences.getString("tasks", "[]"))
        return List(records.length()) { index ->
            val record = records.getJSONObject(index)
            Task(record.getString("id"), record.getString("title"), record.getBoolean("completed"))
        }
    }

    fun save(tasks: List<Task>) {
        val records = JSONArray()
        tasks.forEach { task ->
            records.put(JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("completed", task.completed)
            })
        }
        preferences.edit().putString("tasks", records.toString()).apply()
    }
}
