package com.example.bookshelf.model

data class OpenLibraryBook(
    val key: String,
    val title: String,
    val authorName: String,
    val firstPublishYear: Int?,
    val coverId: Long?
) {
    val mediumCoverUrl: String?
        get() = coverId?.takeIf { it > 0 }?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }

    val largeCoverUrl: String?
        get() = coverId?.takeIf { it > 0 }?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }
}
