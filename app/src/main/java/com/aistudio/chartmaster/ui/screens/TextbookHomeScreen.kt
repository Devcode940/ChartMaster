package com.aistudio.chartmaster.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.chartmaster.R
import com.aistudio.chartmaster.data.TextbookCategories
import com.aistudio.chartmaster.data.TextbookSeedData
import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.ui.components.BiasBadge
import com.aistudio.chartmaster.ui.components.ImageIdTag
import com.aistudio.chartmaster.ui.components.LessonTextbookCard
import com.aistudio.chartmaster.ui.components.SafeChartImage

@Composable
fun TextbookHomeScreen(
    lessons: List<LessonWithProgress>,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenAcademy: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedCount = lessons.count { it.isCompleted }
    val activeCategoriesCount = lessons.map { it.lesson.category }.distinct().size
    val needsReviewCount = TextbookSeedData.needsReviewCount(lessons)
    val recentlyViewed = lessons.filter { it.lastViewedAt > 0L }.sortedByDescending { it.lastViewedAt }.take(6)
    val continueLesson = recentlyViewed.firstOrNull() ?: lessons.firstOrNull { !it.isCompleted } ?: lessons.firstOrNull()
    val featured = lessons.filter {
        it.lesson.imageId in setOf("BTC-001", "BTC-009", "BTC-016", "BTC-021")
    }.ifEmpty { lessons.take(4) }
    val readingRatio = if (lessons.isEmpty()) 0f else completedCount.toFloat() / lessons.size.toFloat()
    val ingestRatio = lessons.size.toFloat() / TextbookCategories.TARGET_IMAGE_ESTIMATE.toFloat()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header row with Progress & Settings actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FOREX LEARNING LIBRARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Beyond the Candles",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = onOpenProgress,
                        modifier = Modifier.testTag("home_open_progress_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Assessment,
                            contentDescription = "Open learning progress",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Open settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Hero Editorial Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenLibrary)
                        .testTag("home_hero_card")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home_hero_1798393972826),
                        contentDescription = "Beyond the Candles editorial textbook artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE80B0E14),
                                        Color(0x9E0B0E14),
                                        Color(0x380B0E14)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = Color(0xCC10B981),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "OFFLINE TEXTBOOK • ${lessons.size} LESSONS",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF07110E),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Study real charts.\nRead market structure.",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Original preserved images paired with clean technical schematics.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Key Stats Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = "LESSONS",
                        value = "${lessons.size}",
                        sub = "${lessons.size - needsReviewCount} verified",
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenLibrary)
                            .testTag("stat_lessons")
                    )
                    MetricTile(
                        label = "CATEGORIES",
                        value = "$activeCategoriesCount/${TextbookCategories.all.size}",
                        sub = "populated",
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenCategories)
                            .testTag("stat_categories")
                    )
                    MetricTile(
                        label = "COMPLETED",
                        value = "$completedCount",
                        sub = "${(readingRatio * 100).toInt()}% read",
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenProgress)
                            .testTag("stat_completed")
                    )
                }
            }

            // Processing Progress Banner (honest count against ~682 estimate)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenProgress)
                        .testTag("home_processing_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Library Ingestion Status",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${lessons.size} / ${TextbookCategories.TARGET_IMAGE_ESTIMATE}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ingestRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            strokeCap = StrokeCap.Round
                        )
                        Text(
                            text = "${lessons.size} charts processed (${TextbookCategories.DUPLICATE_COUNT} duplicates removed, $needsReviewCount flagged for review). ${TextbookCategories.REMAINING_AWAITING_UPLOAD} awaiting upload.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Continue Learning Card
            continueLesson?.let { current ->
                item {
                    SectionHeadingRow(title = "Continue Learning", actionLabel = "View all", onAction = onOpenLibrary)
                    Spacer(modifier = Modifier.height(8.dp))
                    LessonTextbookCard(
                        item = current,
                        onClick = { onOpenLesson(current.lesson.imageId) },
                        onBookmarkClick = { onToggleBookmark(current.lesson.imageId) }
                    )
                }
            }

            // Recently Viewed Horizontal Rail
            if (recentlyViewed.isNotEmpty()) {
                item {
                    SectionHeadingRow(title = "Recently Viewed", actionLabel = "Progress", onAction = onOpenProgress)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recentlyViewed, key = { it.lesson.imageId }) { item ->
                            RecentLessonMiniCard(
                                item = item,
                                onClick = { onOpenLesson(item.lesson.imageId) }
                            )
                        }
                    }
                }
            }

            // Featured Technical Concepts
            item {
                SectionHeadingRow(title = "Featured Technical Concepts", actionLabel = "22 Categories", onAction = onOpenCategories)
            }
            items(featured, key = { "feat_${it.lesson.imageId}" }) { item ->
                LessonTextbookCard(
                    item = item,
                    onClick = { onOpenLesson(item.lesson.imageId) },
                    onBookmarkClick = { onToggleBookmark(item.lesson.imageId) }
                )
            }

            // Quick Links: Academy & AI Tutor
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickNavCard(
                        title = "Forex Academy",
                        subtitle = "12 strategies • Calc",
                        icon = Icons.Filled.School,
                        onClick = onOpenAcademy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_academy")
                    )
                    QuickNavCard(
                        title = "AI Chart Tutor",
                        subtitle = "Inspect screenshots",
                        icon = Icons.Filled.AutoAwesome,
                        onClick = onOpenAiTutor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_ai_tutor")
                    )
                }
            }

            // Quick Links: Search & Progress
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickNavCard(
                        title = "Search Library",
                        subtitle = "Terms & image IDs",
                        icon = Icons.Filled.Search,
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_search")
                    )
                    QuickNavCard(
                        title = "Learning Progress",
                        subtitle = "${(readingRatio * 100).toInt()}% complete",
                        icon = Icons.Filled.Assessment,
                        onClick = onOpenProgress,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_progress")
                    )
                }
            }

            // Quick Link: Settings
            item {
                QuickNavCard(
                    title = "Settings & Theme",
                    subtitle = "Dark / Light / System mode",
                    icon = Icons.Filled.Settings,
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_quick_settings")
                )
            }

            // Subtle Educational Disclaimer
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Educational notice",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Educational textbook only. No trade signals, bots, or financial advice. Every interpretation is grounded strictly in visible chart annotations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeadingRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onAction)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = actionLabel,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun RecentLessonMiniCard(
    item: LessonWithProgress,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(176.dp)
            .clickable(onClick = onClick)
            .testTag("recent_card_${item.lesson.imageId}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
            ) {
                SafeChartImage(
                    drawableResId = item.lesson.drawableResId,
                    contentDescription = item.lesson.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ImageIdTag(item.lesson.imageId)
                BiasBadge(item.lesson.bias)
            }
            Text(
                text = item.lesson.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickNavCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
