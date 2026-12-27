package com.example.data

import com.example.data.db.LessonWithProgress
import com.example.data.db.ReviewStatus
import com.example.data.db.TextbookLessonEntity

/**
 * Unified offline seed catalog for all individually analyzed source chart images.
 * Currently contains 21 verified/flagged source lessons (BTC-001 through BTC-021).
 */
object TextbookSeedData {
    val lessons: List<TextbookLessonEntity> =
        TextbookSeedBatch1.items + TextbookSeedBatch2.items

    fun lessonsCountByCategory(items: List<LessonWithProgress>): Map<String, Int> =
        items.groupingBy { it.lesson.category }.eachCount()

    fun completedCountByCategory(items: List<LessonWithProgress>): Map<String, Int> =
        items.filter { it.isCompleted }.groupingBy { it.lesson.category }.eachCount()

    fun verifiedCount(items: List<LessonWithProgress>): Int =
        items.count { it.lesson.reviewStatus == ReviewStatus.VERIFIED }

    fun needsReviewCount(items: List<LessonWithProgress>): Int =
        items.count { it.lesson.reviewStatus == ReviewStatus.NEEDS_REVIEW }
}
