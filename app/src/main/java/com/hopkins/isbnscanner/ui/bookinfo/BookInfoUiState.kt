package com.hopkins.isbnscanner.ui.bookinfo

import com.hopkins.isbnscanner.domain.BookInfo

sealed interface BookInfoUiState {
    object Loading : BookInfoUiState
    data class Success(val book: BookInfo) : BookInfoUiState
    data class Error(val e: Throwable) : BookInfoUiState
}