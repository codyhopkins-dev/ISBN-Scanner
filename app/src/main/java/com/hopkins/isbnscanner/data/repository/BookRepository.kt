package com.hopkins.isbnscanner.data.repository

import com.hopkins.isbnscanner.data.room.entity.BookEntity
import com.hopkins.isbnscanner.domain.BookInfo
import com.hopkins.isbnscanner.ui.bookinfo.BookInfoUiState
import com.hopkins.isbnscanner.ui.bookinfo.EbayUiState
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    suspend fun getBookInfoByIsbn(isbn: String): BookInfoUiState
    suspend fun getPriceOfByIsbn(isbn: String): EbayUiState
    suspend fun saveBookToLibrary(book: BookInfo)
    suspend fun removeBookFromLibrary(book: BookEntity)
    fun getBookByIsbn(isbn: String): Flow<BookEntity?>
    val getBooksFromLibrary: Flow<List<BookInfo>>
}