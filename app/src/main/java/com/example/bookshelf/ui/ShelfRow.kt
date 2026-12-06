package com.example.bookshelf.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.bookshelf.model.Book

@Composable
fun ShelfRow(
    books: List<Book>,
    onBookClick: (Book) -> Unit,
    highlightedBookId: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 0.dp, bottom = 4.dp)
    ) {
        // Books standing upright, grouped from the left with small gaps (4.dp), bottom aligned on shelf surface
        // Clearance is set to 175.dp (reduced by ~25% from 234.dp to bring the second shelf upward)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(175.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
            verticalAlignment = Alignment.Bottom
        ) {
            books.forEach { book ->
                BookSpine(
                    book = book,
                    onClick = onBookClick,
                    isHighlighted = (highlightedBookId != null && book.id == highlightedBookId)
                )
            }
        }

        // Wooden Shelf board with depth, edge highlight, and shadow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            // Drop shadow under shelf
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .shadow(4.dp, RoundedCornerShape(1.dp))
                    .background(Color(0xFF3D281B).copy(alpha = 0.4f))
            )

            // Main shelf board top surface (lighter walnut)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF744F35), // Shelf top highlight edge
                                Color(0xFF5A3D28)  // Main shelf surface
                            )
                        ),
                        shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                    )
            )

            // Front shelf edge (darker walnut with bottom shadow)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .align(Alignment.BottomCenter)
                    .background(Color(0xFF422A1B))
            )
        }
    }
}
