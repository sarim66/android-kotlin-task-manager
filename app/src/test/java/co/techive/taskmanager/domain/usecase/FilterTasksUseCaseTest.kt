package co.techive.taskmanager.domain.usecase

import co.techive.taskmanager.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FilterTasksUseCaseTest {

    private lateinit var filterTasksUseCase: FilterTasksUseCase

    private val tasks = listOf(
        Task(
            id = 1,
            title = "Complete project",
            description = "Finish Android development",
            isCompleted = false
        ),
        Task(
            id = 2,
            title = "Read book",
            description = "Read Kotlin documentation",
            isCompleted = true
        ),
        Task(
            id = 3,
            title = "Prepare report",
            description = "Write project summary",
            isCompleted = false
        )
    )

    @Before
    fun setUp() {
        filterTasksUseCase = FilterTasksUseCase()
    }

    @Test
    fun `ALL filter returns every task`() {
        val result = filterTasksUseCase(tasks, TaskFilter.ALL)

        assertEquals(3, result.size)
    }

    @Test
    fun `PENDING filter returns incomplete tasks`() {
        val result = filterTasksUseCase(tasks, TaskFilter.PENDING)

        assertEquals(listOf(1L, 3L), result.map { it.id })
    }

    @Test
    fun `COMPLETED filter returns completed tasks`() {
        val result = filterTasksUseCase(tasks, TaskFilter.COMPLETED)

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `search matches task title ignoring case`() {
        val result = filterTasksUseCase(
            tasks,
            TaskFilter.ALL,
            "COMPLETE"
        )

        assertEquals(listOf(1L), result.map { it.id })
    }

    @Test
    fun `search matches task description`() {
        val result = filterTasksUseCase(
            tasks,
            TaskFilter.ALL,
            "Kotlin"
        )

        assertEquals(listOf(2L), result.map { it.id })
    }

    @Test
    fun `blank search returns all tasks for selected filter`() {
        val result = filterTasksUseCase(
            tasks,
            TaskFilter.PENDING,
            "   "
        )

        assertEquals(listOf(1L, 3L), result.map { it.id })
    }
}