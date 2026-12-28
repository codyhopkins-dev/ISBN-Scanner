package com.hopkins.isbnscanner.ui.bookinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hopkins.isbnscanner.data.repository.BookRepository
import com.hopkins.isbnscanner.data.room.entity.BookEntity
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = BookInfoViewModel.Factory::class)
class BookInfoViewModel @AssistedInject constructor(
    private val bookRepository: BookRepository,
    @Assisted private val isbn: String,
) : ViewModel() {

    // Nav3 does not support using SavedStateHandle for receiving arguments (i.e. the isbn arg),
    // so use Assisted Injection to manually provide this argument.
    @AssistedFactory
    interface Factory {
        fun create(isbn: String): BookInfoViewModel
    }

    private val _bookInfoUiState = MutableStateFlow<BookInfoUiState>(BookInfoUiState.Loading)
    val bookInfoUiState: StateFlow<BookInfoUiState> = _bookInfoUiState.asStateFlow()

    private val _price = MutableStateFlow<EbayUiState>(EbayUiState.Loading)
    val price: StateFlow<EbayUiState> = _price.asStateFlow()

    val bookInLibrary: StateFlow<BookEntity?> =
        bookRepository.getBookByIsbn(isbn)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    init {
        getBookInfo()
    }

    fun getBookInfo() {
        viewModelScope.launch {
            _bookInfoUiState.value = bookRepository.getBookInfoByIsbn(isbn).fold(
                onSuccess = { BookInfoUiState.Success(it) },
                onFailure = { BookInfoUiState.Error(it) }
            )
        }

        viewModelScope.launch {
         // _price.value = bookRepository.getPriceOfByIsbn(isbn)
            _price.value = EbayUiState.Success("5.55")
        }
    }

    fun saveOrRemoveBookInLibrary() {
        val bookState = _bookInfoUiState.value
        if (bookState !is BookInfoUiState.Success) return

        val currentBookInLibrary = bookInLibrary.value
        viewModelScope.launch {
            currentBookInLibrary?.let {
                bookRepository.removeBookFromLibrary(currentBookInLibrary.bookIsbn)
            } ?: bookRepository.saveBookToLibrary(bookState.book)
        }
    }
}