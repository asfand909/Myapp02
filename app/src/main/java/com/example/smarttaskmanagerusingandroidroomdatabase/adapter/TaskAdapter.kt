package com.example.smarttaskmanagerusingandroidroomdatabase.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smarttaskmanagerusingandroidroomdatabase.R
import com.example.smarttaskmanagerusingandroidroomdatabase.data.Task
import com.example.smarttaskmanagerusingandroidroomdatabase.databinding.ItemTaskBinding

/**
 * RecyclerView Adapter for displaying Task items.
 * 
 * This adapter uses:
 * - ListAdapter with DiffUtil for efficient list updates
 * - ViewBinding for safe view access
 * - Listener pattern for handling user interactions
 * 
 * Benefits of ListAdapter:
 * - Automatically calculates differences between old and new lists
 * - Only updates changed items (better performance)
 * - Provides smooth animations for list changes
 * 
 * @param listener Callback interface for handling task interactions
 */
class TaskAdapter(
    private val listener: TaskItemListener
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    /**
     * Listener interface for task item interactions.
     * Activities/Fragments implement this to handle user actions.
     */
    interface TaskItemListener {
        fun onTaskCheckedChanged(task: Task, isChecked: Boolean)
        fun onEditClick(task: Task)
        fun onDeleteClick(task: Task)
    }

    /**
     * Create new ViewHolder instances.
     * Called when RecyclerView needs a new ViewHolder.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    /**
     * Bind data to a ViewHolder.
     * Called to display the task at the specified position.
     */
    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        holder.bind(task)
    }

    /**
     * ViewHolder class that holds references to task item views.
     * Uses ViewBinding for type-safe view access.
     */
    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            // Set up click listeners in init block (called once per ViewHolder)
            binding.checkBoxCompleted.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val task = getItem(position)
                    listener.onTaskCheckedChanged(task, binding.checkBoxCompleted.isChecked)
                }
            }

            binding.buttonEdit.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    listener.onEditClick(getItem(position))
                }
            }

            binding.buttonDelete.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(getItem(position))
                }
            }
        }

        /**
         * Bind task data to the views.
         * Updates UI to reflect the task's current state.
         */
        fun bind(task: Task) {
            binding.apply {
                // Set task title and description
                textViewTitle.text = task.title
                textViewDescription.text = task.description

                // Set checkbox state (without triggering listener)
                checkBoxCompleted.isChecked = task.isCompleted

                // Apply strikethrough and styling for completed tasks
                if (task.isCompleted) {
                    // Add strikethrough to title
                    textViewTitle.paintFlags = textViewTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    textViewTitle.setTextColor(
                        root.context.getColor(R.color.completed_text_color)
                    )
                    textViewDescription.setTextColor(
                        root.context.getColor(R.color.completed_text_color)
                    )
                    cardTask.setCardBackgroundColor(
                        root.context.getColor(R.color.completed_card_background)
                    )
                } else {
                    // Remove strikethrough for incomplete tasks
                    textViewTitle.paintFlags = textViewTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    textViewTitle.setTextColor(
                        root.context.getColor(R.color.text_primary)
                    )
                    textViewDescription.setTextColor(
                        root.context.getColor(R.color.text_secondary)
                    )
                    cardTask.setCardBackgroundColor(
                        root.context.getColor(R.color.card_background)
                    )
                }

                // Hide description if empty
                textViewDescription.visibility = 
                    if (task.description.isBlank()) android.view.View.GONE 
                    else android.view.View.VISIBLE
            }
        }
    }

    /**
     * DiffUtil Callback for calculating list differences.
     * Enables efficient updates by comparing old and new items.
     */
    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        
        /**
         * Check if two items represent the same task (by ID).
         */
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        /**
         * Check if two items have the same content.
         * data class automatically implements equals() for this.
         */
        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}
