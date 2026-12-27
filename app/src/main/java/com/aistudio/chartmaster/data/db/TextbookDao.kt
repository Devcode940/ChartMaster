package com.aistudio.chartmaster.data.db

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
        WHERE (title LIKE '%' || :pattern || '%' ESCAPE '\'
           OR category LIKE '%' || :pattern || '%' ESCAPE '\'
           OR subcategory LIKE '%' || :pattern || '%' ESCAPE '\'
           OR extractedText LIKE '%' || :pattern || '%' ESCAPE '\'
           OR conceptExplanation LIKE '%' || :pattern || '%' ESCAPE '\'
           OR keyLearningPoints LIKE '%' || :pattern || '%' ESCAPE '\'
           OR imageId LIKE '%' || :pattern || '%' ESCAPE '\')
          AND (:reviewStatus IS NULL OR reviewStatus = :reviewStatus)
        ORDER BY sortOrder ASC
        """
    )
    fun searchLessons(pattern: String, reviewStatus: String?): Flow<List<LessonWithProgress>>

    @Transaction
    @Query("SELECT * FROM lessons WHERE category = :category ORDER BY sortOrder ASC")
    fun observeByCategory(category: String): Flow<List<LessonWithProgress>>

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun countLessons(): Int

    @Query("SELECT imageId, sha256Short FROM lessons")
    suspend fun lessonSignatures(): List<LessonSignature>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<TextbookLessonEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLessonsIfAbsent(lessons: List<TextbookLessonEntity>)

    @Query("UPDATE lessons SET title = :title, category = :category, subcategory = :subcategory, sourceFileName = :sourceFileName, sourceFormat = :sourceFormat, sourceDimensions = :sourceDimensions, sha256Short = :sha256Short, drawableResId = :drawableResId, aspectRatio = :aspectRatio, bias = :bias, extractedText = :extractedText, conceptExplanation = :conceptExplanation, howToIdentify = :howToIdentify, howToReadSteps = :howToReadSteps, directionalInterpretation = :directionalInterpretation, confirmationConditions = :confirmationConditions, invalidationConditions = :invalidationConditions, commonMistakes = :commonMistakes, keyLearningPoints = :keyLearningPoints, illustrationType = :illustrationType, reviewStatus = :reviewStatus, reviewNote = :reviewNote, batchNumber = :batchNumber, relatedImageIds = :relatedImageIds, sortOrder = :sortOrder WHERE imageId = :imageId")
    suspend fun updateLesson(lesson: TextbookLessonEntity): Int

    // Atomic progress updates. The read-modify-write pattern in the repository could
    // lose concurrent updates (e.g. markViewed racing a bookmark toggle). The UPDATE
    // statements report the affected row count so the repository can atomically
    // fall back to an INSERT (via RoomDatabase.withTransaction) when the row does
    // not exist yet. INSERT OR IGNORE is used instead of SQLite UPSERT
    // (ON CONFLICT ... DO UPDATE) because UPSERT requires SQLite >= 3.24 and would
    // fail on devices with older platform SQLite (minSdk 24).
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProgressIfAbsent(progress: LessonProgressEntity)

    @Query(
        """
        UPDATE lesson_progress
        SET lastViewedAt = :now, viewCount = viewCount + 1
        WHERE imageId = :imageId
        """
    )
    suspend fun incrementViewCount(imageId: String, now: Long): Int

    @Query(
        """
        UPDATE lesson_progress
        SET isBookmarked = 1 - isBookmarked
        WHERE imageId = :imageId
        """
    )
    suspend fun flipBookmark(imageId: String): Int

    @Query(
        """
        UPDATE lesson_progress
        SET isCompleted = 1 - isCompleted, lastViewedAt = MAX(lastViewedAt, :now)
        WHERE imageId = :imageId
        """
    )
    suspend fun flipCompleted(imageId: String, now: Long): Int

    @Query("DELETE FROM lesson_progress")
    suspend fun clearAllProgress()

    // Marks a NEEDS_REVIEW lesson as VERIFIED. The affected-row count lets the
    // repository detect a no-op (e.g. the lesson is already verified) without a
    // separate read.
    @Query("UPDATE lessons SET reviewStatus = :status, reviewNote = :note WHERE imageId = :imageId")
    suspend fun markReviewed(imageId: String, status: String, note: String): Int
}
