package com.aistudio.chartmaster.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.data.db.ReviewStatus
import com.aistudio.chartmaster.ui.components.LessonTextbookCard

@Composable
fun LibraryScreen(
    lessons: List<LessonWithProgress>,
    query: String,
    selectedCategory: String?,
    selectedStatus: String?,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onStatusSelect: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val populatedCategories = remember(lessons) {
        lessons.map { it.lesson.category }.distinct().sorted()
    }

    val filtered = remember(lessons, query, selectedCategory, selectedStatus) {
        val q = query.trim().lowercase()
        lessons.filter { item ->
            val l = item.lesson
            val matchesCat = selectedCategory == null || l.category == selectedCategory
            val matchesStatus = selectedStatus == null || l.reviewStatus == selectedStatus
            val matchesQuery = q.isEmpty() ||
                l.title.lowercase().contains(q) ||
                l.category.lowercase().contains(q) ||
                l.subcategory.lowercase().contains(q) ||
                l.imageId.lowercase().contains(q) ||
                l.extractedText.lowercase().contains(q) ||
                l.conceptExplanation.lowercase().contains(q)
            matchesCat && matchesStatus && matchesQuery
        }
    }

    val hasFilters = selectedCategory != null || selectedStatus != null || query.isNotBlank()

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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Learning Library",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Showing ${filtered.size} of ${lessons.size} indexed lessons",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (hasFilters) {
                        TextButton(
                            onClick = onClearFilters,
                            modifier = Modifier.testTag("library_clear_filters")
                        ) {
                            Text("Reset")
                        }
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input"),
                    placeholder = { Text("Filter by title, concept, label, or BTC-001") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Filter library") },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear filter text")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                // Review status filter row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedStatus == null,
                            onClick = { onStatusSelect(null) },
                            label = { Text("All (${lessons.size})") },
                            modifier = Modifier.testTag("filter_status_all")
                        )
                    }
                    item {
                        val count = lessons.count { it.lesson.reviewStatus == ReviewStatus.VERIFIED }
                        FilterChip(
                            selected = selectedStatus == ReviewStatus.VERIFIED,
                            onClick = {
                                onStatusSelect(if (selectedStatus == ReviewStatus.VERIFIED) null else ReviewStatus.VERIFIED)
                            },
                            label = { Text("Verified ($count)") },
                            modifier = Modifier.testTag("filter_status_verified")
                        )
                    }
                    item {
                        val count = lessons.count { it.lesson.reviewStatus == ReviewStatus.NEEDS_REVIEW }
                        FilterChip(
                            selected = selectedStatus == ReviewStatus.NEEDS_REVIEW,
                            onClick = {
                                onStatusSelect(if (selectedStatus == ReviewStatus.NEEDS_REVIEW) null else ReviewStatus.NEEDS_REVIEW)
                            },
                            label = { Text("Needs Review ($count)") },
                            modifier = Modifier.testTag("filter_status_review")
                        )
                    }
                }

                // Category filter chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onCategorySelect(null) },
                            label = { Text("All Categories") }
                        )
                    }
                    items(populatedCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onCategorySelect(if (selectedCategory == cat) null else cat) },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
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
                            text = "No matching lessons",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Try clearing filters or searching another chart concept.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = onClearFilters) {
                            Text("Clear Filters")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.lesson.imageId }) { item ->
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
