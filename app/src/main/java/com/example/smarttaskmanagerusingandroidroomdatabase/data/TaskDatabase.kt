package com.example.smarttaskmanagerusingandroidroomdatabase.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room Database class for the Smart Task Manager app.
 * 
 * This is the main access point for the underlying SQLite database.
 * Uses singleton pattern to ensure only one instance exists.
 * 
 * @Database annotation specifies:
 * - entities: List of all entity classes (tables)
 * - version: Database version for migrations
 * - exportSchema: Whether to export schema to a folder
 */
@Database(
    entities = [Task::class],
    version = 1,
    exportSchema = false
)
abstract class TaskDatabase : RoomDatabase() {
    
    /**
     * Abstract method to get the TaskDao.
     * Room will generate the implementation.
     */
    abstract fun taskDao(): TaskDao
    
    companion object {
        // Volatile ensures visibility of changes across threads
        @Volatile
        private var INSTANCE: TaskDatabase? = null
        
        /**
         * Get the singleton instance of the database.
         * Uses double-checked locking for thread safety.
         * 
         * @param context Application context
         * @return The TaskDatabase instance
         */
        fun getDatabase(context: Context): TaskDatabase {
            // If instance exists, return it
            return INSTANCE ?: synchronized(this) {
                // Double-check inside synchronized block
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TaskDatabase::class.java,
                    "task_database"
                )
                    .fallbackToDestructiveMigration() // Recreate DB if migration fails
                    .build()
                
                INSTANCE = instance
                instance
            }
        }
    }
}
