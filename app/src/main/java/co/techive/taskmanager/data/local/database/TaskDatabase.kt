package co.techive.taskmanager.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import co.techive.taskmanager.data.local.dao.TaskDao
import co.techive.taskmanager.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class],
    version = 2,
    exportSchema = true
)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}