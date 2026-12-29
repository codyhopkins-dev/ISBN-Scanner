package com.hopkins.isbnscanner.ui.bookinfo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
    val bookInfoUiState = viewModel.bookInfoUiState.collectAsStateWithLifecycle().value
    val price = viewModel.price.collectAsStateWithLifecycle().value
    val bookInLibrary = viewModel.bookInLibrary.collectAsStateWithLifecycle().value

    when(bookInfoUiState) {
        is BookInfoUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is BookInfoUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Error loading book information: ${bookInfoUiState.e.message}")
            }
        }
        is BookInfoUiState.Success -> {
            val book = bookInfoUiState.book
            val price = when (price) {
                is EbayUiState.Success -> "$${price.price}"
                is EbayUiState.Error -> "Not available"
                is EbayUiState.Loading -> "Fetching price..."
            }
            BookCard(
                modifier = Modifier.fillMaxWidth()
                    .padding(16.dp),
                isbn13 = book.isbn13 ?: "",
                isbn10 = book.isbn10 ?: "",
                bookImageUrl = book.bookImageUrl ?: "",
                bookTitle = book.title,
                isBookOffer = true,
                isInLibrary = bookInLibrary != null,
                price = price,
                authors = book.authors ?: emptyList(),
                onCheckSellPriceClick = {},
                onDeleteClick = {},
                onAddToLibraryClick = viewModel::saveOrRemoveBookInLibrary,
            )
        }
    }
}