package com.example.bookshelf.model

import androidx.annotation.StringRes
import com.example.bookshelf.R

enum class DiscoveryGenre(
    val subjectQuery: String,
    @StringRes val labelRes: Int
) {
    FANTASY("fantasy", R.string.genre_fantasy),
    MYSTERY_THRILLER("mystery_and_thriller", R.string.genre_mystery_thriller),
    ROMANCE("romance", R.string.genre_romance),
    SCIENCE_FICTION("science_fiction", R.string.genre_science_fiction),
    HORROR("horror", R.string.genre_horror),
    HISTORICAL_FICTION("historical_fiction", R.string.genre_historical_fiction),
    HISTORY("history", R.string.genre_history),
    NONFICTION("nonfiction", R.string.genre_nonfiction),
    BIOGRAPHY_MEMOIR("biography", R.string.genre_biography_memoir)
}
