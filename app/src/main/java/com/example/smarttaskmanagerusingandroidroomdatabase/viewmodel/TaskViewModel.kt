package com.example.smarttaskmanagerusingandroidroomdatabase.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.smarttaskmanagerusingandroidroomdatabase.data.Task
import com.example.smarttaskmanagerusingandroidroomdatabase.data.TaskDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel for managing Task data.
 * 
 * This ViewModel follows the MVVM architecture pattern:
 * - Model: Task entity and TaskDao
 * - ViewModel: This class (TaskViewModel)
 * - View: Activities/Fragments that observe LiveData
 * 
 * Using AndroidViewModel to have access to application context
 * for initializing the database.
 * 
 * Benefits of using ViewModel:
 * 1. Survives configuration changes (screen rotation)
 * 2. Separates UI logic from business logic
 * 3. Provides lifecycle-aware data observation via LiveData
 */
class TaskViewModel(application: Application) : AndroidViewModel(application) {
    
    // Get reference to the DAO from the database
    private val taskDao = TaskDatabase.getDatabase(application).taskDao()
    
    /**
     * LiveData containing all tasks.
     * The UI observes this and automatically updates when data changes.
     * Room handles running the query on a background thread.
     */
    val allTasks: LiveData<List<Task>> = taskDao.getAllTasks()
    
    /**
     * Insert a new task into the database.
     * Uses viewModelScope to automatically cancel when ViewModel is cleared.
     * Runs on IO dispatcher for database operations.
     * 
     * @param task The task to insert
     */
    fun insert(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.insertTask(task)
        }
    }
    
    /**
     * Update an existing task.
     * 
     * @param task The task with updated values
     */
    fun update(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.updateTask(task)
        }
    }
    
    /**
     * Delete a task from the database.
     * 
     * @param task The task to delete
     */
    fun delete(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.deleteTask(task)
        }
    }
    
    /**
     * Toggle the completion status of a task.
     * Creates a copy with the opposite isCompleted value and updates it.
     * 
     * @param task The task to toggle
     */
    fun toggleCompleted(task: Task) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedTask = task.copy(isCompleted = !task.isCompleted)
            taskDao.updateTask(updatedTask)
        }
    }
    
    /**
     * Get a specific task by its ID.
     * This is a suspend function to be called from a coroutine.
     * 
     * @param taskId The ID of the task to retrieve
     * @return The task if found, null otherwise
     */
    suspend fun getTaskById(taskId: Long): Task? {
        return taskDao.getTaskById(taskId)
    }
}
