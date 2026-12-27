package com.aistudio.chartmaster.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademyDao {
    @Query("SELECT * FROM journal_entries WHERE journalType = :type ORDER BY createdAt DESC")
    fun observeJournal(type: String): Flow<List<JournalEntryEntity>>

    @Insert
    suspend fun insertJournalEntry(entry: JournalEntryEntity)

    @Delete
    suspend fun deleteJournalEntry(entry: JournalEntryEntity)

    @Query("SELECT * FROM quiz_results ORDER BY takenAt DESC")
    fun observeQuizResults(): Flow<List<QuizResultEntity>>

    @Insert
    suspend fun insertQuizResult(result: QuizResultEntity)

    @Query("DELETE FROM quiz_results")
    suspend fun clearQuizResults()

    // Strategy Builder
    @Query("SELECT * FROM custom_strategies ORDER BY createdAt DESC")
    fun observeCustomStrategies(): Flow<List<CustomStrategyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomStrategy(strategy: CustomStrategyEntity)

    @Delete
    suspend fun deleteCustomStrategy(strategy: CustomStrategyEntity)

    // Chart Laboratory annotations
    @Query("SELECT * FROM chart_annotations WHERE scenarioId = :scenarioId ORDER BY createdAt ASC")
    fun observeAnnotationsForScenario(scenarioId: String): Flow<List<ChartAnnotationEntity>>

    @Query("SELECT * FROM chart_annotations ORDER BY createdAt DESC")
    fun observeAllAnnotations(): Flow<List<ChartAnnotationEntity>>

    @Insert
    suspend fun insertAnnotation(annotation: ChartAnnotationEntity)

    @Query("DELETE FROM chart_annotations WHERE scenarioId = :scenarioId")
    suspend fun clearAnnotationsForScenario(scenarioId: String)

    @Delete
    suspend fun deleteAnnotation(annotation: ChartAnnotationEntity)
}
