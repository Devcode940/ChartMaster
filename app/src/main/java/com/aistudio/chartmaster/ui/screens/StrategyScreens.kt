package com.aistudio.chartmaster.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aistudio.chartmaster.data.ExampleType
import com.aistudio.chartmaster.data.StrategyLibraryData
import com.aistudio.chartmaster.data.StrategyModule
import com.aistudio.chartmaster.data.VisualExampleSpec
import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.ui.components.ImageIdTag
import com.aistudio.chartmaster.ui.components.PatternExampleCanvas
import com.aistudio.chartmaster.ui.components.SectionCard
import com.aistudio.chartmaster.ui.components.ZoomPanContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyLibraryScreen(
    onOpenStrategy: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val tags = remember { listOf("All") + StrategyLibraryData.all.map { it.tag }.distinct() }
    var selectedTag by remember { mutableStateOf("All") }
    val filtered = remember(selectedTag) {
        if (selectedTag == "All") StrategyLibraryData.all
        else StrategyLibraryData.all.filter { it.tag == selectedTag }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Strategy Library", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${filtered.size} of ${StrategyLibraryData.all.size} frameworks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("strategy_list_back")) {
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tags.forEach { tag ->
                            FilterChip(
                                selected = selectedTag == tag,
                                onClick = { selectedTag = tag },
                                label = { Text(tag) },
                                modifier = Modifier.testTag("strategy_tag_$tag")
                            )
                        }
                    }
                }

                items(filtered, key = { it.id }) { strat ->
                    StrategyListCard(
                        strategy = strat,
                        onClick = { onOpenStrategy(strat.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun StrategyListCard(
    strategy: StrategyModule,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("strategy_card_${strategy.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = strategy.number.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = strategy.tag.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "4 Approaches • 4 Charts",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = strategy.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = strategy.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open ${strategy.title}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyDetailScreen(
    strategyId: String,
    allLessons: List<LessonWithProgress>,
    onOpenLesson: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val strategy = remember(strategyId) {
        StrategyLibraryData.all.firstOrNull { it.id == strategyId }
    }
    if (strategy == null) {
        Column(modifier = modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Strategy Not Found") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
            Text("Unable to load requested strategy.", modifier = Modifier.padding(16.dp))
        }
        return
    }

    var selectedApproachIdx by remember(strategyId) { mutableIntStateOf(0) }
    var inspectedExample by remember(strategyId) { mutableStateOf<VisualExampleSpec?>(null) }

    val examples = remember(strategyId) {
        listOf(
            VisualExampleSpec(
                code = "Example A",
                type = ExampleType.BASIC,
                title = "Standard ${strategy.title}",
                shortExplanation = "Clean textbook structural sequence showing key boundary and reaction behavior.",
                annotations = strategy.setupIdentification.take(2),
                linkedApproachIndex = 0,
                renderKey = strategy.renderKey
            ),
            VisualExampleSpec(
                code = "Example B",
                type = ExampleType.VARIATION,
                title = "Alternate Market Variation",
                shortExplanation = "Opposite orientation or legitimate structural variation illustrating flexible recognition.",
                annotations = listOf(strategy.fourApproaches.getOrNull(1)?.second.orEmpty()),
                linkedApproachIndex = 1,
                renderKey = strategy.renderKey
            ),
            VisualExampleSpec(
                code = "Example C",
                type = ExampleType.CONTEXT,
                title = "Realistic Surrounding Context",
                shortExplanation = "Embedded inside broader swings to practice distinguishing signal from prior range noise.",
                annotations = listOf(strategy.marketConditions),
                linkedApproachIndex = 2,
                renderKey = strategy.renderKey
            ),
            VisualExampleSpec(
                code = "Example D",
                type = ExampleType.CONFIRM_FAIL,
                title = "Confirmation vs Invalidation",
                shortExplanation = "Side-by-side comparison of confirmed continuation/shift versus fakeout failure.",
                annotations = strategy.invalidationConditions.take(2),
                linkedApproachIndex = 3,
                renderKey = strategy.renderKey
            )
        )
    }

    val linkedLessons = remember(strategyId, allLessons) {
        allLessons.filter { it.lesson.imageId in strategy.linkedLessonIds }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        "STRATEGY ${strategy.number.toString().padStart(2, '0')} • ${strategy.tag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        strategy.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("strategy_detail_back")) {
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionCard(title = "Overview & Market Conditions") {
                        Text(strategy.explanation, style = MaterialTheme.typography.bodyMedium)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("APPLICABLE CONDITIONS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(strategy.marketConditions, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            strategy.requiredConcepts.forEach { concept ->
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = concept,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4 Educational Approaches Switcher
                item {
                    SectionCard(title = "Four Educational Approaches") {
                        PrimaryTabRow(selectedTabIndex = selectedApproachIdx) {
                            strategy.fourApproaches.forEachIndexed { idx, (label, _) ->
                                Tab(
                                    selected = selectedApproachIdx == idx,
                                    onClick = { selectedApproachIdx = idx },
                                    text = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("strategy_approach_tab_$idx")
                                )
                            }
                        }
                        val (activeLabel, activeBody) = strategy.fourApproaches[selectedApproachIdx]
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "$activeLabel Approach".uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(activeBody, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                // 4 Visual Examples (Tap any to inspect with pinch-to-zoom)
                item {
                    SectionCard(title = "Four Visual Chart Examples") {
                        Text(
                            text = "Tap any reconstruction below to inspect with pinch-to-zoom and pan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        examples.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { ex ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { inspectedExample = ex }
                                            .testTag("strategy_example_${ex.code.replace(" ", "_")}"),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        PatternExampleCanvas(example = ex, aspectRatio = 1.2f, showBadge = false)
                                        Text(
                                            text = "${ex.code} • ${ex.type.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = ex.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Setup, Entry, Confirmation & Invalidation
                item {
                    SectionCard(
                        title = "Setup Identification & Entry Rules",
                        leadingIcon = { Icon(Icons.Outlined.FactCheck, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    ) {
                        BulletGroup("Setup Identification", strategy.setupIdentification)
                        BulletGroup("Entry Methodology", strategy.entryMethodology)
                        BulletGroup("Confirmation Conditions", strategy.confirmationConditions)
                        BulletGroup("Invalidation Conditions", strategy.invalidationConditions)
                    }
                }

                // Risk, Stop Loss, TP & R:R
                item {
                    SectionCard(
                        title = "Risk, Stop-Loss & Target Framework",
                        leadingIcon = { Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    ) {
                        LabeledBody("Stop-Loss Principles", strategy.stopLossPrinciples)
                        LabeledBody("Take-Profit Methodology", strategy.takeProfitMethodology)
                        LabeledBody("Risk / Reward Analysis", strategy.riskRewardAnalysis)
                    }
                }

                // Common Mistakes
                item {
                    SectionCard(
                        title = "Common Mistakes to Avoid",
                        leadingIcon = { Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) }
                    ) {
                        strategy.commonMistakes.forEach { mistake ->
                            Text("• $mistake", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // Case Studies & Practice Exercise
                item {
                    SectionCard(
                        title = "Case Studies & Practice Exercise",
                        leadingIcon = { Icon(Icons.Outlined.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    ) {
                        Text(strategy.caseStudyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (linkedLessons.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                linkedLessons.forEach { lw ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .clickable { onOpenLesson(lw.lesson.imageId) }
                                            .testTag("strategy_linked_lesson_${lw.lesson.imageId}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            ImageIdTag(lw.lesson.imageId)
                                            Text(
                                                lw.lesson.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("PRACTICE EXERCISE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(strategy.practiceExercise, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // 5-Part Educational Accuracy Standard
                item {
                    SectionCard(
                        title = "Educational Accuracy Breakdown",
                        leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) }
                    ) {
                        LabeledBody("1. Established Observations", strategy.accuracy.establishedObservations)
                        LabeledBody("2. Strategy Rules", strategy.accuracy.strategyRules)
                        LabeledBody("3. Possible Interpretations", strategy.accuracy.possibleInterpretations)
                        LabeledBody("4. Hypothetical Scenarios", strategy.accuracy.hypotheticalScenarios)
                        LabeledBody("5. Verified Historical Results", strategy.accuracy.verifiedHistoricalResults)
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    inspectedExample?.let { ex ->
        Dialog(
            onDismissRequest = { inspectedExample = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            BackHandler { inspectedExample = null }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${ex.code} • ${ex.type.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(ex.title, style = MaterialTheme.typography.titleMedium)
                    }
                    IconButton(onClick = { inspectedExample = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close example viewer")
                    }
                }
                ZoomPanContainer(
                    resetKey = "${strategy.id}_${ex.code}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    maxScale = 4.5f,
                    labelHint = "Pinch, double-tap, or +/- to inspect"
                ) {
                    PatternExampleCanvas(example = ex, aspectRatio = 1.2f, showBadge = true)
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(ex.shortExplanation, style = MaterialTheme.typography.bodyMedium)
                        ex.annotations.filter { it.isNotBlank() }.forEach { note ->
                            Text("• $note", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BulletGroup(heading: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(heading.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        items.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun LabeledBody(label: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
