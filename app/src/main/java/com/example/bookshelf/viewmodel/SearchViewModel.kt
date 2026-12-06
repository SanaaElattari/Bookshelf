package com.example.bookshelf.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.model.OpenLibraryBook
import com.example.bookshelf.network.OpenLibraryApiService
import com.example.bookshelf.network.SearchField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface SearchUiState {
    object Initial : SearchUiState
    object Loading : SearchUiState
    data class Success(val books: List<OpenLibraryBook>, val query: String) : SearchUiState
    data class Empty(val query: String) : SearchUiState
    data class Error(val message: String, val query: String) : SearchUiState
}

class SearchViewModel : ViewModel() {

    var searchQuery by mutableStateOf("")
    var searchField by mutableStateOf(SearchField.TITLE)

    var uiState by mutableStateOf<SearchUiState>(SearchUiState.Initial)
        private set

    var selectedBookForDetails by mutableStateOf<OpenLibraryBook?>(null)

    private var searchJob: Job? = null
    private var lastSearchTimeMillis: Long = 0L

    fun performSearch() {
        val query = searchQuery.trim()
        if (query.isEmpty()) return

        // Disable duplicate submission if already loading
        if (uiState is SearchUiState.Loading) return

        val currentTime = System.currentTimeMillis()
        val timeSinceLastSearch = currentTime - lastSearchTimeMillis

        // Throttle to at least 1 second (1000 ms) between requests
        if (timeSinceLastSearch < 1000L) {
            return
        }

        // Cancel previous in-flight search job to prevent stale responses from replacing newer results
        searchJob?.cancel()

        lastSearchTimeMillis = System.currentTimeMillis()
        uiState = SearchUiState.Loading

        searchJob = viewModelScope.launch {
            try {
                val results = withContext(Dispatchers.IO) {
                    OpenLibraryApiService.searchBooks(query, searchField, limit = 20)
                }

                if (!isActive) return@launch

                if (results.isEmpty()) {
                    uiState = SearchUiState.Empty(query)
                } else {
                    uiState = SearchUiState.Success(results, query)
                }
            } catch (e: Exception) {
                if (!isActive) return@launch
                uiState = SearchUiState.Error(
                    message = e.localizedMessage ?: "Unable to complete search. Please check your network connection.",
                    query = query
                )
            }
        }
    }

    fun selectBook(book: OpenLibraryBook) {
        selectedBookForDetails = book
    }
}
