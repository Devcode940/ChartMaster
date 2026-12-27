package com.aistudio.chartmaster.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.chartmaster.data.InteractiveQuizData
import com.aistudio.chartmaster.data.QuizTrack
import com.aistudio.chartmaster.data.StrategyLibraryData
import com.aistudio.chartmaster.data.db.QuizResultEntity
import com.aistudio.chartmaster.ui.components.PatternExampleCanvas
import com.aistudio.chartmaster.ui.components.SectionCard
import com.aistudio.chartmaster.ui.theme.BearishCoral
import com.aistudio.chartmaster.ui.theme.BearishCoralDark
import com.aistudio.chartmaster.ui.theme.BullishEmerald
import com.aistudio.chartmaster.ui.theme.BullishEmeraldDark
import com.aistudio.chartmaster.ui.theme.SketchGridDark
import com.aistudio.chartmaster.ui.theme.SketchGridLight
import com.aistudio.chartmaster.ui.theme.SketchPaperDark
import com.aistudio.chartmaster.ui.theme.SketchPaperLight
import com.aistudio.chartmaster.ui.theme.SmartMoneyCyan
import com.aistudio.chartmaster.ui.theme.SmartMoneyCyanLight
import kotlinx.coroutines.delay
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizzesScreen(
    pastResults: List<QuizResultEntity>,
    onSaveResult: (quizType: String, score: Int, total: Int) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var activeTrack by remember { mutableStateOf<QuizTrack?>(null) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    activeTrack?.title ?: "Interactive Quizzes",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        if (activeTrack != null) activeTrack = null else onBack()
                    },
                    modifier = Modifier.testTag("quiz_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                if (activeTrack == null && pastResults.isNotEmpty()) {
                    IconButton(onClick = onClearHistory, modifier = Modifier.testTag("quiz_clear_history")) {
                        Icon(Icons.Filled.Delete, contentDescription = "Clear quiz history")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            val track = activeTrack
            if (track == null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(QuizTrack.entries) { t ->
                        val count = remember(t) { InteractiveQuizData.byTrack(t).size }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeTrack = t
                                    currentIndex = 0
                                    selectedOption = null
                                    score = 0
                                    finished = false
                                }
                                .testTag("quiz_track_${t.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(t.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            "$count Qs",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(t.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    if (pastResults.isNotEmpty()) {
                        item {
                            Text(
                                "Saved Score History",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(pastResults, key = { it.id }) { res ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(res.quizType, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${res.score} / ${res.total}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(14.dp)) }
                }
            } else {
                val questions = remember(track) { InteractiveQuizData.byTrack(track) }
                if (finished) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "Quiz complete",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.height(52.dp)
                        )
                        Text("Quiz Complete", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "$score / ${questions.size} correct",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Score saved locally on your device. Review explanations and revisit the Strategy Library to reinforce weak concepts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { activeTrack = null }) { Text("All Quizzes") }
                            Button(onClick = {
                                currentIndex = 0
                                selectedOption = null
                                score = 0
                                finished = false
                            }) { Text("Retake") }
                        }
                    }
                } else {
                    val q = questions[currentIndex]
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                "QUESTION ${currentIndex + 1} OF ${questions.size}  •  SCORE $score",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        item {
                            PatternExampleCanvas(example = q.example, aspectRatio = 1.35f, showBadge = true)
                        }
                        item {
                            Text(q.prompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        q.options.forEachIndexed { idx, opt ->
                            item(key = "${q.id}_$idx") {
                                val answered = selectedOption != null
                                val isSelected = selectedOption == idx
                                val isCorrect = idx == q.correctIndex
                                val bg = when {
                                    !answered -> MaterialTheme.colorScheme.surface
                                    isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                    isSelected -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !answered) {
                                            selectedOption = idx
                                            if (idx == q.correctIndex) score++
                                        }
                                        .testTag("quiz_option_$idx"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                        if (selectedOption != null) {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            if (selectedOption == q.correctIndex) "CORRECT" else "EXPLANATION",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            item {
                                Button(
                                    onClick = {
                                        if (currentIndex + 1 < questions.size) {
                                            currentIndex++
                                            selectedOption = null
                                        } else {
                                            onSaveResult(track.title, score, questions.size)
                                            finished = true
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_next_button")
                                ) {
                                    Text(if (currentIndex + 1 < questions.size) "Next Question" else "Finish & Save Score")
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(14.dp)) }
                    }
                }
            }
        }
    }
}

private data class ReplayCandle(val o: Float, val h: Float, val l: Float, val c: Float)

private data class ReplayScenario(
    val id: String,
    val title: String,
    val conceptNote: String,
    val zoneTop: Float,
    val zoneBottom: Float,
    val zoneLabel: String,
    val candles: List<ReplayCandle>
)

private val replayScenarios = listOf(
    ReplayScenario(
        id = "rp_sweep",
        title = "BSL Sweep + MSS Breakdown",
        conceptNote = "Observe candles 1–8 build equal highs, candle 9 raid above, and candles 10–14 displace sharply downward.",
        zoneTop = 0.24f,
        zoneBottom = 0.31f,
        zoneLabel = "Equal Highs / BSL",
        candles = listOf(
            ReplayCandle(0.66f, 0.56f, 0.70f, 0.58f),
            ReplayCandle(0.58f, 0.44f, 0.60f, 0.46f),
            ReplayCandle(0.46f, 0.31f, 0.49f, 0.34f),
            ReplayCandle(0.34f, 0.28f, 0.44f, 0.42f),
            ReplayCandle(0.42f, 0.39f, 0.56f, 0.52f),
            ReplayCandle(0.52f, 0.40f, 0.55f, 0.42f),
            ReplayCandle(0.42f, 0.29f, 0.45f, 0.32f),
            ReplayCandle(0.32f, 0.27f, 0.41f, 0.38f),
            ReplayCandle(0.38f, 0.14f, 0.42f, 0.36f), // Sweep wick!
            ReplayCandle(0.36f, 0.34f, 0.56f, 0.54f), // Displacement
            ReplayCandle(0.54f, 0.48f, 0.66f, 0.63f), // MSS
            ReplayCandle(0.63f, 0.42f, 0.64f, 0.45f), // Retest
            ReplayCandle(0.45f, 0.43f, 0.68f, 0.66f),
            ReplayCandle(0.66f, 0.62f, 0.84f, 0.80f)
        )
    ),
    ReplayScenario(
        id = "rp_sr_flip",
        title = "Support Break & S→R Retest",
        conceptNote = "Watch horizontal support hold twice before a full-body break, underside retest rejection, and continuation.",
        zoneTop = 0.48f,
        zoneBottom = 0.56f,
        zoneLabel = "S → R Flip Zone",
        candles = listOf(
            ReplayCandle(0.28f, 0.24f, 0.42f, 0.38f),
            ReplayCandle(0.38f, 0.36f, 0.52f, 0.49f),
            ReplayCandle(0.49f, 0.34f, 0.53f, 0.36f),
            ReplayCandle(0.36f, 0.32f, 0.50f, 0.47f),
            ReplayCandle(0.47f, 0.44f, 0.55f, 0.50f),
            ReplayCandle(0.50f, 0.38f, 0.52f, 0.40f),
            ReplayCandle(0.40f, 0.38f, 0.64f, 0.61f), // Clean break!
            ReplayCandle(0.61f, 0.56f, 0.72f, 0.68f),
            ReplayCandle(0.68f, 0.51f, 0.70f, 0.55f), // Retest underside
            ReplayCandle(0.55f, 0.48f, 0.60f, 0.57f), // Rejection wick
            ReplayCandle(0.57f, 0.55f, 0.74f, 0.71f),
            ReplayCandle(0.71f, 0.68f, 0.84f, 0.81f)
        )
    ),
    ReplayScenario(
        id = "rp_ihs",
        title = "Inverse Head & Shoulders Breakout",
        conceptNote = "Three declining/recovering troughs beneath a neckline, ending with upward breakout and pullback hold.",
        zoneTop = 0.40f,
        zoneBottom = 0.47f,
        zoneLabel = "Neckline",
        candles = listOf(
            ReplayCandle(0.26f, 0.24f, 0.52f, 0.49f),
            ReplayCandle(0.49f, 0.46f, 0.66f, 0.61f), // LS
            ReplayCandle(0.61f, 0.42f, 0.62f, 0.45f),
            ReplayCandle(0.45f, 0.43f, 0.68f, 0.64f),
            ReplayCandle(0.64f, 0.62f, 0.86f, 0.81f), // Head
            ReplayCandle(0.81f, 0.56f, 0.83f, 0.60f),
            ReplayCandle(0.60f, 0.42f, 0.62f, 0.46f),
            ReplayCandle(0.46f, 0.44f, 0.61f, 0.58f), // RS (HL)
            ReplayCandle(0.58f, 0.36f, 0.60f, 0.39f), // Breakout!
            ReplayCandle(0.39f, 0.37f, 0.48f, 0.45f), // Retest
            ReplayCandle(0.45f, 0.26f, 0.47f, 0.29f),
            ReplayCandle(0.29f, 0.16f, 0.32f, 0.20f)
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartReplayScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedId by remember { mutableStateOf(replayScenarios.first().id) }
    val scenario = remember(selectedId) { replayScenarios.first { it.id == selectedId } }
    var visibleCount by remember(selectedId) { mutableIntStateOf(4) }
    var autoPlaying by remember(selectedId) { mutableStateOf(false) }
    var showZoneOverlay by remember { mutableStateOf(true) }

    LaunchedEffect(autoPlaying, visibleCount, selectedId) {
        if (autoPlaying) {
            if (visibleCount < scenario.candles.size) {
                delay(750L)
                visibleCount++
            } else {
                autoPlaying = false
            }
        }
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val paper = if (isDark) SketchPaperDark else SketchPaperLight
    val grid = if (isDark) SketchGridDark else SketchGridLight
    val bull = if (isDark) BullishEmerald else BullishEmeraldDark
    val bear = if (isDark) BearishCoral else BearishCoralDark
    val cyan = if (isDark) SmartMoneyCyanLight else SmartMoneyCyan

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Educational Chart Replay", style = MaterialTheme.typography.titleMedium)
                    Text("Reconstructed bar-by-bar practice", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("replay_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        replayScenarios.forEach { sc ->
                            FilterChip(
                                selected = sc.id == selectedId,
                                onClick = { selectedId = sc.id },
                                label = { Text(sc.title, maxLines = 1) },
                                modifier = Modifier.testTag("replay_scenario_${sc.id}")
                            )
                        }
                    }
                }
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.32f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(paper)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                            for (i in 1 until 10) {
                                val x = size.width * i / 10f
                                drawLine(grid.copy(alpha = 0.4f), Offset(x, 0f), Offset(x, size.height), 1f)
                            }
                            for (j in 1 until 6) {
                                val y = size.height * j / 6f
                                drawLine(grid.copy(alpha = 0.4f), Offset(0f, y), Offset(size.width, y), 1f)
                            }
                            if (showZoneOverlay) {
                                drawRect(
                                    color = cyan.copy(alpha = 0.18f),
                                    topLeft = Offset(0f, size.height * scenario.zoneTop),
                                    size = Size(size.width, size.height * (scenario.zoneBottom - scenario.zoneTop))
                                )
                                drawLine(
                                    color = cyan,
                                    start = Offset(0f, size.height * scenario.zoneBottom),
                                    end = Offset(size.width, size.height * scenario.zoneBottom),
                                    strokeWidth = 2f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                                )
                            }
                            val slotW = size.width / scenario.candles.size.toFloat()
                            val bodyW = (slotW * 0.58f).coerceAtLeast(8f)
                            scenario.candles.take(visibleCount).forEachIndexed { idx, c ->
                                val cx = slotW * idx + slotW / 2f
                                val col = if (c.c <= c.o) bull else bear
                                drawLine(col, Offset(cx, size.height * c.h), Offset(cx, size.height * c.l), 2.4f, cap = StrokeCap.Round)
                                val top = minOf(c.o, c.c) * size.height
                                val h = (abs(c.o - c.c) * size.height).coerceAtLeast(4f)
                                drawRect(col, Offset(cx - bodyW / 2f, top), Size(bodyW, h))
                            }
                        }
                        Surface(
                            color = Color(0xCC0B0E14),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "BAR $visibleCount / ${scenario.candles.size} • ${scenario.zoneLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                autoPlaying = false
                                if (visibleCount < scenario.candles.size) visibleCount++
                            },
                            enabled = visibleCount < scenario.candles.size,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("replay_step_button")
                        ) {
                            Icon(Icons.Filled.SkipNext, contentDescription = null)
                            Spacer(modifier = Modifier.widthIn(min = 4.dp))
                            Text("Step +1")
                        }
                        OutlinedButton(
                            onClick = {
                                if (visibleCount >= scenario.candles.size) visibleCount = 1
                                autoPlaying = !autoPlaying
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("replay_play_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Text(if (autoPlaying) "Pause" else "Auto")
                        }
                        OutlinedButton(
                            onClick = {
                                autoPlaying = false
                                visibleCount = 3
                            },
                            modifier = Modifier.testTag("replay_reset_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Reset replay")
                        }
                    }
                }
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Highlight Key Structure Zone", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = showZoneOverlay, onCheckedChange = { showZoneOverlay = it })
                        }
                    }
                }
                item {
                    SectionCard(title = scenario.title) {
                        Text(scenario.conceptNote, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Educational reconstruction replay — not live market prices or historical tick data.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyCompareScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var leftIdx by remember { mutableIntStateOf(0) }
    var rightIdx by remember { mutableIntStateOf(1) }
    val left = StrategyLibraryData.all[leftIdx]
    val right = StrategyLibraryData.all[rightIdx]

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Strategy Comparison", style = MaterialTheme.typography.titleMedium) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("compare_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("STRATEGY A", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StrategyLibraryData.all.forEachIndexed { idx, s ->
                            FilterChip(
                                selected = idx == leftIdx,
                                onClick = { leftIdx = idx },
                                label = { Text("${s.number}. ${s.tag}", maxLines = 1) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("STRATEGY B", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StrategyLibraryData.all.forEachIndexed { idx, s ->
                            FilterChip(
                                selected = idx == rightIdx,
                                onClick = { rightIdx = idx },
                                label = { Text("${s.number}. ${s.tag}", maxLines = 1) }
                            )
                        }
                    }
                }
                item { CompareRowCard("Title", left.title, right.title) }
                item { CompareRowCard("Market Conditions", left.marketConditions, right.marketConditions) }
                item { CompareRowCard("Entry Methodology", left.entryMethodology.firstOrNull().orEmpty(), right.entryMethodology.firstOrNull().orEmpty()) }
                item { CompareRowCard("Confirmation", left.confirmationConditions.firstOrNull().orEmpty(), right.confirmationConditions.firstOrNull().orEmpty()) }
                item { CompareRowCard("Invalidation", left.invalidationConditions.firstOrNull().orEmpty(), right.invalidationConditions.firstOrNull().orEmpty()) }
                item { CompareRowCard("Stop-Loss Principle", left.stopLossPrinciples, right.stopLossPrinciples) }
                item { CompareRowCard("Take-Profit Method", left.takeProfitMethodology, right.takeProfitMethodology) }
                item { CompareRowCard("Risk / Reward Notes", left.riskRewardAnalysis, right.riskRewardAnalysis) }
                item { CompareRowCard("Top Mistake", left.commonMistakes.firstOrNull().orEmpty(), right.commonMistakes.firstOrNull().orEmpty()) }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun CompareRowCard(label: String, a: String, b: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("A", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(a, style = MaterialTheme.typography.bodySmall)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("B", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(b, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
