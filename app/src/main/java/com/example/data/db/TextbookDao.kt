package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TextbookDao {

    @Transaction
    @Query("SELECT * FROM lessons ORDER BY sortOrder ASC")
    fun observeAllLessonsWithProgress(): Flow<List<LessonWithProgress>>

    @Transaction
    @Query("SELECT * FROM lessons WHERE imageId = :imageId LIMIT 1")
    fun observeLessonById(imageId: String): Flow<LessonWithProgress?>

    @Transaction
    @Query(
        """
        SELECT * FROM lessons
        WHERE title LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
           OR subcategory LIKE '%' || :query || '%'
           OR extractedText LIKE '%' || :query || '%'
           OR conceptExplanation LIKE '%' || :query || '%'
           OR keyLearningPoints LIKE '%' || :query || '%'
           OR imageId LIKE '%' || :query || '%'
        ORDER BY sortOrder ASC
        """
    )
    fun searchLessons(query: String): Flow<List<LessonWithProgress>>

    @Transaction
    @Query("SELECT * FROM lessons WHERE category = :category ORDER BY sortOrder ASC")
    fun observeByCategory(category: String): Flow<List<LessonWithProgress>>

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun countLessons(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<TextbookLessonEntity>)

    @Query("SELECT * FROM lesson_progress WHERE imageId = :imageId LIMIT 1")
    suspend fun getProgress(imageId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: LessonProgressEntity)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearAllProgress()
}
