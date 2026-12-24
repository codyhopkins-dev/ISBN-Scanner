package com.hopkins.isbnscanner.ui.bookinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hopkins.isbnscanner.data.repository.BookRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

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
    private val _uiState = MutableStateFlow<BookInfoUiState>(BookInfoUiState.Loading)
    val uiState: StateFlow<BookInfoUiState> = _uiState.asStateFlow()

    private val _price = MutableStateFlow<EbayUiState>(EbayUiState.Loading)
    val price: StateFlow<EbayUiState> = _price.asStateFlow()

    init {
        getBookInfo()
    }

    fun getBookInfo() {
        viewModelScope.launch {
            _uiState.value = bookRepository.getBookInfoByIsbn(isbn)
            Timber.i("${_uiState.value}")
        }

        viewModelScope.launch {
            _price.value = bookRepository.getPriceOfByIsbn(isbn)
            Timber.i("Price for book: ${_price.value}")
        }
    }

    override fun onCleared() {
        super.onCleared()
        Timber.i("Viewmodel cleared: $isbn")
    }
}