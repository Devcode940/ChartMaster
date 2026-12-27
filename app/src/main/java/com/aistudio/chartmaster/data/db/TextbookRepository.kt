package com.aistudio.chartmaster.data.db

import com.aistudio.chartmaster.data.TextbookSeedData
import kotlinx.coroutines.flow.Flow

class TextbookRepository(private val db: TextbookDatabase) {

    private val dao = db.textbookDao()

    val allLessons: Flow<List<LessonWithProgress>> = dao.observeAllLessonsWithProgress()

    fun observeLesson(imageId: String): Flow<LessonWithProgress?> = dao.observeLessonById(imageId)

    fun search(query: String, reviewStatus: String? = null): Flow<List<LessonWithProgress>> =
        dao.searchLessons(escapeLikePattern(query.trim()), reviewStatus)

    fun byCategory(category: String): Flow<List<LessonWithProgress>> = dao.observeByCategory(category)

    suspend fun ensureSeeded() {
        val seed = TextbookSeedData.lessons
        // Only write what changed: new lessons are inserted, and existing lessons
        // are re-written only when their content hash differs (e.g. corrected
        // metadata or updated analysis). Avoids rewriting the full table on every
        // launch while keeping seed data fresh across builds.
        val existing = dao.lessonSignatures().associateBy { it.imageId }
        val newLessons = seed.filter { it.imageId !in existing }
        val changedLessons = seed.filter { lesson ->
            lesson.imageId in existing && existing[lesson.imageId]?.sha256Short != lesson.sha256Short
        }
        if (newLessons.isNotEmpty()) {
            dao.insertLessonsIfAbsent(newLessons)
        }
        if (changedLessons.isNotEmpty()) {
            changedLessons.forEach { dao.updateLesson(it) }
        }
    }

    suspend fun markReviewed(imageId: String) {
        db.withTransaction {
            dao.markReviewed(
                imageId = imageId,
                status = ReviewStatus.VERIFIED,
                note = "Reviewed and verified."
            )
        }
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
