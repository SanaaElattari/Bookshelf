package com.example.bookshelf.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.model.DiscoveryGenre
import com.example.bookshelf.model.OpenLibraryBook
import com.example.bookshelf.model.ReadingCategory
import com.example.bookshelf.model.sanitizeBookId
import com.example.bookshelf.network.OpenLibraryApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiscoveryViewModel : ViewModel() {

    var selectedGenre by mutableStateOf(DiscoveryGenre.FANTASY)
        private set

    var currentRecommendation by mutableStateOf<OpenLibraryBook?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private val shownBookKeys = mutableSetOf<String>()
    private val cachedGenrePools = mutableMapOf<DiscoveryGenre, List<OpenLibraryBook>>()

    private var fetchJob: Job? = null

    fun selectGenre(genre: DiscoveryGenre) {
        if (selectedGenre == genre) return
        fetchJob?.cancel()
        selectedGenre = genre
        currentRecommendation = null
        errorMessage = null
        isLoading = false
    }

    fun discoverNextBook(bookshelfViewModel: BookshelfViewModel) {
        if (isLoading || isSaving || currentRecommendation != null) return

        isLoading = true
        errorMessage = null

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            try {
                var pool = cachedGenrePools[selectedGenre]
                if (pool == null) {
                    pool = withContext(Dispatchers.IO) {
                        OpenLibraryApiService.searchBooksBySubject(selectedGenre.subjectQuery, limit = 40)
                    }
                    if (!isActive) return@launch
                    cachedGenrePools[selectedGenre] = pool
                }

                // Filter out already shown books in session AND books already on user's shelves
                val unseenBooks = pool.filter { book ->
                    val bookId = sanitizeBookId(book.key)
                    val isAlreadyOnShelf = bookshelfViewModel.getSavedEntityForBook(bookId) != null
                    !shownBookKeys.contains(book.key) && !isAlreadyOnShelf
                }

                if (!isActive) return@launch

                if (unseenBooks.isEmpty()) {
                    isLoading = false
                    errorMessage = "No unseen books remaining in this genre. Try selecting another genre!"
                } else {
                    val pickedBook = unseenBooks.random()
                    shownBookKeys.add(pickedBook.key)
                    currentRecommendation = pickedBook
                    isLoading = false
                }
            } catch (e: Exception) {
                if (!isActive) return@launch
                isLoading = false
                errorMessage = e.localizedMessage ?: "Failed to fetch books for this genre"
            }
        }
    }

    fun passCurrentRecommendation() {
        currentRecommendation = null
        errorMessage = null
    }

    fun acceptCurrentRecommendation(
        bookshelfViewModel: BookshelfViewModel,
        onSuccess: (ReadingCategory, String) -> Unit
    ) {
        val book = currentRecommendation ?: return
        if (isSaving) return

        isSaving = true
        errorMessage = null

        val bookId = sanitizeBookId(book.key)

        bookshelfViewModel.saveBook(
            workKey = book.key,
            title = book.title,
            authorName = book.authorName,
            coverUrl = book.largeCoverUrl ?: book.mediumCoverUrl,
            coverId = book.coverId,
            firstPublishYear = book.firstPublishYear,
            category = ReadingCategory.WANT_TO_READ,
            rating = 0,
            review = ""
        ) { success, errorMsg ->
            isSaving = false
            if (success) {
                currentRecommendation = null
                onSuccess(ReadingCategory.WANT_TO_READ, bookId)
            } else {
                errorMessage = errorMsg ?: "Failed to save recommendation"
            }
        }
    }
}
