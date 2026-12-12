package com.hopkins.isbnscanner.ui.home

import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor() : ViewModel() {
    private val _isbn = MutableStateFlow("")
    val isbn: StateFlow<String> = _isbn.asStateFlow()

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    fun clearTextField() {
        _isbn.value = ""
    }
    fun onIsbnChange(value: String) {
        _isbn.value = value
        if (value.isNotEmpty()) {
            _isError.value = !validateIsbn(value)
        } else {
            _isError.value = false
        }
    }

    fun validateIsbn(isbn: String): Boolean {
        val cleanedIsbn = isbn
            .replace("-", "")
            .replace(" ", "")

        if (cleanedIsbn.length != 13 || !cleanedIsbn.all { it.isDigit() }) {
            return false
        }

        var sum = 0

        for (i in cleanedIsbn.indices) {
            val digit = cleanedIsbn[i].digitToInt()

            sum += if (i % 2 == 0) {
                digit
            } else {
                digit * 3
            }
        }

        val isValid = sum % 10 == 0
        return isValid
    }
}