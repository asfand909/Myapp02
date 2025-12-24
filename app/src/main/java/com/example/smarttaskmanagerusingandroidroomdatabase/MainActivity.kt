package com.example.smarttaskmanagerusingandroidroomdatabase

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smarttaskmanagerusingandroidroomdatabase.adapter.TaskAdapter
import com.example.smarttaskmanagerusingandroidroomdatabase.data.Task
import com.example.smarttaskmanagerusingandroidroomdatabase.databinding.ActivityMainBinding
import com.example.smarttaskmanagerusingandroidroomdatabase.viewmodel.TaskViewModel

/**
 * MainActivity - Main screen of the Smart Task Manager app.
 * 
 * This activity:
 * - Displays a list of all tasks in a RecyclerView
 * - Allows adding new tasks via FAB
 * - Supports editing tasks by clicking the edit button
 * - Shows delete confirmation dialog before deleting
 * - Marks tasks as completed via checkbox
 * 
 * Architecture:
 * - Uses ViewModel for data management (survives rotation)
 * - Observes LiveData for automatic UI updates
 * - Uses ViewBinding for type-safe view access
 */
class MainActivity : AppCompatActivity(), TaskAdapter.TaskItemListener {

    // ViewBinding for safe view access
    private lateinit var binding: ActivityMainBinding
    
    // ViewModel instance - shared across configuration changes
    private val taskViewModel: TaskViewModel by viewModels()
    
    // RecyclerView adapter
    private lateinit var taskAdapter: TaskAdapter
    
    // Activity result launcher for AddEditTaskActivity
    private val addEditTaskLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Handle result from AddEditTaskActivity if needed
        // LiveData observation already handles UI updates
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Setup UI components
        setupRecyclerView()
        setupFab()
        observeTaskData()
    }

    /**
     * Initialize RecyclerView with adapter and layout manager.
     */
    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(this)
        
        binding.recyclerViewTasks.apply {
            adapter = taskAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
            // Improve performance when item size is fixed
            setHasFixedSize(true)
        }
    }

    /**
     * Setup FloatingActionButton click listener.
     * Opens AddEditTaskActivity in "Add" mode.
     */
    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            val intent = Intent(this, AddEditTaskActivity::class.java)
            addEditTaskLauncher.launch(intent)
        }
    }

    /**
     * Observe task data from ViewModel.
     * When data changes, update the adapter and show/hide empty state.
     */
    private fun observeTaskData() {
        taskViewModel.allTasks.observe(this) { tasks ->
            // Submit new list to adapter (DiffUtil handles efficient updates)
            taskAdapter.submitList(tasks)
            
            // Show/hide empty state based on task count
            updateEmptyState(tasks.isEmpty())
        }
    }

    /**
     * Update visibility of empty state and RecyclerView.
     * 
     * @param isEmpty True if task list is empty
     */
    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyStateLayout.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewTasks.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    // ========== TaskAdapter.TaskItemListener Implementation ==========

    /**
     * Handle checkbox state change.
     * Toggle task completion status.
     */
    override fun onTaskCheckedChanged(task: Task, isChecked: Boolean) {
        taskViewModel.toggleCompleted(task)
    }

    /**
     * Handle edit button click.
     * Open AddEditTaskActivity in edit mode.
     */
    override fun onEditClick(task: Task) {
        val intent = Intent(this, AddEditTaskActivity::class.java).apply {
            putExtra(AddEditTaskActivity.EXTRA_TASK_ID, task.id)
            putExtra(AddEditTaskActivity.EXTRA_TASK_TITLE, task.title)
            putExtra(AddEditTaskActivity.EXTRA_TASK_DESCRIPTION, task.description)
        }
        addEditTaskLauncher.launch(intent)
    }

    /**
     * Handle delete button click.
     * Show confirmation dialog before deleting.
     */
    override fun onDeleteClick(task: Task) {
        showDeleteConfirmationDialog(task)
    }

    /**
     * Show AlertDialog to confirm task deletion.
     * User must confirm before the task is deleted.
     * 
     * @param task The task to potentially delete
     */
    private fun showDeleteConfirmationDialog(task: Task) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirmation_title)
            .setMessage(R.string.delete_confirmation_message)
            .setPositiveButton(R.string.delete) { dialog, _ ->
                // User confirmed deletion
                taskViewModel.delete(task)
                Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                // User cancelled - do nothing
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }
}
