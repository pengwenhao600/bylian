package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY importedAt DESC")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM units ORDER BY orderIndex ASC")
    fun observeAllUnits(): Flow<List<UnitEntity>>

    @Query("SELECT * FROM units WHERE courseId = :courseId ORDER BY orderIndex ASC")
    fun observeUnitsForCourse(courseId: String): Flow<List<UnitEntity>>

    @Query("SELECT * FROM units WHERE courseId = :courseId ORDER BY orderIndex ASC")
    suspend fun getUnitsForCourseOnce(courseId: String): List<UnitEntity>

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun getCourseCount(): Int

    @Query("SELECT * FROM courses WHERE id = :courseId LIMIT 1")
    suspend fun getCourseById(courseId: String): CourseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(units: List<UnitEntity>)

    @Query("DELETE FROM units WHERE courseId = :courseId")
    suspend fun deleteUnitsForCourse(courseId: String)

    @Query("DELETE FROM courses WHERE id = :courseId")
    suspend fun deleteCourseById(courseId: String)

    @Query("UPDATE units SET isCompleted = :completed WHERE courseId = :courseId AND id = :unitId")
    suspend fun updateCompleted(courseId: String, unitId: String, completed: Boolean)

    @Query("UPDATE units SET isBookmarked = :bookmarked WHERE courseId = :courseId AND id = :unitId")
    suspend fun updateBookmarked(courseId: String, unitId: String, bookmarked: Boolean)

    @Query("UPDATE units SET userNote = :note WHERE courseId = :courseId AND id = :unitId")
    suspend fun updateNote(courseId: String, unitId: String, note: String)

    @Query("UPDATE units SET bestQuizScore = :score, totalQuizCount = :total WHERE courseId = :courseId AND id = :unitId")
    suspend fun updateQuizScore(courseId: String, unitId: String, score: Int, total: Int)

    @Transaction
    suspend fun upsertCoursePreservingProgress(course: CourseEntity, incomingUnits: List<UnitEntity>) {
        val existingById = getUnitsForCourseOnce(course.id).associateBy { it.id }
        insertCourse(course)
        val merged = incomingUnits.map { u ->
            val prev = existingById[u.id]
            if (prev != null) {
                u.copy(
                    isCompleted = prev.isCompleted,
                    isBookmarked = prev.isBookmarked,
                    userNote = prev.userNote,
                    bestQuizScore = prev.bestQuizScore
                )
            } else u
        }
        deleteUnitsForCourse(course.id)
        insertUnits(merged)
    }
}

@Database(
    entities = [CourseEntity::class, UnitEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bailian_courses.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
