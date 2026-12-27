package com.example.data.db

import com.example.data.TextbookSeedData
import kotlinx.coroutines.flow.Flow

class TextbookRepository(private val dao: TextbookDao) {

    val allLessons: Flow<List<LessonWithProgress>> = dao.observeAllLessonsWithProgress()

    fun observeLesson(imageId: String): Flow<LessonWithProgress?> = dao.observeLessonById(imageId)

    fun search(query: String): Flow<List<LessonWithProgress>> = dao.searchLessons(query.trim())

    fun byCategory(category: String): Flow<List<LessonWithProgress>> = dao.observeByCategory(category)

    suspend fun ensureSeeded() {
        val seed = TextbookSeedData.lessons
        // Idempotent upsert keeps drawable IDs and corrected metadata fresh across builds
        dao.insertLessons(seed)
    }

    suspend fun markViewed(imageId: String) {
        val existing = dao.getProgress(imageId)
        val updated = (existing ?: LessonProgressEntity(imageId = imageId)).copy(
            lastViewedAt = System.currentTimeMillis(),
            viewCount = (existing?.viewCount ?: 0) + 1
        )
        dao.upsertProgress(updated)
    }

    suspend fun toggleBookmark(imageId: String) {
        val existing = dao.getProgress(imageId)
        val updated = (existing ?: LessonProgressEntity(imageId = imageId)).copy(
            isBookmarked = !(existing?.isBookmarked ?: false)
        )
        dao.upsertProgress(updated)
    }

    suspend fun toggleCompleted(imageId: String) {
        val existing = dao.getProgress(imageId)
        val updated = (existing ?: LessonProgressEntity(imageId = imageId)).copy(
            isCompleted = !(existing?.isCompleted ?: false),
            lastViewedAt = maxOf(existing?.lastViewedAt ?: 0L, System.currentTimeMillis())
        )
        dao.upsertProgress(updated)
    }

    suspend fun resetAllProgress() {
        dao.clearAllProgress()
    }
}
