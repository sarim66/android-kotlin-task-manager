package co.techive.taskmanager.ui.tasks.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import co.techive.taskmanager.R
import co.techive.taskmanager.databinding.ItemTaskBinding
import co.techive.taskmanager.domain.model.Task
import co.techive.taskmanager.domain.model.TaskPriority
import java.util.Calendar

class TaskAdapter(
    private val onTaskChecked: (Task, Boolean) -> Unit,
    private val onTaskClicked: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description

            val dueDateLabel = getDueDateLabel(task)

            if (dueDateLabel.isNotEmpty()) {
                binding.tvDueDate.text = dueDateLabel
                binding.tvDueDate.visibility = View.VISIBLE

                binding.tvDueDate.setTextColor(
                    when (dueDateLabel) {
                        "Overdue" -> android.graphics.Color.RED
                        "Due today" -> android.graphics.Color.rgb(230, 150, 0)
                        "Completed" -> android.graphics.Color.GRAY
                        else -> binding.root.context.getColor(
                            R.color.primary
                        )
                    }
                )
            } else {
                binding.tvDueDate.visibility = View.GONE
            }

            binding.tvPriority.text = task.priority.name.lowercase()
                .replaceFirstChar { it.uppercase() }

            when (task.priority) {
                TaskPriority.LOW -> {
                    binding.tvPriority.setBackgroundResource(R.drawable.bg_priority_low)
                    binding.tvPriority.setTextColor(android.graphics.Color.rgb(22, 101, 52))
                }

                TaskPriority.MEDIUM -> {
                    binding.tvPriority.setBackgroundResource(R.drawable.bg_priority_medium)
                    binding.tvPriority.setTextColor(android.graphics.Color.rgb(146, 64, 14))
                }

                TaskPriority.HIGH -> {
                    binding.tvPriority.setBackgroundResource(R.drawable.bg_priority_high)
                    binding.tvPriority.setTextColor(android.graphics.Color.rgb(153, 27, 27))
                }
            }

            binding.cbCompleted.setOnCheckedChangeListener(null)
            binding.cbCompleted.isChecked = task.isCompleted

            binding.cbCompleted.setOnCheckedChangeListener { _, isChecked ->
                onTaskChecked(task, isChecked)
            }

            binding.root.setOnClickListener {
                onTaskClicked(task)
            }
        }

        private fun getDueDateLabel(task: Task): String {
            val dueDate = task.dueDate ?: return ""

            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val taskDate = Calendar.getInstance().apply {
                timeInMillis = dueDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            return when {
                task.isCompleted -> "Completed"
                taskDate < today -> "Overdue"
                taskDate == today -> "Due today"
                else -> "Due: ${
                    java.text.SimpleDateFormat(
                        "MMM dd, yyyy",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date(dueDate))
                }"
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}