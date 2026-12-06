package com.example.bookshelf.model

import androidx.compose.ui.graphics.Color
import com.google.firebase.database.IgnoreExtraProperties
import kotlin.math.abs

@IgnoreExtraProperties
data class SavedBookEntity(
    val bookId: String = "",
    val workKey: String = "",
    val title: String = "",
    val authorName: String = "",
    val coverUrl: String? = null,
    val coverId: Long? = null,
    val firstPublishYear: Int? = null,
    val status: String = "want_to_read",
    val rating: Int = 0,
    val review: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

fun SavedBookEntity.toBook(): Book {
    val category = ReadingCategory.entries.find { it.id == status } ?: ReadingCategory.WANT_TO_READ
    val hash = abs(bookId.hashCode())

    val spineColors = listOf(
        Color(0xFF1B365D), // Navy
        Color(0xFF6E2C22), // Burgundy
        Color(0xFF224233), // Forest Green
        Color(0xFFB78103), // Ochre
        Color(0xFF4A5D4E), // Slate Green
        Color(0xFF512E20), // Walnut Brown
        Color(0xFF152946)  // Dark Navy
    )

    val accentColors = listOf(
        Color(0xFFD4AC0D),
        Color(0xFFF39C12),
        Color(0xFFEAE3D2),
        Color(0xFF1B365D),
        Color(0xFFF3EFEA)
    )

    val spineColor = spineColors[hash % spineColors.size]
    val accentColor = accentColors[(hash / 3) % accentColors.size]
    val widthDp = 52 + (hash % 16)
    val heightDp = 135 + ((hash / 7) % 25)

    return Book(
        id = bookId,
        title = title,
        author = authorName,
        category = category,
        spineColor = spineColor,
        accentColor = accentColor,
        widthDp = widthDp,
        heightDp = heightDp,
        pageCount = 300 + (hash % 200),
        coverUrl = coverUrl,
        firstPublishYear = firstPublishYear,
        openLibraryKey = if (workKey.isNotBlank()) workKey else "/works/$bookId"
    )
}

fun SavedBookEntity.toOpenLibraryBook(): OpenLibraryBook {
    return OpenLibraryBook(
        key = if (workKey.isNotBlank()) workKey else "/works/$bookId",
        title = title,
        authorName = authorName,
        firstPublishYear = firstPublishYear,
        coverId = coverId
    )
}

fun Book.toOpenLibraryBook(): OpenLibraryBook {
    return OpenLibraryBook(
        key = openLibraryKey ?: "/works/$id",
        title = title,
        authorName = author,
        firstPublishYear = firstPublishYear,
        coverId = null
    )
}

fun sanitizeBookId(key: String): String {
    val cleanKey = key.trim().removePrefix("/works/").removePrefix("/")
    return if (cleanKey.isEmpty()) "OL_unknown" else cleanKey.replace("/", "_")
}
