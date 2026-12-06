package com.example.bookshelf.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookshelf.model.Book

@Composable
fun BookSpine(
    book: Book,
    onClick: (Book) -> Unit,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp, bottomEnd = 2.dp, bottomStart = 2.dp)
    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = book.heightDp.dp)
            .semantics { contentDescription = "${book.title} by ${book.author}" }
            .clickable { onClick(book) },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .width(book.widthDp.dp)
                .height(book.heightDp.dp)
                .shadow(
                    elevation = if (isHighlighted) 10.dp else 3.dp,
                    shape = shape
                )
                .then(
                    if (isHighlighted) Modifier.border(2.5.dp, Color(0xFFFFC107), shape) else Modifier
                ),
            shape = shape,
            color = book.spineColor
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        // Cylindrical spine shading gradient
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.3f)
                            )
                        )
                    )
            ) {
                // Top & bottom binding lines (decorative bands)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(2.dp)
                            .background(book.accentColor)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(1.dp)
                            .padding(top = 2.dp)
                            .background(book.accentColor.copy(alpha = 0.5f))
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(1.dp)
                            .background(book.accentColor.copy(alpha = 0.5f))
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .fillMaxWidth(0.8f)
                            .height(2.dp)
                            .background(book.accentColor)
                    )
                }

                // Rotated Title along the spine (90 degrees, up to 3 lines for full title readability)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 18.dp, horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val textColor = if (book.spineColor.luminance() > 0.5f) Color(0xFF2C2C2C) else Color.White
                    Text(
                        text = book.title,
                        color = textColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        lineHeight = 13.sp,
                        modifier = Modifier
                            .graphicsLayer(rotationZ = 90f)
                            .widthIn(max = (book.heightDp - 28).dp)
                    )
                }
            }
        }
    }
}

private fun Color.luminance(): Float {
    val r = red * 0.2126f
    val g = green * 0.7152f
    val b = blue * 0.0722f
    return r + g + b
}
