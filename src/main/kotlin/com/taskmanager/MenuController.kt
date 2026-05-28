package com.taskmanager

class MenuController(private val repository: TaskRepository) {

    fun start() {
        println("=== Задачник (Task Manager) ===")
        while (true) {
            showMenu()
            when (readInt("Выберите действие: ")) {
                1 -> createTask()
                2 -> showAllTasks()
                3 -> searchTasks()
                4 -> editTask()
                5 -> deleteTask()
                6 -> sortTasks()
                7 -> exportTasks()
                8 -> importTasks()
                0 -> {
                    println("До свидания!")
                    return
                }
                else -> println("Неверный выбор!")
            }
        }
    }

    private fun showMenu() {
        println("\nМеню:")
        println("1. Создать задачу")
        println("2. Показать все задачи")
        println("3. Найти задачу")
        println("4. Редактировать задачу")
        println("5. Удалить задачу")
        println("6. Сортировка")
        println("7. Сохранить в файл")
        println("8. Загрузить из файла")
        println("0. Выход")
    }

    private fun createTask() {
        val title = readString("Название задачи: ")
        val description = readString("Описание (можно пустое): ")
        val priority = readInt("Приоритет (1-5): ", 1, 5)
        val task = repository.addTask(title, description, priority)
        println("Задача создана! ID: ${task.id}")
    }

    private fun showAllTasks() {
        val tasks = repository.getAllTasks()
        if (tasks.isEmpty()) {
            println("Список задач пуст.")
            return
        }
        printTasksTable(tasks)
    }

    private fun searchTasks() {
        println("Поиск по:")
        println("1. Названию")
        println("2. Приоритету")
        println("3. Статусу (выполнено/нет)")
        when (readInt("Выберите: ")) {
            1 -> {
                val query = readString("Поисковый запрос: ")
                printTasksTable(repository.searchTasks(query))
            }
            2 -> {
                val prio = readInt("Приоритет (1-5): ", 1, 5)
                printTasksTable(repository.searchByPriority(prio))
            }
            3 -> {
                val done = readString("Выполнено? (y/n): ").lowercase() == "y"
                printTasksTable(repository.searchByStatus(done))
            }
        }
    }

    private fun editTask() {
        val id = readInt("ID задачи для редактирования: ")
        if (repository.getTaskById(id) == null) {
            println("Задача не найдена!")
            return
        }

        println("Что изменить? (оставьте пустым чтобы пропустить)")
        val title = readStringNullable("Новое название: ")
        val desc = readStringNullable("Новое описание: ")
        val prio = readIntNullable("Новый приоритет (1-5): ")
        val doneInput = readStringNullable("Выполнено? (y/n): ")

        val isDone = when (doneInput?.lowercase()) {
            "y" -> true
            "n" -> false
            else -> null
        }

        if (repository.updateTask(id, title, desc, prio, isDone)) {
            println("Задача обновлена!")
        } else {
            println("Ошибка обновления.")
        }
    }

    private fun deleteTask() {
        val id = readInt("ID задачи для удаления: ")
        print("Вы уверены? (y/n): ")
        if (readLine()?.lowercase() == "y") {
            if (repository.deleteTask(id)) {
                println("Задача удалена.")
            } else {
                println("Задача не найдена.")
            }
        }
    }

    private fun sortTasks() {
        println("Сортировать по:")
        println("1. Дате создания")
        println("2. Приоритету")
        println("3. Названию")
        when (readInt("Выберите: ")) {
            1 -> printTasksTable(repository.sortByCreatedDate())
            2 -> printTasksTable(repository.sortByPriority())
            3 -> printTasksTable(repository.sortByTitle())
        }
    }

    private fun exportTasks() {
        println("1. JSON")
        println("2. CSV")
        when (readInt("Формат: ")) {
            1 -> {
                if (repository.exportToJson("tasks.json")) println("Сохранено в tasks.json")
            }
            2 -> {
                if (repository.exportToCsv("tasks.csv")) println("Сохранено в tasks.csv")
            }
        }
    }

    private fun importTasks() {
        print("Введите путь к файлу (tasks.json или tasks.csv): ")
        val path = readLine() ?: ""
        if (path.endsWith(".json")) {
            if (repository.importFromJson(path)) println("Импорт успешен!")
            else println("Ошибка импорта.")
        }
    }

    private fun printTasksTable(tasks: List<Task>) {
        if (tasks.isEmpty()) {
            println("Нет задач.")
            return
        }
        println("+----+--------------------------------+----------------+----------+------------+")
        println("| ID | Название                       | Приоритет      | Статус     | Дата       |")
        println("+----+--------------------------------+----------------+----------+------------+")
        for (task in tasks) {
            val title = task.title.take(30).padEnd(30)
            val prio = task.priority.toString().padEnd(14)
            val status = if (task.isDone) "✓ Выполнено" else "✗ В работе"
            val date = task.createdAt.toLocalDate().toString()
            println("| ${task.id.toString().padEnd(2)} | $title | $prio | $status | $date |")
        }
        println("+----+--------------------------------+----------------+----------+------------+")
    }

    // Helper functions
    private fun readInt(prompt: String, min: Int = 0, max: Int = 100): Int {
        while (true) {
            print(prompt)
            try {
                val value = readLine()?.toInt() ?: continue
                if (value in min..max) return value
            } catch (_: Exception) {}
            println("Неверный ввод! Введите число.")
        }
    }

    private fun readIntNullable(prompt: String): Int? {
        print(prompt)
        return readLine()?.toIntOrNull()
    }

    private fun readString(prompt: String): String {
        print(prompt)
        return readLine() ?: ""
    }

    private fun readStringNullable(prompt: String): String? {
        print(prompt)
        val input = readLine() ?: ""
        return if (input.isBlank()) null else input
    }
}