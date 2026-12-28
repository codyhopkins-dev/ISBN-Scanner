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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList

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
        if (_searchTerm.value.isEmpty()) {
            books
        } else {
            books.filter { book ->
                book.title.contains(query, ignoreCase = true)
            }
        }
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
}