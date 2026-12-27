package com.aistudio.chartmaster.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aistudio.chartmaster.data.AppSettingsPreferences
import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.data.db.ReviewStatus
import com.aistudio.chartmaster.data.db.TextbookDatabase
import com.aistudio.chartmaster.data.db.TextbookRepository
import com.aistudio.chartmaster.ui.theme.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TextbookViewModel(
    private val repository: TextbookRepository,
    private val settingsPreferences: AppSettingsPreferences
) : ViewModel() {

    val allLessons: StateFlow<List<LessonWithProgress>> = repository.allLessons
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val themeMode: StateFlow<ThemeMode> = settingsPreferences.themeMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ThemeMode.DARK
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchStatus = MutableStateFlow<String?>(null)
    val searchStatus: StateFlow<String?> = _searchStatus.asStateFlow()

    val searchResults: StateFlow<List<LessonWithProgress>> = combine(_searchQuery, _searchStatus) { query, status ->
        when {
            query.isBlank() && status == null -> repository.allLessons
            query.isBlank() -> repository.allLessons.map { list -> list.filter { it.lesson.reviewStatus == status } }
            else -> repository.search(query, status)
        }
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    // Library opens on verified content by default so pending charts (imported
    // from the source PDF) do not flood the default view; users can reset to All.
    private val _selectedStatus = MutableStateFlow<String?>(ReviewStatus.VERIFIED)
    val selectedStatus: StateFlow<String?> = _selectedStatus.asStateFlow()

    private val _libraryQuery = MutableStateFlow("")
    val libraryQuery: StateFlow<String> = _libraryQuery.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchStatus(status: String?) {
        _searchStatus.value = status
    }

    fun updateLibraryQuery(query: String) {
        _libraryQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun selectStatus(status: String?) {
        _selectedStatus.value = status
    }

    fun clearLibraryFilters() {
        _selectedCategory.value = null
        _selectedStatus.value = null
        _libraryQuery.value = ""
    }

    fun markViewed(imageId: String) {
        viewModelScope.launch {
            repository.markViewed(imageId)
        }
    }

    fun toggleBookmark(imageId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(imageId)
        }
    }

    fun toggleCompleted(imageId: String) {
        viewModelScope.launch {
            repository.toggleCompleted(imageId)
        }
    }

    fun markReviewed(imageId: String) {
        viewModelScope.launch {
            repository.markReviewed(imageId)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsPreferences.setThemeMode(mode)
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appContext = context.applicationContext
            val db = TextbookDatabase.getInstance(appContext)
            val repository = TextbookRepository(db)
            val settings = AppSettingsPreferences(appContext)
            return TextbookViewModel(repository, settings) as T
        }
    }
}
