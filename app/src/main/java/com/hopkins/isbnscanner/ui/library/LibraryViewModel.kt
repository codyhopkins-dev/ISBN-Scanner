package com.hopkins.isbnscanner.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hopkins.isbnscanner.data.repository.BookRepository
import com.hopkins.isbnscanner.domain.BookInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val bookRepository: BookRepository,
) : ViewModel() {
    val savedBooks: StateFlow<List<BookInfo>> = bookRepository.getBooksFromLibrary
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            bookRepository.saveBookToLibrary(
                BookInfo(
                    title = "Har",
                    isbn13 = "1234567891234",
                    isbn10 = "1234567891",
                    authors = listOf("cody", "me"),
                    bookImageUrl = "https://google.com"
                )
            )
        }
        viewModelScope.launch {
            savedBooks.collect {
                Timber.i("Collected $it")
            }
        }
    }
}