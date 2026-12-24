package com.hopkins.isbnscanner.data.repository

import com.hopkins.isbnscanner.ui.bookinfo.BookInfoUiState
import com.hopkins.isbnscanner.ui.bookinfo.EbayUiState

interface BookRepository {
    suspend fun getBookInfoByIsbn(isbn: String): BookInfoUiState
    suspend fun getPriceOfByIsbn(isbn: String): EbayUiState
}