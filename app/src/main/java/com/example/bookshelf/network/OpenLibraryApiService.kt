package com.example.bookshelf.network

import com.example.bookshelf.model.OpenLibraryBook
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

enum class SearchField {
    TITLE,
    AUTHOR
}

object OpenLibraryApiService {

    fun searchBooks(query: String, searchField: SearchField, limit: Int = 20): List<OpenLibraryBook> {
        val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
        val paramName = if (searchField == SearchField.TITLE) "title" else "author"
        val urlString = "https://openlibrary.org/search.json?$paramName=$encodedQuery&limit=$limit"

        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "BookshelfApp/1.0 (Android)")

            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("Server returned HTTP error code: $responseCode")
            }

            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val responseString = reader.use { it.readText() }

            val jsonObject = JSONObject(responseString)
            val docsArray = jsonObject.optJSONArray("docs") ?: return emptyList()

            val books = mutableListOf<OpenLibraryBook>()
            for (i in 0 until docsArray.length()) {
                val doc = docsArray.optJSONObject(i) ?: continue

                val key = doc.optString("key", "")
                val title = doc.optString("title", "Untitled")

                val authorsList = mutableListOf<String>()
                val authorsArray = doc.optJSONArray("author_name")
                if (authorsArray != null) {
                    for (j in 0 until authorsArray.length()) {
                        val author = authorsArray.optString(j)
                        if (author.isNotBlank()) {
                            authorsList.add(author)
                        }
                    }
                }
                val authorName = if (authorsList.isNotEmpty()) {
                    authorsList.joinToString(", ")
                } else {
                    "Unknown Author"
                }

                val firstPublishYear = if (doc.has("first_publish_year") && !doc.isNull("first_publish_year")) {
                    doc.optInt("first_publish_year")
                } else {
                    null
                }

                val coverId = if (doc.has("cover_i") && !doc.isNull("cover_i")) {
                    val id = doc.optLong("cover_i")
                    if (id > 0) id else null
                } else {
                    null
                }

                books.add(
                    OpenLibraryBook(
                        key = key,
                        title = title,
                        authorName = authorName,
                        firstPublishYear = firstPublishYear,
                        coverId = coverId
                    )
                )
            }

            return books
        } finally {
            connection.disconnect()
        }
    }

    fun searchBooksBySubject(subject: String, limit: Int = 30): List<OpenLibraryBook> {
        val encodedSubject = URLEncoder.encode(subject.trim(), "UTF-8")
        val urlString = "https://openlibrary.org/search.json?subject=$encodedSubject&limit=$limit"

        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "BookshelfApp/1.0 (Android)")

            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("Server returned HTTP error code: $responseCode")
            }

            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val responseString = reader.use { it.readText() }

            val jsonObject = JSONObject(responseString)
            val docsArray = jsonObject.optJSONArray("docs") ?: return emptyList()

            val books = mutableListOf<OpenLibraryBook>()
            for (i in 0 until docsArray.length()) {
                val doc = docsArray.optJSONObject(i) ?: continue

                val key = doc.optString("key", "")
                val title = doc.optString("title", "Untitled")

                val authorsList = mutableListOf<String>()
                val authorsArray = doc.optJSONArray("author_name")
                if (authorsArray != null) {
                    for (j in 0 until authorsArray.length()) {
                        val author = authorsArray.optString(j)
                        if (author.isNotBlank()) {
                            authorsList.add(author)
                        }
                    }
                }
                val authorName = if (authorsList.isNotEmpty()) {
                    authorsList.joinToString(", ")
                } else {
                    "Unknown Author"
                }

                val firstPublishYear = if (doc.has("first_publish_year") && !doc.isNull("first_publish_year")) {
                    doc.optInt("first_publish_year")
                } else {
                    null
                }

                val coverId = if (doc.has("cover_i") && !doc.isNull("cover_i")) {
                    val id = doc.optLong("cover_i")
                    if (id > 0) id else null
                } else {
                    null
                }

                books.add(
                    OpenLibraryBook(
                        key = key,
                        title = title,
                        authorName = authorName,
                        firstPublishYear = firstPublishYear,
                        coverId = coverId
                    )
                )
            }

            return books
        } finally {
            connection.disconnect()
        }
    }

    fun fetchBookDescription(workKey: String): String? {
        val cleanWorkKey = workKey.trim().removePrefix("/works/").removePrefix("/")
        if (cleanWorkKey.isEmpty()) return null

        val urlString = "https://openlibrary.org/works/$cleanWorkKey.json"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "BookshelfApp/1.0 (Android)")

            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return null
            }

            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val responseString = reader.use { it.readText() }

            val jsonObject = JSONObject(responseString)
            if (!jsonObject.has("description") || jsonObject.isNull("description")) {
                return null
            }

            val descriptionObj = jsonObject.opt("description")
            return when (descriptionObj) {
                is String -> descriptionObj.trim()
                is JSONObject -> descriptionObj.optString("value", "").trim()
                else -> null
            }
        } catch (_: Exception) {
            return null
        } finally {
            connection.disconnect()
        }
    }
}
