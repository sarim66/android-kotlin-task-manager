package co.techive.taskmanager.data.model

import co.techive.taskmanager.data.local.entity.TaskEntity
import co.techive.taskmanager.domain.model.Task
import co.techive.taskmanager.domain.model.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskMapperTest {

    @Test
    fun `TaskEntity converts to Task correctly`() {
        val entity = TaskEntity(
            id = 1,
            title = "Complete project",
            description = "Finish the Android project",
            isCompleted = true,
            createdAt = 1000L,
            dueDate = 2000L,
            priority = "HIGH"
        )

        val task = entity.toDomain()

        assertEquals(1L, task.id)
        assertEquals("Complete project", task.title)
        assertEquals("Finish the Android project", task.description)
        assertEquals(true, task.isCompleted)
        assertEquals(1000L, task.createdAt)
        assertEquals(2000L, task.dueDate)
        assertEquals(TaskPriority.HIGH, task.priority)
    }

    @Test
    fun `Invalid priority defaults to MEDIUM`() {
        val entity = TaskEntity(
            title = "Test task",
            priority = "INVALID"
        )

        val task = entity.toDomain()

        assertEquals(TaskPriority.MEDIUM, task.priority)
    }

    @Test
    fun `Task converts to TaskEntity correctly`() {
        val task = Task(
            id = 5,
            title = "Write documentation",
            description = "Prepare README",
            isCompleted = false,
            createdAt = 3000L,
            dueDate = 4000L,
            priority = TaskPriority.LOW
        )

        val entity = task.toEntity()

        assertEquals(5L, entity.id)
        assertEquals("Write documentation", entity.title)
        assertEquals("Prepare README", entity.description)
        assertEquals(false, entity.isCompleted)
        assertEquals(3000L, entity.createdAt)
        assertEquals(4000L, entity.dueDate)
        assertEquals("LOW", entity.priority)
    }
}