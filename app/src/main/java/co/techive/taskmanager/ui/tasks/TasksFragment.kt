package co.techive.taskmanager.ui.tasks

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import co.techive.taskmanager.R
import co.techive.taskmanager.databinding.DialogAddTaskBinding
import co.techive.taskmanager.databinding.FragmentTasksBinding
import co.techive.taskmanager.domain.model.Task
import co.techive.taskmanager.domain.model.TaskPriority
import co.techive.taskmanager.domain.usecase.FilterTasksUseCase
import co.techive.taskmanager.domain.usecase.SortTasksUseCase
import co.techive.taskmanager.domain.usecase.TaskFilter
import co.techive.taskmanager.domain.usecase.TaskSort
import co.techive.taskmanager.ui.tasks.adapter.TaskAdapter
import co.techive.taskmanager.ui.tasks.viewmodel.TasksViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class TasksFragment : Fragment() {

    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TasksViewModel by viewModels()

    private lateinit var taskAdapter: TaskAdapter

    @Inject
    lateinit var filterTasksUseCase: FilterTasksUseCase
    @Inject
    lateinit var sortTasksUseCase: SortTasksUseCase

    private var selectedDueDate: Long? = null
    private var selectedFilter = TaskFilter.ALL
    private var selectedSort = TaskSort.NEWEST
    private var searchQuery: String = ""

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


    @SuppressLint("SetTextI18n")
    private fun showAddTaskDialog() {
        selectedDueDate = null

        val dialogBinding = DialogAddTaskBinding.inflate(layoutInflater)

        dialogBinding.rbMedium.isChecked = true

        dialogBinding.btnSelectDate.setOnClickListener {
            showDatePicker { date ->
                selectedDueDate = date

                dialogBinding.btnSelectDate.text =
                    "Due: " + SimpleDateFormat(
                        "MMM dd, yyyy",
                        Locale.getDefault()
                    ).format(Date(date))
            }
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add New Task")
            .setView(dialogBinding.root)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    val title = dialogBinding.etTitle.text
                        .toString()
                        .trim()

                    if (title.isBlank()) {
                        dialogBinding.tilTitle.error = "Please enter a task title"
                        return@setOnClickListener
                    }

                    dialogBinding.tilTitle.error = null

                    val priority = when (
                        dialogBinding.rgPriority.checkedRadioButtonId
                    ) {
                        R.id.rbLow -> TaskPriority.LOW
                        R.id.rbHigh -> TaskPriority.HIGH
                        else -> TaskPriority.MEDIUM
                    }

                    viewModel.addTask(
                        title = title,
                        description = dialogBinding.etDescription.text
                            .toString()
                            .trim(),
                        dueDate = selectedDueDate,
                        priority = priority
                    )

                    dialog.dismiss()
                }
        }

        dialog.show()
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

        val dialogBinding = DialogAddTaskBinding.inflate(layoutInflater)

        // Set existing task data
        dialogBinding.etTitle.setText(task.title)
        dialogBinding.etDescription.setText(task.description)

        // Set existing priority
        when (task.priority) {
            TaskPriority.LOW -> dialogBinding.rbLow.isChecked = true
            TaskPriority.MEDIUM -> dialogBinding.rbMedium.isChecked = true
            TaskPriority.HIGH -> dialogBinding.rbHigh.isChecked = true
        }

        // Display existing due date
        fun updateDateButton() {
            dialogBinding.btnSelectDate.text = selectedDueDate?.let { date ->
                "Due: " + SimpleDateFormat(
                    "MMM dd, yyyy",
                    Locale.getDefault()
                ).format(Date(date))
            } ?: getString(R.string.select_due_date)
        }

        updateDateButton()

        dialogBinding.btnSelectDate.setOnClickListener {
            showDatePicker { date ->
                selectedDueDate = date
                updateDateButton()
            }
        }

        // Add a remove date option
        val clearDateButton = MaterialButton(
            requireContext(),
            null,
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = getString(R.string.remove_due_date)
            isAllCaps = false
            setOnClickListener {
                selectedDueDate = null
                updateDateButton()
            }
        }

        // Add remove date button below date selector
        val content = dialogBinding.root as android.widget.ScrollView
        val container = content.getChildAt(0) as android.widget.LinearLayout
        container.addView(clearDateButton, 3)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Task")
            .setView(dialogBinding.root)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    val title = dialogBinding.etTitle.text
                        .toString()
                        .trim()

                    if (title.isBlank()) {
                        dialogBinding.tilTitle.error =
                            "Please enter a task title"
                        return@setOnClickListener
                    }

                    dialogBinding.tilTitle.error = null

                    val priority = when (
                        dialogBinding.rgPriority.checkedRadioButtonId
                    ) {
                        R.id.rbLow -> TaskPriority.LOW
                        R.id.rbHigh -> TaskPriority.HIGH
                        else -> TaskPriority.MEDIUM
                    }

                    viewModel.updateTask(
                        task.copy(
                            title = title,
                            description = dialogBinding.etDescription.text
                                .toString()
                                .trim(),
                            dueDate = selectedDueDate,
                            priority = priority
                        )
                    )

                    dialog.dismiss()
                }
        }

        dialog.show()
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
        return sortTasksUseCase(tasks, selectedSort)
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

        val filteredTasks = filterTasksUseCase(
            tasks = tasks,
            filter = selectedFilter,
            query = searchQuery
        )

        val sortedTasks = sortTasks(filteredTasks)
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