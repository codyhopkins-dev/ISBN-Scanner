package com.hopkins.isbnscanner.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenLibraryBook(
    val title: String,
    val subtitle: String? = null,
    val authors: List<OpenLibraryAuthor> = emptyList(),
    val publishers: List<OpenLibraryPublisher> = emptyList(),

    @SerialName("publish_date")
    val publishDate: String? = null,

    @SerialName("number_of_pages")
    val numberOfPages: Int? = null,

    val identifiers: OpenLibraryIdentifiers? = null,
    val cover: OpenLibraryCover? = null,
    val url: String? = null,
    val key: String? = null
)

@Serializable
data class OpenLibraryAuthor(
    val name: String,
    val url: String? = null
)

@Serializable
data class OpenLibraryPublisher(
    val name: String
)

@Serializable
data class OpenLibraryIdentifiers(
    @SerialName("isbn_10")
    val isbn10: List<String> = emptyList(),

    @SerialName("isbn_13")
    val isbn13: List<String> = emptyList(),

    val openlibrary: List<String> = emptyList(),
    val goodreads: List<String> = emptyList(),
    val librarything: List<String> = emptyList()
)

@Serializable
data class OpenLibraryCover(
    val small: String? = null,
    val medium: String? = null,
    val large: String? = null
)