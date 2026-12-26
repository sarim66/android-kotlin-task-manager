package co.techive.taskmanager.ui.tasks

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import co.techive.taskmanager.R
import co.techive.taskmanager.databinding.FragmentTasksBinding
import co.techive.taskmanager.domain.model.Task
import co.techive.taskmanager.domain.model.TaskPriority
import co.techive.taskmanager.ui.tasks.adapter.TaskAdapter
import co.techive.taskmanager.ui.tasks.viewmodel.TasksViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class TasksFragment : Fragment() {

    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TasksViewModel by viewModels()

    private lateinit var taskAdapter: TaskAdapter

    private var selectedDueDate: Long? = null
    private var selectedFilter = TaskFilter.ALL
    private var selectedSort = TaskSort.NEWEST
    private var searchQuery: String = ""

    private enum class TaskSort {
        NEWEST, OLDEST, DUE_DATE, PRIORITY
    }
    private enum class TaskFilter {
        ALL, PENDING, COMPLETED
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTasksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupTabs()
        setupSorting()
        setupSearch()
        setupListeners()
        setupMoreMenu()
        observeTasks()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskChecked = { task, isChecked ->
                viewModel.updateTask(task.copy(isCompleted = isChecked))
            },
            onTaskClicked = { task ->
                showTaskOptions(task)
            }
        )

        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = taskAdapter
        }
    }

    private fun setupSearch() {
        binding.etSearch.doAfterTextChanged { text ->
            searchQuery = text?.toString()?.trim().orEmpty()
            renderTasks(viewModel.tasks.value)
        }
    }

    private fun setupListeners() {
        binding.fabAddTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun setupMoreMenu() {
        binding.btnMore.setOnClickListener { view ->
            val popup = android.widget.PopupMenu(requireContext(), view)

            popup.menu.add(0, 1, 0, "Delete All Tasks")

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> confirmDeleteAllTasks()
                }
                true
            }

            popup.show()
        }
    }

    private fun observeTasks() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.tasks.collect { tasks ->
                    renderTasks(tasks)
                }
            }
        }
    }

    private fun showAddTaskDialog() {
        selectedDueDate = null
        var selectedPriority = TaskPriority.MEDIUM

        val titleInput = android.widget.EditText(requireContext()).apply {
            hint = "Task title"
        }

        val descriptionInput = android.widget.EditText(requireContext()).apply {
            hint = "Description (optional)"
        }

        val dateButton = android.widget.Button(requireContext()).apply {
            text = context.getString(R.string.select_due_date)
            setOnClickListener {
                showDatePicker { date ->
                    selectedDueDate = date
                    text = buildString {
                        append("Due: ")
                        append(
                            SimpleDateFormat(
                                "MMM dd, yyyy",
                                Locale.getDefault()
                            ).format(Date(date))
                        )
                    }
                }
            }
        }

        val priorityLabel = TextView(requireContext()).apply {
            text = context.getString(R.string.priority)
            textSize = 16f
            setPadding(0, 24, 0, 8)
        }

        val priorityGroup = RadioGroup(requireContext()).apply {
            orientation = RadioGroup.HORIZONTAL
        }

        val priorities = listOf(
            "Low" to TaskPriority.LOW,
            "Medium" to TaskPriority.MEDIUM,
            "High" to TaskPriority.HIGH
        )

        priorities.forEach { (label, priority) ->
            val radioButton = RadioButton(requireContext()).apply {
                text = label
                id = View.generateViewId()
                isChecked = priority == selectedPriority
                tag = priority
            }

            priorityGroup.addView(radioButton)
        }

        priorityGroup.setOnCheckedChangeListener { group, checkedId ->
            val selectedButton = group.findViewById<RadioButton>(checkedId)
            selectedPriority = selectedButton.tag as TaskPriority
        }

        val container = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)

            addView(titleInput)
            addView(descriptionInput)
            addView(dateButton)
            addView(priorityLabel)
            addView(priorityGroup)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add new task")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val title = titleInput.text.toString().trim()

                if (title.isNotBlank()) {
                    viewModel.addTask(
                        title = title,
                        description = descriptionInput.text.toString(),
                        dueDate = selectedDueDate,
                        priority = selectedPriority
                    )
                }
            }
            .show()
    }

    private fun showTaskOptions(task: Task) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(task.title)
            .setItems(arrayOf("Edit task", "Delete task")) { _, which ->
                when (which) {
                    0 -> showEditTaskDialog(task)
                    1 -> confirmDeleteTask(task)
                }
            }
            .show()
    }

    private fun showEditTaskDialog(task: Task) {

        selectedDueDate = task.dueDate
        var selectedPriority = task.priority

        val titleInput = android.widget.EditText(requireContext()).apply {
            setText(task.title)
            hint = "Task title"
            setSingleLine(true)
        }

        val descriptionInput = android.widget.EditText(requireContext()).apply {
            setText(task.description)
            hint = "Description (optional)"
        }

        val dateButton = android.widget.Button(requireContext()).apply {
            text = selectedDueDate?.let {
                "Due: ${
                    SimpleDateFormat(
                        "MMM dd, yyyy",
                        Locale.getDefault()
                    ).format(Date(it))
                }"
            } ?: "Select due date"

            setOnClickListener {
                showDatePicker { date ->
                    selectedDueDate = date
                    text = buildString {
                        append("Due: ")
                        append(
                            SimpleDateFormat(
                                "MMM dd, yyyy",
                                Locale.getDefault()
                            ).format(Date(date))
                        )
                    }
                }
            }
        }

        val clearDateButton = android.widget.Button(requireContext()).apply {
            text = getString(R.string.remove_due_date)

            setOnClickListener {
                selectedDueDate = null
                dateButton.text = getString(R.string.select_due_date)
            }
        }

        val priorityLabel = TextView(requireContext()).apply {
            text = getString(R.string.priority)
            textSize = 16f
            setPadding(0, 24, 0, 8)
        }

        val priorityGroup = RadioGroup(requireContext()).apply {
            orientation = RadioGroup.HORIZONTAL
        }

        val priorities = listOf(
            "Low" to TaskPriority.LOW,
            "Medium" to TaskPriority.MEDIUM,
            "High" to TaskPriority.HIGH
        )

        priorities.forEach { (label, priority) ->
            val radioButton = RadioButton(requireContext()).apply {
                text = label
                id = View.generateViewId()
                tag = priority
                isChecked = priority == selectedPriority
            }

            priorityGroup.addView(radioButton)
        }

        priorityGroup.setOnCheckedChangeListener { group, checkedId ->
            val selectedButton = group.findViewById<RadioButton>(checkedId)
            selectedPriority = selectedButton.tag as TaskPriority
        }

        val container = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)

            addView(titleInput)
            addView(descriptionInput)
            addView(dateButton)
            addView(clearDateButton)
            addView(priorityLabel)
            addView(priorityGroup)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit task")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->

                val title = titleInput.text.toString().trim()
                val description = descriptionInput.text.toString().trim()

                if (title.isNotBlank()) {
                    viewModel.updateTask(
                        task.copy(
                            title = title,
                            description = description,
                            dueDate = selectedDueDate,
                            priority = selectedPriority
                        )
                    )
                }
            }
            .show()
    }

    private fun confirmDeleteTask(task: Task) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete task?")
            .setMessage("This task will be permanently deleted.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteTask(task)
            }
            .show()
    }

    private fun showDatePicker(onDateSelected: (Long) -> Unit) {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val selected = Calendar.getInstance().apply {
                    set(year, month, day, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                onDateSelected(selected.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis()
        }.show()
    }

    private fun setupTabs() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("All"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Pending"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Completed"))

        binding.tabLayout.addOnTabSelectedListener(
            object : TabLayout.OnTabSelectedListener {

                override fun onTabSelected(tab: TabLayout.Tab?) {
                    selectedFilter = when (tab?.position) {
                        1 -> TaskFilter.PENDING
                        2 -> TaskFilter.COMPLETED
                        else -> TaskFilter.ALL
                    }

                    renderTasks(viewModel.tasks.value)
                }

                override fun onTabUnselected(tab: TabLayout.Tab) = Unit

                override fun onTabReselected(tab: TabLayout.Tab) = Unit
            }
        )
    }

    private fun sortTasks(tasks: List<Task>): List<Task> {
        return when (selectedSort) {
            TaskSort.NEWEST -> tasks.sortedByDescending { it.createdAt }

            TaskSort.OLDEST -> tasks.sortedBy { it.createdAt }

            TaskSort.DUE_DATE -> tasks.sortedWith(
                compareBy<Task> { it.dueDate == null }
                    .thenBy { it.dueDate }
            )

            TaskSort.PRIORITY -> tasks.sortedBy {
                when (it.priority) {
                    TaskPriority.HIGH -> 0
                    TaskPriority.MEDIUM -> 1
                    TaskPriority.LOW -> 2
                }
            }
        }
    }

    private fun setupSorting() {
        binding.btnSort.setOnClickListener { view ->

            val popup = android.widget.PopupMenu(requireContext(), view)

            popup.menu.add(0, 1, 0, "Newest first")
            popup.menu.add(0, 2, 1, "Oldest first")
            popup.menu.add(0, 3, 2, "Due date")
            popup.menu.add(0, 4, 3, "Priority")

            popup.setOnMenuItemClickListener { item ->
                selectedSort = when (item.itemId) {
                    1 -> TaskSort.NEWEST
                    2 -> TaskSort.OLDEST
                    3 -> TaskSort.DUE_DATE
                    4 -> TaskSort.PRIORITY
                    else -> selectedSort
                }

                binding.btnSort.text = when (selectedSort) {
                    TaskSort.NEWEST -> "Newest"
                    TaskSort.OLDEST -> "Oldest"
                    TaskSort.DUE_DATE -> "Due date"
                    TaskSort.PRIORITY -> "Priority"
                }

                renderTasks(viewModel.tasks.value)
                true
            }
            popup.show()
        }
    }

    private fun renderTasks(tasks: List<Task>) {
        val filteredTasks = when (selectedFilter) {
            TaskFilter.ALL -> tasks
            TaskFilter.PENDING -> tasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
        }

        val searchedTasks = if (searchQuery.isBlank()) {
            filteredTasks
        } else {
            filteredTasks.filter { task ->
                task.title.contains(searchQuery, ignoreCase = true) ||
                        task.description.contains(searchQuery, ignoreCase = true)
            }
        }

        val sortedTasks = sortTasks(searchedTasks)
        taskAdapter.submitList(sortedTasks)

        if (sortedTasks.isEmpty()) {
            binding.rvTasks.visibility = View.GONE
            binding.emptyState.root.visibility = View.VISIBLE

            val (title, message) = when {
                searchQuery.isNotBlank() -> {
                    "No results found" to
                            "Try another keyword to find your tasks."
                }

                selectedFilter == TaskFilter.PENDING -> {
                    "All caught up!" to
                            "You don't have any pending tasks."
                }

                selectedFilter == TaskFilter.COMPLETED -> {
                    "Nothing completed yet" to
                            "Completed tasks will appear here."
                }

                else -> {
                    "No tasks yet" to
                            "Add your first task and start organizing your day."
                }
            }

            binding.emptyState.tvEmptyTitle.text = title
            binding.emptyState.tvEmptyMessage.text = message

        } else {
            binding.rvTasks.visibility = View.VISIBLE
            binding.emptyState.root.visibility = View.GONE
        }

        val totalCount = tasks.size
        val pendingCount = tasks.count { !it.isCompleted }
        val completedCount = tasks.count { it.isCompleted }

        binding.cardTotal.tvStatCount.text = totalCount.toString()
        binding.cardTotal.tvStatLabel.text = "Total"

        binding.cardPending.tvStatCount.text = pendingCount.toString()
        binding.cardPending.tvStatLabel.text = "Pending"

        binding.cardCompleted.tvStatCount.text = completedCount.toString()
        binding.cardCompleted.tvStatLabel.text = "Completed"
    }

    private fun confirmDeleteAllTasks() {
        if (viewModel.tasks.value.isEmpty()) {
            android.widget.Toast.makeText(
                requireContext(),
                "No tasks to delete",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete All Tasks?")
            .setMessage("Are you sure you want to delete all tasks? This action cannot be undone.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteAllTasks()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}