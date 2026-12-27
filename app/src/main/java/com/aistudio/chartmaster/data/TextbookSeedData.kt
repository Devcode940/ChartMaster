package com.aistudio.chartmaster.data

import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.data.db.ReviewStatus
import com.aistudio.chartmaster.data.db.TextbookLessonEntity

/**
 * Unified offline seed catalog for all individually analyzed source chart images.
 * Contains 21 verified/flagged source lessons (BTC-001 through BTC-021) plus
 * 612 charts auto-imported from the chart-library PDF (BTC-022 through BTC-633),
 * which start as NEEDS_REVIEW until their technical-analysis fields are written.
 */
object TextbookSeedData {
    val lessons: List<TextbookLessonEntity> =
        TextbookSeedBatch1.items + TextbookSeedBatch2.items + TextbookSeedBatch3.items

    fun lessonsCountByCategory(items: List<LessonWithProgress>): Map<String, Int> =
        items.groupingBy { it.lesson.category }.eachCount()

    fun completedCountByCategory(items: List<LessonWithProgress>): Map<String, Int> =
        items.filter { it.isCompleted }.groupingBy { it.lesson.category }.eachCount()

    fun verifiedCount(items: List<LessonWithProgress>): Int =
        items.count { it.lesson.reviewStatus == ReviewStatus.VERIFIED }

    fun needsReviewCount(items: List<LessonWithProgress>): Int =
        items.count { it.lesson.reviewStatus == ReviewStatus.NEEDS_REVIEW }
}
