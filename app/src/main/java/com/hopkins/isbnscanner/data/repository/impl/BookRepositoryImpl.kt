package com.hopkins.isbnscanner.data.repository.impl

import com.hopkins.isbnscanner.data.repository.BookRepository
import com.hopkins.isbnscanner.domain.BookInfo
import com.hopkins.isbnscanner.domain.toBookInfo
import com.hopkins.isbnscanner.network.BooksApiService
import com.hopkins.isbnscanner.ui.bookinfo.BookInfoUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BookRepositoryImpl @Inject constructor(
    private val bookApi: BooksApiService,
): BookRepository {
    override suspend fun getBookInfoByIsbn(isbn: String): BookInfoUiState {
        return withContext(Dispatchers.IO) {
            try {
                val result = bookApi.getBook("ISBN:$isbn")
                val book: BookInfo = result["ISBN:$isbn"]?.toBookInfo()
                    ?: return@withContext BookInfoUiState.Error(
                        NoSuchElementException("Book not found for ISBN: $isbn")
                    )
                BookInfoUiState.Success(book)
            } catch (e: Exception) {
                BookInfoUiState.Error(e)
            }
        }
    }
}

class BookRepositoryFake : BookRepository {
    override suspend fun getBookInfoByIsbn(isbn: String): BookInfoUiState {
        return BookInfoUiState.Success(
            BookInfo(
                title = "Harry Potter",
                isbn13 = "1234567891234",
                isbn10 = "1234567891",
                authors = listOf("Me", "You"),
                price = null
            )
        )
    }

}