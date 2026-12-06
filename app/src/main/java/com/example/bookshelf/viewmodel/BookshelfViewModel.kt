package com.example.bookshelf.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.model.Book
import com.example.bookshelf.model.ReadingCategory
import com.example.bookshelf.model.SavedBookEntity
import com.example.bookshelf.model.sanitizeBookId
import com.example.bookshelf.model.toBook
import com.example.bookshelf.network.OpenLibraryApiService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface BookshelfUiState {
    object Loading : BookshelfUiState
    object Empty : BookshelfUiState
    data class Success(val books: List<Book>, val savedEntities: Map<String, SavedBookEntity>) : BookshelfUiState
    data class Error(val message: String) : BookshelfUiState
}

class BookshelfViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance("https://bookshelf-ac842-default-rtdb.firebaseio.com/")
    private val auth = FirebaseAuth.getInstance()

    var uiState by mutableStateOf<BookshelfUiState>(BookshelfUiState.Loading)
        private set

    private var activeUid: String? = null
    private var valueEventListener: ValueEventListener? = null

    init {
        listenToAuthAndDatabase()
    }

    fun listenToAuthAndDatabase() {
        val currentUid = auth.currentUser?.uid
        if (currentUid == null) {
            clearUserData()
            return
        }

        if (currentUid != activeUid) {
            clearUserData()
            activeUid = currentUid
            attachDatabaseListener(currentUid)
        }
    }

    private fun attachDatabaseListener(uid: String) {
        uiState = BookshelfUiState.Loading
        val userBooksRef = database.getReference("users/$uid/books")

        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val entities = mutableMapOf<String, SavedBookEntity>()
                val bookList = mutableListOf<Book>()

                for (child in snapshot.children) {
                    val entity = child.getValue(SavedBookEntity::class.java) ?: continue
                    if (entity.bookId.isNotBlank()) {
                        entities[entity.bookId] = entity
                        bookList.add(entity.toBook())
                    }
                }

                uiState = if (bookList.isEmpty()) {
                    BookshelfUiState.Empty
                } else {
                    BookshelfUiState.Success(bookList, entities)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                uiState = BookshelfUiState.Error(error.message)
            }
        }

        userBooksRef.addValueEventListener(valueEventListener!!)
    }

    fun saveBook(
        workKey: String,
        title: String,
        authorName: String,
        coverUrl: String?,
        coverId: Long?,
        firstPublishYear: Int?,
        category: ReadingCategory,
        rating: Int = 0,
        review: String = "",
        onComplete: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onComplete(false, "User not authenticated")
            return
        }

        val bookId = sanitizeBookId(workKey)
        val existingEntity = getSavedEntityForBook(bookId)

        // Preserve existing fields if updating
        val entityToSave = SavedBookEntity(
            bookId = bookId,
            workKey = if (workKey.isNotBlank()) workKey else (existingEntity?.workKey ?: "/works/$bookId"),
            title = if (title.isNotBlank()) title else (existingEntity?.title ?: "Untitled"),
            authorName = if (authorName.isNotBlank()) authorName else (existingEntity?.authorName ?: "Unknown Author"),
            coverUrl = coverUrl ?: existingEntity?.coverUrl,
            coverId = coverId ?: existingEntity?.coverId,
            firstPublishYear = firstPublishYear ?: existingEntity?.firstPublishYear,
            status = category.id,
            rating = rating,
            review = review,
            timestamp = System.currentTimeMillis()
        )

        val bookRef = database.getReference("users/$uid/books/$bookId")
        bookRef.setValue(entityToSave)
            .addOnSuccessListener {
                onComplete(true, null)
            }
            .addOnFailureListener { e ->
                onComplete(false, e.localizedMessage ?: "Failed to save book")
            }
    }

    fun removeBook(
        workKey: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onComplete(false, "User not authenticated")
            return
        }

        val bookId = sanitizeBookId(workKey)
        val bookRef = database.getReference("users/$uid/books/$bookId")

        bookRef.removeValue()
            .addOnSuccessListener {
                onComplete(true, null)
            }
            .addOnFailureListener { e ->
                onComplete(false, e.localizedMessage ?: "Failed to remove book")
            }
    }

    private val descriptionCache = mutableMapOf<String, String>()

    fun fetchDescription(workKey: String, onResult: (String) -> Unit) {
        val cleanKey = sanitizeBookId(workKey)
        if (cleanKey.isBlank()) {
            onResult("No description available")
            return
        }

        val cached = descriptionCache[cleanKey]
        if (cached != null) {
            onResult(cached)
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val desc = OpenLibraryApiService.fetchBookDescription(cleanKey)
            val result = if (!desc.isNullOrBlank()) desc.trim() else "No description available"
            descriptionCache[cleanKey] = result
            withContext(Dispatchers.Main) {
                onResult(result)
            }
        }
    }

    fun getSavedEntityForBook(bookId: String): SavedBookEntity? {
        val currentState = uiState
        if (currentState is BookshelfUiState.Success) {
            return currentState.savedEntities[bookId]
        }
        return null
    }

    fun clearUserData() {
        activeUid?.let { uid ->
            valueEventListener?.let { listener ->
                database.getReference("users/$uid/books").removeEventListener(listener)
            }
        }
        valueEventListener = null
        activeUid = null
        uiState = BookshelfUiState.Empty
    }

    override fun onCleared() {
        clearUserData()
    }
}
