package com.aistudio.chartmaster.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.chartmaster.data.PatternDeepDiveCatalog
import com.aistudio.chartmaster.data.TextbookCategories
import com.aistudio.chartmaster.data.TextbookSeedData
import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.data.db.ReviewStatus
import com.aistudio.chartmaster.ui.components.ImageIdTag
import com.aistudio.chartmaster.ui.components.LessonTextbookCard
import com.aistudio.chartmaster.ui.components.SectionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    lessons: List<LessonWithProgress>,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val total = lessons.size
    val completed = lessons.count { it.isCompleted }
    val remaining = (total - completed).coerceAtLeast(0)
    val pct = if (total == 0) 0 else ((completed.toFloat() / total) * 100).toInt()
    val verified = remember(lessons) { TextbookSeedData.verifiedCount(lessons) }
    val flagged = remember(lessons) { lessons.filter { it.lesson.reviewStatus == ReviewStatus.NEEDS_REVIEW } }
    val countByCat = remember(lessons) { TextbookSeedData.lessonsCountByCategory(lessons) }
    val doneByCat = remember(lessons) { TextbookSeedData.completedCountByCategory(lessons) }
    val recent = remember(lessons) {
        lessons.filter { it.lastViewedAt > 0L }.sortedByDescending { it.lastViewedAt }.take(5)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Learning Progress") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("progress_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Reading Completion Card
                item {
                    SectionCard(
                        title = "Study Completion",
                        leadingIcon = {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "$completed completed • $remaining remaining",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { if (total == 0) 0f else completed.toFloat() / total },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                // Batch Processing Audit Card
                item {
                    SectionCard(
                        title = "Batch Processing Audit",
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Inventory2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    ) {
                        val completePatterns = remember(lessons) { PatternDeepDiveCatalog.completeCount(lessons) }
                        val pendingPatterns = remember(lessons) { PatternDeepDiveCatalog.pendingQualityCount(lessons) }
                        AuditRow("Target collection estimate", "~${TextbookCategories.TARGET_IMAGE_ESTIMATE} images")
                        AuditRow("Uploaded & processed", "$total images (${TextbookCategories.JPG_COUNT} JPG, ${TextbookCategories.WEBP_COUNT} WEBP, ${TextbookCategories.MP4_COUNT} MP4)")
                        AuditRow("Duplicates detected", "${TextbookCategories.DUPLICATE_COUNT}")
                        AuditRow("4 Approaches + 4 Examples", "$completePatterns/$total fully verified")
                        AuditRow("Pending quality review", "$pendingPatterns (BTC-020 source)")
                        AuditRow("Verified lessons", "$verified")
                        AuditRow("Awaiting review", "${flagged.size}")
                        AuditRow("Awaiting future upload", "${TextbookCategories.REMAINING_AWAITING_UPLOAD}")
                        if (flagged.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            flagged.forEach { item ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenLesson(item.lesson.imageId) }
                                        .testTag("audit_flagged_${item.lesson.imageId}"),
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.WarningAmber,
                                            contentDescription = "Needs review",
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                ImageIdTag(item.lesson.imageId)
                                                Text(
                                                    text = item.lesson.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                            }
                                            Text(
                                                text = item.lesson.reviewNote.ifBlank { "Flagged for manual verification" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Per-category progress
                item {
                    SectionCard(title = "Progress by Active Category") {
                        countByCat.entries.sortedBy { it.key }.forEach { (cat, count) ->
                            val done = doneByCat[cat] ?: 0
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$done / $count",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { if (count == 0) 0f else done.toFloat() / count },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }

                // Recently viewed history
                if (recent.isNotEmpty()) {
                    item {
                        Text(
                            text = "Recently Viewed History",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    items(recent, key = { "hist_${it.lesson.imageId}" }) { item ->
                        LessonTextbookCard(
                            item = item,
                            onClick = { onOpenLesson(item.lesson.imageId) },
                            onBookmarkClick = { onToggleBookmark(item.lesson.imageId) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AuditRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
