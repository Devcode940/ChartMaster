package com.aistudio.chartmaster.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aistudio.chartmaster.data.db.AcademyDao
import com.aistudio.chartmaster.data.db.ChartAnnotationEntity
import com.aistudio.chartmaster.data.db.CustomStrategyEntity
import com.aistudio.chartmaster.data.db.JournalEntryEntity
import com.aistudio.chartmaster.data.db.QuizResultEntity
import com.aistudio.chartmaster.data.db.TextbookDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Validated draft of a journal entry, produced by the entry form and consumed by
 * [AcademyViewModel.addJournalEntry]. Keeping the payload in one data class avoids
 * positional-argument mix-ups at call sites.
 */
data class JournalEntryDraft(
    val journalType: String,
    val pair: String,
    val timeframe: String,
    val strategy: String,
    val direction: String,
    val riskPercent: Double,
    val plannedRR: Double,
    val outcome: String,
    val rMultiple: Double,
    val notes: String,
    val accuracyTag: String
)

class AcademyViewModel(
    private val dao: AcademyDao
) : ViewModel() {

    val backtestEntries: StateFlow<List<JournalEntryEntity>> = dao.observeJournal("BACKTEST")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tradeEntries: StateFlow<List<JournalEntryEntity>> = dao.observeJournal("TRADE")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val quizResults: StateFlow<List<QuizResultEntity>> = dao.observeQuizResults()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val customStrategies: StateFlow<List<CustomStrategyEntity>> = dao.observeCustomStrategies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allAnnotations: StateFlow<List<ChartAnnotationEntity>> = dao.observeAllAnnotations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun observeAnnotations(scenarioId: String): Flow<List<ChartAnnotationEntity>> =
        dao.observeAnnotationsForScenario(scenarioId)

    fun addJournalEntry(draft: JournalEntryDraft) {
        viewModelScope.launch {
            dao.insertJournalEntry(
                JournalEntryEntity(
                    journalType = draft.journalType,
                    pair = draft.pair.trim().uppercase().ifBlank { "EURUSD" },
                    timeframe = draft.timeframe.trim().ifBlank { "1H" },
                    strategy = draft.strategy.trim().ifBlank { "Unspecified" },
                    direction = draft.direction,
                    riskPercent = draft.riskPercent.coerceIn(0.0, 100.0),
                    plannedRR = draft.plannedRR.coerceIn(0.0, 50.0),
                    outcome = draft.outcome,
                    rMultiple = draft.rMultiple.coerceIn(-100.0, 100.0),
                    notes = draft.notes.trim(),
                    accuracyTag = draft.accuracyTag
                )
            )
        }
    }

    fun deleteJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch {
            dao.deleteJournalEntry(entry)
        }
    }

    fun recordQuizResult(quizType: String, score: Int, total: Int) {
        viewModelScope.launch {
            dao.insertQuizResult(
                QuizResultEntity(
                    quizType = quizType,
                    score = score.coerceAtLeast(0),
                    total = total.coerceAtLeast(1)
                )
            )
        }
    }

    fun clearQuizResults() {
        viewModelScope.launch {
            dao.clearQuizResults()
        }
    }

    fun saveCustomStrategy(strategy: CustomStrategyEntity) {
        viewModelScope.launch {
            dao.upsertCustomStrategy(strategy)
        }
    }

    fun deleteCustomStrategy(strategy: CustomStrategyEntity) {
        viewModelScope.launch {
            dao.deleteCustomStrategy(strategy)
        }
    }

    fun addAnnotation(
        scenarioId: String,
        title: String,
        toolType: String,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        label: String
    ) {
        viewModelScope.launch {
            dao.insertAnnotation(
                ChartAnnotationEntity(
                    scenarioId = scenarioId,
                    title = title,
                    toolType = toolType,
                    x1 = x1,
                    y1 = y1,
                    x2 = x2,
                    y2 = y2,
                    label = label.trim()
                )
            )
        }
    }

    fun deleteAnnotation(annotation: ChartAnnotationEntity) {
        viewModelScope.launch {
            dao.deleteAnnotation(annotation)
        }
    }

    fun clearAnnotations(scenarioId: String) {
        viewModelScope.launch {
            dao.clearAnnotationsForScenario(scenarioId)
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = TextbookDatabase.getInstance(context.applicationContext)
            return AcademyViewModel(db.academyDao()) as T
        }
    }
}
