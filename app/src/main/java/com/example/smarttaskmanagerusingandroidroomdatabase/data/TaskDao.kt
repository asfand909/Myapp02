package com.example.smarttaskmanagerusingandroidroomdatabase.data

import androidx.lifecycle.LiveData
import androidx.room.*

/**
 * Data Access Object (DAO) for Task entity.
 * 
 * This interface defines all database operations for tasks.
 * Room will generate the implementation at compile time.
 * 
 * Using LiveData allows the UI to automatically observe changes
 * and update when the database is modified.
 */
@Dao
interface TaskDao {
    
    /**
     * Get all tasks ordered by creation date (newest first).
     * Returns LiveData so the UI can observe changes automatically.
     */
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): LiveData<List<Task>>
    
    /**
     * Get a single task by its ID.
     * Uses suspend for coroutine support.
     */
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Long): Task?
    
    /**
     * Insert a new task into the database.
     * OnConflictStrategy.REPLACE will update if the task already exists.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long
    
    /**
     * Update an existing task.
     */
    @Update
    suspend fun updateTask(task: Task)
    
    /**
     * Delete a task from the database.
     */
    @Delete
    suspend fun deleteTask(task: Task)
    
    /**
     * Delete all tasks (useful for clearing data).
     */
    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()
}
