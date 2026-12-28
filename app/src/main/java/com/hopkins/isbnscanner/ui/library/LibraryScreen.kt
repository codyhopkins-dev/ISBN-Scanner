package com.hopkins.isbnscanner.ui.library

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

    LibraryScreen(
        savedBooks = savedBooks,
        onCheckSellPrice = onCheckSellPrice,
        onDeleteBook = viewModel::deleteBookFromLibrary
    )
}

@Composable
private fun LibraryScreen(
    savedBooks: List<BookInfo>,
    onCheckSellPrice: (String) -> Unit,
    onDeleteBook: (String) -> Unit,
) {
    LazyColumn() {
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