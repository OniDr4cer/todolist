import java.io.File


data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val priority: String,
    val dueDate: String,
    val isCompleted: Boolean = false,
    val createdAt: String
)

fun main() {
    val taskManager = TaskManager()

    while (true) {
        println("\nTO-DO LIST")
        println("1. Показать все задачи")
        println("2. Добавить задачу")
        println("3. Найти задачу")
        println("4. Отметить как выполненную")
        println("5. Удалить задачу")
        println("6. Статистика")
        println("0. Выход")
        print("Выберите пункт: ")

        when (readLine()) {
            "1" -> taskManager.showAllTasks()
            "2" -> taskManager.addTask()
            "3" -> taskManager.findTask()
            "4" -> taskManager.markAsCompleted()
            "5" -> taskManager.deleteTask()
            "6" -> taskManager.showStatistics()
            "0" -> {
                taskManager.saveTasks()
                println("До свидания!")
                break
            }
            else -> println("Неверный выбор!")
        }
    }
}

class TaskManager {
    private val tasks = mutableListOf<Task>()
    private var nextId = 1
    private val fileName = "tasks.txt"

    init {
        loadTasks()
    }

    // Загрузка задач из файла
    private fun loadTasks() {
        val file = File(fileName)
        if (!file.exists()) return

        file.readLines().forEach { line ->
            val parts = line.split("|")
            if (parts.size == 8) {
                val task = Task(
                    id = parts[0].toInt(),
                    title = parts[1],
                    description = parts[2],
                    category = parts[3],
                    priority = parts[4],
                    dueDate = parts[5],
                    isCompleted = parts[6].toBoolean(),
                    createdAt = parts[7]
                )
                tasks.add(task)
                if (task.id >= nextId) {
                    nextId = task.id + 1
                }
            }
        }
    }

    // Сохранение задач в файл
    fun saveTasks() {
        val file = File(fileName)
        val lines = tasks.map { task ->
            "${task.id}|${task.title}|${task.description}|${task.category}|" +
                    "${task.priority}|${task.dueDate}|${task.isCompleted}|${task.createdAt}"
        }
        file.writeText(lines.joinToString("\n"))
    }

    // 1. Показать все задачи
    fun showAllTasks() {
        if (tasks.isEmpty()) {
            println("Список задач пуст.")
            return
        }

        println("\nВСЕ ЗАДАЧИ")
        tasks.forEach { task ->
            val status = if (task.isCompleted) "[✓]" else "[ ]"
            println("ID: ${task.id} $status ${task.title}")
            println("   Категория: ${task.category}")
            println("   Приоритет: ${task.priority}")
            println("   Срок: ${task.dueDate}")
            println()
        }
    }

    // 2. Добавить задачу
    fun addTask() {
        println("\nДОБАВЛЕНИЕ НОВОЙ ЗАДАЧИ")

        print("Название: ")
        val title = readLine() ?: ""

        print("Описание: ")
        val description = readLine() ?: ""

        print("Категория: ")
        val category = readLine() ?: "Общее"

        println("Приоритет (1 - Высокий, 2 - Средний, 3 - Низкий): ")
        val priorityChoice = readLine() ?: "2"
        val priority = when (priorityChoice) {
            "1" -> "HIGH"
            "2" -> "MEDIUM"
            "3" -> "LOW"
            else -> "MEDIUM"
        }

        print("Срок выполнения (например: 2024-12-01): ")
        val dueDate = readLine() ?: "2024-12-31"

        val createdAt = java.time.LocalDate.now().toString()

        val newTask = Task(
            id = nextId++,
            title = title,
            description = description,
            category = category,
            priority = priority,
            dueDate = dueDate,
            isCompleted = false,
            createdAt = createdAt
        )

        tasks.add(newTask)
        println("Задача добавлена!")
    }

    // 3. Найти задачу
    fun findTask() {
        println("\nПОИСК ЗАДАЧИ")
        println("1. По названию")
        println("2. По категории")
        println("3. По приоритету")
        print("Выберите: ")

        when (readLine()) {
            "1" -> {
                print("Введите название для поиска: ")
                val search = readLine()?.lowercase() ?: ""
                val found = tasks.filter { it.title.lowercase().contains(search) }
                showFoundTasks(found)
            }
            "2" -> {
                print("Введите категорию для поиска: ")
                val search = readLine()?.lowercase() ?: ""
                val found = tasks.filter { it.category.lowercase().contains(search) }
                showFoundTasks(found)
            }
            "3" -> {
                println("Приоритет: 1 - HIGH, 2 - MEDIUM, 3 - LOW")
                val search = readLine()
                val priority = when (search) {
                    "1" -> "HIGH"
                    "2" -> "MEDIUM"
                    "3" -> "LOW"
                    else -> return
                }
                val found = tasks.filter { it.priority == priority }
                showFoundTasks(found)
            }
            else -> println("Неверный выбор")
        }
    }

    private fun showFoundTasks(foundTasks: List<Task>) {
        if (foundTasks.isEmpty()) {
            println("Задачи не найдены.")
            return
        }

        println("\n=== НАЙДЕНО ${foundTasks.size} ЗАДАЧ ===")
        foundTasks.forEach { task ->
            val status = if (task.isCompleted) "[✓]" else "[ ]"
            println("ID: ${task.id} $status ${task.title}")
            println("   Категория: ${task.category}, Приоритет: ${task.priority}")
        }
    }

    // 4. Отметить как выполненную
    fun markAsCompleted() {
        println("\n=== ОТМЕТКА ВЫПОЛНЕНИЯ ===")

        // Показать только невыполненные задачи
        val notCompleted = tasks.filter { !it.isCompleted }
        if (notCompleted.isEmpty()) {
            println("Все задачи уже выполнены!")
            return
        }

        notCompleted.forEach { task ->
            println("ID: ${task.id} - ${task.title}")
        }

        print("Введите ID задачи для отметки: ")
        val id = readLine()?.toIntOrNull()

        if (id != null) {
            val taskIndex = tasks.indexOfFirst { it.id == id }
            if (taskIndex != -1) {
                val task = tasks[taskIndex]
                tasks[taskIndex] = task.copy(isCompleted = true)
                println("Задача '${task.title}' отмечена как выполненная!")
            } else {
                println("Задача с таким ID не найдена.")
            }
        }
    }

    // 5. Удалить задачу
    fun deleteTask() {
        println("\n=== УДАЛЕНИЕ ЗАДАЧИ ===")
        showAllTasks()

        if (tasks.isEmpty()) return

        print("Введите ID задачи для удаления: ")
        val id = readLine()?.toIntOrNull()

        if (id != null) {
            val task = tasks.find { it.id == id }
            if (task != null) {
                tasks.remove(task)
                println("Задача '${task.title}' удалена!")
            } else {
                println("Задача с таким ID не найдена.")
            }
        }
    }

    // 6. Статистика
    fun showStatistics() {
        println("\n=== СТАТИСТИКА ===")

        val total = tasks.size
        val completed = tasks.count { it.isCompleted }
        val pending = total - completed

        println("Всего задач: $total")
        println("Выполнено: $completed")
        println("Осталось: $pending")

        // По приоритетам
        println("\nПо приоритетам:")
        println("HIGH: ${tasks.count { it.priority == "HIGH" }}")
        println("MEDIUM: ${tasks.count { it.priority == "MEDIUM" }}")
        println("LOW: ${tasks.count { it.priority == "LOW" }}")

        // По категориям
        println("\nПо категориям:")
        val categories = tasks.map { it.category }.distinct()
        categories.forEach { category ->
            val count = tasks.count { it.category == category }
            println("$category: $count задач")
        }
    }
}