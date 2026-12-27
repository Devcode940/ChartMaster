package com.aistudio.chartmaster.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val journalType: String, // "BACKTEST" or "TRADE"
    val pair: String,
    val timeframe: String,
    val strategy: String,
    val direction: String, // "LONG" or "SHORT"
    val riskPercent: Double,
    val plannedRR: Double,
    val outcome: String, // "WIN", "LOSS", "BE", "OPEN"
    val rMultiple: Double,
    val notes: String,
    val accuracyTag: String, // "VERIFIED_HISTORY" or "HYPOTHETICAL"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizType: String,
    val score: Int,
    val total: Int,
    val takenAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_strategies")
data class CustomStrategyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val marketDirection: String,
    val structureRule: String,
    val liquidityRule: String,
    val zoneRule: String,
    val fibRule: String,
    val confirmationRule: String,
    val indicatorRule: String,
    val timeframeRule: String,
    val entryRules: String,
    val exitRules: String,
    val invalidationRules: String,
    val riskPercent: Double,
    val minRR: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chart_annotations")
data class ChartAnnotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scenarioId: String,
    val title: String,
    val toolType: String, // "TRENDLINE", "HLINE", "FIB", "RECT", "TEXT"
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val label: String,
    val createdAt: Long = System.currentTimeMillis()
)
