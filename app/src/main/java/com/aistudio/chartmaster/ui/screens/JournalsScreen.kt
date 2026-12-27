package com.aistudio.chartmaster.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aistudio.chartmaster.data.db.JournalEntryEntity
import com.aistudio.chartmaster.ui.AcademyViewModel.JournalEntryDraft
import com.aistudio.chartmaster.ui.components.SectionCard
import kotlin.math.abs
import kotlin.math.max

private data class JournalStats(
    val total: Int,
    val closed: Int,
    val wins: Int,
    val losses: Int,
    val bes: Int,
    val winRatePct: Double,
    val lossRatePct: Double,
    val avgWinR: Double,
    val avgLossR: Double,
    val expectancyR: Double,
    val profitFactor: Double?,
    val maxDrawdownR: Double,
    val maxWinStreak: Int,
    val maxLossStreak: Int,
    val netR: Double,
    val equityPoints: List<Float>
)

private fun computeStats(entries: List<JournalEntryEntity>): JournalStats {
    val chronological = entries.sortedBy { it.createdAt }
    val closed = chronological.filter { it.outcome != "OPEN" }
    val wins = closed.filter { it.outcome == "WIN" }
    val losses = closed.filter { it.outcome == "LOSS" }
    val bes = closed.count { it.outcome == "BE" }

    val winRate = if (closed.isNotEmpty()) wins.size.toDouble() / closed.size else 0.0
    val lossRate = if (closed.isNotEmpty()) losses.size.toDouble() / closed.size else 0.0
    val avgWin = if (wins.isNotEmpty()) wins.sumOf { it.rMultiple } / wins.size else 0.0
    val avgLoss = if (losses.isNotEmpty()) abs(losses.sumOf { it.rMultiple } / losses.size) else 0.0
    val expectancy = (winRate * avgWin) - (lossRate * avgLoss)

    val grossProfit = wins.sumOf { it.rMultiple.coerceAtLeast(0.0) }
    val grossLoss = abs(losses.sumOf { it.rMultiple.coerceAtMost(0.0) })
    val pf = if (grossLoss > 0.0) grossProfit / grossLoss else null

    var equity = 0.0
    var peak = 0.0
    var maxDd = 0.0
    var curWin = 0
    var maxWin = 0
    var curLoss = 0
    var maxLoss = 0
    val curve = mutableListOf(0f)

    closed.forEach { e ->
        equity += e.rMultiple
        curve += equity.toFloat()
        if (equity > peak) peak = equity
        val dd = peak - equity
        if (dd > maxDd) maxDd = dd

        when (e.outcome) {
            "WIN" -> {
                curWin++
                curLoss = 0
                if (curWin > maxWin) maxWin = curWin
            }
            "LOSS" -> {
                curLoss++
                curWin = 0
                if (curLoss > maxLoss) maxLoss = curLoss
            }
            else -> {
                curWin = 0
                curLoss = 0
            }
        }
    }

    return JournalStats(
        total = entries.size,
        closed = closed.size,
        wins = wins.size,
        losses = losses.size,
        bes = bes,
        winRatePct = winRate * 100.0,
        lossRatePct = lossRate * 100.0,
        avgWinR = avgWin,
        avgLossR = avgLoss,
        expectancyR = expectancy,
        profitFactor = pf,
        maxDrawdownR = maxDd,
        maxWinStreak = maxWin,
        maxLossStreak = maxLoss,
        netR = equity,
        equityPoints = curve
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalsScreen(
    backtestEntries: List<JournalEntryEntity>,
    tradeEntries: List<JournalEntryEntity>,
    onAddEntry: (JournalEntryDraft) -> Unit,
    onDeleteEntry: (JournalEntryEntity) -> Unit,
    onBack: () -> Unit,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var showAddDialog by remember { mutableStateOf(false) }

    val activeType = if (selectedTab == 0) "BACKTEST" else "TRADE"
    val activeList = if (selectedTab == 0) backtestEntries else tradeEntries
    val stats = remember(activeList) { computeStats(activeList) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Backtesting & Trade Journal", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (selectedTab == 0) "Simulated backtest samples" else "Personal actual/paper trade log",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("journals_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("journals_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Log journal entry")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Backtesting (${backtestEntries.size})") },
                    modifier = Modifier.testTag("journal_tab_backtest")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Trade Log (${tradeEntries.size})") },
                    modifier = Modifier.testTag("journal_tab_trade")
                )
            }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Full Statistics Dashboard
                    item {
                        SectionCard(title = if (selectedTab == 0) "Simulated Backtest Statistics" else "Actual Trade Statistics") {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatMini("NET R", "${if (stats.netR >= 0) "+" else ""}${"%.2f".format(stats.netR)}R")
                                StatMini("WIN RATE", if (stats.closed > 0) "${"%.1f".format(stats.winRatePct)}%" else "—")
                                StatMini("LOSS RATE", if (stats.closed > 0) "${"%.1f".format(stats.lossRatePct)}%" else "—")
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatMini("AVG WIN", "${"%.2f".format(stats.avgWinR)}R")
                                StatMini("AVG LOSS", "-${"%.2f".format(stats.avgLossR)}R")
                                StatMini("EXPECTANCY", "${if (stats.expectancyR >= 0) "+" else ""}${"%.2f".format(stats.expectancyR)}R")
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatMini("PROFIT FACTOR", stats.profitFactor?.let { "%.2f".format(it) } ?: "—")
                                StatMini("MAX DD", "-${"%.2f".format(stats.maxDrawdownR)}R")
                                StatMini("STREAKS W/L", "${stats.maxWinStreak} / ${stats.maxLossStreak}")
                            }

                            if (stats.equityPoints.size >= 2) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("EQUITY CURVE (CUMULATIVE R)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                EquityCurveCanvas(points = stats.equityPoints)
                            }
                            Text(
                                "Computed strictly from entries YOU log (${stats.closed} closed / ${stats.total} total). Zero fabricated statistics or guaranteed returns.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (activeList.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (selectedTab == 0) "No backtest samples logged yet" else "No trade entries logged yet",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Tap + to record pair, timeframe, strategy, direction, risk %, R-multiple, and notes. Simulated and actual records are kept strictly separate.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(activeList, key = { it.id }) { entry ->
                            JournalEntryCard(entry = entry, onDelete = { onDeleteEntry(entry) })
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showAddDialog) {
        AddJournalEntryDialog(
            journalType = activeType,
            onDismiss = { showAddDialog = false },
            onSave = { draft ->
                onAddEntry(draft)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun EquityCurveCanvas(points: List<Float>) {
    val lineColor = if ((points.lastOrNull() ?: 0f) >= 0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val zeroColor = MaterialTheme.colorScheme.outlineVariant
    val bgColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .padding(10.dp)
    ) {
        val minV = minOf(0f, points.minOrNull() ?: 0f)
        val maxV = maxOf(0f, points.maxOrNull() ?: 0f)
        val span = max(0.5f, maxV - minV)
        val zeroY = size.height * (1f - (0f - minV) / span)
        drawLine(zeroColor, Offset(0f, zeroY), Offset(size.width, zeroY), strokeWidth = 1.6f)

        val stepX = if (points.size > 1) size.width / (points.size - 1).toFloat() else size.width
        val path = Path()
        points.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height * (1f - (v - minV) / span)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(lineColor, radius = 4f, center = Offset(x, y))
        }
        drawPath(path, lineColor, style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntryEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${entry.pair} • ${entry.timeframe}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            entry.direction,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "${entry.outcome} (${if (entry.rMultiple >= 0) "+" else ""}${"%.1f".format(entry.rMultiple)}R)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_journal_${entry.id}")) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete entry", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("Strategy: ${entry.strategy}  •  Risk ${entry.riskPercent}%  •  Planned 1:${entry.plannedRR}", style = MaterialTheme.typography.bodySmall)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    entry.accuracyTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            if (entry.notes.isNotBlank()) {
                Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AddJournalEntryDialog(
    journalType: String,
    onDismiss: () -> Unit,
    onSave: (JournalEntryDraft) -> Unit
) {
    var pair by remember { mutableStateOf("EURUSD") }
    var timeframe by remember { mutableStateOf("15m") }
    var strategy by remember { mutableStateOf("Breakout + Retest") }
    var direction by remember { mutableStateOf("LONG") }
    var riskPct by remember { mutableStateOf("1.0") }
    var plannedRR by remember { mutableStateOf("2.0") }
    var outcome by remember { mutableStateOf("WIN") }
    var rMult by remember { mutableStateOf("2.0") }
    var notes by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf(if (journalType == "BACKTEST") "HYPOTHETICAL" else "VERIFIED_HISTORY") }

    val riskValue = riskPct.toDoubleOrNull()
    val rrValue = plannedRR.toDoubleOrNull()
    val rValue = rMult.toDoubleOrNull()
    val invalidFields = buildList {
        if (riskValue == null) add("Risk%")
        if (rrValue == null) add("Plan R:R")
        if (rValue == null) add("Net R")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (journalType == "BACKTEST") "Log Backtest Sample" else "Log Trade Entry") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pair, onValueChange = { pair = it }, label = { Text("Pair") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = timeframe, onValueChange = { timeframe = it }, label = { Text("TF") }, singleLine = true, modifier = Modifier.weight(0.7f))
                }
                OutlinedTextField(value = strategy, onValueChange = { strategy = it }, label = { Text("Strategy") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("LONG", "SHORT").forEach { dir ->
                        FilterChip(selected = direction == dir, onClick = { direction = dir }, label = { Text(dir) })
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("WIN", "LOSS", "BE", "OPEN").forEach { out ->
                        FilterChip(
                            selected = outcome == out,
                            onClick = {
                                outcome = out
                                if (out == "LOSS") rMult = "-1.0"
                                if (out == "BE") rMult = "0.0"
                                if (out == "OPEN") rMult = "0.0"
                            },
                            label = { Text(out) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = riskPct, onValueChange = { riskPct = it }, label = { Text("Risk%") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = plannedRR, onValueChange = { plannedRR = it }, label = { Text("Plan R:R") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rMult, onValueChange = { rMult = it }, label = { Text("Net R") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("HYPOTHETICAL", "VERIFIED_HISTORY").forEach { t ->
                        FilterChip(selected = tag == t, onClick = { tag = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Emotions / Lessons") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                if (invalidFields.isNotEmpty()) {
                    Text(
                        "Please enter numbers for: ${invalidFields.joinToString()}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        JournalEntryDraft(
                            journalType = journalType,
                            pair = pair,
                            timeframe = timeframe,
                            strategy = strategy,
                            direction = direction,
                            riskPercent = riskValue ?: 1.0,
                            plannedRR = rrValue ?: 2.0,
                            outcome = outcome,
                            rMultiple = rValue ?: 0.0,
                            notes = notes,
                            accuracyTag = tag
                        )
                    )
                },
                enabled = invalidFields.isEmpty(),
                modifier = Modifier.testTag("journal_dialog_save")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
