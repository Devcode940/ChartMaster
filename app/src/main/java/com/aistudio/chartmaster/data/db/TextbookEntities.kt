package com.aistudio.chartmaster.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Exact review status for each processed source image.
 */
object ReviewStatus {
    const val VERIFIED = "VERIFIED"
    const val NEEDS_REVIEW = "NEEDS_REVIEW"
}

/**
 * Complete offline Forex textbook lesson entity representing exactly one source chart image.
 * Multi-item lists are stored with delimiter "||" for simple, zero-dependency offline SQLite storage.
 */
@Entity(
    tableName = "lessons",
    indices = [Index(value = ["category"], name = "index_lessons_category")]
)
data class TextbookLessonEntity(
    @PrimaryKey val imageId: String,
    val title: String,
    val category: String,
    val subcategory: String,
    val sourceFileName: String,
    val sourceFormat: String,
    val sourceDimensions: String,
    val sha256Short: String,
    val drawableResId: Int,
    val aspectRatio: Float,
    val bias: String, // "BULLISH", "BEARISH", "REVERSAL", "NEUTRAL"
    val extractedText: String,
    val conceptExplanation: String,
    val howToIdentify: String,
    val howToReadSteps: String,
    val directionalInterpretation: String,
    val confirmationConditions: String,
    val invalidationConditions: String,
    val commonMistakes: String,
    val keyLearningPoints: String,
    val illustrationType: String,
    val reviewStatus: String,
    val reviewNote: String,
    val batchNumber: Int,
    val relatedImageIds: String,
    val sortOrder: Int
) {
    fun splitField(raw: String): List<String> =
        raw.split("||").map { it.trim() }.filter { it.isNotEmpty() }

    val identifyList: List<String> get() = splitField(howToIdentify)
    val stepsList: List<String> get() = splitField(howToReadSteps)
    val confirmationsList: List<String> get() = splitField(confirmationConditions)
    val invalidationsList: List<String> get() = splitField(invalidationConditions)
    val mistakesList: List<String> get() = splitField(commonMistakes)
    val keyPointsList: List<String> get() = splitField(keyLearningPoints)
    val relatedIdsList: List<String> get() = splitField(relatedImageIds)
}

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val imageId: String,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false,
    val lastViewedAt: Long = 0L,
    val viewCount: Int = 0
)

data class LessonWithProgress(
    @Embedded val lesson: TextbookLessonEntity,
    @Relation(
        parentColumn = "imageId",
        entityColumn = "imageId"
    )
    val progress: LessonProgressEntity?
) {
    val isBookmarked: Boolean get() = progress?.isBookmarked == true
    val isCompleted: Boolean get() = progress?.isCompleted == true
    val lastViewedAt: Long get() = progress?.lastViewedAt ?: 0L
    val viewCount: Int get() = progress?.viewCount ?: 0
}

/**
 * Minimal projection of an indexed lesson (id + content hash) used to decide
 * whether a seed entry needs to be re-written during seeding.
 */
data class LessonSignature(
    val imageId: String,
    val sha256Short: String
)
