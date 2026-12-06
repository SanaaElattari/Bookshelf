package com.example.bookshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bookshelf.model.ReadingCategory
import com.example.bookshelf.model.toOpenLibraryBook
import com.example.bookshelf.ui.BookDetailsScreen
import com.example.bookshelf.ui.BookDiscoveryScreen
import com.example.bookshelf.ui.BookSearchScreen
import com.example.bookshelf.ui.BookshelfScreen
import com.example.bookshelf.ui.LoginScreen
import com.example.bookshelf.ui.SignUpScreen
import com.example.bookshelf.ui.theme.BookshelfTheme
import com.example.bookshelf.viewmodel.BookshelfViewModel
import com.example.bookshelf.viewmodel.DiscoveryViewModel
import com.example.bookshelf.viewmodel.SearchViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BookshelfTheme {
                val navController = rememberNavController()
                val auth = FirebaseAuth.getInstance()
                val searchViewModel: SearchViewModel = viewModel()
                val bookshelfViewModel: BookshelfViewModel = viewModel()
                val discoveryViewModel: DiscoveryViewModel = viewModel()
                var bookshelfCategory by rememberSaveable { mutableStateOf(ReadingCategory.WANT_TO_READ) }
                var searchDefaultCategory by rememberSaveable { mutableStateOf(ReadingCategory.WANT_TO_READ) }
                var highlightedBookId by rememberSaveable { mutableStateOf<String?>(null) }
                val startDestination = if (auth.currentUser != null) "bookshelf" else "login"

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = {
                                bookshelfViewModel.listenToAuthAndDatabase()
                                navController.navigate("bookshelf") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToSignUp = {
                                navController.navigate("signup")
                            },
                            onAuthenticate = { email, password, callback ->
                                auth.signInWithEmailAndPassword(email, password)
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            callback(null)
                                        } else {
                                            callback(task.exception)
                                        }
                                    }
                            }
                        )
                    }
                    composable("signup") {
                        SignUpScreen(
                            onSignUpSuccess = {
                                bookshelfViewModel.listenToAuthAndDatabase()
                                navController.navigate("bookshelf") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateBackToLogin = {
                                navController.popBackStack()
                            },
                            onRegister = { email, password, callback ->
                                auth.createUserWithEmailAndPassword(email, password)
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            callback(null)
                                        } else {
                                            callback(task.exception)
                                        }
                                    }
                            }
                        )
                    }
                    composable("bookshelf") {
                        BookshelfScreen(
                            bookshelfViewModel = bookshelfViewModel,
                            selectedCategory = bookshelfCategory,
                            targetHighlightedBookId = highlightedBookId,
                            onCategorySelected = { bookshelfCategory = it },
                            onLogout = {
                                bookshelfViewModel.clearUserData()
                                auth.signOut()
                                navController.navigate("login") {
                                    popUpTo("bookshelf") { inclusive = true }
                                }
                            },
                            onNavigateToSearch = {
                                searchDefaultCategory = ReadingCategory.WANT_TO_READ
                                navController.navigate("search")
                            },
                            onNavigateToSearchFromShelf = { targetShelf ->
                                searchDefaultCategory = targetShelf
                                navController.navigate("search")
                            },
                            onNavigateToDiscovery = {
                                navController.navigate("discovery")
                            },
                            onBookClick = { book ->
                                searchViewModel.selectBook(book.toOpenLibraryBook())
                                navController.navigate("book_details")
                            }
                        )
                    }
                    composable("search") {
                        BookSearchScreen(
                            viewModel = searchViewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onBookClick = { book ->
                                searchViewModel.selectBook(book)
                                navController.navigate("book_details")
                            }
                        )
                    }
                    composable("discovery") {
                        BookDiscoveryScreen(
                            discoveryViewModel = discoveryViewModel,
                            bookshelfViewModel = bookshelfViewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onSaveSuccess = { savedCategory, savedBookId ->
                                bookshelfCategory = savedCategory
                                highlightedBookId = savedBookId
                                navController.navigate("bookshelf") {
                                    popUpTo("bookshelf") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("book_details") {
                        BookDetailsScreen(
                            book = searchViewModel.selectedBookForDetails,
                            bookshelfViewModel = bookshelfViewModel,
                            defaultCategory = searchDefaultCategory,
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onSaveSuccess = { savedCategory, savedBookId ->
                                bookshelfCategory = savedCategory
                                highlightedBookId = savedBookId
                                navController.navigate("bookshelf") {
                                    popUpTo("bookshelf") { inclusive = true }
                                }
                            },
                            onRemoveSuccess = { savedCategory ->
                                bookshelfCategory = savedCategory
                                highlightedBookId = null
                                navController.navigate("bookshelf") {
                                    popUpTo("bookshelf") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
