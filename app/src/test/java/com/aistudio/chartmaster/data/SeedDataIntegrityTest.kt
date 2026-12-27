package com.aistudio.chartmaster.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.data.db.ReviewStatus
import com.aistudio.chartmaster.data.db.TextbookLessonEntity
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Guards the integrity of the offline seed content: resource references, cross
 * references between datasets, and quiz/puzzle answer indices. These checks fail
 * fast when a seed batch, the strategy library, or the source manifest drift
 * apart — before any of it ships to a device.
 */
@RunWith(RobolectricTestRunner::class)
class SeedDataIntegrityTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun lesson(imageId: String, title: String, howToIdentify: String = "") =
        TextbookLessonEntity(
            imageId = imageId,
            title = title,
            category = TextbookCategories.CHART_PATTERNS,
            subcategory = "",
            sourceFileName = "",
            sourceFormat = "",
            sourceDimensions = "",
            sha256Short = "",
            drawableResId = 0,
            aspectRatio = 1f,
            bias = "NEUTRAL",
            extractedText = "",
            conceptExplanation = "",
            howToIdentify = howToIdentify,
            howToReadSteps = "",
            directionalInterpretation = "",
            confirmationConditions = "",
            invalidationConditions = "",
            commonMistakes = "",
            keyLearningPoints = "",
            illustrationType = "",
            reviewStatus = ReviewStatus.VERIFIED,
            reviewNote = "",
            batchNumber = 1,
            relatedImageIds = "",
            sortOrder = 0
        )

    @Test
    fun `seed image ids are unique`() {
        val ids = TextbookSeedData.lessons.map { it.imageId }
        assertEquals("Duplicate imageId in seed data", ids.size, ids.toSet().size)
        assertTrue(ids.isNotEmpty())
    }

    @Test
    fun `every drawable reference resolves to a real resource`() {
        TextbookSeedData.lessons.forEach { l ->
            assertTrue("drawableResId must be non-zero for ${l.imageId}", l.drawableResId != 0)
            val name = context.resources.getResourceName(l.drawableResId)
            assertTrue(
                "drawableResId ${l.drawableResId} for ${l.imageId} is not a drawable: $name",
                name.contains(":drawable/")
            )
        }
    }

    @Test
    fun `review status and bias use known values`() {
        val allowedBias = setOf("BULLISH", "BEARISH", "REVERSAL", "NEUTRAL")
        TextbookSeedData.lessons.forEach { l ->
            assertTrue(
                "Unknown reviewStatus '${l.reviewStatus}' for ${l.imageId}",
                l.reviewStatus in setOf(ReviewStatus.VERIFIED, ReviewStatus.NEEDS_REVIEW)
            )
            assertTrue(
                "Unknown bias '${l.bias}' for ${l.imageId}",
                l.bias in allowedBias
            )
        }
    }

    @Test
    fun `every seed category is a known constant`() {
        val known = TextbookCategories.all.toSet()
        TextbookSeedData.lessons.forEach { l ->
            assertTrue("Unknown category '${l.category}' for ${l.imageId}", l.category in known)
        }
    }

    @Test
    fun `related image ids reference existing lessons`() {
        val ids = TextbookSeedData.lessons.map { it.imageId }.toSet()
        TextbookSeedData.lessons.forEach { l ->
            l.relatedIdsList.forEach { related ->
                assertTrue("${l.imageId} references unknown related id '$related'", related in ids)
            }
        }
    }

    @Test
    fun `strategy linked lessons resolve to seed ids`() {
        val ids = TextbookSeedData.lessons.map { it.imageId }.toSet()
        StrategyLibraryData.all.forEach { s ->
            assertTrue("Strategy ${s.id} has no linked lessons", s.linkedLessonIds.isNotEmpty())
            s.linkedLessonIds.forEach { linked ->
                assertTrue(
                    "Strategy ${s.id} links unknown lesson '$linked'",
                    linked in ids
                )
            }
        }
    }

    @Test
    fun `quiz correct indices are within options`() {
        InteractiveQuizData.questions.forEach { q ->
            assertTrue("Quiz ${q.id} has no options", q.options.isNotEmpty())
            assertTrue(
                "Quiz ${q.id} correctIndex ${q.correctIndex} out of range",
                q.correctIndex in q.options.indices
            )
        }
    }

    @Test
    fun `puzzle correct indices are within options`() {
        LiquiditySweepPuzzleData.puzzles.forEach { p ->
            assertTrue("Puzzle ${p.id} has no liquidity options", p.optionsLiquidity.isNotEmpty())
            assertTrue("Puzzle ${p.id} liquidity index out of range", p.correctLiquidityIndex in p.optionsLiquidity.indices)
            assertTrue("Puzzle ${p.id} has no sweep options", p.optionsSweep.isNotEmpty())
            assertTrue("Puzzle ${p.id} sweep index out of range", p.correctSweepIndex in p.optionsSweep.indices)
            assertTrue("Puzzle ${p.id} has no mss options", p.optionsMss.isNotEmpty())
            assertTrue("Puzzle ${p.id} mss index out of range", p.correctMssIndex in p.optionsMss.indices)
        }
    }

    @Test
    fun `source manifest matches the seed image ids`() {
        val manifest = JSONObject(
            context.assets.open("source_manifest.json").bufferedReader().use { it.readText() }
        )
        val records = manifest.getJSONArray("records")
        // Duplicate copies are manifest-only records (they reference a canonical
        // image); every non-duplicate record must correspond to a seed lesson.
        val manifestIds = (0 until records.length())
            .map { records.getJSONObject(it) }
            .filter { it.isNull("duplicateOf") }
            .map { it.getString("imageId") }
            .toSet()
        val seedIds = TextbookSeedData.lessons.map { it.imageId }.toSet()

        assertEquals("Manifest/seed image id sets differ", seedIds, manifestIds)
    }

    @Test
    fun `splitField parses delimited lists and drops blanks`() {
        val entity = lesson("T-1", "Title", howToIdentify = "Step A ||  Step B |||| Step C  ")
        assertEquals(listOf("Step A", "Step B", "Step C"), entity.identifyList)

        val empty = lesson("T-2", "Title")
        assertTrue(empty.identifyList.isEmpty())
    }

    @Test
    fun `seed helper counts are consistent`() {
        val lessons = TextbookSeedData.lessons.map { LessonWithProgress(lesson = it, progress = null) }
        val verified = TextbookSeedData.verifiedCount(lessons)
        val needsReview = TextbookSeedData.needsReviewCount(lessons)

        assertEquals(TextbookSeedData.lessons.size, verified + needsReview)
        assertNotNull(TextbookSeedData.lessonsCountByCategory(lessons))
        assertNotNull(TextbookSeedData.completedCountByCategory(lessons))
    }

    @Test
    fun `batch 3 lessons are pending with no fabricated analysis`() {
        val batch3 = TextbookSeedData.lessons.filter { it.batchNumber == 3 }

        assertTrue("Batch 3 should contain the imported chart lessons", batch3.isNotEmpty())
        batch3.forEach { l ->
            assertEquals(
                "Batch 3 lesson ${l.imageId} must be NEEDS_REVIEW",
                ReviewStatus.NEEDS_REVIEW,
                l.reviewStatus
            )
            assertEquals("Batch 3 lesson ${l.imageId} must not have an illustration type", "UNREVIEWED", l.illustrationType)
            assertTrue("Batch 3 lesson ${l.imageId} must carry a review note", l.reviewNote.isNotBlank())
            // No analysis content may be fabricated before review.
            assertTrue("Batch 3 lesson ${l.imageId} must have empty extracted text", l.extractedText.isBlank())
            assertTrue("Batch 3 lesson ${l.imageId} must have empty concept explanation", l.conceptExplanation.isBlank())
            assertTrue("Batch 3 lesson ${l.imageId} must have empty how-to-identify", l.howToIdentify.isBlank())
            assertTrue("Batch 3 lesson ${l.imageId} must have empty how-to-read steps", l.howToReadSteps.isBlank())
            assertTrue("Batch 3 lesson ${l.imageId} must have empty directional interpretation", l.directionalInterpretation.isBlank())
        }
    }

    @Test
    fun `strategy linked lessons are verified`() {
        TextbookSeedData.lessons
            .filter { it.reviewStatus == ReviewStatus.NEEDS_REVIEW }
            .map { it.imageId }
            .let { pending ->
                StrategyLibraryData.all.forEach { s ->
                    s.linkedLessonIds.forEach { linked ->
                        assertFalse(
                            "Strategy ${s.id} links pending lesson '$linked'",
                            linked in pending
                        )
                    }
                }
            }
    }

    @Test
    fun `manifest statistics match the category constants`() {
        val manifest = JSONObject(
            context.assets.open("source_manifest.json").bufferedReader().use { it.readText() }
        )
        val records = manifest.getJSONArray("records")
        val formats = HashMap<String, Int>()
        for (i in 0 until records.length()) {
            val rec = records.getJSONObject(i)
            if (rec.isNull("duplicateOf")) {
                formats[rec.getString("format")] = (formats[rec.getString("format")] ?: 0) + 1
            }
        }

        assertEquals(
            "DUPLICATE_COUNT must mirror the manifest",
            manifest.getInt("duplicateCount"),
            TextbookCategories.DUPLICATE_COUNT
        )
        assertEquals(
            "REMAINING_AWAITING_UPLOAD must mirror the manifest",
            manifest.getInt("remainingAwaitingUpload"),
            TextbookCategories.REMAINING_AWAITING_UPLOAD
        )
        assertEquals(TextbookCategories.JPG_COUNT, formats.getOrDefault("JPG", 0))
        assertEquals(TextbookCategories.WEBP_COUNT, formats.getOrDefault("WEBP", 0))
        assertEquals(TextbookCategories.MP4_COUNT, formats.getOrDefault("MP4", 0))
    }
}
