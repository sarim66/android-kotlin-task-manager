package co.techive.taskmanager.domain.usecase

import co.techive.taskmanager.domain.model.Task
import co.techive.taskmanager.domain.model.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SortTasksUseCaseTest {

    private lateinit var sortTasksUseCase: SortTasksUseCase

    private val tasks = listOf(
        Task(
            id = 1,
            title = "Low priority",
            createdAt = 1000L,
            dueDate = 3000L,
            priority = TaskPriority.LOW
        ),
        Task(
            id = 2,
            title = "High priority",
            createdAt = 3000L,
            dueDate = 1000L,
            priority = TaskPriority.HIGH
        ),
        Task(
            id = 3,
            title = "Medium priority",
            createdAt = 2000L,
            dueDate = null,
            priority = TaskPriority.MEDIUM
        )
    )

    @Before
    fun setUp() {
        sortTasksUseCase = SortTasksUseCase()
    }

    @Test
    fun `sorts tasks by newest first`() {
        val result = sortTasksUseCase(tasks, TaskSort.NEWEST)

        assertEquals(listOf(2L, 3L, 1L), result.map { it.id })
    }

    @Test
    fun `sorts tasks by oldest first`() {
        val result = sortTasksUseCase(tasks, TaskSort.OLDEST)

        assertEquals(listOf(1L, 3L, 2L), result.map { it.id })
    }

    @Test
    fun `sorts tasks by due date with undated tasks last`() {
        val result = sortTasksUseCase(tasks, TaskSort.DUE_DATE)

        assertEquals(listOf(2L, 1L, 3L), result.map { it.id })
    }

    @Test
    fun `sorts tasks by priority high to low`() {
        val result = sortTasksUseCase(tasks, TaskSort.PRIORITY)

        assertEquals(listOf(2L, 3L, 1L), result.map { it.id })
    }
}