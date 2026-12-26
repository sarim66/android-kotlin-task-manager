package co.techive.taskmanager.domain.model

data class Task(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val dueDate: Long? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM
)

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH
}
