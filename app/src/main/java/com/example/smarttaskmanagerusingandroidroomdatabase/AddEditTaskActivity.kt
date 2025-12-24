package com.example.smarttaskmanagerusingandroidroomdatabase

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smarttaskmanagerusingandroidroomdatabase.data.Task
import com.example.smarttaskmanagerusingandroidroomdatabase.databinding.ActivityAddEditTaskBinding
import com.example.smarttaskmanagerusingandroidroomdatabase.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

/**
 * AddEditTaskActivity - Screen for adding new tasks or editing existing ones.
 * 
 * This activity:
 * - Provides input fields for task title and description
 * - Validates input (title is required)
 * - Creates new tasks or updates existing ones
 * - Uses the same layout and logic for both modes
 * 
 * Mode detection:
 * - If EXTRA_TASK_ID is present in intent, we're in edit mode
 * - Otherwise, we're in add mode
 */
class AddEditTaskActivity : AppCompatActivity() {

    companion object {
        // Intent extra keys for passing task data
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
        const val EXTRA_TASK_DESCRIPTION = "extra_task_description"
    }

    // ViewBinding for safe view access
    private lateinit var binding: ActivityAddEditTaskBinding
    
    // ViewModel instance
    private val taskViewModel: TaskViewModel by viewModels()
    
    // Task ID for edit mode (-1 means add mode)
    private var taskId: Long = -1L
    
    // Flag to track if we're editing an existing task
    private val isEditMode: Boolean
        get() = taskId != -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityAddEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Get task data from intent (if editing)
        extractIntentData()
        
        // Setup UI components
        setupToolbar()
        setupSaveButton()
    }

    /**
     * Extract task data from intent extras.
     * If present, populate the form fields for editing.
     */
    private fun extractIntentData() {
        // Get task ID (default -1 means new task)
        taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        
        if (isEditMode) {
            // We're editing - populate fields with existing data
            val title = intent.getStringExtra(EXTRA_TASK_TITLE) ?: ""
            val description = intent.getStringExtra(EXTRA_TASK_DESCRIPTION) ?: ""
            
            binding.editTextTitle.setText(title)
            binding.editTextDescription.setText(description)
        }
    }

    /**
     * Setup toolbar with navigation and title.
     */
    private fun setupToolbar() {
        // Set appropriate title based on mode
        binding.toolbar.title = if (isEditMode) {
            getString(R.string.edit_task)
        } else {
            getString(R.string.add_task)
        }
        
        // Handle back navigation
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    /**
     * Setup save button with click listener and validation.
     */
    private fun setupSaveButton() {
        binding.buttonSave.setOnClickListener {
            saveTask()
        }
    }

    /**
     * Validate input and save the task.
     * Shows error if title is empty.
     */
    private fun saveTask() {
        // Get input values and trim whitespace
        val title = binding.editTextTitle.text.toString().trim()
        val description = binding.editTextDescription.text.toString().trim()
        
        // Validate title is not empty
        if (title.isEmpty()) {
            binding.textInputLayoutTitle.error = getString(R.string.title_required)
            binding.editTextTitle.requestFocus()
            return
        }
        
        // Clear any previous error
        binding.textInputLayoutTitle.error = null
        
        // Create or update task based on mode
        if (isEditMode) {
            updateExistingTask(title, description)
        } else {
            createNewTask(title, description)
        }
    }

    /**
     * Create a new task and insert it into the database.
     */
    private fun createNewTask(title: String, description: String) {
        val newTask = Task(
            title = title,
            description = description
        )
        
        taskViewModel.insert(newTask)
        
        Toast.makeText(this, R.string.task_added, Toast.LENGTH_SHORT).show()
        finish()
    }

    /**
     * Update an existing task in the database.
     */
    private fun updateExistingTask(title: String, description: String) {
        // We need to get the existing task to preserve other fields (like isCompleted, createdAt)
        lifecycleScope.launch {
            val existingTask = taskViewModel.getTaskById(taskId)
            
            if (existingTask != null) {
                val updatedTask = existingTask.copy(
                    title = title,
                    description = description
                )
                taskViewModel.update(updatedTask)
                
                runOnUiThread {
                    Toast.makeText(this@AddEditTaskActivity, R.string.task_updated, Toast.LENGTH_SHORT).show()
                    finish()
                }
            } else {
                // Task not found (unlikely case)
                runOnUiThread {
                    finish()
                }
            }
        }
    }
}
