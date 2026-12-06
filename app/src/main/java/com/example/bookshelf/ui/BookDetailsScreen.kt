package com.example.bookshelf.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.bookshelf.R
import com.example.bookshelf.model.OpenLibraryBook
import com.example.bookshelf.model.ReadingCategory
import com.example.bookshelf.model.sanitizeBookId
import com.example.bookshelf.viewmodel.BookshelfViewModel

@Composable
fun BookDetailsScreen(
    book: OpenLibraryBook?,
    bookshelfViewModel: BookshelfViewModel,
    defaultCategory: ReadingCategory = ReadingCategory.WANT_TO_READ,
    onNavigateBack: () -> Unit,
    onSaveSuccess: (ReadingCategory, String) -> Unit,
    onRemoveSuccess: (ReadingCategory) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ivoryBackground = Color(0xFFF7F4EE)
    val forestGreen = Color(0xFF234233)
    val cardBackground = Color(0xFFFFFFFF)
    val placeholderBg = Color(0xFFE0D8C8)
    val removeRed = Color(0xFFC0392B)
    val layoutDirection = LocalLayoutDirection.current

    val bookId = remember(book) { book?.let { sanitizeBookId(it.key) } ?: "" }
    val existingSavedEntity = remember(bookId, bookshelfViewModel.uiState) {
        bookshelfViewModel.getSavedEntityForBook(bookId)
    }

    var selectedCategory by remember(bookId, defaultCategory) {
        mutableStateOf(
            existingSavedEntity?.let { entity ->
                ReadingCategory.entries.find { it.id == entity.status }
            } ?: defaultCategory
        )
    }

    var selectedRating by remember(bookId) {
        mutableIntStateOf(existingSavedEntity?.rating ?: 0)
    }

    var reviewText by remember(bookId) {
        mutableStateOf(existingSavedEntity?.review ?: "")
    }

    LaunchedEffect(bookId, existingSavedEntity, defaultCategory) {
        selectedCategory = existingSavedEntity?.let { entity ->
            ReadingCategory.entries.find { it.id == entity.status }
        } ?: defaultCategory
        selectedRating = existingSavedEntity?.rating ?: 0
        reviewText = existingSavedEntity?.review ?: ""
    }

    var descriptionText by remember(bookId) { mutableStateOf<String?>(null) }
    var isDescriptionLoading by remember(bookId) { mutableStateOf(true) }
    var isDescriptionExpanded by remember(bookId) { mutableStateOf(false) }

    var isSaving by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var saveStatusMessage by remember { mutableStateOf<String?>(null) }
    var isSaveError by remember { mutableStateOf(false) }

    // Fetch book description without blocking UI
    LaunchedEffect(bookId) {
        if (book != null) {
            isDescriptionLoading = true
            bookshelfViewModel.fetchDescription(book.key) { desc ->
                descriptionText = desc
                isDescriptionLoading = false
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && book != null) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.remove_book_dialog_title),
                    fontWeight = FontWeight.Bold,
                    color = forestGreen
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.remove_book_dialog_message, book.title),
                    fontSize = 14.sp,
                    color = forestGreen
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isDeleting) return@TextButton
                        isDeleting = true
                        saveStatusMessage = null
                        bookshelfViewModel.removeBook(book.key) { success, errorMsg ->
                            isDeleting = false
                            if (success) {
                                showDeleteDialog = false
                                onRemoveSuccess(selectedCategory)
                            } else {
                                isSaveError = true
                                saveStatusMessage = errorMsg ?: "Failed to remove book"
                                showDeleteDialog = false
                            }
                        }
                    },
                    enabled = !isDeleting
                ) {
                    Text(
                        text = stringResource(R.string.remove_button),
                        color = removeRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    enabled = !isDeleting
                ) {
                    Text(
                        text = stringResource(R.string.cancel_button),
                        color = forestGreen
                    )
                }
            },
            containerColor = cardBackground
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ivoryBackground,
        bottomBar = {
            if (book != null) {
                Surface(
                    color = cardBackground,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        if (saveStatusMessage != null && isSaveError) {
                            Text(
                                text = saveStatusMessage!!,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = removeRed,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            )
                        }

                        Button(
                            onClick = {
                                if (isSaving || isDeleting) return@Button
                                isSaving = true
                                saveStatusMessage = null

                                bookshelfViewModel.saveBook(
                                    workKey = book.key,
                                    title = book.title,
                                    authorName = book.authorName,
                                    coverUrl = book.largeCoverUrl ?: book.mediumCoverUrl,
                                    coverId = book.coverId,
                                    firstPublishYear = book.firstPublishYear,
                                    category = selectedCategory,
                                    rating = selectedRating,
                                    review = reviewText
                                ) { success, errorMsg ->
                                    isSaving = false
                                    if (success) {
                                        isSaveError = false
                                        onSaveSuccess(selectedCategory, bookId)
                                    } else {
                                        isSaveError = true
                                        saveStatusMessage = errorMsg ?: "Failed to save"
                                    }
                                }
                            },
                            enabled = !isSaving && !isDeleting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = forestGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.saving_book),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text(
                                    text = if (existingSavedEntity != null) {
                                        stringResource(R.string.save_changes_button)
                                    } else {
                                        stringResource(R.string.add_to_bookshelf)
                                    },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (existingSavedEntity != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            TextButton(
                                onClick = { showDeleteDialog = true },
                                enabled = !isSaving && !isDeleting,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.remove_from_bookshelf),
                                    color = removeRed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top Bar with Back Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Text(
                        text = "←",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = forestGreen,
                        modifier = Modifier.graphicsLayer {
                            scaleX = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
                        }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.book_details_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = forestGreen
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (book == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_book_details_selected),
                        fontSize = 16.sp,
                        color = forestGreen
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Large Cover Image
                            if (book.largeCoverUrl != null) {
                                AsyncImage(
                                    model = book.largeCoverUrl,
                                    contentDescription = book.title,
                                    modifier = Modifier
                                        .size(width = 160.dp, height = 240.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(width = 160.dp, height = 240.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(placeholderBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "📖",
                                        fontSize = 54.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Full Title
                            Text(
                                text = book.title,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                color = forestGreen,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Authors
                            Text(
                                text = stringResource(R.string.book_author_label, book.authorName),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = forestGreen.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Publication Year
                            Text(
                                text = if (book.firstPublishYear != null) {
                                    stringResource(R.string.published_year_format, book.firstPublishYear)
                                } else {
                                    stringResource(R.string.unknown_year)
                                },
                                fontSize = 14.sp,
                                color = forestGreen.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Description Section
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = stringResource(R.string.description_label),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = forestGreen
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                if (isDescriptionLoading) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = forestGreen,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.loading_description),
                                            fontSize = 13.sp,
                                            color = forestGreen.copy(alpha = 0.7f)
                                        )
                                    }
                                } else {
                                    val desc = descriptionText ?: stringResource(R.string.no_description_available)
                                    val isLong = desc.length > 200

                                    Text(
                                        text = if (isLong && !isDescriptionExpanded) desc.take(200) + "…" else desc,
                                        fontSize = 13.sp,
                                        color = forestGreen.copy(alpha = 0.85f),
                                        lineHeight = 18.sp,
                                        textAlign = TextAlign.Start
                                    )

                                    if (isLong) {
                                        TextButton(
                                            onClick = { isDescriptionExpanded = !isDescriptionExpanded },
                                            contentPadding = PaddingValues(vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isDescriptionExpanded) stringResource(R.string.show_less) else stringResource(R.string.read_more),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = forestGreen
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Reading Status Selector
                            Text(
                                text = stringResource(R.string.reading_status_label),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = forestGreen
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ReadingCategory.entries.forEach { category ->
                                    FilterChip(
                                        selected = selectedCategory == category,
                                        onClick = {
                                            selectedCategory = category
                                            saveStatusMessage = null
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(category.labelRes),
                                                fontSize = 11.sp,
                                                fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = forestGreen,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Personal Rating (5 Tappable Stars, 48dp touch targets, accessibility)
                            Text(
                                text = stringResource(R.string.personal_rating_label),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = forestGreen
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 1..5) {
                                    val isFilled = i <= selectedRating
                                    val starDesc = stringResource(R.string.rate_star_desc, i)
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clickable {
                                                selectedRating = if (selectedRating == i) 0 else i
                                                saveStatusMessage = null
                                            }
                                            .semantics {
                                                contentDescription = starDesc
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isFilled) "★" else "☆",
                                            fontSize = 32.sp,
                                            color = if (isFilled) Color(0xFFFFC107) else Color.Gray
                                        )
                                    }
                                }

                                if (selectedRating > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    TextButton(
                                        onClick = {
                                            selectedRating = 0
                                            saveStatusMessage = null
                                        }
                                    ) {
                                        Text(
                                            text = stringResource(R.string.clear_rating),
                                            fontSize = 12.sp,
                                            color = Color(0xFFC0392B)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // My Notes / Review Field
                            OutlinedTextField(
                                value = reviewText,
                                onValueChange = {
                                    reviewText = it
                                    saveStatusMessage = null
                                },
                                label = { Text(stringResource(R.string.my_review_label)) },
                                placeholder = { Text(stringResource(R.string.my_review_placeholder)) },
                                minLines = 3,
                                maxLines = 5,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = forestGreen,
                                    focusedLabelColor = forestGreen,
                                    cursorColor = forestGreen
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
