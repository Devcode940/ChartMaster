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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TextbookDaoTest {

    private lateinit var db: TextbookDatabase
    private lateinit var dao: TextbookDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, TextbookDatabase::class.java).build()
        dao = db.textbookDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun lesson(
        imageId: String,
        title: String,
        category: String,
        sortOrder: Int = 0
    ) = TextbookLessonEntity(
        imageId = imageId,
        title = title,
        category = category,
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
        sortOrder = sortOrder
    )

    @Test
    fun `insert and observe all lessons with progress`() = runTest {
        dao.insertLessons(listOf(lesson("A", "Alpha", "X"), lesson("B", "Beta", "Y")))

        val all = dao.observeAllLessonsWithProgress().first()

        assertEquals(2, all.size)
        assertEquals(listOf("A", "B"), all.map { it.lesson.imageId })
        all.forEach { assertNull(it.progress) }
    }

    @Test
    fun `search matches title category and imageId`() = runTest {
        dao.insertLessons(
            listOf(
                lesson("BTC-001", "Head And Shoulders", TextbookCategories.REVERSAL),
                lesson("BTC-002", "Falling Wedge", TextbookCategories.REVERSAL)
            )
        )

        val byTitle = dao.searchLessons("Head").first()
        assertEquals(listOf("BTC-001"), byTitle.map { it.lesson.imageId })

        val byCategory = dao.searchLessons(TextbookCategories.REVERSAL).first()
        assertEquals(2, byCategory.size)

        val byId = dao.searchLessons("BTC-002").first()
        assertEquals(listOf("BTC-002"), byId.map { it.lesson.imageId })
    }

    @Test
    fun `search honours escaped wildcard as literal`() = runTest {
        dao.insertLessons(
            listOf(
                lesson("T-1", "Risk 100_levels guide", "X"),
                lesson("T-2", "Risk 100X levels", "X")
            )
        )

        // '_' escaped with the backslash escape character must match literally.
        val escaped = dao.searchLessons("100\\_").first()
        assertEquals(listOf("T-1"), escaped.map { it.lesson.imageId })

        // An unescaped '_' is a LIKE wildcard and matches any single character.
        val unescaped = dao.searchLessons("100_").first()
        assertEquals(2, unescaped.size)
    }

    @Test
    fun `observe by category filters correctly`() = runTest {
        dao.insertLessons(listOf(lesson("A", "Alpha", "X"), lesson("B", "Beta", "Y")))

        val xLessons = dao.observeByCategory("X").first()
        assertEquals(listOf("A"), xLessons.map { it.lesson.imageId })
    }

    @Test
    fun `countLessons reflects inserted rows`() = runTest {
        assertEquals(0, dao.countLessons())
        dao.insertLessons(listOf(lesson("A", "Alpha", "X")))
        assertEquals(1, dao.countLessons())
    }

    @Test
    fun `incrementViewCount reports zero rows and insert is idempotent`() = runTest {
        // No row yet: UPDATE must report 0 so the repository knows to insert.
        assertEquals(0, dao.incrementViewCount("A", 1_000L))
        dao.insertProgressIfAbsent(
            LessonProgressEntity(imageId = "A", lastViewedAt = 1_000L, viewCount = 1)
        )
        // Ignoring an existing row keeps the original values.
        dao.insertProgressIfAbsent(
            LessonProgressEntity(imageId = "A", lastViewedAt = 9_999L, viewCount = 7)
        )
        assertEquals(1, dao.incrementViewCount("A", 2_000L))
        assertEquals(2, dao.incrementViewCount("A", 3_000L))

        val progress = dao.observeLessonById("A").first()?.progress
        assertNotNull(progress)
        assertEquals(3, progress!!.viewCount)
        assertEquals(3_000L, progress.lastViewedAt)
    }

    @Test
    fun `flipBookmark toggles and reports rows affected`() = runTest {
        assertEquals(0, dao.flipBookmark("A"))

        dao.insertProgressIfAbsent(LessonProgressEntity(imageId = "A"))
        assertEquals(1, dao.flipBookmark("A"))
        assertTrue(dao.observeLessonById("A").first()!!.progress!!.isBookmarked)

        assertEquals(1, dao.flipBookmark("A"))
        val progress = dao.observeLessonById("A").first()!!.progress!!
        assertFalse(progress.isBookmarked)
    }

    @Test
    fun `flipCompleted toggles and keeps the latest viewed time`() = runTest {
        assertEquals(0, dao.flipCompleted("A", 1_000L))

        dao.insertProgressIfAbsent(LessonProgressEntity(imageId = "A", lastViewedAt = 1_000L))
        dao.flipCompleted("A", 2_000L)
        dao.flipCompleted("A", 3_000L)

        val progress = dao.observeLessonById("A").first()!!.progress!!
        assertFalse(progress.isCompleted)
        assertEquals(3_000L, progress.lastViewedAt)
    }

    @Test
    fun `progress insert and flips are independent of each other`() = runTest {
        dao.insertProgressIfAbsent(LessonProgressEntity(imageId = "A"))
        dao.incrementViewCount("A", 1_000L)
        dao.flipBookmark("A")
        dao.flipCompleted("A", 1_000L)

        val progress = dao.observeLessonById("A").first()!!.progress!!
        assertTrue(progress.isBookmarked)
        assertTrue(progress.isCompleted)
        assertEquals(1, progress.viewCount)
    }

    @Test
    fun `clearAllProgress removes progress but keeps lessons`() = runTest {
        dao.insertLessons(listOf(lesson("A", "Alpha", "X")))
        dao.insertProgressIfAbsent(LessonProgressEntity(imageId = "A"))
        dao.incrementViewCount("A", 1_000L)
        dao.flipBookmark("A")

        dao.clearAllProgress()

        val all = dao.observeAllLessonsWithProgress().first()
        assertEquals(1, all.size)
        assertNull(all.first().progress)
    }

    @Test
    fun `markReviewed updates status and note and reports rows affected`() = runTest {
        dao.insertLessons(
            listOf(lesson("A", "Alpha", "X").copy(reviewStatus = ReviewStatus.NEEDS_REVIEW))
        )

        assertEquals(1, dao.markReviewed("A", ReviewStatus.VERIFIED, "Reviewed."))
        val updated = dao.observeLessonById("A").first()!!.lesson
        assertEquals(ReviewStatus.VERIFIED, updated.reviewStatus)
        assertEquals("Reviewed.", updated.reviewNote)

        assertEquals(1, dao.markReviewed("A", ReviewStatus.NEEDS_REVIEW, "Re-flagged."))
        val reflag = dao.observeLessonById("A").first()!!.lesson
        assertEquals(ReviewStatus.NEEDS_REVIEW, reflag.reviewStatus)
    }

    @Test
    fun `lessonSignatures reports id and hash for seeding`() = runTest {
        dao.insertLessons(
            listOf(lesson("A", "Alpha", "X").copy(sha256Short = "hash-a"))
        )

        val signatures = dao.lessonSignatures()

        assertEquals(1, signatures.size)
        assertEquals("A", signatures.first().imageId)
        assertEquals("hash-a", signatures.first().sha256Short)
    }
}
