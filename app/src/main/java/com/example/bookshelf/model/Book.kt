package com.example.bookshelf.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.bookshelf.R

enum class ReadingCategory(val id: String, @StringRes val labelRes: Int) {
    WANT_TO_READ("want_to_read", R.string.tab_want_to_read),
    READING("reading", R.string.tab_reading),
    FINISHED("finished", R.string.tab_finished)
}

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val category: ReadingCategory,
    val spineColor: Color,
    val accentColor: Color,
    val widthDp: Int = 46,  // spine width between 40-56 dp
    val heightDp: Int = 180, // spine height between 155-200 dp
    val pageCount: Int = 320,
    val coverUrl: String? = null,
    val firstPublishYear: Int? = null,
    val openLibraryKey: String? = null
)

object SampleBooks {
    val books = listOf(
        // --- Want to Read (10 books -> 2 populated shelf rows) ---
        Book(
            id = "w1",
            title = "The Design of Everyday Things",
            author = "Don Norman",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFF1B365D), // Navy
            accentColor = Color(0xFFD4AC0D), // Ochre
            widthDp = 50,
            heightDp = 185,
            pageCount = 368
        ),
        Book(
            id = "w2",
            title = "Atomic Habits",
            author = "James Clear",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFF6E2C22), // Burgundy
            accentColor = Color(0xFFF39C12),
            widthDp = 42,
            heightDp = 165,
            pageCount = 320
        ),
        Book(
            id = "w3",
            title = "Deep Work",
            author = "Cal Newport",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFF224233), // Forest Green
            accentColor = Color(0xFFEAE3D2), // Cream
            widthDp = 45,
            heightDp = 175,
            pageCount = 304
        ),
        Book(
            id = "w4",
            title = "Thinking, Fast and Slow",
            author = "Daniel Kahneman",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFFB78103), // Ochre
            accentColor = Color(0xFF1B365D),
            widthDp = 54,
            heightDp = 195,
            pageCount = 499
        ),
        Book(
            id = "w5",
            title = "Sapiens",
            author = "Yuval Noah Harari",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFFF3EFEA), // Cream
            accentColor = Color(0xFF6E2C22),
            widthDp = 48,
            heightDp = 180,
            pageCount = 443
        ),
        Book(
            id = "w6",
            title = "Guns, Germs, and Steel",
            author = "Jared Diamond",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFF4A5D4E), // Slate Green
            accentColor = Color(0xFFD4AC0D),
            widthDp = 52,
            heightDp = 190,
            pageCount = 480
        ),
        Book(
            id = "w7",
            title = "The Lean Startup",
            author = "Eric Ries",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFF152946), // Dark Navy
            accentColor = Color(0xFFEAE3D2),
            widthDp = 44,
            heightDp = 170,
            pageCount = 336
        ),
        Book(
            id = "w8",
            title = "Zero to One",
            author = "Peter Thiel",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFF78281F), // Dark Burgundy
            accentColor = Color(0xFFF39C12),
            widthDp = 40,
            heightDp = 160,
            pageCount = 224
        ),
        Book(
            id = "w9",
            title = "Hooked",
            author = "Nir Eyal",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFF556B2F), // Olive
            accentColor = Color(0xFFF3EFEA),
            widthDp = 43,
            heightDp = 175,
            pageCount = 240
        ),
        Book(
            id = "w10",
            title = "The Innovators",
            author = "Walter Isaacson",
            category = ReadingCategory.WANT_TO_READ,
            spineColor = Color(0xFF2C3E50),
            accentColor = Color(0xFFB78103),
            widthDp = 56,
            heightDp = 200,
            pageCount = 544
        ),

        // --- Reading (10 books -> 2 populated shelf rows) ---
        Book(
            id = "r1",
            title = "Clean Code",
            author = "Robert C. Martin",
            category = ReadingCategory.READING,
            spineColor = Color(0xFF1E3A2F), // Forest Green
            accentColor = Color(0xFFA9DFBF),
            widthDp = 48,
            heightDp = 185,
            pageCount = 464
        ),
        Book(
            id = "r2",
            title = "The Pragmatic Programmer",
            author = "Andrew Hunt",
            category = ReadingCategory.READING,
            spineColor = Color(0xFF512E20), // Burgundy brown
            accentColor = Color(0xFFFAD7A0),
            widthDp = 45,
            heightDp = 175,
            pageCount = 352
        ),
        Book(
            id = "r3",
            title = "Refactoring",
            author = "Martin Fowler",
            category = ReadingCategory.READING,
            spineColor = Color(0xFF9A7B0C), // Ochre
            accentColor = Color(0xFF1B365D),
            widthDp = 52,
            heightDp = 190,
            pageCount = 448
        ),
        Book(
            id = "r4",
            title = "Designing Data-Intensive Applications",
            author = "Martin Kleppmann",
            category = ReadingCategory.READING,
            spineColor = Color(0xFF1B365D), // Navy
            accentColor = Color(0xFFF3EFEA),
            widthDp = 55,
            heightDp = 195,
            pageCount = 616
        ),
        Book(
            id = "r5",
            title = "Working Effectively with Legacy Code",
            author = "Michael Feathers",
            category = ReadingCategory.READING,
            spineColor = Color(0xFFEAE3D2), // Cream
            accentColor = Color(0xFF1E3A2F),
            widthDp = 46,
            heightDp = 180,
            pageCount = 456
        ),
        Book(
            id = "r6",
            title = "Patterns of Enterprise Application Architecture",
            author = "Martin Fowler",
            category = ReadingCategory.READING,
            spineColor = Color(0xFF6E2C22), // Burgundy
            accentColor = Color(0xFFD4AC0D),
            widthDp = 54,
            heightDp = 200,
            pageCount = 560
        ),
        Book(
            id = "r7",
            title = "Code Complete",
            author = "Steve McConnell",
            category = ReadingCategory.READING,
            spineColor = Color(0xFF224233), // Forest Green
            accentColor = Color(0xFFF3EFEA),
            widthDp = 56,
            heightDp = 195,
            pageCount = 960
        ),
        Book(
            id = "r8",
            title = "Software Craftsmanship",
            author = "Sandro Mancuso",
            category = ReadingCategory.READING,
            spineColor = Color(0xFF4A5D4E),
            accentColor = Color(0xFFF39C12),
            widthDp = 42,
            heightDp = 165,
            pageCount = 300
        ),
        Book(
            id = "r9",
            title = "Continuous Delivery",
            author = "Jez Humble",
            category = ReadingCategory.READING,
            spineColor = Color(0xFF152946),
            accentColor = Color(0xFFB78103),
            widthDp = 50,
            heightDp = 185,
            pageCount = 512
        ),
        Book(
            id = "r10",
            title = "Head First Design Patterns",
            author = "Eric Freeman",
            category = ReadingCategory.READING,
            spineColor = Color(0xFFB9770E),
            accentColor = Color(0xFF1B365D),
            widthDp = 52,
            heightDp = 190,
            pageCount = 688
        ),

        // --- Finished (10 books -> 2 populated shelf rows) ---
        Book(
            id = "f1",
            title = "Kotlin in Action",
            author = "Dmitry Jemerov",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFF1B365D), // Navy
            accentColor = Color(0xFF5DADE2),
            widthDp = 48,
            heightDp = 180,
            pageCount = 360
        ),
        Book(
            id = "f2",
            title = "Jetpack Compose by Tutorials",
            author = "raywenderlich.com",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFF224233), // Forest Green
            accentColor = Color(0xFFA3E4D7),
            widthDp = 46,
            heightDp = 175,
            pageCount = 420
        ),
        Book(
            id = "f3",
            title = "Effective Java",
            author = "Joshua Bloch",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFF78281F), // Burgundy
            accentColor = Color(0xFFF5B7B1),
            widthDp = 50,
            heightDp = 190,
            pageCount = 416
        ),
        Book(
            id = "f4",
            title = "Domain-Driven Design",
            author = "Eric Evans",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFF2C3E50),
            accentColor = Color(0xFFD4AC0D),
            widthDp = 54,
            heightDp = 195,
            pageCount = 560
        ),
        Book(
            id = "f5",
            title = "Programming Kotlin",
            author = "Stephen Samuel",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFFFAF6F0), // Cream
            accentColor = Color(0xFF1B365D),
            widthDp = 45,
            heightDp = 175,
            pageCount = 400
        ),
        Book(
            id = "f6",
            title = "Android Programming",
            author = "Bill Phillips",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFF6E2C22),
            accentColor = Color(0xFFEAE3D2),
            widthDp = 52,
            heightDp = 190,
            pageCount = 750
        ),
        Book(
            id = "f7",
            title = "Concurrency in Go",
            author = "Katherine Cox-Buday",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFF1E3A2F),
            accentColor = Color(0xFFF39C12),
            widthDp = 42,
            heightDp = 165,
            pageCount = 280
        ),
        Book(
            id = "f8",
            title = "Rust in Action",
            author = "Tim McNamara",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFF9A7B0C),
            accentColor = Color(0xFFFAF6F0),
            widthDp = 48,
            heightDp = 185,
            pageCount = 520
        ),
        Book(
            id = "f9",
            title = "Fluent Python",
            author = "Luciano Ramalho",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFF152946),
            accentColor = Color(0xFFEAE3D2),
            widthDp = 50,
            heightDp = 185,
            pageCount = 792
        ),
        Book(
            id = "f10",
            title = "Algorithms",
            author = "Robert Sedgewick",
            category = ReadingCategory.FINISHED,
            spineColor = Color(0xFF4A5D4E),
            accentColor = Color(0xFFD4AC0D),
            widthDp = 55,
            heightDp = 200,
            pageCount = 956
        )
    )
}
