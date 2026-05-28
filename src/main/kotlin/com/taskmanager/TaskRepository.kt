package com.taskmanager

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.File
import java.time.LocalDateTime

class TaskRepository {
    private val tasks = mutableListOf<Task>()
    private var nextId = 1
    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeAdapter())
        .setPrettyPrinting()
        .create()

    fun addTask(title: String, description: String, priority: Int): Task {
        val task = Task(
            id = nextId++,
            title = title,
            description = description,
            priority = priority.coerceIn(1, 5)
        )
        tasks.add(task)
        return task
    }

    fun getAllTasks(): List<Task> = tasks.sortedBy { it.id }

    fun getTaskById(id: Int): Task? = tasks.find { it.id == id }

    fun updateTask(id: Int, title: String?, description: String?, priority: Int?, isDone: Boolean?): Boolean {
        val task = getTaskById(id) ?: return false
        title?.let { task.title = it }
        description?.let { task.description = it }
        priority?.let { task.priority = it.coerceIn(1, 5) }
        isDone?.let { task.isDone = it }
        return true
    }

    fun deleteTask(id: Int): Boolean {
        return tasks.removeIf { it.id == id }
    }

    fun searchTasks(query: String): List<Task> {
        val q = query.lowercase()
        return tasks.filter {
            it.title.lowercase().contains(q) ||
            it.description.lowercase().contains(q)
        }
    }

    fun searchByPriority(priority: Int): List<Task> = tasks.filter { it.priority == priority }

    fun searchByStatus(isDone: Boolean): List<Task> = tasks.filter { it.isDone == isDone }

    fun sortByCreatedDate(ascending: Boolean = true): List<Task> {
        return if (ascending) tasks.sortedBy { it.createdAt }
        else tasks.sortedByDescending { it.createdAt }
    }

    fun sortByPriority(ascending: Boolean = true): List<Task> {
        return if (ascending) tasks.sortedBy { it.priority }
        else tasks.sortedByDescending { it.priority }
    }

    fun sortByTitle(ascending: Boolean = true): List<Task> {
        return if (ascending) tasks.sortedBy { it.title.lowercase() }
        else tasks.sortedByDescending { it.title.lowercase() }
    }

    fun exportToJson(filePath: String): Boolean {
        return try {
            File(filePath).writeText(gson.toJson(tasks))
            true
        } catch (e: Exception) {
            false
        }
    }

    fun importFromJson(filePath: String): Boolean {
        return try {
            val json = File(filePath).readText()
            val imported: List<Task> = gson.fromJson(json, Array<Task>::class.java).toList()
            tasks.clear()
            tasks.addAll(imported)
            nextId = (tasks.maxOfOrNull { it.id } ?: 0) + 1
            true
        } catch (e: Exception) {
            false
        }
    }

    fun exportToCsv(filePath: String): Boolean {
        return try {
            val csv = StringBuilder("ID,Title,Description,Priority,IsDone,CreatedAt\n")
            tasks.forEach { task ->
                csv.append("${task.id},\"${task.title.replace("\"", "\"\")}\",\"${task.description.replace("\"", "\"\")}\",${task.priority},${task.isDone},${task.createdAt}\n")
            }
            File(filePath).writeText(csv.toString())
            true
        } catch (e: Exception) {
            false
        }
    }
}