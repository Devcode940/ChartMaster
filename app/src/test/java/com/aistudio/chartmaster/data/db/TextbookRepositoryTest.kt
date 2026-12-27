package com.aistudio.chartmaster.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.aistudio.chartmaster.data.TextbookCategories
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TextbookRepositoryTest {

    private lateinit var db: TextbookDatabase
    private lateinit var repository: TextbookRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TextbookDatabase::class.java).build()
        repository = TextbookRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun lesson(imageId: String, title: String) = TextbookLessonEntity(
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
        howToIdentify = "",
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
    fun `search escapes like wildcards for the user`() = runTest {
        db.textbookDao().insertLessons(
            listOf(
                lesson("T-1", "Risk 100_levels guide"),
                lesson("T-2", "Risk 100X levels")
            )
        )

        // The repository must escape the user's '_' so it matches literally.
        val escaped = repository.search("100_").first()
        assertEquals(listOf("T-1"), escaped.map { it.lesson.imageId })

        // An escaped '%' must also match literally.
        db.textbookDao().insertLessons(listOf(lesson("T-3", "50% retracement")))
        val percent = repository.search("50%").first()
        assertEquals(listOf("T-3"), percent.map { it.lesson.imageId })
    }

    @Test
    fun `search trims surrounding whitespace`() = runTest {
        db.textbookDao().insertLessons(listOf(lesson("T-1", "Alpha lesson")))

        assertEquals(1, repository.search("  Alpha  ").first().size)
    }

    @Test
    fun `markViewed increments view count each call`() = runTest {
        repository.markViewed("T-1")
        repository.markViewed("T-1")
        repository.markViewed("T-1")

        val progress = repository.observeLesson("T-1").first()?.progress
        assertTrue(progress!!.viewCount == 3)
    }

    @Test
    fun `toggleBookmark and toggleCompleted mutate independently`() = runTest {
        repository.toggleBookmark("T-1")
        repository.toggleCompleted("T-1")

        val progress = repository.observeLesson("T-1").first()?.progress!!
        assertTrue(progress.isBookmarked)
        assertTrue(progress.isCompleted)
        assertFalse(progress.viewCount > 0)
    }

    @Test
    fun `resetAllProgress clears bookmarks and completions`() = runTest {
        db.textbookDao().insertLessons(listOf(lesson("T-1", "Alpha")))
        repository.toggleBookmark("T-1")
        repository.toggleCompleted("T-1")
        repository.markViewed("T-1")

        repository.resetAllProgress()

        val progress = repository.observeLesson("T-1").first()?.progress
        assertNull(progress)
    }

    @Test
    fun `byCategory returns only matching lessons`() = runTest {
        db.textbookDao().insertLessons(
            listOf(
                lesson("T-1", "Alpha"),
                lesson("T-2", "Beta").copy(category = TextbookCategories.FVG)
            )
        )

        val fvg = repository.byCategory(TextbookCategories.FVG).first()
        assertEquals(listOf("T-2"), fvg.map { it.lesson.imageId })
    }

    @Test
    fun `markReviewed flips a pending lesson to verified`() = runTest {
        db.textbookDao().insertLessons(
            listOf(lesson("T-1", "Alpha").copy(reviewStatus = ReviewStatus.NEEDS_REVIEW))
        )

        repository.markReviewed("T-1")

        val updated = repository.observeLesson("T-1").first().lesson
        assertEquals(ReviewStatus.VERIFIED, updated.reviewStatus)
    }

    @Test
    fun `search can filter by review status`() = runTest {
        db.textbookDao().insertLessons(
            listOf(
                lesson("T-1", "Alpha chart").copy(reviewStatus = ReviewStatus.VERIFIED),
                lesson("T-2", "Alpha chart").copy(reviewStatus = ReviewStatus.NEEDS_REVIEW)
            )
        )

        val verified = repository.search("Alpha", ReviewStatus.VERIFIED).first()
        assertEquals(listOf("T-1"), verified.map { it.lesson.imageId })

        val pending = repository.search("Alpha", ReviewStatus.NEEDS_REVIEW).first()
        assertEquals(listOf("T-2"), pending.map { it.lesson.imageId })

        val all = repository.search("Alpha").first()
        assertEquals(2, all.size)
    }
}
