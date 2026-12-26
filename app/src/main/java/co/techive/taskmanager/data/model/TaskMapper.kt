package co.techive.taskmanager.data.model

import co.techive.taskmanager.data.local.entity.TaskEntity
import co.techive.taskmanager.domain.model.Task
import co.techive.taskmanager.domain.model.TaskPriority

fun TaskEntity.toDomain(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        dueDate = dueDate,
        priority = runCatching {
            TaskPriority.valueOf(priority)
        }.getOrDefault(TaskPriority.MEDIUM)
    )
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        dueDate = dueDate,
        priority = priority.name
    )
}