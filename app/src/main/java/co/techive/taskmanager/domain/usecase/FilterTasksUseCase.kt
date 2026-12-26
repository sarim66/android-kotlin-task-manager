package co.techive.taskmanager.domain.usecase

import co.techive.taskmanager.domain.model.Task

enum class TaskFilter {
    ALL,
    PENDING,
    COMPLETED
}

class FilterTasksUseCase {

    operator fun invoke(
        tasks: List<Task>,
        filter: TaskFilter,
        query: String = ""
    ): List<Task> {
        val filteredTasks = when (filter) {
            TaskFilter.ALL -> tasks
            TaskFilter.PENDING -> tasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
        }

        if (query.isBlank()) {
            return filteredTasks
        }

        return filteredTasks.filter { task ->
            task.title.contains(query, ignoreCase = true) ||
                    task.description.contains(query, ignoreCase = true)
        }
    }
}