package com.aistudio.chartmaster.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.chartmaster.data.PatternDeepDiveCatalog
import com.aistudio.chartmaster.data.VisualExampleSpec
import com.aistudio.chartmaster.data.evaluatePatternQuality
import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.data.db.ReviewStatus
import com.aistudio.chartmaster.ui.components.BiasBadge
import com.aistudio.chartmaster.ui.components.ExampleInspectorDialog
import com.aistudio.chartmaster.ui.components.FourApproachesSection
import com.aistudio.chartmaster.ui.components.FullscreenIllustrationDialog
import com.aistudio.chartmaster.ui.components.FullscreenOriginalDialog
import com.aistudio.chartmaster.ui.components.ImageIdTag
import com.aistudio.chartmaster.ui.components.PatternExampleCard
import com.aistudio.chartmaster.ui.components.QualityChecklistCard
import com.aistudio.chartmaster.ui.components.ReviewStatusBadge
import com.aistudio.chartmaster.ui.components.SectionCard
import com.aistudio.chartmaster.ui.components.ZoomableIllustrationPlate
import com.aistudio.chartmaster.ui.components.ZoomableOriginalChart

private enum class ViewerMode(val label: String) {
    ORIGINAL("Original"),
    ILLUSTRATION("Illustration"),
    COMPARE("Compare")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LessonReaderScreen(
    imageId: String,
    allLessons: List<LessonWithProgress>,
    onBack: () -> Unit,
    onMarkViewed: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleCompleted: (String) -> Unit,
    onMarkReviewed: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenChartLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentIndex = remember(allLessons, imageId) {
        allLessons.indexOfFirst { it.lesson.imageId == imageId }
    }
    val item = allLessons.getOrNull(currentIndex)
    var viewerMode by remember(imageId) { mutableStateOf(ViewerMode.COMPARE) }
    var showFullscreen by remember(imageId) { mutableStateOf(false) }
    var showSchematicFullscreen by remember(imageId) { mutableStateOf(false) }
    var selectedApproachIdx by remember(imageId) { mutableIntStateOf(0) }
    var inspectingExample by remember(imageId) { mutableStateOf<VisualExampleSpec?>(null) }

    LaunchedEffect(imageId) {
        onMarkViewed(imageId)
    }

    if (item == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Lesson") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading lesson…", style = MaterialTheme.typography.bodyMedium)
            }
        }
        return
    }

    val lesson = item.lesson
    val deepDive = remember(lesson.imageId) { PatternDeepDiveCatalog.forImageId(lesson.imageId) }
    val qualityCheck = remember(lesson, deepDive) { evaluatePatternQuality(lesson, deepDive) }
    val prevLesson = allLessons.getOrNull(currentIndex - 1)?.lesson
    val nextLesson = allLessons.getOrNull(currentIndex + 1)?.lesson
    val relatedLessons = remember(allLessons, lesson.relatedImageIds) {
        val ids = lesson.relatedIdsList.toSet()
        allLessons.filter { it.lesson.imageId in ids }
    }

    inspectingExample?.let { ex ->
        ExampleInspectorDialog(
            example = ex,
            linkedApproach = deepDive?.approaches?.getOrNull(ex.linkedApproachIndex),
            sourceDrawableResId = lesson.drawableResId,
            sourceAspectRatio = lesson.aspectRatio,
            lessonTitle = lesson.title,
            lessonImageId = lesson.imageId,
            onDismiss = { inspectingExample = null }
        )
    }

    if (showFullscreen) {
        FullscreenOriginalDialog(
            drawableResId = lesson.drawableResId,
            title = lesson.title,
            imageId = lesson.imageId,
            onDismiss = { showFullscreen = false }
        )
    }

    if (showSchematicFullscreen) {
        FullscreenIllustrationDialog(
            illustrationType = lesson.illustrationType,
            title = lesson.title,
            imageId = lesson.imageId,
            onDismiss = { showSchematicFullscreen = false }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = lesson.imageId,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onToggleBookmark(lesson.imageId) },
                        modifier = Modifier.testTag("reader_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (item.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (item.isBookmarked) "Remove bookmark" else "Save bookmark",
                            tint = if (item.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onToggleCompleted(lesson.imageId) },
                        modifier = Modifier.testTag("reader_complete_button")
                    ) {
                        Icon(
                            imageVector = if (item.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = if (item.isCompleted) "Mark incomplete" else "Mark completed",
                            tint = if (item.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 780.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header metadata badges
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ImageIdTag(lesson.imageId)
                            BiasBadge(lesson.bias)
                            ReviewStatusBadge(lesson.reviewStatus)
                        }
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${lesson.category}  •  ${lesson.subcategory}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Review Flag Warning Banner (only shown when NEEDS_REVIEW)
                if (lesson.reviewStatus == ReviewStatus.NEEDS_REVIEW) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        Icons.Filled.WarningAmber,
                                        contentDescription = "Needs review",
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Flagged for Manual Review",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Text(
                                            text = lesson.reviewNote.ifBlank { "Some annotations on this source image are partially obscured." },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onMarkReviewed(imageId) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mark_reviewed_button")
                                ) {
                                    Text("Mark as Reviewed")
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = onOpenChartLab,
                        modifier = Modifier.fillMaxWidth().testTag("open_chart_lab_from_lesson")
                    ) {
                        Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                        Text("Open in Advanced Chart Laboratory & Tools")
                    }
                }

                // Viewer Mode Segmented Control
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ViewerMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = viewerMode == mode,
                                onClick = { viewerMode = mode },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ViewerMode.entries.size
                                ),
                                modifier = Modifier.testTag("viewer_mode_${mode.name.lowercase()}")
                            ) {
                                Text(mode.label)
                            }
                        }
                    }
                }

                // Chart Media Viewer (Original | Illustration | Compare)
                item {
                    when (viewerMode) {
                        ViewerMode.ORIGINAL -> {
                            ZoomableOriginalChart(
                                drawableResId = lesson.drawableResId,
                                aspectRatio = lesson.aspectRatio,
                                title = lesson.title,
                                onOpenFullscreen = { showFullscreen = true }
                            )
                        }
                        ViewerMode.ILLUSTRATION -> {
                            ZoomableIllustrationPlate(
                                illustrationType = lesson.illustrationType,
                                title = lesson.title,
                                aspectRatio = 1.22f,
                                onOpenFullscreen = { showSchematicFullscreen = true }
                            )
                        }
                        ViewerMode.COMPARE -> {
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val wide = maxWidth >= 560.dp
                                if (wide) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                "ORIGINAL SOURCE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            ZoomableOriginalChart(
                                                drawableResId = lesson.drawableResId,
                                                aspectRatio = 1.05f,
                                                title = lesson.title,
                                                onOpenFullscreen = { showFullscreen = true }
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                "CLEAN TECHNICAL DIAGRAM",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            ZoomableIllustrationPlate(
                                                illustrationType = lesson.illustrationType,
                                                title = lesson.title,
                                                aspectRatio = 1.05f,
                                                onOpenFullscreen = { showSchematicFullscreen = true }
                                            )
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            "ORIGINAL SOURCE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        ZoomableOriginalChart(
                                            drawableResId = lesson.drawableResId,
                                            aspectRatio = lesson.aspectRatio,
                                            title = lesson.title,
                                            onOpenFullscreen = { showFullscreen = true }
                                        )
                                        Text(
                                            "CLEAN TECHNICAL DIAGRAM",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        ZoomableIllustrationPlate(
                                            illustrationType = lesson.illustrationType,
                                            title = lesson.title,
                                            aspectRatio = 1.25f,
                                            onOpenFullscreen = { showSchematicFullscreen = true }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Four Educational Approaches + Four Visual Chart Examples Gallery
                if (deepDive != null) {
                    item {
                        FourApproachesSection(
                            deepDive = deepDive,
                            selectedApproachIndex = selectedApproachIdx,
                            onSelectApproach = { selectedApproachIdx = it },
                            onOpenExample = { inspectingExample = it }
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Four Visual Chart Examples",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Tap any example to zoom, read annotations, or compare with the original.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val twoCol = maxWidth >= 560.dp
                            val highlightedIdx = deepDive.approaches.getOrNull(selectedApproachIdx)?.linkedExampleIndex ?: -1
                            if (twoCol) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    deepDive.examples.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            pair.forEach { ex ->
                                                val isHl = deepDive.examples.indexOf(ex) == highlightedIdx
                                                PatternExampleCard(
                                                    example = ex,
                                                    linkedApproach = deepDive.approaches.getOrNull(ex.linkedApproachIndex),
                                                    isHighlighted = isHl,
                                                    onOpen = { inspectingExample = ex },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    deepDive.examples.forEachIndexed { idx, ex ->
                                        PatternExampleCard(
                                            example = ex,
                                            linkedApproach = deepDive.approaches.getOrNull(ex.linkedApproachIndex),
                                            isHighlighted = idx == highlightedIdx,
                                            onOpen = { inspectingExample = ex }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Analysis sections render only for lessons with written analysis.
                // Charts auto-imported from the PDF start as NEEDS_REVIEW and show
                // the review banner above instead of empty analysis cards.
                if (lesson.reviewStatus != ReviewStatus.NEEDS_REVIEW) {
                    // Per-pattern Quality & Completeness Verification
                    item {
                        QualityChecklistCard(quality = qualityCheck)
                    }
    
                    // Concept Explanation
                    item {
                        SectionCard(title = "Concept Explanation") {
                            Text(
                                text = lesson.conceptExplanation,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
    
                    // Extracted Text (Visible Labels)
                    item {
                        SectionCard(title = "Extracted Text (Visible Chart Labels)") {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = lesson.extractedText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
    
                    // How to Identify It
                    item {
                        BulletSectionCard(
                            title = "How to Identify It",
                            items = lesson.identifyList,
                            markerColor = MaterialTheme.colorScheme.primary
                        )
                    }
    
                    // How to Read Step by Step
                    item {
                        SectionCard(title = "How to Read the Chart") {
                            lesson.stepsList.forEachIndexed { index, step ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
    
                    // Directional Interpretation
                    item {
                        SectionCard(title = "Directional Interpretation") {
                            Text(
                                text = lesson.directionalInterpretation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
    
                    // Confirmation & Invalidation
                    item {
                        BulletSectionCard(
                            title = "Confirmation Conditions",
                            items = lesson.confirmationsList,
                            markerColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    item {
                        BulletSectionCard(
                            title = "Invalidation Conditions",
                            items = lesson.invalidationsList,
                            markerColor = MaterialTheme.colorScheme.error
                        )
                    }
    
                    // Common Mistakes & Key Learning Points
                    item {
                        BulletSectionCard(
                            title = "Common Mistakes",
                            items = lesson.mistakesList,
                            markerColor = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    item {
                        BulletSectionCard(
                            title = "Key Learning Points",
                            items = lesson.keyPointsList,
                            markerColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Source Reference Metadata
                item {
                    SectionCard(title = "Source Image Reference") {
                        MetaLine("Image ID", lesson.imageId)
                        MetaLine("File", lesson.sourceFileName)
                        MetaLine("Format", lesson.sourceFormat)
                        MetaLine("Dimensions", lesson.sourceDimensions)
                        MetaLine("SHA-256 (short)", lesson.sha256Short)
                        MetaLine("Ingestion Batch", "Batch ${lesson.batchNumber}")
                    }
                }

                // Related Lessons
                if (relatedLessons.isNotEmpty()) {
                    item {
                        SectionCard(title = "Related Lessons") {
                            relatedLessons.forEachIndexed { idx, rel ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenLesson(rel.lesson.imageId) }
                                        .padding(vertical = 8.dp)
                                        .testTag("related_lesson_${rel.lesson.imageId}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ImageIdTag(rel.lesson.imageId)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rel.lesson.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = rel.lesson.category,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Open ${rel.lesson.title}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (idx < relatedLessons.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }
                }

                // Mark Complete Action Button
                item {
                    Button(
                        onClick = { onToggleCompleted(lesson.imageId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("reader_complete_cta"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (item.isCompleted) "Completed — Tap to Unmark" else "Mark Lesson Complete")
                    }
                }

                // Previous / Next Navigation
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { prevLesson?.let { onOpenLesson(it.imageId) } },
                            enabled = prevLesson != null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reader_prev_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(prevLesson?.imageId ?: "Start")
                        }
                        OutlinedButton(
                            onClick = { nextLesson?.let { onOpenLesson(it.imageId) } },
                            enabled = nextLesson != null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reader_next_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(nextLesson?.imageId ?: "End")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(18.dp)) }
            }
        }
    }
}

@Composable
private fun BulletSectionCard(
    title: String,
    items: List<String>,
    markerColor: androidx.compose.ui.graphics.Color
) {
    SectionCard(title = title) {
        items.forEach { text ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = markerColor,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .size(6.dp)
                ) {}
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetaLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
