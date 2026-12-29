package com.hopkins.isbnscanner.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hopkins.isbnscanner.data.repository.BookRepository
import com.hopkins.isbnscanner.domain.BookInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.time.debounce
import javax.inject.Inject
import kotlin.collections.emptyList
import kotlin.time.Duration

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val bookRepository: BookRepository,
) : ViewModel() {
    private val _searchTerm = MutableStateFlow("")
    val searchTerm: StateFlow<String> = _searchTerm.asStateFlow()

    val savedBooks: StateFlow<List<BookInfo>> = combine(
        _searchTerm,
        bookRepository.getBooksFromLibrary
    ) { query, books ->
        filterBooks(query, books)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    fun onSearchTermChange(value: String) {
        _searchTerm.value = value
    }

    fun deleteBookFromLibrary(bookIsbn: String) {
        viewModelScope.launch {
            bookRepository.removeBookFromLibrary(bookIsbn)
        }
    }

    private fun filterBooks(query: String, books: List<BookInfo>): List<BookInfo> {
        if (query.isBlank()) {
            return books
        }

        return books.filter { book ->
            val containsTitle = book.title.contains(query, ignoreCase = true)
            val containsAuthor = book.authors?.any { it.contains(query, ignoreCase = true) }
                ?: false
            containsTitle || containsAuthor
        }
    }
}