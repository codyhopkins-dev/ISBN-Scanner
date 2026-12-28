package com.hopkins.isbnscanner.domain

import com.hopkins.isbnscanner.data.room.entity.BookWithAuthors
import com.hopkins.isbnscanner.network.OpenLibraryBook
import com.hopkins.isbnscanner.util.normalizeIsbn
import timber.log.Timber

data class BookInfo(
    val title: String,
    val isbn13: String? = null,
    val isbn10: String? = null,
    val authors: List<String>? = null,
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

fun BookWithAuthors.toBookInfo(): BookInfo {
    // should probably store the isbn10 or just remove
    // the property from BookInfo and convert isb10 to isbn13 if needed
    val isbn13 = this.book.bookIsbn.normalizeIsbn()

    Timber.i("ISBN: $isbn13")
    return BookInfo(
        title = this.book.title,
        isbn13 = isbn13,
        isbn10 = null,
        authors = this.authors.map { it.name },
        bookImageUrl = this.book.bookImageUrl
    )
}