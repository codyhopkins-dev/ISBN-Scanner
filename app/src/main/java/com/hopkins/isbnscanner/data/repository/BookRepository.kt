package com.hopkins.isbnscanner.data.repository

import com.hopkins.isbnscanner.ui.bookinfo.BookInfoUiState

interface BookRepository {
    suspend fun getBookInfoByIsbn(isbn: String): BookInfoUiState
}