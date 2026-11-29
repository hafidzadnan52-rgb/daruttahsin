package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "app_state")
data class AppStateEntity(
    @PrimaryKey val key: String,
    val jsonPayload: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "students_cache")
data class StudentCacheEntity(
    @PrimaryKey val id: String,
    val name: String,
    val studentClass: String,
    val totalZiyadah: Int,
    val latestRating: Int
)

@Dao
interface DaruttahsinDao {
    @Query("SELECT * FROM app_state WHERE `key` = 'bundle' LIMIT 1")
    fun observeBundle(): Flow<AppStateEntity?>

    @Query("SELECT * FROM app_state WHERE `key` = 'bundle' LIMIT 1")
    suspend fun getBundleOnce(): AppStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBundle(entity: AppStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudents(students: List<StudentCacheEntity>)

    @Query("DELETE FROM students_cache")
    suspend fun clearStudents()
}

@Database(
    entities = [AppStateEntity::class, StudentCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun daruttahsinDao(): DaruttahsinDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daruttahsin.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
