package com.hopkins.isbnscanner.ui.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hopkins.isbnscanner.domain.BookInfo
import com.hopkins.isbnscanner.ui.components.BookCard
import com.hopkins.isbnscanner.ui.theme.ISBNScannerTheme

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel = hiltViewModel(),
    onCheckSellPrice: (String) -> Unit
) {
    val savedBooks = viewModel.savedBooks.collectAsStateWithLifecycle().value
    val searchTerm = viewModel.searchTerm.collectAsStateWithLifecycle().value

    LibraryScreen(
        savedBooks = savedBooks,
        onCheckSellPrice = onCheckSellPrice,
        searchTerm = searchTerm,
        onSearchTermChange = viewModel::onSearchTermChange,
        onDeleteBook = viewModel::deleteBookFromLibrary
    )
}

@Composable
private fun LibraryScreen(
    savedBooks: List<BookInfo>,
    onCheckSellPrice: (String) -> Unit,
    onDeleteBook: (String) -> Unit,
    searchTerm: String,
    onSearchTermChange: (String) -> Unit,
) {
    val localFocusManager = LocalFocusManager.current

    if (savedBooks.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                text = "No books found...",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    LazyColumn() {
        item {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = searchTerm,
                    onValueChange = onSearchTermChange,
                    singleLine = true,
                    placeholder = { Text("Search...") },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { localFocusManager.clearFocus() }
                    )
                )
            }
        }
        items(
            items = savedBooks,
            key = { it.title }
        ) { book ->
            BookCard(
                modifier = Modifier.fillMaxWidth()
                    .padding(16.dp),
                isbn13 = book.isbn13 ?: "",
                isbn10 = book.isbn10 ?: "",
                bookImageUrl = book.bookImageUrl ?: "",
                bookTitle = book.title,
                price = "",
                authors = book.authors ?: emptyList(),
                onCheckSellPriceClick = { onCheckSellPrice(book.isbn13.toString()) },
                onDeleteClick = { onDeleteBook(book.isbn13!!) },
                onAddToLibraryClick = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LibraryScreenPreview() {
    ISBNScannerTheme {
        LibraryScreen(
            searchTerm = "Title",
            onSearchTermChange = {},
            onCheckSellPrice = {},
            onDeleteBook = {},
            savedBooks = listOf(
                BookInfo(
                    title = "Harry Potter and the Sorcerer's Stone",
                    isbn13 = "9780590353403",
                    isbn10 = "0590353403",
                    authors = listOf("J.K. Rowling"),
                    bookImageUrl = ""
                ),
                BookInfo(
                    title = "The Hobbit",
                    isbn13 = "9780547928227",
                    isbn10 = "054792822X",
                    authors = listOf("J.R.R. Tolkien"),
                    bookImageUrl = ""
                )
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LibraryScreenPreviewNoBooks() {
    ISBNScannerTheme {
        LibraryScreen(
            searchTerm = "",
            onSearchTermChange = {},
            onCheckSellPrice = {},
            onDeleteBook = {},
            savedBooks = emptyList(),
        )
    }
}