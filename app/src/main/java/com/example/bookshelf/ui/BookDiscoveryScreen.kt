package com.example.bookshelf.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.bookshelf.R
import com.example.bookshelf.model.DiscoveryGenre
import com.example.bookshelf.model.ReadingCategory
import com.example.bookshelf.util.ShakeDetector
import com.example.bookshelf.viewmodel.BookshelfViewModel
import com.example.bookshelf.viewmodel.DiscoveryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDiscoveryScreen(
    discoveryViewModel: DiscoveryViewModel,
    bookshelfViewModel: BookshelfViewModel,
    onNavigateBack: () -> Unit,
    onSaveSuccess: (ReadingCategory, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ivoryBackground = Color(0xFFF7F4EE)
    val forestGreen = Color(0xFF234233)
    val cardBackground = Color(0xFFFFFFFF)
    val placeholderBg = Color(0xFFE0D8C8)
    val passRed = Color(0xFFC0392B)

    val currentRec = discoveryViewModel.currentRecommendation
    val isLoading = discoveryViewModel.isLoading
    val isSaving = discoveryViewModel.isSaving

    var showPassDialog by remember { mutableStateOf(false) }
    val canShake = !isLoading && !isSaving && currentRec == null && !showPassDialog

    var dropdownExpanded by remember { mutableStateOf(false) }

    // Register shake sensor listener only while discovery screen is active, ready, and dialog is closed
    DisposableEffect(context, canShake) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager != null && accelerometer != null && canShake) {
            val shakeDetector = ShakeDetector {
                discoveryViewModel.discoverNextBook(bookshelfViewModel)
            }
            sensorManager.registerListener(shakeDetector, accelerometer, SensorManager.SENSOR_DELAY_UI)
            onDispose {
                sensorManager.unregisterListener(shakeDetector)
            }
        } else {
            onDispose {}
        }
    }

    // Post-Pass Custom Dialog
    if (showPassDialog) {
        val sparklesDesc = stringResource(R.string.sparkles_icon_desc)
        Dialog(
            onDismissRequest = { showPassDialog = false }
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ivoryBackground,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Small sparkles icon
                    Text(
                        text = "✨",
                        fontSize = 32.sp,
                        modifier = Modifier.semantics {
                            contentDescription = sparklesDesc
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Serif heading: "Another chapter?"
                    Text(
                        text = stringResource(R.string.find_another_book_dialog_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = forestGreen,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Message: "Shake again or tap below to find your next read."
                    Text(
                        text = stringResource(R.string.find_another_book_dialog_message),
                        fontSize = 14.sp,
                        color = forestGreen.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Actions arranged vertically with consistent spacing:
                    // 1. "Discover Again": full-width filled green button
                    val mutedPlum = Color(0xFF512E5F)
                    val creamText = Color(0xFFF3EFEA)

                    // 1. "Discover Again": full-width filled green button
                    Button(
                        onClick = {
                            showPassDialog = false
                            discoveryViewModel.discoverNextBook(bookshelfViewModel)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = forestGreen,
                            contentColor = creamText
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.discover_again_button),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = creamText
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. "Shake Again": full-width filled purple button using Surprise Me purple
                    Button(
                        onClick = {
                            showPassDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = mutedPlum,
                            contentColor = creamText
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.shake_again_button),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = creamText
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3. "Back to Bookshelf": full-width cream button with forest-green text and thin green outline
                    OutlinedButton(
                        onClick = {
                            showPassDialog = false
                            onNavigateBack()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = creamText,
                            contentColor = forestGreen
                        ),
                        border = BorderStroke(1.dp, forestGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.back_to_bookshelf_button),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = forestGreen
                        )
                    }
                }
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
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top Navigation Bar
            val layoutDirection = LocalLayoutDirection.current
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
                    text = stringResource(R.string.discovery_title),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = forestGreen
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.discovery_subtitle),
                fontSize = 13.sp,
                color = forestGreen.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Genre Selector Dropdown ("Choose a genre")
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = stringResource(discoveryViewModel.selectedGenre.labelRes),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.choose_a_genre_label)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                        focusedBorderColor = forestGreen,
                        focusedLabelColor = forestGreen,
                        cursorColor = forestGreen,
                        focusedContainerColor = cardBackground,
                        unfocusedContainerColor = cardBackground
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .menuAnchor(androidx.compose.material3.ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    DiscoveryGenre.entries.forEach { genre ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(genre.labelRes),
                                    fontWeight = if (genre == discoveryViewModel.selectedGenre) FontWeight.Bold else FontWeight.Normal,
                                    color = forestGreen
                                )
                            },
                            onClick = {
                                discoveryViewModel.selectGenre(genre)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Discovery Area
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (currentRec == null) {
                    // Instruction & Trigger Button Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val sparklesDesc = stringResource(R.string.sparkles_icon_desc)
                            Text(
                                text = "✨",
                                fontSize = 52.sp,
                                modifier = Modifier.semantics {
                                    contentDescription = sparklesDesc
                                }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.shake_instruction),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Serif,
                                color = forestGreen,
                                textAlign = TextAlign.Center
                            )

                            if (discoveryViewModel.errorMessage != null) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = discoveryViewModel.errorMessage!!,
                                    fontSize = 13.sp,
                                    color = passRed,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = { discoveryViewModel.discoverNextBook(bookshelfViewModel) },
                                enabled = !isLoading,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = forestGreen,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Finding a book…", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Text(
                                        text = stringResource(R.string.discover_button_label),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Recommendation Card
                    val book = currentRec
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
                            // Genre Badge
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = forestGreen.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = stringResource(discoveryViewModel.selectedGenre.labelRes),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = forestGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Cover Image
                            if (book.largeCoverUrl != null) {
                                AsyncImage(
                                    model = book.largeCoverUrl,
                                    contentDescription = book.title,
                                    modifier = Modifier
                                        .size(width = 150.dp, height = 220.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(width = 150.dp, height = 220.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(placeholderBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "📖",
                                        fontSize = 50.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Title
                            Text(
                                text = book.title,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                color = forestGreen,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Author
                            Text(
                                text = stringResource(R.string.book_author_label, book.authorName),
                                fontSize = 15.sp,
                                color = forestGreen.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Description Section for Recommendation
                            var recDescText by remember(book.key) { mutableStateOf<String?>(null) }
                            var isRecDescLoading by remember(book.key) { mutableStateOf(true) }
                            var isRecDescExpanded by remember(book.key) { mutableStateOf(false) }

                            androidx.compose.runtime.LaunchedEffect(book.key) {
                                isRecDescLoading = true
                                bookshelfViewModel.fetchDescription(book.key) { desc ->
                                    recDescText = desc
                                    isRecDescLoading = false
                                }
                            }

                            if (isRecDescLoading) {
                                CircularProgressIndicator(
                                    color = forestGreen,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                val desc = recDescText ?: stringResource(R.string.no_description_available)
                                val isLong = desc.length > 180

                                Text(
                                    text = if (isLong && !isRecDescExpanded) desc.take(180) + "…" else desc,
                                    fontSize = 13.sp,
                                    color = forestGreen.copy(alpha = 0.8f),
                                    lineHeight = 17.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )

                                if (isLong) {
                                    TextButton(
                                        onClick = { isRecDescExpanded = !isRecDescExpanded },
                                        contentPadding = PaddingValues(vertical = 0.dp)
                                    ) {
                                        Text(
                                            text = if (isRecDescExpanded) stringResource(R.string.show_less) else stringResource(R.string.read_more),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = forestGreen
                                        )
                                    }
                                }
                            }

                            if (discoveryViewModel.errorMessage != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = discoveryViewModel.errorMessage!!,
                                    fontSize = 13.sp,
                                    color = passRed,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Pass & Accept Actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Pass (X) Button
                                val passDesc = stringResource(R.string.pass_button_desc)
                                OutlinedButton(
                                    onClick = {
                                        discoveryViewModel.passCurrentRecommendation()
                                        showPassDialog = true
                                    },
                                    enabled = !isLoading && !isSaving,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .semantics { contentDescription = passDesc }
                                ) {
                                    Text(
                                        text = "✕ " + stringResource(R.string.pass_button_label),
                                        color = passRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }

                                // Accept (✓ Add to Want to Read) Button
                                val acceptDesc = stringResource(R.string.accept_button_desc)
                                Button(
                                    onClick = {
                                        discoveryViewModel.acceptCurrentRecommendation(
                                            bookshelfViewModel,
                                            onSaveSuccess
                                        )
                                    },
                                    enabled = !isSaving,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = forestGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .height(48.dp)
                                        .semantics { contentDescription = acceptDesc }
                                ) {
                                    if (isSaving) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            text = "✓ " + stringResource(R.string.accept_button_label),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
