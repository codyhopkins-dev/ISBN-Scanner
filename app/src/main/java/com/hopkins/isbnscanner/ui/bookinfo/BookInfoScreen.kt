package com.hopkins.isbnscanner.ui.bookinfo

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hopkins.isbnscanner.ui.components.BookCard

@Composable
fun BookInfoScreen(
    isbn: String,
    viewModel: BookInfoViewModel = hiltViewModel<BookInfoViewModel, BookInfoViewModel.Factory>(
        key = isbn,
        creationCallback = { factory ->
            factory.create(isbn)
        }
    ),
) {
    when(val uiState = viewModel.uiState.collectAsStateWithLifecycle().value) {
        is BookInfoUiState.Loading -> {

        }
        is BookInfoUiState.Error -> {

        }
        is BookInfoUiState.Success -> {
            val book = uiState.book
            BookCard(
                modifier = Modifier.fillMaxWidth()
                    .padding(16.dp),
                isbn13 = book.isbn13 ?: "",
                isbn10 = book.isbn10 ?: "",
                bookImageUrl = book.bookImageUrl ?: "",
                bookTitle = book.title,
                isBookOffer = true,
                isInLibrary = false,
                price = book.price,
                onCheckSellPriceClick = {},
                onDeleteClick = {},
                onAddToLibraryClick = {}
            )
        }
    }
}