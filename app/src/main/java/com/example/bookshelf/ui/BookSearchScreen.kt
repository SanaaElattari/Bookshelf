package com.example.bookshelf.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.bookshelf.R
import com.example.bookshelf.model.OpenLibraryBook
import com.example.bookshelf.network.SearchField
import com.example.bookshelf.viewmodel.SearchUiState
import com.example.bookshelf.viewmodel.SearchViewModel

@Composable
fun BookSearchScreen(
    viewModel: SearchViewModel,
    onNavigateBack: () -> Unit,
    onBookClick: (OpenLibraryBook) -> Unit,
    modifier: Modifier = Modifier
) {
    val ivoryBackground = Color(0xFFF7F4EE)
    val forestGreen = Color(0xFF234233)
    val fieldBackground = Color(0xFFFFFFFF)
    val borderGreen = Color(0xFF354E42)
    val layoutDirection = LocalLayoutDirection.current

    val uiState = viewModel.uiState
    val isLoading = uiState is SearchUiState.Loading

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ivoryBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top Navigation Bar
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
                    text = stringResource(R.string.search_screen_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = forestGreen
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search input field
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.searchQuery = it },
                label = { Text(stringResource(R.string.search_placeholder)) },
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (!isLoading) {
                            viewModel.performSearch()
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = forestGreen,
                    unfocusedBorderColor = borderGreen.copy(alpha = 0.5f),
                    focusedLabelColor = forestGreen,
                    focusedTextColor = forestGreen,
                    unfocusedTextColor = forestGreen,
                    focusedContainerColor = fieldBackground,
                    unfocusedContainerColor = fieldBackground
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Search Type selector (Title vs Author) & Search Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = viewModel.searchField == SearchField.TITLE,
                        onClick = { viewModel.searchField = SearchField.TITLE },
                        label = { Text(stringResource(R.string.search_type_title)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = forestGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = viewModel.searchField == SearchField.AUTHOR,
                        onClick = { viewModel.searchField = SearchField.AUTHOR },
                        label = { Text(stringResource(R.string.search_type_author)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = forestGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Button(
                    onClick = { viewModel.performSearch() },
                    enabled = !isLoading && viewModel.searchQuery.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = forestGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.search_button_label),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Result Content Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when (uiState) {
                    is SearchUiState.Initial -> {
                        Text(
                            text = stringResource(R.string.search_initial_prompt),
                            fontSize = 15.sp,
                            color = forestGreen.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }

                    is SearchUiState.Loading -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = forestGreen)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.search_loading),
                                fontSize = 14.sp,
                                color = forestGreen
                            )
                        }
                    }

                    is SearchUiState.Empty -> {
                        Text(
                            text = stringResource(R.string.search_no_results, uiState.query),
                            fontSize = 15.sp,
                            color = forestGreen.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }

                    is SearchUiState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.search_error_prefix, uiState.message),
                                fontSize = 14.sp,
                                color = Color(0xFFC0392B),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { viewModel.performSearch() },
                                colors = ButtonDefaults.buttonColors(containerColor = forestGreen)
                            ) {
                                Text(stringResource(R.string.retry_button))
                            }
                        }
                    }

                    is SearchUiState.Success -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(uiState.books) { book ->
                                SearchResultCard(
                                    book = book,
                                    onClick = {
                                        viewModel.selectBook(book)
                                        onBookClick(book)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    book: OpenLibraryBook,
    onClick: () -> Unit
) {
    val cardBg = Color(0xFFFFFFFF)
    val forestGreen = Color(0xFF234233)
    val placeholderBg = Color(0xFFE0D8C8)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Book Cover Image or Placeholder
            if (book.mediumCoverUrl != null) {
                AsyncImage(
                    model = book.mediumCoverUrl,
                    contentDescription = book.title,
                    modifier = Modifier
                        .size(width = 54.dp, height = 80.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(width = 54.dp, height = 80.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(placeholderBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📖",
                        fontSize = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = forestGreen,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = book.authorName,
                    fontSize = 13.sp,
                    color = forestGreen.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (book.firstPublishYear != null) {
                        stringResource(R.string.published_year_format, book.firstPublishYear)
                    } else {
                        stringResource(R.string.unknown_year)
                    },
                    fontSize = 12.sp,
                    color = forestGreen.copy(alpha = 0.6f)
                )
            }
        }
    }
}
