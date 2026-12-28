package com.devcode.chartmaster.data

import com.devcode.chartmaster.data.db.LessonWithProgress

object PatternDeepDiveCatalog {
    private val all: Map<String, PatternDeepDive> =
        PatternDeepDiveBatch1.items + PatternDeepDiveBatch2.items

    fun forImageId(imageId: String): PatternDeepDive? = all[imageId]

    fun completeCount(items: List<LessonWithProgress>): Int =
        items.count { evaluatePatternQuality(it.lesson, forImageId(it.lesson.imageId)).isComplete }

    fun pendingQualityCount(items: List<LessonWithProgress>): Int =
        items.count { !evaluatePatternQuality(it.lesson, forImageId(it.lesson.imageId)).isComplete }
}
