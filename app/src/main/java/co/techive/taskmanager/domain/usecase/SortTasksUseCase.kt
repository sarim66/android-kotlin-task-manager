package co.techive.taskmanager.domain.usecase

import co.techive.taskmanager.domain.model.Task
import co.techive.taskmanager.domain.model.TaskPriority

enum class TaskSort {
    NEWEST,
    OLDEST,
    DUE_DATE,
    PRIORITY
}

class SortTasksUseCase {

    operator fun invoke(
        tasks: List<Task>,
        sort: TaskSort
    ): List<Task> {
        return when (sort) {
            TaskSort.NEWEST ->
                tasks.sortedByDescending { it.createdAt }

            TaskSort.OLDEST ->
                tasks.sortedBy { it.createdAt }

            TaskSort.DUE_DATE ->
                tasks.sortedWith(
                    compareBy<Task> { it.dueDate == null }
                        .thenBy { it.dueDate }
                )

            TaskSort.PRIORITY ->
                tasks.sortedBy {
                    when (it.priority) {
                        TaskPriority.HIGH -> 0
                        TaskPriority.MEDIUM -> 1
                        TaskPriority.LOW -> 2
                    }
                }
        }
    }
}