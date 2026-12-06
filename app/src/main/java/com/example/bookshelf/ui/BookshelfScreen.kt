package com.example.bookshelf.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookshelf.R
import com.example.bookshelf.model.Book
import com.example.bookshelf.model.ReadingCategory
import com.example.bookshelf.viewmodel.BookshelfUiState
import com.example.bookshelf.viewmodel.BookshelfViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookshelfScreen(
    bookshelfViewModel: BookshelfViewModel,
    selectedCategory: ReadingCategory = ReadingCategory.WANT_TO_READ,
    targetHighlightedBookId: String? = null,
    onCategorySelected: (ReadingCategory) -> Unit = {},
    onLogout: () -> Unit,
    onNavigateToSearch: () -> Unit = {},
    onNavigateToSearchFromShelf: (ReadingCategory) -> Unit = { onNavigateToSearch() },
    onNavigateToDiscovery: () -> Unit = {},
    onBookClick: (Book) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var nextReadDialogMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var activeHighlightId by remember(targetHighlightedBookId) {
        mutableStateOf(targetHighlightedBookId)
    }

    val context = LocalContext.current
    val ivoryBackground = Color(0xFFF7F4EE)
    val forestGreen = Color(0xFF234233)
    val walnutPanel = Color(0xFF5A3D28)
    val bookcaseBacking = Color(0xFFEBE2D3)

    LaunchedEffect(Unit) {
        bookshelfViewModel.listenToAuthAndDatabase()
    }

    LaunchedEffect(activeHighlightId) {
        if (activeHighlightId != null) {
            delay(2500)
            activeHighlightId = null
        }
    }

    val uiState = bookshelfViewModel.uiState
    val userBooks = when (uiState) {
        is BookshelfUiState.Success -> uiState.books
        else -> emptyList()
    }

    val filteredBooks = userBooks.filter { it.category == selectedCategory }
    val shelfRows = filteredBooks.chunked(5)
    val displayRows: List<List<Book>> = when {
        shelfRows.size == 1 -> listOf(shelfRows[0], emptyList())
        else -> shelfRows
    }
    val lazyListState = rememberLazyListState()

    // Scroll to highlighted book row if present
    LaunchedEffect(activeHighlightId, displayRows) {
        if (activeHighlightId != null && displayRows.isNotEmpty()) {
            val rowIndex = displayRows.indexOfFirst { row -> row.any { it.id == activeHighlightId } }
            if (rowIndex >= 0) {
                lazyListState.animateScrollToItem(rowIndex)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ivoryBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 8.dp)
        ) {
            // Header Section: Title, Subtitle, and 48dp Three-Part Control Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                // 1. “My Bookshelf” heading on its own full-width row
                Text(
                    text = stringResource(R.string.shelf_title),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = forestGreen,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(2.dp))

                // 2. Subtitle below it, using full width
                Text(
                    text = stringResource(R.string.shelf_subtitle),
                    fontSize = 13.sp,
                    color = forestGreen.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 3. Three-part 48dp Row: Total Books tile & Log Out button with equal 86dp outer width; Search Books filling remaining space
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val totalCount = userBooks.size

                    // Element 1: Softly tinted rounded Total Books tile (equal 86dp outer width)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = forestGreen.copy(alpha = 0.08f),
                        modifier = Modifier
                            .width(86.dp)
                            .height(48.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "$totalCount",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = forestGreen
                            )
                            Text(
                                text = if (totalCount == 1) {
                                    context.resources.getQuantityString(R.plurals.book_count_plural, 1, 1).replace("1 ", "")
                                } else {
                                    stringResource(R.string.total_books_label)
                                },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = forestGreen.copy(alpha = 0.75f),
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Element 2: Filled green Search Books button taking remaining center space
                    Button(
                        onClick = onNavigateToSearch,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = forestGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.search_books_button),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Element 3: Outlined Log Out button (equal 86dp outer width)
                    OutlinedButton(
                        onClick = onLogout,
                        border = BorderStroke(1.dp, forestGreen),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        modifier = Modifier
                            .width(86.dp)
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.logout_button),
                            color = forestGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Equal-Width Reading Status Tabs (1/3 width each, centered labels, consistent underline indicator)
            val categories = ReadingCategory.entries
            val selectedIndex = categories.indexOf(selectedCategory)
            SecondaryTabRow(
                selectedTabIndex = selectedIndex,
                containerColor = ivoryBackground,
                contentColor = forestGreen,
                indicator = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedIndex),
                        color = forestGreen
                    )
                },
                divider = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                categories.forEach { category ->
                    Tab(
                        selected = selectedCategory == category,
                        onClick = { onCategorySelected(category) },
                        text = {
                            Text(
                                text = stringResource(category.labelRes),
                                fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.5.sp,
                                color = if (selectedCategory == category) forestGreen else forestGreen.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Prominent "Surprise Me" button in Muted Plum with Cream text (Centered)
            val mutedPlum = Color(0xFF512E5F)
            val creamText = Color(0xFFF3EFEA)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = onNavigateToDiscovery,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = mutedPlum,
                        contentColor = creamText
                    ),
                    shape = RoundedCornerShape(8.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.surprise_me_button),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = creamText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bookcase Frame containing warm backing, walnut side panels, and shelves
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .background(bookcaseBacking, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            ) {
                // Left walnut side panel
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4A3324), walnutPanel)
                            )
                        )
                        .align(Alignment.CenterStart)
                )

                // Right walnut side panel
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(walnutPanel, Color(0xFF4A3324))
                            )
                        )
                        .align(Alignment.CenterEnd)
                )

                // Shelves content inside bookcase frame
                when (uiState) {
                    is BookshelfUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = forestGreen)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.loading_bookshelf),
                                    color = forestGreen,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    is BookshelfUiState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.error_loading_bookshelf, uiState.message),
                                    color = Color(0xFFC0392B),
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { bookshelfViewModel.listenToAuthAndDatabase() },
                                    colors = ButtonDefaults.buttonColors(containerColor = forestGreen)
                                ) {
                                    Text(stringResource(R.string.retry_button))
                                }
                            }
                        }
                    }

                    is BookshelfUiState.Empty -> {
                        // Helpful empty state for new users
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Text(
                                    text = "📖",
                                    fontSize = 48.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.empty_shelf_title),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    color = forestGreen,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.empty_shelf_subtitle),
                                    fontSize = 13.sp,
                                    color = forestGreen.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { onNavigateToSearchFromShelf(selectedCategory) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = forestGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.add_book_button),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    is BookshelfUiState.Success -> {
                        if (shelfRows.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Text(
                                        text = "📖",
                                        fontSize = 44.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(R.string.empty_category_title, stringResource(selectedCategory.labelRes)),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        color = forestGreen,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = stringResource(R.string.empty_category_subtitle),
                                        fontSize = 13.sp,
                                        color = forestGreen.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = { onNavigateToSearchFromShelf(selectedCategory) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = forestGreen,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.add_book_button),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                state = lazyListState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                                contentPadding = PaddingValues(vertical = 12.dp)
                            ) {
                                items(displayRows) { rowBooks ->
                                    ShelfRow(
                                        books = rowBooks,
                                        onBookClick = { book ->
                                            onBookClick(book)
                                        },
                                        highlightedBookId = activeHighlightId
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Next Read Dialog
    if (nextReadDialogMessage != null) {
        val message = nextReadDialogMessage!!
        AlertDialog(
            onDismissRequest = { nextReadDialogMessage = null },
            title = {
                Text(
                    text = stringResource(R.string.next_read_dialog_title),
                    color = forestGreen,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (message.isEmpty()) {
                        stringResource(R.string.next_read_empty_message)
                    } else {
                        stringResource(R.string.next_read_message, message)
                    },
                    fontSize = 16.sp,
                    color = forestGreen
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { nextReadDialogMessage = null }
                ) {
                    Text(
                        text = stringResource(R.string.dialog_close),
                        color = forestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            containerColor = ivoryBackground
        )
    }
}
