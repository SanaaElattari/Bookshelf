package com.example.bookshelf.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Palette: Charcoal Green background, Navy, Burgundy, Muted Sage, Plum, and Cream
private val CharcoalGreen = Color(0xFF14201A)
private val Burgundy = Color(0xFF5C2C26)
private val Navy = Color(0xFF1B365D)
private val MutedSage = Color(0xFF4A5D4E)
private val Plum = Color(0xFF512E5F)
private val Cream = Color(0xFFF3EFEA)

private enum class CoverDetailStyle {
    SpineRibsAndLabel,
    CornerEmbroidery,
    ClassicStripe,
    Medallion,
    BookmarkRibbon
}

private sealed interface BookItem {
    val xFrac: Float
    val yFrac: Float
    val width: Dp
    val height: Dp
    val rotation: Float
    val coverColor: Color

    data class ClosedBook(
        override val xFrac: Float,
        override val yFrac: Float,
        override val width: Dp,
        override val height: Dp,
        override val rotation: Float,
        override val coverColor: Color,
        val detailStyle: CoverDetailStyle
    ) : BookItem

    data class OpenBook(
        override val xFrac: Float,
        override val yFrac: Float,
        override val width: Dp,
        override val height: Dp,
        override val rotation: Float,
        override val coverColor: Color
    ) : BookItem
}

@Composable
fun AuthBackgroundBookshelf(
    modifier: Modifier = Modifier
) {
    val books = listOf(
        // Top region scattered stationary books (above the login form)
        BookItem.ClosedBook(xFrac = 0.12f, yFrac = 0.08f, width = 50.dp, height = 76.dp, rotation = -26f, coverColor = Burgundy, detailStyle = CoverDetailStyle.SpineRibsAndLabel),
        BookItem.OpenBook(xFrac = 0.44f, yFrac = 0.07f, width = 86.dp, height = 56.dp, rotation = 16f, coverColor = Navy),
        BookItem.ClosedBook(xFrac = 0.78f, yFrac = 0.07f, width = 62.dp, height = 88.dp, rotation = -22f, coverColor = MutedSage, detailStyle = CoverDetailStyle.ClassicStripe),
        BookItem.ClosedBook(xFrac = 0.94f, yFrac = 0.16f, width = 46.dp, height = 68.dp, rotation = 40f, coverColor = Plum, detailStyle = CoverDetailStyle.BookmarkRibbon),
        BookItem.ClosedBook(xFrac = 0.28f, yFrac = 0.16f, width = 54.dp, height = 80.dp, rotation = -12f, coverColor = Navy, detailStyle = CoverDetailStyle.Medallion),

        // Bottom region scattered stationary books (below the login form)
        BookItem.OpenBook(xFrac = 0.20f, yFrac = 0.89f, width = 90.dp, height = 60.dp, rotation = -25f, coverColor = Burgundy),
        BookItem.ClosedBook(xFrac = 0.52f, yFrac = 0.93f, width = 58.dp, height = 84.dp, rotation = 14f, coverColor = Plum, detailStyle = CoverDetailStyle.CornerEmbroidery),
        BookItem.OpenBook(xFrac = 0.82f, yFrac = 0.87f, width = 82.dp, height = 54.dp, rotation = 30f, coverColor = MutedSage),
        BookItem.ClosedBook(xFrac = 0.06f, yFrac = 0.94f, width = 48.dp, height = 72.dp, rotation = -42f, coverColor = Navy, detailStyle = CoverDetailStyle.ClassicStripe)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics {} // Excluded from accessibility announcements
            .background(CharcoalGreen)
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val constraintsWidth = maxWidth
            val constraintsHeight = maxHeight

            books.forEach { book ->
                val posX = constraintsWidth * book.xFrac - book.width / 2
                val posY = constraintsHeight * book.yFrac - book.height / 2

                Box(
                    modifier = Modifier
                        .offset(x = posX, y = posY)
                        .graphicsLayer(
                            rotationZ = book.rotation,
                            shadowElevation = 6f
                        )
                ) {
                    when (book) {
                        is BookItem.ClosedBook -> ClosedBookItem(book)
                        is BookItem.OpenBook -> OpenBookItem(book)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClosedBookItem(book: BookItem.ClosedBook) {
    Box(
        modifier = Modifier
            .width(book.width)
            .height(book.height)
            .clip(RoundedCornerShape(3.dp))
            .background(book.coverColor)
    ) {
        // Spine (darker strip on the left edge)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(9.dp)
                .background(Color.Black.copy(alpha = 0.28f))
        )

        // Cream page block visible on the right edge
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(0.92f)
                .width(4.dp)
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(Cream)
        )

        // Cover details based on detail style
        when (book.detailStyle) {
            CoverDetailStyle.SpineRibsAndLabel -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 2.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(2.dp)
                                .background(Cream.copy(alpha = 0.4f))
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 6.dp)
                        .width(18.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Cream.copy(alpha = 0.25f))
                )
            }
            CoverDetailStyle.CornerEmbroidery -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 6.dp)
                        .width(7.dp)
                        .height(7.dp)
                        .background(Cream.copy(alpha = 0.35f), shape = RoundedCornerShape(topEnd = 2.dp))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 4.dp, end = 6.dp)
                        .width(7.dp)
                        .height(7.dp)
                        .background(Cream.copy(alpha = 0.35f), shape = RoundedCornerShape(bottomEnd = 2.dp))
                )
            }
            CoverDetailStyle.ClassicStripe -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.6f)
                        .height(5.dp)
                        .background(Cream.copy(alpha = 0.3f))
                )
            }
            CoverDetailStyle.Medallion -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 4.dp)
                        .width(10.dp)
                        .height(10.dp)
                        .graphicsLayer(rotationZ = 45f)
                        .background(Cream.copy(alpha = 0.35f))
                )
            }
            CoverDetailStyle.BookmarkRibbon -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 8.dp)
                        .offset(y = 5.dp)
                        .width(4.dp)
                        .height(12.dp)
                        .background(Cream.copy(alpha = 0.75f))
                )
            }
        }
    }
}

@Composable
private fun OpenBookItem(book: BookItem.OpenBook) {
    // Outer colored cover backdrop visible around open pages
    Box(
        modifier = Modifier
            .width(book.width)
            .height(book.height)
            .clip(RoundedCornerShape(4.dp))
            .background(book.coverColor)
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        // Open pages container
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(2.dp))
                .background(Cream)
        ) {
            // Left page with faint text lines
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxHeight(0.7f)
                        .fillMaxWidth()
                ) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(1.5.dp)
                                .background(Color.Black.copy(alpha = 0.12f))
                        )
                    }
                }
            }

            // Center spine crease shadow line
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(2.dp)
                    .background(Color.Black.copy(alpha = 0.25f))
            )

            // Right page with faint text lines
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxHeight(0.7f)
                        .fillMaxWidth()
                ) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(1.5.dp)
                                .background(Color.Black.copy(alpha = 0.12f))
                        )
                    }
                }
            }
        }
    }
}
