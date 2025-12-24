package com.example.smarttaskmanagerusingandroidroomdatabase.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Task Entity class representing a task in the database.
 * 
 * This class is annotated with @Entity to tell Room that this is a table.
 * Each property represents a column in the database table.
 * 
 * @property id Auto-generated unique identifier for each task
 * @property title The title/name of the task (required)
 * @property description Optional detailed description of the task
 * @property isCompleted Flag indicating whether the task is completed
 * @property createdAt Timestamp when the task was created
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val title: String,
    
    val description: String = "",
    
    val isCompleted: Boolean = false,
    
    val createdAt: Long = System.currentTimeMillis()
)
