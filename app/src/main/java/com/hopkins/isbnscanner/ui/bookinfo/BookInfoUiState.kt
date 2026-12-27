package com.hopkins.isbnscanner.ui.bookinfo

import com.hopkins.isbnscanner.domain.BookInfo

sealed interface BookInfoUiState {
    object Loading : BookInfoUiState
    data class Success(val book: BookInfo) : BookInfoUiState
    data class Error(val e: Throwable) : BookInfoUiState
}

sealed interface EbayUiState {
    object Loading : EbayUiState
    data class Success(val price: String?) : EbayUiState
    data class Error(val e: Throwable) : EbayUiState
}

sealed interface SaveBookState {
    object Saving : SaveBookState
    object Saved : SaveBookState
    object Unsaved : SaveBookState
    object Error : SaveBookState
}