package com.aistudio.chartmaster.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.aistudio.chartmaster.data.TextbookCategories
import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.data.db.ReviewStatus
import com.aistudio.chartmaster.ui.components.LessonTextbookCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    results: List<LessonWithProgress>,
    searchStatus: String?,
    onQueryChange: (String) -> Unit,
    onSearchStatusChange: (String?) -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Search Textbook",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Instant offline search across titles, categories, visible chart labels, concepts, and image IDs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_screen_input"),
                    placeholder = { Text("Search FVG, Order Block, Hammer, BTC-016…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("search_clear_button")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                // Review status filter — pending charts are excluded by default so
                // searches surface verified analysis first.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = searchStatus == null,
                        onClick = { onSearchStatusChange(null) },
                        label = { Text("All") },
                        modifier = Modifier.testTag("search_filter_all")
                    )
                    FilterChip(
                        selected = searchStatus == ReviewStatus.VERIFIED,
                        onClick = {
                            onSearchStatusChange(
                                if (searchStatus == ReviewStatus.VERIFIED) null else ReviewStatus.VERIFIED
                            )
                        },
                        label = { Text("Verified only") },
                        modifier = Modifier.testTag("search_filter_verified")
                    )
                    FilterChip(
                        selected = searchStatus == ReviewStatus.NEEDS_REVIEW,
                        onClick = {
                            onSearchStatusChange(
                                if (searchStatus == ReviewStatus.NEEDS_REVIEW) null else ReviewStatus.NEEDS_REVIEW
                            )
                        },
                        label = { Text("Needs review") },
                        modifier = Modifier.testTag("search_filter_review")
                    )
                }
            }

            if (query.isBlank()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Quick Terms",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TextbookCategories.quickSearchTerms.forEach { term ->
                                AssistChip(
                                    onClick = { onQueryChange(term) },
                                    label = { Text(term) },
                                    modifier = Modifier.testTag("quick_term_$term")
                                )
                            }
                        }
                    }
                    item {
                        Text(
                            text = "All Indexed Lessons (${results.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(results, key = { it.lesson.imageId }) { item ->
                        LessonTextbookCard(
                            item = item,
                            onClick = { onOpenLesson(item.lesson.imageId) },
                            onBookmarkClick = { onToggleBookmark(item.lesson.imageId) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            } else if (results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No results for \"$query\"",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Try searching terms like FVG, MSS, Neckline, Wedge, or an ID such as BTC-004.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "${results.size} matching ${if (results.size == 1) "lesson" else "lessons"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(results, key = { it.lesson.imageId }) { item ->
                        LessonTextbookCard(
                            item = item,
                            onClick = { onOpenLesson(item.lesson.imageId) },
                            onBookmarkClick = { onToggleBookmark(item.lesson.imageId) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}
