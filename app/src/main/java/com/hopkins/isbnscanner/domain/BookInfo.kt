package com.hopkins.isbnscanner.domain

import com.hopkins.isbnscanner.network.OpenLibraryBook

data class BookInfo(
    val title: String,
    val isbn13: String? = null,
    val isbn10: String? = null,
    val authors: List<String>? = null,
    val price: String? = null,
    val bookImageUrl: String? = null,
)

fun OpenLibraryBook.toBookInfo(): BookInfo {
    return BookInfo(
        title = this.title,
        isbn13 = this.identifiers?.isbn13?.firstOrNull(),
        isbn10 = this.identifiers?.isbn10?.firstOrNull(),
        authors = this.authors.map { it.name },
        bookImageUrl = this.cover?.large
    )
}