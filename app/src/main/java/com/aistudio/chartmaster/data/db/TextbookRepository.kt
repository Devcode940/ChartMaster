package com.aistudio.chartmaster.data.db

import com.aistudio.chartmaster.data.TextbookSeedData
import kotlinx.coroutines.flow.Flow

class TextbookRepository(private val db: TextbookDatabase) {

    private val dao = db.textbookDao()

    val allLessons: Flow<List<LessonWithProgress>> = dao.observeAllLessonsWithProgress()

    fun observeLesson(imageId: String): Flow<LessonWithProgress?> = dao.observeLessonById(imageId)

    fun search(query: String): Flow<List<LessonWithProgress>> =
        dao.searchLessons(escapeLikePattern(query.trim()))

    fun byCategory(category: String): Flow<List<LessonWithProgress>> = dao.observeByCategory(category)

    suspend fun ensureSeeded() {
        val seed = TextbookSeedData.lessons
        // Idempotent upsert keeps drawable IDs and corrected metadata fresh across builds
        dao.insertLessons(seed)
    }

    suspend fun markViewed(imageId: String) {
        val now = System.currentTimeMillis()
        // UPDATE-then-INSERT inside one transaction: atomic, and compatible with the
        // platform SQLite on all supported Android versions.
        db.withTransaction {
            if (dao.incrementViewCount(imageId, now) == 0) {
                dao.insertProgressIfAbsent(
                    LessonProgressEntity(imageId = imageId, lastViewedAt = now, viewCount = 1)
                )
            }
        }
    }

    suspend fun toggleBookmark(imageId: String) {
        db.withTransaction {
            if (dao.flipBookmark(imageId) == 0) {
                dao.insertProgressIfAbsent(
                    LessonProgressEntity(imageId = imageId, isBookmarked = true)
                )
            }
        }
    }

    suspend fun toggleCompleted(imageId: String) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            if (dao.flipCompleted(imageId, now) == 0) {
                dao.insertProgressIfAbsent(
                    LessonProgressEntity(imageId = imageId, isCompleted = true, lastViewedAt = now)
                )
            }
        }
    }

    suspend fun resetAllProgress() {
        dao.clearAllProgress()
    }

    /**
     * Escapes LIKE wildcard characters so a literal '%' or '_' in user input is
     * matched as-is. The DAO query uses ESCAPE '\' to honour these escapes.
     */
    private fun escapeLikePattern(raw: String): String =
        raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
