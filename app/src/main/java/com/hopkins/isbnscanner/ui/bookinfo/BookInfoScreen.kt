package com.hopkins.isbnscanner.ui.bookinfo

import androidx.activity.compose.BackHandler
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle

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
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    when(uiState) {
        is BookInfoUiState.Loading -> {

        }
        is BookInfoUiState.Error -> {

        }
        is BookInfoUiState.Success -> {
            Text(uiState.book.title)
        }
    }
}